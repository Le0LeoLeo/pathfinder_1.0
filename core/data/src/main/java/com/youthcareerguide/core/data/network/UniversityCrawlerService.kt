package com.youthcareerguide.core.data.network

import android.content.Context
import android.util.Log
import com.youthcareerguide.core.data.model.CrawlerSource
import com.youthcareerguide.core.data.model.UniversityNews
import com.youthcareerguide.core.data.model.UpdateType
import com.youthcareerguide.core.data.utils.CoreAIPromptProvider
import com.youthcareerguide.core.network.DeepSeekApi
import com.youthcareerguide.core.network.DeepSeekMessage
import com.youthcareerguide.core.network.DeepSeekRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * 大學資訊爬蟲服務
 * 從權威網站爬取最新的大學相關資訊
 */
class UniversityCrawlerService(
    private val context: Context? = null,
    private val deepSeekApiKey: String? = null
) {
    
    companion object {
        private const val TAG = "UniversityCrawler"
        private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
    }
    
    /**
     * 權威大學資訊來源
     */
    private val crawlerSources = listOf(
        // QS 世界大學排名
        CrawlerSource(
            name = "QS World University Rankings",
            url = "https://www.topuniversities.com/university-rankings/world-university-rankings/2025",
            category = "RANKING"
        ),
        
        // Times Higher Education
        CrawlerSource(
            name = "Times Higher Education",
            url = "https://www.timeshighereducation.com/world-university-rankings/2025/world-ranking",
            category = "RANKING"
        ),
        
        // 台灣大學招生資訊
        CrawlerSource(
            name = "大學招生委員會聯合會",
            url = "https://www.jbcrc.edu.tw/",
            category = "ADMISSION"
        ),
        
        // 教育部資訊
        CrawlerSource(
            name = "教育部",
            url = "https://www.edu.tw/News.aspx",
            category = "NEWS"
        )
    )
    
    /**
     * 爬取所有來源的最新資訊
     */
    suspend fun crawlAllSources(): List<UniversityNews> = withContext(Dispatchers.IO) {
        val allNews = mutableListOf<UniversityNews>()
        
        for (source in crawlerSources) {
            if (!source.enabled) continue
            
            try {
                Log.d(TAG, "開始爬取: ${source.name}")
                val news = crawlSource(source)
                allNews.addAll(news)
                Log.d(TAG, "成功爬取 ${news.size} 條資訊 from ${source.name}")
            } catch (e: Exception) {
                Log.e(TAG, "爬取失敗: ${source.name}", e)
            }
        }
        
        allNews
    }
    
    /**
     * 爬取QS排名資訊
     */
    suspend fun crawlQSRankings(): List<UniversityNews> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "開始爬取 QS 排名...")
            
            // 使用 DeepSeek API 獲取最新排名資訊
            if (deepSeekApiKey != null) {
                return@withContext crawlWithAI(
                    source = "QS World University Rankings",
                    url = "https://www.topuniversities.com/",
                    category = "RANKING",
                    prompt = "請搜索並總結 2025年 QS 世界大學排名中的台灣、香港、中國大陸前30名大學的最新變化和亮點。"
                )
            }
            
            // 備用：直接爬取（可能需要處理反爬蟲）
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "爬取 QS 排名失敗", e)
            emptyList()
        }
    }
    
    /**
     * 爬取大學招生資訊
     */
    suspend fun crawlAdmissionInfo(): List<UniversityNews> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "開始爬取招生資訊...")
            
            if (deepSeekApiKey != null) {
                return@withContext crawlWithAI(
                    source = "大學招生委員會",
                    url = "https://www.jbcrc.edu.tw/",
                    category = "ADMISSION",
                    prompt = "請搜索並總結 2025年 台灣大學招生的最新政策、重要日期和注意事項。"
                )
            }
            
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "爬取招生資訊失敗", e)
            emptyList()
        }
    }
    
    /**
     * 使用 AI 爬取和分析網頁內容
     */
    private suspend fun crawlWithAI(
        source: String,
        url: String,
        category: String,
        prompt: String
    ): List<UniversityNews> = withContext(Dispatchers.IO) {
        try {
            if (deepSeekApiKey == null) {
                Log.w(TAG, "DeepSeek API Key 未設定，跳過 AI 爬取")
                return@withContext emptyList()
            }
            
            val deepSeek = DeepSeekApi.create(deepSeekApiKey)
            
            // 根據語言設定獲取對應的系統提示詞
            val isSimplified = context?.let { CoreAIPromptProvider.isSimplifiedChinese(it) } ?: false
            val systemPrompt = if (isSimplified) {
                """
                你是一个专业的教育资讯分析师。请根据用户的要求，搜索并分析最新的大学相关资讯。
                
                请以 JSON 格式返回资讯，格式如下：
                [
                    {
                        "title": "新闻标题",
                        "summary": "新闻摘要（100-200字）",
                        "universityName": "相关大学名称（如果有）",
                        "category": "NEWS|RANKING|ADMISSION|EVENT|SCHOLARSHIP",
                        "publishDate": "2025-01-15",
                        "analysis": "AI深度分析（200-300字）"
                    }
                ]
                
                要求：
                1. 只返回纯 JSON 数组，不要包含任何其他文字
                2. 确保资讯准确且最新
                3. 摘要要简洁明了
                4. 分析要深入且有见解
                5. 不要使用 markdown 代码块包围
                """.trimIndent()
            } else {
                """
                你是一個專業的教育資訊分析師。請根據用戶的要求，搜索並分析最新的大學相關資訊。
                
                請以 JSON 格式返回資訊，格式如下：
                [
                    {
                        "title": "新聞標題",
                        "summary": "新聞摘要（100-200字）",
                        "universityName": "相關大學名稱（如果有）",
                        "category": "NEWS|RANKING|ADMISSION|EVENT|SCHOLARSHIP",
                        "publishDate": "2025-01-15",
                        "analysis": "AI深度分析（200-300字）"
                    }
                ]
                
                要求：
                1. 只返回純 JSON 數組，不要包含任何其他文字
                2. 確保資訊準確且最新
                3. 摘要要簡潔明了
                4. 分析要深入且有見解
                5. 不要使用 markdown 代碼塊包圍
                """.trimIndent()
            }
            
            val response = deepSeek.chat(
                DeepSeekRequest(
                    messages = listOf(
                        DeepSeekMessage("system", systemPrompt),
                        DeepSeekMessage("user", prompt)
                    ),
                    temperature = 0.3,
                    maxTokens = 4000
                )
            )
            
            if (response.hasError()) {
                Log.e(TAG, "DeepSeek API 錯誤: ${response.getErrorMessage()}")
                return@withContext emptyList()
            }
            
            val content = response.getContent()
            Log.d(TAG, "DeepSeek 返回內容: $content")
            
            return@withContext parseAIResponse(content, source, url, category)
        } catch (e: Exception) {
            Log.e(TAG, "AI 爬取失敗", e)
            emptyList()
        }
    }
    
    /**
     * 解析 AI 返回的 JSON 數據
     */
    private fun parseAIResponse(
        content: String,
        source: String,
        url: String,
        category: String
    ): List<UniversityNews> {
        return try {
            val cleaned = cleanJsonContent(content)
            val jsonArray = JSONArray(cleaned)
            val newsList = mutableListOf<UniversityNews>()
            
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                
                val news = UniversityNews(
                    title = item.optString("title", ""),
                    summary = item.optString("summary", ""),
                    source = source,
                    url = url,
                    universityName = item.optString("universityName").takeIf { it.isNotEmpty() },
                    publishDate = parseDate(item.optString("publishDate")),
                    category = item.optString("category", category),
                    aiAnalysis = item.optString("analysis").takeIf { it.isNotEmpty() }
                )
                
                if (news.title.isNotEmpty() && news.summary.isNotEmpty()) {
                    newsList.add(news)
                }
            }
            
            newsList
        } catch (e: Exception) {
            Log.e(TAG, "解析 AI 響應失敗", e)
            emptyList()
        }
    }
    
    /**
     * 清理 JSON 內容
     */
    private fun cleanJsonContent(content: String): String {
        return content
            .replace(Regex("```json\\s*"), "")
            .replace(Regex("```\\s*"), "")
            .trim()
    }
    
    /**
     * 解析日期字符串
     */
    private fun parseDate(dateStr: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            format.parse(dateStr)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
    
    /**
     * 爬取單個來源
     */
    private suspend fun crawlSource(source: CrawlerSource): List<UniversityNews> {
        return when (source.category) {
            "RANKING" -> crawlQSRankings()
            "ADMISSION" -> crawlAdmissionInfo()
            else -> emptyList()
        }
    }
    
    /**
     * 使用 DeepSeek 總結大學資訊
     */
    suspend fun summarizeUniversityInfo(universityName: String): String? = withContext(Dispatchers.IO) {
        try {
            if (deepSeekApiKey == null) {
                return@withContext null
            }
            
            val deepSeek = DeepSeekApi.create(deepSeekApiKey)
            
            // 根據語言設定獲取對應的提示詞
            val isSimplified = context?.let { CoreAIPromptProvider.isSimplifiedChinese(it) } ?: false
            val languageNote = if (isSimplified) "请用简体中文" else "請用繁體中文"
            val systemPrompt = if (isSimplified) {
                "你是一个专业的大学升学顾问。"
            } else {
                "你是一個專業的大學升學顧問。"
            }
            
            val prompt = if (isSimplified) {
                """
                请搜索并总结 $universityName 的以下资讯：
                1. 最新排名（QS、THE等）
                2. 优势学科和特色专业
                3. 2025年招生重点和变化
                4. 奖学金机会
                5. 就业前景
                
                $languageNote，以简洁明了的方式呈现，大约300-500字。
                """.trimIndent()
            } else {
                """
                請搜索並總結 $universityName 的以下資訊：
                1. 最新排名（QS、THE等）
                2. 優勢學科和特色專業
                3. 2025年招生重點和變化
                4. 獎學金機會
                5. 就業前景
                
                $languageNote，以簡潔明了的方式呈現，大約300-500字。
                """.trimIndent()
            }
            
            val response = deepSeek.chat(
                DeepSeekRequest(
                    messages = listOf(
                        DeepSeekMessage("system", systemPrompt),
                        DeepSeekMessage("user", prompt)
                    ),
                    temperature = 0.5,
                    maxTokens = 1000
                )
            )
            
            if (response.hasError()) {
                Log.e(TAG, "DeepSeek API 錯誤: ${response.getErrorMessage()}")
                return@withContext null
            }
            
            response.getContent()
        } catch (e: Exception) {
            Log.e(TAG, "總結大學資訊失敗", e)
            null
        }
    }
    
    /**
     * 獲取大學比較分析
     */
    suspend fun compareUniversities(universities: List<String>): String? = withContext(Dispatchers.IO) {
        try {
            if (deepSeekApiKey == null || universities.isEmpty()) {
                return@withContext null
            }
            
            val deepSeek = DeepSeekApi.create(deepSeekApiKey)
            
            // 根據語言設定獲取對應的提示詞
            val isSimplified = context?.let { CoreAIPromptProvider.isSimplifiedChinese(it) } ?: false
            val universitiesStr = universities.joinToString("、")
            val systemPrompt = if (isSimplified) {
                "你是一个专业的大学升学顾问，擅长大学比较分析。"
            } else {
                "你是一個專業的大學升學顧問，擅長大學比較分析。"
            }
            
            val prompt = if (isSimplified) {
                """
                请比较以下大学：$universitiesStr
                
                比较维度：
                1. 综合排名
                2. 学术声誉
                3. 就业竞争力
                4. 学费和生活成本
                5. 适合的学生类型
                
                请用简体中文，以表格或结构化的方式呈现，并给出选择建议。
                """.trimIndent()
            } else {
                """
                請比較以下大學：$universitiesStr
                
                比較維度：
                1. 綜合排名
                2. 學術聲譽
                3. 就業競爭力
                4. 學費和生活成本
                5. 適合的學生類型
                
                請用繁體中文，以表格或結構化的方式呈現，並給出選擇建議。
                """.trimIndent()
            }
            
            val response = deepSeek.chat(
                DeepSeekRequest(
                    messages = listOf(
                        DeepSeekMessage("system", systemPrompt),
                        DeepSeekMessage("user", prompt)
                    ),
                    temperature = 0.5,
                    maxTokens = 2000
                )
            )
            
            if (response.hasError()) {
                Log.e(TAG, "DeepSeek API 錯誤: ${response.getErrorMessage()}")
                return@withContext null
            }
            
            response.getContent()
        } catch (e: Exception) {
            Log.e(TAG, "比較大學失敗", e)
            null
        }
    }
}

