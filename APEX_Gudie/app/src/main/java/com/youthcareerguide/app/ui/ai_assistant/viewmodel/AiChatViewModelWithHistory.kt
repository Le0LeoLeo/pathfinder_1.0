package com.youthcareerguide.app.ui.ai_assistant.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.BuildConfig
import com.youthcareerguide.app.ai.chatbot.network.QianfanApiService
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager
import com.youthcareerguide.app.ai.chatbot.service.ChatHistoryContextBuilder
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase as AiAppDatabase
import com.youthcareerguide.app.ai.chatbot.data.UserContext
import com.youthcareerguide.app.ai.chatbot.data.MBTIScores
import com.youthcareerguide.app.ai.chatbot.data.model.AssistantType
import com.youthcareerguide.app.ai.chatbot.utils.AIPromptProvider
import com.youthcareerguide.app.ui.ai_assistant.data.ChatMessage
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.*
import com.youthcareerguide.core.data.repository.ChatRepository
import com.youthcareerguide.core.data.session.UserModeManagerObject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date

/**
 * 💬 AI 聊天 ViewModel（帶歷史記錄支援）
 * 
 * 整合 IntelligentQAService 提供智能對話
 * 支援多會話記憶模式 (Multi-Session Memory)
 * 自動保存和加載對話歷史
 * 
 * 🎭 支援人設隔離 (Persona Isolation) - 四種不同的 AI 人設
 */
class AiChatViewModelWithHistory(application: Application) : AndroidViewModel(application) {
    
