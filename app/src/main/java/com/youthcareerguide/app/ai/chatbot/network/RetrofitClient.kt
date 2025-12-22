package com.youthcareerguide.app.ai.chatbot.network

import android.content.Context

/**
 * RetrofitClient - 已弃用，请使用 QianfanApiService.getInstance(context)
 * 
 * 新的使用方式：
 * val apiService = QianfanApiService.getInstance(context)
 * 
 * AI 助手現已使用百度千帆 API (文心 4.5 Turbo) 替代 DeepSeek
 */
@Deprecated(
    message = "使用 QianfanApiService.getInstance(context) 代替",
    replaceWith = ReplaceWith("QianfanApiService.getInstance(context)", "com.youthcareerguide.app.ai.chatbot.network.QianfanApiService")
)
object RetrofitClient {
    
    @Deprecated("使用 QianfanApiService.getInstance(context) 代替")
    fun getDeepSeekApiService(): DeepSeekApiService {
        return DeepSeekApiService.create()
    }
    
    /**
     * 獲取千帆 API 服務（文心 4.5 Turbo）
     */
    fun getQianfanApiService(context: Context): QianfanApiService {
        return QianfanApiService.getInstance(context)
    }
}

