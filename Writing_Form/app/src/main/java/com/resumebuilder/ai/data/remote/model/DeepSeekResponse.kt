package com.resumebuilder.ai.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * DeepSeek API响应
 */
data class DeepSeekResponse(
    val id: String,
    val model: String,
    val choices: List<Choice>,
    val usage: Usage,
    
    @SerializedName("created")
    val created: Long,
    
    // 错误信息
    val error: ErrorDetail? = null
) {
    data class Choice(
        val index: Int,
        val message: Message,
        
        @SerializedName("finish_reason")
        val finishReason: String
    ) {
        data class Message(
            val role: String,
            val content: String
        )
    }
    
    data class Usage(
        @SerializedName("prompt_tokens")
        val promptTokens: Int,
        
        @SerializedName("completion_tokens")
        val completionTokens: Int,
        
        @SerializedName("total_tokens")
        val totalTokens: Int
    )
    
    data class ErrorDetail(
        val message: String,
        val type: String,
        val code: String?
    )
    
    /**
     * 获取AI回复内容
     */
    fun getContent(): String? {
        return choices.firstOrNull()?.message?.content
    }
}

