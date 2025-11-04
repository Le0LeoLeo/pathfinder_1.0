package com.youthcareerguide.app.interview.service

import android.content.Context
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.data.InterviewScore
import com.youthcareerguide.core.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

/**
 * 面试评分服务
 */
class InterviewScoringService(private val context: Context) {
    
    /**
     * 生成面试评分
     */
    suspend fun generateInterviewScore(
        interviewHistory: List<String>,
        user: User?,
        interviewDuration: Long,
        questionsAnswered: Int,
        averageResponseTime: Long,
        emotionAnalysis: Map<String, Int>
    ): Result<InterviewScore> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildScoringPrompt(context, interviewHistory, user, interviewDuration, questionsAnswered, averageResponseTime, emotionAnalysis)
            
            // 使用百度千帆API生成评分
            val response = callBaiduQianfanAPI(prompt)
            
            if (response.isSuccess) {
                val score = parseScoreResponse(response.getOrNull() ?: "", interviewDuration, questionsAnswered, averageResponseTime, emotionAnalysis)
                Result.success(score)
            } else {
                android.util.Log.w("InterviewScoringService", "API调用失败，使用默认评分: ${response.exceptionOrNull()?.message}")
                // 返回默认评分而不是失败
                val defaultScore = createDefaultScore(interviewDuration, questionsAnswered, averageResponseTime, emotionAnalysis)
                Result.success(defaultScore)
            }
        } catch (e: Exception) {
            android.util.Log.e("InterviewScoringService", "评分生成异常，使用默认评分: ${e.message}")
            // 返回默认评分而不是失败
            val defaultScore = createDefaultScore(interviewDuration, questionsAnswered, averageResponseTime, emotionAnalysis)
            Result.success(defaultScore)
        }
    }
    
    /**
     * 构建评分提示词
     */
    private fun buildScoringPrompt(
        context: Context,
        interviewHistory: List<String>,
        user: User?,
        interviewDuration: Long,
        questionsAnswered: Int,
        averageResponseTime: Long,
        emotionAnalysis: Map<String, Int>
    ): String {
        val userBackground = user?.let { u ->
            """
            候選人背景資訊：
            - 姓名：${u.name}
            - 年齡：${u.age}歲
            - 年級：${u.grade}年級
            - 興趣領域：${u.interests}
            - 理想大學：${u.dreamUniversity}
            """
        } ?: context.getString(R.string.interview_candidate_info_not_provided)
        
        val durationMinutes = interviewDuration / (1000 * 60)
        val avgResponseSeconds = averageResponseTime / 1000
        
        val emotionSummary = emotionAnalysis.entries.joinToString(", ") { "${it.key}: ${it.value}次" }
        
        return """
            你是一位資深的面試官和職業發展顧問，請根據以下完整的面試數據對候選人進行專業、客觀、嚴格的評分分析。
            必須使用繁體中文回答。

            ===== 候選人背景資訊 =====
            $userBackground

            ===== 完整面試對話記錄 =====
            ${interviewHistory.joinToString("\n\n")}

            ===== 面試統計數據 =====
            - 面試總時長：${durationMinutes}分鐘
            - 回答問題數量：${questionsAnswered}個問題
            - 平均回答時間：${avgResponseSeconds}秒
            - 情緒狀態分析：$emotionSummary

            ===== 評分標準與要求 =====
            
            【時間權重評分規則】（針對高中生練習調整）
            1. 面試時長1-3分鐘：最高65分（初步練習，基礎評估）
            2. 面試時長3-5分鐘：最高75分（基本完整，可給予合理評分）
            3. 面試時長5-8分鐘：最高85分（較完整的練習，可進行較全面評估）
            4. 面試時長8-12分鐘：最高95分（充分練習，可給予較高評分）
            5. 面試時長12分鐘以上：最高100分（全面練習，可進行完整評估）
            
            注意：這是練習性質的面試，應鼓勵性評分，給予建設性建議。

            【五大評分維度】（每個維度0-100分）
            1. 溝通表達能力：
               - 語言表達清晰度、邏輯性
               - 回答的完整性和連貫性
               - 與面試官的互動品質
               - 表達方式的專業性和親和力

            2. 技術專業能力：
               - 專業知識的掌握程度
               - 技術理解的深度和廣度
               - 對行業趨勢的認知
               - 實際應用能力展示

            3. 問題解決能力：
               - 分析問題的思路和方法
               - 解決方案的創新性和可行性
               - 面對困難時的應對策略
               - 批判性思維能力

            4. 自信度與臨場表現：
               - 回答時的自信程度
               - 面對壓力時的表現
               - 情緒管理和穩定性
               - 自我認知的準確性

            5. 職業素養與專業度：
               - 職業態度和敬業精神
               - 學習能力和成長潛力
               - 團隊合作意識
               - 職業規劃和發展目標

            ===== 輸出格式要求 =====
            請嚴格按照以下JSON格式返回評分結果，不要添加任何其他內容：
            {
                "overallScore": 總分(0-100的整數),
                "communicationScore": 溝通表達能力分數(0-100的整數),
                "technicalScore": 技術專業能力分數(0-100的整數),
                "problemSolvingScore": 問題解決能力分數(0-100的整數),
                "confidenceScore": 自信度與臨場表現分數(0-100的整數),
                "professionalismScore": 職業素養與專業度分數(0-100的整數),
                "detailedFeedback": getString(R.string.interview_default_detailed_feedback),
                "strengths": [getString(R.string.interview_default_strength_1), getString(R.string.interview_default_strength_2), getString(R.string.interview_default_strength_3)],
                "improvements": [getString(R.string.interview_default_improvement_1), getString(R.string.interview_default_improvement_2), getString(R.string.interview_default_improvement_3)],
                "recommendation": getString(R.string.interview_default_recommendation),
                "scoringReason": getString(R.string.interview_default_scoring_reason)
            }

            ===== 評分原則 =====
            1. 必須基於實際面試表現進行客觀評分
            2. 面試時間越短，評分越嚴格，不能給高分
            3. 評分要反映候選人的真實能力水準
            4. 評價要具體、有針對性，避免空泛
            5. 如果面試時間過短或問題過少，必須給出相應低分
            6. 重點關注回答的品質而非數量
            7. 考慮候選人的背景和年級，給出合理的期望
        """.trimIndent()
    }
    
    /**
     * 调用DeepSeek API进行评分
     */
    private suspend fun callBaiduQianfanAPI(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("InterviewScoringService", "使用DeepSeek API进行评分")
            
            // 调用DeepSeek API
            val response = callDeepSeekAPI(prompt)
            
            Result.success(response)
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewScoringService", "DeepSeek API调用异常: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 调用DeepSeek API
     */
    private suspend fun callDeepSeekAPI(prompt: String): String = withContext(Dispatchers.IO) {
        try {
            val apiKey = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
            val url = URL("https://api.deepseek.com/v1/chat/completions")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            
            val requestBody = JSONObject().apply {
                put("model", "deepseek-chat")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", """
                            你是一位资深的面试官和职业发展顾问，拥有丰富的面试评估经验。你需要根据面试数据给出专业、客观、严格的评分分析。

                            【核心评分原则】
                            1. 客观公正：基于实际面试表现进行评分，不受主观偏见影响
                            2. 时间权重：面试时间越短，评分越严格，不能给高分
                            3. 质量导向：重点关注回答质量而非数量
                            4. 背景适配：考虑候选人背景和年级，给出合理期望
                            5. 具体分析：评价要具体、有针对性，避免空泛

                            【时间权重评分规则】
                            - 面试时长0-2分钟：最高30分（时间过短，无法充分评估）
                            - 面试时长3-5分钟：最高50分（时间较短，评估范围有限）
                            - 面试时长6-10分钟：最高70分（时间适中，可进行基本评估）
                            - 面试时长11-15分钟：最高85分（时间充足，可进行较好评估）
                            - 面试时长15分钟以上：最高100分（时间充分，可进行全面评估）

                            【五大评分维度】
                            1. 沟通表达能力：语言表达、逻辑性、完整性、互动质量
                            2. 技术专业能力：专业知识、理解深度、行业认知、应用能力
                            3. 问题解决能力：分析思路、解决方案、应对策略、批判思维
                            4. 自信度与临场表现：自信程度、压力应对、情绪管理、自我认知
                            5. 职业素养与专业度：职业态度、学习能力、团队意识、发展规划

                            请严格按照以上标准进行评分，确保评分客观、公正、有建设性。
                        """.trimIndent())
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("max_tokens", 2000)
                put("temperature", 0.3) // 降低随机性，确保评分一致性
                put("stream", false)
            }
            
            connection.outputStream.use { outputStream ->
                outputStream.write(requestBody.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            val response = if (responseCode == 200) {
                connection.inputStream.bufferedReader().readText()
            } else {
                connection.errorStream.bufferedReader().readText()
            }
            
            if (responseCode == 200) {
                val jsonResponse = JSONObject(response)
                val choices = jsonResponse.getJSONArray("choices")
                if (choices.length() > 0) {
                    val choice = choices.getJSONObject(0)
                    val message = choice.getJSONObject("message")
                    val content = message.getString("content")
                    
                    android.util.Log.d("InterviewScoringService", "DeepSeek API调用成功")
                    content
                } else {
                    throw Exception("DeepSeek API返回空响应")
                }
            } else {
                android.util.Log.e("InterviewScoringService", "DeepSeek API调用失败: $responseCode, $response")
                throw Exception("DeepSeek API调用失败: $responseCode")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewScoringService", "DeepSeek API调用异常: ${e.message}")
            throw e
        }
    }
    
    
    /**
     * 获取百度访问令牌
     */
    private suspend fun getBaiduAccessToken(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = context.getString(R.string.qianfan_api_key)
            val secretKey = context.getString(R.string.qianfan_secret_key)
            
            val url = URL("https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id=$apiKey&client_secret=$secretKey")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            
            val responseCode = connection.responseCode
            val response = if (responseCode == 200) {
                connection.inputStream.bufferedReader().readText()
            } else {
                connection.errorStream.bufferedReader().readText()
            }
            
            if (responseCode == 200) {
                val jsonResponse = JSONObject(response)
                val accessToken = jsonResponse.optString("access_token")
                if (accessToken.isNotEmpty()) {
                    Result.success(accessToken)
                } else {
                    Result.failure(Exception("访问令牌为空"))
                }
            } else {
                android.util.Log.e("InterviewScoringService", "获取访问令牌失败: $responseCode, $response")
                Result.failure(Exception("获取访问令牌失败: $responseCode"))
            }
        } catch (e: Exception) {
            android.util.Log.e("InterviewScoringService", "获取访问令牌异常: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 解析评分响应
     */
    private fun parseScoreResponse(
        response: String,
        interviewDuration: Long,
        questionsAnswered: Int,
        averageResponseTime: Long,
        emotionAnalysis: Map<String, Int>
    ): InterviewScore {
        return try {
            android.util.Log.d("InterviewScoringService", "开始解析DeepSeek评分响应")
            
            // 清理响应内容，提取JSON部分
            val cleanedResponse = response.trim()
            val jsonStart = cleanedResponse.indexOf('{')
            val jsonEnd = cleanedResponse.lastIndexOf('}')
            
            val jsonString = if (jsonStart >= 0 && jsonEnd > jsonStart) {
                cleanedResponse.substring(jsonStart, jsonEnd + 1)
            } else {
                cleanedResponse
            }
            
            android.util.Log.d("InterviewScoringService", "提取的JSON: $jsonString")
            
            // 尝试解析JSON响应
            val jsonResponse = JSONObject(jsonString)
            
            val score = InterviewScore(
                overallScore = jsonResponse.optInt("overallScore", 75),
                communicationScore = jsonResponse.optInt("communicationScore", 75),
                technicalScore = jsonResponse.optInt("technicalScore", 75),
                problemSolvingScore = jsonResponse.optInt("problemSolvingScore", 75),
                confidenceScore = jsonResponse.optInt("confidenceScore", 75),
                professionalismScore = jsonResponse.optInt("professionalismScore", 75),
                detailedFeedback = jsonResponse.optString("detailedFeedback", "面试表现良好，有改进空间。"),
                strengths = parseStringArray(jsonResponse.optJSONArray("strengths")),
                improvements = parseStringArray(jsonResponse.optJSONArray("improvements")),
                recommendation = jsonResponse.optString("recommendation", "继续努力，提升专业技能。"),
                scoringReason = jsonResponse.optString("scoringReason", "基于面试表现的综合评估"),
                interviewDuration = interviewDuration,
                questionsAnswered = questionsAnswered,
                averageResponseTime = averageResponseTime,
                emotionAnalysis = emotionAnalysis
            )
            
            android.util.Log.d("InterviewScoringService", "DeepSeek评分解析成功: 总分=${score.overallScore}")
            score
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewScoringService", "解析DeepSeek评分响应失败: ${e.message}")
            android.util.Log.e("InterviewScoringService", "原始响应: $response")
            // 返回默认评分
            createDefaultScore(interviewDuration, questionsAnswered, averageResponseTime, emotionAnalysis)
        }
    }
    
    /**
     * 解析字符串数组
     */
    private fun parseStringArray(jsonArray: org.json.JSONArray?): List<String> {
        if (jsonArray == null) return emptyList()
        
        val list = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            jsonArray.optString(i)?.let { list.add(it) }
        }
        return list
    }
    
    /**
     * 创建默认评分
     */
    private fun createDefaultScore(
        interviewDuration: Long,
        questionsAnswered: Int,
        averageResponseTime: Long,
        emotionAnalysis: Map<String, Int>
    ): InterviewScore {
        val durationMinutes = interviewDuration / (1000 * 60)
        
        // 根据面试时长调整默认分数（针对高中生练习）
        val baseScore = when {
            durationMinutes <= 3 -> 55  // 初步练习，给予鼓励性分数
            durationMinutes <= 5 -> 65  // 基本完整
            durationMinutes <= 8 -> 75  // 较完整的练习
            durationMinutes <= 12 -> 85 // 充分练习
            else -> 90              // 全面练习
        }
        
        return InterviewScore(
            overallScore = baseScore,
            communicationScore = baseScore,
            technicalScore = baseScore,
            problemSolvingScore = baseScore,
            confidenceScore = baseScore,
            professionalismScore = baseScore,
            detailedFeedback = "這是一次很好的練習！建議繼續努力，每次面試後都總結經驗。",
            strengths = listOf("勇於嘗試面試練習", "積極參與", "願意接受挑戰"),
            improvements = listOf("可以嘗試更長時間的面試", "深入思考問題", "充實專業知識"),
            recommendation = "持續練習是提升面試能力的最好方法。建議每週進行1-2次練習，並總結經驗。",
            scoringReason = "基於${durationMinutes}分鐘的練習面試，給予鼓勵性評分${baseScore}分。這是很好的開始！",
            interviewDuration = interviewDuration,
            questionsAnswered = questionsAnswered,
            averageResponseTime = averageResponseTime,
            emotionAnalysis = emotionAnalysis
        )
    }
}
