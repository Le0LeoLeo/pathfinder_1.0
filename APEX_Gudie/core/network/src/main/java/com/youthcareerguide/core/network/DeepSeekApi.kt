package com.youthcareerguide.core.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * DeepSeek API 服務
 * 用於與 DeepSeek AI 進行交互，分析和總結大學資訊
 */
interface DeepSeekApi {
    
    @POST("v1/chat/completions")
    suspend fun chat(@Body request: DeepSeekRequest): DeepSeekResponse
    
    companion object {
        private const val BASE_URL = "https://api.deepseek.com/"
        
        /**
         * 創建 DeepSeek API 實例
         * @param apiKey DeepSeek API 金鑰
         */
        fun create(apiKey: String): DeepSeekApi {
            val authInterceptor = Interceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Authorization", "Bearer $apiKey")
                    .header("Content-Type", "application/json")
                    .method(original.method, original.body)
                    .build()
                chain.proceed(request)
            }
            
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            
            val client = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
            
            return retrofit.create(DeepSeekApi::class.java)
        }
    }
}

/**
 * DeepSeek API 請求
 */
@JsonClass(generateAdapter = true)
data class DeepSeekRequest(
    val model: String = "deepseek-chat", // 使用 DeepSeek 的對話模型
    val messages: List<DeepSeekMessage>,
    val temperature: Double = 0.7,
    @Json(name = "max_tokens") val maxTokens: Int? = null,
    val stream: Boolean = false
)

/**
 * DeepSeek 消息
 */
@JsonClass(generateAdapter = true)
data class DeepSeekMessage(
    val role: String, // system, user, assistant
    val content: String
)

/**
 * DeepSeek API 響應
 */
@JsonClass(generateAdapter = true)
data class DeepSeekResponse(
    val id: String? = null,
    val model: String? = null,
    val choices: List<DeepSeekChoice>? = null,
    val usage: DeepSeekUsage? = null,
    val error: DeepSeekError? = null
) {
    fun hasError(): Boolean = error != null
    
    fun getErrorMessage(): String = error?.message ?: "未知錯誤"
    
    fun getContent(): String {
        return choices?.firstOrNull()?.message?.content ?: ""
    }
}

/**
 * DeepSeek 選擇
 */
@JsonClass(generateAdapter = true)
data class DeepSeekChoice(
    val index: Int,
    val message: DeepSeekMessage,
    @Json(name = "finish_reason") val finishReason: String?
)

/**
 * DeepSeek 使用統計
 */
@JsonClass(generateAdapter = true)
data class DeepSeekUsage(
    @Json(name = "prompt_tokens") val promptTokens: Int,
    @Json(name = "completion_tokens") val completionTokens: Int,
    @Json(name = "total_tokens") val totalTokens: Int
)

/**
 * DeepSeek 錯誤
 */
@JsonClass(generateAdapter = true)
data class DeepSeekError(
    val message: String,
    val type: String? = null,
    val code: String? = null
)
