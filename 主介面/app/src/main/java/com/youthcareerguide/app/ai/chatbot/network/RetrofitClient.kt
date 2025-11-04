package com.youthcareerguide.app.ai.chatbot.network

/**
 * RetrofitClient - 已弃用，请使用 DeepSeekApiService.create()
 * 
 * 新的使用方式：
 * val apiService = DeepSeekApiService.create()
 */
@Deprecated(
    message = "使用 DeepSeekApiService.create() 代替",
    replaceWith = ReplaceWith("DeepSeekApiService.create()", "com.youthcareerguide.app.ai.chatbot.network.DeepSeekApiService")
)
object RetrofitClient {
    
    fun getDeepSeekApiService(): DeepSeekApiService {
        return DeepSeekApiService.create()
    }
}

