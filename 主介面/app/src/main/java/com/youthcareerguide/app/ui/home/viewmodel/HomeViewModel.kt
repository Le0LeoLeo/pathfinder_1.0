package com.youthcareerguide.app.ui.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 首頁 ViewModel
 * 管理首頁的業務邏輯和狀態
 */
class HomeViewModel(
    private val userRepository: UserRepository,
    private val context: android.content.Context
) : ViewModel() {
    
    // UI 狀態
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    // 用戶資料
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()
    
    init {
        loadUserData()
    }
    
    /**
     * 載入用戶資料
     */
    private fun loadUserData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // 首先嘗試從UserProfileManager獲取資料
                val userProfileManager = UserProfileManager(context)
                val userProfile = userProfileManager.getUserProfile()
                
                if (userProfile != null) {
                    // 從UserProfile創建User對象
                    _user.value = User(
                        id = userProfile.userId,
                        name = userProfile.name,
                        age = 20, // 默認年齡
                        grade = 12, // 默認年級
                        interests = userProfile.interests.ifBlank { userProfile.city },
                        dreamUniversity = userProfile.dreamUniversity.ifBlank { userProfile.dreamMajor }
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                } else {
                    // 如果UserProfileManager沒有資料，嘗試從數據庫獲取
                    userRepository.getAllUsers().collect { userResult ->
                        when (userResult) {
                            is Result.Success -> {
                                val users = userResult.data
                                if (users.isNotEmpty()) {
                                    // 使用第一個用戶（通常是當前登入的用戶）
                                    _user.value = users.first()
                                    _uiState.value = _uiState.value.copy(
                                        isLoading = false,
                                        error = null
                                    )
                                } else {
                                    // 沒有用戶數據，設置為默認用戶
                                    _user.value = User(
                                        id = "default",
                                        name = "用戶",
                                        age = 18,
                                        grade = 12,
                                        interests = "程式設計、音樂",
                                        dreamUniversity = "國立台灣大學"
                                    )
                                    _uiState.value = _uiState.value.copy(
                                        isLoading = false,
                                        error = null
                                    )
                                }
                            }
                            is Result.Error -> {
                                // 發生錯誤，設置為默認用戶
                                _user.value = User(
                                    id = "default",
                                    name = "用戶",
                                    age = 18,
                                    grade = 12,
                                    interests = "程式設計、音樂",
                                    dreamUniversity = "國立台灣大學"
                                )
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    error = userResult.exception.message
                                )
                            }
                            is Result.Loading -> {
                                // 載入中，保持當前狀態
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // 發生異常，設置為默認用戶
                _user.value = User(
                    id = "default",
                    name = "用戶",
                    age = 18,
                    grade = 12,
                    interests = "程式設計、音樂",
                    dreamUniversity = "國立台灣大學"
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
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
}

/**
 * 首頁 UI 狀態
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)
