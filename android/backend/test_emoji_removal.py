#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試表情符號移除功能
驗證所有API響應都不包含表情符號
"""

from text_cleaner import TextCleaner

def test_emoji_removal():
    """測試表情符號移除"""
    
    test_cases = [
        {
            "name": "QA系統歡迎消息",
            "input": "您好！😊 我是澳門升學AI諮詢助手 🎓",
            "should_not_contain": ["😊", "🎓"]
        },
        {
            "name": "人格測試結果",
            "input": "【您的優勢】\n  ✓ 領導力\n  ✓ 創造力",
            "should_not_contain": ["✓"]
        },
        {
            "name": "升學建議",
            "input": "⚠️ 注意：2025年聯招錄取率僅4.5%",
            "should_not_contain": ["⚠️"]
        },
        {
            "name": "Markdown符號",
            "input": "**重要提醒** ## 升學路徑",
            "should_not_contain": ["**", "##"]
        }
    ]
    
    print("=" * 60)
    print("表情符號移除測試")
    print("=" * 60)
    
    all_passed = True
    
    for i, test in enumerate(test_cases, 1):
        print(f"\n測試 {i}: {test['name']}")
        print("-" * 60)
        print(f"輸入: {test['input']}")
        
        # 清理文本
        cleaned = TextCleaner.clean_for_app(test['input'])
        print(f"輸出: {cleaned}")
        
        # 檢查是否包含不應該出現的符號
        found_symbols = []
        for symbol in test['should_not_contain']:
            if symbol in cleaned:
                found_symbols.append(symbol)
        
        if found_symbols:
            print(f"❌ 失敗: 發現殘留符號: {', '.join(found_symbols)}")
            all_passed = False
        else:
            print("✅ 通過: 所有符號已移除")
    
    print("\n" + "=" * 60)
    if all_passed:
        print("所有測試通過！✅")
    else:
        print("部分測試失敗！❌")
    print("=" * 60)
    
    return all_passed

def test_api_responses():
    """測試API響應格式"""
    
    print("\n" + "=" * 60)
    print("API響應格式測試")
    print("=" * 60)
    
    # 模擬API響應
    sample_responses = [
        "根據你的經濟科優勢，我建議考慮以下方向：\n\n內地保送機會分析",
        "作為指揮官（ENTJ），天生的領導者，善於規劃和組織",
        "您的職業興趣類型為RIA，主要是實用型（喜歡動手操作）"
    ]
    
    print("\n測試樣本響應:")
    for i, response in enumerate(sample_responses, 1):
        cleaned = TextCleaner.clean_for_app(response)
        print(f"\n{i}. {cleaned[:100]}...")
        
        # 檢查常見表情符號
        emojis = ["😊", "🎓", "📚", "💡", "✨", "🌟", "✓", "❌", "⚠️"]
        has_emoji = any(emoji in cleaned for emoji in emojis)
        
        if has_emoji:
            print("   ❌ 檢測到表情符號")
        else:
            print("   ✅ 無表情符號")
    
    print("\n" + "=" * 60)

if __name__ == "__main__":
    # 運行測試
    test_emoji_removal()
    test_api_responses()
    
    print("\n測試完成！")
    print("提示：所有APP的API響應都應該通過這些測試")


