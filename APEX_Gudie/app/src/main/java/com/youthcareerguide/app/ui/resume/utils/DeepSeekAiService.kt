package com.youthcareerguide.app.ui.resume.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import com.youthcareerguide.app.data.model.DocumentType

/**
 * DeepSeek AI服務
 * 用於智能處理和提取文字內容中的結構化數據
 */
class DeepSeekAiService {

    companion object {
        // 使用真實的 DeepSeek API Key
        private const val API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
        private const val API_URL = "https://api.deepseek.com/v1/chat/completions"
        
        // 關閉模擬模式，使用真實 API
        private const val USE_MOCK_MODE = false
    }

    private val client = OkHttpClient()

    /**
     * 處理文件文字 - AddDataActivity需要的方法
     */
    suspend fun processDocumentText(text: String, documentType: DocumentType): AiResultData {
        val fileType = when (documentType) {
            DocumentType.CERTIFICATE -> "證書"
            DocumentType.AWARD -> "獎狀"
            DocumentType.GRADE_REPORT -> "成績表"
            else -> "其他"
        }
        
        val result = processText(text, fileType)
        
        return when (result) {
            is AiResult.Success -> AiResultData(
                success = true,
                extractedData = result.data,
                error = null
            )
            is AiResult.Error -> AiResultData(
                success = false,
                extractedData = emptyMap(),
                error = result.message
            )
        }
    }

    /**
     * 處理文字內容並提取結構化數據
     */
    suspend fun processText(text: String, fileType: String): AiResult = withContext(Dispatchers.IO) {
        try {
            // 如果使用模擬模式，返回模擬數據
            if (USE_MOCK_MODE) {
                return@withContext generateMockData(text, fileType)
            }
            
            val prompt = buildPrompt(text, fileType)
            val requestBody = buildRequestBody(prompt)
            
            val request = Request.Builder()
                .url(API_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer $API_KEY")
                .addHeader("Content-Type", "application/json")
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                val choices = json.getJSONArray("choices")
                
                if (choices.length() > 0) {
                    val choice = choices.getJSONObject(0)
                    val message = choice.getJSONObject("message")
                    val content = message.getString("content")
                    
                    // 解析AI返回的JSON數據
                    val extractedData = parseExtractedData(content)
                    AiResult.Success(extractedData)
                } else {
                    AiResult.Error("AI返回空結果")
                }
            } else {
                AiResult.Error("AI請求失敗: ${response.code}")
            }
        } catch (e: Exception) {
            AiResult.Error("AI處理異常: ${e.message}")
        }
    }

    /**
     * 構建提示詞
     */
    private fun buildPrompt(text: String, fileType: String): String {
        return when (fileType) {
            "獎狀" -> buildAchievementPrompt(text)
            "證書" -> buildCertificatePrompt(text)
            "成績表" -> buildGradePrompt(text)
            else -> buildGenericPrompt(text)
        }
    }

    /**
     * 構建獎狀識別提示詞
     */
    private fun buildAchievementPrompt(text: String): String {
        return """
            請從以下文字中提取獎狀相關信息，並以JSON格式返回：
            
            文字內容：
            $text
            
            請提取以下字段：
            - title: 獎狀標題
            - student_name: 學生姓名
            - achievement_type: 獲獎類型
            - award_level: 獎項等級
            - organization: 頒發機構
            - date: 獲獎日期
            - description: 獲獎描述
            
            請只返回JSON格式的數據，不要包含其他文字。
        """.trimIndent()
    }

    /**
     * 構建證書識別提示詞
     */
    private fun buildCertificatePrompt(text: String): String {
        return """
            請從以下文字中提取證書相關信息，並以JSON格式返回：
            
            文字內容：
            $text
            
            請提取以下字段：
            - certificate_name: 證書名稱
            - student_name: 學生姓名
            - skill_name: 技能名稱
            - issuing_organization: 頒發機構
            - issue_date: 頒發日期
            - validity_period: 有效期
            - description: 證書描述
            
            請只返回JSON格式的數據，不要包含其他文字。
        """.trimIndent()
    }

