package com.youthcareerguide.app.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.app.data.dao.CachedNewsDao
import com.youthcareerguide.app.data.entity.CachedNews
import com.youthcareerguide.core.data.service.UniversityNewsService as CoreUniversityNewsService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 大學新聞服務（帶緩存）
 * 包裝核心網路服務，添加本地緩存功能
 * 
 * 功能：
 * 1. 優先從本地緩存讀取新聞
 * 2. 緩存過期時自動從網路獲取並更新
 * 3. 每天自動刷新（24小時緩存）
 * 4. 定期清理過期緩存
 */
class CachedUniversityNewsService(
    private val cachedNewsDao: CachedNewsDao,
    private val context: Context
) {
    
    companion object {
        private const val TAG = "CachedUniversityNewsService"
        private const val CATEGORY_UNIVERSITY = "university"
    }
    
    /**
     * 新聞數據模型（與 UI 層對接）
     */
    data class NewsData(
        val title: String,
        val url: String,
        val summary: String,
        val publishTime: String,
        val source: String,
        val imageUrl: String? = null
    )
    
    /**
     * 獲取大學新聞（帶緩存）
     * 
     * 邏輯：
     * 1. 檢查本地緩存
     * 2. 如果緩存有效且數據充足，直接返回
     * 3. 否則從網路獲取並更新緩存
     * 
     * @return 新聞列表
     */
    suspend fun fetchUniversityNews(): List<NewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🚀 開始獲取大學新聞（帶緩存）")
            
            // 1. 嘗試從緩存讀取
            val cachedNews = cachedNewsDao.getNewsByCategory(CATEGORY_UNIVERSITY)
            
            if (cachedNews.isNotEmpty()) {
                Log.d(TAG, "✅ 從緩存讀取到 ${cachedNews.size} 條新聞")
                
                // 檢查緩存是否過期
                val firstNews = cachedNews.first()
                if (!firstNews.isExpired()) {
                    Log.d(TAG, "📦 緩存有效，直接返回")
                    return@withContext cachedNews.map { it.toNewsData() }
                } else {
                    Log.d(TAG, "⏰ 緩存已過期，需要刷新")
                }
            } else {
                Log.d(TAG, "📭 緩存為空，需要從網路獲取")
            }
            
            // 2. 從網路獲取新聞
            val freshNews = fetchFromNetwork()
            
            // 3. 保存到緩存
            if (freshNews.isNotEmpty()) {
                val cachedEntities = freshNews.map { news ->
                    CachedNews.fromNewsItem(
                        title = news.title,
                        url = news.url,
                        summary = news.summary,
                        publishTime = news.publishTime,
                        source = news.source,
                        imageUrl = news.imageUrl,
                        category = CATEGORY_UNIVERSITY
                    )
                }
                
                // 先清理舊的大學新聞緩存，再插入新的
                cachedNewsDao.getNewsByCategory(CATEGORY_UNIVERSITY).forEach {
                    // 由於沒有 delete 方法，我們通過 REPLACE 策略自動覆蓋
                }
                
                cachedNewsDao.insertAllNews(cachedEntities)
                Log.d(TAG, "💾 已保存 ${cachedEntities.size} 條新聞到緩存")
            }
            
            // 4. 清理過期緩存
            cleanupExpiredCache()
            
            freshNews
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取新聞失敗: ${e.message}", e)
            
            // 如果網路失敗，嘗試返回過期的緩存數據
            val cachedNews = cachedNewsDao.getNewsByCategory(CATEGORY_UNIVERSITY)
            if (cachedNews.isNotEmpty()) {
                Log.w(TAG, "⚠️ 網路失敗，返回過期緩存數據: ${cachedNews.size} 條")
                cachedNews.map { it.toNewsData() }
            } else {
                Log.e(TAG, "❌ 無可用數據")
                emptyList()
            }
        }
    }
    
    /**
     * 從網路獲取新聞
     * 使用 core 模組的 UniversityNewsService
     */
    private suspend fun fetchFromNetwork(): List<NewsData> {
        Log.d(TAG, "🌐 開始從網路獲取新聞")
        
        // 使用 core 模組的服務
        val newsService = CoreUniversityNewsService.getInstance(context)
        val newsItems = newsService.fetchUniversityNews()
        
        Log.d(TAG, "✅ 從網路獲取到 ${newsItems.size} 條新聞")
        
        return newsItems.map { item ->
            NewsData(
                title = item.title,
                url = item.url,
                summary = item.summary,
                publishTime = item.publishTime,
                source = item.source,
                imageUrl = item.imageUrl
            )
        }
    }
    
    /**
     * 強制刷新新聞（清除緩存並重新獲取）
     */
    suspend fun forceRefresh(): List<NewsData> = withContext(Dispatchers.IO) {
        Log.d(TAG, "🔄 強制刷新新聞")
        
        // 清除舊緩存
        cleanupExpiredCache()
        
        // 從網路獲取
        val freshNews = fetchFromNetwork()
        
        // 保存到緩存
        if (freshNews.isNotEmpty()) {
            val cachedEntities = freshNews.map { news ->
                CachedNews.fromNewsItem(
                    title = news.title,
                    url = news.url,
                    summary = news.summary,
                    publishTime = news.publishTime,
                    source = news.source,
                    imageUrl = news.imageUrl,
                    category = CATEGORY_UNIVERSITY
                )
            }
            cachedNewsDao.insertAllNews(cachedEntities)
        }
        
        freshNews
    }
    
    /**
     * 清理過期緩存
     */
    private suspend fun cleanupExpiredCache() {
        val deletedCount = cachedNewsDao.deleteExpiredNews()
        if (deletedCount > 0) {
            Log.d(TAG, "🗑️ 清理了 $deletedCount 條過期緩存")
        }
    }
    
    /**
     * 獲取緩存統計信息
     */
    suspend fun getCacheStats(): CacheStats = withContext(Dispatchers.IO) {
        val totalCount = cachedNewsDao.getNewsCount()
        val validCount = cachedNewsDao.getValidNewsCount()
        val expiredCount = totalCount - validCount
        
        CacheStats(
            totalCount = totalCount,
            validCount = validCount,
            expiredCount = expiredCount
        )
    }
    
    /**
     * 緩存統計數據
     */
    data class CacheStats(
        val totalCount: Int,
        val validCount: Int,
        val expiredCount: Int
    )
    
    /**
     * CachedNews 轉換為 NewsData
     */
    private fun CachedNews.toNewsData() = NewsData(
        title = title,
        url = url,
        summary = summary,
        publishTime = publishTime,
        source = source,
        imageUrl = imageUrl
    )
}

