package com.interviewapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Bundle
import android.widget.Toast
import android.text.method.ScrollingMovementMethod
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.interviewapp.databinding.ActivityInterviewBinding
import com.interviewapp.data.EmotionType
import com.interviewapp.data.InterviewSession
import com.interviewapp.data.InterviewQuestion
import com.interviewapp.data.UserSurvey
import com.interviewapp.service.BaiduAIService
import com.interviewapp.service.TTSService
import com.interviewapp.service.EmotionDetectionService
import com.interviewapp.service.AvatarService
import com.interviewapp.utils.ErrorHandler
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.util.*

/**
 * 面試界面Activity
 * 提供模擬面試功能
 */
class InterviewActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityInterviewBinding
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var ttsService: TTSService
    private lateinit var emotionService: EmotionDetectionService
    private lateinit var avatarService: AvatarService
    
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var isRecording = false
    private var isSpeaking = false
    private var recordingStartTime: Long = 0
    
    private var currentSession: InterviewSession? = null
    private var currentQuestion: InterviewQuestion? = null
    private var userSurvey: UserSurvey? = null
    private var isFirstQuestion = true
    private val conversationEntries = mutableListOf<String>()
    
    companion object {
        private const val REQUEST_RECORD_AUDIO_PERMISSION = 200
        private const val REQUEST_CAMERA_PERMISSION = 201
        private const val REQUEST_NOTIFICATION_PERMISSION = 202
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInterviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 獲取用戶調查數據
        userSurvey = intent.getParcelableExtra("user_survey")
        
        // MIUI兼容性處理
        handleMIUICompatibility()
        
        initializeServices()
        setupUI()
        checkPermissions()
        startInterview()
    }
    
    /**
     * 處理MIUI兼容性問題
     */
    private fun handleMIUICompatibility() {
        try {
            // 使用更安全的方式檢測MIUI系統
            val isMIUI = isMIUISystem()
            
            if (isMIUI) {
                android.util.Log.d("InterviewActivity", "檢測到MIUI系統，啟用兼容性模式")
                
                // 設置MIUI特定的配置
                setupMIUIConfiguration()
            }
        } catch (e: Exception) {
            android.util.Log.w("InterviewActivity", "MIUI兼容性檢查失敗: ${e.message}")
        }
    }
    
    /**
     * 檢測是否為MIUI系統
     */
    private fun isMIUISystem(): Boolean {
        return try {
            // 方法1: 檢查系統屬性
            val miuiVersion = android.os.Build.VERSION.INCREMENTAL
            miuiVersion.contains("miui") || miuiVersion.contains("MIUI")
        } catch (e: Exception) {
            try {
                // 方法2: 檢查包名
                val packageManager = packageManager
                packageManager.getPackageInfo("com.miui.system", 0)
                true
            } catch (e: Exception) {
                try {
                    // 方法3: 檢查系統屬性
                    val miuiVersion = System.getProperty("ro.miui.ui.version.name")
                    !miuiVersion.isNullOrEmpty()
                } catch (e: Exception) {
                    false
                }
            }
        }
    }
    
    /**
     * 設置MIUI特定配置
     */
    private fun setupMIUIConfiguration() {
        try {
            // 設置MIUI特定的配置，避免NullPointerException
            android.util.Log.d("InterviewActivity", "設置MIUI兼容性配置")
        } catch (e: Exception) {
            android.util.Log.w("InterviewActivity", "MIUI配置設置失敗: ${e.message}")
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
        binding.apply {
            // 設置頭像
            setupAvatar()
            
            // 開始/停止錄音按鈕
            btnStartStop.setOnClickListener {
                if (isRecording) {
                    stopRecording()
                } else {
                    startRecording()
                }
            }
            
            // 暫停/繼續按鈕
            btnPauseResume.setOnClickListener {
                if (isSpeaking) {
                    pauseSpeaking()
                } else {
                    resumeSpeaking()
                }
            }
            
            // 結束面試按鈕
            btnEndInterview.setOnClickListener {
                endInterview()
            }
            
            conversationText.movementMethod = ScrollingMovementMethod()
            resetSecondaryDialog()
        }
    }
    
    private fun resetConversationLog(initialMessage: String) {
        conversationEntries.clear()
        addConversationEntry("面試官", initialMessage)
        binding.conversationText.setBackgroundResource(R.drawable.question_background)
    }
    
    private fun addConversationEntry(speaker: String, message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        val formatted = if (trimmed.contains("\n")) {
            "$speaker:\n$trimmed"
        } else {
            "$speaker: $trimmed"
        }
        conversationEntries.add(formatted)
        binding.conversationText.text = conversationEntries.joinToString("\n\n")
        binding.conversationText.post {
            val layout = binding.conversationText.layout
            if (layout != null) {
                val scrollAmount = layout.height - binding.conversationText.height
                if (scrollAmount > 0) {
                    binding.conversationText.scrollTo(0, scrollAmount)
                } else {
                    binding.conversationText.scrollTo(0, 0)
                }
            }
        }
    }
    
    private fun addSystemMessage(message: String) {
        addConversationEntry("系統", message)
    }
    
    private fun addUserMessage(message: String) {
        addConversationEntry("你", message)
    }
    
    private fun addAssistantMessage(message: String) {
        addConversationEntry("AI", message)
    }
    
    private fun addFeedbackMessage(message: String) {
        addConversationEntry("AI反饋", message)
    }
    
    private fun resetSecondaryDialog() {
        binding.secondaryDialogText.text = "稍後將顯示其他資訊"
    }
    
    /**
     * 設置頭像
     */
    private fun setupAvatar() {
        try {
            android.util.Log.d("InterviewActivity", "開始設置頭像")
            
            // 使用簡單2D頭像
            binding.simpleAvatarView.visibility = android.view.View.VISIBLE
            binding.avatarStatusText.text = "虛擬面試官就緒"
            binding.simpleAvatarView.startAnimation()
            
            android.util.Log.d("InterviewActivity", "頭像設置完成")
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
        
        // 檢查通知權限（Android 13+）
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // 檢查存儲權限（Android 10以下）
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
        
        // 檢查藍牙權限（Android 12+）
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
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
        
        // 檢查MIUI特定權限
        checkMIUIPermissions()
    }
    
    /**
     * 檢查MIUI特定權限
     */
    private fun checkMIUIPermissions() {
        try {
            // 檢查是否為MIUI系統
            val isMIUI = isMIUISystem()
            if (isMIUI) {
                android.util.Log.d("InterviewActivity", "檢測到MIUI系統，檢查特定權限")
                
                // 檢查懸浮窗權限
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    if (!android.provider.Settings.canDrawOverlays(this)) {
                        android.util.Log.w("InterviewActivity", "MIUI懸浮窗權限未授予")
                    }
                }
                
                // 檢查電池優化權限
                val powerManager = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
                if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
                    android.util.Log.w("InterviewActivity", "MIUI電池優化權限未授予")
                }
            }
        } catch (e: Exception) {
            android.util.Log.w("InterviewActivity", "MIUI權限檢查失敗: ${e.message}")
        }
    }
    
    /**
     * 開始面試
     */
    private fun startInterview() {
        lifecycleScope.launch {
            try {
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
                
                // 顯示歡迎信息
                showWelcomeMessage()
                
            } catch (e: Exception) {
                Toast.makeText(this@InterviewActivity, "啟動面試失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 顯示歡迎信息
     */
    private fun showWelcomeMessage() {
        val welcomeText = "歡迎參加模擬面試！我是您的AI面試官。請準備好回答問題，我們現在開始。"
        
        resetConversationLog(welcomeText)
        binding.statusText.text = "面試官正在說話..."
        avatarService.playSpeakingAnimation(EmotionType.NEUTRAL)
        
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放歡迎信息")
                
                // 使用百度TTS播放歡迎信息
                val result = ttsService.speakWithBaiduTTS(welcomeText, EmotionType.NEUTRAL)
                
                result.onSuccess {
                    android.util.Log.d("InterviewActivity", "歡迎信息播放成功")
                    // 顯示第一個問題
                    showNextQuestion()
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "歡迎信息播放失敗: ${error.message}")
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                    // 即使TTS失敗，也顯示問題
                    showNextQuestion()
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "歡迎信息異常: ${e.message}")
                ErrorHandler.handleAPIError(this@InterviewActivity, e, showToast = true)
                // 即使TTS失敗，也顯示問題
                showNextQuestion()
            }
        }
    }
    
    /**
     * 顯示下一個問題
     */
    private fun showNextQuestion() {
        if (isFirstQuestion && userSurvey != null) {
            // 使用AI生成个性化问题
            generateAndShowPersonalizedQuestion()
        } else {
            // 使用预设问题
            showPresetQuestion()
        }
    }
    
    /**
     * 生成並顯示個性化問題
     */
    private fun generateAndShowPersonalizedQuestion() {
        lifecycleScope.launch {
            try {
                binding.statusText.text = "AI正在生成個性化問題..."
                android.util.Log.d("InterviewActivity", "開始生成個性化問題")
                
                val result = baiduAIService.generateInitialQuestion(userSurvey!!)
                
                result.onSuccess { questionText ->
                    android.util.Log.d("InterviewActivity", "個性化問題生成成功: $questionText")
                    
                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = questionText
                    )
                    
                    // 顯示問題
                    resetConversationLog(questionText)
                    binding.statusText.text = "🎤 面試官正在提問..."
                    binding.btnStartStop.text = "開始錄音"
                    
                    binding.emotionText.text = "情緒: 等待檢測"
                    resetSecondaryDialog()
                    
                    avatarService.playSpeakingAnimation(EmotionType.NEUTRAL)
                    
                    // 使用TTS播放問題
                    playQuestionWithTTS(questionText)
                    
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
        
        // 確保問題正確顯示
        resetConversationLog(questionText)
        binding.statusText.text = "🎤 面試官正在提問..."
        binding.btnStartStop.text = "開始錄音"
        
        binding.emotionText.text = "情緒: 等待檢測"
        resetSecondaryDialog()
        
        android.util.Log.d("InterviewActivity", "顯示預設問題: $questionText")
        
        avatarService.playSpeakingAnimation(EmotionType.NEUTRAL)
        
        // 使用TTS播放問題
        playQuestionWithTTS(questionText)
        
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
            binding.btnStartStop.text = "停止錄音"
            binding.statusText.text = "🔴 正在錄音... 請開始說話"
            binding.emotionText.text = "情緒: 錄音中..."
            
            // 添加錄音狀態指示器
            binding.conversationText.setBackgroundColor(0xFFFFE0E0.toInt()) // 淺紅色背景
            addSystemMessage("正在錄音，請開始說話")
            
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
            binding.btnStartStop.text = "開始錄音"
            binding.statusText.text = "⏹️ 錄音已停止，AI正在分析..."
            binding.emotionText.text = "情緒: 分析中..."
            
            // 恢復正常背景色
            binding.conversationText.setBackgroundColor(0xFFE8F5E8.toInt()) // 淺綠色背景
            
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
                        addSystemMessage("錄音時間太短，請重新錄音")
                        binding.statusText.text = "⚠️ 錄音時間太短"
                        return
                    }
                    
                    Toast.makeText(this, "錄音成功！文件大小: ${fileSize} bytes, 時長: ${recordingDuration}ms", Toast.LENGTH_SHORT).show()
                    addSystemMessage("錄音完成，正在處理錄音...")
                    
                    // 處理錄音數據
                    processRecording()
                } else {
                    Toast.makeText(this, "錄音文件為空，請重新錄音", Toast.LENGTH_LONG).show()
                    addSystemMessage("錄音失敗，請重新錄音")
                }
            } else {
                Toast.makeText(this, "錄音文件不存在，請重新錄音", Toast.LENGTH_LONG).show()
                addSystemMessage("錄音失敗，請重新錄音")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewActivity", "停止錄音失敗: ${e.message}")
            Toast.makeText(this, "停止錄音失敗: ${e.message}", Toast.LENGTH_LONG).show()
            addSystemMessage("錄音失敗: ${e.message}")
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
                binding.statusText.text = "🔄 正在處理錄音數據..."
                
                val audioData = audioFile?.readBytes() ?: return@launch
                android.util.Log.d("InterviewActivity", "開始處理錄音數據，大小: ${audioData.size} bytes")
                
                // 验证音频数据
                if (audioData.isEmpty()) {
                    android.util.Log.e("InterviewActivity", "音頻數據為空")
                    addSystemMessage("錄音數據為空，請重新錄音")
                    binding.statusText.text = "❌ 錄音數據無效"
                    Toast.makeText(this@InterviewActivity, "錄音數據為空，請重新錄音", Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                if (audioData.size < 2000) { // 小于2KB的音频可能太短
                    android.util.Log.w("InterviewActivity", "音頻數據太短: ${audioData.size} bytes")
                    addSystemMessage("錄音時間太短，請重新錄音")
                    binding.statusText.text = "⚠️ 錄音時間太短"
                    Toast.makeText(this@InterviewActivity, "錄音時間太短，請重新錄音", Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                // 語音識別
                binding.statusText.text = "🎤 正在進行語音識別..."
                val speechResult = baiduAIService.speechToText(audioData)
                speechResult.onSuccess { text ->
                    android.util.Log.d("InterviewActivity", "語音識別成功: $text")
                    
                    // 检查是否是系统提示信息（空识别结果的情况）
                    if (text.contains("请再说一遍") || text.contains("没有识别到语音") || text.contains("重新录音")) {
                        addSystemMessage("⚠️ $text")
                        binding.statusText.text = "🎤 请重新录音回答问题"
                        Toast.makeText(this@InterviewActivity, text, Toast.LENGTH_LONG).show()
                        
                        // 显示当前问题，让用户重新回答
                        currentQuestion?.let { question ->
                            addConversationEntry("面試官", "请重新回答: ${question.question}")
                        }
                        return@onSuccess
                    }
                    
                    // 正常的语音识别结果
                    addUserMessage(text)
                    binding.statusText.text = "✅ 語音識別完成，正在分析情緒..."
                    
                    // 情緒檢測
                    val emotionResult = emotionService.detectTextEmotion(text)
                    emotionResult.onSuccess { emotion ->
                        // 顯示情緒
                        binding.emotionText.text = "情緒: ${emotion.displayName}"
                        binding.statusText.text = "🎭 情緒分析完成，正在生成AI回應..."
                        
                        // 生成AI回應
                        generateAIResponse(text, emotion)
                    }.onFailure { error ->
                        android.util.Log.e("InterviewActivity", "情緒檢測失敗: ${error.message}")
                        binding.emotionText.text = "情緒: 檢測失敗"
                        binding.statusText.text = "⚠️ 情緒檢測失敗，繼續生成AI回應..."
                        
                        // 即使情緒檢測失敗，也生成AI回應
                        generateAIResponse(text, EmotionType.NEUTRAL)
                    }
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "語音識別失敗: ${error.message}")
                    addSystemMessage("語音識別失敗: ${error.message}")
                    binding.statusText.text = "❌ 語音識別失敗，请重新录音"
                    ErrorHandler.handleSpeechRecognitionError(this@InterviewActivity, error.message ?: "未知错误", showToast = true)
                    
                    // 显示重试提示
                    currentQuestion?.let { question ->
                        addConversationEntry("面試官", "请重新回答: ${question.question}")
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "處理錄音失敗: ${e.message}")
                addSystemMessage("處理錄音失敗: ${e.message}")
                binding.statusText.text = "❌ 處理錄音失敗"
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
                binding.statusText.text = "🤖 正在生成AI回應..."
                
                // 併發生成即時建議（使用ERNIE Speed）並更新底部框
                lifecycleScope.launch {
                    try {
                        binding.secondaryDialogText.text = "即時建議生成中..."
                        val suggestionResult = baiduAIService.generateRealtimeSuggestions(userAnswer, emotion)
                        suggestionResult.onSuccess { suggestions ->
                            binding.secondaryDialogText.text = suggestions
                        }.onFailure { e ->
                            android.util.Log.w("InterviewActivity", "即時建議生成失敗: ${e.message}")
                            binding.secondaryDialogText.text = "暫無即時建議"
                        }
                    } catch (e: Exception) {
                        android.util.Log.w("InterviewActivity", "即時建議異常: ${e.message}")
                        binding.secondaryDialogText.text = "暫無即時建議"
                    }
                }
                
                val responseResult = baiduAIService.generateInterviewResponse(
                    userAnswer, 
                    emotion,
                    emptyList()
                )
                
                responseResult.onSuccess { response ->
                    android.util.Log.d("InterviewActivity", "AI回應生成成功")
                    
                    // 顯示AI回應
                    addAssistantMessage(response.message)
                    binding.statusText.text = "✅ AI回應生成完成，正在播放..."
                    
                    // 播放AI回應
                    playAIResponse(response)
                    
                    // 更新問題記錄
                    currentQuestion = currentQuestion?.copy(
                        userAnswer = userAnswer,
                        aiResponse = response,
                        emotion = emotion
                    )
                    
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "AI回應生成失敗: ${error.message}")
                    addSystemMessage("AI回應生成失敗: ${error.message}")
                    binding.statusText.text = "❌ AI回應生成失敗"
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "生成AI回應異常: ${e.message}")
                addSystemMessage("生成AI回應異常: ${e.message}")
                binding.statusText.text = "❌ 生成AI回應異常"
                Toast.makeText(this@InterviewActivity, "生成AI回應失敗: ${e.message}", Toast.LENGTH_LONG).show()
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
                
                val result = ttsService.speakWithBaiduTTS(questionText, EmotionType.NEUTRAL)
                result.onSuccess {
                    android.util.Log.d("InterviewActivity", "問題播放成功")
                    binding.statusText.text = "✅ 問題播放完成，請開始回答..."
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "問題播放失敗: ${error.message}")
                    binding.statusText.text = "⚠️ 問題播放失敗，但文字已顯示，請開始回答..."
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放問題異常: ${e.message}")
                binding.statusText.text = "❌ 播放問題異常，但文字已顯示，請開始回答..."
                Toast.makeText(this@InterviewActivity, "播放問題失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 播放AI回應
     */
    private fun playAIResponse(response: com.interviewapp.data.AIResponse) {
        binding.statusText.text = "🎤 面試官正在說話..."
        avatarService.playSpeakingAnimation(response.emotion)
        
        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放AI回應: ${response.message}")
                
                val result = ttsService.speakWithBaiduTTS(response.message, response.emotion)
                result.onSuccess {
                    android.util.Log.d("InterviewActivity", "AI回應播放成功")
                    binding.statusText.text = "✅ AI回應播放完成"
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "AI回應播放失敗: ${error.message}")
                    binding.statusText.text = "⚠️ AI回應播放失敗，但文字已顯示"
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                }
                
                isSpeaking = true
                binding.btnPauseResume.text = "暫停"
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放回應異常: ${e.message}")
                binding.statusText.text = "❌ 播放回應異常"
                Toast.makeText(this@InterviewActivity, "播放回應失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    /**
     * 暫停語音播放
     */
    private fun pauseSpeaking() {
        ttsService.stopSpeaking()
        isSpeaking = false
        binding.btnPauseResume.text = "繼續"
        binding.statusText.text = "語音已暫停"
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
                
                // 保存面試記錄
                currentSession?.let { session ->
                    // 這裡可以保存到數據庫
                    Toast.makeText(this@InterviewActivity, "面試已結束，感謝參與！", Toast.LENGTH_LONG).show()
                }
                
                // 返回主界面
                finish()
                
            } catch (e: Exception) {
                Toast.makeText(this@InterviewActivity, "結束面試失敗: ${e.message}", Toast.LENGTH_SHORT).show()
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
}