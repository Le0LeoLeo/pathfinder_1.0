package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 💬 聊天會話實體 (Chat Session Entity)
 * 
 * 用於儲存 AI 助手的對話會話記錄，類似 ChatGPT 的會話管理
 * 每個會話可以包含多條訊息，支援四種 AI 人設類型
 * 
 * @property id 會話唯一識別碼 (UUID)
 * @property title 會話標題（自動生成或用戶自訂）
 * @property assistantType AI 助手類型（升學/面試/職涯/心理）
 * @property createdAt 創建時間戳
 * @property updatedAt 最後更新時間戳（用於排序）
 * @property messageCount 訊息數量（用於快速顯示）
 * @property lastMessagePreview 最後一條訊息預覽（用於列表顯示）
 */
@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    
    val title: String = "新對話",
    
    val assistantType: AssistantTypeDb = AssistantTypeDb.EDUCATION,
    
    val createdAt: Long = System.currentTimeMillis(),
    
    val updatedAt: Long = System.currentTimeMillis(),
    
    val messageCount: Int = 0,
    
    val lastMessagePreview: String = ""
)

/**
 * 🎭 AI 助手類型枚舉（資料庫版本）
 * 
 * 對應 app 模組中的 AssistantType，用於資料庫儲存
 */
enum class AssistantTypeDb {
    /** 📚 升學諮詢 - 專業升學顧問 */
    EDUCATION,
    
    /** 🎤 模擬面試 - 面試官角色 */
    INTERVIEW,
    
    /** 💼 職涯規劃 - 職涯導師 */
    CAREER,
    
    /** 🧠 心理輔導 - 心理諮詢師 */
    PSYCHOLOGY;
    
    companion object {
        /**
         * 從 chat_type 字串轉換為 AssistantTypeDb
         */
        fun fromChatType(chatType: String?): AssistantTypeDb {
            return when (chatType) {
                "university" -> EDUCATION
                "interview" -> INTERVIEW
                "career_planning" -> CAREER
                "career" -> PSYCHOLOGY
                else -> EDUCATION
            }
        }
        
        /**
         * 獲取顯示名稱（繁體中文）
         */
        fun getDisplayName(type: AssistantTypeDb): String {
            return when (type) {
                EDUCATION -> "升學諮詢"
                INTERVIEW -> "模擬面試"
                CAREER -> "職涯規劃"
                PSYCHOLOGY -> "心理輔導"
            }
        }
        
        /**
         * 獲取圖標表情符號
         */
        fun getIconEmoji(type: AssistantTypeDb): String {
            return when (type) {
                EDUCATION -> "📚"
                INTERVIEW -> "🎤"
                CAREER -> "💼"
                PSYCHOLOGY -> "🧠"
            }
        }
    }
}

