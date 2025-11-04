package com.youthcareerguide.feature.university

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.service.UniversityRankingRefreshService
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 大學列表 ViewModel
 * 管理大學列表的載入、搜索和排序
 */
class UniversityListViewModel(
    private val firebaseRepository: FirebaseUniversityRepository,
    private val context: Context? = null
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
    
    // Repository
    private val repository = UniversityRepository(firebaseRepository)
    
    // 🆕 排名刷新服務（延遲初始化）
    private var rankingRefreshService: UniversityRankingRefreshService? = null
    
    init {
        // 初始化排名刷新服務
        context?.let {
            rankingRefreshService = UniversityRankingRefreshService(
                context = it,
                firestore = FirebaseFirestore.getInstance()
            )
        }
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
        
        viewModelScope.launch {
            try {
                // 根據參數決定是否顯示載入指示器
                if (showLoading && (query.isNotEmpty() || forceRefresh)) {
                    _isLoading.value = true
                }
                _errorMessage.value = null
                
                val searchQuery = if (query.trim().isEmpty()) "" else query
                Log.d(TAG, "   🌐 開始查詢: '$searchQuery', 排序: $sortOption")
                val result = repository.search(searchQuery, sortOption)
                
                result.fold(
                    onSuccess = { universities ->
                        Log.d(TAG, "   ✅ Repository 返回 ${universities.size} 所大學")
                        _universities.value = universities
                        hasLoadedData = true
                        Log.d(TAG, "   📊 已更新 StateFlow: _universities.size = ${_universities.value.size}")
                    },
                    onFailure = { error ->
                        _errorMessage.value = error.message
                        Log.e(TAG, "   ❌ 載入失敗: ${error.message}", error)
                    }
                )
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
     * 🆕 刷新當前列表中所有大學的排名（AI 一次性獲取所有排名系統：QS、THE、ARWU）
     */
    fun refreshRankingsBatch() {
        Log.d(TAG, "🔵🔵🔵 refreshRankingsBatch() 被調用")
        Log.d(TAG, "   rankingRefreshService = $rankingRefreshService")
        Log.d(TAG, "   context = $context")
        Log.e(TAG, "🔴🔴🔴 CRITICAL DEBUG: refreshRankingsBatch() 已被調用！")
        
        if (rankingRefreshService == null) {
            val errorMsg = "⚠️ 排名刷新服務未初始化（需要 Context）"
            Log.e(TAG, "🔴 CRITICAL ERROR: $errorMsg")
            Log.e(TAG, "   context = $context")
            Log.e(TAG, "   rankingRefreshService = $rankingRefreshService")
            _refreshResultMessage.value = errorMsg
            _isRefreshingRankings.value = false
            return
        }
        
        val currentUniversities = _universities.value
        Log.d(TAG, "   universities.size = ${currentUniversities.size}")
        
        if (currentUniversities.isEmpty()) {
            val errorMsg = "⚠️ 當前沒有大學，無法刷新排名"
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
            return UniversityListViewModel(firebaseRepo, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

