package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 💬 聊天訊息實體 (Chat Message Entity)
 * 
 * 用於儲存 AI 助手對話中的每條訊息
 * 與 ChatSessionEntity 形成一對多關係
 * 
 * @property id 訊息唯一識別碼 (UUID)
 * @property sessionId 所屬會話 ID（外鍵）
 * @property role 訊息角色（USER / ASSISTANT）
 * @property content 訊息內容
 * @property timestamp 訊息時間戳
 * @property isError 是否為錯誤訊息
 * @property metadata 額外元數據（JSON 格式，可選）
 */
@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE  // 刪除會話時自動刪除相關訊息
        )
    ],
    indices = [
        Index(value = ["sessionId"]),  // 加速按會話查詢
        Index(value = ["timestamp"])   // 加速按時間排序
    ]
)
data class ChatMessageEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    
    val sessionId: String,
    
    val role: MessageRole = MessageRole.USER,
    
    val content: String,
    
    val timestamp: Long = System.currentTimeMillis(),
    
    val isError: Boolean = false,
    
    val metadata: String? = null
)

/**
 * 📨 訊息角色枚舉
 * 
 * 用於區分用戶訊息和 AI 助手回覆
 */
enum class MessageRole {
    /** 👤 用戶訊息 */
    USER,
    
    /** 🤖 AI 助手回覆 */
    ASSISTANT,
    
    /** ⚙️ 系統訊息（如歡迎語） */
    SYSTEM;
    
    companion object {
        /**
         * 從布爾值轉換（用於兼容舊代碼）
         */
        fun fromIsUser(isFromUser: Boolean): MessageRole {
            return if (isFromUser) USER else ASSISTANT
        }
        
        /**
         * 轉換為 API 請求格式
         */
        fun toApiRole(role: MessageRole): String {
            return when (role) {
                USER -> "user"
                ASSISTANT -> "assistant"
                SYSTEM -> "system"
            }
        }
    }
}

/**
 * 📦 會話與訊息的組合數據類
 * 
 * 用於一次性查詢會話及其所有訊息
 */
data class ChatSessionWithMessages(
    val session: ChatSessionEntity,
    val messages: List<ChatMessageEntity>
)

