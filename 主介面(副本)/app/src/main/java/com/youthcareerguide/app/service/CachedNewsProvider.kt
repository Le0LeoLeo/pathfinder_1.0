package com.youthcareerguide.app.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.app.data.database.DocumentDatabase
import com.youthcareerguide.feature.home.NewsProvider
import com.youthcareerguide.feature.home.UniversityNewsData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 緩存新聞提供者
 * 實現 feature:home 模組的 NewsProvider 接口
 * 使用 CachedUniversityNewsService 提供新聞數據（帶緩存）
 */
class CachedNewsProvider : NewsProvider {
    
    companion object {
        private const val TAG = "CachedNewsProvider"
    }
    
    /**
     * 載入大學新聞（優先使用緩存）
     */
    override suspend fun loadNews(context: Context): List<UniversityNewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🚀 開始載入新聞（優先使用緩存）...")
            
            // 獲取緩存服務實例
            val database = DocumentDatabase.getDatabase(context)
            val cachedNewsService = CachedUniversityNewsService(database.cachedNewsDao(), context)
            
            // 調用服務獲取新聞（會自動使用緩存）
            val rawNews = cachedNewsService.fetchUniversityNews()
            Log.d(TAG, "✅ 獲取到 ${rawNews.size} 條新聞")
            
            // 轉換為 UI 數據模型
            val newsData = rawNews.map { news ->
                UniversityNewsData(
                    title = news.title,
                    summary = news.summary,
                    category = news.source,
                    time = news.publishTime,
                    url = news.url
                )
            }
            
            Log.d(TAG, "🎉 成功解析 ${newsData.size} 條新聞")
            newsData
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 載入新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 刷新新聞（強制跳過緩存）
     */
    override suspend fun refreshNews(context: Context): List<UniversityNewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🔄 強制刷新新聞（跳過緩存）...")
            
            // 獲取緩存服務實例
            val database = DocumentDatabase.getDatabase(context)
            val cachedNewsService = CachedUniversityNewsService(database.cachedNewsDao(), context)
            
            // 調用強制刷新方法
            val rawNews = cachedNewsService.forceRefresh()
            Log.d(TAG, "✅ 刷新獲取到 ${rawNews.size} 條新聞")
            
            // 轉換為 UI 數據模型
            rawNews.map { news ->
                UniversityNewsData(
                    title = news.title,
                    summary = news.summary,
                    category = news.source,
                    time = news.publishTime,
                    url = news.url
                )
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 刷新新聞失敗", e)
            emptyList()
        }
    }
}

