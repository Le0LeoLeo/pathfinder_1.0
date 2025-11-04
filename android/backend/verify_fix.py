#!/usr/bin/env python3
"""驗證亂碼修復是否生效"""

import sys
import os
sys.path.insert(0, os.path.dirname(__file__))

from text_cleaner import TextCleaner

print("=" * 80)
print("🔍 亂碼修復驗證")
print("=" * 80)

# 測試案例：從截圖中提取的實際問題
test_cases = [
    {
        "name": "截圖中的實際問題",
        "input": "202513016\n20242120\n\n• TME:JAE\n•",
        "expected_not_contain": ["\n•\n", "\n•", "•\n"],
        "expected_contain": ["202513016", "20242120", "• TME:JAE"]
    },
    {
        "name": "孤立的 ** 符號",
        "input": "**\n• 選項1\n• 選項2\n**",
        "expected_not_contain": ["**"],
        "expected_contain": ["• 選項1", "• 選項2"]
    },
    {
        "name": "多個孤立符號",
        "input": "內容\n•\n-\n*\n**\n• 選項",
        "expected_not_contain": ["\n•\n", "\n-\n", "\n*\n", "**"],
        "expected_contain": ["內容", "• 選項"]
    }
]

all_passed = True

for i, test in enumerate(test_cases, 1):
    print(f"\n測試 {i}: {test['name']}")
    print("-" * 80)
    
    result = TextCleaner.clean_for_app(test['input'])
    
    print(f"輸入: {repr(test['input'])}")
    print(f"輸出: {repr(result)}")
    print(f"\n顯示:\n{result}\n")
    
    # 檢查
    failed = []
    
    for pattern in test.get('expected_not_contain', []):
        if pattern in result or result.endswith(pattern.strip('\n')):
            failed.append(f"不應包含 {repr(pattern)}")
    
    for pattern in test.get('expected_contain', []):
        if pattern not in result:
            failed.append(f"應該包含 {repr(pattern)}")
    
    if failed:
        print("❌ 失敗:")
        for f in failed:
            print(f"  - {f}")
        all_passed = False
    else:
        print("✅ 通過")

print("\n" + "=" * 80)
if all_passed:
    print("🎉 所有測試通過！修復成功")
else:
    print("❌ 有測試失敗，需要進一步檢查")
print("=" * 80)


