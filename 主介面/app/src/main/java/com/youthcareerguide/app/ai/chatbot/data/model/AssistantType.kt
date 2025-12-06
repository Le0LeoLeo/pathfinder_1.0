package com.youthcareerguide.app.ai.chatbot.data.model

/**
 * AI 助手類型枚舉
 * 定義四種不同人設的 AI 助手
 * 
 * 每種類型有完全不同的「靈魂」：
 * - 語氣風格
 * - 回應格式
 * - 關注重點
 */
enum class AssistantType(
    val chatType: String,
    val displayNameZhTw: String,
    val displayNameZhCn: String,
    val iconEmoji: String
) {
    /**
     * 升學咨詢 - 教育顧問
     * 特色：數據驅動、客觀、條理清晰、資訊百科
     */
    EDUCATION(
        chatType = "university",
        displayNameZhTw = "升學諮詢",
        displayNameZhCn = "升学咨询",
        iconEmoji = "🎓"
    ),
    
    /**
     * 模擬面試 - 面試官
     * 特色：嚴肅、高壓、角色扮演、反饋犀利
     */
    INTERVIEW(
        chatType = "interview",
        displayNameZhTw = "模擬面試",
        displayNameZhCn = "模拟面试",
        iconEmoji = "🎤"
    ),
    
    /**
     * 職涯規劃 - 職涯導師
     * 特色：宏觀視野、戰略性、啟發性、長期主義
     */
    CAREER(
        chatType = "career_planning",
        displayNameZhTw = "職涯規劃",
        displayNameZhCn = "职涯规划",
        iconEmoji = "🗺️"
    ),
    
    /**
     * 心理輔導 - 心理陪伴夥伴
     * 特色：溫柔、同理心、傾聽者、低壓
     */
    PSYCHOLOGY(
        chatType = "career",  // 原本的 career 卡片改為心理輔導
        displayNameZhTw = "心理輔導",
        displayNameZhCn = "心理辅导",
        iconEmoji = "🧸"
    );
    
    companion object {
        /**
         * 根據 chat_type 參數獲取對應的助手類型
         */
        fun fromChatType(chatType: String?): AssistantType {
            return values().find { it.chatType == chatType } ?: EDUCATION
        }
    }
}

