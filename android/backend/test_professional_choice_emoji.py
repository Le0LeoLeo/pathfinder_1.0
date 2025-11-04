#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試專業推薦是否包含表情符號
"""

from macau_education_qa_system import MacauEducationQASystem
import json

def test_professional_recommendations():
    """測試專業推薦"""
    print("=" * 60)
    print("測試專業選擇推薦中的表情符號")
    print("=" * 60)
    
    try:
        system = MacauEducationQASystem()
        system.start_conversation('test')
        system.process_message('test', '我是經濟科學生')
        recs = system.get_recommendations('test')
        
        print("\n=== 推薦結果 ===")
        print(json.dumps(recs, ensure_ascii=False, indent=2))
        
        # 檢查是否有表情符號
        emoji_chars = ['😊', '🎓', '📚', '💡', '✨', '🌟', '👍', '❌', '✅', '⚠️', '🏆', '⭐']
        has_emoji = False
        emoji_locations = []
        
        for i, rec in enumerate(recs):
            for field in ['title', 'reason', 'details']:
                value = rec.get(field, '')
                for emoji in emoji_chars:
                    if emoji in value:
                        print(f"❌ 發現表情符號在推薦 {i} 的 {field}: {emoji}")
                        print(f"   完整內容: {value}")
                        has_emoji = True
                        emoji_locations.append((i, field, emoji, value))
        
        print("\n" + "=" * 60)
        if not has_emoji:
            print("✓ 成功！沒有發現表情符號")
        else:
            print(f"✗ 失敗！發現 {len(emoji_locations)} 個含有表情符號的位置")
            for i, field, emoji, value in emoji_locations:
                print(f"  - 推薦 {i}, 字段 {field}: {emoji}")
        print("=" * 60)
        
        return not has_emoji
        
    except Exception as e:
        print(f"❌ 錯誤: {e}")
        import traceback
        traceback.print_exc()
        return False

if __name__ == "__main__":
    success = test_professional_recommendations()
    exit(0 if success else 1)


