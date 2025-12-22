package com.youthcareerguide.app.ui.ai_assistant.data

import java.util.Date

/**
 * 聊天消息數據類
 */
data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Date,
    val isError: Boolean = false
)

