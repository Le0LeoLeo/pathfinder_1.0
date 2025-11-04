package com.macau.university.chatbot.data.model

/**
 * 聊天消息数据模型
 */
data class Message(
    val id: String = java.util.UUID.randomUUID().toString(),
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestions: List<String>? = null // AI 建议的后续问题
)

/**
 * 聊天请求
 */
data class ChatRequest(
    val user_id: String,
    val message: String,
    val is_first_message: Boolean = false
)

/**
 * 用户配置文件
 */
data class UserProfile(
    val user_id: String,
    val name: String? = null,
    val preferences: Map<String, Any>? = null
)

/**
 * 聊天响应
 */
data class ChatResponse(
    val success: Boolean,
    val response: String,
    val profile: UserProfile? = null,
    val recommendations: List<String>? = null,
    val error: String? = null
)

