package com.youthcareerguide.core.data.service

import android.content.Context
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
    private val MODEL = "deepseek-v3.1-250821"
    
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
            val aiResponse = callQianfanAPI(prompt, enableWebSearch = true)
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
     * 调用千帆AI API
     */
    private suspend fun callQianfanAPI(
        prompt: String,
        enableWebSearch: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("QianfanAIService", "📡 发送千帆API请求...")
            
            // 构建请求
            val requestData = JSONObject().apply {
                put("model", MODEL)
                put("messages", JSONArray().apply {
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
            
            android.util.Log.d("QianfanAIService", "📤 请求数据: ${requestData.toString().take(200)}...")
            
            // 发送HTTP请求
            val url = URL(QIANFAN_API_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $qianfanApiKey")
            connection.doOutput = true
            connection.connectTimeout = 60000
            connection.readTimeout = 120000
            
            val writer = OutputStreamWriter(connection.outputStream, "UTF-8")
            writer.write(requestData.toString())
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("QianfanAIService", "📥 响应码: $responseCode")
            
            val response = if (responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream, "UTF-8"))
                val responseText = reader.readText()
                reader.close()
                responseText
            } else {
                val errorStream = connection.errorStream
                val errorText = if (errorStream != null) {
                    BufferedReader(InputStreamReader(errorStream, "UTF-8")).readText()
                } else {
                    "无错误详情"
                }
                throw Exception("千帆API调用失败 (HTTP $responseCode): $errorText")
            }
            
            android.util.Log.d("QianfanAIService", "📄 响应内容: ${response.take(300)}...")
            
            // 解析响应
            val jsonResponse = JSONObject(response)
            if (jsonResponse.has("error_msg")) {
                throw Exception("千帆API错误: ${jsonResponse.getString("error_msg")}")
            }
            
            val choices = jsonResponse.optJSONArray("choices")
            if (choices == null || choices.length() == 0) {
                throw Exception("千帆API未返回有效响应")
            }
            
            val message = choices.getJSONObject(0).optJSONObject("message")
            val content = message?.optString("content") ?: ""
            
            if (content.isEmpty()) {
                throw Exception("千帆AI返回内容为空")
            }
            
            content
        } catch (e: Exception) {
            android.util.Log.e("QianfanAIService", "💥 千帆API调用失败", e)
            throw e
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

