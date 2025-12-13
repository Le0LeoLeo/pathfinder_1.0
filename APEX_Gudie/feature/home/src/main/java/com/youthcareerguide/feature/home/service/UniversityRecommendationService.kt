package com.youthcareerguide.feature.home.service

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * 大學推薦服務
 * 使用 DeepSeek AI 基於用戶的 MBTI 和個人數據推薦適合的大學
 */
class UniversityRecommendationService(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "UniversityRecommendation"
        private const val DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions"
        private const val DEEPSEEK_API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
    }
    
    /**
     * 推薦的大學數據
     */
    data class RecommendedUniversity(
        val name: String,
        val universityId: String,  // Firebase ID 或大學名稱
        val reason: String,
        val matchScore: Int,  // 0-100 匹配度
        val logo: String = "🏛️"
    )
    
    /**
     * 用戶數據
     */
    data class UserData(
        val mbtiType: String? = null,
        val mbtiScores: MBTIScores? = null,
        val interests: String? = null,
        val idealUniversity: String? = null,
        val gradeLevel: String? = null,
        val certificateCount: Int = 0,
        val awardCount: Int = 0,
        val volunteerHours: Int = 0,
        val topCertificates: List<String> = emptyList(),
        val topAwards: List<String> = emptyList()
    )
    
    data class MBTIScores(
        val eScore: Int,
        val iScore: Int,
        val sScore: Int,
        val nScore: Int,
        val tScore: Int,
        val fScore: Int,
        val jScore: Int,
        val pScore: Int
    )
    
    /**
     * 獲取推薦的大學列表
     */
    suspend fun getRecommendedUniversities(
        userData: UserData,
        maxCount: Int = 5
    ): List<RecommendedUniversity> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🎯 開始獲取推薦大學")
            Log.d(TAG, "   用戶 MBTI: ${userData.mbtiType}")
            Log.d(TAG, "   興趣: ${userData.interests}")
            Log.d(TAG, "   最多推薦: $maxCount 所")
            
            // 檢查是否有 MBTI 數據
            if (userData.mbtiType == null) {
                Log.w(TAG, "⚠️ 用戶未完成 MBTI 測評，返回空列表")
                return@withContext emptyList()
            }
            
            // 1. 獲取所有大學名稱
            Log.d(TAG, "📥 從 Firebase 載入大學列表...")
            val allUniversities = getAllUniversityNames()
            Log.d(TAG, "✅ 從 Firebase 獲取到 ${allUniversities.size} 所大學")
            
            if (allUniversities.isEmpty()) {
                Log.w(TAG, "⚠️ Firebase 中沒有大學數據，使用備用列表")
                return@withContext getDefaultRecommendations()
            }
            
            // 2. 使用 DeepSeek AI 分析並推薦
            Log.d(TAG, "🤖 開始呼叫 DeepSeek AI 進行分析...")
            val recommendations = analyzeAndRecommend(userData, allUniversities, maxCount)
            
            if (recommendations.isNotEmpty()) {
                Log.d(TAG, "✅ 成功獲取 ${recommendations.size} 個推薦")
                recommendations.forEachIndexed { index, rec ->
                    Log.d(TAG, "   ${index + 1}. ${rec.name} (匹配度: ${rec.matchScore}%)")
                }
            } else {
                Log.w(TAG, "⚠️ AI 未返回推薦結果")
            }
            
            recommendations
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取推薦大學失敗", e)
            getDefaultRecommendations()
        }
    }
    
    /**
     * 從 Firebase 獲取所有大學名稱
     */
    private suspend fun getAllUniversityNames(): List<String> {
        return try {
            val snapshot = firestore
                .collection("uni")
                .document("uni")
                .collection("universities")
                .get()
                .await()
            
            val universities = mutableListOf<String>()
            for (document in snapshot.documents) {
                val name = document.getString("name")
                if (!name.isNullOrBlank()) {
                    universities.add(name)
                }
            }
            
            universities
        } catch (e: Exception) {
            Log.e(TAG, "從 Firebase 獲取大學失敗", e)
            emptyList()
        }
    }
    
    /**
     * 使用 DeepSeek AI 分析並推薦大學
     */
    private suspend fun analyzeAndRecommend(
        userData: UserData,
        allUniversities: List<String>,
        maxCount: Int
    ): List<RecommendedUniversity> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildRecommendationPrompt(userData, allUniversities, maxCount)
            val aiResponse = callDeepSeekAPI(prompt)
            
            if (aiResponse != null) {
                parseRecommendations(aiResponse, allUniversities)
            } else {
                getDefaultRecommendations()
            }
        } catch (e: Exception) {
            Log.e(TAG, "AI 分析失敗", e)
            getDefaultRecommendations()
        }
    }
    
    /**
     * 構建 AI 提示詞
     */
    private fun buildRecommendationPrompt(
        userData: UserData,
        allUniversities: List<String>,
        maxCount: Int
    ): String {
        val userBackground = buildString {
            if (!userData.mbtiType.isNullOrBlank()) {
                appendLine("【MBTI 性格類型】")
                appendLine("類型：${userData.mbtiType}")
                userData.mbtiScores?.let { scores ->
                    appendLine("- 外向 (E) ${scores.eScore}% vs 內向 (I) ${scores.iScore}%")
                    appendLine("- 實感 (S) ${scores.sScore}% vs 直覺 (N) ${scores.nScore}%")
                    appendLine("- 思考 (T) ${scores.tScore}% vs 情感 (F) ${scores.fScore}%")
                    appendLine("- 判斷 (J) ${scores.jScore}% vs 知覺 (P) ${scores.pScore}%")
                }
                appendLine()
            }
            
            if (!userData.interests.isNullOrBlank()) {
                appendLine("【興趣愛好】")
                appendLine(userData.interests)
                appendLine()
            }
            
            if (!userData.idealUniversity.isNullOrBlank()) {
                appendLine("【理想大學】")
                appendLine(userData.idealUniversity)
                appendLine()
            }
            
            if (!userData.gradeLevel.isNullOrBlank()) {
                appendLine("【年級】${userData.gradeLevel}")
                appendLine()
            }
            
            if (userData.certificateCount > 0 || userData.awardCount > 0 || userData.volunteerHours > 0) {
                appendLine("【履歷成就】")
                appendLine("證書：${userData.certificateCount} 張")
                appendLine("獎狀：${userData.awardCount} 個")
                appendLine("義工時數：${userData.volunteerHours} 小時")
                
                if (userData.topCertificates.isNotEmpty()) {
                    appendLine("主要證書：")
                    userData.topCertificates.take(3).forEach { appendLine("• $it") }
                }
                
                if (userData.topAwards.isNotEmpty()) {
                    appendLine("主要獎項：")
                    userData.topAwards.take(3).forEach { appendLine("• $it") }
                }
            }
        }
        
        return """
你是一位專業的升學顧問，請根據以下用戶資料和可用的大學列表，推薦 $maxCount 所最適合該用戶的大學。

=== 用戶背景資料 ===
$userBackground

=== 可選擇的大學列表 ===
${allUniversities.joinToString("\n")}

===

⚠️ 重要要求：
1. 必須使用繁體中文回答
2. 只能從上述大學列表中選擇，不要推薦列表外的大學
3. 根據用戶的 MBTI 類型、興趣、履歷成就進行深度分析
4. 推薦要多樣化，包括不同類型、地區、排名的大學
5. 每所大學提供 1-2 句簡短的推薦理由（30-50字）
6. 給出 0-100 的匹配度分數

請以以下 JSON 格式回答（只返回 JSON，不要其他文字）：

{
  "recommendations": [
    {
      "name": "大學完整名稱（必須與列表完全一致）",
      "reason": "推薦理由（30-50字，說明為什麼適合該用戶）",
      "matchScore": 95
    }
  ]
}

範例：
{
  "recommendations": [
    {
      "name": "清華大學",
      "reason": "適合 INTJ 類型的深度研究型大學，工科實力強，符合您對 AI 的興趣",
      "matchScore": 95
    },
    {
      "name": "澳門大學",
      "reason": "本地優勢，國際化環境適合內向型學生，提供多元發展機會",
      "matchScore": 88
    }
  ]
}
        """.trimIndent()
    }
    
    /**
     * 調用 DeepSeek API
     */
    private suspend fun callDeepSeekAPI(prompt: String): String? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "📡 開始調用 DeepSeek API...")
            
            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val json = JSONObject().apply {
                put("model", "deepseek-chat")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("temperature", 0.7)
                put("max_tokens", 2000)
            }
            
            val requestBody = json.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(DEEPSEEK_API_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer $DEEPSEEK_API_KEY")
                .addHeader("Content-Type", "application/json")
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            Log.d(TAG, "📥 響應碼: ${response.code}")
            
            if (response.isSuccessful && responseBody != null) {
                val jsonResponse = JSONObject(responseBody)
                val choices = jsonResponse.getJSONArray("choices")
                if (choices.length() > 0) {
                    val content = choices.getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                    Log.d(TAG, "✅ DeepSeek API 調用成功")
                    return@withContext content
                }
            }
            
            Log.e(TAG, "❌ DeepSeek API 調用失敗: HTTP ${response.code}")
            null
        } catch (e: Exception) {
            Log.e(TAG, "❌ DeepSeek API 調用異常", e)
            null
        }
    }
    
    /**
     * 解析 AI 推薦結果
     */
    private fun parseRecommendations(
        aiResponse: String,
        allUniversities: List<String>
    ): List<RecommendedUniversity> {
        return try {
            val cleanedResponse = aiResponse
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            
            Log.d(TAG, "解析 AI 響應: ${cleanedResponse.take(200)}...")
            
            val json = JSONObject(cleanedResponse)
            val recommendations = json.getJSONArray("recommendations")
            
            val result = mutableListOf<RecommendedUniversity>()
            for (i in 0 until recommendations.length()) {
                val item = recommendations.getJSONObject(i)
                val name = item.getString("name")
                val reason = item.getString("reason")
                val matchScore = item.optInt("matchScore", 80)
                
                // 驗證大學是否在列表中
                if (allUniversities.any { it.contains(name) || name.contains(it) }) {
                    result.add(
                        RecommendedUniversity(
                            name = name,
                            universityId = name,  // 使用大學名稱作為 ID
                            reason = reason,
                            matchScore = matchScore,
                            logo = getUniversityLogo(name)
                        )
                    )
                    Log.d(TAG, "✅ 添加推薦: $name (匹配度: $matchScore%)")
                } else {
                    Log.w(TAG, "⚠️ 跳過不在列表中的大學: $name")
                }
            }
            
            if (result.isEmpty()) {
                Log.w(TAG, "AI 未返回有效推薦，使用默認列表")
                getDefaultRecommendations()
            } else {
                result
            }
        } catch (e: Exception) {
            Log.e(TAG, "解析 AI 推薦失敗", e)
            getDefaultRecommendations()
        }
    }
    
    /**
     * 獲取大學 Logo
     */
    private fun getUniversityLogo(name: String): String {
        return when {
            name.contains("清華") -> "🎓"
            name.contains("北京") || name.contains("北大") -> "🏛️"
            name.contains("復旦") -> "📚"
            name.contains("交通") -> "⚡"
            name.contains("澳門") -> "🌟"
            name.contains("香港") -> "🏙️"
            name.contains("台灣") || name.contains("台大") -> "🏛️"
            name.contains("科技") -> "💻"
            name.contains("師範") -> "👨‍🏫"
            else -> "🏫"
        }
    }
    
    /**
     * 獲取默認推薦（備用）
     */
    private fun getDefaultRecommendations(): List<RecommendedUniversity> {
        return listOf(
            RecommendedUniversity(
                name = "清華大學",
                universityId = "清華大學",
                reason = "頂尖研究型大學，工科實力強，適合深度學習",
                matchScore = 95,
                logo = "🎓"
            ),
            RecommendedUniversity(
                name = "北京大學",
                universityId = "北京大學",
                reason = "綜合實力頂尖，文理兼優，國際化程度高",
                matchScore = 93,
                logo = "🏛️"
            ),
            RecommendedUniversity(
                name = "復旦大學",
                universityId = "復旦大學",
                reason = "學術氛圍濃厚，商科和社科優勢明顯",
                matchScore = 90,
                logo = "📚"
            ),
            RecommendedUniversity(
                name = "上海交通大學",
                universityId = "上海交通大學",
                reason = "工程技術領先，創新能力強，就業前景優秀",
                matchScore = 92,
                logo = "⚡"
            ),
            RecommendedUniversity(
                name = "澳門大學",
                universityId = "澳門大學",
                reason = "本地優勢，中葡雙語環境，國際交流機會多",
                matchScore = 85,
                logo = "🌟"
            )
        )
    }
}




