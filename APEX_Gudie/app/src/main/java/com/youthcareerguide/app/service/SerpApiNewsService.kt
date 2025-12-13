package com.youthcareerguide.app.service

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SerpAPI Google News 服務
 * 使用 SerpAPI 獲取 Google News 新聞
 */
@Singleton
class SerpApiNewsService @Inject constructor(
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
        
        // 每次請求的最大新聞數量（修改为 50 条）
        private const val MAX_NEWS_COUNT = 50
        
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
     * 獲取中國（含港澳台）教育相關新聞
     * @param query 搜索關鍵字（默認：中國 大學 教育 台灣 香港 澳門）
     * @return 新聞列表
     */
    suspend fun fetchEducationNews(
        query: String = "中國 大學 教育 台灣 香港 澳門"
    ): List<NewsItem> = withContext(Dispatchers.IO) {
        Log.d(TAG, "🚀 開始獲取教育新聞: query=$query")
        
        try {
            // 構建 SerpAPI 請求 URL
            val url = buildRequestUrl(query)
            Log.d(TAG, "📡 請求 URL: $url")
            
            // 發送 HTTP 請求
            val request = Request.Builder()
                .url(url)
                .get()
                .addHeader("User-Agent", "Mozilla/5.0 (Android)")
                .build()
            
            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (!response.isSuccessful || responseBody == null) {
                Log.e(TAG, "❌ API 請求失敗: ${response.code}")
                return@withContext emptyList()
            }
            
            Log.d(TAG, "✅ API 響應成功，開始解析 JSON")
            
            // 解析 JSON 響應
            val newsItems = parseNewsResponse(responseBody)
            Log.d(TAG, "🎉 成功解析 ${newsItems.size} 條新聞")
            
            newsItems
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取新聞失敗", e)
            emptyList()
        }
    }
    
    /**
     * 搜索特定大學的相關新聞
     */
    suspend fun searchUniversityNews(universityName: String): List<NewsItem> {
        val query = "台灣 $universityName 大學"
        Log.d(TAG, "🔍 搜索大學新聞: $query")
        return fetchEducationNews(query)
    }
    
    /**
     * 獲取大學申請相關新聞
     */
    suspend fun fetchAdmissionNews(): List<NewsItem> {
        val query = "台灣 大學申請 招生 學測"
        Log.d(TAG, "🎓 獲取大學申請新聞")
        return fetchEducationNews(query)
    }
    
    /**
     * 獲取教育政策相關新聞
     */
    suspend fun fetchEducationPolicyNews(): List<NewsItem> {
        val query = "台灣 教育部 大學 政策"
        Log.d(TAG, "📋 獲取教育政策新聞")
        return fetchEducationNews(query)
    }
    
    /**
     * 構建 SerpAPI 請求 URL
     */
    private fun buildRequestUrl(query: String): String {
        val apiKey = getApiKey()  // 🔥 使用動態獲取的 API Key
        return "$BASE_URL?" +
                "engine=google_news&" +
                "q=${java.net.URLEncoder.encode(query, "UTF-8")}&" +
                "gl=tw&" +           // 地區：台灣
                "hl=zh-TW&" +        // 語言：繁體中文
                "num=$MAX_NEWS_COUNT&" +  // 請求新聞數量（50條）
                "api_key=$apiKey"
    }
    
    /**
     * 解析 SerpAPI 響應 JSON
     */
    private fun parseNewsResponse(jsonResponse: String): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        
        try {
            val rootObject = JSONObject(jsonResponse)
            
            // 檢查是否有錯誤
            if (rootObject.has("error")) {
                val error = rootObject.getString("error")
                Log.e(TAG, "❌ SerpAPI 返回錯誤: $error")
                return emptyList()
            }
            
            // 獲取 news_results 數組
            if (!rootObject.has("news_results")) {
                Log.w(TAG, "⚠️ 響應中沒有 news_results 字段")
                return emptyList()
            }
            
            val newsResults = rootObject.getJSONArray("news_results")
            Log.d(TAG, "📰 找到 ${newsResults.length()} 條原始新聞")
            
            // 解析每條新聞
            for (i in 0 until newsResults.length()) {
                if (newsList.size >= MAX_NEWS_COUNT) break
                
                try {
                    val newsItem = newsResults.getJSONObject(i)
                    val parsedNews = parseNewsItem(newsItem)
                    
                    if (parsedNews != null) {
                        newsList.add(parsedNews)
                        Log.d(TAG, "✅ 解析新聞 #${i + 1}: ${parsedNews.title}")
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "⚠️ 解析新聞項 #$i 失敗", e)
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 解析 JSON 響應失敗", e)
        }
        
        return newsList
    }
    
    /**
     * 解析單條新聞項
     */
    private fun parseNewsItem(newsObject: JSONObject): NewsItem? {
        try {
            // 標題（必須）
            val title = newsObject.optString("title", "").trim()
            if (title.isEmpty() || title.length < 10) {
                Log.w(TAG, "⚠️ 標題無效或太短")
                return null
            }
            
            // URL（必須）
            val link = newsObject.optString("link", "").trim()
            if (link.isEmpty() || !link.startsWith("http")) {
                Log.w(TAG, "⚠️ URL 無效: $link")
                return null
            }
            
            // 摘要
            val snippet = newsObject.optString("snippet", "").trim()
            val summary = if (snippet.isNotEmpty()) snippet else title
            
            // 發布時間
            val date = newsObject.optString("date", "最近").trim()
            
            // 來源
            val source = if (newsObject.has("source")) {
                val sourceObj = newsObject.getJSONObject("source")
                sourceObj.optString("name", "Google News")
            } else {
                "Google News"
            }
            
            // 圖片 URL
            val thumbnail = newsObject.optString("thumbnail", null)
            
            return NewsItem(
                title = title,
                url = link,
                summary = summary,
                publishTime = date,
                source = source,
                imageUrl = thumbnail
            )
            
        } catch (e: Exception) {
            Log.w(TAG, "⚠️ 解析新聞項失敗", e)
            return null
        }
    }
    
    /**
     * 生成模擬數據（用於測試或網路失敗時的後備方案）
     */
    fun generateMockNews(): List<NewsItem> {
        return listOf(
            NewsItem(
                title = "112學年大學申請入學放榜 錄取率創新高",
                url = "https://news.google.com/mock1",
                summary = "大學申請入學統一分發今天放榜，今年錄取率達91.14%，創下歷年新高...",
                publishTime = "2小時前",
                source = "聯合新聞網"
            ),
            NewsItem(
                title = "台大、清華推出新型AI課程 培育未來科技人才",
                url = "https://news.google.com/mock2",
                summary = "因應人工智慧快速發展，台灣大學與清華大學攜手開設AI專班...",
                publishTime = "5小時前",
                source = "中時新聞網"
            ),
            NewsItem(
                title = "教育部宣布增加大專院校國際交流補助",
                url = "https://news.google.com/mock3",
                summary = "為提升學生國際視野，教育部今年將大幅增加大專院校海外交流補助金額...",
                publishTime = "1天前",
                source = "教育部"
            ),
            NewsItem(
                title = "成功大學研發智慧醫療系統 獲國際大獎",
                url = "https://news.google.com/mock4",
                summary = "成功大學醫學院團隊研發的AI輔助診斷系統，在國際競賽中獲得首獎...",
                publishTime = "2天前",
                source = "成功大學"
            ),
            NewsItem(
                title = "2024大學博覽會下週登場 超過百所學校參展",
                url = "https://news.google.com/mock5",
                summary = "一年一度的大學博覽會將於下週末在台北世貿舉行，預計有超過100所大專院校參展...",
                publishTime = "3天前",
                source = "大學博覽會"
            )
        )
    }
}

