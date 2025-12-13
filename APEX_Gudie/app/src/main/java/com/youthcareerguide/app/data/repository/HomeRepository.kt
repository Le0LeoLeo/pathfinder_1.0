package com.youthcareerguide.app.data.repository

import android.content.Context
import android.util.Log
import com.youthcareerguide.app.data.models.ActivityItem
import com.youthcareerguide.app.data.models.ActivityType
import com.youthcareerguide.app.data.models.NewsItem
import com.youthcareerguide.app.data.models.RecommendationItem
import com.youthcareerguide.app.data.models.UserStats
import com.youthcareerguide.app.ui.home.service.StatisticsService
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.di.DataModule
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.delay

/**
 * 主頁數據倉庫
 * 負責提供主頁所需的所有數據
 */
class HomeRepository(private val context: Context? = null) {
    
    companion object {
        private const val TAG = "HomeRepository"
    }
    
    // 延遲初始化 StatisticsService（僅在需要時創建）
    private val statisticsService: StatisticsService? by lazy {
        context?.let { StatisticsService(it) }
    }
    
    /**
     * 獲取用戶統計數據
     * 使用 StatisticsService 獲取真實的統計數據
     */
    suspend fun getUserStats(): UserStats {
        return try {
            val service = statisticsService
            if (context != null && service != null) {
                // 從 StatisticsService 獲取真實統計數據
                val statistics = service.getAllStatistics()
                
                Log.d(TAG, "✅ 成功獲取統計數據: 面試次數=${statistics.interviewCount}, 平均分數=${statistics.averageScore}, 使用天數=${statistics.usageDays}")
                
                UserStats(
                    interviewCount = statistics.interviewCount,
                    averageScore = statistics.averageScore,
                    daysUsed = statistics.usageDays
                )
            } else {
                // 如果 context 為 null，返回默認值
                Log.w(TAG, "⚠️ Context 為 null，返回默認統計數據")
                UserStats(
                    interviewCount = 0,
                    averageScore = 0,
                    daysUsed = 1
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取統計數據失敗，返回默認值", e)
            // 發生錯誤時返回默認值
            UserStats(
                interviewCount = 0,
                averageScore = 0,
                daysUsed = 1
            )
        }
    }
    
    /**
     * 獲取新聞列表
     * 使用 SerpAPI 獲取真實新聞數據
     */
    suspend fun getNewsList(): List<NewsItem> {
        Log.d(TAG, "🔍 [getNewsList] 開始獲取新聞列表...")
        Log.d(TAG, "🔍 [getNewsList] Context 狀態: ${if (context != null) "可用" else "為 null"}")
        
        return try {
            Log.d(TAG, "🔍 [getNewsList] 準備調用 fetchNewsFromApi()...")
            // 嘗試從 SerpAPI 獲取真實新聞
            val apiNews = fetchNewsFromApi()
            Log.d(TAG, "📡 [getNewsList] API 返回 ${apiNews.size} 條新聞")
            
            if (apiNews.isNotEmpty()) {
                Log.d(TAG, "✅ [getNewsList] 成功獲取 ${apiNews.size} 條真實新聞")
                apiNews
            } else {
                Log.w(TAG, "⚠️ [getNewsList] API 返回空數據，使用模擬數據")
                val mockNews = getMockNews()
                Log.d(TAG, "📝 [getNewsList] 返回 ${mockNews.size} 條模擬新聞")
                mockNews
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ [getNewsList] 獲取新聞失敗，使用模擬數據", e)
            Log.e(TAG, "❌ [getNewsList] 異常類型: ${e.javaClass.simpleName}, 消息: ${e.message}")
            e.printStackTrace()
            val mockNews = getMockNews()
            Log.d(TAG, "📝 [getNewsList] 異常情況下返回 ${mockNews.size} 條模擬新聞")
            mockNews
        }
    }
    
    /**
     * 從 API 獲取新聞
     */
    private suspend fun fetchNewsFromApi(): List<NewsItem> {
        Log.d(TAG, "📡 [fetchNewsFromApi] 開始執行...")
        return if (context != null) {
            try {
                Log.d(TAG, "📡 [fetchNewsFromApi] Context 可用，開始獲取新聞...")
                // 使用 UniversityNewsService（帶緩存）
                Log.d(TAG, "📡 [fetchNewsFromApi] 正在獲取數據庫實例...")
                val database = com.youthcareerguide.app.data.database.DocumentDatabase.getDatabase(context)
                Log.d(TAG, "📡 [fetchNewsFromApi] 數據庫實例獲取成功")
                
                val cachedNewsDao = database.cachedNewsDao()
                Log.d(TAG, "📡 [fetchNewsFromApi] DAO 獲取成功")
                
                val newsService = com.youthcareerguide.app.service.CachedUniversityNewsService(cachedNewsDao, context)
                Log.d(TAG, "📡 [fetchNewsFromApi] 服務實例創建成功，開始調用 fetchUniversityNews()...")
                
                // 獲取新聞（會自動使用緩存）
                val apiNews = newsService.fetchUniversityNews()
                Log.d(TAG, "📡 [fetchNewsFromApi] fetchUniversityNews() 返回 ${apiNews.size} 條原始新聞數據")
                
                // 轉換為 UI 層的 NewsItem 格式
                Log.d(TAG, "📡 [fetchNewsFromApi] 開始轉換為 NewsItem...")
                val newsItems = apiNews.mapIndexed { index, news ->
                    NewsItem(
                        id = index + 1,
                        title = news.title,
                        category = news.source, // 使用來源作為分類
                        date = news.publishTime,
                        imageUrl = news.imageUrl,
                        summary = news.summary,
                        url = news.url,
                        source = news.source
                    )
                }
                Log.d(TAG, "✅ [fetchNewsFromApi] 成功轉換 ${newsItems.size} 條新聞為 NewsItem")
                newsItems
            } catch (e: Exception) {
                Log.e(TAG, "❌ [fetchNewsFromApi] 從 API 獲取新聞失敗", e)
                Log.e(TAG, "❌ [fetchNewsFromApi] 異常類型: ${e.javaClass.simpleName}, 消息: ${e.message}")
                e.printStackTrace()
                emptyList()
            }
        } else {
            Log.w(TAG, "⚠️ [fetchNewsFromApi] Context 為 null，無法從 API 獲取新聞")
            emptyList()
        }
    }
    
    /**
     * 獲取模擬新聞數據（後備方案）
     */
    private fun getMockNews(): List<NewsItem> {
        Log.d(TAG, "📝 生成模擬新聞數據")
        return listOf(
            NewsItem(
                id = 1,
                title = "2024年大學申請趨勢分析",
                category = "升學資訊",
                date = "2天前"
            ),
            NewsItem(
                id = 2,
                title = "AI時代最熱門的5個職業",
                category = "職涯規劃",
                date = "3天前"
            ),
            NewsItem(
                id = 3,
                title = "面試技巧：如何給面試官留下深刻印象",
                category = "面試指南",
                date = "5天前"
            )
        )
    }
    
    /**
     * 獲取最近活動列表
     */
    suspend fun getRecentActivities(): List<ActivityItem> {
        delay(400)
        
        // TODO: 從數據庫獲取用戶活動記錄
        return listOf(
            ActivityItem(
                id = 1,
                title = "完成面試練習",
                description = "軟體工程師模擬面試",
                time = "2小時前",
                type = ActivityType.INTERVIEW
            ),
            ActivityItem(
                id = 2,
                title = "AI諮詢對話",
                description = "討論了職涯發展方向",
                time = "昨天",
                type = ActivityType.AI_CHAT
            ),
            ActivityItem(
                id = 3,
                title = "查詢大學資訊",
                description = "瀏覽了台灣大學資訊工程系",
                time = "2天前",
                type = ActivityType.UNIVERSITY_SEARCH
            )
        )
    }
    
    /**
     * 獲取每日提示
     */
    suspend fun getDailyTip(): String {
        delay(300)
        
        val tips = listOf(
            "每天練習一次模擬面試，能大幅提升你的表達能力！",
            "了解自己的興趣和優勢，是選擇職業的第一步。",
            "提前規劃大學申請時程，避免錯過重要期限。",
            "面試時保持自信，但也要展現謙虛學習的態度。",
            "多與學長姐交流，他們的經驗能幫你少走彎路。"
        )
        
        // 根據日期返回不同的提示
        val dayOfYear = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        return tips[(dayOfYear % tips.size).toInt()]
    }
    
    /**
     * 獲取AI推薦列表
     * 基於用戶的興趣、理想大學等資料生成個性化推薦
     */
    suspend fun getAIRecommendations(): List<RecommendationItem> {
        return try {
            Log.d(TAG, "🤖 開始獲取AI推薦...")
            
            // 獲取當前用戶資料
            val userId = UserSession.getCurrentUserId()
            if (userId == null) {
                Log.w(TAG, "⚠️ 未找到當前用戶ID，返回空推薦列表")
                return emptyList()
            }
            
            // 獲取用戶資料
            val user = getUserProfile(userId)
            if (user == null) {
                Log.w(TAG, "⚠️ 無法獲取用戶資料，返回默認推薦")
                return getDefaultRecommendations()
            }
            
            Log.d(TAG, "✅ 成功獲取用戶資料: ${user.name}, 興趣: ${user.interests}, 理想大學: ${user.dreamUniversity}")
            
            // 基於用戶資料生成推薦
            val recommendations = generateRecommendations(user)
            Log.d(TAG, "✅ 生成 ${recommendations.size} 個推薦項目")
            
            recommendations
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取AI推薦失敗", e)
            getDefaultRecommendations()
        }
    }
    
    /**
     * 獲取用戶資料
     */
    private suspend fun getUserProfile(userId: String): User? {
        return try {
            if (context == null) {
                Log.w(TAG, "⚠️ Context 為 null，無法獲取用戶資料")
                return null
            }
            
            val database = DataModule.provideAppDatabase(context!!)
            val userDao = database.userDao()
            val userRepository = UserRepositoryImpl(userDao)
            
            val result = userRepository.getUserById(userId)
            when (result) {
                is com.youthcareerguide.core.common.Result.Success -> {
                    Log.d(TAG, "✅ 成功獲取用戶資料: ${result.data.name}")
                    result.data
                }
                is com.youthcareerguide.core.common.Result.Error -> {
                    Log.e(TAG, "❌ 獲取用戶資料失敗: ${result.exception.message}")
                    null
                }
                is com.youthcareerguide.core.common.Result.Loading -> {
                    Log.d(TAG, "⏳ 正在載入用戶資料...")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取用戶資料時發生異常", e)
            null
        }
    }
    
    /**
     * 基於用戶資料生成推薦
     */
    private fun generateRecommendations(user: User): List<RecommendationItem> {
        val recommendations = mutableListOf<RecommendationItem>()
        
        // 1. 如果有理想大學，推薦相關大學
        if (user.dreamUniversity.isNotEmpty()) {
            recommendations.add(
                RecommendationItem(
                    id = "rec_university_1",
                    title = user.dreamUniversity,
                    subtitle = "根據您的理想大學推薦",
                    description = "這所大學與您的理想大學相似，可能符合您的升學目標。",
                    type = RecommendationItem.RecommendationType.UNIVERSITY,
                    matchScore = 92,
                    icon = "🏛️",
                    actionUrl = user.dreamUniversity,
                    category = "大學推薦"
                )
            )
        }
        
        // 2. 如果有興趣，推薦相關專業
        if (user.interests.isNotEmpty()) {
            val interests = user.interests.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (interests.isNotEmpty()) {
                val firstInterest = interests.first()
                recommendations.add(
                    RecommendationItem(
                        id = "rec_major_1",
                        title = "$firstInterest 相關專業",
                        subtitle = "基於您的興趣推薦",
                        description = "根據您對「$firstInterest」的興趣，這些專業可能適合您。",
                        type = RecommendationItem.RecommendationType.MAJOR,
                        matchScore = 88,
                        icon = "📚",
                        actionUrl = firstInterest,
                        category = "專業推薦"
                    )
                )
            }
        }
        
        // 3. 如果有理想專業，推薦相關課程
        if (user.dreamMajor.isNotEmpty()) {
            recommendations.add(
                RecommendationItem(
                    id = "rec_course_1",
                    title = "${user.dreamMajor} 入門課程",
                    subtitle = "為您的理想專業做準備",
                    description = "提前學習相關知識，為進入${user.dreamMajor}專業做好準備。",
                    type = RecommendationItem.RecommendationType.COURSE,
                    matchScore = 85,
                    icon = "📖",
                    actionUrl = user.dreamMajor,
                    category = "課程推薦"
                )
            )
        }
        
        // 4. 根據年級推薦活動
        val gradeRecommendations = when {
            user.grade <= 1 -> "高一新生適應活動"
            user.grade == 2 -> "高二探索活動"
            else -> "高三升學準備活動"
        }
        recommendations.add(
            RecommendationItem(
                id = "rec_activity_1",
                title = gradeRecommendations,
                subtitle = "適合您當前年級",
                description = "這些活動可以幫助您更好地規劃升學路徑。",
                type = RecommendationItem.RecommendationType.ACTIVITY,
                matchScore = 80,
                icon = "🎯",
                category = "活動推薦"
            )
        )
        
        // 5. 職涯規劃推薦
        recommendations.add(
            RecommendationItem(
                id = "rec_career_1",
                title = "職涯探索指南",
                subtitle = "探索未來職業方向",
                description = "了解不同職業的工作內容和發展前景，找到適合您的職業方向。",
                type = RecommendationItem.RecommendationType.CAREER,
                matchScore = 75,
                icon = "💼",
                category = "職涯推薦"
            )
        )
        
        return recommendations.take(5) // 最多返回5個推薦
    }
    
    /**
     * 獲取默認推薦（當無法獲取用戶資料時）
     */
    private fun getDefaultRecommendations(): List<RecommendationItem> {
        return listOf(
            RecommendationItem(
                id = "rec_default_1",
                title = "完成個人資料",
                subtitle = "獲取個性化推薦",
                description = "填寫您的興趣和理想大學，我們將為您提供更精準的推薦。",
                type = RecommendationItem.RecommendationType.ACTIVITY,
                matchScore = 0,
                icon = "📝",
                category = "提示"
            ),
            RecommendationItem(
                id = "rec_default_2",
                title = "探索大學資訊",
                subtitle = "了解各大學特色",
                description = "瀏覽大學資料庫，了解不同大學的專業設置和特色。",
                type = RecommendationItem.RecommendationType.UNIVERSITY,
                matchScore = 0,
                icon = "🏛️",
                category = "大學推薦"
            )
        )
    }
}