    companion object {
        private const val TAG = "AiChatViewModelHistory"
        
        private fun log(message: String) {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, message)
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 📊 UI 狀態
    // ═══════════════════════════════════════════════════════════════
    
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    // 💬 會話管理狀態
    private val _sessions = MutableStateFlow<List<ChatSessionEntity>>(emptyList())
    val sessions: StateFlow<List<ChatSessionEntity>> = _sessions.asStateFlow()
    
    private val _currentSessionId = MutableStateFlow<String?>(null)
    val currentSessionId: StateFlow<String?> = _currentSessionId.asStateFlow()
    
    // ═══════════════════════════════════════════════════════════════
    // 🔧 服務和資料庫
    // ═══════════════════════════════════════════════════════════════
    
    private val context: Context = application.applicationContext
    
    // AI 服務
    private val apiService = QianfanApiService.getInstance(context)
    private val aiDatabase = AiAppDatabase.getDatabase(application)
    private val localQAManager = LocalQAManager(aiDatabase.localQADao())
    private val intelligentQAService = IntelligentQAService(context, apiService, localQAManager)
    
    // 💬 聊天記錄資料庫
    private val coreDatabase = AppDatabase.getDatabase(context)
    private val chatRepository = ChatRepository(
        coreDatabase.chatSessionDao(),
        coreDatabase.chatMessageDao()
    )
    
    // 用戶數據
    private val userId = "default_user"
    private var userContext: UserContext? = null
    private var isContextLoading = false
    
    // 🎭 當前助手類型
    private var assistantType: AssistantType = AssistantType.EDUCATION
    
    // ═══════════════════════════════════════════════════════════════
    // 🚀 初始化
    // ═══════════════════════════════════════════════════════════════
    
    init {
        loadUserContext()
        loadSessions()
    }
    
    /**
     * 🎭 設置助手類型
     */
    fun setAssistantType(type: AssistantType) {
        assistantType = type
        intelligentQAService.setAssistantType(type)
        log("🎭 助手類型已設置為: ${type.name}")
        
        // 重新加載該類型的會話
        loadSessions()
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 📂 會話管理
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 加載會話列表
     */
    private fun loadSessions() {
        viewModelScope.launch {
            try {
                val assistantTypeDb = AssistantTypeDb.fromChatType(
                    when (assistantType) {
                        AssistantType.EDUCATION -> "university"
                        AssistantType.INTERVIEW -> "interview"
                        AssistantType.CAREER -> "career_planning"
                        AssistantType.PSYCHOLOGY -> "career"
                    }
                )
                
                chatRepository.getSessionsByTypeFlow(assistantTypeDb).collect { sessionList ->
                    _sessions.value = sessionList
                    log("📂 加載 ${sessionList.size} 個會話")
                }
            } catch (e: Exception) {
                Log.e(TAG, "加載會話列表失敗", e)
            }
        }
    }
    
    /**
     * 創建新會話
     */
    fun createNewSession() {
        viewModelScope.launch {
            try {
                val assistantTypeDb = AssistantTypeDb.fromChatType(
                    when (assistantType) {
                        AssistantType.EDUCATION -> "university"
                        AssistantType.INTERVIEW -> "interview"
                        AssistantType.CAREER -> "career_planning"
                        AssistantType.PSYCHOLOGY -> "career"
                    }
                )
                
                val session = chatRepository.createSession(
                    title = "新對話",
                    assistantType = assistantTypeDb
                )
                
                _currentSessionId.value = session.id
                _chatMessages.value = emptyList()
                
                log("✨ 創建新會話: ${session.id}")
                
                // 發送歡迎消息
                sendWelcomeMessage()
                
            } catch (e: Exception) {
                Log.e(TAG, "創建會話失敗", e)
            }
        }
    }
    
    /**
     * 加載指定會話
     */
    fun loadSession(sessionId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val sessionWithMessages = chatRepository.getSessionWithMessages(sessionId)
                if (sessionWithMessages != null) {
                    _currentSessionId.value = sessionId
                    
                    // 將資料庫訊息轉換為 UI 訊息
                    val uiMessages = sessionWithMessages.messages.map { entity ->
                        ChatMessage(
                            id = entity.id,
                            text = entity.content,
                            isFromUser = entity.role == MessageRole.USER,
                            timestamp = Date(entity.timestamp),
                            isError = entity.isError
                        )
                    }
                    _chatMessages.value = uiMessages
                    
                    log("📖 加載會話: $sessionId, ${uiMessages.size} 條訊息")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "加載會話失敗", e)
                _error.value = "加載對話失敗"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * 刪除會話
     */
    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            try {
                chatRepository.deleteSession(sessionId)
                
                // 如果刪除的是當前會話，創建新會話
                if (_currentSessionId.value == sessionId) {
                    createNewSession()
                }
                
                log("🗑️ 刪除會話: $sessionId")
                
            } catch (e: Exception) {
                Log.e(TAG, "刪除會話失敗", e)
            }
        }
    }
    
    /**
     * 清除所有會話
     */
    fun clearAllSessions() {
        viewModelScope.launch {
            try {
                val assistantTypeDb = AssistantTypeDb.fromChatType(
                    when (assistantType) {
                        AssistantType.EDUCATION -> "university"
                        AssistantType.INTERVIEW -> "interview"
                        AssistantType.CAREER -> "career_planning"
                        AssistantType.PSYCHOLOGY -> "career"
                    }
                )
                
                coreDatabase.chatSessionDao().deleteSessionsByType(assistantTypeDb)
                createNewSession()
                
                log("🗑️ 清除所有會話")
                
            } catch (e: Exception) {
                Log.e(TAG, "清除會話失敗", e)
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 💬 訊息發送
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 發送歡迎消息
     */
    fun sendWelcomeMessage() {
        val welcomeText = AIPromptProvider.getWelcomeMessage(context, assistantType)
        
        viewModelScope.launch {
            val sessionId = _currentSessionId.value ?: run {
                // 如果沒有當前會話，先創建一個
                createNewSession()
                return@launch
            }
            
            // 保存到資料庫
            chatRepository.saveMessage(
                sessionId = sessionId,
                content = welcomeText,
                role = MessageRole.ASSISTANT
            )
            
            // 更新 UI
            addMessageToUI(
                ChatMessage(
                    id = System.currentTimeMillis().toString(),
                    text = welcomeText,
                    isFromUser = false,
                    timestamp = Date()
                )
            )
        }
        
        log("🎭 發送 ${assistantType.name} 人設的歡迎消息")
    }
    
    /**
     * 發送用戶訊息
     */
    fun sendMessage(messageText: String) {
        viewModelScope.launch {
            val sessionId = _currentSessionId.value ?: run {
                // 如果沒有當前會話，先創建一個
                val assistantTypeDb = AssistantTypeDb.fromChatType(
                    when (assistantType) {
                        AssistantType.EDUCATION -> "university"
                        AssistantType.INTERVIEW -> "interview"
                        AssistantType.CAREER -> "career_planning"
                        AssistantType.PSYCHOLOGY -> "career"
                    }
                )
                val session = chatRepository.createSession(
                    title = messageText.take(20),
                    assistantType = assistantTypeDb
                )
                _currentSessionId.value = session.id
                session.id
            }
            
            // 保存用戶訊息到資料庫
            chatRepository.saveMessage(
                sessionId = sessionId,
                content = messageText,
                role = MessageRole.USER
            )
            
            // 更新 UI
            addMessageToUI(
                ChatMessage(
                    id = System.currentTimeMillis().toString(),
                    text = messageText,
                    isFromUser = true,
                    timestamp = Date()
                )
            )
            
            // 如果是第一條用戶訊息，更新會話標題
            val currentMessages = _chatMessages.value
            if (currentMessages.count { it.isFromUser } == 1) {
                chatRepository.generateSessionTitle(sessionId, messageText)
            }
            
            // 獲取 AI 回覆
            getAIResponse(messageText, sessionId)
        }
    }
    
    /**
     * 獲取 AI 回覆（帶歷史上下文）
     */
    private fun getAIResponse(userMessage: String, sessionId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                // 📚 獲取歷史訊息用於上下文
                val historyMessages = chatRepository.getHistoryForApi(
                    sessionId = sessionId,
                    limit = ChatHistoryContextBuilder.DEFAULT_MAX_HISTORY
                )
                
                log("📚 ${ChatHistoryContextBuilder.buildContextSummary(historyMessages)}")
                
                // 🎭 獲取系統提示詞（包含用戶模式感知）
                val currentUserMode = UserModeManagerObject.getUserMode(context)
                val systemPrompt = AIPromptProvider.getSystemPromptByType(context, assistantType, currentUserMode)
                log("🎯 當前用戶模式: ${currentUserMode.displayName}, 助手類型: ${assistantType.name}")
                
                // 🚀 調用帶歷史上下文的 API
                val response = apiService.chatCompletionWithHistory(
                    systemPrompt = systemPrompt,
                    currentMessage = userMessage,
                    history = historyMessages,
                    temperature = when (assistantType) {
                        AssistantType.INTERVIEW -> 0.5
                        AssistantType.PSYCHOLOGY -> 0.8
                        else -> 0.7
                    }
                )
                
                val aiResponse = if (response.isSuccessful) {
                    response.body()?.choices?.firstOrNull()?.message?.content ?: ""
                } else {
                    // 回退到 IntelligentQAService
                    log("⚠️ API 調用失敗，使用 IntelligentQAService 回退")
                    intelligentQAService.generateIntelligentResponse(
                        userMessage = userMessage,
                        userId = userId,
                        userContext = userContext
                    )
                }
                
                if (aiResponse.isNotBlank()) {
                    // 保存 AI 回覆到資料庫
                    chatRepository.saveMessage(
                        sessionId = sessionId,
                        content = aiResponse,
                        role = MessageRole.ASSISTANT
                    )
                    
                    // 更新 UI
                    addMessageToUI(
                        ChatMessage(
                            id = System.currentTimeMillis().toString(),
                            text = aiResponse,
                            isFromUser = false,
                            timestamp = Date()
                        )
                    )
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "AI 回覆生成失敗", e)
                val unknownError = context.getString(com.youthcareerguide.app.R.string.ai_unknown_error)
                _error.value = e.message ?: unknownError
                
                // 添加錯誤提示消息
                val errorMessage = context.getString(
                    com.youthcareerguide.app.R.string.ai_error_message,
                    e.message ?: unknownError
                )
                
                // 保存錯誤訊息
                chatRepository.saveMessage(
                    sessionId = sessionId,
                    content = errorMessage,
                    role = MessageRole.ASSISTANT,
                    isError = true
                )
                
                addMessageToUI(
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        text = errorMessage,
                        isFromUser = false,
                        timestamp = Date(),
                        isError = true
                    )
                )
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 🔧 輔助方法
    // ═══════════════════════════════════════════════════════════════
    
    private fun addMessageToUI(message: ChatMessage) {
        _chatMessages.value = _chatMessages.value + message
    }
    
    /**
     * 加載用戶上下文數據
     */
    private fun loadUserContext() {
        if (userContext != null || isContextLoading) {
            return
        }
        
        isContextLoading = true
        viewModelScope.launch {
            try {
                val mbtiDeferred = async { loadMBTIData() }
                val profileDeferred = async { loadUserProfile() }
                
                val mbtiData = mbtiDeferred.await()
                val userProfile = profileDeferred.await()
                
                userContext = UserContext(
                    userId = userId,
                    mbtiType = mbtiData.first,
                    mbtiScores = mbtiData.second,
                    interests = userProfile?.interests,
                    idealUniversity = userProfile?.preferredMajors,
                    name = userProfile?.name,
                    age = null,
                    gradeLevel = userProfile?.academicLevel,
                    certificateCount = 0,
                    awardCount = 0,
                    volunteerHours = 0,
                    gradeReportCount = 0,
                    topCertificates = emptyList(),
                    topAwards = emptyList(),
                    volunteerActivities = emptyList()
                )
                
                log("✅ 用戶數據加載成功")
                
            } catch (e: Exception) {
                Log.e(TAG, "加載用戶數據失敗", e)
                userContext = null
            } finally {
                isContextLoading = false
            }
        }
    }
    
    private suspend fun loadMBTIData(): Pair<String?, MBTIScores?> {
        return try {
            val prefs = context.getSharedPreferences("mbti_results", Context.MODE_PRIVATE)
            val mbtiType = prefs.getString("mbti_type", null)
            val mbtiScores = if (mbtiType != null) {
                MBTIScores(
                    eScore = prefs.getInt("e_score", 0),
                    iScore = prefs.getInt("i_score", 0),
                    sScore = prefs.getInt("s_score", 0),
                    nScore = prefs.getInt("n_score", 0),
                    tScore = prefs.getInt("t_score", 0),
                    fScore = prefs.getInt("f_score", 0),
                    jScore = prefs.getInt("j_score", 0),
                    pScore = prefs.getInt("p_score", 0)
                )
            } else null
            Pair(mbtiType, mbtiScores)
        } catch (e: Exception) {
            Pair(null, null)
        }
    }
    
    private suspend fun loadUserProfile(): com.youthcareerguide.app.ai.chatbot.data.UserProfile? {
        return try {
            val userProfileDao = aiDatabase.userProfileDao()
            userProfileDao.getUserProfile(userId).first()
        } catch (e: Exception) {
            null
        }
    }
}

