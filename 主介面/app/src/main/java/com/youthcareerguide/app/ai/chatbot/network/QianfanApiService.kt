package com.youthcareerguide.app.ai.chatbot.network

import android.content.Context
import com.youthcareerguide.app.ai.chatbot.data.model.DeepSeekRequest
import com.youthcareerguide.app.ai.chatbot.data.model.DeepSeekResponse
import com.youthcareerguide.app.ai.chatbot.data.model.Message
import com.youthcareerguide.app.ai.chatbot.data.model.Choice
import com.youthcareerguide.app.ai.chatbot.data.model.Usage
import com.youthcareerguide.app.ai.chatbot.service.ChatHistoryContextBuilder
import com.youthcareerguide.core.data.model.ChatMessageEntity
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * 百度千帆 API 服務 - 使用文心 4.5 Turbo 模型
 * 替代原有的 DeepSeek API
 * 
 * 🌐 新功能：啟用 Web Search 聯網搜索
 * - 讓 AI 能夠獲取最新的升學資訊和時事
 * - 結合當前局勢為用戶提供更準確的建議
 * 
 * 💬 新功能：支援歷史上下文
 * - 支援多會話記憶模式
 * - 自動將歷史訊息注入 API 請求
 */
class QianfanApiService private constructor(private val context: Context) {
    
    companion object {
        private const val TAG = "QianfanApiService"
        private const val QIANFAN_API_URL = "https://qianfan.baidubce.com/v2/chat/completions"
        
        // 文心 4.5 Turbo 模型
        private const val MODEL_ERNIE_4_5_TURBO = "ernie-4.5-turbo-128k"
        
        // 🌐 是否啟用 Web Search 聯網搜索功能
        private const val ENABLE_WEB_SEARCH = true
        
        @Volatile
        private var instance: QianfanApiService? = null
        
        fun getInstance(context: Context): QianfanApiService {
            return instance ?: synchronized(this) {
                instance ?: QianfanApiService(context.applicationContext).also { instance = it }
            }
        }
    }
    
    private val qianfanApiKey: String by lazy {
        try {
            val resId = context.resources.getIdentifier("qianfan_api_key", "string", context.packageName)
            if (resId != 0) context.resources.getString(resId) else ""
        } catch (e: Exception) {
            Log.e(TAG, "獲取千帆 API Key 失敗", e)
            ""
        }
    }
    
    /**
     * 聊天完成請求（帶歷史上下文）- 使用文心 4.5 Turbo
     * 
     * 💬 新增：支援歷史訊息注入
     * 
     * @param systemPrompt 系統提示詞
     * @param currentMessage 當前用戶訊息
     * @param history 歷史訊息列表（可選）
     * @param temperature 溫度參數
     * @param maxTokens 最大輸出 Token 數
     */
    suspend fun chatCompletionWithHistory(
        systemPrompt: String,
        currentMessage: String,
        history: List<ChatMessageEntity> = emptyList(),
        temperature: Double = 0.7,
        maxTokens: Int = 800
    ): Response<DeepSeekResponse> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🚀 開始調用千帆 API (帶歷史上下文)")
            Log.d(TAG, "📊 ${ChatHistoryContextBuilder.buildContextSummary(history)}")
            
            if (qianfanApiKey.isEmpty()) {
                Log.e(TAG, "❌ 千帆 API Key 未配置")
                return@withContext Response.error(401, 
                    okhttp3.ResponseBody.create(null, "API Key 未配置"))
            }
            
            // 使用 ChatHistoryContextBuilder 構建訊息列表
            val messagesJson = ChatHistoryContextBuilder.buildApiMessagesJson(
                history = history,
                systemPrompt = systemPrompt,
                currentMessage = currentMessage,
                maxHistory = ChatHistoryContextBuilder.DEFAULT_MAX_HISTORY
            )
            
            // 構建請求數據
            val requestData = JSONObject().apply {
                put("model", MODEL_ERNIE_4_5_TURBO)
                put("messages", messagesJson)
                put("temperature", temperature)
                put("max_tokens", maxTokens)
                put("stream", false)
                
                // 🌐 啟用 Web Search 聯網搜索功能
                if (ENABLE_WEB_SEARCH) {
                    put("web_search", JSONObject().apply {
                        put("enable", true)
                    })
                    Log.d(TAG, "🌐 已啟用 Web Search 聯網搜索功能")
                }
            }
            
