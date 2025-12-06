package com.youthcareerguide.core.network

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

/**
 * 百度千帆 AI API 客戶端
 * 
 * 🎯 用途：提供帶 Web Search 功能的 AI 對話能力
 * 
 * 💡 未來應用場景：
 * - 大學排名數據的實時獲取（利用 web_search 功能）
 * - AI 輔助的數據更新和驗證
 * - 其他需要實時網絡搜索的 AI 功能
 * 
 * ⚙️ 配置：API Key 在 app/src/main/res/values/strings.xml 中的 qianfan_api_key
 * 
 * 📚 官方文檔：https://qianfan.baidubce.com/
 */

// 百度千帆聊天消息
data class QianfanMessage(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

// 百度千帆請求 - 根據官方文檔格式
data class QianfanRequest(
    @Json(name = "model") val model: String = "ernie-4.5-turbo-128k", // 默认使用文心4.5Turbo模型（正確的模型名稱格式）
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
        fun create(apiKey: String): BaiduQianfanApi {
            val auth = Interceptor { chain ->
                val originalRequest = chain.request()
                
                if (apiKey.isEmpty()) {
                    android.util.Log.e("QianfanAPI", "🔴🔴🔴 CRITICAL ERROR: API 金鑰為空")
                    throw Exception("百度千帆 API 金鑰未設定")
                }
                
                android.util.Log.e("QianfanAPI", "🔴🔴🔴 ==== 千帆 API 請求 ====")
                android.util.Log.e("QianfanAPI", "🔴 API Key: ${apiKey.take(30)}... (長度: ${apiKey.length})")
                android.util.Log.e("QianfanAPI", "🔴 請求 URL: ${originalRequest.url}")
                android.util.Log.e("QianfanAPI", "🔴 請求方法: ${originalRequest.method}")
                
                // 根據官方文檔，只需要 Authorization: Bearer 頭部
                val req = originalRequest.newBuilder()
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .build()
                    
                android.util.Log.e("QianfanAPI", "🔴 已添加認證頭部")
                android.util.Log.e("QianfanAPI", "🔴 開始發送請求...")
                
                try {
                    val response = chain.proceed(req)
                    android.util.Log.e("QianfanAPI", "🔴 收到響應: HTTP ${response.code}")
                    
                    // 如果是錯誤響應，記錄響應體內容
                    if (!response.isSuccessful) {
                        val errorBody = response.body?.string()
                        android.util.Log.e("QianfanAPI", "🔴🔴🔴 HTTP ${response.code} 錯誤響應:")
                        android.util.Log.e("QianfanAPI", "   響應體: $errorBody")
                        
                        // 重新創建響應體，因為已經讀取過了
                        val contentType = response.body?.contentType()
                        val newBody = okhttp3.ResponseBody.create(contentType, errorBody ?: "")
                        response.newBuilder()
                            .body(newBody)
                            .build()
                    } else {
                        response
                    }
                } catch (e: Exception) {
                    android.util.Log.e("QianfanAPI", "🔴🔴🔴 請求失敗: ${e.message}", e)
                    throw e
                }
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(300, TimeUnit.SECONDS)  // 🚀 增加到5分鐘，處理大批量排名請求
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
