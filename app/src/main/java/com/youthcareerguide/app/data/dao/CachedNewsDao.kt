package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.entity.CachedNews

/**
 * 新聞緩存數據訪問對象
 */
@Dao
interface CachedNewsDao {
    
    /**
     * 插入或更新新聞緩存
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: CachedNews)
    
    /**
     * 批量插入新聞
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNews(newsList: List<CachedNews>)
    
    /**
     * 獲取所有未過期的新聞（按緩存時間倒序）
     */
    @Query("SELECT * FROM cached_news WHERE expiresAt > :currentTime ORDER BY cachedAt DESC")
    suspend fun getAllValidNews(currentTime: Long = System.currentTimeMillis()): List<CachedNews>
    
    /**
     * 根據分類獲取新聞
     */
    @Query("SELECT * FROM cached_news WHERE category = :category AND expiresAt > :currentTime ORDER BY cachedAt DESC")
    suspend fun getNewsByCategory(
        category: String,
        currentTime: Long = System.currentTimeMillis()
    ): List<CachedNews>
    
    /**
     * 根據 URL 獲取新聞
     */
    @Query("SELECT * FROM cached_news WHERE url = :url")
    suspend fun getNewsByUrl(url: String): CachedNews?
    
    /**
     * 刪除所有過期的新聞
     */
    @Query("DELETE FROM cached_news WHERE expiresAt <= :currentTime")
    suspend fun deleteExpiredNews(currentTime: Long = System.currentTimeMillis()): Int
    
    /**
     * 刪除所有新聞緩存
     */
    @Query("DELETE FROM cached_news")
    suspend fun deleteAllNews()
    
    /**
     * 獲取緩存新聞總數
     */
    @Query("SELECT COUNT(*) FROM cached_news")
    suspend fun getNewsCount(): Int
    
    /**
     * 獲取有效緩存新聞總數
     */
    @Query("SELECT COUNT(*) FROM cached_news WHERE expiresAt > :currentTime")
    suspend fun getValidNewsCount(currentTime: Long = System.currentTimeMillis()): Int
}

