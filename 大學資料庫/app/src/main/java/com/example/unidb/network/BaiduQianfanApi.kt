package com.example.unidb.network

import com.example.unidb.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// 百度千帆聊天消息
data class QianfanMessage(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

// 百度千帆請求 - 根據官方文檔格式
data class QianfanRequest(
    @Json(name = "model") val model: String = "deepseek-v3.1-250821",
    @Json(name = "messages") val messages: List<QianfanMessage>,
    @Json(name = "stream") val stream: Boolean = false,
    @Json(name = "temperature") val temperature: Double? = null,
    @Json(name = "max_tokens") val max_tokens: Int? = null,
    @Json(name = "web_search") val web_search: QianfanWebSearch? = null
)

// 百度千帆網路搜索配置
data class QianfanWebSearch(
    @Json(name = "enable") val enable: Boolean = true,
    @Json(name = "search_query") val search_query: String? = null
)

// 百度千帆使用統計
data class QianfanUsage(
    @Json(name = "prompt_tokens") val prompt_tokens: Int? = null,
    @Json(name = "completion_tokens") val completion_tokens: Int? = null,
    @Json(name = "total_tokens") val total_tokens: Int? = null
)

// 百度千帆選擇
data class QianfanChoice(
    @Json(name = "index") val index: Int? = null,
    @Json(name = "message") val message: QianfanMessage? = null,
    @Json(name = "finish_reason") val finish_reason: String? = null,
    @Json(name = "flag") val flag: Int? = null
)

// 百度千帆響應 - 根據官方文檔格式
data class QianfanResponse(
    @Json(name = "id") val id: String? = null,
    @Json(name = "object") val `object`: String? = null,
    @Json(name = "created") val created: Long? = null,
    @Json(name = "model") val model: String? = null,
    @Json(name = "choices") val choices: List<QianfanChoice>? = null,
    @Json(name = "usage") val usage: QianfanUsage? = null,
    @Json(name = "error_code") val error_code: Int? = null,
    @Json(name = "error_msg") val error_msg: String? = null
) {
    // 獲取實際內容的便利方法
    fun getContent(): String {
        return choices?.firstOrNull()?.message?.content ?: ""
    }
    
    // 檢查是否有錯誤
    fun hasError(): Boolean {
        return error_code != null && error_code != 0
    }
    
    // 獲取錯誤信息
    fun getErrorMessage(): String {
        return error_msg ?: "未知錯誤"
    }
}

// 百度千帆 API 接口 - 根據官方文檔
interface BaiduQianfanApi {
    @Headers("Content-Type: application/json")
    @POST("v2/chat/completions")
    suspend fun chat(@Body body: QianfanRequest): QianfanResponse

    companion object {
        fun create(): BaiduQianfanApi {
            val auth = Interceptor { chain ->
                val originalRequest = chain.request()
                val apiKey = BuildConfig.BAIDU_QIANFAN_API_KEY
                
                if (apiKey.isEmpty()) {
                    throw Exception("百度千帆 API 金鑰未設定")
                }
                
                android.util.Log.d("QianfanAPI", "使用 API Key: ${apiKey.take(30)}...")
                android.util.Log.d("QianfanAPI", "請求 URL: ${originalRequest.url}")
                
                // 根據官方文檔，只需要 Authorization: Bearer 頭部
                val req = originalRequest.newBuilder()
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .build()
                    
                android.util.Log.d("QianfanAPI", "添加認證頭: Bearer ${apiKey.take(30)}...")
                chain.proceed(req)
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)  // 增加到2分鐘
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(auth)
                .build()

            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl("https://qianfan.baidubce.com/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(BaiduQianfanApi::class.java)
        }
    }
}