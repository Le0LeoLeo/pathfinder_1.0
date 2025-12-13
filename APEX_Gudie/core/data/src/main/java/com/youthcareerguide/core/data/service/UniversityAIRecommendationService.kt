package com.youthcareerguide.core.data.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.utils.CoreAIPromptProvider
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * 大學AI推薦排序服務
 * 使用百度千帆4.5T模型，結合用戶資料對大學進行智能推薦排序
 * 
 * @author Youth Career Guide Team
 * @since 2024-11-16
 */
class UniversityAIRecommendationService(
    private val context: Context,
    private val userRepository: UserRepository
) {
    
    companion object {
        private const val TAG = "AIRecommendation"
        private const val MAX_UNIVERSITIES_TO_SCORE = 100 // 限制評分的大學數量，避免API調用過多
    }
    
    /**
     * 根據用戶資料對大學列表進行AI推薦排序
     * 
     * @param universities 待排序的大學列表
     * @param userId 用戶ID（可選，如果為null則使用當前登錄用戶）
     * @return 排序後的大學列表（推薦度從高到低）
     */
    suspend fun sortByAIRecommendation(
        universities: List<University>,
        userId: String? = null
    ): List<University> = withContext(Dispatchers.IO) {
        try {
            // 獲取用戶資料
            val user = getUserProfile(userId)
            if (user == null) {
                Log.w(TAG, "⚠️ 無法獲取用戶資料，使用默認排序（按QS排名）")
                return@withContext universities.sortedBy { it.qsRanking ?: Int.MAX_VALUE }
            }
            
            // 如果大學數量過多，先進行初步篩選
            val universitiesToScore = if (universities.size > MAX_UNIVERSITIES_TO_SCORE) {
                Log.d(TAG, "📊 大學數量過多（${universities.size}），先進行初步篩選")
                preFilterUniversities(universities, user).take(MAX_UNIVERSITIES_TO_SCORE)
            } else {
                universities
            }
            
            // 調用AI進行推薦評分
            val scoredUniversities = scoreUniversitiesWithAI(universitiesToScore, user)
            
            // 合併未評分的大學（按QS排名排序）
            val unscoredUniversities = universities.filter { uni ->
                !scoredUniversities.any { it.first.id == uni.id }
            }.sortedBy { it.qsRanking ?: Int.MAX_VALUE }
            
            // 合併結果：AI推薦的大學在前，其他大學在後
            val result = scoredUniversities.map { it.first } + unscoredUniversities
            
            Log.d(TAG, "✅ AI推薦排序完成：${scoredUniversities.size} 所大學已評分，${unscoredUniversities.size} 所大學使用默認排序")
            
            result
        } catch (e: Exception) {
            Log.e(TAG, "❌ AI推薦排序失敗: ${e.message}", e)
            // 發生錯誤時，使用默認排序（按QS排名）
            universities.sortedBy { it.qsRanking ?: Int.MAX_VALUE }
        }
    }
    
    /**
     * 獲取用戶資料
     */
    private suspend fun getUserProfile(userId: String?): User? {
        return try {
            val targetUserId = userId ?: UserSession.getCurrentUserId()
            if (targetUserId == null) {
                Log.w(TAG, "⚠️ 未找到當前用戶ID")
                return null
            }
            
            val result = userRepository.getUserById(targetUserId)
            when (result) {
                is com.youthcareerguide.core.common.Result.Success -> {
                    Log.d(TAG, "✅ 成功獲取用戶資料: ${result.data.name}")
                    result.data
                }
                is com.youthcareerguide.core.common.Result.Error -> {
                    Log.e(TAG, "❌ 獲取用戶資料失敗: ${result.exception.message}")
                    null
                }
                is com.youthcareerguide.core.common.Result.Loading -> {
                    Log.w(TAG, "⚠️ 用戶資料載入中...")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取用戶資料異常: ${e.message}", e)
            null
        }
    }
    
    /**
     * 初步篩選大學（基於用戶偏好）
     * 在調用AI之前，先根據用戶資料進行初步篩選，減少需要評分的大學數量
     */
    private fun preFilterUniversities(universities: List<University>, user: User): List<University> {
        val filtered = mutableListOf<University>()
        
        // 1. 優先考慮用戶理想大學
        if (user.dreamUniversity.isNotBlank()) {
            val dreamUni = universities.filter { 
                it.name.contains(user.dreamUniversity, ignoreCase = true) 
            }
            filtered.addAll(dreamUni)
        }
        
        // 2. 優先考慮用戶所在城市的大學
        if (user.city.isNotBlank()) {
            val cityUnis = universities.filter { 
                it.city == user.city && !filtered.contains(it)
            }
            filtered.addAll(cityUnis)
        }
        
        // 3. 根據預算篩選
        if (user.universityBudget.isNotBlank()) {
            val budget = parseBudget(user.universityBudget)
            if (budget > 0) {
                val budgetUnis = universities.filter { 
                    val tuition = it.undergraduateTuitionPerYear ?: it.tuition
                    tuition <= budget && !filtered.contains(it)
                }
                filtered.addAll(budgetUnis)
            }
        }
        
        // 4. 如果篩選結果不足，補充排名靠前的大學
        if (filtered.size < MAX_UNIVERSITIES_TO_SCORE) {
            val remaining = universities
                .filter { !filtered.contains(it) }
                .sortedBy { it.qsRanking ?: Int.MAX_VALUE }
                .take(MAX_UNIVERSITIES_TO_SCORE - filtered.size)
            filtered.addAll(remaining)
        }
        
        return filtered
    }
    
    /**
     * 使用AI對大學進行評分
     */
    private suspend fun scoreUniversitiesWithAI(
        universities: List<University>,
        user: User
    ): List<Pair<University, Double>> {
        try {
            // 獲取API Key
            val apiKey = getApiKey()
            if (apiKey.isEmpty()) {
                Log.e(TAG, "❌ API Key未配置")
                return emptyList()
            }
            
            // 構建提示詞
            val prompt = buildRecommendationPrompt(universities, user)
            
            // 調用AI API
            val qianfanApi = BaiduQianfanApi.create(apiKey)
            // 根據語言設定獲取對應的系統提示詞
            val systemPrompt = CoreAIPromptProvider.getUniversityScoringPrompt(context)
            val request = com.youthcareerguide.core.network.QianfanRequest(
                model = "ernie-4.5-turbo-128k",
                messages = listOf(
                    com.youthcareerguide.core.network.QianfanMessage(
                        role = "system",
                        content = systemPrompt
                    ),
                    com.youthcareerguide.core.network.QianfanMessage(
                        role = "user",
                        content = prompt
                    )
                ),
                temperature = 0.3, // 降低溫度以提高一致性
                max_tokens = 4000,
                web_search = null // 不需要網絡搜索
            )
            
            Log.d(TAG, "🤖 調用AI API進行推薦評分...")
            val response = qianfanApi.chat(request)
            
            if (response.hasError()) {
                Log.e(TAG, "❌ AI API返回錯誤: ${response.getErrorMessage()}")
                return emptyList()
            }
            
            val content = response.getContent()
            if (content.isBlank()) {
                Log.e(TAG, "❌ AI API返回空內容")
                return emptyList()
            }
            
            // 解析AI返回的評分
            return parseAIScores(content, universities)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ AI評分失敗: ${e.message}", e)
            return emptyList()
        }
    }
    
    /**
     * 構建推薦提示詞
     */
    private fun buildRecommendationPrompt(universities: List<University>, user: User): String {
        val sb = StringBuilder()
        
        // 用戶資料
        sb.append("## 用戶資料\n")
        sb.append("- 姓名: ${user.name}\n")
        if (user.age > 0) sb.append("- 年齡: ${user.age}歲\n")
        if (user.grade > 0) sb.append("- 年級: ${user.grade}年級\n")
        if (user.city.isNotBlank()) sb.append("- 所在城市: ${user.city}\n")
        if (user.dreamUniversity.isNotBlank()) sb.append("- 理想大學: ${user.dreamUniversity}\n")
        if (user.dreamMajor.isNotBlank()) sb.append("- 理想專業: ${user.dreamMajor}\n")
        if (user.interests.isNotBlank()) sb.append("- 興趣: ${user.interests}\n")
        if (user.universityBudget.isNotBlank()) sb.append("- 預算: ${user.universityBudget}\n")
        if (user.financialCapability.isNotBlank()) sb.append("- 經濟能力: ${user.financialCapability}\n")
        sb.append("\n")
        
        // 大學列表
        sb.append("## 大學列表\n")
        universities.forEachIndexed { index, uni ->
            sb.append("${index + 1}. ${uni.name}\n")
            sb.append("   - 城市: ${uni.city}\n")
            sb.append("   - 類型: ${uni.type}\n")
            if (uni.qsRanking != null) sb.append("   - QS排名: ${uni.qsRanking}\n")
            if (uni.ranking > 0) sb.append("   - 國內排名: ${uni.ranking}\n")
            val tuition = uni.undergraduateTuitionPerYear ?: uni.tuition
            if (tuition > 0) sb.append("   - 學費（年）: ${tuition} TWD\n")
            sb.append("\n")
        }
        
        // 要求
        sb.append("## 任務要求\n")
        sb.append("請根據用戶資料，為每所大學評分（0-100分），考慮因素包括：\n")
        sb.append("1. 用戶的理想大學和專業匹配度\n")
        sb.append("2. 地理位置便利性（用戶所在城市）\n")
        sb.append("3. 學費與用戶預算的匹配度\n")
        sb.append("4. 大學排名與用戶期望的匹配度\n")
        sb.append("5. 用戶興趣與大學特色的匹配度\n")
        sb.append("\n")
        sb.append("請以JSON格式返回，格式如下：\n")
        sb.append("{\n")
        sb.append("  \"scores\": [\n")
        sb.append("    {\"name\": \"大學名稱\", \"score\": 85, \"reason\": \"推薦理由\"},\n")
        sb.append("    ...\n")
        sb.append("  ]\n")
        sb.append("}\n")
        
        return sb.toString()
    }
    
    /**
     * 解析AI返回的評分
     */
    private fun parseAIScores(content: String, universities: List<University>): List<Pair<University, Double>> {
        return try {
            // 嘗試提取JSON（AI可能返回帶有markdown格式的JSON）
            val jsonContent = extractJSON(content)
            val json = JSONObject(jsonContent)
            val scoresArray = json.getJSONArray("scores")
            
            val scoreMap = mutableMapOf<String, Double>()
            for (i in 0 until scoresArray.length()) {
                val item = scoresArray.getJSONObject(i)
                val name = item.getString("name")
                val score = item.getDouble("score")
                scoreMap[name] = score
            }
            
            // 將評分映射到大學
            universities.mapNotNull { uni ->
                val score = scoreMap[uni.name] ?: return@mapNotNull null
                Pair(uni, score)
            }.sortedByDescending { it.second } // 按分數降序排序
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 解析AI評分失敗: ${e.message}", e)
            Log.d(TAG, "AI返回內容: $content")
            emptyList()
        }
    }
    
    /**
     * 從AI返回的內容中提取JSON
     */
    private fun extractJSON(content: String): String {
        // 嘗試找到JSON對象
        val jsonStart = content.indexOf('{')
        val jsonEnd = content.lastIndexOf('}')
        
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return content.substring(jsonStart, jsonEnd + 1)
        }
        
        // 如果找不到，嘗試找到```json代碼塊
        val codeBlockStart = content.indexOf("```json")
        if (codeBlockStart >= 0) {
            val start = content.indexOf('\n', codeBlockStart) + 1
            val end = content.indexOf("```", start)
            if (end > start) {
                return content.substring(start, end).trim()
            }
        }
        
        // 如果都找不到，返回原內容
        return content.trim()
    }
    
    /**
     * 解析預算字符串
     */
    private fun parseBudget(budgetStr: String): Int {
        return try {
            // 移除非數字字符（保留數字）
            val numbers = budgetStr.filter { it.isDigit() }
            if (numbers.isNotEmpty()) {
                numbers.toInt()
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * 獲取API Key
     */
    private fun getApiKey(): String {
        return try {
            val resourceId = context.resources.getIdentifier(
                "qianfan_api_key",
                "string",
                context.packageName
            )
            if (resourceId > 0) {
                context.getString(resourceId)
            } else {
                ""
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取API Key失敗: ${e.message}", e)
            ""
        }
    }
}

