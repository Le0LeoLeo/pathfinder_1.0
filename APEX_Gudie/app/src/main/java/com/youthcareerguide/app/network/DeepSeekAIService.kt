package com.youthcareerguide.app.network

import com.youthcareerguide.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONArray
import org.json.JSONObject
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepSeekAIService @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    
    companion object {
        // 🔥 從 BuildConfig 讀取 API Key
        private fun getApiKey(): String {
            return try {
                val buildConfigClass = Class.forName("com.youthcareerguide.app.BuildConfig")
                val deepSeekApiKeyField = buildConfigClass.getField("DEEPSEEK_API_KEY")
                val key = deepSeekApiKeyField.get(null) as? String
                if (!key.isNullOrBlank()) {
                    android.util.Log.d("DeepSeekAIService", "✅ 使用 BuildConfig 中的 DEEPSEEK_API_KEY")
                    key
                } else {
                    android.util.Log.w("DeepSeekAIService", "⚠️ BuildConfig.DEEPSEEK_API_KEY 為空，請在 local.properties 中配置")
                    ""
                }
            } catch (e: Exception) {
                android.util.Log.w("DeepSeekAIService", "⚠️ 無法讀取 BuildConfig.DEEPSEEK_API_KEY: ${e.message}")
                ""
            }
        }
        private const val BASE_URL = "https://api.deepseek.com/v1/chat/completions"
    }
    
    suspend fun extractStructuredData(text: String, dataType: String): Map<String, String> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = buildPrompt(text, dataType)
                val response = callDeepSeekAPI(prompt)
                
                if (response != null) {
                    parseAIResponse(response) ?: getSimulatedResult(dataType)
                } else {
                    // API調用失敗，返回模擬結果
                    getSimulatedResult(dataType)
                }
            } catch (e: Exception) {
                println("❌ AI處理失敗: ${e.message}")
                // 返回模擬結果用於測試
                getSimulatedResult(dataType)
            }
        }
    }
    
    suspend fun generateResumeSection(dataList: List<Map<String, String>>, sectionType: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = buildResumeSectionPrompt(dataList, sectionType)
                val response = callDeepSeekAPI(prompt)
                
                response ?: getSimulatedResumeSection(dataList, sectionType)
            } catch (e: Exception) {
                println("❌ 履歷生成失敗: ${e.message}")
                getSimulatedResumeSection(dataList, sectionType)
            }
        }
    }
    
    private fun buildPrompt(text: String, dataType: String): String {
        val prompts = mapOf(
            "certificate" to """
請從以下證書文字中提取關鍵信息，並以JSON格式返回：
{
    "name": "證書名稱",
    "organization": "發證單位", 
    "date": "取得時間",
    "details": "成績/等級/相關細節"
}

文字內容：
$text

請只返回JSON格式，不要其他說明文字。
            """.trimIndent(),
            
            "award" to """
請從以下獎項文字中提取關鍵信息，並以JSON格式返回：
{
    "name": "獎項名稱",
    "organization": "頒獎單位",
    "date": "獲獎時間", 
    "details": "成績/等級/相關細節"
}

文字內容：
$text

請只返回JSON格式，不要其他說明文字。
            """.trimIndent(),
            
            "volunteer" to """
請從以下義工服務文字中提取關鍵信息，並以JSON格式返回：
{
    "organization": "機構名稱",
    "activity": "活動名稱",
    "date": "服務時間",
    "hours": "服務時數",
    "description": "服務內容描述"
}

文字內容：
$text

請只返回JSON格式，不要其他說明文字。
            """.trimIndent(),
            
            "grade_report" to """
請從以下成績單文字中提取關鍵信息，並以JSON格式返回：
{
    "grade_level": "年級 (高一/高二/高三)",
    "semester": "學期",
    "gpa": "總平均",
    "rank": "排名"
}

文字內容：
$text

請只返回JSON格式，不要其他說明文字。
            """.trimIndent()
        )
        
        return prompts[dataType] ?: "請提取文字中的關鍵信息：\n$text"
    }
    
    private fun buildResumeSectionPrompt(dataList: List<Map<String, String>>, sectionType: String): String {
        val dataJson = JSONArray(dataList).toString(2)
        
        val prompts = mapOf(
            "certificate" to """
請根據以下證書資料，生成專業的履歷證書章節內容，使用繁體中文：

證書資料：
$dataJson

請生成格式化的履歷內容，包含：
1. 章節標題
2. 每個證書的詳細描述
3. 突出重要成就和技能

請使用專業的履歷寫作風格。
            """.trimIndent(),
            
            "award" to """
請根據以下獎項資料，生成專業的履歷獎項章節內容，使用繁體中文：

獎項資料：
$dataJson

請生成格式化的履歷內容，包含：
1. 章節標題  
2. 每個獎項的詳細描述
3. 突出競爭力和成就

請使用專業的履歷寫作風格。
            """.trimIndent(),
            
            "volunteer" to """
請根據以下義工服務資料，生成專業的履歷義工章節內容，使用繁體中文：

義工資料：
$dataJson

請生成格式化的履歷內容，包含：
1. 章節標題
2. 每項服務的詳細描述  
3. 突出社會責任感和團隊合作能力

請使用專業的履歷寫作風格。
            """.trimIndent(),
            
            "grade_report" to """
請根據以下學業成績資料，生成專業的履歷學業成就章節內容，使用繁體中文：

成績資料：
$dataJson

請生成格式化的履歷內容，包含：
1. 章節標題
2. 學業表現總結
3. 突出學術能力和成長軌跡

請使用專業的履歷寫作風格。
            """.trimIndent()
        )
        
        return prompts[sectionType] ?: "請生成履歷章節內容：\n$dataJson"
    }
    
    /**
     * 調用 DeepSeek API，帶有重試機制和詳細錯誤處理
     * 
     * @param prompt 提示詞
     * @param maxRetries 最大重試次數，默認3次
     * @return API響應內容，失敗返回null
     */
    private suspend fun callDeepSeekAPI(prompt: String, maxRetries: Int = 3): String? {
        val apiKey = getApiKey()
        if (apiKey.isBlank()) {
            android.util.Log.e("DeepSeekAIService", "❌ API Key 未配置，無法調用 API")
            return null
        }
        
        var retryCount = 0
        var lastException: Exception? = null
        
        while (retryCount < maxRetries) {
            try {
                val jsonBody = JSONObject().apply {
                    put("model", "deepseek-chat")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.1)
                    put("max_tokens", 1000)
                }
                
                val requestBody = RequestBody.create(
                    "application/json".toMediaType(),
                    jsonBody.toString()
                )
                
                // 創建帶超時的請求
                val request = Request.Builder()
                    .url(BASE_URL)
                    .post(requestBody)
                    .addHeader("Authorization", "Bearer $apiKey")
                    .addHeader("Content-Type", "application/json")
                    .build()
                
                // 執行請求（OkHttpClient 應該已經配置了超時）
                val response = okHttpClient.newCall(request).execute()
                val responseBody = response.body?.string()
                
                when {
                    response.isSuccessful && responseBody != null -> {
                        val jsonResponse = JSONObject(responseBody)
                        if (jsonResponse.has("choices")) {
                            val choices = jsonResponse.getJSONArray("choices")
                            if (choices.length() > 0) {
                                val firstChoice = choices.getJSONObject(0)
                                val message = firstChoice.getJSONObject("message")
                                val content = message.getString("content")
                                if (BuildConfig.DEBUG) {
                                    android.util.Log.d("DeepSeekAIService", "✅ AI回應成功: ${content.length} 字符")
                                }
                                return content
                            }
                        }
                        android.util.Log.w("DeepSeekAIService", "⚠️ AI回應格式錯誤: $responseBody")
                        return null
                    }
                    response.code == 401 -> {
                        // API密钥錯誤，不重試
                        android.util.Log.e("DeepSeekAIService", "❌ API密钥無效 (401)")
                        return null
                    }
                    response.code == 429 -> {
                        // 速率限制，等待後重試
                        if (retryCount < maxRetries - 1) {
                            val waitTime = 2000L * (retryCount + 1) // 指數退避
                            android.util.Log.w("DeepSeekAIService", "⚠️ 速率限制 (429)，等待 ${waitTime}ms 後重試 (${retryCount + 1}/$maxRetries)")
                            kotlinx.coroutines.delay(waitTime)
                            retryCount++
                            continue
                        } else {
                            android.util.Log.e("DeepSeekAIService", "❌ 速率限制，已重試 $maxRetries 次")
                            return null
                        }
                    }
                    response.code == 500 || response.code == 502 || response.code == 503 -> {
                        // 服務器錯誤，可以重試
                        if (retryCount < maxRetries - 1) {
                            val waitTime = 1000L * (retryCount + 1)
                            android.util.Log.w("DeepSeekAIService", "⚠️ 服務器錯誤 (${response.code})，等待 ${waitTime}ms 後重試 (${retryCount + 1}/$maxRetries)")
                            kotlinx.coroutines.delay(waitTime)
                            retryCount++
                            continue
                        } else {
                            android.util.Log.e("DeepSeekAIService", "❌ 服務器錯誤 (${response.code})，已重試 $maxRetries 次: $responseBody")
                            return null
                        }
                    }
                    else -> {
                        android.util.Log.e("DeepSeekAIService", "❌ API請求失敗: ${response.code} - $responseBody")
                        return null
                    }
                }
            } catch (e: java.net.SocketTimeoutException) {
                lastException = e
                if (retryCount < maxRetries - 1) {
                    val waitTime = 1000L * (retryCount + 1)
                    android.util.Log.w("DeepSeekAIService", "⚠️ 請求超時，等待 ${waitTime}ms 後重試 (${retryCount + 1}/$maxRetries)")
                    kotlinx.coroutines.delay(waitTime)
                    retryCount++
                } else {
                    android.util.Log.e("DeepSeekAIService", "❌ 請求超時，已重試 $maxRetries 次", e)
                    return null
                }
            } catch (e: java.net.UnknownHostException) {
                // 網絡連接問題，不重試
                android.util.Log.e("DeepSeekAIService", "❌ 網絡連接失敗，請檢查網絡設置", e)
                return null
            } catch (e: Exception) {
                lastException = e
                if (retryCount < maxRetries - 1) {
                    val waitTime = 1000L * (retryCount + 1)
                    android.util.Log.w("DeepSeekAIService", "⚠️ API調用異常: ${e.message}，等待 ${waitTime}ms 後重試 (${retryCount + 1}/$maxRetries)", e)
                    kotlinx.coroutines.delay(waitTime)
                    retryCount++
                } else {
                    android.util.Log.e("DeepSeekAIService", "❌ API調用異常，已重試 $maxRetries 次: ${e.message}", e)
                    return null
                }
            }
        }
        
        android.util.Log.e("DeepSeekAIService", "❌ API調用失敗，已重試 $maxRetries 次", lastException)
        return null
    }
    
    private fun parseAIResponse(response: String): Map<String, String>? {
        return try {
            // 嘗試提取JSON部分
            val jsonPattern = Pattern.compile("\\{[^{}]*(?:\\{[^{}]*\\}[^{}]*)*\\}")
            val matcher = jsonPattern.matcher(response)
            
            while (matcher.find()) {
                val jsonText = matcher.group()
                try {
                    val jsonObject = JSONObject(jsonText)
                    val result = mutableMapOf<String, String>()
                    
                    jsonObject.keys().forEach { key ->
                        result[key] = jsonObject.getString(key)
                    }
                    
                    if (result.isNotEmpty()) {
                        println("✅ AI解析成功: $result")
                        return result
                    }
                } catch (e: Exception) {
                    continue
                }
            }
            
            // 如果沒找到有效JSON，嘗試修復
            val startIndex = response.indexOf('{')
            val endIndex = response.lastIndexOf('}')
            
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                val potentialJson = response.substring(startIndex, endIndex + 1)
                try {
                    val jsonObject = JSONObject(potentialJson)
                    val result = mutableMapOf<String, String>()
                    
                    jsonObject.keys().forEach { key ->
                        result[key] = jsonObject.getString(key)
                    }
                    
                    return result
                } catch (e: Exception) {
                    println("❌ JSON修復失敗: ${e.message}")
                }
            }
            
            null
        } catch (e: Exception) {
            println("❌ AI回應解析失敗: ${e.message}")
            null
        }
    }
    
    private fun getSimulatedResult(dataType: String): Map<String, String> {
        return when (dataType) {
            "certificate" -> mapOf(
                "name" to "Python程式設計基礎課程",
                "organization" to "台灣程式設計學會",
                "date" to "2024年3月15日",
                "details" to "優秀 (90分)"
            )
            "award" -> mapOf(
                "name" to "第十五屆全國高中生程式設計競賽 個人組 第三名",
                "organization" to "教育部資訊教育推廣中心",
                "date" to "2024年5月20日",
                "details" to "個人組第三名"
            )
            "volunteer" -> mapOf(
                "organization" to "台北市愛心基金會",
                "activity" to "老人院照護服務",
                "date" to "2024年1月-2024年6月",
                "hours" to "120小時",
                "description" to "協助老人院日常照護、陪伴聊天、協助用餐"
            )
            "grade_report" -> mapOf(
                "grade_level" to "高二",
                "semester" to "111學年度第2學期",
                "gpa" to "88.5分",
                "rank" to "班級第5名，年級第15名"
            )
            else -> emptyMap()
        }
    }
    
    private fun getSimulatedResumeSection(dataList: List<Map<String, String>>, sectionType: String): String {
        if (dataList.isEmpty()) return ""
        
        return when (sectionType) {
            "certificate" -> formatCertificateSection(dataList)
            "award" -> formatAwardSection(dataList)
            "volunteer" -> formatVolunteerSection(dataList)
            "grade_report" -> formatGradeSection(dataList)
            else -> ""
        }
    }
    
    private fun formatCertificateSection(certificates: List<Map<String, String>>): String {
        val formatted = certificates.map { cert ->
            """
### ${cert["name"] ?: "未知證書"}
**發證機構：** ${cert["organization"] ?: "未知機構"}  
**取得日期：** ${cert["date"] ?: "未知日期"}  
**成績表現：** ${cert["details"] ?: "無詳細資訊"}
            """.trimIndent()
        }
        
        return "## 專業證書與認證\n\n${formatted.joinToString("\n\n")}"
    }
    
    private fun formatAwardSection(awards: List<Map<String, String>>): String {
        val formatted = awards.map { award ->
            """
### ${award["name"] ?: "未知獎項"}
**主辦單位：** ${award["organization"] ?: "未知單位"}  
**獲獎日期：** ${award["date"] ?: "未知日期"}  
**獲獎成績：** ${award["details"] ?: "無詳細資訊"}
            """.trimIndent()
        }
        
        return "## 競賽獲獎與榮譽\n\n${formatted.joinToString("\n\n")}"
    }
    
    private fun formatVolunteerSection(volunteers: List<Map<String, String>>): String {
        val formatted = volunteers.map { vol ->
            """
### ${vol["organization"] ?: "未知機構"} - ${vol["activity"] ?: "未知活動"}
**服務期間：** ${vol["date"] ?: "未知期間"}  
**服務時數：** ${vol["hours"] ?: "未知時數"}  
**服務內容：** ${vol["description"] ?: "無詳細描述"}
            """.trimIndent()
        }
        
        return "## 志願服務經驗\n\n${formatted.joinToString("\n\n")}"
    }
    
    private fun formatGradeSection(grades: List<Map<String, String>>): String {
        val formatted = grades.map { grade ->
            """
### ${grade["grade_level"] ?: "未知年級"} ${grade["semester"] ?: "未知學期"}
**學期平均：** ${grade["gpa"] ?: "未知成績"}  
**班級排名：** ${grade["rank"] ?: "未知排名"}
            """.trimIndent()
        }
        
        return "## 學業成就表現\n\n${formatted.joinToString("\n\n")}"
    }
}