            Log.d(TAG, "📤 請求數據: ${requestData.toString().take(200)}...")
            
            // 發送請求並解析響應
            return@withContext sendRequest(requestData)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 千帆 API 調用異常", e)
            return@withContext Response.error(500,
                okhttp3.ResponseBody.create(null, e.message ?: "未知錯誤"))
        }
    }
    
    /**
     * 聊天完成請求 - 使用文心 4.5 Turbo
     * 保持與 DeepSeekApiService 相同的接口格式（向後兼容）
     */
    suspend fun chatCompletion(request: DeepSeekRequest): Response<DeepSeekResponse> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🚀 開始調用千帆 API (文心 4.5 Turbo)")
            
            if (qianfanApiKey.isEmpty()) {
                Log.e(TAG, "❌ 千帆 API Key 未配置")
                return@withContext Response.error(401, 
                    okhttp3.ResponseBody.create(null, "API Key 未配置"))
            }
            
            // 構建請求數據
            val requestData = JSONObject().apply {
                put("model", MODEL_ERNIE_4_5_TURBO)
                put("messages", JSONArray().apply {
                    request.messages.forEach { message ->
                        put(JSONObject().apply {
                            put("role", message.role)
                            put("content", message.content)
                        })
                    }
                })
                put("temperature", request.temperature)
                put("max_tokens", request.max_tokens)
                put("stream", false)
                
                // 🌐 啟用 Web Search 聯網搜索功能
                // 讓 AI 能夠獲取最新的升學資訊、政策變化和時事新聞
                // 結合當前局勢為用戶提供更準確、更及時的建議
                if (ENABLE_WEB_SEARCH) {
                    put("web_search", JSONObject().apply {
                        put("enable", true)
                        // 可選：指定搜索查詢（如果不指定，AI 會自動根據對話內容生成搜索查詢）
                        // put("search_query", "澳門升學 2025 最新政策")
                    })
                    Log.d(TAG, "🌐 已啟用 Web Search 聯網搜索功能")
                }
            }
            
            Log.d(TAG, "📤 請求數據: ${requestData.toString().take(200)}...")
            
            // 發送請求
            val connection = (URL(QIANFAN_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $qianfanApiKey")
                doOutput = true
                connectTimeout = 60000
                readTimeout = 120000
            }
            
            try {
                connection.outputStream.use { output ->
                    OutputStreamWriter(output, Charsets.UTF_8).use { writer ->
                        writer.write(requestData.toString())
                    }
                }
                
                val responseCode = connection.responseCode
                val responseBody = (if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream ?: connection.inputStream
                }).bufferedReader(Charsets.UTF_8).use { it.readText() }
                
                Log.d(TAG, "📥 響應碼: $responseCode")
                Log.d(TAG, "📄 響應內容: ${responseBody.take(300)}...")
                
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    Log.e(TAG, "❌ 千帆 API 請求失敗: HTTP $responseCode")
                    return@withContext Response.error(responseCode,
                        okhttp3.ResponseBody.create(null, responseBody))
                }
                
                // 解析響應
                val jsonResponse = JSONObject(responseBody)
                
                // 檢查錯誤
                if (jsonResponse.has("error_code")) {
                    val errorCode = jsonResponse.optInt("error_code")
                    val errorMsg = jsonResponse.optString("error_msg", "未知錯誤")
                    Log.e(TAG, "❌ 千帆 API 錯誤 (error_code=$errorCode): $errorMsg")
                    return@withContext Response.error(400,
                        okhttp3.ResponseBody.create(null, errorMsg))
                }
                
                // 解析成功響應
                val choices = jsonResponse.optJSONArray("choices")
                if (choices == null || choices.length() == 0) {
                    Log.e(TAG, "❌ 千帆 API 未返回任何回應")
                    return@withContext Response.error(500,
                        okhttp3.ResponseBody.create(null, "未返回任何回應"))
                }
                
                val messageObj = choices.getJSONObject(0).optJSONObject("message")
                val content = messageObj?.optString("content", "") ?: ""
                val finishReason = choices.getJSONObject(0).optString("finish_reason", "stop")
                
                // 解析 usage
                val usageObj = jsonResponse.optJSONObject("usage")
                val usage = Usage(
                    prompt_tokens = usageObj?.optInt("prompt_tokens", 0) ?: 0,
                    completion_tokens = usageObj?.optInt("completion_tokens", 0) ?: 0,
                    total_tokens = usageObj?.optInt("total_tokens", 0) ?: 0
                )
                
                // 構建響應對象
                val deepSeekResponse = DeepSeekResponse(
                    id = jsonResponse.optString("id", ""),
                    choices = listOf(
                        Choice(
                            message = Message(role = "assistant", content = content),
                            finish_reason = finishReason
                        )
                    ),
                    usage = usage
                )
                
                Log.d(TAG, "✅ 千帆 API (文心 4.5 Turbo) 調用成功")
                return@withContext Response.success(deepSeekResponse)
                
            } finally {
                connection.disconnect()
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 千帆 API 調用異常", e)
            return@withContext Response.error(500,
                okhttp3.ResponseBody.create(null, e.message ?: "未知錯誤"))
        }
    }
    
    /**
     * 發送 HTTP 請求並解析響應（內部方法）
     */
    private fun sendRequest(requestData: JSONObject): Response<DeepSeekResponse> {
        val connection = (URL(QIANFAN_API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $qianfanApiKey")
            doOutput = true
            connectTimeout = 60000
            readTimeout = 120000
        }
        
        try {
            connection.outputStream.use { output ->
                OutputStreamWriter(output, Charsets.UTF_8).use { writer ->
                    writer.write(requestData.toString())
                }
            }
            
            val responseCode = connection.responseCode
            val responseBody = (if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream ?: connection.inputStream
            }).bufferedReader(Charsets.UTF_8).use { it.readText() }
            
            Log.d(TAG, "📥 響應碼: $responseCode")
            Log.d(TAG, "📄 響應內容: ${responseBody.take(300)}...")
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                Log.e(TAG, "❌ 千帆 API 請求失敗: HTTP $responseCode")
                return Response.error(responseCode,
                    okhttp3.ResponseBody.create(null, responseBody))
            }
            
            // 解析響應
            val jsonResponse = JSONObject(responseBody)
            
            // 檢查錯誤
            if (jsonResponse.has("error_code")) {
                val errorCode = jsonResponse.optInt("error_code")
                val errorMsg = jsonResponse.optString("error_msg", "未知錯誤")
                Log.e(TAG, "❌ 千帆 API 錯誤 (error_code=$errorCode): $errorMsg")
                return Response.error(400,
                    okhttp3.ResponseBody.create(null, errorMsg))
            }
            
            // 解析成功響應
            val choices = jsonResponse.optJSONArray("choices")
            if (choices == null || choices.length() == 0) {
                Log.e(TAG, "❌ 千帆 API 未返回任何回應")
                return Response.error(500,
                    okhttp3.ResponseBody.create(null, "未返回任何回應"))
            }
            
            val messageObj = choices.getJSONObject(0).optJSONObject("message")
            val content = messageObj?.optString("content", "") ?: ""
            val finishReason = choices.getJSONObject(0).optString("finish_reason", "stop")
            
            // 解析 usage
            val usageObj = jsonResponse.optJSONObject("usage")
            val usage = Usage(
                prompt_tokens = usageObj?.optInt("prompt_tokens", 0) ?: 0,
                completion_tokens = usageObj?.optInt("completion_tokens", 0) ?: 0,
                total_tokens = usageObj?.optInt("total_tokens", 0) ?: 0
            )
            
            // 構建響應對象
            val deepSeekResponse = DeepSeekResponse(
                id = jsonResponse.optString("id", ""),
                choices = listOf(
                    Choice(
                        message = Message(role = "assistant", content = content),
                        finish_reason = finishReason
                    )
                ),
                usage = usage
            )
            
            Log.d(TAG, "✅ 千帆 API 調用成功")
            return Response.success(deepSeekResponse)
            
        } finally {
            connection.disconnect()
        }
    }
}

