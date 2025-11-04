package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.youthcareerguide.feature.resume.data.dao.AIAnalysisDao
import com.youthcareerguide.feature.resume.data.entity.AIAnalysisEntity
import com.youthcareerguide.feature.resume.utils.DeepSeekAIManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * AI 分析 Repository
 * 管理 AI 分析結果
 */
class AIAnalysisRepository(
    private val context: Context,
    private val aiAnalysisDao: AIAnalysisDao
) {
    
    private val gson = Gson()
    
    /**
     * 獲取文件的 AI 分析結果
     */
    fun getAnalysisByFileId(fileId: String): Flow<AIAnalysisEntity?> {
        return aiAnalysisDao.getAIAnalysisByFileIdFlow(fileId)
    }
    
    /**
     * 獲取用戶的所有 AI 分析
     */
    fun getUserAnalyses(userId: String): Flow<List<AIAnalysisEntity>> {
        return aiAnalysisDao.getAllAIAnalyses(userId)
    }
    
    /**
     * 獲取有問題的分析（分數低於閾值）
     */
    fun getProblematicAnalyses(
        userId: String,
        scoreThreshold: Int = 75
    ): Flow<List<AIAnalysisEntity>> {
        return aiAnalysisDao.getAnalysesByScoreRange(userId, 0, scoreThreshold)
    }
    
    /**
     * 按評估類別獲取分析
     */
    fun getAnalysesByCategory(
        userId: String,
        category: String
    ): Flow<List<AIAnalysisEntity>> {
        return aiAnalysisDao.getAnalysesByCategory(userId, category)
    }
    
    /**
     * 獲取有邏輯錯誤的分析
     */
    fun getAnalysesWithLogicErrors(userId: String): Flow<List<AIAnalysisEntity>> {
        return aiAnalysisDao.getAnalysesWithLogicErrors(userId)
    }
    
    /**
     * 獲取有誇大表述的分析
     */
    fun getAnalysesWithExaggeration(userId: String): Flow<List<AIAnalysisEntity>> {
        return aiAnalysisDao.getAnalysesWithExaggeration(userId)
    }
    
    /**
     * 提交用戶反饋
     */
    suspend fun submitFeedback(
        analysisId: String,
        feedback: String,
        comment: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            aiAnalysisDao.updateUserFeedback(
                analysisId = analysisId,
                feedback = feedback,
                comment = comment,
                timestamp = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 解析問題列表
     */
    fun parseIssues(analysis: AIAnalysisEntity): List<DeepSeekAIManager.Issue> {
        return try {
            val type = object : TypeToken<List<DeepSeekAIManager.Issue>>() {}.type
            gson.fromJson(analysis.issues, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * 解析建議列表
     */
    fun parseSuggestions(analysis: AIAnalysisEntity): List<DeepSeekAIManager.Suggestion> {
        return try {
            val type = object : TypeToken<List<DeepSeekAIManager.Suggestion>>() {}.type
            gson.fromJson(analysis.suggestions, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * 更新分析結果
     */
    suspend fun updateAnalysis(analysis: AIAnalysisEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            aiAnalysisDao.updateAIAnalysis(analysis)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 刪除分析結果
     */
    suspend fun deleteAnalysis(analysisId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val analysis = aiAnalysisDao.getAIAnalysisById(analysisId)
            if (analysis != null) {
                aiAnalysisDao.deleteAIAnalysis(analysis)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 獲取 AI 分析統計
     */
    suspend fun getAIStatistics(userId: String): AIStatistics = withContext(Dispatchers.IO) {
        val allAnalyses = aiAnalysisDao.getAllAIAnalysesOnce(userId)
        
        AIStatistics(
            totalAnalyses = allAnalyses.size,
            avgScore = allAnalyses.map { it.reasonabilityScore }.average().takeIf { !it.isNaN() } ?: 0.0,
            excellent = allAnalyses.count { it.assessmentCategory == "excellent" },
            good = allAnalyses.count { it.assessmentCategory == "good" },
            fair = allAnalyses.count { it.assessmentCategory == "fair" },
            poor = allAnalyses.count { it.assessmentCategory == "poor" },
            withLogicErrors = allAnalyses.count { it.hasLogicError },
            withExaggeration = allAnalyses.count { it.hasExaggeration },
            withContradiction = allAnalyses.count { it.hasContradiction },
            withFormatIssues = allAnalyses.count { it.hasFormatIssue },
            acceptedSuggestions = allAnalyses.count { it.userFeedback == "accepted" },
            avgProcessingTime = allAnalyses.map { it.processingTimeMs }.average().takeIf { !it.isNaN() } ?: 0.0
        )
    }
    
    /**
     * AI 分析統計數據
     */
    data class AIStatistics(
        val totalAnalyses: Int,
        val avgScore: Double,
        val excellent: Int,
        val good: Int,
        val fair: Int,
        val poor: Int,
        val withLogicErrors: Int,
        val withExaggeration: Int,
        val withContradiction: Int,
        val withFormatIssues: Int,
        val acceptedSuggestions: Int,
        val avgProcessingTime: Double
    )
}

