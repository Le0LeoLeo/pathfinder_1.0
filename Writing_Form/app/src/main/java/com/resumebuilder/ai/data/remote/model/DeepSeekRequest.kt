package com.resumebuilder.ai.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * DeepSeek API请求
 */
data class DeepSeekRequest(
    val model: String = "deepseek-chat",
    val messages: List<Message>,
    val temperature: Float = 0.7f,
    
    @SerializedName("max_tokens")
    val maxTokens: Int = 4000,
    
    val stream: Boolean = false
) {
    data class Message(
        val role: String,  // "system", "user", "assistant"
        val content: String
    )
}

