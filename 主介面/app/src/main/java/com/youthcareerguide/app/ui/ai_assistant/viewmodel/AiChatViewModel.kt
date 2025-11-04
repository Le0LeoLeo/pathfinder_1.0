package com.youthcareerguide.app.ui.ai_assistant.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.ai.chatbot.network.DeepSeekApiService
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase
import com.youthcareerguide.app.ai.chatbot.data.UserContext
import com.youthcareerguide.app.ai.chatbot.data.MBTIScores
import com.youthcareerguide.app.ui.ai_assistant.data.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date

/**
 * AI 聊天 ViewModel
 * 整合 IntelligentQAService 提供智能對話
 * 使用用戶個人數據提供個性化建議
 */
class AiChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    // 初始化 AI 服務
    private val apiService = DeepSeekApiService.create()
    private val database = AppDatabase.getDatabase(application)
    private val localQAManager = LocalQAManager(database.localQADao())
    private val intelligentQAService = IntelligentQAService(apiService, localQAManager)
    
    private val userId = "default_user" // 從 UserSession 獲取
    private val context: Context = application.applicationContext
    
    // 用戶數據（緩存）
    private var userContext: UserContext? = null
    
    init {
        // 在 ViewModel 初始化時加載用戶數據
        loadUserContext()
    }
    
    /**
     * 加載用戶上下文數據
     */
    private fun loadUserContext() {
        viewModelScope.launch {
            try {
                android.util.Log.d("AiChatViewModel", "開始加載用戶數據...")
                
                // 1. 從 SharedPreferences 獲取 MBTI 測試結果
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
                
                // 2. 從 Room 數據庫獲取用戶資料
                val userProfileDao = database.userProfileDao()
                val userProfile = try {
                    userProfileDao.getUserProfile(userId).first()
                } catch (e: Exception) {
                    android.util.Log.w("AiChatViewModel", "用戶資料不存在: ${e.message}")
                    null
                }
                
                // 3. 構建用戶上下文（使用現有數據）
                userContext = UserContext(
                    userId = userId,
                    mbtiType = mbtiType,
                    mbtiScores = mbtiScores,
                    interests = userProfile?.interests,
                    idealUniversity = userProfile?.preferredMajors, // 使用 preferredMajors 作為備用
                    name = userProfile?.name,
                    age = null, // UserProfile 中沒有這個字段
                    gradeLevel = userProfile?.academicLevel, // 使用 academicLevel
                    certificateCount = 0, // 暫時設為 0，因為沒有 resumeDao
                    awardCount = 0,
                    volunteerHours = 0,
                    gradeReportCount = 0,
                    topCertificates = emptyList(),
                    topAwards = emptyList(),
                    volunteerActivities = emptyList()
                )
                
                android.util.Log.d("AiChatViewModel", """
                    ✅ 用戶數據加載成功：
                    - MBTI: $mbtiType
                    - 興趣: ${userProfile?.interests}
                    - 證書: ${userContext?.certificateCount} 張
                    - 獎狀: ${userContext?.awardCount} 個
                    - 義工時數: ${userContext?.volunteerHours} 小時
                """.trimIndent())
                
            } catch (e: Exception) {
                android.util.Log.e("AiChatViewModel", "加載用戶數據失敗", e)
                userContext = null
            }
        }
    }
    
    fun sendWelcomeMessage() {
        addMessage(
            ChatMessage(
                id = System.currentTimeMillis().toString(),
                text = "您好！我是您的智能升學助手 🎓\n\n我可以幫助您：\n• 提供大學和專業建議\n• 解答升學相關問題\n• 分析您的興趣和性格\n• 規劃學習路徑\n\n請問您有什麼問題嗎？",
                isFromUser = false,
                timestamp = Date()
            )
        )
    }
    
    fun sendMessage(messageText: String) {
        // 添加用戶消息
        addMessage(
            ChatMessage(
                id = System.currentTimeMillis().toString(),
                text = messageText,
                isFromUser = true,
                timestamp = Date()
            )
        )
        
        // 獲取 AI 回覆
        getAIResponse(messageText)
    }
    
    private fun getAIResponse(userMessage: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                // 調用 IntelligentQAService 生成回覆，並傳遞用戶上下文
                val aiResponse = intelligentQAService.generateIntelligentResponse(
                    userMessage = userMessage,
                    userId = userId,
                    userContext = userContext  // 傳遞用戶個性化數據
                )
                
                // 添加 AI 回覆
                addMessage(
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        text = aiResponse,
                        isFromUser = false,
                        timestamp = Date()
                    )
                )
                
            } catch (e: Exception) {
                _error.value = e.message ?: "未知錯誤"
                
                // 添加錯誤提示消息
                addMessage(
                    ChatMessage(
                        id = System.currentTimeMillis().toString(),
                        text = "抱歉，我遇到了一些問題。請稍後再試。\n\n錯誤信息：${e.message}",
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
    
    private fun addMessage(message: ChatMessage) {
        _chatMessages.value = _chatMessages.value + message
    }
}

