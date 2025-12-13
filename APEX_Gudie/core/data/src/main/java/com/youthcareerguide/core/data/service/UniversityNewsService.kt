package com.youthcareerguide.core.data.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.core.network.SerpApiNewsService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 大學新聞服務（簡化版）
 * 直接使用 SerpAPI 獲取新聞，不包含緩存邏輯
 * 緩存由 app 模組的 UniversityNewsService 處理
 */
class UniversityNewsService private constructor(
    private val serpApiService: SerpApiNewsService
) {
    
    companion object {
        private const val TAG = "UniversityNewsService"
        
        @Volatile
        private var instance: UniversityNewsService? = null
        
        /**
         * 獲取單例實例
         */
        fun getInstance(context: Context): UniversityNewsService {
            return instance ?: synchronized(this) {
                instance ?: createInstance().also { instance = it }
            }
        }
        
        private fun createInstance(): UniversityNewsService {
            val serpApiService = SerpApiNewsService.getInstance()
            return UniversityNewsService(serpApiService)
        }
    }
    
    /**
     * 新聞數據類（簡化版，用於核心模組）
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
     * 獲取大學新聞
     * @return 新聞列表
     */
    suspend fun fetchUniversityNews(): List<NewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🚀 開始載入大學新聞")
            
            // 使用 SerpAPI 獲取台灣教育新聞
            val newsItems = serpApiService.fetchEducationNews()
            
            // 轉換為統一的數據格式
            val newsData = newsItems.map { item ->
                NewsData(
                    title = item.title,
                    url = item.url,
                    summary = item.summary,
                    publishTime = item.publishTime,
                    source = item.source,
                    imageUrl = item.imageUrl
                )
            }
            
            Log.d(TAG, "✅ 成功獲取 ${newsData.size} 條新聞")
            newsData
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 載入新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 搜索特定大學的新聞
     */
    suspend fun searchUniversityNews(universityName: String): List<NewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🔍 搜索大學新聞: $universityName")
            
            val newsItems = serpApiService.searchUniversityNews(universityName)
            
            newsItems.map { item ->
                NewsData(
                    title = item.title,
                    url = item.url,
                    summary = item.summary,
                    publishTime = item.publishTime,
                    source = item.source,
                    imageUrl = item.imageUrl
                )
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 搜索大學新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 獲取大學申請新聞
     */
    suspend fun fetchAdmissionNews(): List<NewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "📝 獲取申請新聞")
            
            val newsItems = serpApiService.fetchAdmissionNews()
            
            newsItems.map { item ->
                NewsData(
                    title = item.title,
                    url = item.url,
                    summary = item.summary,
                    publishTime = item.publishTime,
                    source = item.source,
                    imageUrl = item.imageUrl
                )
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取申請新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 獲取教育政策新聞
     */
    suspend fun fetchEducationPolicyNews(): List<NewsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "📜 獲取政策新聞")
            
            val newsItems = serpApiService.fetchEducationPolicyNews()
            
            newsItems.map { item ->
                NewsData(
                    title = item.title,
                    url = item.url,
                    summary = item.summary,
                    publishTime = item.publishTime,
                    source = item.source,
                    imageUrl = item.imageUrl
                )
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取政策新聞失敗", e)
            emptyList()
        }
    }
}

