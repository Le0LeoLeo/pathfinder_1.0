"""
文本清理工具 - 移除表情符號和Markdown格式符號
用於讓APP界面更簡潔
"""

import re

class TextCleaner:
    """文本清理器 - 移除表情符號、Markdown符號等"""
    
    # 表情符號的Unicode範圍
    EMOJI_PATTERN = re.compile(
        "["
        "\U0001F600-\U0001F64F"  # 表情符號
        "\U0001F300-\U0001F5FF"  # 符號和象形文字
        "\U0001F680-\U0001F6FF"  # 交通和地圖符號
        "\U0001F1E0-\U0001F1FF"  # 旗幟
        "\U00002702-\U000027B0"  # 裝飾符號
        "\U000024C2-\U0001F251"  # 其他符號
        "\U0001F900-\U0001F9FF"  # 補充符號
        "\U0001FA70-\U0001FAFF"  # 擴展符號
        "]+",
        flags=re.UNICODE
    )
    
    @staticmethod
    def remove_emojis(text: str) -> str:
        """移除所有表情符號"""
        return TextCleaner.EMOJI_PATTERN.sub('', text)
    
    @staticmethod
    def remove_markdown_bold(text: str) -> str:
        """移除Markdown粗體符號 **text** -> text"""
        # 多次處理，確保移除所有 ** 符號
        # 第一次：處理配對的 **text**
        text = re.sub(r'\*\*([^*]+)\*\*', r'\1', text)
        # 第二次：處理嵌套或連續的 **text**text**
        text = re.sub(r'\*\*([^*]+)\*\*', r'\1', text)
        # 第三次：移除所有剩餘的 **（包括孤立的和未配對的）
        text = text.replace('**', '')
        # 第四次：再次確保沒有殘留
        text = re.sub(r'\*+', '', text)
        return text
    
    @staticmethod
    def remove_markdown_headers(text: str) -> str:
        """移除Markdown標題符號 ## text -> text"""
        # 處理 ### text, ## text, # text
        text = re.sub(r'^#{1,6}\s+', '', text, flags=re.MULTILINE)
        return text
    
    @staticmethod
    def remove_markdown_bullets(text: str) -> str:
        """轉換Markdown列表為簡單格式"""
        # • 保留項目符號
        # - text 或 * text -> • text
        text = re.sub(r'^[\-\*]\s+', '• ', text, flags=re.MULTILINE)
        return text
    
    @staticmethod
    def remove_markdown_links(text: str) -> str:
        """移除Markdown鏈接格式 [text](url) -> text"""
        text = re.sub(r'\[([^\]]+)\]\([^\)]+\)', r'\1', text)
        return text
    
    @staticmethod
    def remove_markdown_code(text: str) -> str:
        """移除Markdown代碼塊符號"""
        # 移除代碼塊標記 ```
        text = re.sub(r'```[a-z]*\n', '', text)
        text = re.sub(r'```', '', text)
        # 移除行內代碼標記 `text` -> text
        text = re.sub(r'`([^`]+)`', r'\1', text)
        return text
    
    @staticmethod
    def clean_all(text: str, keep_bullets: bool = True) -> str:
        """
        清理所有格式符號
        
        Args:
            text: 原始文本
            keep_bullets: 是否保留項目符號 •
            
        Returns:
            清理後的文本
        """
        # 1. 移除表情符號
        text = TextCleaner.remove_emojis(text)
        
        # 2. 移除Markdown粗體（多次處理，確保徹底清除）
        text = TextCleaner.remove_markdown_bold(text)
        
        # 3. 移除Markdown標題
        text = TextCleaner.remove_markdown_headers(text)
        
        # 4. 處理列表
        if keep_bullets:
            text = TextCleaner.remove_markdown_bullets(text)
        else:
            # 完全移除列表符號
            text = re.sub(r'^[\-\*•]\s+', '', text, flags=re.MULTILINE)
        
        # 5. 移除鏈接格式
        text = TextCleaner.remove_markdown_links(text)
        
        # 6. 移除代碼塊
        text = TextCleaner.remove_markdown_code(text)
        
        # 7. 再次確保移除所有 ** 符號（雙重保險）
        text = text.replace('**', '')
        text = text.replace('__', '')
        
        # 8. 移除下劃線斜體
        text = re.sub(r'_([^_]+)_', r'\1', text)
        text = re.sub(r'\*([^*]+)\*', r'\1', text)
        
        # 9. 清理孤立的特殊字符行
        text = re.sub(r'^\*+\s*$', '', text, flags=re.MULTILINE)  # 移除只有*的行
        text = re.sub(r'^#+\s*$', '', text, flags=re.MULTILINE)  # 移除只有#的行
        text = re.sub(r'^_+\s*$', '', text, flags=re.MULTILINE)  # 移除只有_的行
        text = re.sub(r'^•\s*$', '', text, flags=re.MULTILINE)  # 移除孤立的項目符號
        text = re.sub(r'^[\-\*]\s*$', '', text, flags=re.MULTILINE)  # 移除孤立的 - 或 *
        
        # 10. 清理多餘的空行（保留最多一個空行）
        text = re.sub(r'\n\n\n+', '\n\n', text)
        
        # 11. 清理行首行尾空格
        text = '\n'.join(line.strip() for line in text.split('\n'))
        
        # 12. 再次清理孤立的項目符號（在strip之後）
        text = re.sub(r'^•\s*$', '', text, flags=re.MULTILINE)
        text = re.sub(r'^[\-\*]\s*$', '', text, flags=re.MULTILINE)
        
        # 13. 移除空行
        text = '\n'.join(line for line in text.split('\n') if line)
        
        # 14. 清理多餘的空格
        text = re.sub(r' +', ' ', text)
        
        # 15. 最後一次確保沒有 ** 殘留
        text = text.replace('**', '').replace('__', '')
        
        return text.strip()
    
    @staticmethod
    def clean_for_app(text: str) -> str:
        """
        專為APP界面優化的清理函數
        移除表情符號和Markdown，但保留基本結構
        """
        return TextCleaner.clean_all(text, keep_bullets=True)


