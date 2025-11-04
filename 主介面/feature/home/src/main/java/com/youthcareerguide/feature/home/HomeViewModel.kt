package com.youthcareerguide.feature.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.feature.home.service.UniversityRecommendationService
// import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
// import javax.inject.Inject

/**
 * 首頁 ViewModel
 * 管理首頁的業務邏輯和狀態
 */
// @HiltViewModel
class HomeViewModel(
    private val userRepository: UserRepository,
    private val context: Context? = null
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
    
    init {
        loadUserData()
        loadUniversityNews()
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
                // 需要 Context，從構造函數獲取
                if (context == null) {
                    android.util.Log.e("HomeViewModel", "❌ Context 為空，無法載入新聞")
                    _universityNews.value = emptyList()
                    return@launch
                }
                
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
                if (context == null) {
                    android.util.Log.e("HomeViewModel", "❌ Context 為空，無法刷新新聞")
                    return@launch
                }
                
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
                if (context == null) {
                    android.util.Log.e("HomeViewModel", "❌ Context 為空，無法載入推薦")
                    return@launch
                }
                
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
    
}

/**
 * 首頁 UI 狀態
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null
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
