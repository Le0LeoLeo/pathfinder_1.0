package com.youthcareerguide.app.ai.chatbot.data.model

/**
 * AI 聊天請求模型
 * 用於百度千帆 API (文心 4.5 Turbo)
 */
data class DeepSeekRequest(
    val model: String = "ernie-4.5-turbo-128k",  // 文心 4.5 Turbo 模型
    val messages: List<Message>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 1000
)

data class Message(
    val role: String, // "user" or "assistant" or "system"
    val content: String
)

data class DeepSeekResponse(
    val id: String,
    val choices: List<Choice>,
    val usage: Usage
)

data class Choice(
    val message: Message,
    val finish_reason: String
)

data class Usage(
    val prompt_tokens: Int,
    val completion_tokens: Int,
    val total_tokens: Int
)

