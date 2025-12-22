package com.youthcareerguide.core.data.service

import android.content.Context
import android.os.Build
import android.icu.text.Transliterator
import com.youthcareerguide.core.common.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 千帆AI服务 - 用于获取大学入学信息
 */
@Singleton
class QianfanAIService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val QIANFAN_API_URL = "https://qianfan.baidubce.com/v2/chat/completions"
    private val QIANFAN_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
    private val DEFAULT_MODEL = "ernie-4.5-turbo-128k"
    private val TOKEN_REFRESH_MARGIN_MS = 60_000L
    private val DEFAULT_TOKEN_TTL_MS = 30 * 60 * 1000L
    private val SYSTEM_PROMPT = """
        你是一位專業的大學招生顧問與教育數據分析師。請根據可取得的公開資訊，提供準確、最新且可靠的入學數據，並使用繁體中文（zh-Hant）輸出。回答時必須遵守使用者的格式要求，僅輸出所需內容。
    """.trimIndent()
    
    private data class AccessToken(
        val token: String,
        val expiresAt: Long
    )
    
    private class UnauthorizedException(message: String) : Exception(message)
    
    @Volatile
    private var cachedAccessToken: AccessToken? = null
    
    private val qianfanApiKey: String by lazy {
        try {
            context.resources.getString(
                context.resources.getIdentifier("qianfan_api_key", "string", context.packageName)
            )
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "获取千帆API Key失败", e)
            ""
        }
    }
    
    private val qianfanSecretKey: String by lazy {
        try {
            context.resources.getString(
                context.resources.getIdentifier("qianfan_secret_key", "string", context.packageName)
            )
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "获取千帆Secret Key失败", e)
            ""
        }
    }
    
    private val qianfanModelOverride: String by lazy {
        try {
            val resId = context.resources.getIdentifier("qianfan_model", "string", context.packageName)
            if (resId != 0) context.resources.getString(resId) else ""
        } catch (e: Exception) {
            android.util.Log.w("QianfanAIService", "讀取千帆模型配置失敗", e)
            ""
        }
    }

    private val qianfanUseOAuth: Boolean by lazy {
        try {
            val resId = context.resources.getIdentifier("qianfan_use_oauth", "bool", context.packageName)
            if (resId != 0) context.resources.getBoolean(resId) else false
        } catch (e: Exception) {
            android.util.Log.w("QianfanAIService", "讀取千帆OAuth配置失敗，將使用純API Key模式", e)
            false
        }
    }

    private val hansToHantTransliterator: Transliterator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                Transliterator.getInstance("Hans-Hant")
            } catch (e: Exception) {
                android.util.Log.w("QianfanAIService", "初始化繁體轉換器失敗：${e.message}")
                null
            }
        } else {
            null
        }
    }
    
    /**
     * 取得千帆 access token（支援快取與自動刷新）
     */
    private suspend fun getAccessToken(forceRefresh: Boolean = false): String = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        
        if (!forceRefresh) {
            cachedAccessToken?.let { cached ->
                if (now < cached.expiresAt - TOKEN_REFRESH_MARGIN_MS) {
                    val remaining = (cached.expiresAt - now) / 1000
                    android.util.Log.d("QianfanAIService", "✅ 使用緩存的千帆 access token（剩餘 ${remaining}s）")
                    return@withContext cached.token
                } else {
                    android.util.Log.d("QianfanAIService", "ℹ️ 千帆 access token 即將過期，準備刷新")
                }
            }
        }
        
        val refreshed = requestAccessToken()
        cachedAccessToken = refreshed
        refreshed.token
    }
    
    /**
     * 調用 OAuth 端點獲取新的 access token
     */
    private suspend fun requestAccessToken(): AccessToken = withContext(Dispatchers.IO) {
        if (qianfanApiKey.isEmpty() || qianfanSecretKey.isEmpty()) {
            throw Exception("千帆API密鑰或Secret未配置")
        }
        
        val encodedKey = URLEncoder.encode(qianfanApiKey, "UTF-8")
        val encodedSecret = URLEncoder.encode(qianfanSecretKey, "UTF-8")
        val tokenUrl = "$QIANFAN_TOKEN_URL?grant_type=client_credentials&client_id=$encodedKey&client_secret=$encodedSecret"
        
        android.util.Log.d("QianfanAIService", "🔐 正在向千帆請求新的 access token")
        
        val connection = (URL(tokenUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = false
            connectTimeout = 30000
            readTimeout = 30000
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        
        try {
            val responseCode = connection.responseCode
            val responseText = (if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream ?: connection.inputStream
            }).bufferedReader(Charsets.UTF_8).use { it.readText() }
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("千帆API獲取 access token 失敗 (HTTP $responseCode): $responseText")
            }
            
            val json = JSONObject(responseText)
            val token = json.optString("access_token", "")
            if (token.isEmpty()) {
                throw Exception("千帆API返回的 access token 為空: $responseText")
            }
            val expiresInSeconds = json.optLong("expires_in", 0L)
            val expiresAt = System.currentTimeMillis() + if (expiresInSeconds > 0) {
                expiresInSeconds * 1000
            } else {
                DEFAULT_TOKEN_TTL_MS
            }
            
            android.util.Log.d("QianfanAIService", "✅ 成功取得新的千帆 access token，expiresIn=${if (expiresInSeconds > 0) expiresInSeconds else "未知"} 秒")
            
            AccessToken(token, expiresAt)
        } finally {
            connection.disconnect()
        }
    }
    
    /**
     * 获取大学入学信息 - 使用千帆AI (Web Search)
     */
    suspend fun getAdmissionInfo(
        universityName: String,
        year: Int = 2024
    ): Result<AdmissionInfoResponse> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("QianfanAIService", "🚀 开始调用千帆AI获取入学信息")
            android.util.Log.d("QianfanAIService", "   大学: $universityName, 年份: $year")
            
            if (qianfanApiKey.isEmpty()) {
                throw Exception("千帆API密钥未配置")
            }
            
            // 构建提示词，让AI从网络搜索并返回结构化数据
            val prompt = """
                請搜索並提供 $universityName ${year}年的入學信息，包括：
                1. 高考分數線（請搜索不同省份的分數線，特別是廣東、北京、上海等地）
                2. 澳門學生入學要求（澳門四高校聯考、保送生、JUPAS等）
                3. 各科目分數要求（語文、數學、英語、綜合）
                4. 招生名額（總計、一般名額、特殊招生名額）
                5. 入學要求列表
                6. 熱門科系（列出3-5個）
                7. 特殊招生途徑
                
                ⚠️ 重要：必須使用繁體中文回答！
                
                請以JSON格式返回，格式如下：
                {
                  "gaokaoScores": {
                    "description": "高考分數線總體說明",
                    "provinces": [
                      {"province": "省份", "scoreRange": "分數範圍"},
                      {"province": "省份", "scoreRange": "分數範圍"}
                    ]
                  },
                  "macaoRequirements": {
                    "description": "澳門學生入學要求總體說明",
                    "options": [
                      {"method": "方式1", "requirement": "具體要求"},
                      {"method": "方式2", "requirement": "具體要求"}
                    ]
                  },
                  "scoreBreakdown": {
                    "chinese": "分數範圍",
                    "math": "分數範圍",
                    "english": "分數範圍",
                    "comprehensive": "分數範圍"
                  },
                  "quota": {
                    "total": 數字,
                    "general": 數字,
                    "special": 數字
                  },
                  "requirements": ["要求1", "要求2", ...],
                  "popularDepartments": ["科系1", "科系2", ...],
                  "specialAdmissions": ["途徑1", "途徑2", ...]
                }
                
                只返回JSON，不要其他文字。請確保搜索真實、準確的數據。
                所有文字內容必須使用繁體中文！
            """.trimIndent()
            
            // 调用千帆AI
            val result = callQianfanAPI(prompt, enableWebSearch = true)
            val aiResponse = when (result) {
                is Result.Success -> result.data
                is Result.Error -> throw result.exception
                is Result.Loading -> throw IllegalStateException("Result is still loading")
            }
            android.util.Log.d("QianfanAIService", "✅ 千帆AI响应: $aiResponse")
            
            // 解析AI返回的JSON
            val parsedData = parseAIResponse(aiResponse, universityName, year)
            
            Result.success(parsedData)
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "❌ 获取入学信息失败", e)
            Result.failure(e)
        }
    }
    
    /**
     * 调用千帆AI API（通用方法）
     * @param prompt 提示词
     * @param enableWebSearch 是否启用网络搜索
     * @param model 模型名称（可选，默认使用ERNIE-4.5-Turbo）
     * @return AI 响应文本
     */
    suspend fun callQianfanAPI(
        prompt: String,
        enableWebSearch: Boolean = true,
        model: String = DEFAULT_MODEL
    ): Result<String> = withContext(Dispatchers.IO) {
        android.util.Log.d("QianfanAIService", "🚀 開始調用千帆AI")
        android.util.Log.d("QianfanAIService", "   提示詞: $prompt")
        android.util.Log.d("QianfanAIService", "   模型: $model")
        android.util.Log.d("QianfanAIService", "   Web Search: $enableWebSearch")
        
        if (qianfanApiKey.isEmpty()) {
            return@withContext Result.failure(Exception("千帆API密鑰未配置"))
        }
        
        val requestData = buildChatRequest(prompt, enableWebSearch, model)
        android.util.Log.d("QianfanAIService", "📤 請求數據: ${requestData.toString().take(200)}...")
        
        try {
            val response = executeChatRequest(requestData, forceRefresh = false)
            Result.success(response)
        } catch (unauthorized: UnauthorizedException) {
            if (shouldUseOAuth()) {
                android.util.Log.w("QianfanAIService", "⚠️ access token 失效，嘗試刷新後重試", unauthorized)
                try {
                    val refreshedResponse = executeChatRequest(requestData, forceRefresh = true)
                    Result.success(refreshedResponse)
                } catch (retryError: Exception) {
                    android.util.Log.e("QianfanAIService", "❌ 刷新 access token 後仍然失敗", retryError)
                    Result.failure(retryError)
                }
            } else {
                android.util.Log.e("QianfanAIService", "❌ 千帆API授權失敗（API Key 不可用）", unauthorized)
                Result.failure(unauthorized)
            }
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "❌ 千帆AI調用異常", e)
            Result.failure(e)
        }
    }
    
    private fun buildChatRequest(
        prompt: String,
        enableWebSearch: Boolean,
        model: String
    ): JSONObject {
        val resolvedModel = when {
            model.isNotBlank() -> model
            qianfanModelOverride.isNotBlank() -> qianfanModelOverride
            else -> DEFAULT_MODEL
        }
        return JSONObject().apply {
            put("model", resolvedModel)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", SYSTEM_PROMPT)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.3)
            put("max_tokens", 1500)
            put("stream", false)
            if (enableWebSearch) {
                put("web_search", JSONObject().apply {
                    put("enable", true)
                })
            }
        }
    }
    
    private fun shouldUseOAuth(): Boolean = qianfanUseOAuth && qianfanApiKey.isNotEmpty() && qianfanSecretKey.isNotEmpty()

    private suspend fun executeChatRequest(
        requestData: JSONObject,
        forceRefresh: Boolean
    ): String {
        val authToken = if (shouldUseOAuth()) {
            android.util.Log.d("QianfanAIService", "🔐 使用 OAuth access token 呼叫千帆 API")
            getAccessToken(forceRefresh)
        } else {
            if (qianfanApiKey.isEmpty()) {
                throw Exception("千帆API密鑰未配置")
            }
            android.util.Log.d("QianfanAIService", "🔑 使用純 API Key 呼叫千帆 API")
            qianfanApiKey
        }
        return performChatRequest(requestData, authToken)
    }
    
    private fun performChatRequest(
        requestData: JSONObject,
        authToken: String
    ): String {
        val connection = (URL(QIANFAN_API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $authToken")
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
            
            android.util.Log.d("QianfanAIService", "📥 響應碼: $responseCode")
            android.util.Log.d("QianfanAIService", "📄 響應內容: ${responseBody.take(500)}...")
            
            if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                throw UnauthorizedException("千帆 access token 無效或已過期: $responseBody")
            }
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw Exception("千帆API請求失敗: HTTP $responseCode - $responseBody")
            }
            
            val jsonResponse = JSONObject(responseBody)
            
            if (jsonResponse.has("error_code")) {
                val errorCode = jsonResponse.optInt("error_code")
                val errorMsg = jsonResponse.optString("error_msg", "未知錯誤")
                if (errorCode == 111 || errorCode == 110 || errorCode == 100) {
                    throw UnauthorizedException("千帆 access token 失效 (error_code=$errorCode): $errorMsg")
                }
                throw Exception("千帆API錯誤 (error_code=$errorCode): $errorMsg")
            }
            
            val choices = jsonResponse.optJSONArray("choices")
                ?: throw Exception("千帆API返回格式錯誤：缺少 choices")
            
            if (choices.length() == 0) {
                throw Exception("千帆API未返回任何回應")
            }
            
            val message = choices.getJSONObject(0).optJSONObject("message")
                ?: throw Exception("千帆API返回格式錯誤：缺少 message")
            
            val content = message.optString("content", "").trim()
            if (content.isEmpty()) {
                throw Exception("千帆API返回空內容")
            }
            
            val traditionalContent = ensureTraditional(content)
            android.util.Log.d("QianfanAIService", "✅ 千帆AI響應: ${traditionalContent.take(200)}...")
            return traditionalContent
        } finally {
            connection.disconnect()
        }
    }
    
    /**
     * 调用千帆AI API（内部方法，用于获取入学信息）
     */
    private suspend fun callQianfanAPIInternal(
        prompt: String,
        enableWebSearch: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        try {
            // 使用通用方法调用API
            val result = callQianfanAPI(prompt, enableWebSearch)
            return@withContext when (result) {
                is Result.Success -> result.data
                is Result.Error -> throw result.exception
                is Result.Loading -> throw IllegalStateException("Result is still loading")
            }
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "💥 千帆API调用失败", e)
            throw e
        }
    }

    private fun ensureTraditional(text: String): String {
        if (text.isBlank()) return text
        val transliterator = hansToHantTransliterator ?: return text
        return try {
            transliterator.transliterate(text)
        } catch (e: Exception) {
            android.util.Log.w("QianfanAIService", "繁體轉換失敗：${e.message}")
            text
        }
    }
    
    /**
     * 解析AI响应为结构化数据
     */
    private fun parseAIResponse(
        aiResponse: String,
        universityName: String,
        year: Int
    ): AdmissionInfoResponse {
        return try {
            // 提取JSON部分（AI可能会在前后添加说明文字）
            val jsonStart = aiResponse.indexOf("{")
            val jsonEnd = aiResponse.lastIndexOf("}") + 1
            
            if (jsonStart == -1 || jsonEnd == 0) {
                throw Exception("AI响应中未找到JSON数据")
            }
            
            val jsonString = aiResponse.substring(jsonStart, jsonEnd)
            val jsonData = JSONObject(jsonString)
            
            android.util.Log.d("QianfanAIService", "🔍 解析JSON: $jsonString")
            
            // 🆕 解析高考分数线
            val gaokaoScores = jsonData.optJSONObject("gaokaoScores")?.let { gaokaoObj ->
                val description = gaokaoObj.optString("description", "请查看学校官网")
                val provincesArray = gaokaoObj.optJSONArray("provinces")
                val provinces = mutableListOf<ProvinceScore>()
                
                provincesArray?.let { array ->
                    for (i in 0 until array.length()) {
                        val provinceObj = array.getJSONObject(i)
                        provinces.add(
                            ProvinceScore(
                                province = provinceObj.optString("province", ""),
                                scoreRange = provinceObj.optString("scoreRange", "")
                            )
                        )
                    }
                }
                
                GaokaoScoreInfo(description, provinces)
            }
            
            // 🆕 解析澳门入学要求
            val macaoRequirements = jsonData.optJSONObject("macaoRequirements")?.let { macaoObj ->
                val description = macaoObj.optString("description", "请查看学校官网")
                val optionsArray = macaoObj.optJSONArray("options")
                val options = mutableListOf<MacaoAdmissionOption>()
                
                optionsArray?.let { array ->
                    for (i in 0 until array.length()) {
                        val optionObj = array.getJSONObject(i)
                        options.add(
                            MacaoAdmissionOption(
                                method = optionObj.optString("method", ""),
                                requirement = optionObj.optString("requirement", "")
                            )
                        )
                    }
                }
                
                MacaoRequirementsInfo(description, options)
            }
            
            // 解析分数细分
            val scoreBreakdown = jsonData.optJSONObject("scoreBreakdown")?.let {
                ScoreBreakdown(
                    chinese = it.optString("chinese", "待查询"),
                    math = it.optString("math", "待查询"),
                    english = it.optString("english", "待查询"),
                    综合 = it.optString("comprehensive", "待查询")
                )
            } ?: ScoreBreakdown("待查询", "待查询", "待查询", "待查询")
            
            // 解析名额
            val quota = jsonData.optJSONObject("quota")?.let {
                QuotaInfo(
                    total = it.optInt("total", 100),
                    general = it.optInt("general", 85),
                    special = it.optInt("special", 15)
                )
            } ?: QuotaInfo(100, 85, 15)
            
            // 解析要求列表
            val requirements = mutableListOf<String>()
            jsonData.optJSONArray("requirements")?.let { array ->
                for (i in 0 until array.length()) {
                    requirements.add(array.getString(i))
                }
            }
            if (requirements.isEmpty()) {
                requirements.addAll(listOf("请查看学校官网获取详细信息"))
            }
            
            // 解析热门科系
            val popularDepartments = mutableListOf<String>()
            jsonData.optJSONArray("popularDepartments")?.let { array ->
                for (i in 0 until array.length()) {
                    popularDepartments.add(array.getString(i))
                }
            }
            if (popularDepartments.isEmpty()) {
                popularDepartments.addAll(listOf("请查看学校官网"))
            }
            
            // 解析特殊招生
            val specialAdmissions = mutableListOf<String>()
            jsonData.optJSONArray("specialAdmissions")?.let { array ->
                for (i in 0 until array.length()) {
                    specialAdmissions.add(array.getString(i))
                }
            }
            if (specialAdmissions.isEmpty()) {
                specialAdmissions.addAll(listOf("请查看学校官网"))
            }
            
            AdmissionInfoResponse(
                universityName = universityName,
                year = year,
                gaokaoScores = gaokaoScores,  // 🆕 新增
                macaoRequirements = macaoRequirements,  // 🆕 新增
                scoreBreakdown = scoreBreakdown,
                quota = quota,
                requirements = requirements,
                popularDepartments = popularDepartments,
                specialAdmissions = specialAdmissions
            )
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "❌ 解析AI响应失败", e)
            android.util.Log.e("QianfanAIService", "原始响应: $aiResponse")
            
            // 返回默认数据并附带说明
            AdmissionInfoResponse(
                universityName = universityName,
                year = year,
                scoreBreakdown = ScoreBreakdown(
                    "AI解析失败",
                    "请查看官网",
                    "请查看官网",
                    "请查看官网"
                ),
                quota = QuotaInfo(0, 0, 0),
                requirements = listOf("AI数据解析失败，请查看学校官网获取准确信息"),
                popularDepartments = listOf("请查看学校官网"),
                specialAdmissions = listOf("请查看学校官网")
            )
        }
    }
}

