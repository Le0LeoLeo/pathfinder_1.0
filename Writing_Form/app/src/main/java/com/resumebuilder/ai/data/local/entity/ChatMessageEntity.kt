package com.resumebuilder.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * AI聊天消息实体
 */
@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val resumeId: Long? = null, // 关联的履历ID
    val message: String,
    val isUser: Boolean, // true=用户消息, false=AI回复
    val timestamp: Long = System.currentTimeMillis()
)

