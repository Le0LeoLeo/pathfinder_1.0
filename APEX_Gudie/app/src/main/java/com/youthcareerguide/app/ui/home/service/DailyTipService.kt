package com.youthcareerguide.app.ui.home.service

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

/**
 * 每日小貼士服務 - 使用 DeepSeek API 生成職涯相關的小貼士
 */
class DailyTipService(private val context: Context) {
    
    companion object {
        private const val TAG = "DailyTipService"
        private const val DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions"
        private const val API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
        private const val PREFS_NAME = "daily_tip_prefs"
        private const val KEY_LAST_TIP = "last_tip"
        private const val KEY_LAST_DATE = "last_date"
        private const val KEY_CACHED_TIP = "cached_tip"
    }
    
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    /**
     * 獲取今日小貼士
     * 如果今天已經生成過，則返回緩存的小貼士
     * 否則調用 DeepSeek API 生成新的小貼士
     */
    suspend fun getTodayTip(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val today = getCurrentDate()
            val lastDate = prefs.getString(KEY_LAST_DATE, "")
            val cachedTip = prefs.getString(KEY_CACHED_TIP, "")
            
            // 如果今天已經生成過小貼士，直接返回緩存的
            if (lastDate == today && !cachedTip.isNullOrEmpty()) {
                Log.d(TAG, "返回緩存的小貼士: $cachedTip")
                return@withContext Result.success(cachedTip)
            }
            
            // 生成新的小貼士
            val newTip = generateTipWithDeepSeek()
            newTip.onSuccess { tip ->
                // 保存到緩存
                prefs.edit()
                    .putString(KEY_LAST_TIP, tip)
                    .putString(KEY_LAST_DATE, today)
                    .putString(KEY_CACHED_TIP, tip)
                    .apply()
                Log.d(TAG, "新小貼士已生成並緩存: $tip")
            }
            
            newTip
            
        } catch (e: Exception) {
            Log.e(TAG, "獲取小貼士失敗: ${e.message}")
            // 如果 API 調用失敗，嘗試返回緩存的小貼士
            val cachedTip = prefs.getString(KEY_CACHED_TIP, "")
            if (!cachedTip.isNullOrEmpty()) {
                Log.d(TAG, "API 失敗，返回緩存小貼士: $cachedTip")
                Result.success(cachedTip)
            } else {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 使用 DeepSeek API 生成小貼士
     */
    private suspend fun generateTipWithDeepSeek(): Result<String> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "開始調用 DeepSeek API 生成小貼士")
            
            val prompt = buildTipPrompt()
            Log.d(TAG, "生成小貼士的提示詞: $prompt")
            
            val requestBody = JSONObject().apply {
                put("model", "deepseek-chat")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", """
                            你是一位專業的職涯顧問，專門為年輕人提供實用的職涯建議。
                            請用簡潔、實用、鼓勵的語調提供職涯相關的小貼士。
                            回應應該控制在 50-80 字之間，便於閱讀和理解。
                        """.trimIndent())
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("max_tokens", 150)
                put("temperature", 0.8)
                put("stream", false)
            }
            
            val url = URL(DEEPSEEK_API_URL)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $API_KEY")
            connection.setRequestProperty("User-Agent", "CareerGuideApp/1.0")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            // 發送請求
            val outputStream = connection.outputStream
            val writer = outputStream.bufferedWriter()
            writer.write(requestBody.toString())
            writer.flush()
            writer.close()
            
            // 讀取響應
            val responseCode = connection.responseCode
            Log.d(TAG, "DeepSeek API 響應碼: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                Log.d(TAG, "DeepSeek API 響應: $response")
                
                val jsonResponse = JSONObject(response)
                val choices = jsonResponse.getJSONArray("choices")
                val firstChoice = choices.getJSONObject(0)
                val message = firstChoice.getJSONObject("message")
                val content = message.getString("content").trim()
                
                Log.d(TAG, "成功生成小貼士: $content")
                Result.success(content)
                
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.readText() ?: "未知錯誤"
                Log.e(TAG, "DeepSeek API 錯誤響應: $errorResponse")
                throw Exception("API 調用失敗，響應碼: $responseCode")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "DeepSeek API 調用異常: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 構建小貼士提示詞
     */
    private fun buildTipPrompt(): String {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeOfDay = when (currentHour) {
            in 6..11 -> "早上"
            in 12..17 -> "下午"
            in 18..22 -> "晚上"
            else -> "深夜"
        }
        
        val tips = listOf(
            "面試準備",
            "履歷撰寫",
            "職涯規劃",
            "技能提升",
            "人際關係",
            "時間管理",
            "學習方法",
            "職場溝通",
            "自我提升",
            "目標設定"
        )
        
        val randomTip = tips.random()
        
        return "請為我生成一個關於「$randomTip」的實用小貼士，適合${timeOfDay}閱讀。請用簡潔明瞭的語言，提供具體可行的建議。"
    }
    
    /**
     * 獲取當前日期字符串
     */
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
    
    /**
     * 強制刷新小貼士（用於測試或手動刷新）
     */
    suspend fun refreshTip(): Result<String> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "強制刷新小貼士")
            val newTip = generateTipWithDeepSeek()
            newTip.onSuccess { tip ->
                val today = getCurrentDate()
                prefs.edit()
                    .putString(KEY_LAST_TIP, tip)
                    .putString(KEY_LAST_DATE, today)
                    .putString(KEY_CACHED_TIP, tip)
                    .apply()
                Log.d(TAG, "小貼士已強制刷新並緩存: $tip")
            }
            newTip
        } catch (e: Exception) {
            Log.e(TAG, "強制刷新小貼士失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 獲取緩存的小貼士（同步方法）
     */
    fun getCachedTip(): String? {
        return prefs.getString(KEY_CACHED_TIP, null)
    }
    
    /**
     * 清除小貼士緩存
     */
    fun clearCache() {
        prefs.edit().clear().apply()
        Log.d(TAG, "小貼士緩存已清除")
    }
}
