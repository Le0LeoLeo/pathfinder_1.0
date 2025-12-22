#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import argparse
import json
import sys
# Try to use UTF-8 console to avoid mojibake; fallback safely
try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass
from typing import Any, Dict, List, Optional, Tuple
from urllib.parse import urlparse
import re

import firebase_admin
from firebase_admin import credentials, firestore

COLLECTION = "universities"
BATCH_LIMIT = 450  # 保守低於 500/批

# --- 名稱正規化（更穩健的比對）---
# 1) 全形轉半形
# 2) 常見異體字：臺 -> 台
# 3) 去除空白/標點/括號等（包含中英文常見括號）
# 4) 全部轉小寫

def to_halfwidth(text: str) -> str:
    result_chars = []
    for ch in text:
        code = ord(ch)
        if code == 0x3000:  # 全形空白
            result_chars.append('\u0020')
        elif 0xFF01 <= code <= 0xFF5E:
            result_chars.append(chr(code - 0xFEE0))
        else:
            result_chars.append(ch)
    return ''.join(result_chars)

_STRIP_RE = re.compile(r"[\s\-_.:,;/'\"`~!@#$%^&*+=|\\]")
_BRACKETS_RE = re.compile(r"[()（）\[\]【】{}「」『』《》<>〈〉]")

def normalize_name(s: str) -> str:
    if not s:
        return ""
    s = to_halfwidth(s)
    s = s.replace('臺', '台')  # 常見正規化
    s = s.strip()
    s = _BRACKETS_RE.sub('', s)
    s = _STRIP_RE.sub('', s)
    return s.lower()

def is_valid_url(u: Optional[str]) -> bool:
    if not u or not isinstance(u, str):
        return False
    if u.startswith("x-raw-image://"):
        return False
    p = urlparse(u.strip())
    return p.scheme in ("http", "https") and bool(p.netloc)

def load_json(source: str) -> List[Dict[str, Any]]:
    """source 可為檔案路徑或 JSON 字串"""
    try:
        with open(source, "r", encoding="utf-8") as f:
            return json.load(f)
    except FileNotFoundError:
        return json.loads(source)

def collect_universities(data: List[Dict[str, Any]]) -> List[Tuple[str, Optional[str]]]:
    """
    輸入格式：
    [
      { "region": "台灣", "list": [ { "name": "大學A", "url": "..." }, ... ] },
      ...
    ]
    回傳：[(name, url), ...] （忽略 region）
    """
    result: List[Tuple[str, Optional[str]]] = []
    for group in data:
        lst = group.get("list") or []
        for item in lst:
            name = (item.get("name") or "").strip()
            url = (item.get("url") or "").strip()
            if name:
                result.append((name, url))
    return result

