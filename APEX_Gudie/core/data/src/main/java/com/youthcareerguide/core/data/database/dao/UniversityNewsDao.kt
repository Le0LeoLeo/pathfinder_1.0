package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.UniversityNews
import kotlinx.coroutines.flow.Flow

/**
 * 大學新聞資料存取物件
 */
@Dao
interface UniversityNewsDao {
    
    /**
     * 插入新聞
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(news: UniversityNews): Long
    
    /**
     * 批量插入新聞
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(newsList: List<UniversityNews>)
    
    /**
     * 更新新聞
     */
    @Update
    suspend fun update(news: UniversityNews)
    
    /**
     * 刪除新聞
     */
    @Delete
    suspend fun delete(news: UniversityNews)
    
    /**
     * 獲取所有新聞（按時間倒序）
     */
    @Query("SELECT * FROM university_news ORDER BY publishDate DESC")
    fun getAllNews(): Flow<List<UniversityNews>>
    
    /**
     * 根據 ID 獲取新聞
     */
    @Query("SELECT * FROM university_news WHERE id = :id")
    suspend fun getNewsById(id: Long): UniversityNews?
    
    /**
     * 根據類別獲取新聞
     */
    @Query("SELECT * FROM university_news WHERE category = :category ORDER BY publishDate DESC")
    fun getNewsByCategory(category: String): Flow<List<UniversityNews>>
    
    /**
     * 根據大學名稱獲取新聞
     */
    @Query("SELECT * FROM university_news WHERE universityName = :universityName ORDER BY publishDate DESC")
    fun getNewsByUniversity(universityName: String): Flow<List<UniversityNews>>
    
    /**
     * 獲取未讀新聞
     */
    @Query("SELECT * FROM university_news WHERE isRead = 0 ORDER BY publishDate DESC")
    fun getUnreadNews(): Flow<List<UniversityNews>>
    
    /**
     * 獲取最新 N 條新聞
     */
    @Query("SELECT * FROM university_news ORDER BY publishDate DESC LIMIT :limit")
    fun getLatestNews(limit: Int): Flow<List<UniversityNews>>
    
    /**
     * 標記為已讀
     */
    @Query("UPDATE university_news SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)
    
    /**
     * 標記所有為已讀
     */
    @Query("UPDATE university_news SET isRead = 1")
    suspend fun markAllAsRead()
    
    /**
     * 刪除舊新聞（超過指定天數）
     */
    @Query("DELETE FROM university_news WHERE crawledAt < :timestamp")
    suspend fun deleteOldNews(timestamp: Long)
    
    /**
     * 清空所有新聞
     */
    @Query("DELETE FROM university_news")
    suspend fun clearAll()
    
    /**
     * 獲取新聞數量
     */
    @Query("SELECT COUNT(*) FROM university_news")
    suspend fun getNewsCount(): Int
    
    /**
     * 獲取未讀新聞數量
     */
    @Query("SELECT COUNT(*) FROM university_news WHERE isRead = 0")
    suspend fun getUnreadCount(): Int
    
    /**
     * 搜索新聞
     */
    @Query("""
        SELECT * FROM university_news 
        WHERE title LIKE '%' || :query || '%' 
           OR summary LIKE '%' || :query || '%'
           OR universityName LIKE '%' || :query || '%'
        ORDER BY publishDate DESC
    """)
    fun searchNews(query: String): Flow<List<UniversityNews>>
}

