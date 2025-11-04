package com.youthcareerguide.app.interview.service

import android.content.Context
import android.content.SharedPreferences
import com.youthcareerguide.app.interview.data.InterviewRecord
import com.youthcareerguide.app.interview.data.InterviewScore
import com.youthcareerguide.core.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.*

/**
 * 面试记录管理服务
 */
class InterviewRecordService(private val context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("interview_records", Context.MODE_PRIVATE)
    
    companion object {
        private const val RECORDS_KEY = "interview_records"
        private const val MAX_RECORDS = 50 // 最多保存50条记录
    }
    
    /**
     * 保存面试记录
     */
    suspend fun saveInterviewRecord(
        score: InterviewScore,
        user: User?,
        interviewHistory: List<String>,
        emotionAnalysis: Map<String, Int>,
        detailedConversation: List<com.youthcareerguide.app.interview.data.ConversationRecord>,
        deepSeekScore: com.youthcareerguide.app.interview.data.DeepSeekScore?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val record = InterviewRecord(
                id = UUID.randomUUID().toString(),
                date = Date(),
                duration = score.interviewDuration,
                questionsAnswered = score.questionsAnswered,
                overallScore = score.overallScore,
                communicationScore = score.communicationScore,
                technicalScore = score.technicalScore,
                problemSolvingScore = score.problemSolvingScore,
                confidenceScore = score.confidenceScore,
                professionalismScore = score.professionalismScore,
                detailedFeedback = score.detailedFeedback,
                strengths = score.strengths,
                improvements = score.improvements,
                recommendation = score.recommendation,
                user = user,
                interviewHistory = interviewHistory,
                emotionAnalysis = emotionAnalysis,
                detailedConversation = detailedConversation,
                deepSeekScore = deepSeekScore
            )
            
            val records = getAllRecords().toMutableList()
            records.add(0, record) // 添加到开头
            
            // 限制记录数量
            if (records.size > MAX_RECORDS) {
                records.removeAt(records.size - 1)
            }
            
            saveRecordsToStorage(records)
            
            android.util.Log.d("InterviewRecordService", "面试记录保存成功: ${record.id}")
            android.util.Log.d("InterviewRecordService", "包含 ${detailedConversation.size} 条详细对话记录")
            android.util.Log.d("InterviewRecordService", "DeepSeek评分: ${deepSeekScore != null}")
            Result.success(record.id)
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewRecordService", "保存面试记录失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 获取所有面试记录
     */
    suspend fun getAllRecords(): List<InterviewRecord> = withContext(Dispatchers.IO) {
        try {
            val recordsJson = sharedPreferences.getString(RECORDS_KEY, null)
            if (recordsJson == null) {
                return@withContext emptyList()
            }
            
            val jsonArray = JSONArray(recordsJson)
            val records = mutableListOf<InterviewRecord>()
            
            for (i in 0 until jsonArray.length()) {
                val recordJson = jsonArray.getJSONObject(i)
                val record = parseRecordFromJson(recordJson)
                records.add(record)
            }
            
            android.util.Log.d("InterviewRecordService", "获取面试记录成功: ${records.size}条")
            records
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewRecordService", "获取面试记录失败: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * 根据ID获取面试记录
     */
    suspend fun getRecordById(id: String): InterviewRecord? = withContext(Dispatchers.IO) {
        try {
            val records = getAllRecords()
            records.find { it.id == id }
        } catch (e: Exception) {
            android.util.Log.e("InterviewRecordService", "获取面试记录失败: ${e.message}")
            null
        }
    }
    
    /**
     * 删除面试记录
     */
    suspend fun deleteRecord(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val records = getAllRecords().toMutableList()
            val removed = records.removeAll { it.id == id }
            
            if (removed) {
                saveRecordsToStorage(records)
                android.util.Log.d("InterviewRecordService", "面试记录删除成功: $id")
                Result.success(Unit)
            } else {
                Result.failure(Exception("记录不存在"))
            }
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewRecordService", "删除面试记录失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 清空所有面试记录
     */
    suspend fun clearAllRecords(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().remove(RECORDS_KEY).apply()
            android.util.Log.d("InterviewRecordService", "所有面试记录已清空")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("InterviewRecordService", "清空面试记录失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 获取面试统计信息
     */
    suspend fun getInterviewStatistics(): InterviewStatistics = withContext(Dispatchers.IO) {
        try {
            val records = getAllRecords()
            
            if (records.isEmpty()) {
                return@withContext InterviewStatistics()
            }
            
            val totalInterviews = records.size
            val averageScore = records.map { it.overallScore }.average().toInt()
            val bestScore = records.maxOfOrNull { it.overallScore } ?: 0
            val totalDuration = records.sumOf { it.duration }
            val averageDuration = totalDuration / records.size
            
            val scoreDistribution = mutableMapOf<String, Int>()
            records.forEach { record ->
                val level = record.getScoreLevel()
                scoreDistribution[level] = scoreDistribution.getOrDefault(level, 0) + 1
            }
            
            InterviewStatistics(
                totalInterviews = totalInterviews,
                averageScore = averageScore,
                bestScore = bestScore,
                totalDuration = totalDuration,
                averageDuration = averageDuration,
                scoreDistribution = scoreDistribution
            )
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewRecordService", "获取面试统计失败: ${e.message}")
            InterviewStatistics()
        }
    }
    
    /**
     * 保存记录到存储
     */
    private fun saveRecordsToStorage(records: List<InterviewRecord>) {
        val jsonArray = JSONArray()
        records.forEach { record ->
            jsonArray.put(recordToJson(record))
        }
        
        sharedPreferences.edit()
            .putString(RECORDS_KEY, jsonArray.toString())
            .apply()
    }
    
    /**
     * 将记录转换为JSON
     */
    private fun recordToJson(record: InterviewRecord): JSONObject {
        return JSONObject().apply {
            put("id", record.id)
            put("date", record.date.time)
            put("duration", record.duration)
            put("questionsAnswered", record.questionsAnswered)
            put("overallScore", record.overallScore)
            put("communicationScore", record.communicationScore)
            put("technicalScore", record.technicalScore)
            put("problemSolvingScore", record.problemSolvingScore)
            put("confidenceScore", record.confidenceScore)
            put("professionalismScore", record.professionalismScore)
            put("detailedFeedback", record.detailedFeedback)
            put("strengths", JSONArray(record.strengths))
            put("improvements", JSONArray(record.improvements))
            put("recommendation", record.recommendation)
            
            // 保存用户信息
            record.user?.let { user ->
                put("user", JSONObject().apply {
                    put("id", user.id)
                    put("name", user.name)
                    put("age", user.age)
                    put("grade", user.grade)
                    put("interests", user.interests)
                    put("dreamUniversity", user.dreamUniversity)
                    put("phone", user.phone ?: "")
                    put("avatar", user.avatar ?: "")
                    put("createdAt", user.createdAt)
                    put("updatedAt", user.updatedAt)
                })
            }
            
            // 保存面试历史
            put("interviewHistory", JSONArray(record.interviewHistory))
            
            // 保存情绪分析
            val emotionJson = JSONObject()
            record.emotionAnalysis.forEach { (emotion, count) ->
                emotionJson.put(emotion, count)
            }
            put("emotionAnalysis", emotionJson)
            
            // 保存詳細對話記錄
            val conversationArray = JSONArray()
            record.detailedConversation.forEach { conversation ->
                conversationArray.put(JSONObject().apply {
                    put("question", conversation.question)
                    put("answer", conversation.answer)
                    put("aiResponse", conversation.aiResponse ?: "")
                    put("emotion", conversation.emotion ?: "")
                    put("timestamp", conversation.timestamp)
                    put("responseTime", conversation.responseTime)
                    put("questionType", conversation.questionType ?: "")
                })
            }
            put("detailedConversation", conversationArray)
            
            // 保存DeepSeek評分
            record.deepSeekScore?.let { deepSeekScore ->
                put("deepSeekScore", JSONObject().apply {
                    put("overallScore", deepSeekScore.overallScore)
                    put("communicationScore", deepSeekScore.communicationScore)
                    put("technicalScore", deepSeekScore.technicalScore)
                    put("problemSolvingScore", deepSeekScore.problemSolvingScore)
                    put("confidenceScore", deepSeekScore.confidenceScore)
                    put("professionalismScore", deepSeekScore.professionalismScore)
                    put("detailedFeedback", deepSeekScore.detailedFeedback)
                    put("strengths", JSONArray(deepSeekScore.strengths))
                    put("improvements", JSONArray(deepSeekScore.improvements))
                    put("recommendation", deepSeekScore.recommendation)
                    put("scoringReason", deepSeekScore.scoringReason)
                    put("rawResponse", deepSeekScore.rawResponse)
                    put("evaluationTimestamp", deepSeekScore.evaluationTimestamp)
                })
            }
        }
    }
    
    /**
     * 从JSON解析记录
     */
    private fun parseRecordFromJson(json: JSONObject): InterviewRecord {
        val user = if (json.has("user")) {
            val userJson = json.getJSONObject("user")
            User(
                id = userJson.optString("id", ""),
                name = userJson.optString("name", ""),
                age = userJson.optInt("age", 0),
                grade = userJson.optInt("grade", 0),
                interests = userJson.optString("interests", ""),
                dreamUniversity = userJson.optString("dreamUniversity", ""),
                phone = userJson.optString("phone", ""),
                avatar = userJson.optString("avatar").takeIf { it.isNotEmpty() },
                createdAt = userJson.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = userJson.optLong("updatedAt", System.currentTimeMillis())
            )
        } else null
        
        val interviewHistory = mutableListOf<String>()
        if (json.has("interviewHistory")) {
            val historyArray = json.getJSONArray("interviewHistory")
            for (i in 0 until historyArray.length()) {
                interviewHistory.add(historyArray.getString(i))
            }
        }
        
        val emotionAnalysis = mutableMapOf<String, Int>()
        if (json.has("emotionAnalysis")) {
            val emotionJson = json.getJSONObject("emotionAnalysis")
            emotionJson.keys().forEach { emotion ->
                emotionAnalysis[emotion] = emotionJson.getInt(emotion)
            }
        }
        
        // 解析詳細對話記錄
        val detailedConversation = mutableListOf<com.youthcareerguide.app.interview.data.ConversationRecord>()
        if (json.has("detailedConversation")) {
            val conversationArray = json.getJSONArray("detailedConversation")
            for (i in 0 until conversationArray.length()) {
                val conversationJson = conversationArray.getJSONObject(i)
                val conversationRecord = com.youthcareerguide.app.interview.data.ConversationRecord(
                    question = conversationJson.getString("question"),
                    answer = conversationJson.getString("answer"),
                    aiResponse = conversationJson.optString("aiResponse").takeIf { it.isNotEmpty() },
                    emotion = conversationJson.optString("emotion").takeIf { it.isNotEmpty() },
                    timestamp = conversationJson.getLong("timestamp"),
                    responseTime = conversationJson.getLong("responseTime"),
                    questionType = conversationJson.optString("questionType").takeIf { it.isNotEmpty() }
                )
                detailedConversation.add(conversationRecord)
            }
        }
        
        // 解析DeepSeek評分
        val deepSeekScore = if (json.has("deepSeekScore")) {
            val deepSeekJson = json.getJSONObject("deepSeekScore")
            com.youthcareerguide.app.interview.data.DeepSeekScore(
                overallScore = deepSeekJson.getInt("overallScore"),
                communicationScore = deepSeekJson.getInt("communicationScore"),
                technicalScore = deepSeekJson.getInt("technicalScore"),
                problemSolvingScore = deepSeekJson.getInt("problemSolvingScore"),
                confidenceScore = deepSeekJson.getInt("confidenceScore"),
                professionalismScore = deepSeekJson.getInt("professionalismScore"),
                detailedFeedback = deepSeekJson.getString("detailedFeedback"),
                strengths = parseStringList(deepSeekJson.getJSONArray("strengths")),
                improvements = parseStringList(deepSeekJson.getJSONArray("improvements")),
                recommendation = deepSeekJson.getString("recommendation"),
                scoringReason = deepSeekJson.getString("scoringReason"),
                rawResponse = deepSeekJson.getString("rawResponse"),
                evaluationTimestamp = deepSeekJson.getLong("evaluationTimestamp")
            )
        } else null
        
        return InterviewRecord(
            id = json.getString("id"),
            date = Date(json.getLong("date")),
            duration = json.getLong("duration"),
            questionsAnswered = json.getInt("questionsAnswered"),
            overallScore = json.getInt("overallScore"),
            communicationScore = json.getInt("communicationScore"),
            technicalScore = json.getInt("technicalScore"),
            problemSolvingScore = json.getInt("problemSolvingScore"),
            confidenceScore = json.getInt("confidenceScore"),
            professionalismScore = json.getInt("professionalismScore"),
            detailedFeedback = json.getString("detailedFeedback"),
            strengths = parseStringList(json.getJSONArray("strengths")),
            improvements = parseStringList(json.getJSONArray("improvements")),
            recommendation = json.getString("recommendation"),
            user = user,
            interviewHistory = interviewHistory,
            emotionAnalysis = emotionAnalysis,
            detailedConversation = detailedConversation,
            deepSeekScore = deepSeekScore
        )
    }
    
    /**
     * 解析字符串列表
     */
    private fun parseStringList(jsonArray: JSONArray): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            list.add(jsonArray.getString(i))
        }
        return list
    }
}

/**
 * 面试统计信息
 */
data class InterviewStatistics(
    val totalInterviews: Int = 0,
    val averageScore: Int = 0,
    val bestScore: Int = 0,
    val totalDuration: Long = 0,
    val averageDuration: Long = 0,
    val scoreDistribution: Map<String, Int> = emptyMap()
)
