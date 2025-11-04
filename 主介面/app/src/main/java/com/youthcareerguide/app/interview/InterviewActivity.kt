package com.youthcareerguide.app.interview

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.data.EmotionType
import com.youthcareerguide.app.interview.data.InterviewSession
import com.youthcareerguide.app.interview.data.InterviewQuestion
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.interview.service.BaiduAIService
import com.youthcareerguide.app.interview.service.CombinedResponse
import com.youthcareerguide.app.interview.service.TTSService
import com.youthcareerguide.app.interview.service.EmotionDetectionService
import com.youthcareerguide.app.interview.service.AvatarService
import com.youthcareerguide.app.interview.service.InterviewScoringService
import com.youthcareerguide.app.interview.service.InterviewRecordService
import com.youthcareerguide.app.interview.utils.ErrorHandler
import kotlinx.coroutines.launch
import java.io.File
import java.util.*

/**
 * 問答記錄數據類
 */
data class QARecord(
    val question: String,
    val answer: String,
    val aiResponse: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val emotion: String? = null,
    val responseTime: Long = 0L // 回答時間（毫秒）
)

/**
 * 面試界面Activity
 * 提供模擬面試功能
 */
class InterviewActivity : AppCompatActivity() {
    
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var ttsService: TTSService
    private lateinit var emotionService: EmotionDetectionService
    private lateinit var avatarService: AvatarService
    private lateinit var scoringService: InterviewScoringService
    private lateinit var recordService: InterviewRecordService
    private lateinit var settingsService: com.youthcareerguide.app.interview.service.InterviewSettingsService
    private var interviewSettings: com.youthcareerguide.app.interview.data.InterviewSettings? = null
    
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var isRecording = false
    private var isSpeaking = false
    private var recordingStartTime: Long = 0
    
    private var currentSession: InterviewSession? = null
    private var currentQuestion: InterviewQuestion? = null
    private var currentUser: User? = null
    private lateinit var userRepository: UserRepository
    private var isFirstQuestion = true
    private var interviewHistory = mutableListOf<String>() // 存储面试历史
    private var qaHistory = mutableListOf<QARecord>() // 存储问答记录
    private var isAISpeaking = false // 标记AI是否正在说话
    
    // 面試統計資訊
    private var interviewStartTime: Long = 0
    private var questionsAnswered = 0
    private var totalResponseTime: Long = 0
    private var emotionCounts = mutableMapOf<String, Int>()
    
    // 當前問題文本
    private var currentQuestionText: String = ""
    
    companion object {
        private const val REQUEST_RECORD_AUDIO_PERMISSION = 200
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interview)
        
        // 測試按鈕已移除
        
        // 初始化用戶資料庫
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 初始化設定服務
        settingsService = com.youthcareerguide.app.interview.service.InterviewSettingsService(this)
        
        // 讀取面試設定
        loadInterviewSettings()
        
        // 讀取用戶資料
        loadUserData()
        
        initializeServices()
        setupUI()
        checkPermissions()
        