def main():
    parser = argparse.ArgumentParser(description="Import universities into Firestore (add top-level url and images.logo).")
    parser.add_argument("--service-account", required=True, help="Path to Firebase service account JSON.")
    parser.add_argument("--json", required=True, help="Path to JSON file OR raw JSON string.")
    parser.add_argument("--dry-run", action="store_true", help="Parse only, no write.")
    parser.add_argument("--project-id", default=None, help="Optional GCP project id override.")
    parser.add_argument("--allow-create", action="store_true", help="Create doc if not exists (default: update-only, skip non-existing).")
    parser.add_argument("--target", choices=["random","named"], default="random", help="Which doc type to update when both exist for the same name (default: random)")
    args = parser.parse_args()

    # Initialize Firebase Admin
    cred = credentials.Certificate(args.service_account)
    if args.project_id:
        firebase_admin.initialize_app(cred, {"projectId": args.project_id})
    else:
        firebase_admin.initialize_app(cred)

    db = firestore.client()

    # Build Name -> DocumentReference index. Prefer random-id docs over name-as-id docs.
    print("Building name index from existing universities...")
    # name_index maps normalized name -> {"random": DocumentReference, "named": DocumentReference}
    name_index: Dict[str, Dict[str, Any]] = {}
    random_count = 0
    named_count = 0

    MIN_RANDOM_ID_LEN = 16
    def is_random_id(doc_id: str) -> bool:
        return bool(doc_id) and len(doc_id) >= MIN_RANDOM_ID_LEN and all(ord(c) < 128 and c.isalnum() for c in doc_id)

    try:
        for snap in db.collection(COLLECTION).stream():
            data_doc = snap.to_dict() or {}
            existing_name = (data_doc.get("name") or snap.id or "").strip()
            if not existing_name:
                continue
            key = normalize_name(existing_name)
            bucket = name_index.setdefault(key, {})
            if is_random_id(snap.id):
                random_count += 1
                bucket["random"] = snap.reference
            else:
                named_count += 1
                bucket["named"] = snap.reference
        print(f"Name index built: {len(name_index)} entries (random-id: {random_count}, named-id: {named_count})")
    except Exception as e:
        print(f"Failed to list existing universities: {e}", file=sys.stderr)
        sys.exit(1)

    # Load and parse JSON
    try:
        raw = load_json(args.json)
    except Exception as e:
        print(f"❌ 無法解析 JSON: {e}", file=sys.stderr)
        sys.exit(1)

    pairs = collect_universities(raw)
    total = len(pairs)
    print(f"Parsed {total} universities (region ignored)")

    success = 0
    skipped = 0
    errors: List[str] = []

    if args.dry_run:
        # 只做統計與檢查（以名稱是否存在為準，且 URL 必須有效或允許空）
        for name, url in pairs:
            if not name:
                skipped += 1
                continue
            bucket = name_index.get(normalize_name(name))
            ref = None
            if bucket:
                if args.target == "random":
                    ref = bucket.get("random")  # only update random-id doc
                else:
                    ref = bucket.get("named")   # only update name-as-id doc
            if not ref and not args.allow_create:
                skipped += 1
                continue
            if url and not is_valid_url(url):
                skipped += 1
                continue
            success += 1
        print(f"Dry-run result: success={success}, skipped={skipped}, errors={len(errors)}")
        sys.exit(0)

    # 真正寫入（批次提交）
    batch = db.batch()
    pending = 0

    def commit_batch():
        nonlocal batch, pending, success
        if pending > 0:
            batch.commit()
            success += pending
            print(f"已寫入 {success}/{total}")
        # 重置
        batch = db.batch()
        pending = 0

    for name, url in pairs:
        if not name:
            skipped += 1
            continue

        # 只在「名稱相同」時更新；若不存在則依參數決定是否建立
        bucket = name_index.get(normalize_name(name))
        doc_ref = None
        if bucket:
            if args.target == "random":
                doc_ref = bucket.get("random") or bucket.get("named")
            else:
                doc_ref = bucket.get("named") or bucket.get("random")
        if not doc_ref:
            if args.allow_create:
                doc_ref = db.collection(COLLECTION).document(name)  # 可建立新文件
            else:
                skipped += 1
                continue

        data: Dict[str, Any] = {"name": name}

        if is_valid_url(url):
            # 寫入頂層 url，並同步設置 images.logo
            data["url"] = url
            data["images"] = {"logo": url}
        else:
            # 無效 URL 就只寫 name（不覆蓋其他欄位）
            pass

        try:
            batch.set(doc_ref, data, merge=True)
            pending += 1
            if pending >= BATCH_LIMIT:
                commit_batch()
        except Exception as e:
            errors.append(f"{name} -> {e}")

    # 提交最後一批
    commit_batch()

    print(f"完成: success={success}, skipped={skipped}, errors={len(errors)}")
    if errors:
        print("⚠️ 錯誤列表：")
        for e in errors[:20]:
            print(" -", e)
        if len(errors) > 20:
            print(f" ... 其餘 {len(errors)-20} 筆省略")

if __name__ == "__main__":
    main()

