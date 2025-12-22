package com.youthcareerguide.app.ui.ai_assistant.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.BuildConfig
import com.youthcareerguide.app.ai.chatbot.network.QianfanApiService
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase
import com.youthcareerguide.app.ai.chatbot.data.UserContext
import com.youthcareerguide.app.ai.chatbot.data.MBTIScores
import com.youthcareerguide.app.ai.chatbot.data.model.AssistantType
import com.youthcareerguide.app.ai.chatbot.utils.AIPromptProvider
import com.youthcareerguide.app.ui.ai_assistant.data.ChatMessage
import kotlinx.coroutines.async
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
 * 🎭 支援人設隔離 (Persona Isolation) - 四種不同的 AI 人設
 */
class AiChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    // 🎭 當前助手類型（默認為升學諮詢）
    private var assistantType: AssistantType = AssistantType.EDUCATION
    
    // 初始化 AI 服務 - 使用千帆 API (文心 4.5 Turbo)
    private val apiService = QianfanApiService.getInstance(application.applicationContext)
    private val database = AppDatabase.getDatabase(application)
    private val localQAManager = LocalQAManager(database.localQADao())
    private val intelligentQAService = IntelligentQAService(application.applicationContext, apiService, localQAManager)
    
    private val userId = "default_user" // 從 UserSession 獲取
    private val context: Context = application.applicationContext
    
    // 用戶數據（緩存）
    private var userContext: UserContext? = null
    private var isContextLoading = false
    
    companion object {
        private const val TAG = "AiChatViewModel"
        
        /**
         * 安全的日誌輸出，只在 Debug 模式下輸出
         */
        private fun log(message: String) {
            if (BuildConfig.DEBUG) {
                android.util.Log.d(TAG, message)
            }
        }
    }
    
    init {
        // 在 ViewModel 初始化時加載用戶數據
        loadUserContext()
    }
    
    /**
     * 🎭 設置助手類型
     * 這會影響 AI 的人設、語氣和回應風格
     */
    fun setAssistantType(type: AssistantType) {
        assistantType = type
        // 同步設置到 IntelligentQAService
        intelligentQAService.setAssistantType(type)
        log("🎭 助手類型已設置為: ${type.name}")
    }
    
    /**
     * 加載用戶上下文數據
     * 優化：
     * - 使用緩存機制避免重複加載
     * - 並行加載多個數據源
     * - 使用 BuildConfig.DEBUG 控制日誌輸出
     */
    private fun loadUserContext() {
        // 如果已有緩存或正在加載，直接返回
        if (userContext != null || isContextLoading) {
            log("用戶上下文已緩存或正在加載，跳過重複加載")
            return
        }
        
        isContextLoading = true
        viewModelScope.launch {
            try {
                log("開始加載用戶數據...")
                
                // ✅ 並行加載多個數據源
                val mbtiDeferred = async { loadMBTIData() }
                val profileDeferred = async { loadUserProfile() }
                
                // 等待所有數據加載完成
                val mbtiData = mbtiDeferred.await()
                val userProfile = profileDeferred.await()
                
                // 構建用戶上下文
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
                
                log("""
                    ✅ 用戶數據加載成功：
                    - MBTI: ${mbtiData.first}
                    - 興趣: ${userProfile?.interests}
                    - 證書: ${userContext?.certificateCount} 張
                    - 獎狀: ${userContext?.awardCount} 個
                    - 義工時數: ${userContext?.volunteerHours} 小時
                """.trimIndent())
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "加載用戶數據失敗", e)
                userContext = null
            } finally {
                isContextLoading = false
            }
        }
    }
    
    /**
     * 從 SharedPreferences 加載 MBTI 數據
     */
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
            log("加載 MBTI 數據失敗: ${e.message}")
            Pair(null, null)
        }
    }
    
    /**
     * 從 Room 數據庫加載用戶資料
     */
    private suspend fun loadUserProfile(): com.youthcareerguide.app.ai.chatbot.data.UserProfile? {
        return try {
            val userProfileDao = database.userProfileDao()
            userProfileDao.getUserProfile(userId).first()
        } catch (e: Exception) {
            log("用戶資料不存在: ${e.message}")
            null
        }
    }
    
    /**
     * 發送歡迎消息
     * 🎭 根據助手類型發送不同的歡迎消息
     */
    fun sendWelcomeMessage() {
        // 根據助手類型提供不同的歡迎消息
        val welcomeText = when (assistantType) {
            AssistantType.PSYCHOLOGY -> {
                // PSYCHOLOGY 對應 career (心理輔導/職業建議)
                """
                您好！我是您的職業建議助手 💼
                
                我可以幫您解決以下職場問題：
                
                💰 **薪資談判** - 如何與主管談判薪資
                🤝 **職場人際** - 處理與同事或老闆的關係
                🔄 **轉行焦慮** - 評估轉行的風險與機會
                😰 **工作壓力** - 如何應對高壓的工作環境
                [object Object] - 規劃未來的晉升道路
                🚪 **離職決策** - 判斷是否應該離開現有崗位
                
                請選擇一個場景，或直接告訴我您的問題！
                """.trimIndent()
            }
            AssistantType.CAREER -> {
                """
                您好！我是您的職涯規劃助手 🗺️
                
                我將幫您制定一份完整的 **5年職涯規劃**，包括：
                
                📅 **職涯時間軸**
                   • 短期目標（1年內）
                   • 中期目標（3-5年）
                   • 長期願景（5年以上）
                
                [object Object]析**
                   • 優勢 (Strengths)
                   • 劣勢 (Weaknesses)
                   • 機會 (Opportunities)
                   • 威脅 (Threats)
                
                📋 **具體行動計劃**
                   • 行動步驟
                   • 里程碑設定
                   • 資源需求分析
                
                讓我們開始吧！請回答以下問題：
                
                1️⃣ 您希望5年後達到什麼樣的收入水平？
                   （例如：50萬以下、50-100萬、100-200萬、200萬以上）
                
                2️⃣ 您更看重生活平衡還是事業成就？
                   （例如：生活平衡、事業成就、兩者並重）
                
                3️⃣ 您認為自己最大的優勢是什麼？
                   （請具體描述您的技能、經驗或特質）
                """.trimIndent()
            }
            else -> AIPromptProvider.getWelcomeMessage(context, assistantType)
        }
        
        addMessage(
            ChatMessage(
                id = System.currentTimeMillis().toString(),
                text = welcomeText,
                isFromUser = false,
                timestamp = Date()
            )
        )
        log("🎭 發送 ${assistantType.name} 人設的歡迎消息")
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
                val unknownError = context.getString(com.youthcareerguide.app.R.string.ai_unknown_error)
                _error.value = e.message ?: unknownError
                
                // 添加錯誤提示消息
                val errorMessage = context.getString(
                    com.youthcareerguide.app.R.string.ai_error_message,
                    e.message ?: unknownError
                )
                addMessage(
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
    
    private fun addMessage(message: ChatMessage) {
        _chatMessages.value = _chatMessages.value + message
    }
}

