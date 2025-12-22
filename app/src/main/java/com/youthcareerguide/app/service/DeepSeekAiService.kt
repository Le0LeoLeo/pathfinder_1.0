package com.youthcareerguide.app.service

import android.util.Log
import com.youthcareerguide.app.data.model.AiProcessingResult
import com.youthcareerguide.app.data.model.DocumentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * DeepSeek AI文字處理服務
 */
class DeepSeekAiService {
    
    companion object {
        private const val TAG = "DeepSeekAiService"
        private const val API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
        private const val API_URL = "https://api.deepseek.com/v1/chat/completions"
    }
    
    /**
     * 處理文檔文字並提取結構化資料
     */
    suspend fun processDocumentText(
        extractedText: String,
        documentType: DocumentType
    ): AiProcessingResult = withContext(Dispatchers.IO) {
        return@withContext processOcrText(extractedText, documentType)
    }
    
    /**
     * 處理OCR識別的文字，提取結構化資料
     */
    suspend fun processOcrText(
        ocrText: String,
        documentType: DocumentType
    ): AiProcessingResult = withContext(Dispatchers.IO) {
        try {
            val prompt = buildPrompt(ocrText, documentType)
            val response = callDeepSeekApi(prompt)
            
            if (response.success) {
                val extractedData = parseAiResponse(response.content, documentType)
                return@withContext AiProcessingResult(
                    success = true,
                    extractedData = extractedData,
                    confidence = 0.9f
                )
            } else {
                return@withContext AiProcessingResult(
                    success = false,
                    extractedData = emptyMap(),
                    error = response.error
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing OCR text with AI", e)
            return@withContext AiProcessingResult(
                success = false,
                extractedData = emptyMap(),
                error = "AI處理異常: ${e.message}"
            )
        }
    }
    
    /**
     * 構建AI提示詞
     */
    private fun buildPrompt(ocrText: String, documentType: DocumentType): String {
        return when (documentType) {
            DocumentType.CERTIFICATE -> """
                請分析以下證書文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                ⚠️ 重要：必須使用繁體中文回答！
                
                請提取以下資訊：
                - certificateName: 證書名稱
                - issuingOrganization: 發證單位/相關機構
                - issueDate: 取得時間（格式：YYYY-MM-DD，如果只有年份則用YYYY-01-01）
                - grade: 成績/等級/相關細節
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "certificateName": "證書名稱",
                    "issuingOrganization": "發證單位",
                    "issueDate": "YYYY-MM-DD",
                    "grade": "成績或等級"
                }
            """.trimIndent()
            
            DocumentType.AWARD -> """
                請分析以下獎狀文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                ⚠️ 重要：必須使用繁體中文回答！
                
                請提取以下資訊：
                - awardName: 獎項名稱
                - issuingOrganization: 頒獎單位/機構
                - awardDate: 獲獎時間（格式：YYYY-MM-DD，如果只有年份則用YYYY-01-01）
                - level: 獎項等級（如：校級、市級、省級、國家級等）
                - description: 獎項描述或成就詳情
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "awardName": "獎項名稱",
                    "issuingOrganization": "頒獎單位",
                    "awardDate": "YYYY-MM-DD",
                    "level": "獎項等級",
                    "description": "獎項描述"
                }
            """.trimIndent()
            
            DocumentType.GRADE_REPORT -> """
                請分析以下成績表文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                ⚠️ 重要：必須使用繁體中文回答！
                
                請提取以下資訊：
                - gradeLevel: 年級（如：高一、高二、高三）
                - semester: 學期（如：上學期、下學期）
                - academicYear: 學年度（如：2023-2024）
                - subjects: 各科成績（JSON字符串格式）
                - overallGpa: 總平均成績
                - ranking: 排名資訊
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "gradeLevel": "年級",
                    "semester": "學期",
                    "academicYear": "學年度",
                    "subjects": "各科成績JSON",
                    "overallGpa": "總平均",
                    "ranking": "排名"
                }
            """.trimIndent()
            
            DocumentType.ACADEMIC_ACHIEVEMENT -> """
                請分析以下學術成就文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                請提取以下資訊：
                - title: 成就標題
                - category: 成就類別
                - level: 成就等級
                - date: 獲得日期（格式：YYYY-MM-DD）
                - description: 詳細描述
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "title": "成就標題",
                    "category": "成就類別",
                    "level": "成就等級",
                    "date": "YYYY-MM-DD",
                    "description": "詳細描述"
                }
            """.trimIndent()
            
            DocumentType.EXTRACURRICULAR_ACTIVITY -> """
                請分析以下課外活動文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                請提取以下資訊：
                - activityName: 活動名稱
                - organization: 組織機構
                - position: 擔任職務
                - startDate: 開始日期（格式：YYYY-MM-DD）
                - description: 活動描述
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "activityName": "活動名稱",
                    "organization": "組織機構",
                    "position": "擔任職務",
                    "startDate": "YYYY-MM-DD",
                    "description": "活動描述"
                }
            """.trimIndent()
            
            DocumentType.VOLUNTEER_SERVICE -> """
                請分析以下志工服務文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                ⚠️ 重要：必須使用繁體中文回答！
                
                請提取以下資訊：
                - serviceName: 服務名稱
                - organization: 服務機構
                - location: 服務地點
                - startDate: 開始日期（格式：YYYY-MM-DD）
                - hours: 服務時數
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "serviceName": "服務名稱",
                    "organization": "服務機構",
                    "location": "服務地點",
                    "startDate": "YYYY-MM-DD",
                    "hours": "服務時數"
                }
            """.trimIndent()
            
            DocumentType.SKILL_CERTIFICATE -> """
                請分析以下技能證照文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                請提取以下資訊：
                - skillName: 技能名稱
                - certificateName: 證照名稱
                - issuingOrganization: 發證機構
                - issueDate: 發證日期（格式：YYYY-MM-DD）
                - level: 證照等級
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "skillName": "技能名稱",
                    "certificateName": "證照名稱",
                    "issuingOrganization": "發證機構",
                    "issueDate": "YYYY-MM-DD",
                    "level": "證照等級"
                }
            """.trimIndent()
            
            DocumentType.PERSONAL_PROJECT -> """
                請分析以下個人專案文字內容，提取關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                請提取以下資訊：
                - projectName: 專案名稱
                - description: 專案描述
                - technologies: 使用技術
                - startDate: 開始日期（格式：YYYY-MM-DD）
                - achievements: 專案成果
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "projectName": "專案名稱",
                    "description": "專案描述",
                    "technologies": "使用技術",
                    "startDate": "YYYY-MM-DD",
                    "achievements": "專案成果"
                }
            """.trimIndent()
            
            DocumentType.OTHER -> """
                請分析以下文字內容，提取可能的關鍵資訊並以JSON格式返回：
                
                文字內容：
                $ocrText
                
                請提取以下基本資訊：
                - title: 文件標題或主要內容
                - organization: 相關機構或組織
                - date: 相關日期（格式：YYYY-MM-DD）
                - description: 內容描述
                
                請只返回JSON格式，不要包含其他文字：
                {
                    "title": "文件標題",
                    "organization": "相關機構",
                    "date": "YYYY-MM-DD",
                    "description": "內容描述"
                }
            """.trimIndent()
        }
    }
    
    /**
     * 調用DeepSeek API
     */
    private suspend fun callDeepSeekApi(prompt: String): ApiResponse {
        try {
            val requestBody = JSONObject().apply {
                put("model", "deepseek-chat")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("max_tokens", 1000)
                put("temperature", 0.1)
            }
            
            val url = URL(API_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $API_KEY")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            // 發送請求
            connection.outputStream.use { outputStream ->
                outputStream.write(requestBody.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                val jsonResponse = JSONObject(response)
                val choices = jsonResponse.getJSONArray("choices")
                val content = choices.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                
                return ApiResponse(true, content, null)
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.readText() ?: "未知錯誤"
                Log.e(TAG, "DeepSeek API request failed, response code: $responseCode, error: $errorResponse")
                return ApiResponse(false, "", "API請求失敗: $errorResponse")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calling DeepSeek API", e)
            return ApiResponse(false, "", "API調用異常: ${e.message}")
        }
    }
    
    /**
     * 解析AI響應
     */
    private fun parseAiResponse(content: String, documentType: DocumentType): Map<String, String> {
        try {
            // 提取JSON部分
            val jsonStart = content.indexOf("{")
            val jsonEnd = content.lastIndexOf("}") + 1
            
            if (jsonStart == -1 || jsonEnd <= jsonStart) {
                Log.w(TAG, "No JSON found in AI response: $content")
                return emptyMap()
            }
            
            val jsonString = content.substring(jsonStart, jsonEnd)
            val jsonObject = JSONObject(jsonString)
            
            val result = mutableMapOf<String, String>()
            val keys = jsonObject.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = jsonObject.optString(key, "")
            }
            
            return result
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing AI response", e)
            return emptyMap()
        }
    }
    
    /**
     * API響應數據類
     */
    private data class ApiResponse(
        val success: Boolean,
        val content: String,
        val error: String?
    )
}
