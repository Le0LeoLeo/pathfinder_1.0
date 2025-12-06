package com.youthcareerguide.feature.university

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.dao.UserUniversityRecommendationDao
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.UserUniversityRecommendation
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.service.UniversityRankingRefreshService
import com.youthcareerguide.core.data.service.UserUniversityRecommendationService
import com.youthcareerguide.core.data.session.UserSession
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.common.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 大學列表 ViewModel
 * 管理大學列表的載入、搜索和排序
 */
class UniversityListViewModel(
    private val firebaseRepository: FirebaseUniversityRepository,
    private val context: Context? = null,
    private val userRepository: UserRepository,
    private val recommendationDao: UserUniversityRecommendationDao
) : ViewModel() {
    
    companion object {
        private const val TAG = "UniversityListViewModel"
    }
    
    // 大學列表
    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities.asStateFlow()
    
    // 載入狀態
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // 錯誤訊息
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // 🆕 排名刷新狀態
    private val _isRefreshingRankings = MutableStateFlow(false)
    val isRefreshingRankings: StateFlow<Boolean> = _isRefreshingRankings.asStateFlow()
    
    // 🆕 排名刷新進度
    // 🆕 改為 Triple<當前進度, 總數, 狀態文字>
    private val _refreshProgress = MutableStateFlow<Triple<Int, Int, String>?>(null) // (current, total, status)
    val refreshProgress: StateFlow<Triple<Int, Int, String>?> = _refreshProgress.asStateFlow()
    
    // 🆕 排名刷新結果訊息
    private val _refreshResultMessage = MutableStateFlow<String?>(null)
    val refreshResultMessage: StateFlow<String?> = _refreshResultMessage.asStateFlow()
    
    // AI 推薦排序狀態
    private val _aiRecommendationState = MutableStateFlow<AiRecommendationState>(AiRecommendationState.Idle)
    val aiRecommendationState: StateFlow<AiRecommendationState> = _aiRecommendationState.asStateFlow()
    
    // Repository
    private val repository: UniversityRepository by lazy {
        UniversityRepository(
            firebaseRepo = firebaseRepository,
            context = context ?: throw IllegalStateException("Context is required for UniversityRepository"),
            userRepository = userRepository
        )
    }
    
    // 🆕 排名刷新服務（延遲初始化）
    private var rankingRefreshService: UniversityRankingRefreshService? = null
    
    // 文心 Flash 推薦服務
    private val recommendationService: UserUniversityRecommendationService by lazy {
        UserUniversityRecommendationService(
            context = context ?: throw IllegalStateException("Context is required for AI recommendations"),
            userRepository = userRepository,
            universityRepository = repository,
            recommendationDao = recommendationDao
        )
    }
    
    private var latestRecommendations: List<UserUniversityRecommendation> = emptyList()
    private var lastLoadedUniversities: List<University> = emptyList()
    
    init {
        // 初始化排名刷新服務
        context?.let {
            rankingRefreshService = UniversityRankingRefreshService(
                context = it,
                firestore = FirebaseFirestore.getInstance()
            )
        }
        preloadCachedRecommendations()
    }
    
    // 當前搜索查詢（公開以便 UI 層檢查）
    var currentQuery = ""
        private set
    
    // 當前排序選項（公開以便 UI 層檢查）
    var currentSortOption = SortOption.QS_RANKING_ASC  // 默认使用QS排名升序
        private set
    
    // 標記是否已經載入過資料（避免重複載入）
    private var hasLoadedData = false
    
    init {
        Log.d(TAG, "========================================")
        Log.d(TAG, "🎬 UniversityListViewModel 初始化")
        Log.d(TAG, "========================================")
        // 初始載入（使用快取，不顯示載入指示器）
        loadUniversities(showLoading = false)
    }
    
    /**
     * 載入大學列表
     * @param showLoading 是否顯示載入指示器（init 時不顯示，避免閃爍）
     */
    fun loadUniversities(
        query: String = currentQuery,
        sortOption: SortOption = currentSortOption,
        forceRefresh: Boolean = false,
        showLoading: Boolean = true
    ) {
        Log.d(TAG, "🔍 loadUniversities() 被呼叫")
        Log.d(TAG, "   query: '$query', currentQuery: '$currentQuery'")
        Log.d(TAG, "   sortOption: $sortOption, currentSortOption: $currentSortOption")
        Log.d(TAG, "   forceRefresh: $forceRefresh, showLoading: $showLoading")
        Log.d(TAG, "   hasLoadedData: $hasLoadedData, _universities.size: ${_universities.value.size}")
        
        // 如果已經有資料且查詢和排序都沒變，且不是強制刷新，直接返回（避免重複載入）
        if (hasLoadedData && !forceRefresh && query == currentQuery && sortOption == currentSortOption && _universities.value.isNotEmpty()) {
            Log.d(TAG, "   ⏭️ 跳過載入（已有資料且查詢排序未變）")
            return
        }
        
        currentQuery = query
        currentSortOption = sortOption
        
        val effectiveSortOption = when (sortOption) {
            SortOption.AI_RECOMMENDED -> SortOption.QS_RANKING_ASC
            SortOption.RECOMMENDATION_SCORE_ASC, SortOption.RECOMMENDATION_SCORE_DESC -> SortOption.QS_RANKING_ASC
            else -> sortOption
        }
        
        viewModelScope.launch {
            try {
                // 根據參數決定是否顯示載入指示器
                if (showLoading && (query.isNotEmpty() || forceRefresh)) {
                    _isLoading.value = true
                }
                _errorMessage.value = null
                
                val searchQuery = if (query.trim().isEmpty()) "" else query
                Log.d(TAG, "   🌐 開始查詢: '$searchQuery', 排序: $sortOption")
                val result = repository.search(searchQuery, effectiveSortOption)
                
                when (result) {
                    is Result.Success -> {
                        val universities = result.data
                        Log.d(TAG, "   ✅ Repository 返回 ${universities.size} 所大學")
                        commitUniversityList(universities)
                        hasLoadedData = true
                        Log.d(TAG, "   📊 已更新 StateFlow: _universities.size = ${_universities.value.size}")
                        
                        if (currentSortOption == SortOption.AI_RECOMMENDED && latestRecommendations.isEmpty()) {
                            _aiRecommendationState.value = AiRecommendationState.Error("尚未生成AI推薦，請點擊 Flash 按鈕")
                        }
                    }
                    is Result.Error -> {
                        val error = result.exception
                        _errorMessage.value = error.message
                        Log.e(TAG, "   ❌ 載入失敗: ${error.message}", error)
                    }
                    is Result.Loading -> {
                        Log.d(TAG, "   ⏳ 載入中...")
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                Log.e(TAG, "   ❌ 載入異常: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * 搜索大學
     */
    fun searchUniversities(query: String) {
        loadUniversities(query = query, forceRefresh = false, showLoading = true)
    }
    
    /**
     * 更改排序選項
     */
    fun changeSortOption(sortOption: SortOption) {
        loadUniversities(sortOption = sortOption, forceRefresh = false, showLoading = true)
    }
    
    /**
     * 刷新列表
     */
    fun refresh() {
        hasLoadedData = false  // 重置標記，強制重新載入
        loadUniversities(forceRefresh = true, showLoading = true)
    }
    
    /**
     * 觸發文心 Flash AI 推薦排序
     */
    fun triggerFlashRecommendation(forceRefresh: Boolean = false) {
        val userId = UserSession.getCurrentUserId()
        if (userId == null) {
            _aiRecommendationState.value = AiRecommendationState.Error("請先登入以使用AI推薦排序")
            return
        }
        
        if (_aiRecommendationState.value is AiRecommendationState.Loading) {
            Log.d(TAG, "⚠️ AI 推薦已在計算中，忽略重複請求")
            return
        }
        
        _aiRecommendationState.value = AiRecommendationState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var cached = recommendationDao.getRecommendationsOnce(userId)
                val needGeneration = forceRefresh || cached.isEmpty()
                
                if (needGeneration) {
                    Log.d(TAG, "🤖 開始請求文心 Flash 推薦（forceRefresh=$forceRefresh）")
                    val result = recommendationService.generateAndSaveRecommendations(
                        userId = userId,
                        forceRefresh = forceRefresh || cached.isNotEmpty()
                    )
                    if (result.isFailure) {
                        throw result.exceptionOrNull() ?: Exception("AI推薦失敗")
                    }
                    cached = recommendationDao.getRecommendationsOnce(userId)
                }
                
                latestRecommendations = cached
                
                // 在主线程更新状态，确保UI能正确观察到
                withContext(Dispatchers.Main) {
                    if (latestRecommendations.isEmpty()) {
                        _aiRecommendationState.value = AiRecommendationState.Error("AI推薦生成失敗，請稍後再試")
                    } else {
                        _aiRecommendationState.value = AiRecommendationState.Success(
                            count = latestRecommendations.size,
                            refreshedAt = System.currentTimeMillis()
                        )
                        // 重新应用排序（支持AI推荐和推荐值排序）
                        reapplyAiOrdering()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ 文心Flash推薦失敗: ${e.message}", e)
                // 在主线程更新错误状态
                withContext(Dispatchers.Main) {
                    _aiRecommendationState.value = AiRecommendationState.Error(e.message ?: "AI推薦失敗")
                }
            }
        }
    }
    
    /**
     * 預先載入使用者已保存的 AI 推薦
     */
    private fun preloadCachedRecommendations() {
        val userId = UserSession.getCurrentUserId() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                latestRecommendations = recommendationDao.getRecommendationsOnce(userId)
                Log.d(TAG, "🗂️ 已載入AI推薦快取：${latestRecommendations.size} 筆")
            } catch (e: Exception) {
                Log.w(TAG, "⚠️ 載入AI推薦快取失敗: ${e.message}")
            }
        }
    }
    
    private fun commitUniversityList(rawList: List<University>) {
        lastLoadedUniversities = rawList
        when (currentSortOption) {
            SortOption.AI_RECOMMENDED -> {
                if (latestRecommendations.isNotEmpty()) {
                    _universities.value = reorderUniversitiesWithRecommendations(rawList, latestRecommendations)
                } else {
                    _universities.value = rawList
                }
            }
            SortOption.RECOMMENDATION_SCORE_ASC, SortOption.RECOMMENDATION_SCORE_DESC -> {
                _universities.value = sortByRecommendationScore(rawList, currentSortOption == SortOption.RECOMMENDATION_SCORE_DESC)
            }
            else -> {
                _universities.value = rawList
            }
        }
    }
    
    /**
     * 根據推薦值排序大學列表（分批排序優化）
     */
    private fun sortByRecommendationScore(
        universities: List<University>,
        descending: Boolean
    ): List<University> {
        if (latestRecommendations.isEmpty()) {
            return universities
        }
        
        if (universities.isEmpty()) {
            return universities
        }
        
        // 創建推薦值映射（支持小數分數）
        val scoreMap = mutableMapOf<String, Double>()
        latestRecommendations.forEach { rec ->
            rec.universityFirebaseId?.let { scoreMap[it] = rec.matchScore }
            scoreMap[rec.universityName.lowercase()] = rec.matchScore
        }
        
        // 獲取推薦值的輔助函數（支持小數分數）
        fun getScore(uni: University): Double {
            return scoreMap[uni.firebaseId] 
                ?: scoreMap[uni.name.lowercase()] 
                ?: if (descending) 0.0 else Double.MAX_VALUE
        }
        
        // 對於小列表（<250所），直接排序；大列表使用分批排序
        val batchSize = 250
        if (universities.size <= batchSize) {
            // 小列表直接排序
            return if (descending) {
                universities.sortedByDescending { getScore(it) }
            } else {
                universities.sortedBy { getScore(it) }
            }
        }
        
        // 大列表：分批排序
        val batches = universities.chunked(batchSize)
        
        // 對每批進行排序
        val sortedBatches = batches.map { batch ->
            if (descending) {
                batch.sortedByDescending { getScore(it) }
            } else {
                batch.sortedBy { getScore(it) }
            }
        }
        
        // 合併已排序的批次（歸併排序）
        return mergeSortedBatches(sortedBatches, descending) { getScore(it) }
    }
    
    /**
     * 合併多個已排序的批次（支持小數分數）
     */
    private fun <T> mergeSortedBatches(
        sortedBatches: List<List<T>>,
        descending: Boolean,
        getValue: (T) -> Double
    ): List<T> {
        if (sortedBatches.isEmpty()) return emptyList()
        if (sortedBatches.size == 1) return sortedBatches[0]
        
        // 使用優先級隊列（最小堆/最大堆）進行歸併
        val result = mutableListOf<T>()
        val indices = IntArray(sortedBatches.size) // 每個批次的當前索引
        
        while (true) {
            var bestIndex = -1
            var bestValue: Double? = null
            
            // 找到所有批次中當前元素的最佳值
            for (i in sortedBatches.indices) {
                if (indices[i] < sortedBatches[i].size) {
                    val value = getValue(sortedBatches[i][indices[i]])
                    if (bestValue == null || 
                        (descending && value > bestValue) || 
                        (!descending && value < bestValue)) {
                        bestValue = value
                        bestIndex = i
                    }
                }
            }
            
            // 如果沒有更多元素，結束
            if (bestIndex == -1) break
            
            // 添加最佳元素到結果
            result.add(sortedBatches[bestIndex][indices[bestIndex]])
            indices[bestIndex]++
        }
        
        return result
    }
    
    private fun reorderUniversitiesWithRecommendations(
        universities: List<University>,
        recommendations: List<UserUniversityRecommendation>
    ): List<University> {
        if (recommendations.isEmpty()) return universities
        val firebaseRank = mutableMapOf<String, Int>()
        val nameRank = mutableMapOf<String, Int>()
        recommendations.forEachIndexed { index, rec ->
            rec.universityFirebaseId?.let { firebaseRank[it] = index }
            nameRank[rec.universityName.lowercase()] = index
        }
        val offset = recommendations.size
        return universities.sortedBy { uni ->
            firebaseRank[uni.firebaseId] ?: nameRank[uni.name.lowercase()] ?: (offset + (uni.qsRanking ?: Int.MAX_VALUE))
        }
    }
    
    private fun reapplyAiOrdering() {
        if (latestRecommendations.isEmpty()) return
        if (lastLoadedUniversities.isEmpty()) return
        
        when (currentSortOption) {
            SortOption.AI_RECOMMENDED -> {
                _universities.value = reorderUniversitiesWithRecommendations(lastLoadedUniversities, latestRecommendations)
            }
            SortOption.RECOMMENDATION_SCORE_ASC, SortOption.RECOMMENDATION_SCORE_DESC -> {
                _universities.value = sortByRecommendationScore(
                    lastLoadedUniversities,
                    currentSortOption == SortOption.RECOMMENDATION_SCORE_DESC
                )
            }
            else -> {
                // 其他排序方式不需要重新应用
            }
        }
    }
    
    /**
     * 獲取大學的推薦值（用於顯示，支持小數分數）
     */
    fun getRecommendationScore(university: University): Double? {
        return latestRecommendations.find { rec ->
            rec.universityFirebaseId == university.firebaseId ||
            rec.universityName.equals(university.name, ignoreCase = true)
        }?.matchScore
    }
    
    /**
     * 🆕 刷新當前列表中所有大學的排名（AI 一次性獲取所有排名系統：QS、THE、ARWU）
     */
    fun refreshRankingsBatch() {
        Log.d(TAG, "🔵🔵🔵 refreshRankingsBatch() 被調用")
        Log.d(TAG, "   rankingRefreshService = $rankingRefreshService")
        Log.d(TAG, "   context = $context")
        Log.e(TAG, "🔴🔴🔴 CRITICAL DEBUG: refreshRankingsBatch() 已被調用！")
        
        // 檢查服務是否已初始化
        if (rankingRefreshService == null) {
            val errorMsg = "⚠️ 排名刷新服務未初始化\n請確保應用已正確配置"
            Log.e(TAG, "🔴 CRITICAL ERROR: $errorMsg")
            Log.e(TAG, "   context = $context")
            Log.e(TAG, "   rankingRefreshService = $rankingRefreshService")
            
            // 嘗試重新初始化服務
            context?.let {
                try {
                    Log.d(TAG, "   嘗試重新初始化 rankingRefreshService...")
                    rankingRefreshService = UniversityRankingRefreshService(
                        context = it,
                        firestore = FirebaseFirestore.getInstance()
                    )
                    Log.d(TAG, "   ✅ 重新初始化成功")
                } catch (e: Exception) {
                    Log.e(TAG, "   ❌ 重新初始化失敗: ${e.message}", e)
                    _refreshResultMessage.value = errorMsg
                    _isRefreshingRankings.value = false
                    return
                }
            } ?: run {
                _refreshResultMessage.value = errorMsg
                _isRefreshingRankings.value = false
                return
            }
        }
        
        val currentUniversities = _universities.value
        Log.d(TAG, "   universities.size = ${currentUniversities.size}")
        
        if (currentUniversities.isEmpty()) {
            val errorMsg = "⚠️ 當前沒有大學，無法刷新排名\n請先加載大學列表"
            Log.w(TAG, errorMsg)
            _refreshResultMessage.value = errorMsg
            _isRefreshingRankings.value = false
            return
        }
        
        viewModelScope.launch {
            try {
                Log.e(TAG, "🔴🔴🔴 LAUNCHING COROUTINE: 開始執行刷新邏輯")
                _isRefreshingRankings.value = true
                _refreshProgress.value = null
                _refreshResultMessage.value = null
                
                Log.d(TAG, "========================================")
                Log.d(TAG, "🚀 開始批量刷新排名（AI 一次性獲取所有排名系統）")
                Log.d(TAG, "   大學數量: ${currentUniversities.size}")
                Log.d(TAG, "========================================")
                
                // 獲取大學名稱列表
                val universityNames = currentUniversities.map { it.name }
                Log.e(TAG, "🔴 調用 Service: universityNames.size = ${universityNames.size}")
                
                // 🆕 使用批量模式刷新排名（AI 一次性獲取所有排名系統：QS、THE、ARWU）
                val results = rankingRefreshService!!.refreshUniversityRankingsBatch(
                    universityNames = universityNames,
                    onProgress = { current, total, status ->
                        Log.e(TAG, "🔴📊 進度回調: $current/$total - $status")
                        _refreshProgress.value = Triple(current, total, status)
                    }
                )
                
                Log.e(TAG, "🔴 Service 調用完成，results.size = ${results.size}")
                
                // 統計結果
                val successCount = results.count { it.success }
                val failCount = results.count { !it.success }
                
                // 檢查是否有失敗的項目，並提供詳細信息
                val failedUniversities = results.filter { !it.success }
                val message = if (failedUniversities.isEmpty()) {
                    "✅ 排名刷新完成：成功 $successCount 所"
                } else {
                    val failedNames = failedUniversities.take(3).joinToString("、") { it.universityName }
                    val moreText = if (failCount > 3) "等" else ""
                    "❌ 排名刷新完成：成功 $successCount 所，失敗 $failCount 所\n失敗：$failedNames$moreText"
                }
                _refreshResultMessage.value = message
                
                Log.d(TAG, "========================================")
                Log.d(TAG, "✅ $message")
                Log.d(TAG, "========================================")
                
                // 刷新完成後，重新載入列表以顯示更新的排名
                if (successCount > 0) {
                    hasLoadedData = false
                    loadUniversities(forceRefresh = true, showLoading = false)
                }
                
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("API Key", ignoreCase = true) == true -> 
                        "❌ API Key 未配置\n請聯繫開發者配置百度千帆 API Key"
                    e.message?.contains("network", ignoreCase = true) == true || 
                    e.message?.contains("timeout", ignoreCase = true) == true -> 
                        "❌ 網絡連接失敗\n請檢查網絡連接後重試"
                    else -> "❌ 排名刷新失敗：${e.message ?: "未知錯誤"}"
                }
                _refreshResultMessage.value = errorMsg
                Log.e(TAG, "❌ $errorMsg", e)
                e.printStackTrace()
            } finally {
                _isRefreshingRankings.value = false
                _refreshProgress.value = null
            }
        }
    }
    
    /**
     * 🔄 刷新當前列表中所有大學的排名（逐個模式）
     * 保留此方法以向後兼容
     */
    @Deprecated("建議使用 refreshRankingsBatch() 以獲得更快的速度")
    fun refreshRankings() {
        if (rankingRefreshService == null) {
            Log.w(TAG, "⚠️ RankingRefreshService 未初始化（需要 Context）")
            _refreshResultMessage.value = "排名刷新服務未初始化"
            return
        }
        
        val currentUniversities = _universities.value
        if (currentUniversities.isEmpty()) {
            Log.w(TAG, "⚠️ 當前沒有大學，無法刷新排名")
            _refreshResultMessage.value = "沒有大學可刷新"
            return
        }
        
        viewModelScope.launch {
            try {
                _isRefreshingRankings.value = true
                _refreshProgress.value = null
                _refreshResultMessage.value = null
                
                Log.d(TAG, "========================================")
                Log.d(TAG, "🔄 開始刷新排名（逐個模式）：${currentUniversities.size} 所大學")
                Log.d(TAG, "========================================")
                
                // 獲取大學名稱列表
                val universityNames = currentUniversities.map { it.name }
                
                // 批量刷新排名（逐個模式）
                val results = rankingRefreshService!!.refreshUniversityRankings(
                    universityNames = universityNames,
                    onProgress = { current, total, currentUniversity ->
                        Log.d(TAG, "📊 刷新進度: $current/$total - $currentUniversity")
                        _refreshProgress.value = Triple(current, total, currentUniversity)
                    }
                )
                
                // 統計結果
                val successCount = results.count { it.success }
                val failCount = results.count { !it.success }
                
                val message = "排名刷新完成：成功 $successCount 所，失敗 $failCount 所"
                _refreshResultMessage.value = message
                
                Log.d(TAG, "========================================")
                Log.d(TAG, "✅ $message")
                Log.d(TAG, "========================================")
                
                // 刷新完成後，重新載入列表以顯示更新的排名
                hasLoadedData = false
                loadUniversities(forceRefresh = true, showLoading = false)
                
            } catch (e: Exception) {
                val errorMsg = "排名刷新失敗：${e.message}"
                _refreshResultMessage.value = errorMsg
                Log.e(TAG, "❌ $errorMsg", e)
            } finally {
                _isRefreshingRankings.value = false
                _refreshProgress.value = null
            }
        }
    }
    
    /**
     * 🆕 清除刷新結果訊息
     */
    fun clearRefreshResultMessage() {
        _refreshResultMessage.value = null
    }
}

/**
 * 🆕 ViewModel Factory
 * 用于创建带参数的 UniversityListViewModel
 */
class UniversityListViewModelFactory(
    private val firebaseRepo: FirebaseUniversityRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UniversityListViewModel::class.java)) {
            val appContext = context.applicationContext
            val database = AppDatabase.getDatabase(appContext)
            val userRepository = UserRepositoryImpl(database.userDao())
            val recommendationDao = database.userUniversityRecommendationDao()
            return UniversityListViewModel(
                firebaseRepository = firebaseRepo,
                context = appContext,
                userRepository = userRepository,
                recommendationDao = recommendationDao
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

sealed class AiRecommendationState {
    object Idle : AiRecommendationState()
    object Loading : AiRecommendationState()
    data class Success(val count: Int, val refreshedAt: Long) : AiRecommendationState()
    data class Error(val message: String) : AiRecommendationState()
}

