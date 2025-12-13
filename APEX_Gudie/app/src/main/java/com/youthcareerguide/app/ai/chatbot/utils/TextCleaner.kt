package com.youthcareerguide.app.ai.chatbot.utils

/**
 * 文本清理工具 - 移除表情符號和Markdown格式符號
 * 讓APP界面更簡潔
 */
object TextCleaner {
    
    /**
     * 移除所有表情符號
     */
    fun removeEmojis(text: String): String {
        // Unicode表情符號範圍
        val emojiPattern = Regex(
            "[" +
            "\uD83C\uDF00-\uD83D\uDDFF" +  // 符號和象形文字
            "\uD83D\uDE00-\uD83D\uDE4F" +  // 表情符號
            "\uD83D\uDE80-\uD83D\uDEFF" +  // 交通和地圖符號
            "\uD83E\uDD00-\uD83E\uDDFF" +  // 補充符號
            "\u2702-\u27B0" +              // 裝飾符號
            "\u24C2-\uD83C\uDFF4" +        // 其他符號
            "]+",
            RegexOption.MULTILINE
        )
        return emojiPattern.replace(text, "")
    }
    
    /**
     * 移除Markdown粗體符號 **text** -> text
     */
    fun removeMarkdownBold(text: String): String {
        return text.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
    }
    
    /**
     * 移除Markdown標題符號 ## text -> text
     */
    fun removeMarkdownHeaders(text: String): String {
        return text.replace(Regex("^#{1,6}\\s+", RegexOption.MULTILINE), "")
    }
    
    /**
     * 轉換Markdown列表為簡單格式
     */
    fun removeMarkdownBullets(text: String): String {
        // - text 或 * text -> • text
        return text.replace(Regex("^[-*]\\s+", RegexOption.MULTILINE), "• ")
    }
    
    /**
     * 移除Markdown鏈接格式 [text](url) -> text
     */
    fun removeMarkdownLinks(text: String): String {
        return text.replace(Regex("\\[([^\\]]+)\\]\\([^)]+\\)"), "$1")
    }
    
    /**
     * 移除Markdown代碼塊符號
     */
    fun removeMarkdownCode(text: String): String {
        var result = text
        // 移除代碼塊標記 ```
        result = result.replace(Regex("```[a-z]*\\n"), "")
        result = result.replace("```", "")
        // 移除行內代碼標記 `text` -> text
        result = result.replace(Regex("`([^`]+)`"), "$1")
        return result
    }
    
    /**
     * 清理所有格式符號
     * 
     * @param text 原始文本
     * @param keepBullets 是否保留項目符號 •
     * @return 清理後的文本
     */
    fun cleanAll(text: String, keepBullets: Boolean = true): String {
        var result = text
        
        // 1. 移除表情符號
        result = removeEmojis(result)
        
        // 2. 移除Markdown粗體
        result = removeMarkdownBold(result)
        
        // 3. 移除Markdown標題
        result = removeMarkdownHeaders(result)
        
        // 4. 處理列表
        result = if (keepBullets) {
            removeMarkdownBullets(result)
        } else {
            // 完全移除列表符號
            result.replace(Regex("^[-*•]\\s+", RegexOption.MULTILINE), "")
        }
        
        // 5. 移除鏈接格式
        result = removeMarkdownLinks(result)
        
        // 6. 移除代碼塊
        result = removeMarkdownCode(result)
        
        // 7. 清理多餘的空行（保留最多一個空行）
        result = result.replace(Regex("\n\n\n+"), "\n\n")
        
        // 8. 清理行首行尾空格
        result = result.lines().joinToString("\n") { it.trim() }
        
        // 9. 清理多餘的空格
        result = result.replace(Regex(" +"), " ")
        
        return result.trim()
    }
    
    /**
     * 專為APP界面優化的清理函數
     * 移除表情符號和Markdown，但保留基本結構
     */
    fun cleanForApp(text: String): String {
        return cleanAll(text, keepBullets = true)
    }
}