/**
 * AI入学信息响应
 */
data class AdmissionInfoResponse(
    val universityName: String,
    val year: Int,
    val level: String = "本科",  // 本科/研究生
    val gaokaoScores: GaokaoScoreInfo? = null,  // 🆕 高考分数线
    val macaoRequirements: MacaoRequirementsInfo? = null,  // 🆕 澳门入学要求
    val scoreBreakdown: ScoreBreakdown,
    val admissionScore: AdmissionScore? = null,  // 录取分数线
    val quota: QuotaInfo,
    val requirements: List<String>,
    val popularDepartments: List<String>,
    val specialAdmissions: List<String>,
    val internationalRequirements: String = ""  // 国际学生要求
)

/**
 * 分数细分
 */
data class ScoreBreakdown(
    val chinese: String,
    val math: String,
    val english: String,
    val 综合: String
)

/**
 * 录取分数线
 */
data class AdmissionScore(
    val min: Int,
    val average: Int,
    val max: Int
)

/**
 * 招生名额信息
 */
data class QuotaInfo(
    val total: Int,
    val general: Int,
    val special: Int
)

/**
 * 高考分数线信息
 */
data class GaokaoScoreInfo(
    val description: String,
    val provinces: List<ProvinceScore>
)

/**
 * 省份分数
 */
data class ProvinceScore(
    val province: String,
    val scoreRange: String
)

/**
 * 澳门入学要求信息
 */
data class MacaoRequirementsInfo(
    val description: String,
    val options: List<MacaoAdmissionOption>
)

/**
 * 澳门入学方式选项
 */
data class MacaoAdmissionOption(
    val method: String,
    val requirement: String
)

