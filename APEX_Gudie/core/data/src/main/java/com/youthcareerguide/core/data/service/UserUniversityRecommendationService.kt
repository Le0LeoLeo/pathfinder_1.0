package com.youthcareerguide.core.data.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.core.data.database.dao.UserUniversityRecommendationDao
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.UserUniversityRecommendation
import com.youthcareerguide.core.data.model.UserRecommendationSession
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.utils.CoreAIPromptProvider
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * 用戶大學AI推薦服務
 * 使用文心 Flash 模型（ernie-speed-128k）為用戶推薦適合的大學
 * 
 * 功能：
 * 1. 根據用戶資料自動生成大學推薦
 * 2. 保存推薦結果到數據庫
 * 3. 在用戶資料更新時重新生成推薦
 */
class UserUniversityRecommendationService(
    private val context: Context,
    private val userRepository: UserRepository,
    private val universityRepository: UniversityRepository,
    private val recommendationDao: UserUniversityRecommendationDao
) {
    
    companion object {
        private const val TAG = "UserUniRecommendation"
        private const val MODEL_NAME = "ernie-speed-128k" // 文心 Flash 模型
        private const val MAX_RECOMMENDATIONS = 20 // 最多推薦20所大學（已棄用，現在為所有大學評分）
        private const val MIN_RECOMMENDATIONS = 5 // 最少推薦5所大學（已棄用，現在為所有大學評分）
    }
    
    /**
     * 為用戶生成並保存AI推薦大學列表
     * 
     * @param userId 用戶ID
     * @param forceRefresh 是否強制刷新（即使已有推薦）
     * @return 推薦結果（成功返回推薦數量，失敗返回錯誤信息）
     */
    suspend fun generateAndSaveRecommendations(
        userId: String,
        forceRefresh: Boolean = false
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            // 1. 檢查用戶是否存在
            val userResult = userRepository.getUserById(userId)
            val user = when (userResult) {
                is com.youthcareerguide.core.common.Result.Success -> userResult.data
                else -> {
                    Log.e(TAG, "❌ 無法獲取用戶資料: $userId")
                    return@withContext Result.failure(Exception("無法獲取用戶資料"))
                }
            }
            
            // 2. 檢查是否已有推薦（如果不需要強制刷新）
            if (!forceRefresh) {
                val existingCount = recommendationDao.getRecommendationCount(userId)
                if (existingCount > 0) {
                    Log.d(TAG, "✅ 用戶已有推薦記錄（$existingCount 所），跳過生成")
                    return@withContext Result.success(existingCount)
                }
            }
            
            // 🔒 根據需求隱藏用戶設定的理想大學，避免影響AI排序
            val sanitizedUser = user.copy(dreamUniversity = "")
            
            // 3. 獲取所有大學列表（獲取最多500所大學用於推薦）
            val universitiesResult = universityRepository.getAll(limit = 500)
            val universities = when (universitiesResult) {
                is com.youthcareerguide.core.common.Result.Success -> {
                    if (universitiesResult.data.isEmpty()) {
                        Log.w(TAG, "⚠️ 大學列表為空")
                        return@withContext Result.failure(Exception("大學列表為空"))
                    }
                    universitiesResult.data
                }
                else -> {
                    Log.e(TAG, "❌ 無法獲取大學列表")
                    return@withContext Result.failure(Exception("無法獲取大學列表"))
                }
            }
            
            Log.d(TAG, "📚 獲取到 ${universities.size} 所大學")
            
            // 4. 創建推薦會話
            val sessionId = UUID.randomUUID().toString()
            val session = UserRecommendationSession(
                userId = userId,
                sessionId = sessionId,
                totalRecommendations = 0,
                modelUsed = MODEL_NAME,
                userProfileSnapshot = createUserProfileSnapshot(sanitizedUser),
                status = "pending"
            )
            recommendationDao.insertSession(session)
            
            // 5. 調用AI生成推薦（為所有大學評分）
            Log.d(TAG, "🤖 開始調用AI為所有大學評分（使用 $MODEL_NAME 模型）...")
            val recommendations = generateRecommendationsWithAI(sanitizedUser, universities)
            
            if (recommendations.isEmpty()) {
                // ⚠️ 若 AI 未返回任何有效推薦，記錄警告但仍然繼續，使用預設 0 分推薦
                Log.w(TAG, "⚠️ AI 未返回任何有效推薦，將為所有大學設置預設 0 分（未評分）")
            }
            
            // 6. 確保所有大學都有評分（如果AI沒有返回某些大學，給它們0分）
            val recommendationsMap = recommendations.associateBy { rec ->
                rec.universityFirebaseId ?: rec.universityName
            }
            val allRecommendations = universities.map { uni ->
                val key = uni.firebaseId ?: uni.name
                recommendationsMap[key] ?: RecommendationItem(
                    universityId = uni.id.takeIf { it > 0 },
                    universityFirebaseId = uni.firebaseId,
                    universityName = uni.name,
                    matchScore = 0.0, // 未返回的大學給0分
                    recommendationReason = "未評分"
                )
            }
            
            // 7. 保存推薦結果（按分數降序排序）
            val sortedRecommendations = allRecommendations.sortedByDescending { it.matchScore }
            val recommendationsToSave = sortedRecommendations.mapIndexed { index, rec ->
                UserUniversityRecommendation(
                    userId = userId,
                    sessionId = sessionId,
                    universityId = rec.universityId ?: 0,
                    universityFirebaseId = rec.universityFirebaseId,
                    universityName = rec.universityName,
                    matchScore = rec.matchScore,
                    recommendationReason = rec.recommendationReason,
                    rank = index + 1,
                    modelUsed = MODEL_NAME
                )
            }
            
            // 8. 刪除舊的推薦（如果強制刷新）
            if (forceRefresh) {
                recommendationDao.deleteAllRecommendationsByUserId(userId)
            }
            
            recommendationDao.insertRecommendations(recommendationsToSave)
            
            // 9. 更新會話狀態
            recommendationDao.updateSession(
                session.copy(
                    totalRecommendations = recommendationsToSave.size,
                    status = "completed",
                    completedAt = System.currentTimeMillis()
                )
            )
            
            Log.d(TAG, "✅ 評分生成完成：${recommendationsToSave.size} 所大學（已為所有大學評分）")
            Result.success(recommendationsToSave.size)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 生成推薦失敗: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    /**
     * 使用AI生成推薦列表
     */
    private suspend fun generateRecommendationsWithAI(
        user: User,
        universities: List<University>
    ): List<RecommendationItem> = withContext(Dispatchers.IO) {
        try {
            // 獲取API Key
            val apiKey = getApiKey()
            if (apiKey.isEmpty()) {
                Log.e(TAG, "❌ API Key未配置")
                return@withContext emptyList()
            }
            
            // 構建提示詞
            val prompt = buildRecommendationPrompt(user, universities)
            
            // 調用AI API
            val qianfanApi = BaiduQianfanApi.create(apiKey)
            // 根據語言設定獲取對應的系統提示詞
            val systemPrompt = CoreAIPromptProvider.getUniversityAdvisorPrompt(context)
            val request = QianfanRequest(
                model = MODEL_NAME, // 使用文心 Flash 模型
                messages = listOf(
                    QianfanMessage(
                        role = "system",
                        content = systemPrompt
                    ),
                    QianfanMessage(
                        role = "user",
                        content = prompt
                    )
                ),
                temperature = 0.3, // 降低溫度以提高一致性
                max_tokens = 4096, // 🚀 根據文心 Flash API 限制，max_tokens 最大為 4096
                web_search = null // Flash模型不需要網絡搜索
            )
            
            Log.d(TAG, "🤖 發送AI請求...")
            val response = qianfanApi.chat(request)
            
            if (response.hasError()) {
                Log.e(TAG, "❌ AI API返回錯誤: ${response.getErrorMessage()}")
                return@withContext emptyList()
            }
            
            // 檢查響應是否被截斷
            val finishReason = response.choices?.firstOrNull()?.finish_reason
            if (finishReason == "length") {
                Log.w(TAG, "⚠️ AI響應被截斷（達到max_tokens限制），JSON可能不完整")
            }
            
            val content = response.getContent()
            if (content.isBlank()) {
                Log.e(TAG, "❌ AI API返回空內容")
                return@withContext emptyList()
            }
            
            // 記錄內容長度，用於診斷
            Log.d(TAG, "📊 AI返回內容長度: ${content.length} 字符，finish_reason: $finishReason")
            
            // 解析AI返回的推薦
            parseAIRecommendations(content, universities)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ AI推薦生成失敗: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * 構建推薦提示詞
     */
    private fun buildRecommendationPrompt(user: User, universities: List<University>): String {
        val sb = StringBuilder()
        
        // 用戶資料
        sb.append("## 用戶資料\n")
        sb.append("- 姓名: ${user.name}\n")
        if (user.age > 0) sb.append("- 年齡: ${user.age}歲\n")
        if (user.grade > 0) sb.append("- 年級: ${user.grade}年級\n")
        if (user.city.isNotBlank()) sb.append("- 所在城市: ${user.city}\n")
        sb.append("- 理想大學: （使用者未提供或已隱藏，請依其他資料推論）\n")
        if (user.dreamMajor.isNotBlank()) sb.append("- 理想專業: ${user.dreamMajor}\n")
        if (user.interests.isNotBlank()) sb.append("- 興趣: ${user.interests}\n")
        if (user.universityBudget.isNotBlank()) sb.append("- 預算: ${user.universityBudget}\n")
        if (user.financialCapability.isNotBlank()) sb.append("- 經濟能力: ${user.financialCapability}\n")
        sb.append("\n")
        
            // 大學列表（只提供最關鍵、精簡的信息，避免內容過長導致 AI 輸出被截斷）
            sb.append("## 大學列表（共${universities.size}所，請為每所大學計算一個精確的匹配分數）\n")
            universities.forEachIndexed { index, uni ->
                // 盡量使用短鍵名，減少 token 消耗
                val tuition = uni.undergraduateTuitionPerYear ?: uni.tuition
                sb.append("${index + 1}. id=${uni.id}, name=${uni.name}, city=${uni.city}, type=${uni.type}")
                if (uni.qsRanking != null) sb.append(", qs=${uni.qsRanking}")
                if (uni.timesRanking != null) sb.append(", the=${uni.timesRanking}")
                if (uni.arwuRanking != null) sb.append(", arwu=${uni.arwuRanking}")
                if (uni.ranking > 0) sb.append(", rank=${uni.ranking}")
                if (tuition > 0) sb.append(", tuition=${tuition}")
                if (uni.firebaseId != null) sb.append(", fid=${uni.firebaseId}")
                sb.append("\n")
            }
            
            // 要求
            sb.append("## 任務要求\n")
            sb.append("請根據用戶資料，為上述列表中的每一所大學計算一個精確的匹配分數（0.0-100.0 分，支持小數，例如：85.5、92.3）。\n")
            sb.append("\n")
            sb.append("評分標準（必須綜合考慮以下因素，進行差異化評分）：\n")
            var criteriaIndex = 1
            if (user.dreamMajor.isNotBlank()) {
                sb.append("${criteriaIndex++}. 用戶的理想專業匹配度（如果用戶有填寫）\n")
            }
            sb.append("${criteriaIndex++}. 地理位置便利性（用戶所在城市）\n")
            sb.append("${criteriaIndex++}. 學費與用戶預算的匹配度\n")
            sb.append("${criteriaIndex++}. 大學排名與用戶期望的匹配度\n")
            sb.append("${criteriaIndex}. 用戶興趣與大學特色的匹配度\n")
            sb.append("\n")
            sb.append("**關鍵要求（必須嚴格遵守）：**\n")
            sb.append("1. **禁止返回相同分數**：每所大學的分數必須根據實際匹配度進行差異化評分，絕對不能都返回50或0。\n")
            sb.append("2. **分數分布要求**：\n")
            sb.append("   - 最適合用戶的3-5所大學：分數應在 80-100 之間\n")
            sb.append("   - 較適合的10-15所大學：分數應在 60-79 之間\n")
            sb.append("   - 一般適合的大學：分數應在 40-59 之間\n")
            sb.append("   - 不太適合的大學：分數應在 20-39 之間\n")
            sb.append("   - 非常不適合的大學：分數應在 0-19 之間\n")
            sb.append("3. 分數欄位名稱為 s，範圍：0.0-100.0（支持小數，例如：85.5、92.3，分數越高表示越適合）。\n")
            sb.append("4. 只需要返回分數，**不要返回推薦理由**，以避免輸出過長。\n")
            sb.append("5. 為了減少 token，請儘量壓縮輸出 JSON，鍵名使用 uid（對應 universityId）、name（大學名稱）、s（分數）。\n")
            sb.append("6. **關鍵**：返回的 uid 和 name 必須與上述列表中的 id 和 name **完全一致**，不要修改或簡化大學名稱。\n")
            sb.append("7. 儘量為列表中的每一所大學都提供評分；若內容過長無法全部輸出，請優先輸出最適合用戶的學校（分數高的）。\n")
            sb.append("\n")
            sb.append("評分示例（請參考此邏輯進行差異化評分）：\n")
            sb.append("- 如果用戶在北京，理想專業是計算機，預算充足：\n")
            sb.append("  - 北京的頂尖計算機專業大學：s=95.0\n")
            sb.append("  - 北京的其他計算機專業大學：s=85.0\n")
            sb.append("  - 其他城市的頂尖計算機專業大學：s=75.0\n")
            sb.append("  - 其他城市的普通計算機專業大學：s=65.0\n")
            sb.append("  - 非計算機專業的頂尖大學：s=50.0\n")
            sb.append("  - 完全不匹配的大學：s=20.0\n")
            sb.append("\n")
            sb.append("請以精簡 JSON 格式返回，示例如下（實際請包含多個項目，且分數必須有差異）：\n")
            sb.append("{\"recommendations\":[{\"uid\":1,\"name\":\"大學名稱\",\"s\":95.5},{\"uid\":2,\"name\":\"大學名稱2\",\"s\":72.3},{\"uid\":3,\"name\":\"大學名稱3\",\"s\":45.8}]}\n")
            sb.append("\n")
            sb.append("重要：只返回**純 JSON**，不要包含任何其他文字、說明或 markdown 代碼塊，")
            sb.append("不要換行或縮排，避免輸出過長導致被截斷。")
        
        return sb.toString()
    }
    
    /**
     * 解析AI返回的推薦
     */
    private fun parseAIRecommendations(
        content: String,
        universities: List<University>
    ): List<RecommendationItem> {
        return try {
            // 提取JSON（處理可能帶有 markdown / 額外說明的情況）
            val jsonContent = extractJSON(content)
            val json = JSONObject(jsonContent)
            val rawRecommendations = json.opt("recommendations")

            val recommendations = mutableListOf<RecommendationItem>()

            // 🔧 兼容不同格式：
            // - 正常情況：recommendations 是 JSONArray
            // - 有些情況：recommendations 是字串，裡面又包了一層 JSON 或 ```json 代碼塊
            // - 甚至可能是 JSONArray，但裡面混有 "```json" / "```" 等字串元素
            when (rawRecommendations) {
                is JSONArray -> {
                    // 逐個元素處理，避免 "Value ```json of type java.lang.String cannot be converted to JSONObject"
                    for (i in 0 until rawRecommendations.length()) {
                        val element = rawRecommendations.get(i)
                        val item = when (element) {
                            is JSONObject -> element
                            is String -> {
                                // 嘗試從字串中再提取 JSON（排除純 ```json / ``` 等無效內容）
                                val trimmed = element.trim()
                                if (trimmed.startsWith("```")) {
                                    // 純 markdown 標記，跳過
                                    continue
                                }

                                val cleaned = try {
                                    extractJSON(trimmed)
                                } catch (e: Exception) {
                                    Log.w(TAG, "⚠️ 跳過無法提取 JSON 的字串元素: ${e.message}")
                                    continue
                                }

                                val cleanTrim = cleaned.trim()
                                try {
                                    when {
                                        cleanTrim.startsWith("{") -> JSONObject(cleanTrim)
                                        cleanTrim.startsWith("[") -> {
                                            // 如果是一個陣列，取其中的每個物件
                                            val innerArray = JSONArray(cleanTrim)
                                            for (j in 0 until innerArray.length()) {
                                                val innerElem = innerArray.get(j)
                                                if (innerElem is JSONObject) {
                                                    // 將有效物件加入列表
                                                    recommendations.add(
                                                        buildRecommendationItem(innerElem, universities)
                                                            ?: continue
                                                    )
                                                }
                                            }
                                            // 已經處理完這個字串元素，跳過後續邏輯
                                            continue
                                        }
                                        else -> {
                                            Log.w(TAG, "⚠️ recommendations 字串元素不是有效的 JSON: $cleanTrim")
                                            continue
                                        }
                                    }
                                } catch (e: Exception) {
                                    Log.w(TAG, "⚠️ 解析 recommendations 字串元素失敗: ${e.message}")
                                    continue
                                }
                            }
                            else -> {
                                Log.w(TAG, "⚠️ recommendations 陣列中存在不支援的元素型別: ${element::class.java.simpleName}")
                                continue
                            }
                        }

                        // 將解析出的 JSONObject 轉換為 RecommendationItem
                        buildRecommendationItem(item, universities)?.let { recommendations.add(it) }
                    }
                }
                is String -> {
                    // 字串狀況：可能是 JSON 陣列 / 物件，或被 ```json 包裹
                    val cleaned = extractJSON(rawRecommendations)
                    val cleanTrim = cleaned.trim()
                    val array: JSONArray = try {
                        when {
                            cleanTrim.startsWith("[") -> JSONArray(cleanTrim)
                            cleanTrim.startsWith("{") -> JSONArray("[$cleanTrim]")
                            else -> {
                                Log.e(TAG, "❌ recommendations 字串內容不是有效的 JSON 陣列或物件: $cleanTrim")
                                return emptyList()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ recommendations 字串解析為 JSONArray 失敗: ${e.message}")
                        return emptyList()
                    }

                    for (i in 0 until array.length()) {
                        val element = array.get(i)
                        val item = when (element) {
                            is JSONObject -> element
                            is String -> {
                                val trimmed = element.trim()
                                if (trimmed.startsWith("```")) {
                                    continue
                                }
                                val innerClean = try {
                                    extractJSON(trimmed)
                                } catch (e: Exception) {
                                    Log.w(TAG, "⚠️ 跳過無法提取 JSON 的內層字串元素: ${e.message}")
                                    continue
                                }
                                val innerTrim = innerClean.trim()
                                try {
                                    if (innerTrim.startsWith("{")) {
                                        JSONObject(innerTrim)
                                    } else {
                                        Log.w(TAG, "⚠️ 內層字串元素不是有效的 JSON 物件: $innerTrim")
                                        continue
                                    }
                                } catch (e: Exception) {
                                    Log.w(TAG, "⚠️ 解析內層字串元素失敗: ${e.message}")
                                    continue
                                }
                            }
                            else -> {
                                Log.w(TAG, "⚠️ recommendations 字串解析出的陣列中存在不支援的型別: ${element::class.java.simpleName}")
                                continue
                            }
                        }

                        buildRecommendationItem(item, universities)?.let { recommendations.add(it) }
                    }
                }
                null -> {
                    Log.e(TAG, "❌ JSON 中缺少 recommendations 欄位")
                    return emptyList()
                }
                else -> {
                    Log.e(TAG, "❌ recommendations 欄位型別不支援: ${rawRecommendations::class.java.simpleName}")
                    return emptyList()
                }
            }
            
            if (recommendations.isEmpty()) {
                Log.w(TAG, "⚠️ recommendations 解析結果為空")
                return emptyList()
            }
            
            // 📊 統計分數分布，用於調試
            val scoreStats = recommendations.groupBy { 
                when {
                    it.matchScore >= 80 -> "80-100"
                    it.matchScore >= 60 -> "60-79"
                    it.matchScore >= 40 -> "40-59"
                    it.matchScore >= 20 -> "20-39"
                    else -> "0-19"
                }
            }
            val score50Count = recommendations.count { it.matchScore == 50.0 }
            val score0Count = recommendations.count { it.matchScore == 0.0 }
            val uniqueScores = recommendations.map { it.matchScore }.distinct().size
            
            Log.d(TAG, "📊 分數分布統計: 總數=${recommendations.size}, 唯一分數數=$uniqueScores")
            Log.d(TAG, "   分數50的數量: $score50Count, 分數0的數量: $score0Count")
            scoreStats.forEach { (range, items) ->
                Log.d(TAG, "   $range: ${items.size}所大學")
            }
            
            if (score50Count > recommendations.size * 0.5 || score0Count > recommendations.size * 0.5) {
                Log.w(TAG, "⚠️ 警告：超過50%的大學分數都是${if (score50Count > score0Count) "50" else "0"}，AI可能沒有進行差異化評分！")
            }
            
            // 按分數降序排序
            recommendations.sortedByDescending { it.matchScore }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 解析AI推薦失敗: ${e.message}")
            Log.d(TAG, "AI返回內容: $content")
            emptyList()
        }
    }

    /**
     * 將單個 JSON 物件轉換為 RecommendationItem，並且驗證大學是否存在
     */
    private fun buildRecommendationItem(
        item: JSONObject,
        universities: List<University>
    ): RecommendationItem? {
        return try {
                // 兼容多種鍵名：新格式 uid/s，舊格式 universityId/universityName/matchScore 等
                val universityId = when {
                    item.has("uid") -> item.optInt("uid", -1).takeIf { it >= 0 }
                    item.has("universityId") -> item.optInt("universityId", -1).takeIf { it >= 0 }
                    item.has("id") -> item.optInt("id", -1).takeIf { it >= 0 }
                    else -> null
                }

                val universityName = when {
                    item.has("name") -> item.optString("name")
                    item.has("universityName") -> item.optString("universityName")
                    else -> ""
                }

                // 分數優先使用精簡鍵 s，其次兼容舊鍵名，支持小數
                val rawScore = when {
                    item.has("s") -> item.optDouble("s", 0.0)
                    item.has("score") -> item.optDouble("score", 0.0)
                    item.has("matchScore") -> item.optDouble("matchScore", 0.0)
                    else -> item.optDouble("match_score", 0.0)
                }
                val matchScore = rawScore.coerceIn(0.0, 100.0)
                
                // 🔍 記錄AI返回的原始分數，用於調試
                if (matchScore == 50.0 || matchScore == 0.0) {
                    Log.w(TAG, "⚠️ 檢測到可能異常的分數: 大學='$universityName', 原始分數=$rawScore, 最終分數=$matchScore")
                }

                // 新格式為了節省 token 不再要求 reason，這裡給一個簡短的預設說明
                val reason = if (item.has("reason")) {
                    item.optString("reason")
                } else {
                    "根據用戶資料與學校特徵自動計算的匹配分數"
                }
                
                // 驗證大學是否存在（使用多種匹配策略）
                val normalizedAiName = normalizeUniversityName(universityName)
                val university = universities.find { uni ->
                    // 策略1: 優先匹配 ID（如果 AI 返回了 ID）
                    universityId != null && universityId > 0 && uni.id == universityId
                } ?: universities.find { uni ->
                    // 策略2: 精確匹配（忽略大小寫和首尾空格）
                    uni.name.trim().equals(universityName.trim(), ignoreCase = true)
                } ?: universities.find { uni ->
                    // 策略3: 標準化後匹配（移除多餘空格、標點等）
                    normalizeUniversityName(uni.name) == normalizedAiName
                } ?: universities.find { uni ->
                    // 策略4: 包含匹配（AI 返回的名稱包含在數據庫名稱中，或反之）
                    val normalizedDbName = normalizeUniversityName(uni.name)
                    normalizedAiName.isNotBlank() && (
                        normalizedDbName.contains(normalizedAiName, ignoreCase = true) ||
                        normalizedAiName.contains(normalizedDbName, ignoreCase = true)
                    )
                } ?: universities.find { uni ->
                    // 策略5: 部分匹配（至少 70% 字符匹配）
                    val normalizedDbName = normalizeUniversityName(uni.name)
                    if (normalizedAiName.length >= 3 && normalizedDbName.length >= 3) {
                        calculateSimilarity(normalizedAiName, normalizedDbName) >= 0.7
                    } else {
                        false
                    }
                }
            
            if (university != null) {
                RecommendationItem(
                    universityId = if (universityId != null && universityId > 0) universityId else university.id.takeIf { it > 0 },
                    universityFirebaseId = university.firebaseId,
                    universityName = university.name,
                    matchScore = matchScore,
                    recommendationReason = reason
                )
            } else {
                // 記錄更詳細的調試信息
                val sampleNames = universities.take(5).joinToString(", ") { it.name }
                Log.w(TAG, "⚠️ 找不到匹配的大學: id=$universityId, name='$universityName' (標準化後: '$normalizedAiName')")
                Log.d(TAG, "📋 數據庫中的前5所大學示例: $sampleNames")
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "⚠️ 解析單個推薦項失敗: ${e.message}")
            null
        }
    }
    
    /**
     * 從AI返回的內容中提取JSON
     * 
     * 🔧 增強版：處理截斷的JSON，嘗試修復不完整的字符串
     */
    private fun extractJSON(content: String): String {
        // 先去掉可能出現在開頭/結尾的 markdown 代碼塊標記，避免 "```json" 直接丟給 JSONObject
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return trimmed

        // 🔧 粗暴移除所有 ```json / ``` 標記，保留內容本身
        val fenceStripped = trimmed
            .replace("```json", "", ignoreCase = true)
            .replace("```", "")
            .trim()

        // 1️⃣ 先嘗試直接解析整個內容為 JSON（AI 有時已經返回純 JSON）
        try {
            JSONObject(fenceStripped)
            return fenceStripped
        } catch (e: Exception) {
            // 檢查是否是因為截斷導致的錯誤
            if (e.message?.contains("Unterminated string") == true || 
                e.message?.contains("End of input") == true) {
                Log.w(TAG, "⚠️ 檢測到JSON可能被截斷，嘗試修復...")
                // 嘗試修復截斷的字符串
                val repaired = tryRepairTruncatedJSON(fenceStripped)
                if (repaired != null) {
                    try {
                        JSONObject(repaired)
                        Log.d(TAG, "✅ 成功修復截斷的JSON")
                        return repaired
                    } catch (_: Exception) {
                        // 修復失敗，繼續其他方法
                    }
                }
            }
            // 不是 object，可能是 array 或其他格式，繼續處理
        }

        // 2️⃣ 使用括號匹配演算法，忽略字串中的花括號，準確找到最外層 JSON 對象
        var inString = false
        var escape = false
        var depth = 0
        var start = -1
        var end = -1

        for (i in fenceStripped.indices) {
            val c = fenceStripped[i]

            if (escape) {
                escape = false
                continue
            }

            if (c == '\\') {
                escape = true
                continue
            }

            if (c == '"') {
                inString = !inString
                continue
            }

            if (!inString) {
                if (c == '{') {
                    if (depth == 0) {
                        start = i
                    }
                    depth++
                } else if (c == '}') {
                    if (depth > 0) {
                        depth--
                        if (depth == 0 && start >= 0) {
                            end = i
                            break
                        }
                    }
                }
            }
        }

        if (start >= 0 && end > start) {
            return fenceStripped.substring(start, end + 1).trim()
        }
        
        // 3️⃣ 如果找不到 object，嘗試找到 ```json 或一般 ``` 代碼塊
        fun extractFromCodeFence(marker: String): String? {
            val codeBlockStart = fenceStripped.indexOf(marker)
            if (codeBlockStart >= 0) {
                val blockStart = fenceStripped.indexOf('\n', codeBlockStart).let { if (it == -1) -1 else it + 1 }
                if (blockStart <= 0 || blockStart >= fenceStripped.length) return null
                val blockEnd = fenceStripped.indexOf("```", blockStart)
                if (blockEnd > blockStart) {
                    return fenceStripped.substring(blockStart, blockEnd).trim()
                }
            }
            return null
        }

        extractFromCodeFence("```json")?.let { return it }
        extractFromCodeFence("```JSON")?.let { return it }
        extractFromCodeFence("```")?.let { return it }
        
        // 4️⃣ 最後退回原內容（可能是 array 或格式不規則的 JSON）
        return fenceStripped
    }
    
    /**
     * 嘗試修復被截斷的JSON字符串
     * 當JSON在字符串中間被截斷時，嘗試關閉未完成的字符串和對象
     */
    private fun tryRepairTruncatedJSON(json: String): String? {
        return try {
            var inString = false
            var escape = false
            var depth = 0
            var lastValidIndex = -1
            
            for (i in json.indices) {
                val c = json[i]
                
                if (escape) {
                    escape = false
                    continue
                }
                
                if (c == '\\') {
                    escape = true
                    continue
                }
                
                if (c == '"') {
                    inString = !inString
                    if (!inString) {
                        // 字符串已關閉，這是一個有效位置
                        lastValidIndex = i
                    }
                    continue
                }
                
                if (!inString) {
                    if (c == '{') {
                        depth++
                        lastValidIndex = i
                    } else if (c == '}') {
                        if (depth > 0) {
                            depth--
                            lastValidIndex = i
                        }
                    } else if (c == ',' || c == ':' || c == '[' || c == ']') {
                        lastValidIndex = i
                    }
                }
            }
            
            // 如果最後在字符串中，嘗試關閉它
            var repaired = if (inString) {
                // 在字符串中間被截斷，關閉字符串
                json.substring(0, lastValidIndex + 1) + "\""
            } else {
                json.substring(0, lastValidIndex + 1)
            }
            
            // 關閉所有未完成的對象和數組
            var openBraces = repaired.count { it == '{' } - repaired.count { it == '}' }
            var openBrackets = repaired.count { it == '[' } - repaired.count { it == ']' }
            
            // 如果最後一個字符是逗號，移除它
            if (repaired.trimEnd().endsWith(",")) {
                repaired = repaired.trimEnd().dropLast(1)
            }
            
            // 關閉未完成的數組
            repeat(openBrackets) {
                repaired += "]"
            }
            
            // 關閉未完成的對象
            repeat(openBraces) {
                repaired += "}"
            }
            
            repaired
        } catch (e: Exception) {
            Log.w(TAG, "⚠️ 修復截斷JSON失敗: ${e.message}")
            null
        }
    }
    
    /**
     * 標準化大學名稱，用於匹配
     * 移除多餘空格、統一標點符號、轉為小寫等
     */
    private fun normalizeUniversityName(name: String): String {
        if (name.isBlank()) return ""
        return name.trim()
            .lowercase()
            .replace(Regex("\\s+"), " ") // 將多個空格替換為單個空格
            .replace(Regex("[，,。.、]"), "") // 移除常見中文標點
            .replace(Regex("[()（）]"), "") // 移除括號
            .trim()
    }
    
    /**
     * 計算兩個字符串的相似度（使用簡單的字符重疊率）
     * 返回 0.0 到 1.0 之間的值，1.0 表示完全相同
     */
    private fun calculateSimilarity(str1: String, str2: String): Double {
        if (str1 == str2) return 1.0
        if (str1.isEmpty() || str2.isEmpty()) return 0.0
        
        val longer = if (str1.length > str2.length) str1 else str2
        val shorter = if (str1.length > str2.length) str2 else str1
        
        // 計算最長公共子序列的長度（簡化版）
        var matches = 0
        var shorterIndex = 0
        for (char in longer) {
            if (shorterIndex < shorter.length && char == shorter[shorterIndex]) {
                matches++
                shorterIndex++
            }
        }
        
        // 如果完全匹配，返回 1.0
        if (matches == shorter.length && shorter.length == longer.length) return 1.0
        
        // 計算相似度：匹配字符數 / 較長字符串的長度
        return matches.toDouble() / longer.length
    }
    
    /**
     * 創建用戶資料快照（JSON格式）
     */
    private fun createUserProfileSnapshot(user: User): String {
        return try {
            val json = JSONObject().apply {
                put("name", user.name)
                put("age", user.age)
                put("grade", user.grade)
                put("city", user.city)
                put("dreamMajor", user.dreamMajor)
                put("interests", user.interests)
                put("universityBudget", user.universityBudget)
                put("financialCapability", user.financialCapability)
            }
            json.toString()
        } catch (e: Exception) {
            Log.e(TAG, "創建用戶資料快照失敗: ${e.message}")
            "{}"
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
    
    /**
     * 推薦項目數據類
     */
private data class RecommendationItem(
    val universityId: Int?,
    val universityFirebaseId: String?,
        val universityName: String,
        val matchScore: Double, // 支持小數分數（0.0-100.0）
        val recommendationReason: String
    )
}



