package com.youthcareerguide.app.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.app.data.dao.CachedNewsDao
import com.youthcareerguide.app.data.database.DocumentDatabase
import com.youthcareerguide.app.data.entity.CachedNews
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 大學新聞服務
 * 整合 SerpAPI 和本地緩存，提供穩定的新聞數據服務
 */
@Singleton
class UniversityNewsService @Inject constructor(
    private val serpApiNewsService: SerpApiNewsService,
    private val context: Context
) {
    
    companion object {
        private const val TAG = "UniversityNewsService"
    }
    
    // 延遲初始化數據庫和 DAO
    private val database: DocumentDatabase by lazy {
        DocumentDatabase.getDatabase(context)
    }
    
    private val newsDao: CachedNewsDao by lazy {
        database.cachedNewsDao()
    }
    
    /**
     * 新聞項目數據類（與 UI 層對接）
     */
    data class NewsItem(
        val title: String,
        val url: String,
        val summary: String,
        val publishTime: String,
        val source: String,
        val imageUrl: String? = null
    )
    
    /**
     * 獲取所有來源的大學新聞
     * 優先使用緩存，緩存失效時從 SerpAPI 獲取
     */
    suspend fun fetchUniversityNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        Log.d(TAG, "🚀 fetchUniversityNews 開始執行")
        
        try {
            // 1. 先嘗試從緩存獲取
            val cachedNews = getCachedNews("general")
            if (cachedNews.isNotEmpty()) {
                Log.d(TAG, "✅ 從緩存獲取 ${cachedNews.size} 條新聞")
                return@withContext cachedNews.map { it.toNewsItem() }
            }
            
            // 2. 緩存失效，從 SerpAPI 獲取
            Log.d(TAG, "📡 緩存失效，正在從 SerpAPI 獲取新聞...")
            val apiNews = serpApiNewsService.fetchEducationNews()
            
            if (apiNews.isNotEmpty()) {
                // 保存到緩存
                saveNewsToCache(apiNews, "general")
                Log.d(TAG, "✅ 從 SerpAPI 獲取並緩存 ${apiNews.size} 條新聞")
                return@withContext apiNews.map { it.toNewsItem() }
            }
            
            // 3. API 也失敗，使用模擬數據
            Log.w(TAG, "⚠️ SerpAPI 獲取失敗，使用模擬數據")
            val mockNews = serpApiNewsService.generateMockNews()
            return@withContext mockNews.map { it.toNewsItem() }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ fetchUniversityNews 失敗", e)
            // 最後的備用方案
            return@withContext serpApiNewsService.generateMockNews().map { it.toNewsItem() }
        }
    }
    
    /**
     * 搜尋特定大學的相關新聞
     */
    suspend fun searchUniversityNews(universityKeyword: String): List<NewsItem> = 
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "🔍 搜索大學新聞: $universityKeyword")
                
                // 直接從 SerpAPI 搜索（不使用緩存，因為查詢參數不同）
                val apiNews = serpApiNewsService.searchUniversityNews(universityKeyword)
                
                if (apiNews.isNotEmpty()) {
                    Log.d(TAG, "✅ 找到 ${apiNews.size} 條相關新聞")
                    return@withContext apiNews.map { it.toNewsItem() }
                }
                
                // 如果沒找到，從現有緩存中過濾
                val cachedNews = getCachedNews("general")
                val filtered = cachedNews.filter { news ->
                    news.title.contains(universityKeyword) || 
                    news.summary.contains(universityKeyword)
                }
                
                Log.d(TAG, "✅ 從緩存過濾出 ${filtered.size} 條新聞")
                filtered.map { it.toNewsItem() }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 搜索大學新聞失敗", e)
                emptyList()
            }
        }
    
    /**
     * 強制刷新新聞（跳過緩存）
     */
    suspend fun refreshNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🔄 強制刷新新聞")
            
            // 清除舊緩存
            clearCache()
            
            // 從 API 獲取新數據
            val apiNews = serpApiNewsService.fetchEducationNews()
            
            if (apiNews.isNotEmpty()) {
                saveNewsToCache(apiNews, "general")
                Log.d(TAG, "✅ 刷新成功，獲取 ${apiNews.size} 條新聞")
                return@withContext apiNews.map { it.toNewsItem() }
            }
            
            Log.w(TAG, "⚠️ 刷新失敗，使用模擬數據")
            serpApiNewsService.generateMockNews().map { it.toNewsItem() }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 刷新新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 獲取大學申請相關新聞
     */
    suspend fun fetchAdmissionNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        try {
            val cachedNews = getCachedNews("admission")
            if (cachedNews.isNotEmpty()) {
                return@withContext cachedNews.map { it.toNewsItem() }
            }
            
            val apiNews = serpApiNewsService.fetchAdmissionNews()
            if (apiNews.isNotEmpty()) {
                saveNewsToCache(apiNews, "admission")
                return@withContext apiNews.map { it.toNewsItem() }
            }
            
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取申請新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 獲取教育政策相關新聞
     */
    suspend fun fetchEducationPolicyNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        try {
            val cachedNews = getCachedNews("policy")
            if (cachedNews.isNotEmpty()) {
                return@withContext cachedNews.map { it.toNewsItem() }
            }
            
            val apiNews = serpApiNewsService.fetchEducationPolicyNews()
            if (apiNews.isNotEmpty()) {
                saveNewsToCache(apiNews, "policy")
                return@withContext apiNews.map { it.toNewsItem() }
            }
            
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取政策新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 從緩存獲取新聞
     */
    private suspend fun getCachedNews(category: String): List<CachedNews> {
        return try {
            val news = newsDao.getNewsByCategory(category)
            Log.d(TAG, "📦 從緩存獲取 ${news.size} 條新聞（分類: $category）")
            news
        } catch (e: Exception) {
            Log.e(TAG, "❌ 從緩存獲取新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 保存新聞到緩存
     */
    private suspend fun saveNewsToCache(
        newsList: List<SerpApiNewsService.NewsItem>,
        category: String
    ) {
        try {
            val cachedNewsList = newsList.map { news ->
                CachedNews.fromNewsItem(
                    title = news.title,
                    url = news.url,
                    summary = news.summary,
                    publishTime = news.publishTime,
                    source = news.source,
                    imageUrl = news.imageUrl,
                    category = category
                )
            }
            
            newsDao.insertAllNews(cachedNewsList)
            Log.d(TAG, "💾 保存 ${cachedNewsList.size} 條新聞到緩存")
            
            // 清理過期緩存
            cleanExpiredCache()
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 保存新聞到緩存失敗", e)
        }
    }
    
    /**
     * 清理過期緩存
     */
    private suspend fun cleanExpiredCache() {
        try {
            val deletedCount = newsDao.deleteExpiredNews()
            if (deletedCount > 0) {
                Log.d(TAG, "🗑️ 清理了 $deletedCount 條過期新聞")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 清理過期緩存失敗", e)
        }
    }
    
    /**
     * 清除所有緩存
     */
    private suspend fun clearCache() {
        try {
            newsDao.deleteAllNews()
            Log.d(TAG, "🗑️ 清除所有新聞緩存")
        } catch (e: Exception) {
            Log.e(TAG, "❌ 清除緩存失敗", e)
        }
    }
    
    /**
     * 獲取緩存統計信息
     */
    suspend fun getCacheStats(): CacheStats = withContext(Dispatchers.IO) {
        try {
            val totalCount = newsDao.getNewsCount()
            val validCount = newsDao.getValidNewsCount()
            CacheStats(
                totalCount = totalCount,
                validCount = validCount,
                expiredCount = totalCount - validCount
            )
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取緩存統計失敗", e)
            CacheStats(0, 0, 0)
        }
    }
    
    /**
     * 緩存統計信息
     */
    data class CacheStats(
        val totalCount: Int,
        val validCount: Int,
        val expiredCount: Int
    )
    
    /**
     * 生成模擬數據（用於測試）
     */
    fun generateMockNews(): List<NewsItem> {
        return serpApiNewsService.generateMockNews().map { it.toNewsItem() }
    }
    
    // 擴展函數：將 SerpAPI NewsItem 轉換為 Service NewsItem
    private fun SerpApiNewsService.NewsItem.toNewsItem(): NewsItem {
        return NewsItem(
            title = this.title,
            url = this.url,
            summary = this.summary,
            publishTime = this.publishTime,
            source = this.source,
            imageUrl = this.imageUrl
        )
    }
    
    // 擴展函數：將 CachedNews 轉換為 NewsItem
    private fun CachedNews.toNewsItem(): NewsItem {
        return NewsItem(
            title = this.title,
            url = this.url,
            summary = this.summary,
            publishTime = this.publishTime,
            source = this.source,
            imageUrl = this.imageUrl
        )
    }
}
