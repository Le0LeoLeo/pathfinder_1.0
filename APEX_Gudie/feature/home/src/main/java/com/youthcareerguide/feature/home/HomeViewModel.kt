package com.youthcareerguide.feature.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.GoalRepository
import com.youthcareerguide.core.data.session.UserModeManager
import com.youthcareerguide.feature.home.service.UniversityRecommendationService
import com.youthcareerguide.feature.home.service.DiscoveryContentGenerator
import com.youthcareerguide.feature.home.data.database.DiscoveryFeedDatabase
import com.youthcareerguide.feature.home.data.model.toInspirationCard
import com.youthcareerguide.feature.home.data.model.toEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

/**
 * 首頁 ViewModel
 * 管理首頁的業務邏輯和狀態
 * 
 * 使用 Hilt 進行依賴注入，注入 UserModeManager 來監聽用戶模式變化
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userModeManager: UserModeManager,
    private val goalRepository: GoalRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    // UI 狀態
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    // 用戶資料
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()
    
    // 🆕 大學新聞數據
    private val _universityNews = MutableStateFlow<List<UniversityNewsData>>(emptyList())
    val universityNews: StateFlow<List<UniversityNewsData>> = _universityNews.asStateFlow()
    
    private val _newsLoading = MutableStateFlow(false)
    val newsLoading: StateFlow<Boolean> = _newsLoading.asStateFlow()
    
    // 標記是否已經載入過新聞（避免重複載入）
    private var hasLoadedNews = false
    
    // 🆕 推薦大學數據
    private val _recommendedUniversities = MutableStateFlow<List<com.youthcareerguide.feature.home.service.UniversityRecommendationService.RecommendedUniversity>>(emptyList())
    val recommendedUniversities: StateFlow<List<com.youthcareerguide.feature.home.service.UniversityRecommendationService.RecommendedUniversity>> = _recommendedUniversities.asStateFlow()
    
    private val _recommendationsLoading = MutableStateFlow(false)
    val recommendationsLoading: StateFlow<Boolean> = _recommendationsLoading.asStateFlow()
    
    // 🆕 用戶模式（從 UserModeManager 獲取 Flow，轉換為 StateFlow 供 UI 使用）
    // 使用 Eagerly 確保立即開始共享，不會延遲發出初始值
    val userMode: StateFlow<UserMode> = userModeManager.userModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = userModeManager.getUserMode() // 立即獲取當前模式作為初始值
    )
    
    // 🆕 衝刺模式數據（儀表板數據）
    private val _dashboardData = MutableStateFlow<DashboardData?>(null)
    val dashboardData: StateFlow<DashboardData?> = _dashboardData.asStateFlow()
    
    // 🆕 探索模式數據（發現流數據）
    private val _discoveryFeed = MutableStateFlow<List<InspirationCard>>(emptyList())
    val discoveryFeed: StateFlow<List<InspirationCard>> = _discoveryFeed.asStateFlow()
    
    init {
        loadUserData()
        // 立即載入當前模式的數據（不等待 Flow 發出值）
        loadInitialModeData()
        observeUserMode()
    }
    
    /**
     * 🆕 立即載入當前模式的數據
     * 確保在 ViewModel 初始化時就載入數據，不等待 Flow 發出值
     */
    private fun loadInitialModeData() {
        viewModelScope.launch {
            val currentMode = userModeManager.getUserMode()
            android.util.Log.d("HomeViewModel", "🔄 初始化載入模式數據: ${currentMode.displayName}")
            
            // 根據模式載入對應數據
            when (currentMode) {
                UserMode.SPRINT -> {
                    android.util.Log.d("HomeViewModel", "🚀 初始化載入衝刺模式數據...")
                    loadDashboardData()
                    loadUniversityNews()
                }
                UserMode.EXPLORE -> {
                    android.util.Log.d("HomeViewModel", "🧭 初始化載入探索模式數據...")
                    loadDiscoveryFeed()
                    loadUniversityNews()
                }
            }
        }
    }
    
    /**
     * 🆕 監聽用戶模式變化
     * 根據模式切換載入不同的數據
     * 這個方法會在初始化時立即觸發一次，載入當前模式的數據
     */
    private fun observeUserMode() {
        viewModelScope.launch {
            userMode.collectLatest { mode ->
                android.util.Log.d("HomeViewModel", "🔄 用戶模式: ${mode.displayName}")
                
                // 根據模式載入對應數據
                when (mode) {
                    UserMode.SPRINT -> {
                        android.util.Log.d("HomeViewModel", "🚀 載入衝刺模式數據...")
                        loadDashboardData()
                        loadUniversityNews()
                        // 清空探索模式數據
                        _discoveryFeed.value = emptyList()
                    }
                    UserMode.EXPLORE -> {
                        android.util.Log.d("HomeViewModel", "🧭 載入探索模式數據...")
                        loadDiscoveryFeed()
                        loadUniversityNews()
                        // 清空衝刺模式數據
                        _dashboardData.value = null
                    }
                }
                
                // 更新 UI 狀態
                _uiState.value = _uiState.value.copy(
                    currentMode = mode,
                    showDashboard = mode == UserMode.SPRINT,
                    showDiscoveryFeed = mode == UserMode.EXPLORE,
                    isLoading = false
                )
                
                android.util.Log.d("HomeViewModel", "✅ 數據載入完成 - Dashboard: ${_dashboardData.value != null}, DiscoveryFeed: ${_discoveryFeed.value.size}")
            }
        }
    }
    
    /**
     * 載入用戶資料
     */
    private fun loadUserData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // 這裡使用模擬用戶 ID，實際應用中應該從登入狀態獲取
            val result = userRepository.getUserById("1")
            
            when (result) {
                is Result.Success -> {
                    _user.value = result.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exception.message
                    )
                }
                is Result.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }
    
    /**
     * 重新載入資料
     */
    fun refresh() {
        loadUserData()
    }
    
    /**
     * 清除錯誤訊息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * 🆕 載入大學新聞（從緩存或 SerpAPI）
     */
    private fun loadUniversityNews() {
        // 如果已經載入過且有資料，直接返回（避免重複載入）
        if (hasLoadedNews && _universityNews.value.isNotEmpty()) {
            return
        }
        
        viewModelScope.launch {
            // 初始載入不顯示 loading（避免閃爍）
            if (!hasLoadedNews) {
                _newsLoading.value = false
            }
            
            try {
                // 使用 UniversityNewsLoader 載入新聞（優先使用緩存）
                val newsItems = UniversityNewsLoader.loadNews(context)
                
                if (newsItems.isNotEmpty()) {
                    _universityNews.value = newsItems
                    hasLoadedNews = true
                    // 只在首次載入時輸出日誌
                    if (!hasLoadedNews) {
                        android.util.Log.d("HomeViewModel", "✅ 成功載入新聞: ${newsItems.size} 條")
                    }
                } else {
                    _universityNews.value = emptyList()
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "❌ 載入新聞失敗", e)
                _universityNews.value = emptyList()
            } finally {
                _newsLoading.value = false
            }
        }
    }
    
    /**
     * 重新載入新聞（強制刷新，跳過緩存）
     */
    fun refreshNews() {
        hasLoadedNews = false  // 重置標記，允許重新載入
        
        viewModelScope.launch {
            _newsLoading.value = true
            android.util.Log.d("HomeViewModel", "🔄 強制刷新新聞...")
            
            try {
                // 使用刷新方法跳過緩存
                val newsItems = UniversityNewsLoader.refreshNews(context)
                
                if (newsItems.isNotEmpty()) {
                    android.util.Log.d("HomeViewModel", "✅ 刷新成功: ${newsItems.size} 條")
                    _universityNews.value = newsItems
                    hasLoadedNews = true
                } else {
                    android.util.Log.w("HomeViewModel", "⚠️ 刷新後未獲取到新聞")
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "❌ 刷新新聞失敗", e)
            } finally {
                _newsLoading.value = false
            }
        }
    }
    
    /**
     * 🆕 載入推薦大學（基於用戶的 MBTI 和個人數據）
     */
    fun loadRecommendedUniversities(userData: com.youthcareerguide.feature.home.service.UniversityRecommendationService.UserData) {
        viewModelScope.launch {
            _recommendationsLoading.value = true
            android.util.Log.d("HomeViewModel", "🎯 開始載入推薦大學...")
            
            try {
                val firestore = FirebaseFirestore.getInstance()
                val recommendationService = UniversityRecommendationService(context, firestore)
                
                val recommendations = recommendationService.getRecommendedUniversities(userData, maxCount = 5)
                
                if (recommendations.isNotEmpty()) {
                    _recommendedUniversities.value = recommendations
                    android.util.Log.d("HomeViewModel", "✅ 成功載入 ${recommendations.size} 個推薦")
                } else {
                    android.util.Log.w("HomeViewModel", "⚠️ 未獲取到推薦大學")
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "❌ 載入推薦大學失敗", e)
            } finally {
                _recommendationsLoading.value = false
            }
        }
    }
    
    /**
     * 🆕 載入衝刺模式的儀表板數據
     * 從 GoalRepository 獲取真實數據
     */
    private fun loadDashboardData() {
        viewModelScope.launch {
            try {
                val userId = "default_user" // TODO: 從登入狀態獲取
                
                // 獲取當前活躍目標
                val activeTarget = goalRepository.getActiveTarget(userId)
                    .first()
                
                if (activeTarget == null) {
                    // 沒有目標時顯示空狀態
                    _dashboardData.value = DashboardData(
                        goalCompletionRate = 0f,
                        pendingTasks = emptyList(),
                        interviewCountdown = 0,
                        recentAchievements = emptyList()
                    )
                    android.util.Log.d("HomeViewModel", "⚠️ 沒有活躍目標")
                    return@launch
                }
                
                // 獲取里程碑（待辦事項）
                val milestones = goalRepository.getMilestonesByTarget(activeTarget.id)
                    .first()
                
                val pendingTasks = milestones
                    .filter { it.status == com.youthcareerguide.core.data.model.MilestoneStatus.PENDING }
                    .map { it.name }
                
                // 計算進度（已完成里程碑的權重總和）
                val progress = milestones
                    .filter { it.status == com.youthcareerguide.core.data.model.MilestoneStatus.DONE }
                    .sumOf { it.weight.toDouble() }.toFloat() / 100f
                
                // 計算距離目標日期的天數
                val daysUntil = goalRepository.getDaysUntilTarget(activeTarget.id) ?: 0
                
                // 獲取最近完成的里程碑（成就）
                val recentAchievements = milestones
                    .filter { it.status == com.youthcareerguide.core.data.model.MilestoneStatus.DONE }
                    .sortedByDescending { it.completedAt?.time ?: 0L }
                    .take(2)
                    .map { "完成 ${it.name}" }
                
                _dashboardData.value = DashboardData(
                    goalCompletionRate = progress,
                    pendingTasks = pendingTasks,
                    interviewCountdown = daysUntil,
                    recentAchievements = recentAchievements
                )
                
                android.util.Log.d("HomeViewModel", "✅ 儀表板數據載入成功: 進度=${(progress * 100).toInt()}%, 待辦=${pendingTasks.size}項, 倒數=${daysUntil}天")
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "❌ 載入儀表板數據失敗", e)
                // 失敗時使用空數據
                _dashboardData.value = DashboardData(
                    goalCompletionRate = 0f,
                    pendingTasks = emptyList(),
                    interviewCountdown = 0,
                    recentAchievements = emptyList()
                )
            }
        }
    }
    
    /**
     * 🆕 載入探索模式的發現流數據（DiscoveryFeed）
     * 優先從本地數據庫加載，如果沒有則使用 AI 生成並保存
     */
    private fun loadDiscoveryFeed() {
        viewModelScope.launch {
            try {
                val database = DiscoveryFeedDatabase.getDatabase(context)
                val dao = database.discoveryFeedDao()
                
                // 獲取今天的日期鍵
                val dateKey = getTodayDateKey()
                
                // 1. 先嘗試從本地數據庫加載今天的內容
                val cachedEntities = dao.getDiscoveryFeedByDateSync(dateKey)
                
                if (cachedEntities.isNotEmpty()) {
                    // 從緩存加載
                    val cards = cachedEntities.map { it.toInspirationCard() }
                    _discoveryFeed.value = cards
                    android.util.Log.d("HomeViewModel", "✅ 從本地緩存載入發現流: ${cards.size} 條，日期: $dateKey")
                    return@launch
                }
                
                // 2. 如果沒有今天的內容，嘗試加載最新的內容
                val latestEntities = dao.getLatestDiscoveryFeed()
                if (latestEntities.isNotEmpty()) {
                    val cards = latestEntities.map { it.toInspirationCard() }
                    _discoveryFeed.value = cards
                    android.util.Log.d("HomeViewModel", "✅ 從本地緩存載入最新發現流: ${cards.size} 條")
                }
                
                // 3. 如果本地也沒有，則使用 AI 生成新內容
                android.util.Log.d("HomeViewModel", "🔄 本地無緩存，開始生成新內容...")
                val generator = DiscoveryContentGenerator(context)
                val result = generator.generateDiscoveryContent()
                
                result.onSuccess { cards ->
                    // 保存到本地數據庫
                    val entities = cards.map { it.toEntity(dateKey) }
                    dao.saveDiscoveryFeedForDate(dateKey, entities)
                    
                    _discoveryFeed.value = cards
                    android.util.Log.d("HomeViewModel", "✅ 成功生成並保存發現流: ${cards.size} 條，日期: $dateKey")
                }.onFailure { error ->
                    android.util.Log.e("HomeViewModel", "❌ AI 生成內容失敗，使用默認內容", error)
                    // 使用默認內容
                    _discoveryFeed.value = listOf(
                        InspirationCard(
                            type = InspirationType.CAREER_FACT,
                            title = "你知道嗎？",
                            content = "專案經理是未來最熱門的職業之一，平均年薪可達50萬以上！",
                            actionText = "了解更多",
                            detailUrl = null,
                            detailContent = "專案經理（Project Manager）是現代企業中不可或缺的角色。根據最新統計，專案經理的平均年薪在台灣可達新台幣50-80萬元，在大型科技公司甚至可達100萬元以上。這個職業需要具備溝通協調、時間管理、風險控制等多項技能，適合喜歡挑戰、善於解決問題的人。隨著數位轉型加速，專案經理的需求持續增長，是值得考慮的職涯方向。"
                        ),
                        InspirationCard(
                            type = InspirationType.SUCCESS_STORY,
                            title = "成功轉行故事",
                            content = "小華從文科轉到數據分析，僅用6個月成功轉行！",
                            actionText = "查看故事",
                            detailUrl = null,
                            detailContent = "小華原本是中文系畢業，在一家出版社擔任編輯工作。雖然工作穩定，但她發現自己對數據分析很感興趣。於是，她利用下班時間自學 Python、SQL 和數據分析工具。6個月後，她成功轉職到一家電商公司擔任數據分析師，薪資提升了40%。小華的轉行秘訣是：1) 明確目標，選擇有前景的領域；2) 系統學習，參加線上課程和實作專案；3) 建立作品集，展示實際能力；4) 積極投遞履歷，不怕被拒絕。她的故事證明，只要有決心和正確的方法，轉行並非不可能。"
                        ),
                        InspirationCard(
                            type = InspirationType.INTEREST_QUIZ,
                            title = "興趣探測",
                            content = "完成10個簡單問題，發現你的職業潛力",
                            actionText = "開始探測",
                            detailUrl = null,
                            detailContent = "興趣探測是發現職業潛力的重要方法。你可以問自己：1) 如果每天有一小時做任何事且不用考慮收入，你會做什麼？2) 你最享受的工作環境是什麼？3) 你喜歡獨立工作還是團隊合作？4) 你更傾向於創造性工作還是分析性工作？5) 什麼樣的成就感最能激勵你？根據這些問題的答案，你可以發現自己的職業傾向。例如，喜歡創造和表達的人可能適合設計、寫作、行銷等領域；喜歡分析和解決問題的人可能適合工程、數據分析、研究等領域。"
                        )
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "❌ 載入發現流數據失敗", e)
                _discoveryFeed.value = emptyList()
            }
        }
    }
    
    /**
     * 獲取今天的日期鍵（格式：yyyy-MM-dd）
     */
    private fun getTodayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
    
    /**
     * 手動刷新發現流（強制重新生成）
     */
    fun refreshDiscoveryFeed() {
        viewModelScope.launch {
            try {
                android.util.Log.d("HomeViewModel", "🔄 手動刷新發現流...")
                val database = DiscoveryFeedDatabase.getDatabase(context)
                val dao = database.discoveryFeedDao()
                val dateKey = getTodayDateKey()
                
                // 生成新內容
                val generator = DiscoveryContentGenerator(context)
                val result = generator.generateDiscoveryContent()
                
                result.onSuccess { cards ->
                    // 保存到本地數據庫
                    val entities = cards.map { it.toEntity(dateKey) }
                    dao.saveDiscoveryFeedForDate(dateKey, entities)
                    
                    _discoveryFeed.value = cards
                    android.util.Log.d("HomeViewModel", "✅ 手動刷新成功: ${cards.size} 條")
                }.onFailure { error ->
                    android.util.Log.e("HomeViewModel", "❌ 手動刷新失敗", error)
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "❌ 手動刷新失敗", e)
            }
        }
    }
    
}

