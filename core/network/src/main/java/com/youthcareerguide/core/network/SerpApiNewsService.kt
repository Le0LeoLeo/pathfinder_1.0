package com.youthcareerguide.core.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * SerpAPI Google News 服務
 * 使用 SerpAPI 獲取 Google News 新聞
 */
class SerpApiNewsService private constructor(
    private val okHttpClient: OkHttpClient
) {
    
    companion object {
        private const val TAG = "SerpApiNewsService"
        
        // SerpAPI 配置
        // 🔥 備用 API Key（如果 BuildConfig 中沒有配置）
        private const val FALLBACK_API_KEY = "fa968c8f39f31e01ac155537ccb12f32701b8783500f840f2a40a064cd08cf03"
        private const val BASE_URL = "https://serpapi.com/search.json"
        
        // 請求超時時間
        private const val TIMEOUT_MS = 15000
        
        // 每次請求的最大新聞數量
        private const val MAX_NEWS_COUNT = 50  // 🔥 改為 50 條新聞
        
        /**
         * 獲取 API Key（優先使用 BuildConfig，否則使用備用）
         */
        private fun getApiKey(): String {
            return try {
                // 嘗試從 BuildConfig 讀取
                val buildConfigClass = Class.forName("com.youthcareerguide.app.BuildConfig")
                val serpApiKeyField = buildConfigClass.getField("SERPAPI_KEY")
                val key = serpApiKeyField.get(null) as? String
                if (!key.isNullOrBlank()) {
                    Log.d(TAG, "✅ 使用 BuildConfig 中的 SERPAPI_KEY")
                    key
                } else {
                    Log.w(TAG, "⚠️ BuildConfig.SERPAPI_KEY 為空，使用備用 API Key")
                    FALLBACK_API_KEY
                }
            } catch (e: Exception) {
                Log.w(TAG, "⚠️ 無法讀取 BuildConfig.SERPAPI_KEY，使用備用 API Key: ${e.message}")
                FALLBACK_API_KEY
            }
        }
        
        @Volatile
        private var instance: SerpApiNewsService? = null
        
        /**
         * 獲取單例實例
         */
        fun getInstance(): SerpApiNewsService {
            return instance ?: synchronized(this) {
                instance ?: createInstance().also { instance = it }
            }
        }
        
        private fun createInstance(): SerpApiNewsService {
            val client = OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)
                .readTimeout(TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)
                .writeTimeout(TIMEOUT_MS.toLong(), TimeUnit.MILLISECONDS)
                .build()
            
            return SerpApiNewsService(client)
        }
    }
    
    /**
     * 新聞項目數據類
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
     * 獲取教育相關新聞（全球華語地區）
     * @param query 搜索關鍵字（默認：大學 教育 升學 - 不限定台灣）
     * @return 新聞列表
     */
    suspend fun fetchEducationNews(query: String = "大學 教育 升學"): List<NewsItem> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🚀 開始獲取教育新聞: query=$query")
            
            val url = buildSerpApiUrl(query)
            Log.d(TAG, "📡 請求 URL: $url")
            
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (!response.isSuccessful || responseBody == null) {
                Log.e(TAG, "❌ API 請求失敗: HTTP ${response.code}")
                return@withContext emptyList()
            }
            
            Log.d(TAG, "✅ API 響應成功，開始解析 JSON")
            parseNewsResponse(responseBody)
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 搜索特定大學的新聞
     * @param universityName 大學名稱
     * @return 新聞列表
     */
    suspend fun searchUniversityNews(universityName: String): List<NewsItem> {
        return fetchEducationNews("$universityName 大學")
    }
    
    /**
     * 獲取大學申請相關新聞
     */
    suspend fun fetchAdmissionNews(): List<NewsItem> {
        return fetchEducationNews("大學申請 入學 招生")
    }
    
    /**
     * 獲取教育政策新聞
     */
    suspend fun fetchEducationPolicyNews(): List<NewsItem> {
        return fetchEducationNews("教育政策 大學 高等教育")
    }
    
    /**
     * 構建 SerpAPI 請求 URL
     */
    private fun buildSerpApiUrl(query: String): String {
        val apiKey = getApiKey()
        return "$BASE_URL?" +
                "engine=google_news&" +
                "q=${java.net.URLEncoder.encode(query, "UTF-8")}&" +
                // 不指定 gl 參數，讓新聞來源更加多樣化（包含台灣、香港、中國大陸、新加坡等華語地區）
                "hl=zh-TW&" +  // 語言：繁體中文
                "num=$MAX_NEWS_COUNT&" +
                "api_key=$apiKey"
    }
    
    /**
     * 解析 SerpAPI 響應
     */
    private fun parseNewsResponse(responseBody: String): List<NewsItem> {
        try {
            val json = JSONObject(responseBody)
            
            // 檢查是否有錯誤
            if (json.has("error")) {
                Log.e(TAG, "❌ API 錯誤: ${json.getString("error")}")
                return emptyList()
            }
            
            val newsResults = json.optJSONArray("news_results") ?: run {
                Log.w(TAG, "⚠️ 沒有 news_results 字段")
                return emptyList()
            }
            
            val newsList = mutableListOf<NewsItem>()
            
            for (i in 0 until newsResults.length()) {
                val newsItem = newsResults.getJSONObject(i)
                
                val title = newsItem.optString("title", "")
                val link = newsItem.optString("link", "")
                val snippet = newsItem.optString("snippet", "")
                val date = newsItem.optString("date", "未知時間")
                
                // 🔥 修復：source 是一個 JSON 對象，需要提取 name 字段
                val source = if (newsItem.has("source")) {
                    val sourceObj = newsItem.optJSONObject("source")
                    sourceObj?.optString("name", "未知來源") ?: "未知來源"
                } else {
                    "未知來源"
                }
                
                val thumbnail = if (newsItem.has("thumbnail")) newsItem.optString("thumbnail") else null
                
                // 只添加有標題和鏈接的新聞
                if (title.isNotEmpty() && link.isNotEmpty()) {
                    newsList.add(
                        NewsItem(
                            title = title,
                            url = link,
                            summary = snippet.ifEmpty { title },
                            publishTime = date,
                            source = source,
                            imageUrl = thumbnail
                        )
                    )
                }
            }
            
            Log.d(TAG, "🎉 成功解析 ${newsList.size} 條新聞")
            return newsList
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 解析響應失敗", e)
            return emptyList()
        }
    }
}

