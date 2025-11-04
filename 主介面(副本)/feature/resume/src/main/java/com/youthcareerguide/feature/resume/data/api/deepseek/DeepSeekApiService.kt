package com.youthcareerguide.feature.resume.data.api.deepseek

import retrofit2.Response
import retrofit2.http.*

/**
 * DeepSeek AI API 接口
 */
interface DeepSeekApiService {
    
    /**
     * 聊天對話
     */
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequest
    ): Response<ChatCompletionResponse>
}
