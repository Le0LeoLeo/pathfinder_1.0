package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.cache.AICacheEntity
import kotlinx.coroutines.flow.Flow

/**
 * AI 緩存數據訪問對象
 */
@Dao
interface AICacheDao {
    
    /**
     * 根據緩存鍵獲取緩存
     */
    @Query("SELECT * FROM ai_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCache(key: String): AICacheEntity?
    
    /**
     * 插入或更新緩存
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: AICacheEntity)
    
    /**
     * 批量插入緩存
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCaches(caches: List<AICacheEntity>)
    
    /**
     * 刪除已過期的緩存
     */
    @Query("DELETE FROM ai_cache WHERE expiresAt < :now")
    suspend fun deleteExpired(now: Long = System.currentTimeMillis()): Int
    
    /**
     * 刪除特定大學的所有緩存
     */
    @Query("DELETE FROM ai_cache WHERE universityId = :universityId")
    suspend fun deleteByUniversity(universityId: String): Int
    
    /**
     * 刪除特定類型的所有緩存
     */
    @Query("DELETE FROM ai_cache WHERE dataType = :dataType")
    suspend fun deleteByType(dataType: String): Int
    
    /**
     * 獲取所有緩存（用於調試）
     */
    @Query("SELECT * FROM ai_cache ORDER BY generatedAt DESC")
    fun getAllCaches(): Flow<List<AICacheEntity>>
    
    /**
     * 獲取緩存數量
     */
    @Query("SELECT COUNT(*) FROM ai_cache")
    suspend fun getCacheCount(): Int
    
    /**
     * 清空所有緩存
     */
    @Query("DELETE FROM ai_cache")
    suspend fun clearAll(): Int
    
    /**
     * 獲取特定大學的所有緩存
     */
    @Query("SELECT * FROM ai_cache WHERE universityId = :universityId ORDER BY generatedAt DESC")
    suspend fun getCachesByUniversity(universityId: String): List<AICacheEntity>
}




