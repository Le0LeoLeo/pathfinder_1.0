package com.youthcareerguide.feature.home.data.dao

import androidx.room.*
import com.youthcareerguide.feature.home.data.model.InspirationCardEntity
import kotlinx.coroutines.flow.Flow

/**
 * 發現流內容 DAO
 * 用於操作本地存儲的發現流內容
 */
@Dao
interface DiscoveryFeedDao {
    
    /**
     * 獲取指定日期的發現流內容
     */
    @Query("SELECT * FROM discovery_feed WHERE date_key = :dateKey ORDER BY id ASC")
    fun getDiscoveryFeedByDate(dateKey: String): Flow<List<InspirationCardEntity>>
    
    /**
     * 獲取指定日期的發現流內容（同步版本）
     */
    @Query("SELECT * FROM discovery_feed WHERE date_key = :dateKey ORDER BY id ASC")
    suspend fun getDiscoveryFeedByDateSync(dateKey: String): List<InspirationCardEntity>
    
    /**
     * 獲取最新的發現流內容（不指定日期，返回最新的）
     */
    @Query("SELECT * FROM discovery_feed ORDER BY created_at DESC LIMIT 10")
    suspend fun getLatestDiscoveryFeed(): List<InspirationCardEntity>
    
    /**
     * 根據標題和內容查找卡片（用於緩存查找）
     */
    @Query("SELECT * FROM discovery_feed WHERE title = :title AND content = :content ORDER BY created_at DESC LIMIT 1")
    suspend fun findCardByTitleAndContent(title: String, content: String): InspirationCardEntity?
    
    /**
     * 插入或替換指定日期的發現流內容
     */
    @Transaction
    suspend fun saveDiscoveryFeedForDate(dateKey: String, cards: List<InspirationCardEntity>) {
        // 先刪除該日期的舊內容
        deleteByDateKey(dateKey)
        // 再插入新內容
        insertAll(cards)
    }
    
    /**
     * 插入所有卡片
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<InspirationCardEntity>)
    
    /**
     * 刪除指定日期的內容
     */
    @Query("DELETE FROM discovery_feed WHERE date_key = :dateKey")
    suspend fun deleteByDateKey(dateKey: String)
    
    /**
     * 刪除過期內容（保留最近7天的內容）
     */
    @Query("DELETE FROM discovery_feed WHERE created_at < :expiredTimestamp")
    suspend fun deleteExpired(expiredTimestamp: Long)
    
    /**
     * 清空所有內容
     */
    @Query("DELETE FROM discovery_feed")
    suspend fun deleteAll()
}










