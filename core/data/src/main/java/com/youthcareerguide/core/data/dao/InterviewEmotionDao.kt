package com.youthcareerguide.core.data.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.InterviewEmotion
import kotlinx.coroutines.flow.Flow

/**
 * 面試表情數據訪問對象
 */
@Dao
interface InterviewEmotionDao {
    
    /**
     * 插入表情記錄
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(emotion: InterviewEmotion)
    
    /**
     * 批量插入表情記錄
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(emotions: List<InterviewEmotion>)
    
    /**
     * 獲取指定面試的所有表情記錄
     */
    @Query("SELECT * FROM interview_emotions WHERE logId = :logId ORDER BY timestamp ASC")
    fun getEmotionsByLogId(logId: String): Flow<List<InterviewEmotion>>
    
    /**
     * 獲取指定面試的表情統計
     */
    @Query("""
        SELECT emotion, COUNT(*) as count 
        FROM interview_emotions 
        WHERE logId = :logId 
        GROUP BY emotion 
        ORDER BY count DESC
    """)
    suspend fun getEmotionStatistics(logId: String): List<EmotionStatistic>
    
    /**
     * 獲取指定時間範圍內的表情記錄
     */
    @Query("""
        SELECT * FROM interview_emotions 
        WHERE logId = :logId 
        AND timestamp BETWEEN :startTime AND :endTime 
        ORDER BY timestamp ASC
    """)
    suspend fun getEmotionsInTimeRange(
        logId: String,
        startTime: Long,
        endTime: Long
    ): List<InterviewEmotion>
    
    /**
     * 刪除指定面試的所有表情記錄
     */
    @Query("DELETE FROM interview_emotions WHERE logId = :logId")
    suspend fun deleteByLogId(logId: String)
    
    /**
     * 獲取最近的表情記錄
     */
    @Query("""
        SELECT * FROM interview_emotions 
        WHERE logId = :logId 
        ORDER BY timestamp DESC 
        LIMIT :limit
    """)
    suspend fun getRecentEmotions(logId: String, limit: Int = 10): List<InterviewEmotion>
}

/**
 * 表情統計數據類
 */
data class EmotionStatistic(
    val emotion: String,
    val count: Int
)









