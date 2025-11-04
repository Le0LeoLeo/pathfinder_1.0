package com.resumebuilder.ai.data.remote.api

import com.resumebuilder.ai.data.remote.model.DeepSeekRequest
import com.resumebuilder.ai.data.remote.model.DeepSeekResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * DeepSeek API接口
 */
interface DeepSeekApi {
    
    /**
     * 聊天补全
     */
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: DeepSeekRequest
    ): DeepSeekResponse
}

