package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.annotations.SerializedName
import com.youthcareerguide.feature.resume.data.api.deepseek.ChatCompletionRequest
import com.youthcareerguide.feature.resume.data.api.deepseek.DeepSeekApiService
import com.youthcareerguide.feature.resume.data.api.deepseek.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * DeepSeek AI 管理器
 * 用於履歷內容的合理性分析與建議
 */
class DeepSeekAIManager(private val context: Context) {
    
    companion object {
        private const val TAG = "DeepSeekAIManager"
        private const val BASE_URL = "https://api.deepseek.com/"
        
        // 從現有的 DeepSeek API 配置讀取（strings.xml 中的配置）
        private const val API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
        
        private const val DEFAULT_MODEL = "deepseek-chat"
        private const val DEFAULT_TEMPERATURE = 0.7
        private const val DEFAULT_MAX_TOKENS = 2000
    }
    
    private val gson = Gson()
    
    private val apiService: DeepSeekApiService by lazy {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request()
                Log.d(TAG, "AI Request: ${request.url}")
                chain.proceed(request)
            }
            .build()
        
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(DeepSeekApiService::class.java)
    }
    
    /**
     * AI 分析結果
     */
    data class AIAnalysisResult(
        val score: Int, // 0-100
        val issues: List<Issue>,
        val overallAssessment: String,
        val assessmentCategory: String, // "excellent", "good", "fair", "poor"
        val suggestions: List<Suggestion>,
        val hasLogicError: Boolean,
        val hasExaggeration: Boolean,
        val hasContradiction: Boolean,
        val hasFormatIssue: Boolean,
        val processingTimeMs: Long,
        val rawResponse: String? = null
    )
    
    data class Issue(
        val type: String, // "邏輯矛盾", "誇大表述", "格式問題", "時間錯誤"
        val severity: String, // "high", "medium", "low"
        val description: String,
        val location: String, // "第2行", "日期欄位"
        val suggestion: String
    )
    
    data class Suggestion(
        val field: String,
        val current: String,
        val suggested: String,
        val reason: String
    )
    
    /**
     * AI 響應格式（內部使用）
     */
    private data class AIResponse(
        @SerializedName("score")
        val score: Int,
        @SerializedName("assessment_category")
        val assessmentCategory: String,
        @SerializedName("overall_assessment")
        val overallAssessment: String,
        @SerializedName("issues")
        val issues: List<IssueResponse>,
        @SerializedName("suggestions")
        val suggestions: List<SuggestionResponse>,
        @SerializedName("flags")
        val flags: FlagsResponse
    )
    
    private data class IssueResponse(
        @SerializedName("type")
        val type: String,
        @SerializedName("severity")
        val severity: String,
        @SerializedName("description")
        val description: String,
        @SerializedName("location")
        val location: String,
        @SerializedName("suggestion")
        val suggestion: String
    )
    
    private data class SuggestionResponse(
        @SerializedName("field")
        val field: String,
        @SerializedName("current")
        val current: String,
        @SerializedName("suggested")
        val suggested: String,
        @SerializedName("reason")
        val reason: String
    )
    
    private data class FlagsResponse(
        @SerializedName("has_logic_error")
        val hasLogicError: Boolean,
        @SerializedName("has_exaggeration")
        val hasExaggeration: Boolean,
        @SerializedName("has_contradiction")
        val hasContradiction: Boolean,
        @SerializedName("has_format_issue")
        val hasFormatIssue: Boolean
    )
    
    /**
     * 分析履歷內容
     * @param content OCR 識別的文字內容
     * @param context 額外上下文（如學年、學校等）
     * @return AIAnalysisResult
     */
    suspend fun analyzeResumeContent(
        content: String,
        context: Map<String, String>? = null
    ): Result<AIAnalysisResult> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        try {
            val prompt = buildAnalysisPrompt(content, context)
            val systemPrompt = getSystemPrompt()
            
            val request = ChatCompletionRequest(
                model = DEFAULT_MODEL,
                messages = listOf(
                    Message(role = "system", content = systemPrompt),
                    Message(role = "user", content = prompt)
                ),
                temperature = DEFAULT_TEMPERATURE,
                maxTokens = DEFAULT_MAX_TOKENS
            )
            
            val response = apiService.chatCompletion(
                authorization = "Bearer $API_KEY",
                request = request
            )
            
            if (response.isSuccessful) {
                val chatResponse = response.body()
                if (chatResponse != null && chatResponse.choices.isNotEmpty()) {
                    val aiContent = chatResponse.choices[0].message.content
                    val analysisResult = parseAIResponse(aiContent, startTime)
                    Result.success(analysisResult)
                } else {
                    Result.failure(AIException("Empty AI response"))
                }
            } else {
                Result.failure(
                    AIException("AI API error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(AIException("AI analysis failed: ${e.message}", e))
        }
    }
    
    /**
     * 構建分析提示詞
     */
    private fun buildAnalysisPrompt(content: String, context: Map<String, String>?): String {
        val contextInfo = if (context != null && context.isNotEmpty()) {
            "\n\n**學生背景資訊：**\n" + context.entries.joinToString("\n") { "- ${it.key}: ${it.value}" }
        } else {
            ""
        }
        
        return """
請分析以下履歷內容的合理性，並提供詳細報告。

**履歷內容：**
$content
$contextInfo

**分析要求：**
1. 檢查時間邏輯是否合理（獎項日期、學期順序、年齡匹配）
2. 識別是否有誇大或異常表述
3. 檢測是否有矛盾之處
4. 評估格式規範性
5. 整體可信度評估

**請嚴格按照以下 JSON 格式回覆（不要添加任何其他文字）：**
```json
{
  "score": 85,
  "assessment_category": "good",
  "overall_assessment": "整體評估描述...",
  "issues": [
    {
      "type": "時間錯誤",
      "severity": "high",
      "description": "問題描述...",
      "location": "位置說明...",
      "suggestion": "建議修改..."
    }
  ],
  "suggestions": [
    {
      "field": "欄位名稱",
      "current": "當前內容",
      "suggested": "建議內容",
      "reason": "建議原因"
    }
  ],
  "flags": {
    "has_logic_error": false,
    "has_exaggeration": false,
    "has_contradiction": false,
    "has_format_issue": true
  }
}
```
        """.trimIndent()
    }
    
    /**
     * 系統提示詞
     */
    private fun getSystemPrompt(): String {
        return """
你是一位專業的履歷審核顧問，專門為台灣高中生審核大學申請履歷。

**你的職責：**
1. 仔細檢查履歷內容的邏輯性和真實性
2. 識別時間順序錯誤（如：高一的獎項日期在高二之後）
3. 檢測誇大或不實陳述（如：沒有佐證的全國第一）
4. 提供建設性的改進建議
5. 給出 0-100 的合理性評分

**評分標準：**
- 90-100: 優秀（excellent）- 邏輯嚴謹，內容真實可信
- 75-89: 良好（good）- 基本合理，有小幅改進空間
- 60-74: 尚可（fair）- 存在一些問題，需要修正
- 0-59: 較差（poor）- 存在明顯問題，需要大幅修改

**注意事項：**
- 以友善、建設性的語氣提供建議
- 使用繁體中文回覆
- 嚴格遵循 JSON 格式輸出
- 不要假設沒有提供的信息
        """.trimIndent()
    }
    
    /**
     * 解析 AI 響應
     */
    private fun parseAIResponse(aiContent: String, startTime: Long): AIAnalysisResult {
        val processingTime = System.currentTimeMillis() - startTime
        
        try {
            // 提取 JSON 內容（去除可能的 markdown 標記）
            val jsonContent = extractJsonFromResponse(aiContent)
            
            val aiResponse = gson.fromJson(jsonContent, AIResponse::class.java)
            
            return AIAnalysisResult(
                score = aiResponse.score.coerceIn(0, 100),
                issues = aiResponse.issues.map { issue ->
                    Issue(
                        type = issue.type,
                        severity = issue.severity,
                        description = issue.description,
                        location = issue.location,
                        suggestion = issue.suggestion
                    )
                },
                overallAssessment = aiResponse.overallAssessment,
                assessmentCategory = aiResponse.assessmentCategory,
                suggestions = aiResponse.suggestions.map { suggestion ->
                    Suggestion(
                        field = suggestion.field,
                        current = suggestion.current,
                        suggested = suggestion.suggested,
                        reason = suggestion.reason
                    )
                },
                hasLogicError = aiResponse.flags.hasLogicError,
                hasExaggeration = aiResponse.flags.hasExaggeration,
                hasContradiction = aiResponse.flags.hasContradiction,
                hasFormatIssue = aiResponse.flags.hasFormatIssue,
                processingTimeMs = processingTime,
                rawResponse = aiContent
            )
        } catch (e: JsonSyntaxException) {
            Log.e(TAG, "Failed to parse AI response", e)
            // 如果 JSON 解析失敗，返回一個默認結果
            return createDefaultResult(aiContent, processingTime)
        }
    }
    
    /**
     * 從響應中提取 JSON 內容
     */
    private fun extractJsonFromResponse(response: String): String {
        // 移除 markdown 代碼塊標記
        val trimmed = response.trim()
        
        if (trimmed.startsWith("```json")) {
            val startIndex = trimmed.indexOf('{')
            val endIndex = trimmed.lastIndexOf('}')
            if (startIndex >= 0 && endIndex >= 0) {
                return trimmed.substring(startIndex, endIndex + 1)
            }
        }
        
        // 如果直接是 JSON
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return trimmed
        }
        
        // 嘗試找到第一個 { 和最後一個 }
        val startIndex = trimmed.indexOf('{')
        val endIndex = trimmed.lastIndexOf('}')
        if (startIndex >= 0 && endIndex >= 0) {
            return trimmed.substring(startIndex, endIndex + 1)
        }
        
        return trimmed
    }
    
    /**
     * 創建默認分析結果（解析失敗時使用）
     */
    private fun createDefaultResult(rawResponse: String, processingTime: Long): AIAnalysisResult {
        return AIAnalysisResult(
            score = 70,
            issues = emptyList(),
            overallAssessment = "AI 分析結果解析失敗，請稍後重試。",
            assessmentCategory = "fair",
            suggestions = emptyList(),
            hasLogicError = false,
            hasExaggeration = false,
            hasContradiction = false,
            hasFormatIssue = false,
            processingTimeMs = processingTime,
            rawResponse = rawResponse
        )
    }
    
    /**
     * 批量分析多個內容
     */
    suspend fun analyzeMultipleContents(
        contents: List<String>,
        contexts: List<Map<String, String>?>? = null,
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<Result<AIAnalysisResult>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result<AIAnalysisResult>>()
        
        contents.forEachIndexed { index, content ->
            val context = contexts?.getOrNull(index)
            val result = analyzeResumeContent(content, context)
            results.add(result)
            onProgress?.invoke(index + 1, contents.size)
        }
        
        results
    }
    
    /**
     * 生成改進建議
     * @param content 履歷內容
     * @return 改進建議文字
     */
    suspend fun generateImprovementSuggestions(content: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
請針對以下履歷內容，提供具體的改進建議：

**履歷內容：**
$content

**請提供：**
1. 3-5個具體的改進建議
2. 每個建議包含：為什麼要改、如何改、改了之後的好處
3. 使用友善、鼓勵的語氣
            """.trimIndent()
            
            val request = ChatCompletionRequest(
                model = DEFAULT_MODEL,
                messages = listOf(
                    Message(role = "system", content = getSystemPrompt()),
                    Message(role = "user", content = prompt)
                ),
                temperature = 0.8,
                maxTokens = 1000
            )
            
            val response = apiService.chatCompletion(
                authorization = "Bearer $API_KEY",
                request = request
            )
            
            if (response.isSuccessful) {
                val chatResponse = response.body()
                if (chatResponse != null && chatResponse.choices.isNotEmpty()) {
                    val suggestions = chatResponse.choices[0].message.content
                    Result.success(suggestions)
                } else {
                    Result.failure(AIException("Empty AI response"))
                }
            } else {
                Result.failure(
                    AIException("AI API error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(AIException("Failed to generate suggestions: ${e.message}", e))
        }
    }
}

/**
 * AI 異常類
 */
class AIException(message: String, cause: Throwable? = null) : Exception(message, cause)