    /**
     * 構建成績表識別提示詞
     */
    private fun buildGradePrompt(text: String): String {
        return """
            請從以下文字中提取成績相關信息，並以JSON格式返回：
            
            文字內容：
            $text
            
            請提取以下字段：
            - student_name: 學生姓名
            - school_name: 學校名稱
            - semester: 學期
            - academic_year: 學年
            - subjects: 科目列表（包含科目名稱和成績）
            - gpa: 平均成績
            - rank: 排名
            - total_students: 總人數
            
            請只返回JSON格式的數據，不要包含其他文字。
        """.trimIndent()
    }

    /**
     * 構建通用識別提示詞
     */
    private fun buildGenericPrompt(text: String): String {
        return """
            請從以下文字中提取關鍵信息，並以JSON格式返回：
            
            文字內容：
            $text
            
            請提取以下字段：
            - title: 標題
            - name: 姓名
            - organization: 機構
            - date: 日期
            - description: 描述
            - other_info: 其他重要信息
            
            請只返回JSON格式的數據，不要包含其他文字。
        """.trimIndent()
    }

    /**
     * 構建請求體
     * 修正：messages 必須是 JSONArray 格式
     */
    private fun buildRequestBody(prompt: String): RequestBody {
        val json = JSONObject().apply {
            put("model", "deepseek-chat")
            put("messages", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.1)
            put("max_tokens", 2000)
        }
        
        return json.toString().toRequestBody("application/json".toMediaType())
    }

    /**
     * 生成模擬數據 - 用於測試
     */
    private fun generateMockData(text: String, fileType: String): AiResult {
        val mockData = when (fileType) {
            "證書" -> mapOf(
                "certificateName" to "模擬證書名稱",
                "issuingOrganization" to "模擬頒發機構",
                "issueDate" to "2024-01-01",
                "grade" to "優秀",
                "description" to "這是從文字中提取的模擬證書資料"
            )
            "獎狀" -> mapOf(
                "awardName" to "模擬獎項名稱",
                "issuingOrganization" to "模擬頒發機構",
                "awardDate" to "2024-01-01",
                "level" to "一等獎",
                "description" to "這是從文字中提取的模擬獎狀資料"
            )
            "成績表" -> mapOf(
                "gradeLevel" to "高中三年級",
                "semester" to "上學期",
                "academicYear" to "2023-2024",
                "subjects" to "數學:95分, 英語:88分, 物理:92分",
                "overallGpa" to "3.8",
                "ranking" to "第5名"
            )
            else -> mapOf(
                "title" to "模擬文件標題",
                "name" to "模擬姓名",
                "organization" to "模擬機構",
                "date" to "2024-01-01",
                "description" to "這是模擬提取的資料"
            )
        }
        
        return AiResult.Success(mockData)
    }

    /**
     * 解析提取的數據
     */
    private fun parseExtractedData(content: String): Map<String, Any> {
        return try {
            // 清理 AI 返回的內容，移除 markdown 代碼塊標記
            val cleanedContent = content
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            
            android.util.Log.d("DeepSeekAiService", "清理後的內容: $cleanedContent")
            
            val json = JSONObject(cleanedContent)
            val result = mutableMapOf<String, Any>()
            
            json.keys().forEach { key ->
                result[key] = json.get(key)
            }
            
            android.util.Log.d("DeepSeekAiService", "解析成功，提取字段: ${result.keys}")
            result
        } catch (e: Exception) {
            android.util.Log.e("DeepSeekAiService", "JSON解析失敗", e)
            android.util.Log.e("DeepSeekAiService", "原始內容: $content")
            // 如果解析失敗，返回原始內容
            mapOf("raw_content" to content)
        }
    }

    /**
     * AI結果數據類 - 用於AddDataActivity
     */
    data class AiResultData(
        val success: Boolean,
        val extractedData: Map<String, Any>,
        val error: String?
    )

    /**
     * AI結果
     */
    sealed class AiResult {
        data class Success(val data: Map<String, Any>) : AiResult()
        data class Error(val message: String) : AiResult()
    }
}