        // 設定ActionBar返回按鈕
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        startInterview()
    }
    
    /**
     * 讀取面試設定
     */
    private fun loadInterviewSettings() {
        lifecycleScope.launch {
            try {
                interviewSettings = settingsService.getSettings()
                android.util.Log.d("InterviewActivity", """
                    📋 面試設定已載入：
                    - 難度：${interviewSettings?.difficulty}
                    - 問題數量：${interviewSettings?.questionCount}
                    - TTS引擎：${interviewSettings?.ttsEngine}
                    - 語速：${interviewSettings?.speechSpeed}
                    - 情緒檢測：${interviewSettings?.emotionDetection}
                    - 語音識別：${interviewSettings?.speechRecognition}
                """.trimIndent())
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "載入面試設定失敗: ${e.message}")
                // 使用默認設定
                interviewSettings = com.youthcareerguide.app.interview.data.InterviewSettings()
            }
        }
    }
    
    /**
     * 讀取用戶資料
     */
    private fun loadUserData() {
        lifecycleScope.launch {
            try {
                // 首先嘗試從UserProfileManager獲取資料
                val userProfileManager = UserProfileManager(this@InterviewActivity)
                val userProfile = userProfileManager.getUserProfile()
                
                if (userProfile != null) {
                    // 從UserProfile創建User對象
                    currentUser = User(
                        id = userProfile.userId,
                        name = userProfile.name,
                        age = 20, // 默認年齡，可以從UserProfile擴展
                        grade = 12, // 默認年級，可以從UserProfile擴展
                        interests = userProfile.interests.ifBlank { userProfile.city }, // 優先使用興趣領域，如果為空則使用城市
                        dreamUniversity = userProfile.dreamUniversity.ifBlank { userProfile.dreamMajor } // 優先使用理想大學，如果為空則使用理想學科
                    )
                    android.util.Log.d("InterviewActivity", "從UserProfileManager載入用戶資料成功: ${currentUser?.name}, 興趣: ${currentUser?.interests}, 理想大學: ${currentUser?.dreamUniversity}")
                } else {
                    // 如果UserProfileManager沒有資料，嘗試從數據庫獲取
                    val users = userRepository.getAllUsers()
                    users.collect { result ->
                        when (result) {
                            is com.youthcareerguide.core.common.Result.Success -> {
                                val userList = result.data
                                if (userList.isNotEmpty()) {
                                    currentUser = userList.first()
                                    android.util.Log.d("InterviewActivity", "從數據庫載入用戶資料成功: ${currentUser?.name}")
                                } else {
                                    android.util.Log.w("InterviewActivity", "未找到用戶資料，使用默認設定")
                                    // 創建默認用戶資料
                                    currentUser = User(
                                        id = "default_user",
                                        name = getString(R.string.interview_default_user),
                                        age = 20,
                                        grade = 12,
                                        interests = getString(R.string.interview_default_interests),
                                        dreamUniversity = getString(R.string.interview_default_university)
                                    )
                                }
                            }
                            is com.youthcareerguide.core.common.Result.Error -> {
                                android.util.Log.e("InterviewActivity", "載入用戶資料失敗: ${result.exception.message}")
                                // 創建默認用戶資料
                                currentUser = User(
                                    id = "default_user",
                                    name = getString(R.string.interview_default_user),
                                    age = 20,
                                    grade = 12,
                                    interests = getString(R.string.interview_default_interests),
                                    dreamUniversity = getString(R.string.interview_default_university)
                                )
                            }
                            is com.youthcareerguide.core.common.Result.Loading -> {
                                android.util.Log.d("InterviewActivity", "載入用戶資料中...")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "載入用戶資料失敗: ${e.message}")
                // 創建默認用戶資料
                currentUser = User(
                    id = "default_user",
                    name = getString(R.string.interview_default_user),
                    age = 20,
                    grade = 12,
                    interests = getString(R.string.interview_default_interests),
                    dreamUniversity = getString(R.string.interview_default_university)
                )
            }
        }
    }
    
    /**
     * 初始化服務
     */
    private fun initializeServices() {
        baiduAIService = BaiduAIService.getInstance(this)
        ttsService = TTSService.getInstance(this)
        emotionService = EmotionDetectionService.getInstance(this)
        avatarService = AvatarService.getInstance(this)
        scoringService = InterviewScoringService(this)
        recordService = InterviewRecordService(this)
        
        // 設置API密鑰
        setupApiKeys()
    }
    
    /**
     * 設置API密鑰
     */
    private fun setupApiKeys() {
        val appId = getString(R.string.baidu_app_id)
        val apiKey = getString(R.string.baidu_api_key)
        val secretKey = getString(R.string.baidu_secret_key)
        
        if (appId != "your_app_id_here" && apiKey != "your_api_key_here" && secretKey != "your_secret_key_here") {
            android.util.Log.d("InterviewActivity", "設置百度API密鑰")
            lifecycleScope.launch {
                try {
                    baiduAIService.setApiKeys(appId, apiKey, secretKey)
                    ttsService.setApiKeys(appId, apiKey, secretKey)
                    android.util.Log.d("InterviewActivity", "百度API密鑰設置完成")
                } catch (e: Exception) {
                    android.util.Log.e("InterviewActivity", "設置API密鑰失敗: ${e.message}")
                }
            }
        } else {
            android.util.Log.w("InterviewActivity", "API密鑰未配置，使用模擬模式")
        }
    }
    
    /**
     * 設置UI
     */
    private fun setupUI() {
        // 設置頭像
        setupAvatar()
        
        // 開始/停止錄音按鈕
        findViewById<android.widget.LinearLayout>(R.id.btnStartStop).setOnClickListener {
            if (isAISpeaking) {
                Toast.makeText(this, getString(R.string.interview_ai_speaking), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (isRecording) {
                stopRecording()
            } else {
                startRecording()
            }
        }
        
        // 暫停/繼續按鈕
        findViewById<android.widget.LinearLayout>(R.id.btnPauseResume).setOnClickListener {
            if (isSpeaking) {
                pauseSpeaking()
            } else {
                // 如果有當前問題且沒有在播放，則播放當前問題
                if (currentQuestionText.isNotEmpty() && !isSpeaking) {
                    playQuestionWithTTS(currentQuestionText)
            } else {
                resumeSpeaking()
                }
            }
        }
        
        // 結束面試按鈕
        findViewById<android.widget.LinearLayout>(R.id.btnEndInterview).setOnClickListener {
            endInterview()
        }
    }
    
    /**
     * 設置頭像
     */
    private fun setupAvatar() {
        try {
            android.util.Log.d("InterviewActivity", "頭像功能已移除")
            // 頭像功能已移除，不再需要設置
        } catch (e: Exception) {
            android.util.Log.e("InterviewActivity", "頭像設置失敗: ${e.message}")
        }
    }
    
    /**
     * 檢查權限
     */
    private fun checkPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        
        // 檢查錄音權限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            android.util.Log.d("InterviewActivity", "請求權限: ${permissionsToRequest.joinToString()}")
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                REQUEST_RECORD_AUDIO_PERMISSION
            )
        } else {
            android.util.Log.d("InterviewActivity", "所有必要權限已授予")
        }
    }
    
    /**
     * 開始面試
     */
    private fun startInterview() {
        lifecycleScope.launch {
            try {
                // 记录面试开始时间
                interviewStartTime = System.currentTimeMillis()
                
                // 創建新的面試會話
                currentSession = InterviewSession(
                    id = UUID.randomUUID().toString(),
                    startTime = Date()
                )
                
                // 初始化頭像服務
                avatarService.initialize()
                avatarService.showAvatar()
                
                // 開始情緒檢測
                emotionService.startEmotionDetection()
                
                // 顯示歡迎資訊
                showWelcomeMessage()
                
            } catch (e: Exception) {
                Toast.makeText(this@InterviewActivity, getString(R.string.interview_start_failed, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 顯示歡迎資訊
     */
    private fun showWelcomeMessage() {
        val welcomeText = getString(R.string.interview_welcome_message)
        
        findViewById<android.widget.TextView>(R.id.statusText).text = getString(R.string.interview_avatar_speaking)
        avatarService.playSpeakingAnimation(EmotionType.NEUTRAL)
        
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放歡迎資訊")
                
                // 使用百度TTS播放歡迎資訊（應用語速設定）
                val speechSpeed = interviewSettings?.speechSpeed ?: 5
                val result = ttsService.speakWithBaiduTTS(welcomeText, EmotionType.NEUTRAL, speechSpeed)
                
                result.onSuccess { ttsResult ->
                    android.util.Log.d("InterviewActivity", "歡迎資訊播放成功，時長: ${ttsResult.duration}ms")
                    // 等待一段時間再顯示第一個問題，避免搶句
                    kotlinx.coroutines.delay(1500) // 等待1.5秒
                    // 顯示第一個問題
                    showNextQuestion()
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "歡迎資訊播放失敗: ${error.message}")
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                    // 等待一段時間再顯示第一個問題，避免搶句
                    kotlinx.coroutines.delay(1500) // 等待1.5秒
                    // 即使TTS失敗，也顯示問題
                    showNextQuestion()
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "歡迎資訊異常: ${e.message}")
                ErrorHandler.handleAPIError(this@InterviewActivity, e, showToast = true)
                // 等待一段時間再顯示第一個問題，避免搶句
                kotlinx.coroutines.delay(1500) // 等待1.5秒
                // 即使TTS失敗，也顯示問題
                showNextQuestion()
            }
        }
    }
    
    /**
     * 顯示下一個問題
     */
    private fun showNextQuestion() {
        if (isFirstQuestion && currentUser != null) {
            // 使用AI生成个性化问题
            generateAndShowPersonalizedQuestion()
        } else {
            // 使用预设问题
            showPresetQuestion()
        }
    }
    
    /**
     * 更新對話歷史顯示
     */
    private fun updateDialogueHistory() {
        val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
        
        if (qaHistory.isEmpty()) {
            dialogueText.text = getString(R.string.interview_dialogue_placeholder)
            return
        }
        
        val dialogueBuilder = StringBuilder()
        qaHistory.forEachIndexed { index, qaRecord ->
            dialogueBuilder.appendLine("🎤 ${getString(R.string.interview_interviewer)}：${qaRecord.question}")
            dialogueBuilder.appendLine()
            dialogueBuilder.appendLine("👤 ${getString(R.string.interview_candidate)}：${qaRecord.answer}")
            if (qaRecord.aiResponse != null) {
                dialogueBuilder.appendLine()
                dialogueBuilder.appendLine("🤖 ${getString(R.string.interview_ai_response)}：${qaRecord.aiResponse}")
            }
            if (qaRecord.emotion != null) {
                dialogueBuilder.appendLine("😊 ${getString(R.string.interview_emotion)}：${qaRecord.emotion}")
            }
            if (index < qaHistory.size - 1) {
                dialogueBuilder.appendLine()
                dialogueBuilder.appendLine("─".repeat(30))
                dialogueBuilder.appendLine()
            }
        }
        
        dialogueText.text = dialogueBuilder.toString()
    }
    
    /**
     * 生成並顯示個性化問題
     */
    private fun generateAndShowPersonalizedQuestion() {
        lifecycleScope.launch {
            try {
                findViewById<android.widget.TextView>(R.id.statusText).text = "AI正在生成個性化問題..."
                android.util.Log.d("InterviewActivity", "開始生成個性化問題")
                
                val result = baiduAIService.generateInitialQuestion(currentUser!!)
                
                result.onSuccess { questionText ->
                    android.util.Log.d("InterviewActivity", "個性化問題生成成功: $questionText")
                    
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = questionText
                    )
                    
                    // 立即顯示問題在對話框中
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：$questionText\n\n💬 請開始錄音回答..."
                    findViewById<android.widget.TextView>(R.id.statusText).text = "📝 個性化問題已準備，請開始錄音回答..."
                    findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                    
                    // 反饋區域已移除，面試完成後才顯示反饋
                    findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                    
                    // 播放問題TTS
                    playQuestionWithTTS(questionText)
                    android.util.Log.d("InterviewActivity", "個性化問題已準備並播放")
                    
                    isFirstQuestion = false
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "個性化問題生成失敗: ${error.message}")
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                    showPresetQuestion()
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "生成個性化問題異常: ${e.message}")
                ErrorHandler.handleAPIError(this@InterviewActivity, e, showToast = true)
                showPresetQuestion()
            }
        }
    }
    
    /**
     * 顯示預設問題
     */
    private fun showPresetQuestion() {
        val questions = listOf(
            "請簡單介紹一下你自己。",
            "你為什麼選擇軟件開發這個職業？",
            "請描述一個你解決過的技術難題。",
            "你如何保持技術更新？",
            "你對團隊合作有什麼看法？"
        )
        
        val questionText = questions.random()
        currentQuestion = InterviewQuestion(
            id = UUID.randomUUID().toString(),
            question = questionText
        )
        
        // 立即顯示問題在對話框中
        val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
        dialogueText.text = "🎤 面試官：$questionText\n\n💬 請開始錄音回答..."
        
        findViewById<android.widget.TextView>(R.id.statusText).text = "📝 預設問題已準備，請開始錄音回答..."
        findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
        
        // 反饋區域已移除，面試完成後才顯示反饋
        findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
        
        android.util.Log.d("InterviewActivity", "顯示預設問題: $questionText")
        
        // 播放問題TTS
        playQuestionWithTTS(questionText)
        android.util.Log.d("InterviewActivity", "預設問題已準備並播放")
        
        isFirstQuestion = false
    }
    
    /**
     * 開始錄音
     */
    private fun startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
            != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "需要錄音權限", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 如果當前沒有問題，先生成一個問題
        if (currentQuestion == null) {
            android.util.Log.d("InterviewActivity", "當前沒有問題，先生成一個問題")
            generateNextQuestionWithTTS()
            return
        }
        
        try {
            // 確保之前的錄音器已釋放
            releaseMediaRecorder()
            
            audioFile = File.createTempFile("audio", ".amr", cacheDir)
            
            mediaRecorder = MediaRecorder().apply {
                try {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.AMR_NB)      // 使用AMR格式
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)      // 使用AMR编码
                    setAudioSamplingRate(8000) // AMR格式使用8kHz采样率
                    setOutputFile(audioFile?.absolutePath)
                    
                    prepare()
                    start()
                    
                    android.util.Log.d("InterviewActivity", "錄音啟動成功 - 格式: AMR_NB, 编码: AMR_NB, 采样率: 8kHz")
                } catch (e: Exception) {
                    android.util.Log.e("InterviewActivity", "MediaRecorder設置失敗: ${e.message}")
                    throw e
                }
            }
            
            isRecording = true
            recordingStartTime = System.currentTimeMillis()
            findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "⏹️ 停止錄音"
            findViewById<android.widget.TextView>(R.id.statusText).text = "🔴 正在錄音... 請開始說話"
            findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 錄音中..."
            
            // 添加錄音狀態指示器
            val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
            dialogueText.setBackgroundColor(0xFFFFE0E0.toInt()) // 淺紅色背景
            dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n🔴 正在錄音，請說話..."
            
            avatarService.playListeningAnimation()
            
            // 顯示錄音成功提示
            Toast.makeText(this, "錄音已開始，請開始說話", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewActivity", "錄音啟動失敗: ${e.message}")
            Toast.makeText(this, "錄音啟動失敗: ${e.message}", Toast.LENGTH_LONG).show()
            releaseMediaRecorder()
        }
    }
    
    /**
     * 停止錄音
     */
    private fun stopRecording() {
        try {
            if (isRecording && mediaRecorder != null) {
                mediaRecorder?.apply {
                    stop()
                }
                android.util.Log.d("InterviewActivity", "錄音已停止")
            }
            
            isRecording = false
            findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
            findViewById<android.widget.TextView>(R.id.statusText).text = "⏹️ 錄音已停止，AI正在分析..."
            findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 分析中..."
            
            // 恢復正常背景色
            val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
            dialogueText.setBackgroundColor(0xFFE8F5E8.toInt()) // 淺綠色背景
            
            avatarService.playThinkingAnimation()
            
            // 檢查錄音文件是否存在
            if (audioFile?.exists() == true) {
                val fileSize = audioFile?.length() ?: 0
                val recordingDuration = System.currentTimeMillis() - recordingStartTime
                android.util.Log.d("InterviewActivity", "錄音文件大小: $fileSize bytes, 錄音時長: ${recordingDuration}ms")
                
                if (fileSize > 0) {
                    // 檢查錄音時長是否足夠
                    if (recordingDuration < 1000) { // 少於1秒
                        Toast.makeText(this, "錄音時間太短，請至少錄音1秒", Toast.LENGTH_LONG).show()
                        val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                        dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n⚠️ 錄音時間太短，請重新錄音"
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 錄音時間太短"
                        return
                    }
                    
                    Toast.makeText(this, "錄音成功！文件大小: ${fileSize} bytes, 時長: ${recordingDuration}ms", Toast.LENGTH_SHORT).show()
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n🔴 錄音完成，正在處理..."
                    
                    // 處理錄音數據
                    processRecording()
                } else {
                    Toast.makeText(this, "錄音文件為空，請重新錄音", Toast.LENGTH_LONG).show()
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n❌ 錄音失敗，請重新錄音"
                }
            } else {
                Toast.makeText(this, "錄音文件不存在，請重新錄音", Toast.LENGTH_LONG).show()
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n❌ 錄音失敗，請重新錄音"
            }
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewActivity", "停止錄音失敗: ${e.message}")
            Toast.makeText(this, "停止錄音失敗: ${e.message}", Toast.LENGTH_LONG).show()
            val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
            dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n❌ 錄音失敗: ${e.message}"
        } finally {
            // 確保錄音器被釋放
            releaseMediaRecorder()
        }
    }
    
    /**
     * 釋放MediaRecorder資源
     */
    private fun releaseMediaRecorder() {
        try {
            mediaRecorder?.let { recorder ->
                try {
                    if (isRecording) {
                        recorder.stop()
                        android.util.Log.d("InterviewActivity", "MediaRecorder已停止")
                    }
                } catch (e: Exception) {
                    android.util.Log.w("InterviewActivity", "停止MediaRecorder時異常: ${e.message}")
                }
                
                try {
                    recorder.reset()
                    android.util.Log.d("InterviewActivity", "MediaRecorder已重置")
                } catch (e: Exception) {
                    android.util.Log.w("InterviewActivity", "重置MediaRecorder時異常: ${e.message}")
                }
                
                try {
                    recorder.release()
                    android.util.Log.d("InterviewActivity", "MediaRecorder已釋放")
                } catch (e: Exception) {
                    android.util.Log.w("InterviewActivity", "釋放MediaRecorder時異常: ${e.message}")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("InterviewActivity", "釋放MediaRecorder失敗: ${e.message}")
        } finally {
            mediaRecorder = null
            isRecording = false
        }
    }
    
    /**
     * 處理錄音數據
     */
    private fun processRecording() {
        lifecycleScope.launch {
            try {
                findViewById<android.widget.TextView>(R.id.statusText).text = "🔄 正在處理錄音數據..."
                
                val audioData = audioFile?.readBytes() ?: return@launch
                android.util.Log.d("InterviewActivity", "開始處理錄音數據，大小: ${audioData.size} bytes")
                
                // 验证音频数据
                if (audioData.isEmpty()) {
                    android.util.Log.e("InterviewActivity", "音頻數據為空")
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n❌ 錄音數據為空，請重新錄音"
                    findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 錄音數據無效"
                    Toast.makeText(this@InterviewActivity, "錄音數據為空，請重新錄音", Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                if (audioData.size < 2000) { // 小于2KB的音频可能太短
                    android.util.Log.w("InterviewActivity", "音頻數據太短: ${audioData.size} bytes")
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n⚠️ 錄音時間太短，請重新錄音"
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 錄音時間太短"
                    Toast.makeText(this@InterviewActivity, "錄音時間太短，請重新錄音", Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                // 語音識別
                findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 正在進行語音識別..."
                val speechResult = baiduAIService.speechToText(audioData)
                speechResult.onSuccess { text ->
                    android.util.Log.d("InterviewActivity", "語音識別成功: $text")
                    
                    // 檢查是否是系統提示資訊（空識別結果的情況）
                    if (text.contains("请再说一遍") || text.contains("没有识别到语音") || text.contains("重新录音")) {
                        val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                        dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n⚠️ $text"
                        findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 请重新录音回答问题"
                        Toast.makeText(this@InterviewActivity, text, Toast.LENGTH_LONG).show()
                        
                        // 顯示當前問題，讓用戶重新回答
                        currentQuestion?.let { question ->
                            val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                            dialogueText.text = "🎤 面試官：${question.question}\n\n💬 請重新回答..."
                        }
                        return@onSuccess
                    }
                    
                    // 正常的語音識別結果 - 添加問答記錄
                    currentQuestion?.let { question ->
                        val responseTime = System.currentTimeMillis() - recordingStartTime
                        val qaRecord = QARecord(
                            question = question.question,
                            answer = text,
                            timestamp = System.currentTimeMillis(),
                            responseTime = responseTime
                        )
                        qaHistory.add(qaRecord)
                        updateDialogueHistory()
                    }
                    findViewById<android.widget.TextView>(R.id.statusText).text = "✅ 語音識別完成，正在分析情緒..."
                    
                    // 情緒檢測
                    val emotionResult = emotionService.detectTextEmotion(text)
                    emotionResult.onSuccess { emotion ->
                        // 顯示情緒
                        findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: ${emotion.displayName}"
                        findViewById<android.widget.TextView>(R.id.statusText).text = "🎭 情緒分析完成，正在生成AI回應..."
                        
                        // 生成AI回應
                        generateAIResponse(text, emotion)
                    }.onFailure { error ->
                        android.util.Log.e("InterviewActivity", "情緒檢測失敗: ${error.message}")
                        findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 檢測失敗"
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 情緒檢測失敗，繼續生成AI回應..."
                        
                        // 即使情緒檢測失敗，也生成AI回應
                        generateAIResponse(text, EmotionType.NEUTRAL)
                    }
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "語音識別失敗: ${error.message}")
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n❌ 語音識別失敗: ${error.message}"
                    findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 語音識別失敗，请重新录音"
                    ErrorHandler.handleSpeechRecognitionError(this@InterviewActivity, error.message ?: "未知错误", showToast = true)
                    
                    // 显示重试提示
                    currentQuestion?.let { question ->
                        val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                        dialogueText.text = "🎤 面試官：${question.question}\n\n💬 請重新回答..."
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "處理錄音失敗: ${e.message}")
                val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                dialogueText.text = "🎤 面試官：${currentQuestion?.question}\n\n❌ 處理錄音失敗: ${e.message}"
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 處理錄音失敗"
                Toast.makeText(this@InterviewActivity, "處理錄音失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * 生成AI回應
     */
    private fun generateAIResponse(userAnswer: String, emotion: EmotionType) {
        lifecycleScope.launch {
            try {
                findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成AI回應和下一個問題..."
                
                val combinedResult = baiduAIService.generateResponseAndNextQuestion(
                    userAnswer, 
                    emotion,
                    interviewHistory,
                    currentUser
                )
                
                combinedResult.onSuccess { combinedResponse ->
                    android.util.Log.d("InterviewActivity", "AI回應和問題生成成功")
                    
                    // 記錄統計資訊
                    questionsAnswered++
                    val responseTime = System.currentTimeMillis() - recordingStartTime
                    totalResponseTime += responseTime
                    
                    // 记录情绪统计
                    val emotionName = emotion.displayName
                    emotionCounts[emotionName] = emotionCounts.getOrDefault(emotionName, 0) + 1
                    
                    // 更新問答記錄，添加AI回應
                    if (qaHistory.isNotEmpty()) {
                        val lastRecord = qaHistory.last()
                        val updatedRecord = lastRecord.copy(
                            aiResponse = combinedResponse.aiResponse.message,
                            emotion = emotion.displayName
                        )
                        qaHistory[qaHistory.size - 1] = updatedRecord
                        updateDialogueHistory()
                    }
                    
                    // 檢查是否達到設定的問題數量
                    val maxQuestions = interviewSettings?.questionCount ?: 10
                    android.util.Log.d("InterviewActivity", "已回答問題: $questionsAnswered / $maxQuestions")
                    
                    if (questionsAnswered >= maxQuestions) {
                        // 達到問題數量限制，播放結束語並結束面試
                        android.util.Log.d("InterviewActivity", "已達到問題數量限制，準備結束面試")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "✅ 已完成所有問題，正在播放結束語..."
                        
                        // 播放AI結束回應
                        playFinalAIResponse(combinedResponse.aiResponse)
                        
                        // 結束面試（在播放完結束語後）
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(3000) // 等待結束語播放
                            finishInterviewAutomatically()
                        }
                        return@onSuccess
                    }
                    
                    // 反饋將在面試完成後顯示，不在面試過程中顯示
                    findViewById<android.widget.TextView>(R.id.statusText).text = "✅ AI回應和問題生成完成，正在播放AI回應..."
                    
                    // 播放AI回應並準備下一個問題
                    playAIResponseWithNextQuestion(combinedResponse)
                    
                    // 更新問題記錄
                    currentQuestion = currentQuestion?.copy(
                        userAnswer = userAnswer,
                        aiResponse = combinedResponse.aiResponse,
                        emotion = emotion
                    )
                    
                    // 添加到面试历史
                    currentQuestion?.let { question ->
                        interviewHistory.add("问题: ${question.question}")
                        interviewHistory.add("回答: $userAnswer")
                        interviewHistory.add("AI回应: ${combinedResponse.aiResponse.message}")
                    }
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "AI回應和問題生成失敗: ${error.message}")
                    // AI回應生成失敗（現在在對話區域中顯示）
                    // 錯誤資訊已經在對話區域中顯示
                    // 反饋區域已移除，錯誤資訊在狀態欄顯示
                    findViewById<android.widget.TextView>(R.id.statusText).text = "❌ AI回應和問題生成失敗"
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "生成AI回應和問題異常: ${e.message}")
                // 生成AI回應異常（現在在對話區域中顯示）
                // 錯誤資訊已經在對話區域中顯示
                // 反饋區域已移除，錯誤資訊在狀態欄顯示
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成AI回應和問題異常"
                Toast.makeText(this@InterviewActivity, "生成AI回應和問題失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * 播放AI回應和下一個問題（合併播放）
     */
    private fun playAIResponseWithNextQuestion(combinedResponse: CombinedResponse) {
        lifecycleScope.launch {
            try {
                // 合併AI回應和問題文本
                val combinedText = "${combinedResponse.aiResponse.message}\n\n下一個問題：${combinedResponse.nextQuestion}"
                
                android.util.Log.d("InterviewActivity", "開始合併播放AI回應和問題: $combinedText")
                findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 正在播放AI回應和下一個問題..."
                
                // 直接播放合併的文本（應用語速設定）
                val speechSpeed = interviewSettings?.speechSpeed ?: 5
                val result = ttsService.speakWithBaiduTTS(combinedText, combinedResponse.aiResponse.emotion, speechSpeed)
                result.onSuccess { ttsResult ->
                    android.util.Log.d("InterviewActivity", "合併播放成功，時長: ${ttsResult.duration}ms")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "✅ AI回應和問題播放完成"
                    isAISpeaking = false // AI說話結束
                    
                    // 清空當前問題，為下一個問題做準備
                    currentQuestion = null
                    currentQuestionText = ""
                    
                    // 設置下一個問題
                    currentQuestionText = combinedResponse.nextQuestion
                    
                    // 创建新问题
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = combinedResponse.nextQuestion
                    )
                    
                    // 更新對話歷史顯示（包含新問題）
                    updateDialogueHistory()
                    
                    // 更新對話區域
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    val currentText = dialogueText.text.toString()
                    dialogueText.text = "$currentText\n\n🎤 面試官：${combinedResponse.nextQuestion}\n\n💬 請開始錄音回答..."
                    
                    findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                    
                    // 反饋區域已移除，面試完成後才顯示反饋
                    findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                    
                    android.util.Log.d("InterviewActivity", "下一個問題已設置並顯示: $currentQuestionText")
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "合併播放失敗: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 合併播放失敗，但文字已顯示"
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                    
                    // 即使TTS失敗，也要設置下一個問題
                    currentQuestionText = combinedResponse.nextQuestion
                    
                    // 创建新问题
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = combinedResponse.nextQuestion
                    )
                    
                    // 更新對話歷史顯示（包含新問題）
                    updateDialogueHistory()
                    
                    // 更新對話區域
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    val currentText = dialogueText.text.toString()
                    dialogueText.text = "$currentText\n\n🎤 面試官：${combinedResponse.nextQuestion}\n\n💬 請開始錄音回答..."
                    
                    findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                    
                    // 反饋區域已移除，面試完成後才顯示反饋
                    findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                    
                    android.util.Log.d("InterviewActivity", "TTS播放失敗，但下一個問題已設置並顯示: $currentQuestionText")
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "合併播放異常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 合併播放異常"
                Toast.makeText(this@InterviewActivity, "合併播放失敗: ${e.message}", Toast.LENGTH_LONG).show()
                
                // 即使異常，也要設置下一個問題
                currentQuestionText = combinedResponse.nextQuestion
                
                // 创建新问题
                currentQuestion = InterviewQuestion(
                    id = UUID.randomUUID().toString(),
                    question = combinedResponse.nextQuestion
                )
                
                // 更新對話歷史顯示（包含新問題）
                updateDialogueHistory()
                
                // 更新對話區域
                val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                val currentText = dialogueText.text.toString()
                dialogueText.text = "$currentText\n\n🎤 面試官：${combinedResponse.nextQuestion}\n\n💬 請開始錄音回答..."
                
                findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                
                // 反饋區域已移除，面試完成後才顯示反饋
                findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                
                android.util.Log.d("InterviewActivity", "播放異常，但下一個問題已設置並顯示: $currentQuestionText")
            }
        }
    }
    
    /**
     * 直接播放下一個問題
     */
    private fun playNextQuestionDirectly(questionText: String) {
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放下一個問題: $questionText")
                
                // 🔥 關鍵修復：先停止所有TTS播放，避免搶話
                android.util.Log.d("InterviewActivity", "停止當前TTS播放，避免搶話")
                ttsService.stopSpeaking()
                
                // 等待一小段時間確保TTS完全停止
                kotlinx.coroutines.delay(500L)
                
                // 儲存當前問題文字
                currentQuestionText = questionText
                
                // 创建新问题
                currentQuestion = InterviewQuestion(
                    id = UUID.randomUUID().toString(),
                    question = questionText
                )
                
                // 更新對話歷史顯示（包含新問題）
                updateDialogueHistory()
                
                // 在對話區域底部添加新問題提示
                val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                val currentText = dialogueText.text.toString()
                dialogueText.text = "$currentText\n\n🎤 面試官：$questionText\n\n💬 請開始錄音回答..."
                
                findViewById<android.widget.TextView>(R.id.statusText).text = "📝 新問題已準備，正在播放..."
                findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                
                // 反饋區域已移除，面試完成後才顯示反饋
                
                // 播放新問題的TTS
                android.util.Log.d("InterviewActivity", "新問題已準備，開始自動播放TTS")
                playQuestionWithTTS(questionText)
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放下一個問題異常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 播放下一個問題異常"
                Toast.makeText(this@InterviewActivity, "播放下一個問題失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * 使用TTS播放問題
     */
    private fun playQuestionWithTTS(questionText: String) {
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放問題: $questionText")
                
                // 🔥 確保沒有其他TTS在播放
                ttsService.stopSpeaking()
                kotlinx.coroutines.delay(200L) // 短暫等待確保停止
                
                // 應用語速設定
                val speechSpeed = interviewSettings?.speechSpeed ?: 5
                val result = ttsService.speakWithBaiduTTS(questionText, EmotionType.NEUTRAL, speechSpeed)
                result.onSuccess { ttsResult ->
                    android.util.Log.d("InterviewActivity", "問題播放成功，時長: ${ttsResult.duration}ms")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "✅ 問題播放完成，請開始回答..."
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "問題播放失敗: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 問題播放失敗，但文字已顯示，請開始回答..."
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放問題異常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 播放問題異常，但文字已顯示，請開始回答..."
                Toast.makeText(this@InterviewActivity, "播放問題失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 播放AI回應
     */
    private fun playAIResponse(response: com.youthcareerguide.app.interview.data.AIResponse) {
        isAISpeaking = true // 標記AI正在說話
        findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 面試官正在說話..."
        avatarService.playSpeakingAnimation(response.emotion)
        
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放AI回應: ${response.message}")
                
                // 應用語速設定
                val speechSpeed = interviewSettings?.speechSpeed ?: 5
                val result = ttsService.speakWithBaiduTTS(response.message, response.emotion, speechSpeed)
                result.onSuccess { ttsResult ->
                    android.util.Log.d("InterviewActivity", "AI回應播放成功，時長: ${ttsResult.duration}ms")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "✅ AI回應播放完成"
                    isAISpeaking = false // AI說話結束
                    
                    // 清空當前問題，為下一個問題做準備
                    currentQuestion = null
                    currentQuestionText = ""
                    
                    android.util.Log.d("InterviewActivity", "AI回應TTS播放完成，開始動態延遲")
                    
                    // 計算動態延遲時間：TTS時長 * 1
                    val ttsDuration = ttsResult.duration
                    val totalDelay = ttsDuration // 延遲時間等於TTS播放時長
                    
                    android.util.Log.d("InterviewActivity", "TTS時長: ${ttsDuration}ms, 延遲時間: ${totalDelay}ms")
                    
                    // 顯示延遲倒計時
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${totalDelay/1000} 秒後生成下一個問題..."
                    
                    // 動態延遲後自動生成下一個問題
                    lifecycleScope.launch {
                        kotlinx.coroutines.delay(totalDelay)
                        
                        android.util.Log.d("InterviewActivity", "動態延遲完成，開始生成下一個問題")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                        
                        // 自動生成下一個問題
                        generateNextQuestionWithTTS()
                        
                        // 延遲完成後播放新問題的TTS
                        if (currentQuestionText.isNotEmpty()) {
                            android.util.Log.d("InterviewActivity", "開始播放新問題的TTS: $currentQuestionText")
                            findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 正在播放新問題..."
                            playQuestionWithTTS(currentQuestionText)
                        }
                    }
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "AI回應播放失敗: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ AI回應播放失敗，但文字已顯示"
                    isAISpeaking = false // AI說話結束
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                    
                    // 清空當前問題，為下一個問題做準備
                    currentQuestion = null
                    currentQuestionText = ""
                    
                    android.util.Log.d("InterviewActivity", "AI回應TTS播放失敗，使用默認延遲")
                    
                    // 播放失敗時使用默認延遲時間（3秒）
                    val defaultDelay = 3000L // 3秒默認延遲
                    android.util.Log.d("InterviewActivity", "使用默認延遲: ${defaultDelay}ms")
                    
                    // 顯示延遲倒計時
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${defaultDelay/1000} 秒後生成下一個問題..."
                    
                    // 動態延遲後自動生成下一個問題
                    lifecycleScope.launch {
                        kotlinx.coroutines.delay(defaultDelay)
                        
                        android.util.Log.d("InterviewActivity", "默認延遲完成，開始生成下一個問題")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                        
                        // 自動生成下一個問題
                        generateNextQuestionWithTTS()
                        
                        // 延遲完成後播放新問題的TTS
                        if (currentQuestionText.isNotEmpty()) {
                            android.util.Log.d("InterviewActivity", "開始播放新問題的TTS: $currentQuestionText")
                            findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 正在播放新問題..."
                            playQuestionWithTTS(currentQuestionText)
                        }
                    }
                }
                
                isSpeaking = true
                findViewById<android.widget.TextView>(R.id.btnPauseResumeText).text = "⏸️ 暫停"
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放回應異常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 播放回應異常"
                Toast.makeText(this@InterviewActivity, "播放回應失敗: ${e.message}", Toast.LENGTH_LONG).show()
                
                // 清空當前問題，為下一個問題做準備
                currentQuestion = null
                currentQuestionText = ""
                
                android.util.Log.d("InterviewActivity", "播放回應TTS異常，使用默認延遲")
                
                // 播放異常時使用默認延遲時間（3秒）
                val defaultDelay = 3000L // 3秒默認延遲
                android.util.Log.d("InterviewActivity", "使用默認延遲: ${defaultDelay}ms")
                
                // 顯示延遲倒計時
                findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${defaultDelay/1000} 秒後生成下一個問題..."
                
                // 動態延遲後自動生成下一個問題
                lifecycleScope.launch {
                    kotlinx.coroutines.delay(defaultDelay)
                    
                    android.util.Log.d("InterviewActivity", "默認延遲完成，開始生成下一個問題")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                    
                    // 自動生成下一個問題
                    generateNextQuestionWithTTS()
                    
                    // 延遲完成後播放新問題的TTS
                    if (currentQuestionText.isNotEmpty()) {
                        android.util.Log.d("InterviewActivity", "開始播放新問題的TTS: $currentQuestionText")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 正在播放新問題..."
                        playQuestionWithTTS(currentQuestionText)
                    }
                }
            }
        }
    }
    
    /**
     * 播放完整的問答對話（問題+回答）
     */
    private fun playCompleteQADialogue(questionText: String, response: com.youthcareerguide.app.interview.data.AIResponse, userAnswer: String) {
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放完整問答對話")
                
                // 更新對話區域顯示完整的問答對話
                val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                dialogueText.setBackgroundColor(0xFFF0F8FF.toInt()) // 恢復正常背景色
                
                val fullDialogue = buildString {
                    appendLine("🎤 面試官：$questionText")
                    appendLine()
                    appendLine("👤 求職者：$userAnswer")
                    appendLine()
                    appendLine("🤖 AI回應：${response.message}")
                }
                
                dialogueText.text = fullDialogue
                
                // 第一步：播放問題
                findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 面試官正在提問..."
                avatarService.playSpeakingAnimation(EmotionType.NEUTRAL)
                
                // 應用語速設定
                val speechSpeed = interviewSettings?.speechSpeed ?: 5
                val questionResult = ttsService.speakWithBaiduTTS(questionText, EmotionType.NEUTRAL, speechSpeed)
                questionResult.onSuccess { ttsResult ->
                    android.util.Log.d("InterviewActivity", "問題播放成功，時長: ${ttsResult.duration}ms")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "✅ 問題播放完成"
                    
                    // 立即播放AI回答（不等待）
                    // 第二步：播放AI回答
                    findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 面試官正在回應..."
                    avatarService.playSpeakingAnimation(response.emotion)
                    
                    // 應用語速設定
                    val responseResult = ttsService.speakWithBaiduTTS(response.message, response.emotion, speechSpeed)
                    responseResult.onSuccess { responseTtsResult ->
                        android.util.Log.d("InterviewActivity", "AI回答播放成功，時長: ${responseTtsResult.duration}ms")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "✅ 完整對話播放完成"
                        
                        // 清空當前問題，為下一個問題做準備
                        currentQuestion = null
                        currentQuestionText = ""
                        
                        android.util.Log.d("InterviewActivity", "完整對話TTS播放完成，開始動態延遲")
                        
                        // 計算動態延遲時間：TTS時長 + 100%額外延遲（總共2倍）
                        val ttsDuration = responseTtsResult.duration
                        val extraDelay = ttsDuration.toLong() // 100%額外延遲（與TTS時長相同）
                        val totalDelay = ttsDuration + extraDelay
                        
                        android.util.Log.d("InterviewActivity", "TTS時長: ${ttsDuration}ms, 額外延遲: ${extraDelay}ms, 總延遲: ${totalDelay}ms (2倍延遲)")
                        
                        // 顯示延遲倒計時
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${totalDelay/1000} 秒後生成下一個問題... (2倍延遲)"
                        
                        // 動態延遲後自動生成下一個問題
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(totalDelay)
                            
                            android.util.Log.d("InterviewActivity", "動態延遲完成，開始生成下一個問題")
                            findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                            
                            // 自動生成下一個問題
                            generateNextQuestionWithTTS()
                        }
                        
                    }.onFailure { error ->
                        android.util.Log.e("InterviewActivity", "AI回答播放失敗: ${error.message}")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ AI回答播放失敗，但文字已顯示"
                        ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                        
                        // 清空當前問題，為下一個問題做準備
                        currentQuestion = null
                        currentQuestionText = ""
                        
                        android.util.Log.d("InterviewActivity", "AI回答TTS播放失敗，使用默認延遲")
                        
                        // 播放失敗時使用默認延遲時間（3秒）
                        val defaultDelay = 3000L // 3秒默認延遲
                        android.util.Log.d("InterviewActivity", "使用默認延遲: ${defaultDelay}ms")
                        
                        // 顯示延遲倒計時
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${defaultDelay/1000} 秒後生成下一個問題..."
                        
                        // 動態延遲後自動生成下一個問題
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(defaultDelay)
                            
                            android.util.Log.d("InterviewActivity", "默認延遲完成，開始生成下一個問題")
                            findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                            
                            // 自動生成下一個問題
                            generateNextQuestionWithTTS()
                        }
                    }
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "問題播放失敗: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 問題播放失敗，但文字已顯示"
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                    
                    // 即使問題播放失敗，也嘗試播放回答（不等待）
                    findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 面試官正在回應..."
                    avatarService.playSpeakingAnimation(response.emotion)
                    
                    // 應用語速設定
                    val responseResult = ttsService.speakWithBaiduTTS(response.message, response.emotion, speechSpeed)
                    responseResult.onSuccess { responseTtsResult ->
                        android.util.Log.d("InterviewActivity", "AI回答播放成功，時長: ${responseTtsResult.duration}ms")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "✅ AI回答播放完成"
                        
                        // 清空當前問題，為下一個問題做準備
                        currentQuestion = null
                        currentQuestionText = ""
                        
                        android.util.Log.d("InterviewActivity", "AI回答TTS播放完成，開始動態延遲")
                        
                        // 計算動態延遲時間：TTS時長 + 100%額外延遲（總共2倍）
                        val ttsDuration = responseTtsResult.duration
                        val extraDelay = ttsDuration.toLong() // 100%額外延遲（與TTS時長相同）
                        val totalDelay = ttsDuration + extraDelay
                        
                        android.util.Log.d("InterviewActivity", "TTS時長: ${ttsDuration}ms, 額外延遲: ${extraDelay}ms, 總延遲: ${totalDelay}ms (2倍延遲)")
                        
                        // 顯示延遲倒計時
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${totalDelay/1000} 秒後生成下一個問題... (2倍延遲)"
                        
                        // 動態延遲後自動生成下一個問題
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(totalDelay)
                            
                            android.util.Log.d("InterviewActivity", "動態延遲完成，開始生成下一個問題")
                            findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                            
                            // 自動生成下一個問題
                            generateNextQuestionWithTTS()
                        }
                        
                    }.onFailure { responseError ->
                        android.util.Log.e("InterviewActivity", "AI回答播放失敗: ${responseError.message}")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⚠️ 播放失敗，但文字已顯示"
                        
                        // 清空當前問題，為下一個問題做準備
                        currentQuestion = null
                        currentQuestionText = ""
                        
                        android.util.Log.d("InterviewActivity", "AI回答TTS播放失敗，使用默認延遲")
                        
                        // 播放失敗時使用默認延遲時間（3秒）
                        val defaultDelay = 3000L // 3秒默認延遲
                        android.util.Log.d("InterviewActivity", "使用默認延遲: ${defaultDelay}ms")
                        
                        // 顯示延遲倒計時
                        findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${defaultDelay/1000} 秒後生成下一個問題..."
                        
                        // 動態延遲後自動生成下一個問題
                        lifecycleScope.launch {
                            kotlinx.coroutines.delay(defaultDelay)
                            
                            android.util.Log.d("InterviewActivity", "默認延遲完成，開始生成下一個問題")
                            findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                            
                            // 自動生成下一個問題
                            generateNextQuestionWithTTS()
                        }
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放完整對話異常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 播放對話異常"
                Toast.makeText(this@InterviewActivity, "播放對話失敗: ${e.message}", Toast.LENGTH_LONG).show()
                
                // 清空當前問題，為下一個問題做準備
                currentQuestion = null
                currentQuestionText = ""
                
                android.util.Log.d("InterviewActivity", "播放完整對話TTS異常，使用默認延遲")
                
                // 播放異常時使用默認延遲時間（3秒）
                val defaultDelay = 3000L // 3秒默認延遲
                android.util.Log.d("InterviewActivity", "使用默認延遲: ${defaultDelay}ms")
                
                // 顯示延遲倒計時
                findViewById<android.widget.TextView>(R.id.statusText).text = "⏰ 等待 ${defaultDelay/1000} 秒後生成下一個問題..."
                
                // 動態延遲後自動生成下一個問題
                lifecycleScope.launch {
                    kotlinx.coroutines.delay(defaultDelay)
                    
                    android.util.Log.d("InterviewActivity", "默認延遲完成，開始生成下一個問題")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                    
                    // 自動生成下一個問題
                    generateNextQuestionWithTTS()
                    
                    // 延遲完成後播放新問題的TTS
                    if (currentQuestionText.isNotEmpty()) {
                        android.util.Log.d("InterviewActivity", "開始播放新問題的TTS: $currentQuestionText")
                        findViewById<android.widget.TextView>(R.id.statusText).text = "🎤 正在播放新問題..."
                        playQuestionWithTTS(currentQuestionText)
                    }
                }
            }
        }
    }
    
    /**
     * 暫停語音播放
     */
    private fun pauseSpeaking() {
        ttsService.stopSpeaking()
        isSpeaking = false
        findViewById<android.widget.TextView>(R.id.btnPauseResumeText).text = "▶️ 繼續"
        findViewById<android.widget.TextView>(R.id.statusText).text = "語音已暫停"
    }
    
    /**
     * 繼續語音播放
     */
    private fun resumeSpeaking() {
        // 重新播放當前回應
        currentQuestion?.aiResponse?.let { response ->
            playAIResponse(response)
        }
    }
    
    /**
     * 確保所有問答記錄都被添加到面試歷史中
     */
    private fun ensureAllQARecordsInHistory() {
        qaHistory.forEach { qaRecord ->
            // 檢查是否已經在面試歷史中
            val questionExists = interviewHistory.any { it.contains("问题: ${qaRecord.question}") }
            if (!questionExists) {
                interviewHistory.add("问题: ${qaRecord.question}")
                interviewHistory.add("回答: ${qaRecord.answer}")
                qaRecord.aiResponse?.let { aiResponse ->
                    interviewHistory.add("AI回应: $aiResponse")
                }
                qaRecord.emotion?.let { emotion ->
                    interviewHistory.add("情绪: $emotion")
                }
            }
        }
        android.util.Log.d("InterviewActivity", "問答記錄已確保添加到面試歷史中，共 ${qaHistory.size} 條記錄")
    }
    
    /**
     * 播放最終AI回應（面試結束前）
     */
    private fun playFinalAIResponse(aiResponse: com.youthcareerguide.app.interview.data.AIResponse) {
        lifecycleScope.launch {
            try {
                val finalMessage = "${aiResponse.message}\n\n感謝您參與本次面試，我們的對話到此結束。"
                android.util.Log.d("InterviewActivity", "播放最終AI回應: $finalMessage")
                
                // 應用語速設定
                val speechSpeed = interviewSettings?.speechSpeed ?: 5
                val result = ttsService.speakWithBaiduTTS(finalMessage, aiResponse.emotion, speechSpeed)
                result.onSuccess {
                    android.util.Log.d("InterviewActivity", "最終AI回應播放完成")
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "最終AI回應播放失敗: ${error.message}")
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放最終AI回應異常: ${e.message}")
            }
        }
    }
    
    /**
     * 自動結束面試（達到問題數量限制時）
     */
    private fun finishInterviewAutomatically() {
        android.util.Log.d("InterviewActivity", "自動結束面試")
        Toast.makeText(this, "已完成所有 ${interviewSettings?.questionCount ?: 10} 個問題，面試結束", Toast.LENGTH_LONG).show()
        endInterview()
    }
    
    /**
     * 結束面試
     */
    private fun endInterview() {
        lifecycleScope.launch {
            try {
                // 停止所有服務
                ttsService.stopSpeaking()
                emotionService.stopEmotionDetection()
                avatarService.hideAvatar()
                
                // 結束錄音
                if (isRecording) {
                    stopRecording()
                }
                
                // 显示评分生成提示
                findViewById<android.widget.TextView>(R.id.statusText).text = "📊 正在生成面试评分..."
                Toast.makeText(this@InterviewActivity, "正在生成面试评分，请稍候...", Toast.LENGTH_LONG).show()
                
                // 確保所有問答記錄都被添加到面試歷史中
                ensureAllQARecordsInHistory()
                
                // 計算面試統計資訊
                val interviewDuration = System.currentTimeMillis() - interviewStartTime
                val averageResponseTime = if (questionsAnswered > 0) totalResponseTime / questionsAnswered else 0L
                
                // 生成面试评分
                val scoreResult = scoringService.generateInterviewScore(
                    interviewHistory,
                    currentUser,
                    interviewDuration,
                    questionsAnswered,
                    averageResponseTime,
                    emotionCounts
                )
                
                scoreResult.onSuccess { score ->
                    android.util.Log.d("InterviewActivity", "面试评分生成成功")
                    
                    // 儲存面試記錄
                    saveInterviewRecord(score)
                    
                    // 跳转到评分结果界面
                    val intent = Intent(this@InterviewActivity, InterviewScoreActivity::class.java)
                    intent.putExtra("interview_score", score)
                    startActivity(intent)
                    finish()
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "面试评分生成失败: ${error.message}")
                    Toast.makeText(this@InterviewActivity, "评分生成失败，使用默认评分", Toast.LENGTH_LONG).show()
                    
                    // 生成默认评分
                    val defaultScore = createDefaultScore(interviewDuration, questionsAnswered, averageResponseTime, emotionCounts)
                    
                    // 儲存面試記錄
                    saveInterviewRecord(defaultScore)
                    
                    // 跳转到评分结果界面
                    val intent = Intent(this@InterviewActivity, InterviewScoreActivity::class.java)
                    intent.putExtra("interview_score", defaultScore)
                    startActivity(intent)
                    finish()
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "结束面试异常: ${e.message}")
                Toast.makeText(this@InterviewActivity, "結束面試失敗: ${e.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            REQUEST_RECORD_AUDIO_PERMISSION -> {
                var allPermissionsGranted = true
                val deniedPermissions = mutableListOf<String>()
                
                for (i in permissions.indices) {
                    if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                        allPermissionsGranted = false
                        deniedPermissions.add(permissions[i])
                    }
                }
                
                if (allPermissionsGranted) {
                    Toast.makeText(this, "所有權限已授予", Toast.LENGTH_SHORT).show()
                } else {
                    val message = when {
                        deniedPermissions.contains(Manifest.permission.RECORD_AUDIO) -> 
                            "需要錄音權限才能進行面試"
                        else -> "需要必要權限才能正常使用應用"
                    }
                    
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    
                    // 如果錄音權限被拒絕，結束面試
                    if (deniedPermissions.contains(Manifest.permission.RECORD_AUDIO)) {
                        finish()
                    }
                }
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        
        // 停止錄音
        if (isRecording) {
            try {
                mediaRecorder?.stop()
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "停止錄音異常: ${e.message}")
            }
        }
        
        // 釋放MediaRecorder
        releaseMediaRecorder()
        
        // 釋放其他資源
        ttsService.release()
        emotionService.stopEmotionDetection()
        avatarService.release()
    }
    
    /**
     * 生成下一個問題並播放TTS（等待TTS播放完成後調用）
     */
    private fun generateNextQuestionWithTTS() {
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始生成下一個問題（並播放TTS）")
                findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                
                // 調用API生成下一個問題（帶難度參數）
                val difficulty = interviewSettings?.difficulty ?: "中等"
                val result = baiduAIService.generateFollowUpQuestion(
                    interviewHistory,
                    currentUser,
                    difficulty  // ✅ 傳遞難度參數
                )
                
                result.onSuccess { questionText ->
                    android.util.Log.d("InterviewActivity", "下一個問題生成成功: $questionText")
                    
                    // 儲存當前問題文字
                    currentQuestionText = questionText
                    
                    // 创建新问题
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = questionText
                    )
                    
                    // 更新對話歷史顯示（包含新問題）
                    updateDialogueHistory()
                    
                    // 更新對話區域
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    val currentText = dialogueText.text.toString()
                    dialogueText.text = "$currentText\n\n🎤 面試官：$questionText\n\n💬 請開始錄音回答..."
                    
                    findViewById<android.widget.TextView>(R.id.statusText).text = "📝 新問題已準備，等待AI回應播放完成後再播放..."
                    findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                    
                    // 反饋區域已移除，面試完成後才顯示反饋
                    findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                    
                    // 不立即播放TTS，等待AI回應播放完成後再播放
                    android.util.Log.d("InterviewActivity", "新問題已準備，等待AI回應播放完成後再播放TTS")
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "生成下一個問題失敗: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成下一個問題失敗"
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "生成下一個問題異常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成下一個問題異常"
                Toast.makeText(this@InterviewActivity, "生成下一個問題失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * 生成下一個問題（不播放TTS，避免搶佔AI回應）
     */
    private fun generateNextQuestionWithoutTTS() {
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始生成下一個問題（不播放TTS）")
                findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 正在生成下一個問題..."
                
                // 調用API生成下一個問題（帶難度參數）
                val difficulty = interviewSettings?.difficulty ?: "中等"
                val result = baiduAIService.generateFollowUpQuestion(
                    interviewHistory,
                    currentUser,
                    difficulty  // ✅ 傳遞難度參數
                )
                
                result.onSuccess { questionText ->
                    android.util.Log.d("InterviewActivity", "下一個問題生成成功: $questionText")
                    
                    // 儲存當前問題文字
                    currentQuestionText = questionText
                    
                    // 创建新问题
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = questionText
                    )
                    
                    // 更新對話歷史顯示（包含新問題）
                    updateDialogueHistory()
                    
                    // 更新對話區域
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    val currentText = dialogueText.text.toString()
                    dialogueText.text = "$currentText\n\n🎤 面試官：$questionText\n\n💬 請開始錄音回答..."
                    
                    findViewById<android.widget.TextView>(R.id.statusText).text = "📝 新問題已準備，正在播放..."
                    findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                    
                    // 反饋區域已移除，面試完成後才顯示反饋
                    findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                    
                    // 自動播放新問題的TTS
                    android.util.Log.d("InterviewActivity", "新問題已準備，開始自動播放TTS")
                    playQuestionWithTTS(questionText)
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "生成下一个问题失败: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成问题失败"
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "生成下一个问题异常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成问题异常"
                Toast.makeText(this@InterviewActivity, "生成问题失败: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * 生成下一个问题
     */
    private fun generateNextQuestion() {
        lifecycleScope.launch {
            try {
                findViewById<android.widget.TextView>(R.id.statusText).text = "🤖 AI正在生成下一个问题..."
                android.util.Log.d("InterviewActivity", "开始生成下一个问题")
                
                // 使用AI生成下一个问题，基于用户回答和面试历史（帶難度參數）
                val difficulty = interviewSettings?.difficulty ?: "中等"
                val result = baiduAIService.generateFollowUpQuestion(
                    interviewHistory,
                    currentUser,
                    difficulty  // ✅ 傳遞難度參數
                )
                
                result.onSuccess { questionText ->
                    android.util.Log.d("InterviewActivity", "下一个问题生成成功: $questionText")
                    
                    // 儲存當前問題文字
                    currentQuestionText = questionText
                    
                    // 创建新问题
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = questionText
                    )
                    
                    // 更新對話歷史顯示（包含新問題）
                    updateDialogueHistory()
                    
                    // 在對話區域底部添加新問題提示
                    val dialogueText = findViewById<android.widget.TextView>(R.id.dialogueText)
                    val currentText = dialogueText.text.toString()
                    dialogueText.text = "$currentText\n\n🎤 面試官：$questionText\n\n💬 請開始錄音回答..."
                    
                    findViewById<android.widget.TextView>(R.id.statusText).text = "📝 新問題已準備，請開始錄音回答..."
                    findViewById<android.widget.TextView>(R.id.btnStartStopText).text = "🎙️ 開始錄音"
                    
                    // 反饋區域已移除，面試完成後才顯示反饋
                    findViewById<android.widget.TextView>(R.id.emotionText).text = "情緒: 等待檢測"
                    
                    // 播放新問題的TTS
                    playQuestionWithTTS(questionText)
                    android.util.Log.d("InterviewActivity", "新問題已準備並播放")
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "生成下一个问题失败: ${error.message}")
                    findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成问题失败"
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                    
                    // 如果生成失败，使用预设问题
                    showPresetQuestion()
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "生成下一个问题异常: ${e.message}")
                findViewById<android.widget.TextView>(R.id.statusText).text = "❌ 生成问题异常"
                Toast.makeText(this@InterviewActivity, "生成问题失败: ${e.message}", Toast.LENGTH_LONG).show()
                
                // 如果生成失败，使用预设问题
                showPresetQuestion()
            }
        }
    }
    
    /**
     * 创建默认评分
     */
    private fun createDefaultScore(
        interviewDuration: Long,
        questionsAnswered: Int,
        averageResponseTime: Long,
        emotionCounts: Map<String, Int>
    ): com.youthcareerguide.app.interview.data.InterviewScore {
        return com.youthcareerguide.app.interview.data.InterviewScore(
            overallScore = 75,
            communicationScore = 75,
            technicalScore = 75,
            problemSolvingScore = 75,
            confidenceScore = 75,
            professionalismScore = 75,
            detailedFeedback = "面试表现良好，建议继续提升专业技能和沟通能力。",
            strengths = listOf("积极参与面试", "回答较为完整"),
            improvements = listOf("提升技术深度", "增强自信心", "改善表达逻辑"),
            recommendation = "整体表现中等，建议针对薄弱环节进行专项训练。",
            scoringReason = "基于面试表现的基础评估",
            interviewDuration = interviewDuration,
            questionsAnswered = questionsAnswered,
            averageResponseTime = averageResponseTime,
            emotionAnalysis = emotionCounts
        )
    }
    
    /**
     * 儲存面試記錄
     */
    private fun saveInterviewRecord(score: com.youthcareerguide.app.interview.data.InterviewScore) {
        lifecycleScope.launch {
            try {
                // 轉換QARecord為ConversationRecord
                val detailedConversation = qaHistory.map { qaRecord ->
                    com.youthcareerguide.app.interview.data.ConversationRecord(
                        question = qaRecord.question,
                        answer = qaRecord.answer,
                        aiResponse = qaRecord.aiResponse,
                        emotion = qaRecord.emotion,
                        timestamp = qaRecord.timestamp,
                        responseTime = qaRecord.responseTime,
                        questionType = null
                    )
                }
                
                // 創建DeepSeek評分記錄
                val deepSeekScore = com.youthcareerguide.app.interview.data.DeepSeekScore(
                    overallScore = score.overallScore,
                    communicationScore = score.communicationScore,
                    technicalScore = score.technicalScore,
                    problemSolvingScore = score.problemSolvingScore,
                    confidenceScore = score.confidenceScore,
                    professionalismScore = score.professionalismScore,
                    detailedFeedback = score.detailedFeedback,
                    strengths = score.strengths,
                    improvements = score.improvements,
                    recommendation = score.recommendation,
                    scoringReason = score.scoringReason,
                    rawResponse = "DeepSeek API評分結果", // 這裡可以儲存實際的API回應
                    evaluationTimestamp = System.currentTimeMillis()
                )
                
                val result = recordService.saveInterviewRecord(
                    score = score,
                    user = currentUser,
                    interviewHistory = interviewHistory,
                    emotionAnalysis = emotionCounts,
                    detailedConversation = detailedConversation,
                    deepSeekScore = deepSeekScore
                )
                
                result.onSuccess { recordId ->
                    android.util.Log.d("InterviewActivity", "面試記錄儲存成功: $recordId")
                    android.util.Log.d("InterviewActivity", "包含 ${detailedConversation.size} 条详细对话记录")
                    android.util.Log.d("InterviewActivity", "DeepSeek評分已儲存")
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "面試記錄儲存失敗: ${error.message}")
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "儲存面試記錄異常: ${e.message}")
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        // 显示确认对话框
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("退出面试")
            .setMessage("确定要退出面试吗？当前进度将丢失。")
            .setPositiveButton("退出") { _, _ ->
                finish()
            }
            .setNegativeButton("取消", null)
            .show()
        return true
    }
}