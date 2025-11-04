package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.AIAnalysisEntity
import kotlinx.coroutines.flow.Flow

/**
 * 分类统计数据类
 */
data class CategoryCount(
    val assessmentCategory: String,
    val count: Int
)

/**
 * AI 分析結果 DAO
 */
@Dao
interface AIAnalysisDao {
    
    // ========== 基本 CRUD ==========
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAIAnalysis(analysis: AIAnalysisEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAIAnalyses(analyses: List<AIAnalysisEntity>): List<Long>
    
    @Update
    suspend fun updateAIAnalysis(analysis: AIAnalysisEntity)
    
    @Delete
    suspend fun deleteAIAnalysis(analysis: AIAnalysisEntity)
    
    @Query("DELETE FROM ai_analyses WHERE analysisId = :analysisId")
    suspend fun deleteAIAnalysisById(analysisId: String)
    
    @Query("DELETE FROM ai_analyses WHERE userId = :userId")
    suspend fun deleteAllAIAnalysesByUser(userId: String)
    
    // ========== 查詢 ==========
    
    @Query("SELECT * FROM ai_analyses WHERE analysisId = :analysisId")
    suspend fun getAIAnalysisById(analysisId: String): AIAnalysisEntity?
    
    @Query("SELECT * FROM ai_analyses WHERE ocrId = :ocrId")
    suspend fun getAIAnalysisByOCRId(ocrId: String): AIAnalysisEntity?
    
    @Query("SELECT * FROM ai_analyses WHERE ocrId = :ocrId")
    fun getAIAnalysisByOCRIdFlow(ocrId: String): Flow<AIAnalysisEntity?>
    
    @Query("SELECT * FROM ai_analyses WHERE fileId = :fileId")
    suspend fun getAIAnalysisByFileId(fileId: String): AIAnalysisEntity?
    
    @Query("SELECT * FROM ai_analyses WHERE fileId = :fileId")
    fun getAIAnalysisByFileIdFlow(fileId: String): Flow<AIAnalysisEntity?>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId ORDER BY analyzedAt DESC")
    fun getAllAIAnalyses(userId: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId ORDER BY analyzedAt DESC")
    suspend fun getAllAIAnalysesOnce(userId: String): List<AIAnalysisEntity>
    
    // ========== 評分查詢 ==========
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND reasonabilityScore >= :minScore ORDER BY reasonabilityScore DESC")
    fun getHighScoreAnalyses(userId: String, minScore: Int = 80): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND reasonabilityScore < :threshold ORDER BY reasonabilityScore ASC")
    fun getLowScoreAnalyses(userId: String, threshold: Int = 60): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND reasonabilityScore BETWEEN :minScore AND :maxScore ORDER BY analyzedAt DESC")
    fun getAnalysesByScoreRange(userId: String, minScore: Int, maxScore: Int): Flow<List<AIAnalysisEntity>>
    
    // ========== 評估分類查詢 ==========
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND assessmentCategory = :category ORDER BY analyzedAt DESC")
    fun getAnalysesByCategory(userId: String, category: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND assessmentCategory IN ('excellent', 'good') ORDER BY reasonabilityScore DESC")
    fun getPositiveAnalyses(userId: String): Flow<List<AIAnalysisEntity>>
    
    // ========== 問題類型查詢 ==========
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND hasLogicError = 1 ORDER BY analyzedAt DESC")
    fun getAnalysesWithLogicErrors(userId: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND hasExaggeration = 1 ORDER BY analyzedAt DESC")
    fun getAnalysesWithExaggeration(userId: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND hasContradiction = 1 ORDER BY analyzedAt DESC")
    fun getAnalysesWithContradictions(userId: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND hasFormatIssue = 1 ORDER BY analyzedAt DESC")
    fun getAnalysesWithFormatIssues(userId: String): Flow<List<AIAnalysisEntity>>
    
    @Query("""
        SELECT * FROM ai_analyses 
        WHERE userId = :userId 
        AND (hasLogicError = 1 OR hasExaggeration = 1 OR hasContradiction = 1 OR hasFormatIssue = 1)
        ORDER BY analyzedAt DESC
    """)
    fun getAnalysesWithAnyIssue(userId: String): Flow<List<AIAnalysisEntity>>
    
    // ========== 用戶反饋查詢 ==========
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND userFeedback = :feedback ORDER BY feedbackAt DESC")
    fun getAnalysesByFeedback(userId: String, feedback: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND userFeedback IS NOT NULL ORDER BY feedbackAt DESC")
    fun getAnalysesWithFeedback(userId: String): Flow<List<AIAnalysisEntity>>
    
    @Query("SELECT * FROM ai_analyses WHERE userId = :userId AND userFeedback IS NULL ORDER BY analyzedAt DESC")
    fun getAnalysesWithoutFeedback(userId: String): Flow<List<AIAnalysisEntity>>
    
    // ========== AI 模型查詢 ==========
    
    @Query("SELECT * FROM ai_analyses WHERE aiModel = :model ORDER BY analyzedAt DESC")
    suspend fun getAnalysesByModel(model: String): List<AIAnalysisEntity>
    
    // ========== 統計 ==========
    
    @Query("SELECT COUNT(*) FROM ai_analyses WHERE userId = :userId")
    suspend fun getAIAnalysisCount(userId: String): Int
    
    @Query("SELECT AVG(reasonabilityScore) FROM ai_analyses WHERE userId = :userId")
    suspend fun getAverageScore(userId: String): Double?
    
    @Query("SELECT AVG(processingTimeMs) FROM ai_analyses WHERE userId = :userId")
    suspend fun getAverageProcessingTime(userId: String): Long?
    
    @Query("SELECT COUNT(*) FROM ai_analyses WHERE userId = :userId AND reasonabilityScore >= :threshold")
    suspend fun getHighScoreCount(userId: String, threshold: Int = 80): Int
    
    @Query("SELECT COUNT(*) FROM ai_analyses WHERE userId = :userId AND reasonabilityScore < :threshold")
    suspend fun getLowScoreCount(userId: String, threshold: Int = 60): Int
    
    @Query("SELECT COUNT(*) FROM ai_analyses WHERE userId = :userId AND hasLogicError = 1")
    suspend fun getLogicErrorCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM ai_analyses WHERE userId = :userId AND hasExaggeration = 1")
    suspend fun getExaggerationCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM ai_analyses WHERE userId = :userId AND userFeedback IS NOT NULL")
    suspend fun getFeedbackCount(userId: String): Int
    
    @Query("""
        SELECT assessmentCategory, COUNT(*) as count 
        FROM ai_analyses 
        WHERE userId = :userId 
        GROUP BY assessmentCategory
    """)
    suspend fun getCategoryDistribution(userId: String): List<CategoryCount>
    
    // ========== 更新操作 ==========
    
    @Query("""
        UPDATE ai_analyses 
        SET userFeedback = :feedback, 
            userFeedbackComment = :comment, 
            feedbackAt = :timestamp
        WHERE analysisId = :analysisId
    """)
    suspend fun updateUserFeedback(
        analysisId: String,
        feedback: String,
        comment: String?,
        timestamp: Long = System.currentTimeMillis()
    )
    
    @Query("UPDATE ai_analyses SET reasonabilityScore = :score WHERE analysisId = :analysisId")
    suspend fun updateScore(analysisId: String, score: Int)
    
    // ========== 搜尋 ==========
    
    @Query("""
        SELECT * FROM ai_analyses 
        WHERE userId = :userId 
        AND (overallAssessment LIKE '%' || :query || '%' 
            OR issues LIKE '%' || :query || '%'
            OR suggestions LIKE '%' || :query || '%')
        ORDER BY analyzedAt DESC
    """)
    fun searchAnalyses(userId: String, query: String): Flow<List<AIAnalysisEntity>>
    
    // ========== 批量操作 ==========
    
    @Query("DELETE FROM ai_analyses WHERE analysisId IN (:analysisIds)")
    suspend fun deleteAIAnalysesByIds(analysisIds: List<String>)
    
    @Query("DELETE FROM ai_analyses WHERE fileId IN (:fileIds)")
    suspend fun deleteAIAnalysesByFileIds(fileIds: List<String>)
    
    @Query("DELETE FROM ai_analyses WHERE ocrId IN (:ocrIds)")
    suspend fun deleteAIAnalysesByOCRIds(ocrIds: List<String>)
}

