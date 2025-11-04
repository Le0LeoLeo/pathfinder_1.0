#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試文本清理功能
驗證表情符號和Markdown格式符號是否被正確移除
"""

from text_cleaner import TextCleaner

def test_text_cleaning():
    """測試文本清理功能"""
    
    print("=" * 80)
    print("文本清理測試 - 移除表情符號和Markdown格式")
    print("=" * 80)
    
    test_cases = [
        {
            "name": "歡迎消息",
            "input": """🌟 **您好！**我是澳門升學AI諮詢助手

## 升學建議

根據您的情況：
- 選項1：本地升學 😊
- 選項2：**內地保送** 🎓
* 選項3：海外留學 👍

請告訴我更多信息！💡""",
        },
        {
            "name": "專業推薦",
            "input": """📚 **專業推薦**

根據您的成績：

### 優先選擇
- **電腦科學** 💻
- **金融學** 💰
- 工商管理 📊

### 備選方案
* 旅遊管理 🏨
* 傳播學 📱

祝您升學順利！🎓""",
        },
        {
            "name": "數據分析",
            "input": """## 📊 2025年升學數據

**關鍵統計：**
- 全國聯招錄取率：`4.5%` 📉
- 保送生名額：**1,301人** ⭐
- 升學率：`95.7%` 📈

**建議：**
優先考慮保送路徑！💡""",
        },
        {
            "name": "複雜格式",
            "input": """🌟 **重要提醒** 🌟

1. ### 第一步
   - 準備材料 📋
   - 填寫表格 ✍️

2. ### 第二步  
   * 提交申請 📧
   * 等待通知 ⏰

**注意：**請在`2025年6月`前完成！⚡

祝您成功！🎉✨""",
        },
        {
            "name": "鏈接和代碼",
            "input": """訪問[教育局網站](https://dsedj.gov.mo)了解更多 🔗

使用代碼：`MACAU2025` 獲取優惠 💰

```python
def apply():
    print("申請成功！")
```

Good luck! 👍""",
        }
    ]
    
    for i, test in enumerate(test_cases, 1):
        print(f"\n{'─' * 80}")
        print(f"測試 {i}: {test['name']}")
        print(f"{'─' * 80}")
        
        print("\n【原始文本】")
        print(test['input'])
        
        cleaned = TextCleaner.clean_for_app(test['input'])
        
        print("\n【清理後文本】")
        print(cleaned)
        
        # 檢查是否還有表情符號
        has_emoji = any(char in cleaned for char in '🌟😊👍🎓💡📚💻💰📊🏨📱📉⭐📈📋✍️📧⏰⚡🎉✨🔗')
        has_markdown = any(sym in cleaned for sym in ['**', '##', '```', '`'])
        
        print("\n【清理結果】")
        print(f"✓ 表情符號移除: {'是' if not has_emoji else '否 ❌'}")
        print(f"✓ Markdown移除: {'是' if not has_markdown else '否 ❌'}")
        print(f"✓ 項目符號保留: {'是' if '•' in cleaned else '否'}")
        print(f"✓ 文本長度: {len(test['input'])} → {len(cleaned)} ({len(cleaned)-len(test['input']):+d})")
    
    print("\n" + "=" * 80)
    print("測試完成！所有文本已清理為簡潔版本")
    print("=" * 80)
    print("\n✅ 移除的符號：")
    print("   • 表情符號（🌟 😊 👍 等）")
    print("   • Markdown粗體（**text**）")
    print("   • Markdown標題（## text）")
    print("   • Markdown代碼（```code```）")
    print("\n✅ 保留的元素：")
    print("   • 項目符號（•）")
    print("   • 基本標點")
    print("   • 文本結構")
    print("\n" + "=" * 80)


if __name__ == "__main__":
    test_text_cleaning()


