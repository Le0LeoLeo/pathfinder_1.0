package com.resumebuilder.ai.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resumebuilder.ai.data.local.AppDatabase
import com.resumebuilder.ai.data.local.entity.ChatMessageEntity
import com.resumebuilder.ai.data.repository.ResumeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * AI聊天ViewModel
 */
class ChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getInstance(application)
    private val repository = ResumeRepository(
        context = application,
        resumeDao = database.resumeDao(),
        chatMessageDao = database.chatMessageDao()
    )
    
    private val _messages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val messages: StateFlow<List<ChatMessageEntity>> = _messages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private var currentResumeId: Long? = null
    
    /**
     * 加载聊天历史
     */
    fun loadChatHistory(resumeId: Long) {
        currentResumeId = resumeId
        viewModelScope.launch {
            repository.getChatMessages(resumeId).collect { messages ->
                _messages.value = messages
            }
        }
    }
    
    /**
     * 发送消息
     */
    fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                repository.chatWithAI(
                    message = message,
                    resumeId = currentResumeId,
                    conversationHistory = _messages.value
                ).onSuccess { reply ->
                    // 消息已经在repository中保存
                    _isLoading.value = false
                }.onFailure { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message
                _isLoading.value = false
            }
        }
    }
    
    /**
     * 清除错误
     */
    fun clearError() {
        _error.value = null
    }
}