# 測試函數
def test_text_cleaner():
    """測試文本清理功能"""
    
    test_cases = [
        {
            "name": "表情符號",
            "input": "您好！😊 我是AI助手 🎓 讓我幫您 👍",
            "expected": "您好！我是AI助手讓我幫您"
        },
        {
            "name": "Markdown粗體",
            "input": "這是**重要內容**和普通內容",
            "expected": "這是重要內容和普通內容"
        },
        {
            "name": "Markdown標題",
            "input": "## 升學建議\n### 詳細說明\n內容",
            "expected": "升學建議\n詳細說明\n內容"
        },
        {
            "name": "項目符號",
            "input": "選項：\n- 選項1\n* 選項2\n• 選項3",
            "expected": "選項：\n• 選項1\n• 選項2\n• 選項3"
        },
        {
            "name": "綜合測試",
            "input": """🌟 **您好！**我是升學助手

## 升學建議

根據您的情況：
- 選項1：本地升學 😊
- 選項2：**內地保送** 🎓
* 選項3：海外留學 👍

請告訴我更多信息！💡""",
            "expected": """您好！我是升學助手

升學建議

根據您的情況：
• 選項1：本地升學
• 選項2：內地保送
• 選項3：海外留學

請告訴我更多信息！"""
        }
    ]
    
    print("=" * 60)
    print("文本清理測試")
    print("=" * 60)
    
    for i, test in enumerate(test_cases, 1):
        print(f"\n測試 {i}: {test['name']}")
        print("-" * 60)
        print(f"輸入: {repr(test['input'])}")
        
        result = TextCleaner.clean_for_app(test['input'])
        print(f"\n輸出: {repr(result)}")
        print(f"\n期望: {repr(test['expected'])}")
        
        # 檢查結果
        passed = result == test['expected']
        print(f"\n結果: {'✓ 通過' if passed else '✗ 失敗'}")
        
        if not passed:
            print("\n差異:")
            print(f"  實際長度: {len(result)}")
            print(f"  期望長度: {len(test['expected'])}")
    
    print("\n" + "=" * 60)
    print("測試完成")
    print("=" * 60)


if __name__ == "__main__":
    test_text_cleaner()

