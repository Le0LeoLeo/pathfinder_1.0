package com.youthcareerguide.app.ui.ai_assistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * AI 助手 ViewModel
 * 管理 AI 助手的業務邏輯和狀態
 */
class AiAssistantViewModel : ViewModel() {
    
    // UI 狀態
    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()
    
    init {
        loadAiServices()
    }
    
    /**
     * 載入 AI 服務
     */
    private fun loadAiServices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // 模擬載入過程
                kotlinx.coroutines.delay(500)
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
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
        loadAiServices()
    }
    
    /**
     * 清除錯誤訊息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

/**
 * AI 助手 UI 狀態
 */
data class AiAssistantUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)
