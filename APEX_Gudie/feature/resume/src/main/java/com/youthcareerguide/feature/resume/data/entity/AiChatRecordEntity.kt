package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * AI 聊天記錄實體類
 * 儲存用戶與 AI 的對話記錄
 */
@Entity(tableName = "ai_chat_records")
data class AiChatRecordEntity(
    @PrimaryKey
    val id: String,
    val resumeId: String?, // 關聯的履歷 ID
    val messageType: String, // 消息類型：user, ai
    val message: String, // 消息內容
    val timestamp: Date,
    val isProcessed: Boolean = false // 是否已處理
)