/**
 * 首頁 UI 狀態
 * 根據用戶模式動態切換顯示內容
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentMode: UserMode = UserMode.EXPLORE, // 當前用戶模式
    val showDashboard: Boolean = false, // 是否顯示儀表板（SPRINT 模式）
    val showDiscoveryFeed: Boolean = true // 是否顯示探索流（EXPLORE 模式）
)

/**
 * 🆕 大學新聞數據
 */
data class UniversityNewsData(
    val title: String,
    val summary: String,
    val category: String,
    val time: String,
    val url: String
)

/**
 * 🆕 衝刺模式：儀表板數據
 */
data class DashboardData(
    val goalCompletionRate: Float, // 目標達成率（0-1）
    val pendingTasks: List<String>, // 待辦事項
    val interviewCountdown: Int, // 面試倒數（天）
    val recentAchievements: List<String> // 最近成就
)

/**
 * 🆕 探索模式：發現流卡片
 */
data class InspirationCard(
    val type: InspirationType,
    val title: String,
    val content: String,
    val actionText: String,
    val imageUrl: String? = null,
    val detailUrl: String? = null,        // 详情页面 URL 或来源网站
    val detailContent: String? = null     // 详细内容（如果 detailUrl 为空，则显示此内容）
)

/**
 * 🆕 發現流卡片類型
 */
enum class InspirationType {
    CAREER_FACT,      // 職業冷知識
    SUCCESS_STORY,    // 成功轉行故事
    INTEREST_QUIZ,    // 興趣探測
    CAREER_EXPLORE    // 職業探索
}
