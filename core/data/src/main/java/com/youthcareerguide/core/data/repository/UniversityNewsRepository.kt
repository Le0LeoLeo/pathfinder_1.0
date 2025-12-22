package com.youthcareerguide.core.data.repository

import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.database.dao.UniversityNewsDao
import com.youthcareerguide.core.data.model.UniversityNews
import com.youthcareerguide.core.data.network.UniversityCrawlerService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 大學新聞資料儲存庫
 */
interface UniversityNewsRepository {
    
    /**
     * 獲取所有新聞
     */
    fun getAllNews(): Flow<Result<List<UniversityNews>>>
    
    /**
     * 根據類別獲取新聞
     */
    fun getNewsByCategory(category: String): Flow<Result<List<UniversityNews>>>
    
    /**
     * 根據大學名稱獲取新聞
     */
    fun getNewsByUniversity(universityName: String): Flow<Result<List<UniversityNews>>>
    
    /**
     * 獲取未讀新聞
     */
    fun getUnreadNews(): Flow<Result<List<UniversityNews>>>
    
    /**
     * 獲取最新 N 條新聞
     */
    fun getLatestNews(limit: Int = 10): Flow<Result<List<UniversityNews>>>
    
    /**
     * 根據 ID 獲取新聞
     */
    suspend fun getNewsById(id: Long): Result<UniversityNews?>
    
    /**
     * 標記為已讀
     */
    suspend fun markAsRead(id: Long): Result<Unit>
    
    /**
     * 標記所有為已讀
     */
    suspend fun markAllAsRead(): Result<Unit>
    
    /**
     * 刷新新聞（從網路爬取）
     */
    suspend fun refreshNews(deepSeekApiKey: String? = null): Result<Int>
    
    /**
     * 獲取大學總結
     */
    suspend fun getUniversitySummary(universityName: String, deepSeekApiKey: String?): Result<String?>
    
    /**
     * 比較大學
     */
    suspend fun compareUniversities(universities: List<String>, deepSeekApiKey: String?): Result<String?>
    
    /**
     * 搜索新聞
     */
    fun searchNews(query: String): Flow<Result<List<UniversityNews>>>
    
    /**
     * 刪除舊新聞
     */
    suspend fun deleteOldNews(daysToKeep: Int = 30): Result<Unit>
    
    /**
     * 獲取未讀新聞數量
     */
    suspend fun getUnreadCount(): Result<Int>
}

/**
 * 大學新聞資料儲存庫實現
 */
class UniversityNewsRepositoryImpl(
    private val newsDao: UniversityNewsDao
) : UniversityNewsRepository {
    
    override fun getAllNews(): Flow<Result<List<UniversityNews>>> {
        return newsDao.getAllNews().map { Result.Success(it) }
    }
    
    override fun getNewsByCategory(category: String): Flow<Result<List<UniversityNews>>> {
        return newsDao.getNewsByCategory(category).map { Result.Success(it) }
    }
    
    override fun getNewsByUniversity(universityName: String): Flow<Result<List<UniversityNews>>> {
        return newsDao.getNewsByUniversity(universityName).map { Result.Success(it) }
    }
    
    override fun getUnreadNews(): Flow<Result<List<UniversityNews>>> {
        return newsDao.getUnreadNews().map { Result.Success(it) }
    }
    
    override fun getLatestNews(limit: Int): Flow<Result<List<UniversityNews>>> {
        return newsDao.getLatestNews(limit).map { Result.Success(it) }
    }
    
    override suspend fun getNewsById(id: Long): Result<UniversityNews?> {
        return try {
            Result.Success(newsDao.getNewsById(id))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun markAsRead(id: Long): Result<Unit> {
        return try {
            newsDao.markAsRead(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun markAllAsRead(): Result<Unit> {
        return try {
            newsDao.markAllAsRead()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun refreshNews(deepSeekApiKey: String?): Result<Int> {
        return try {
            val crawler = UniversityCrawlerService(context = null, deepSeekApiKey = deepSeekApiKey)
            val newsList = crawler.crawlAllSources()
            
            if (newsList.isNotEmpty()) {
                newsDao.insertAll(newsList)
            }
            
            Result.Success(newsList.size)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun getUniversitySummary(
        universityName: String,
        deepSeekApiKey: String?
    ): Result<String?> {
        return try {
            val crawler = UniversityCrawlerService(context = null, deepSeekApiKey = deepSeekApiKey)
            val summary = crawler.summarizeUniversityInfo(universityName)
            Result.Success(summary)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun compareUniversities(
        universities: List<String>,
        deepSeekApiKey: String?
    ): Result<String?> {
        return try {
            val crawler = UniversityCrawlerService(context = null, deepSeekApiKey = deepSeekApiKey)
            val comparison = crawler.compareUniversities(universities)
            Result.Success(comparison)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override fun searchNews(query: String): Flow<Result<List<UniversityNews>>> {
        return newsDao.searchNews(query).map { Result.Success(it) }
    }
    
    override suspend fun deleteOldNews(daysToKeep: Int): Result<Unit> {
        return try {
            val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
            newsDao.deleteOldNews(cutoffTime)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun getUnreadCount(): Result<Int> {
        return try {
            Result.Success(newsDao.getUnreadCount())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

