package com.interviewapp

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import com.interviewapp.emotion.EmotionDetector
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import android.text.method.ScrollingMovementMethod
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityInterviewBinding
import com.interviewapp.data.EmotionType
import com.interviewapp.data.InterviewSession
import com.interviewapp.data.InterviewQuestion
import com.interviewapp.data.UserSurvey
import com.interviewapp.data.LanguageMode
import com.interviewapp.data.RecordingState
import com.interviewapp.data.TextReviewState
import com.interviewapp.service.BaiduAIService
import com.interviewapp.data.InterviewMode
import com.interviewapp.data.TestDifficulty
import com.interviewapp.data.InterviewLanguage
import com.interviewapp.service.TTSService
import com.interviewapp.data.InterviewPart
import com.interviewapp.utils.ErrorHandler
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.IOException
import java.util.*
import android.os.Handler
import android.os.Looper
import com.youthcareerguide.app.BaseActivity
import com.interviewapp.utils.InterviewPromptProvider

/**
 * 面試界面Activity
 * 提供模擬面試功能
 */
class InterviewActivity : BaseActivity() {

    private lateinit var binding: ActivityInterviewBinding
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var ttsService: TTSService
    private lateinit var emotionDetector: EmotionDetector
    
    // 表情識別相關
    private var currentEmotion: EmotionDetector.EmotionResult? = null
    private val emotionHistory = mutableListOf<EmotionDetector.EmotionResult>()
    private var lastEmotionUpdateTime = 0L
    private val EMOTION_UPDATE_INTERVAL = 1000L // 每秒更新一次
    
    private var interviewMode: InterviewMode = InterviewMode.TEST
    private var testDifficulty: TestDifficulty = TestDifficulty.MEDIUM
    private var interviewLanguage: InterviewLanguage = InterviewLanguage.MANDARIN
    private var sessionLogId: String? = null
    // 控制AI回應後是否自動產生下一題
    private var autoProceedToNextQuestionAfterResponse: Boolean = true
    private var showRealtimeSuggestions: Boolean = true

    // ========== 新增：狀態管理 ==========
    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState
    
    private val _languageMode = MutableStateFlow(LanguageMode.MANDARIN)
    val languageMode: StateFlow<LanguageMode> = _languageMode
    
    // EASY 模式：STT 文字確認狀態
    private val _textReviewState = MutableStateFlow<TextReviewState?>(null)
    val textReviewState: StateFlow<TextReviewState?> = _textReviewState

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentAudioFile: File? = null
    private var isRecording = false
    private var isSpeaking = false
    private var recordingStartTime: Long = 0

    private var currentSession: InterviewSession? = null
    private var currentQuestion: InterviewQuestion? = null
    private var isFirstQuestion = true
    private val conversationEntries = mutableListOf<String>()
    private var userSurvey: UserSurvey? = null
    private val interviewPrefs by lazy { getSharedPreferences("interview_settings", MODE_PRIVATE) }
    private val speakMutex = Mutex()
    private var lastSpeakJob: Job? = null
    private var questionCoachJob: Job? = null
    private val partsOrder = listOf(
        InterviewPart.PART1_INTRO,
        InterviewPart.PART2_ACADEMIC,
        InterviewPart.PART3_ACTIVITY_LEADERSHIP,
        InterviewPart.PART4_CURRENT_AFFAIRS,
        InterviewPart.PART5_PERSONALITY_STRESS,
        InterviewPart.PART6_FUTURE_VALUES,
        InterviewPart.PART7_OPEN_SCENARIO,
        InterviewPart.ENDING
    )
    private var currentPartIndex: Int = 0
    private val askedQuestionHistory = ArrayDeque<String>()

    // 计时器相关变量（仅真实面试模式）
    private var interviewStartTime: Long = 0
    private var timerJob: Job? = null
    private var isEndingInterview: Boolean = false // 防止重复调用endInterview
    private val MAX_INTERVIEW_DURATION_MS = 10 * 60 * 1000L // 10分钟
    private val MIN_INTERVIEW_DURATION_MS = 5 * 60 * 1000L // 5分钟

    private fun isEnglishInterview(): Boolean = interviewLanguage == InterviewLanguage.ENGLISH
    private fun isSimplifiedChinese(): Boolean = InterviewPromptProvider.isSimplifiedChinese(this)
    
    /**
     * 根據面試語言返回對應文字
     * - 英文面試：返回英文
     * - 中文面試（簡體）：返回簡體中文
     * - 中文面試（繁體）：返回繁體中文
     * 
     * 注意：此函數用於動態生成的面試問題文字，這些文字會被 AI 根據語言設定重新生成，
     * 因此不需要使用字串資源。對於 UI 固定文字，請使用 localizedRes()。
     */
    private fun localized(traditional: String, english: String): String =
        if (isEnglishInterview()) english else traditional
    
    /**
     * 根據面試語言和系統語言返回對應文字（支援繁簡體）
     * - 英文面試：返回英文
     * - 中文面試（簡體系統）：返回簡體中文
     * - 中文面試（繁體系統）：返回繁體中文
     */
    private fun localizedChinese(traditional: String, simplified: String, english: String): String =
        when {
            isEnglishInterview() -> english
            isSimplifiedChinese() -> simplified
            else -> traditional
        }
    
    /**
     * 根據面試語言返回字串資源
     * - 英文面試：返回英文字串
     * - 中文面試：返回對應的字串資源（繁體/簡體由系統語言設定決定）
     * 
     * 此函數用於 UI 固定文字，會根據 App 語言設定自動切換繁簡體。
     */
    private fun localizedRes(chineseResId: Int, english: String): String =
        if (isEnglishInterview()) english else getString(chineseResId)

    companion object {
        private const val TAG = "InterviewActivity"
        private const val REQUEST_RECORD_AUDIO_PERMISSION = 200
        private const val REQUEST_CAMERA_PERMISSION = 201
        private const val REQUEST_NOTIFICATION_PERMISSION = 202
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInterviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        interviewMode = intent.getStringExtra("interview_mode")
            ?.let { runCatching { InterviewMode.valueOf(it) }.getOrNull() }
            ?: InterviewMode.TEST

        testDifficulty = intent.getStringExtra("test_difficulty")
            ?.let { runCatching { TestDifficulty.valueOf(it) }.getOrNull() }
            ?: TestDifficulty.MEDIUM

        // 使用向後兼容方法讀取語言設定（舊的 CHINESE 會映射到 MANDARIN）
        interviewLanguage = InterviewLanguage.fromLegacyValue(
            intent.getStringExtra("interview_language")
        )

        sessionLogId = intent.getStringExtra("interview_log_id")
        
        // 根據 interviewLanguage 設定 LanguageMode（用於 STT/TTS 參數）
        _languageMode.value = interviewLanguage.toLanguageMode()

        handleMIUICompatibility()
        initializeServices()
        setupUI()
        observeStates()
        checkPermissions()
    }

    /**
     * 依據當前部分顯示問題
     */
    private fun showQuestionForCurrentPart() {
        val part = partsOrder.getOrNull(currentPartIndex) ?: InterviewPart.ENDING
        val lastAnswer = currentQuestion?.userAnswer?.takeIf { !it.isNullOrBlank() } ?: ""
        when (part) {
            InterviewPart.PART1_INTRO -> {
                addSystemMessage(localizedRes(R.string.interview_part1_intro, "PART 1: Self Introduction & Background"))
                val q = localizedChinese(
                    "請先自我介紹，並簡要說明你的個人背景與學習經歷。",
                    "请先自我介绍，并简要说明你的个人背景与学习经历。",
                    "Please introduce yourself and briefly describe your personal background and academic experience."
                )
                setAndSpeakQuestion(q)
            }
            InterviewPart.PART2_ACADEMIC -> {
                addSystemMessage(localizedRes(R.string.interview_part2_academic, "PART 2: Academic Strengths & Motivation"))
                val survey = userSurvey
                if (survey != null) {
                    lifecycleScope.launch {
                        binding.statusText.text = localizedChinese(
                            "AI正在生成與背景相關的學術動機問題...",
                            "AI正在生成与背景相关的学术动机问题...",
                            "AI is generating an academic motivation question based on your background..."
                        )
                        val result = baiduAIService.generateAcademicMotivationQuestion(survey, lastAnswer)
                        result.onSuccess { q ->
                            setAndSpeakQuestion(q)
                        }.onFailure {
                            setAndSpeakQuestion(
                                localizedChinese(
                                    "請談談你在所選領域的學術優勢與學習動機。",
                                    "请谈谈你在所选领域的学术优势与学习动机。",
                                    "Tell me about your academic strengths and motivation in your chosen field."
                                )
                            )
                        }
                    }
                } else {
                    setAndSpeakQuestion(
                        localizedChinese(
                            "請談談你在所選領域的學術優勢與學習動機。",
                            "请谈谈你在所选领域的学术优势与学习动机。",
                            "Tell me about your academic strengths and motivation in your chosen field."
                        )
                    )
                }
            }
            InterviewPart.PART3_ACTIVITY_LEADERSHIP -> {
                addSystemMessage(localizedRes(R.string.interview_part3_activity, "PART 3: Activities & Leadership"))
                val survey = userSurvey
                if (survey != null) {
                    lifecycleScope.launch {
                        binding.statusText.text = localizedChinese(
                            "AI正在生成關於活動與領導力的問題...",
                            "AI正在生成关于活动与领导力的问题...",
                            "AI is generating a question about your activities and leadership..."
                        )
                        val result = baiduAIService.generateActivityLeadershipQuestion(survey, lastAnswer)
                        result.onSuccess { q ->
                            setAndSpeakQuestion(q)
                        }.onFailure {
                            setAndSpeakQuestion(
                                localizedChinese(
                                    "請分享一次你在活動中展現領導力或合作精神的經驗。",
                                    "请分享一次你在活动中展现领导力或合作精神的经验。",
                                    "Please share a time when you demonstrated leadership or collaboration in an activity."
                                )
                            )
                        }
                    }
                } else {
                    setAndSpeakQuestion(
                        localizedChinese(
                            "請分享一次你在活動中展現領導力或合作精神的經驗。",
                            "请分享一次你在活动中展现领导力或合作精神的经验。",
                            "Please share a time when you demonstrated leadership or collaboration in an activity."
                        )
                    )
                }
            }
            InterviewPart.PART4_CURRENT_AFFAIRS -> {
                addSystemMessage(localizedRes(R.string.interview_part4_current_affairs, "PART 4: Current Affairs & Social Issues"))
                val survey = userSurvey
                if (survey != null) {
                    lifecycleScope.launch {
                        binding.statusText.text = localizedChinese(
                            "AI正在生成與你的領域相關的時事議題問題...",
                            "AI正在生成与你的领域相关的时事议题问题...",
                            "AI is generating a current-affairs question related to your field..."
                        )
                        val result = baiduAIService.generateCurrentAffairsQuestion(survey, lastAnswer)
                        result.onSuccess { q ->
                            setAndSpeakQuestion(q)
                        }.onFailure {
                            setAndSpeakQuestion(
                                localizedChinese(
                                    "請選擇一則近期社會議題，談談你的觀點與理由。",
                                    "请选择一则近期社会议题，谈谈你的观点与理由。",
                                    "Choose a recent social issue and share your perspective and reasoning."
                                )
                            )
                        }
                    }
                } else {
                    setAndSpeakQuestion(
                        localizedChinese(
                            "請選擇一則近期社會議題，談談你的觀點與理由。",
                            "请选择一则近期社会议题，谈谈你的观点与理由。",
                            "Choose a recent social issue and share your perspective and reasoning."
                        )
                    )
                }
            }
            InterviewPart.PART5_PERSONALITY_STRESS -> {
                addSystemMessage(localizedRes(R.string.interview_part5_personality, "PART 5: Personal Traits & Stress Management"))
                val survey = userSurvey
                if (survey != null) {
                    lifecycleScope.launch {
                        binding.statusText.text = localizedChinese(
                            "AI正在生成關於特質與壓力應對的問題...",
                            "AI正在生成关于特质与压力应对的问题...",
                            "AI is generating a question about your traits and stress management..."
                        )
                        val result = baiduAIService.generatePersonalityStressQuestion(survey, lastAnswer)
                        result.onSuccess { q ->
                            setAndSpeakQuestion(q)
                        }.onFailure {
                            setAndSpeakQuestion(
                                localizedChinese(
                                    "遇到壓力與挫折時，你如何調整並恢復表現？",
                                    "遇到压力与挫折时，你如何调整并恢复表现？",
                                    "When facing pressure or setbacks, how do you adjust and recover?"
                                )
                            )
                        }
                    }
                } else {
                    setAndSpeakQuestion(
                        localizedChinese(
                            "遇到壓力與挫折時，你如何調整並恢復表現？",
                            "遇到压力与挫折时，你如何调整并恢复表现？",
                            "When facing pressure or setbacks, how do you adjust and recover?"
                        )
                    )
                }
            }
            InterviewPart.PART6_FUTURE_VALUES -> {
                addSystemMessage(localizedRes(R.string.interview_part6_future, "PART 6: Future Plans & Values"))
                val survey = userSurvey
                if (survey != null) {
                    lifecycleScope.launch {
                        binding.statusText.text = localizedChinese(
                            "AI正在生成關於未來規劃與價值觀的問題...",
                            "AI正在生成关于未来规划与价值观的问题...",
                            "AI is generating a question about your future plans and values..."
                        )
                        val result = baiduAIService.generateFutureValuesQuestion(survey, lastAnswer)
                        result.onSuccess { q ->
                            setAndSpeakQuestion(q)
                        }.onFailure {
                            setAndSpeakQuestion(
                                localizedChinese(
                                    "你的中長期規劃是什麼？請說明你將如何實現。",
                                    "你的中长期规划是什么？请说明你将如何实现。",
                                    "What are your mid- to long-term plans, and how will you achieve them?"
                                )
                            )
                        }
                    }
                } else {
                    setAndSpeakQuestion(
                        localizedChinese(
                            "你的中長期規劃是什麼？請說明你將如何實現。",
                            "你的中长期规划是什么？请说明你将如何实现。",
                            "What are your mid- to long-term plans, and how will you achieve them?"
                        )
                    )
                }
            }
            InterviewPart.PART7_OPEN_SCENARIO -> {
                addSystemMessage(localizedRes(R.string.interview_part7_scenario, "PART 7: Open Scenario & Current Trends"))
                val survey = userSurvey
                if (survey != null) {
                    lifecycleScope.launch {
                        binding.statusText.text = localizedChinese(
                            "AI正在根據你的專業與熱門新聞生成情境題...",
                            "AI正在根据你的专业与热门新闻生成情境题...",
                            "AI is generating a scenario question based on your field and current news..."
                        )
                        val result = baiduAIService.generateTopicalNewsQuestion(survey, lastAnswer)
                        result.onSuccess { q ->
                            setAndSpeakQuestion(q)
                        }.onFailure {
                            setAndSpeakQuestion(
                                localizedChinese(
                                    "結合你所在領域的近期趨勢，談談你會如何應對一個新的挑戰情境。",
                                    "结合你所在领域的近期趋势，谈谈你会如何应对一个新的挑战情境。",
                                    "Considering recent trends in your field, how would you handle a new challenge scenario?"
                                )
                            )
                        }
                    }
                } else {
                    setAndSpeakQuestion(
                        localizedChinese(
                            "結合你所在領域的近期趨勢，談談你會如何應對一個新的挑戰情境。",
                            "结合你所在领域的近期趋势，谈谈你会如何应对一个新的挑战情境。",
                            "Considering recent trends in your field, how would you handle a new challenge scenario?"
                        )
                    )
                }
            }
            InterviewPart.ENDING -> {
                addSystemMessage(localizedRes(R.string.interview_part8_ending, "PART 8: Closing"))
                val closing = localizedRes(
                    R.string.interview_ending_message,
                    "We'll stop here for today. Tap 'End Interview'"
                )
                setAndSpeakQuestion(closing)
            }
        }
    }

    private fun setAndSpeakQuestion(questionText: String) {
        currentQuestion = InterviewQuestion(
            id = java.util.UUID.randomUUID().toString(),
            question = questionText
        )
        rememberAskedQuestion(questionText)
        addConversationEntry(localizedRes(R.string.interview_label_interviewer, "Interviewer"), questionText)
        saveMessageToDb(role = "interviewer", content = questionText)
        binding.statusText.text = localizedRes(
            R.string.interview_status_asking,
            "🎤 The interviewer is asking..."
        )
        // btnStartStop 是 ImageButton，使用圖標
        binding.btnStartStop.setImageResource(R.drawable.ic_mic)
        displayQuestionGuidance(questionText)
        playQuestionWithTTS(questionText)
        isFirstQuestion = false
    }

    private fun proceedToNextPart() {
        if (currentPartIndex < partsOrder.size - 1) {
            currentPartIndex += 1
            showQuestionForCurrentPart()
        }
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
        baiduAIService.setInterviewLanguage(interviewLanguage)
        baiduAIService.setLanguageMode(_languageMode.value) // 設定語言模式
        
        ttsService = TTSService.getInstance(this)
        ttsService.setLanguageMode(_languageMode.value) // 設定 TTS 語言模式
        
        // 初始化表情識別器
        emotionDetector = EmotionDetector(this)
        lifecycleScope.launch(Dispatchers.IO) {
            val initialized = emotionDetector.initialize()
            withContext(Dispatchers.Main) {
                if (initialized) {
                    android.util.Log.d(TAG, "表情識別器初始化成功")
                } else {
                    android.util.Log.w(TAG, "表情識別器初始化失敗")
                }
            }
        }

        // 設置API密鑰
        setupApiKeys()
    }

    /**
     * 設置API密鑰（異步方式，不阻塞主線程）
     */
    private fun setupApiKeys() {
        val appId = getString(R.string.baidu_app_id)
        val apiKey = getString(R.string.baidu_api_key)
        val secretKey = getString(R.string.baidu_secret_key)

        if (appId != "your_app_id_here" && apiKey != "your_api_key_here" && secretKey != "your_secret_key_here") {
            android.util.Log.d("InterviewActivity", "設置百度API密鑰")
            android.util.Log.d("InterviewActivity", "App ID: $appId")
            android.util.Log.d("InterviewActivity", "API Key前10字符: ${apiKey.take(10)}...")
            android.util.Log.d("InterviewActivity", "Secret Key前10字符: ${secretKey.take(10)}...")

            // 使用異步方式設置API密鑰，避免阻塞主線程
            // API密鑰會立即設置到服務中，訪問令牌會在後台異步獲取
            lifecycleScope.launch {
                try {
                    // 先同步設置API密鑰到服務（不涉及網絡請求）
                    baiduAIService.setApiKeys(appId, apiKey, secretKey)
                    ttsService.setApiKeys(appId, apiKey, secretKey)
                    android.util.Log.d("InterviewActivity", "百度API密鑰設置完成")
                } catch (e: Exception) {
                    android.util.Log.e("InterviewActivity", "設置API密鑰失敗: ${e.message}", e)
                }
            }
        } else {
            android.util.Log.w("InterviewActivity", "API密鑰未配置，使用模擬模式")
            android.util.Log.w("InterviewActivity", "請在 strings.xml 中配置 baidu_app_id, baidu_api_key 和 baidu_secret_key")
        }
    }

    /**
     * 狀態監聽與 UI 更新
     */
    private fun observeStates() {
        lifecycleScope.launch {
            recordingState.collect { state ->
                updateUIForState(state)
            }
        }
        
        lifecycleScope.launch {
            languageMode.collect { mode ->
                val languageName = when (mode) {
                    LanguageMode.MANDARIN -> getString(R.string.interview_language_mandarin)
                    LanguageMode.CANTONESE -> getString(R.string.interview_language_cantonese)
                }
                binding.tvLanguageIndicator.text = getString(R.string.interview_language_indicator, languageName)
            }
        }
        
        // EASY 模式：監聽文字確認狀態
        lifecycleScope.launch {
            textReviewState.collect { reviewState ->
                updateTextReviewUI(reviewState)
            }
        }
        
        // 監聽 TTS 播放狀態，播放時禁用錄音按鈕
        lifecycleScope.launch(Dispatchers.Main) {
            ttsService.isSpeaking.collect { isSpeaking ->
                android.util.Log.d("InterviewActivity", "收到 TTS 狀態變化: isSpeaking=$isSpeaking")
                updateRecordButtonForTTS(isSpeaking)
            }
        }
    }
    
    /**
     * 根據錄音狀態更新 UI 可見性與文字
     */
    private fun updateUIForState(state: RecordingState) {
        when (state) {
            RecordingState.IDLE -> {
                // 如果 TTS 正在播放，保持按鈕禁用狀態
                android.util.Log.d("InterviewActivity", "updateUIForState IDLE: isTTSSpeaking=$isTTSSpeaking")
                if (isTTSSpeaking) {
                    binding.btnStartStop.apply {
                        isEnabled = false
                        alpha = 0.5f
                    }
                    android.util.Log.d("InterviewActivity", "IDLE狀態：TTS播放中，按鈕已禁用")
                    binding.statusText.text = localizedRes(R.string.interview_status_tts_speaking, "🔊 Interviewer speaking...")
                } else {
                    binding.btnStartStop.apply {
                        isEnabled = true
                        alpha = 1.0f
                        setImageResource(R.drawable.ic_mic)
                    }
                    val buttonEnabled = binding.btnStartStop.isEnabled
                    android.util.Log.d("InterviewActivity", "IDLE狀態：TTS未播放，按鈕已啟用，isEnabled=$buttonEnabled")
                    binding.statusText.text = localizedRes(R.string.interview_status_idle, "Ready, tap to start recording")
                }
                binding.reviewButtonsGroup.visibility = View.GONE
                binding.textReviewGroup.visibility = View.GONE
                binding.sttRetryGroup.visibility = View.GONE
                binding.conversationText.setBackgroundColor(0xFFFFFFFF.toInt())
            }
            
            RecordingState.RECORDING -> {
                binding.btnStartStop.apply {
                    isEnabled = true
                    setImageResource(R.drawable.ic_stop)
                }
                binding.reviewButtonsGroup.visibility = View.GONE
                binding.textReviewGroup.visibility = View.GONE
                binding.sttRetryGroup.visibility = View.GONE
                binding.statusText.text = localizedRes(R.string.interview_status_recording, "🔴 Recording...")
                binding.conversationText.setBackgroundColor(0xFFFFE0E0.toInt())
            }
            
            RecordingState.REVIEW -> {
                // MEDIUM 模式：顯示錄音預覽按鈕
                binding.btnStartStop.isEnabled = false
                binding.reviewButtonsGroup.visibility = View.VISIBLE
                binding.textReviewGroup.visibility = View.GONE
                binding.sttRetryGroup.visibility = View.GONE
                binding.btnPlayRecording.text = localizedRes(R.string.interview_status_play_recording, "▶️ Play")
                binding.statusText.text = localizedRes(
                    R.string.interview_status_review_complete,
                    "✅ Recording complete. Play, retry, or submit."
                )
                binding.conversationText.setBackgroundColor(0xFFE8F5E8.toInt())
            }
            
            RecordingState.PLAYING -> {
                binding.btnPlayRecording.setText(localizedRes(R.string.interview_status_stop_recording, "⏸️ Stop"))
                binding.sttRetryGroup.visibility = View.GONE
                binding.statusText.text = localizedRes(R.string.interview_status_playing_preview, "🔊 Playing preview...")
            }
            
            RecordingState.STT_LOADING -> {
                // EASY 模式：正在執行 STT
                binding.btnStartStop.isEnabled = false
                binding.reviewButtonsGroup.visibility = View.GONE
                binding.textReviewGroup.visibility = View.GONE
                binding.sttRetryGroup.visibility = View.GONE
                binding.statusText.text = localizedRes(
                    R.string.interview_status_stt_loading,
                    "🔄 Recognizing speech..."
                )
            }
            
            RecordingState.STT_RETRY_PENDING -> {
                // EASY 模式：STT 失敗，等待用戶手動重試
                binding.btnStartStop.isEnabled = false
                binding.reviewButtonsGroup.visibility = View.GONE
                binding.textReviewGroup.visibility = View.GONE
                binding.sttRetryGroup.visibility = View.VISIBLE
                binding.statusText.text = localizedRes(
                    R.string.interview_status_stt_retry_pending,
                    "⏳ Server busy, please retry later"
                )
                binding.conversationText.setBackgroundColor(0xFFFFF3CD.toInt()) // 淡黃色警告背景
            }
            
            RecordingState.TEXT_REVIEW -> {
                // EASY 模式：顯示文字確認 UI
                binding.btnStartStop.isEnabled = false
                binding.reviewButtonsGroup.visibility = View.GONE
                binding.textReviewGroup.visibility = View.VISIBLE
                binding.sttRetryGroup.visibility = View.GONE
                binding.statusText.text = localizedRes(
                    R.string.interview_status_text_review,
                    "📝 Please confirm the recognized text"
                )
                binding.conversationText.setBackgroundColor(0xFFE8F0FF.toInt())
            }
            
            RecordingState.PROCESSING -> {
                binding.btnStartStop.isEnabled = false
                binding.reviewButtonsGroup.visibility = View.GONE
                binding.textReviewGroup.visibility = View.GONE
                binding.sttRetryGroup.visibility = View.GONE
                binding.statusText.text = localizedRes(
                    R.string.interview_status_processing,
                    "⏳ Generating AI response..."
                )
            }
        }
    }
    
    /**
     * EASY 模式：更新文字確認 UI
     */
    private fun updateTextReviewUI(reviewState: TextReviewState?) {
        if (reviewState == null) {
            binding.textReviewGroup.visibility = View.GONE
            return
        }
        
        binding.textReviewGroup.visibility = View.VISIBLE
        binding.tvRecognizedText.text = reviewState.recognizedText
        // btnPlayInTextReview 是 ImageButton，使用圖標切換
        binding.btnPlayInTextReview.setImageResource(
            if (reviewState.isPlaying) R.drawable.ic_pause else R.drawable.ic_play_circle
        )
    }
    
    // TTS 播放狀態追蹤（用於決定是否禁用錄音按鈕）
    private var isTTSSpeaking = false
    
    /**
     * 根據 TTS 播放狀態更新錄音按鈕
     * TTS 播放時禁用錄音按鈕，避免用戶在 AI 說話時開始錄音
     */
    private fun updateRecordButtonForTTS(isSpeaking: Boolean) {
        android.util.Log.d("InterviewActivity", "updateRecordButtonForTTS: isSpeaking=$isSpeaking, currentState=${_recordingState.value}, isTTSSpeaking=$isTTSSpeaking")
        isTTSSpeaking = isSpeaking
        
        if (isSpeaking) {
            // TTS 正在播放，禁用錄音按鈕
            binding.btnStartStop.apply {
                isEnabled = false
                alpha = 0.5f
            }
            android.util.Log.d("InterviewActivity", "TTS播放中，已禁用錄音按鈕")
            binding.statusText.text = localizedRes(
                R.string.interview_status_tts_speaking,
                "🔊 The interviewer is speaking, please wait..."
            )
        } else {
            // TTS 播放完成，恢復按鈕狀態（根據當前錄音狀態）
            android.util.Log.d("InterviewActivity", "TTS播放完成，當前錄音狀態: ${_recordingState.value}, isTTSSpeaking=$isTTSSpeaking")
            // 確保按鈕狀態與當前錄音狀態一致
            updateUIForState(_recordingState.value)
            // 如果狀態是 IDLE，顯示問題完成提示
            if (_recordingState.value == RecordingState.IDLE) {
                binding.statusText.text = localizedRes(
                    R.string.interview_status_question_finished,
                    "✅ Question finished, please start your answer..."
                )
                android.util.Log.d("InterviewActivity", "TTS完成，錄音按鈕應已啟用，isEnabled=${binding.btnStartStop.isEnabled}")
            }
        }
    }
    
    /**
     * 設置UI
     */
    private fun setupUI() {
        // 啟動相機用於表情識別
        startCamera()
        
        binding.apply {
            // ========== 🎯 APEX 統一 Header 設置 ==========
            commonHeader.apply {
                // 顯示返回按鈕
                findViewById<android.widget.ImageButton>(R.id.btnHeaderBack)?.apply {
                    visibility = View.VISIBLE
                    setOnClickListener { onBackPressedDispatcher.onBackPressed() }
                }
                // 設置標題為「模擬面試」
                findViewById<android.widget.TextView>(R.id.tvHeaderTitle)?.text = 
                    localizedRes(R.string.interview_label_mock_interview, "Mock Interview")
                // 顯示副標題
                findViewById<android.widget.TextView>(R.id.tvHeaderSubtitle)?.apply {
                    visibility = View.VISIBLE
                    text = when (interviewMode) {
                        InterviewMode.TEST -> localizedRes(R.string.interview_label_test_mode, "Test Mode")
                        InterviewMode.REAL -> localizedRes(R.string.interview_label_real_mode, "Real Mode")
                    }
                }
            }
            
            // 初始：僅顯示「開始面試」按鈕，控制區隱藏（由佈局控制）
            btnStartInterview.setOnClickListener {
                // 隱藏開始按鈕，顯示控制區和對話卡片
                btnStartInterview.visibility = View.GONE
                controlsGroup.visibility = View.VISIBLE
                conversationCard.visibility = View.VISIBLE
                statusText.text = localizedRes(R.string.interview_status_ready, "Ready to begin")

                // 開始載入資料並啟動面試流程
                loadUserRegistrationDataAndStart()
            }

            // 開始/停止錄音按鈕（改寫邏輯）
            btnStartStop.setOnClickListener {
                when (_recordingState.value) {
                    RecordingState.IDLE -> startRecording()
                    RecordingState.RECORDING -> stopRecording()
                    else -> { /* 其他狀態禁用此按鈕 */ }
                }
            }
            
            // ========== 新增：REVIEW 模式按鈕 ==========
            // ▶️ 試聽按鈕
            btnPlayRecording.setOnClickListener {
                if (_recordingState.value == RecordingState.REVIEW) {
                    playRecordingPreview()
                } else if (_recordingState.value == RecordingState.PLAYING) {
                    stopPlayingPreview()
                }
            }
            
            // 🔄 重錄按鈕
            btnRetryRecording.setOnClickListener {
                retryRecording()
            }
            
            // ✅ 確認提交按鈕
            btnSubmitRecording.setOnClickListener {
                submitRecording()
            }
            
            // ========== EASY 模式：文字確認按鈕 ==========
            // ▶️ 播放錄音（在文字確認時）
            btnPlayInTextReview.setOnClickListener {
                playRecordingInTextReview()
            }
            
            // 🔄 重新錄音（放棄當前識別結果）
            btnRetryInTextReview.setOnClickListener {
                retryFromTextReview()
            }
            
            // ✅ 確認文字並發送
            btnConfirmText.setOnClickListener {
                confirmTextAndSubmit()
            }
            
            // ========== STT 重試按鈕組（QPS 限制時顯示） ==========
            // 🔁 重試識別（使用保留的錄音檔案）
            btnRetrySTT.setOnClickListener {
                retrySTTFromPending()
            }
            
            // 🔄 放棄重試，重新錄音
            btnCancelSTTRetry.setOnClickListener {
                cancelSTTRetryAndRerecord()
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

            // 已移除：面試中TTS設定入口（改由開始介面統一設定）

            conversationText.movementMethod = ScrollingMovementMethod.getInstance()
            secondaryDialogText.movementMethod = ScrollingMovementMethod.getInstance()
            secondaryDialogText.setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> v.parent.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.parent.requestDisallowInterceptTouchEvent(false)
                }
                v.onTouchEvent(event)
            }
            resetSecondaryDialog()

            // 真實模式或測試-困難：隱藏即時建議區域
            if (interviewMode == InterviewMode.REAL || (interviewMode == InterviewMode.TEST && !showRealtimeSuggestions)) {
				secondaryDialogText.text = ""
				secondaryDialogText.visibility = android.view.View.GONE
				suggestionsGroup.visibility = android.view.View.GONE
            } else {
				secondaryDialogText.visibility = android.view.View.VISIBLE
				suggestionsGroup.visibility = android.view.View.VISIBLE
            }
        }
    }

    // 已移除面試中TTS設定對話框（統一至開始介面）

    private fun resetConversationLog(initialMessage: String) {
        conversationEntries.clear()
        addConversationEntry(localizedRes(R.string.interview_label_interviewer, "Interviewer"), initialMessage)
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
        addConversationEntry(localizedRes(R.string.interview_label_system, "System"), message)
        saveMessageToDb(role = "system", content = message)
    }

    private fun addUserMessageWithId(messageId: String, message: String) {
        addConversationEntry(localizedRes(R.string.interview_label_candidate, "You"), message)
        saveMessageToDbWithId(role = "user", content = message, id = messageId)
    }

    private fun addAssistantMessageWithId(messageId: String, message: String) {
        addConversationEntry("AI", message)
        saveMessageToDbWithId(role = "ai", content = message, id = messageId)
    }

    private fun addFeedbackMessage(message: String) {
        addConversationEntry(localizedRes(R.string.interview_label_ai_feedback, "AI Feedback"), message)
        saveMessageToDb(role = "advice", content = message)
    }

    private fun saveMessageToDb(role: String, content: String) {
        val logId = sessionLogId ?: return
        if (content.isBlank()) return
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(this@InterviewActivity)
                db.interviewMessageDao().insert(
                    com.youthcareerguide.core.data.model.InterviewMessage(
                        id = java.util.UUID.randomUUID().toString(),
                        logId = logId,
                        role = role,
                        content = content.trim(),
                        timestamp = System.currentTimeMillis()
                    )
                )
            } catch (_: Exception) {
            }
        }
    }

    private fun saveMessageToDbWithId(role: String, content: String, id: String) {
        val logId = sessionLogId ?: return
        if (content.isBlank()) return
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(this@InterviewActivity)
                db.interviewMessageDao().insert(
                    com.youthcareerguide.core.data.model.InterviewMessage(
                        id = id,
                        logId = logId,
                        role = role,
                        content = content.trim(),
                        timestamp = System.currentTimeMillis()
                    )
                )
            } catch (_: Exception) {
            }
        }
    }

    private fun resetSecondaryDialog() {
        binding.secondaryDialogText.text = localizedRes(
            R.string.interview_secondary_placeholder,
            "Additional suggestions will appear here shortly."
        )
        binding.secondaryDialogText.scrollTo(0, 0)
    }

    private fun displayQuestionGuidance(questionText: String) {
        if (interviewMode != InterviewMode.TEST || testDifficulty != TestDifficulty.EASY || !showRealtimeSuggestions) {
            resetSecondaryDialog()
            return
        }

        questionCoachJob?.cancel()
        binding.secondaryDialogText.text = localizedRes(
            R.string.interview_question_guidance_loading,
            "📝 Generating answer tips for you..."
        )
        binding.secondaryDialogText.scrollTo(0, 0)

        questionCoachJob = lifecycleScope.launch {
            try {
                val result = baiduAIService.generateQuestionCoaching(questionText)
                result.onSuccess { tips ->
                    if (currentQuestion?.question != questionText) return@onSuccess
                    binding.secondaryDialogText.text = tips
                    binding.secondaryDialogText.post { binding.secondaryDialogText.scrollTo(0, 0) }
                    saveSuggestionToDb(type = "REALTIME", content = tips)
                }.onFailure { e ->
                    android.util.Log.w("InterviewActivity", "題目指引生成失敗: ${e.message}")
                    binding.secondaryDialogText.text = localizedRes(
                        R.string.interview_question_tip,
                        "Try: set the scene, share one concrete example, close with what you learned."
                    )
                    binding.secondaryDialogText.post { binding.secondaryDialogText.scrollTo(0, 0) }
                }
            } catch (e: CancellationException) {
                // 任務已取消，忽略
            } catch (e: Exception) {
                android.util.Log.w("InterviewActivity", "題目指引異常: ${e.message}")
                binding.secondaryDialogText.text = localizedRes(
                    R.string.interview_question_tip,
                    "Try: set the scene, share one concrete example, close with what you learned."
                )
                binding.secondaryDialogText.post { binding.secondaryDialogText.scrollTo(0, 0) }
            } finally {
                questionCoachJob = null
            }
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
        // 重置结束标志
        isEndingInterview = false

        lifecycleScope.launch {
            try {
                // 創建新的面試會話
                currentSession = InterviewSession(
                    id = UUID.randomUUID().toString(),
                    startTime = Date()
                )

                // 真实面试模式或測試-困難：啟動計時器
                if (interviewMode == InterviewMode.REAL || (interviewMode == InterviewMode.TEST && testDifficulty == TestDifficulty.HARD)) {
                    interviewStartTime = System.currentTimeMillis()
                    binding.timerText.visibility = android.view.View.VISIBLE
                    startTimer()
                } else {
                    binding.timerText.visibility = android.view.View.GONE
                }

                // 顯示歡迎信息
                showWelcomeMessage()

            } catch (e: Exception) {
                Toast.makeText(this@InterviewActivity, getString(R.string.interview_start_failed, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * 启动计时器（仅真实面试模式）
     */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = lifecycleScope.launch {
            while (true) {
                val elapsed = System.currentTimeMillis() - interviewStartTime
                val remaining = MAX_INTERVIEW_DURATION_MS - elapsed

                if (remaining <= 0) {
                    // 超过10分钟，自动结束面试
                    binding.timerText.text = getString(R.string.interview_timer_up)
                    binding.timerText.setTextColor(ContextCompat.getColor(this@InterviewActivity, com.youthcareerguide.app.R.color.error))

                    // 在主线程显示提示
                    runOnUiThread {
                        Toast.makeText(
                            this@InterviewActivity,
                            R.string.interview_auto_end_message,
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    // 延迟一小段时间让用户看到提示，然后自动结束
                    delay(500)
                    endInterview()
                    break
                } else {
                    val minutes = (remaining / 60000).toInt()
                    val seconds = ((remaining % 60000) / 1000).toInt()
                    val timeText = getString(R.string.interview_timer_format, minutes, seconds)
                    binding.timerText.text = timeText

                    // 根据剩余时间设置颜色
                    if (remaining < 60000) {
                        // 少于1分钟，显示红色警告
                        binding.timerText.setTextColor(ContextCompat.getColor(this@InterviewActivity, com.youthcareerguide.app.R.color.error))
                    } else if (remaining < 2 * 60000) {
                        // 少于2分钟，显示橙色
                        binding.timerText.setTextColor(ContextCompat.getColor(this@InterviewActivity, android.R.color.holo_orange_dark))
                    } else {
                        // 大于2分钟，显示红色（真实面试模式要求）
                        binding.timerText.setTextColor(ContextCompat.getColor(this@InterviewActivity, com.youthcareerguide.app.R.color.error))
                    }
                }

                delay(1000) // 每秒更新一次
            }
        }
    }

    /**
     * 停止计时器
     */
    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    /**
     * 获取面试时长（毫秒）
     */
    private fun getInterviewDuration(): Long {
        return if (interviewStartTime > 0) {
            System.currentTimeMillis() - interviewStartTime
        } else {
            0L
        }
    }

    /**
     * 顯示歡迎信息
     */
    private fun showWelcomeMessage() {
        val welcomeText = localizedRes(
            R.string.interview_welcome,
            "Welcome to the mock interview! I am your AI interviewer. Get ready to answer questions—let's begin."
        )

        resetConversationLog(welcomeText)
        binding.statusText.text = localizedRes(
            R.string.interview_status_speaking,
            "The interviewer is speaking..."
        )

        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放歡迎信息")

                // 使用百度TTS播放歡迎信息
                val result = ttsService.speakWithBaiduTTS(welcomeText, EmotionType.NEUTRAL)

                result.onSuccess {
                    android.util.Log.d("InterviewActivity", "歡迎信息播放成功")
                    // 進入第一部分
                    currentPartIndex = 0
                    showQuestionForCurrentPart()
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "歡迎信息播放失敗: ${error.message}")
                    ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                    // 即使TTS失敗，也進入第一部分
                    currentPartIndex = 0
                    showQuestionForCurrentPart()
                }

            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "歡迎信息異常: ${e.message}")
                ErrorHandler.handleAPIError(this@InterviewActivity, e, showToast = true)
                // 即使TTS失敗，也進入第一部分
                currentPartIndex = 0
                showQuestionForCurrentPart()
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
     * 加載用戶註冊資料並開始面試
     * 只使用 User 數據庫註冊表（包含完整的 grade 等信息）
     */
    private fun loadUserRegistrationDataAndStart() {
        lifecycleScope.launch {
            try {
                // 從數據庫獲取 User 註冊資料
                val userId = UserSession.getCurrentUserId()
                if (userId != null) {
                    val database = AppDatabase.getDatabase(this@InterviewActivity)
                    val userRepository = UserRepositoryImpl(database.userDao())
                    val result = userRepository.getUserById(userId)
                    if (result is com.youthcareerguide.core.common.Result.Success) {
                        val user = result.data
                        userSurvey = convertUserToUserSurvey(user)
                        android.util.Log.d("InterviewActivity", "从数据库加载用户资料: ${userSurvey?.name}")
                    } else {
                        android.util.Log.w("InterviewActivity", "无法从数据库加载用户资料")
                    }
                } else {
                    android.util.Log.w("InterviewActivity", "未找到当前用户ID")
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "加载用户注册资料失败: ${e.message}", e)
            } finally {
                // 无论是否成功加载用户资料，都开始面试
                startInterview()
            }
        }
    }

    /**
     * 將 User 轉換為 UserSurvey
     */
    private fun convertUserToUserSurvey(user: com.youthcareerguide.core.data.model.User): UserSurvey {
        // 根据年级推断教育背景
        val gradeText = when (user.grade) {
            in 1..6 -> "小學${user.grade}年級"
            in 7..9 -> "國中${user.grade - 6}年級"
            in 10..12 -> "高中${user.grade - 9}年級"
            else -> "學生"
        }

        val education = buildString {
            append(gradeText)
            if (user.dreamMajor.isNotEmpty()) {
                append("，目標專業：${user.dreamMajor}")
            }
            if (user.dreamUniversity.isNotEmpty()) {
                append("，目標大學：${user.dreamUniversity}")
            }
        }

        // 根据兴趣推断专业/职业
        val profession = when {
            user.dreamMajor.isNotEmpty() -> user.dreamMajor
            user.interests.isNotEmpty() -> user.interests
            else -> "學生"
        }

        return UserSurvey(
            name = "應試者",
            profession = profession,
            experience = "學生經驗（${gradeText}）",
            education = education,
            skills = user.interests.ifEmpty { "學習能力" },
            targetPosition = if (user.dreamUniversity.isNotEmpty()) {
                "進入${user.dreamUniversity}就讀"
            } else {
                "大學入學"
            },
            companyType = "教育機構",
            interviewType = "大學面試",
            difficulty = "中等",
            focusAreas = buildString {
                if (user.dreamMajor.isNotEmpty()) {
                    append("專業領域：${user.dreamMajor}；")
                }
                if (user.interests.isNotEmpty()) {
                    append("興趣：${user.interests}")
                }
            }.ifEmpty { "學業表現和個人特質" }
        )
    }

    /**
     * 生成並顯示個性化問題
     */
    private fun generateAndShowPersonalizedQuestion() {
        lifecycleScope.launch {
            try {
                binding.statusText.text = localizedChinese(
                    "AI正在生成個性化問題...",
                    "AI正在生成个性化问题...",
                    "AI is generating a personalized question..."
                )
                android.util.Log.d("InterviewActivity", "開始生成個性化問題")

                val result = baiduAIService.generateInitialQuestion(userSurvey!!, interviewMode)

                result.onSuccess { questionText ->
                    android.util.Log.d("InterviewActivity", "個性化問題生成成功: $questionText")

                    currentQuestion = InterviewQuestion(
                        id = UUID.randomUUID().toString(),
                        question = questionText
                    )

                    // 顯示問題（追加到對話，不清空歷史）
                    addConversationEntry(localizedChinese("面試官", "面试官", "Interviewer"), questionText)
                    binding.statusText.text = localizedChinese(
                        "🎤 面試官正在提問...",
                        "🎤 面试官正在提问...",
                        "🎤 The interviewer is asking..."
                    )
                    // btnStartStop 是 ImageButton，使用圖標
                    binding.btnStartStop.setImageResource(R.drawable.ic_mic)
                    displayQuestionGuidance(questionText)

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
     * 顯示預設問題（使用文心4.5T結合用戶註冊表生成）
     */
    private fun showPresetQuestion() {
        lifecycleScope.launch {
            binding.statusText.text = localized(
                "AI 正在生成備用題目...",
                "AI is generating backup questions..."
            )

            // 重試機制：最多重試3次
            var retryCount = 0
            val maxRetries = 3
            var questionText: String? = null

            while (retryCount < maxRetries && questionText.isNullOrBlank()) {
                if (retryCount > 0) {
                    binding.statusText.text = localized(
                        "AI 正在重新生成題目... (${retryCount}/${maxRetries - 1})",
                        "AI is regenerating question... (${retryCount}/${maxRetries - 1})"
                    )
                    delay(1000) // 重試前等待1秒
                }

                val questionResult = baiduAIService.generateFallbackQuestion(
                    userSurvey = userSurvey,
                    askedQuestions = askedQuestionHistory.toList()
                )

                questionResult
                    .onSuccess { text ->
                        if (text.isNotBlank()) {
                            questionText = text
                        } else {
                            retryCount++
                        }
                    }
                    .onFailure { error ->
                        android.util.Log.e("InterviewActivity", "備用題目生成失敗 (嘗試 ${retryCount + 1}/$maxRetries): ${error.message}")
                        retryCount++
                        if (retryCount >= maxRetries) {
                            ErrorHandler.handleAPIError(this@InterviewActivity, error, showToast = true)
                        }
                    }
            }

            if (questionText.isNullOrBlank()) {
                // 所有重試都失敗
                handleQuestionGenerationFailure()
            } else {
                // 成功生成題目
                setAndSpeakQuestion(questionText!!)
            }
        }
    }

    private fun handleQuestionGenerationFailure() {
        binding.statusText.text = localized(
            "AI 暫時無法生成題目，請稍候再試。",
            "AI cannot generate a question right now. Please retry shortly."
        )
        addConversationEntry(
            localized("系統提示", "System"),
            localized(
                "目前 AI 無法提供新的題目，請稍後再嘗試。",
                "AI can't provide a new question at the moment. Please try again soon."
            )
        )
    }

    private fun rememberAskedQuestion(questionText: String) {
        if (questionText.isBlank()) return
        askedQuestionHistory.remove(questionText)
        askedQuestionHistory.addLast(questionText)
        while (askedQuestionHistory.size > 15) {
            askedQuestionHistory.removeFirst()
        }
    }

    /**
     * 開始錄音
     */
    private fun startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, R.string.interview_recording_permission_required, Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // 確保之前的錄音器已釋放
            releaseMediaRecorder()

            // 生成暫存檔案（存放在 cache 目錄）
            currentAudioFile = File.createTempFile(
                "interview_temp_${System.currentTimeMillis()}",
                ".amr",
                cacheDir
            )

            mediaRecorder = MediaRecorder().apply {
                try {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.AMR_NB)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                    setAudioSamplingRate(8000)
                    setOutputFile(currentAudioFile?.absolutePath)

                    prepare()
                    start()

                    android.util.Log.d(TAG, "錄音啟動成功 - 格式: AMR_NB, 采样率: 8kHz")
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "MediaRecorder設置失敗: ${e.message}")
                    throw e
                }
            }

            isRecording = true
            recordingStartTime = System.currentTimeMillis()
            _recordingState.value = RecordingState.RECORDING
            
            addSystemMessage(localizedRes(R.string.interview_status_recording, "Recording in progress—please begin speaking."))
            Toast.makeText(this, R.string.interview_recording_started, Toast.LENGTH_SHORT).show()
            
            android.util.Log.d(TAG, "錄音開始：${currentAudioFile?.absolutePath}")

        } catch (e: Exception) {
            android.util.Log.e(TAG, "錄音啟動失敗: ${e.message}")
            Toast.makeText(this, getString(R.string.interview_status_recording_error), Toast.LENGTH_LONG).show()
            releaseMediaRecorder()
        }
    }

    /**
     * 防止 stopRecording 重複調用的標誌
     * 避免用戶快速連續點擊導致多次觸發 STT 請求
     */
    @Volatile
    private var isStoppingRecording = false
    
    /**
     * 停止錄音
     * 根據難度模式決定後續流程：
     * - EASY: 先執行 STT，顯示文字預覽確認
     * - MEDIUM: 進入錄音預覽模式（試聽/重錄/提交）
     * - HARD/REAL: 直接發送，無預覽機會
     * 
     * 注意：此方法包含防抖機制，防止快速連續點擊導致重複觸發 STT 請求（QPS 限制的常見原因）
     */
    private fun stopRecording() {
        // 防抖：如果正在停止錄音，忽略重複調用
        if (isStoppingRecording) {
            android.util.Log.w(TAG, "stopRecording 已在執行中，忽略重複調用")
            return
        }
        isStoppingRecording = true
        
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false
            
            val recordingDuration = System.currentTimeMillis() - recordingStartTime
            android.util.Log.d(TAG, "錄音結束，時長：${recordingDuration}ms，難度模式：${testDifficulty.name}")
            
            // 檢查檔案是否有效
            val audioFile = currentAudioFile
            if (audioFile?.exists() != true || audioFile.length() < 2000) {
                Toast.makeText(this, R.string.interview_recording_too_short, Toast.LENGTH_LONG).show()
                cleanupTempAudio()
                _recordingState.value = RecordingState.IDLE
                return
            }
            
            // 根據難度模式決定流程
            when {
                // HARD / REAL 模式：無後悔藥，直接發送
                testDifficulty.isHighPressure() -> {
                    android.util.Log.d(TAG, "高壓模式：直接發送錄音到 STT")
                    addSystemMessage(localized(
                        "⚡ 錄音已提交，正在處理...",
                        "⚡ Recording submitted, processing..."
                    ))
                    _recordingState.value = RecordingState.PROCESSING
                    persistAudioFile(audioFile)
                    processRecordingWithSTT(audioFile)
                }
                
                // EASY 模式：先執行 STT，顯示文字預覽
                testDifficulty.requiresTextConfirmation() -> {
                    android.util.Log.d(TAG, "簡單模式：執行 STT 並顯示文字預覽")
                    _recordingState.value = RecordingState.STT_LOADING
                    addSystemMessage(localized(
                        "🔄 正在識別語音...",
                        "🔄 Recognizing speech..."
                    ))
                    processSTTForTextReview(audioFile)
                }
                
                // MEDIUM 模式：顯示錄音預覽
                else -> {
                    android.util.Log.d(TAG, "標準模式：進入錄音預覽")
                    _recordingState.value = RecordingState.REVIEW
                    addSystemMessage(localized(
                        "錄音已完成，請試聽確認",
                        "Recording complete. Please review."
                    ))
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "停止錄音失敗: ${e.message}", e)
            Toast.makeText(this, R.string.interview_status_recording_error, Toast.LENGTH_SHORT).show()
            cleanupTempAudio()
            _recordingState.value = RecordingState.IDLE
        } finally {
            // 重置防抖標誌
            isStoppingRecording = false
        }
    }
    
    /**
     * EASY 模式：執行 STT 並進入文字預覽狀態
     * 
     * 當 STT 因 QPS 限制失敗時，進入 STT_RETRY_PENDING 狀態，
     * 保留錄音檔案並顯示重試按鈕，讓用戶可以手動重試。
     */
    private fun processSTTForTextReview(audioFile: File) {
        lifecycleScope.launch {
            try {
                val audioData = audioFile.readBytes()
                
                // 呼叫 STT（內部已包含自動重試機制）
                val speechResult = baiduAIService.speechToText(audioData)
                
                speechResult.onSuccess { recognizedText ->
                    android.util.Log.d(TAG, "EASY 模式 STT 成功: $recognizedText")
                    
                    // 檢查是否為空識別
                    if (isEmptyRecognitionResult(recognizedText)) {
                        addSystemMessage("⚠️ $recognizedText")
                        binding.statusText.text = localized(
                            "🎤 請重新錄音回答問題",
                            "🎤 Please record your answer again."
                        )
                        _recordingState.value = RecordingState.IDLE
                        cleanupTempAudio()
                        return@onSuccess
                    }
                    
                    // 進入文字預覽狀態
                    _textReviewState.value = TextReviewState(
                        recognizedText = recognizedText,
                        audioFile = audioFile,
                        isPlaying = false
                    )
                    _recordingState.value = RecordingState.TEXT_REVIEW
                    
                    addSystemMessage(localized(
                        "✅ 語音識別完成，請確認以下文字是否正確：",
                        "✅ Speech recognized. Please confirm the text below:"
                    ))
                    
                }.onFailure { error ->
                    android.util.Log.e(TAG, "EASY 模式 STT 失敗: ${error.message}")
                    
                    // 檢查是否為 QPS 限制錯誤
                    val isQPSError = error is BaiduAIService.QPSLimitException
                    
                    if (isQPSError) {
                        // QPS 限制：進入重試等待狀態，保留錄音檔案
                        android.util.Log.w(TAG, "STT QPS 限制，進入重試等待狀態")
                        
                        // 保存當前音頻檔案以供重試
                        _textReviewState.value = TextReviewState(
                            recognizedText = "",
                            audioFile = audioFile,
                            isPlaying = false
                        )
                        _recordingState.value = RecordingState.STT_RETRY_PENDING
                        
                        addSystemMessage(localized(
                            "⏳ 伺服器繁忙，正在排隊中。請點擊「重試」按鈕再次識別。",
                            "⏳ Server is busy. Please tap 'Retry' to try again."
                        ))
                    } else {
                        // 其他錯誤：顯示錯誤訊息並返回 IDLE
                        addSystemMessage(localized(
                            "語音識別失敗: ${error.message}",
                            "Speech recognition failed: ${error.message}"
                        ))
                        binding.statusText.text = localized(
                            "❌ 語音識別失敗，請重新錄音",
                            "❌ Recognition failed, please try again"
                        )
                        _recordingState.value = RecordingState.IDLE
                        cleanupTempAudio()
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "EASY 模式處理失敗: ${e.message}", e)
                Toast.makeText(this@InterviewActivity, localized(
                    "處理失敗: ${e.message}",
                    "Processing failed: ${e.message}"
                ), Toast.LENGTH_LONG).show()
                _recordingState.value = RecordingState.IDLE
                cleanupTempAudio()
            }
        }
    }
    
    /**
     * EASY 模式：STT 重試（從 STT_RETRY_PENDING 狀態觸發）
     * 使用保留的錄音檔案重新執行 STT，無需重新錄音。
     */
    private fun retrySTTFromPending() {
        val reviewState = _textReviewState.value
        val audioFile = reviewState?.audioFile
        
        if (audioFile == null || !audioFile.exists()) {
            android.util.Log.e(TAG, "STT 重試失敗：音頻檔案不存在")
            addSystemMessage(localized(
                "❌ 錄音檔案已遺失，請重新錄音",
                "❌ Recording file lost, please record again"
            ))
            _recordingState.value = RecordingState.IDLE
            _textReviewState.value = null
            return
        }
        
        android.util.Log.d(TAG, "EASY 模式：用戶手動重試 STT")
        _recordingState.value = RecordingState.STT_LOADING
        addSystemMessage(localized(
            "🔄 正在重新識別語音...",
            "🔄 Retrying speech recognition..."
        ))
        
        // 重新執行 STT
        processSTTForTextReview(audioFile)
    }
    
    /**
     * EASY 模式：從 STT_RETRY_PENDING 狀態放棄並重新錄音
     */
    private fun cancelSTTRetryAndRerecord() {
        android.util.Log.d(TAG, "EASY 模式：用戶放棄重試，重新錄音")
        _textReviewState.value = null
        cleanupTempAudio()
        _recordingState.value = RecordingState.IDLE
        addSystemMessage(localizedRes(
            R.string.interview_please_rerecord,
            "🎤 Please record again"
        ))
    }
    
    /**
     * EASY 模式：確認文字並發送到 LLM
     */
    private fun confirmTextAndSubmit() {
        val reviewState = _textReviewState.value ?: return
        val audioFile = reviewState.audioFile ?: return
        
        android.util.Log.d(TAG, "EASY 模式：用戶確認文字，發送到 LLM")
        
        _recordingState.value = RecordingState.PROCESSING
        
        // 持久化音頻檔案
        persistAudioFile(audioFile)
        
        // 直接使用已識別的文字生成 AI 回應（跳過再次 STT）
        lifecycleScope.launch {
            val userMsgId = java.util.UUID.randomUUID().toString()
            addUserMessageWithId(userMsgId, reviewState.recognizedText)
            
            // 關聯音頻與訊息
            linkAudioToMessage(userMsgId)
            
            // 生成 AI 回應
            generateAIResponse(reviewState.recognizedText, EmotionType.NEUTRAL)
        }
        
        // 清理狀態
        _textReviewState.value = null
    }
    
    /**
     * EASY 模式：重新錄音（放棄當前識別結果）
     */
    private fun retryFromTextReview() {
        android.util.Log.d(TAG, "EASY 模式：用戶選擇重新錄音")
        _textReviewState.value = null
        cleanupTempAudio()
        _recordingState.value = RecordingState.IDLE
        addSystemMessage(localizedRes(
            R.string.interview_please_rerecord,
            "🎤 Please record again"
        ))
    }
    
    /**
     * EASY 模式：播放錄音預覽（在文字確認時）
     */
    private fun playRecordingInTextReview() {
        val reviewState = _textReviewState.value ?: return
        val audioFile = reviewState.audioFile ?: return
        
        if (reviewState.isPlaying) {
            // 停止播放
            releaseMediaPlayer()
            _textReviewState.value = reviewState.copy(isPlaying = false)
        } else {
            // 開始播放
            try {
                releaseMediaPlayer()
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(audioFile.absolutePath)
                    setOnCompletionListener {
                        _textReviewState.value = _textReviewState.value?.copy(isPlaying = false)
                    }
                    prepare()
                    start()
                }
                _textReviewState.value = reviewState.copy(isPlaying = true)
            } catch (e: Exception) {
                android.util.Log.e(TAG, "播放失敗: ${e.message}")
                Toast.makeText(this, R.string.interview_playback_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 試聽錄音
     */
    private fun playRecordingPreview() {
        val audioFile = currentAudioFile ?: return
        
        try {
            releaseMediaPlayer()
            
            mediaPlayer = MediaPlayer().apply {
                setDataSource(audioFile.absolutePath)
                setOnCompletionListener {
                    _recordingState.value = RecordingState.REVIEW
                }
                setOnErrorListener { _, what, extra ->
                    android.util.Log.e(TAG, "MediaPlayer 錯誤: what=$what, extra=$extra")
                    Toast.makeText(this@InterviewActivity, "播放失敗", Toast.LENGTH_SHORT).show()
                    _recordingState.value = RecordingState.REVIEW
                    true
                }
                prepare()
                start()
            }
            
            _recordingState.value = RecordingState.PLAYING
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "播放錄音失敗: ${e.message}", e)
            Toast.makeText(this, "無法播放錄音", Toast.LENGTH_SHORT).show()
            _recordingState.value = RecordingState.REVIEW
        }
    }
    
    /**
     * 停止播放預覽
     */
    private fun stopPlayingPreview() {
        releaseMediaPlayer()
        _recordingState.value = RecordingState.REVIEW
    }
    
    /**
     * 重錄（刪除舊檔案，回到 IDLE）
     */
    private fun retryRecording() {
        cleanupTempAudio()
        _recordingState.value = RecordingState.IDLE
        addSystemMessage(localizedRes(R.string.interview_recording_cancelled, "Recording cancelled. Please retry."))
    }
    
    /**
     * 確認提交（上傳到 STT）
     */
    private fun submitRecording() {
        val audioFile = currentAudioFile ?: return
        
        if (!audioFile.exists() || audioFile.length() < 2000) {
            Toast.makeText(this, "錄音檔案無效", Toast.LENGTH_SHORT).show()
            return
        }
        
        _recordingState.value = RecordingState.PROCESSING
        
        // 持久化音頻檔案（從 cache 移到 files 目錄）
        persistAudioFile(audioFile)
        
        // 呼叫 STT 處理
        processRecordingWithSTT(audioFile)
    }
    
    /**
     * 持久化音頻檔案
     */
    private fun persistAudioFile(tempFile: File) {
        val logId = sessionLogId ?: return
        val recordingDuration = System.currentTimeMillis() - recordingStartTime
        try {
            val dir = File(filesDir, "interviews/$logId")
            if (!dir.exists()) dir.mkdirs()
            
            val targetFile = File(dir, "user_${recordingStartTime}.amr")
            tempFile.copyTo(targetFile, overwrite = true)
            
            // 保存到資料庫
            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(this@InterviewActivity)
                db.interviewAudioDao().insert(
                    com.youthcareerguide.core.data.model.InterviewAudio(
                        id = java.util.UUID.randomUUID().toString(),
                        logId = logId,
                        role = "user",
                        filePath = targetFile.absolutePath,
                        startedAt = recordingStartTime,
                        durationMs = recordingDuration,
                        messageId = null
                    )
                )
            }
            
            android.util.Log.d(TAG, "音頻已持久化：${targetFile.absolutePath}")
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "持久化音頻失敗: ${e.message}", e)
        }
    }
    
    /**
     * 處理錄音（STT + AI 回應）
     */
    private fun processRecordingWithSTT(audioFile: File) {
        lifecycleScope.launch {
            try {
                val audioData = audioFile.readBytes()
                
                // 呼叫 STT（已根據 languageMode 自動選擇模型）
                val speechResult = baiduAIService.speechToText(audioData)
                
                speechResult.onSuccess { recognizedText ->
                    android.util.Log.d(TAG, "語音識別成功: $recognizedText")
                    
                    // 檢查是否為空識別
                    if (isEmptyRecognitionResult(recognizedText)) {
                        addSystemMessage("⚠️ $recognizedText")
                        binding.statusText.text = localized(
                            "🎤 請重新錄音回答問題",
                            "🎤 Please record your answer again."
                        )
                        _recordingState.value = RecordingState.IDLE
                        cleanupTempAudio()
                        return@onSuccess
                    }
                    
                    // 正常識別結果
                    val userMsgId = java.util.UUID.randomUUID().toString()
                    addUserMessageWithId(userMsgId, recognizedText)
                    
                    // 關聯音頻與訊息
                    linkAudioToMessage(userMsgId)
                    
                    // 生成 AI 回應
                    generateAIResponse(recognizedText, EmotionType.NEUTRAL)
                    
                }.onFailure { error ->
                    android.util.Log.e(TAG, "語音識別失敗: ${error.message}")
                    addSystemMessage("語音識別失敗: ${error.message}")
                    binding.statusText.text = "❌ 語音識別失敗，請重新錄音"
                    _recordingState.value = RecordingState.IDLE
                    cleanupTempAudio()
                }
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "處理錄音失敗: ${e.message}", e)
                Toast.makeText(this@InterviewActivity, "處理失敗: ${e.message}", Toast.LENGTH_LONG).show()
                _recordingState.value = RecordingState.IDLE
                cleanupTempAudio()
            }
        }
    }

    /**
     * 清理暫存音頻檔案
     */
    private fun cleanupTempAudio() {
        currentAudioFile?.let { file ->
            if (file.exists() && file.parent?.contains("cache") == true) {
                val deleted = file.delete()
                android.util.Log.d(TAG, "暫存檔案刪除${if (deleted) "成功" else "失敗"}: ${file.name}")
            }
        }
        currentAudioFile = null
    }
    
    private fun releaseMediaPlayer() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
    }
    
    private fun isEmptyRecognitionResult(text: String): Boolean {
        return text.contains("请再说一遍") ||
               text.contains("沒有辨識到語音") ||
               text.contains("重新录音") ||
               text.contains("聽唔清楚") ||
               text.contains("冇識別到") ||
               text.contains("Please repeat", ignoreCase = true)
    }
    
    private fun linkAudioToMessage(messageId: String) {
        val logId = sessionLogId ?: return
        if (recordingStartTime > 0) {
            lifecycleScope.launch(Dispatchers.IO) {
                runCatching {
                    AppDatabase.getDatabase(this@InterviewActivity)
                        .interviewAudioDao()
                        .attachMessageIdByStartTime(logId, recordingStartTime, messageId)
                }
            }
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
     * 生成AI回應
     */
    private fun generateAIResponse(userAnswer: String, emotion: EmotionType) {
        lifecycleScope.launch {
            try {
                binding.statusText.text = "🤖 正在生成AI回應..."

                // 測試模式才生成與顯示即時建議；真實模式不生成也不顯示
                if (interviewMode == InterviewMode.TEST) {
                    questionCoachJob?.cancel()
                    lifecycleScope.launch {
                        try {
                            binding.secondaryDialogText.text = "即時建議生成中..."
                            val suggestionResult = baiduAIService.generateRealtimeSuggestions(userAnswer, emotion)
                            suggestionResult.onSuccess { suggestions ->
                                binding.secondaryDialogText.text = suggestions
                                saveSuggestionToDb(type = "REALTIME", content = suggestions)
                            }.onFailure { e ->
                                android.util.Log.w("InterviewActivity", "即時建議生成失敗: ${e.message}")
                                binding.secondaryDialogText.text = "暫無即時建議"
                            }
                        } catch (e: Exception) {
                            android.util.Log.w("InterviewActivity", "即時建議異常: ${e.message}")
                            binding.secondaryDialogText.text = "暫無即時建議"
                        }
                    }
                }

                // 改為流式生成與播放
                binding.statusText.text = "🧠 AI正在構思...（流式）"
                val fullTextBuilder = StringBuilder()
                val uiBuffer = StringBuilder()
                val punctuation = Regex("[。！？!?；;\\n]")

                // 預先產生 AI 訊息ID，讓語音檔關聯到此訊息
                val aiMessageId = java.util.UUID.randomUUID().toString()
                val currentLogId = sessionLogId

                val streamResult = baiduAIService.generateInterviewResponseStream(
                    userAnswer,
                    emotion,
                    emptyList(),
                    onDelta = { delta ->
                        // 主線程更新UI
                        lifecycleScope.launch(Dispatchers.Main) {
                            uiBuffer.append(delta)
                            binding.statusText.text = "🎤 面試官正在說話..."
                        }
                        fullTextBuilder.append(delta)

                        // 分句切塊，邊合成邊播放
                        val segments = mutableListOf<String>()
                        var temp = uiBuffer.toString()
                        var lastIndex = 0
                        punctuation.findAll(temp).forEach { match ->
                            val end = match.range.last + 1
                            val seg = temp.substring(lastIndex, end).trim()
                            if (seg.isNotEmpty()) segments.add(seg)
                            lastIndex = end
                        }
                        if (lastIndex > 0) {
                            // 把已播段落從buffer移除，保留尾巴未完句
                            uiBuffer.delete(0, lastIndex)
                        }

                        // 順序播放每個完整分句（串行鎖保證順序）
                        segments.forEach { seg ->
                            lastSpeakJob = lifecycleScope.launch(Dispatchers.IO) {
                                speakMutex.withLock {
                                    try {
                                        val logId = currentLogId
                                        if (logId != null) {
                                            ttsService.speakWithBaiduTTSSaving(seg, emotion, logId, aiMessageId)
                                        } else {
                                            ttsService.speakWithBaiduTTS(seg, emotion)
                                        }
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        }
                    },
                    onComplete = { finalAll ->
                        lifecycleScope.launch {
                            // 若還有尾巴未播，補播
                            val tail = uiBuffer.toString().trim()
                            if (tail.isNotEmpty()) {
                                lastSpeakJob = lifecycleScope.launch(Dispatchers.IO) {
                                    speakMutex.withLock {
                                        try {
                                            val logId = currentLogId
                                            if (logId != null) {
                                                ttsService.speakWithBaiduTTSSaving(tail, emotion, logId, aiMessageId)
                                            } else {
                                                ttsService.speakWithBaiduTTS(tail, emotion)
                                            }
                                        } catch (_: Exception) {
                                        }
                                    }
                                }
                            }

                            // 等最後一段播放完
                            lastSpeakJob?.join()

                            // 等待所有TTS播放完成（包括建議的播放）
                            // 使用輪詢方式等待，最多等待30秒
                            var waitCount = 0
                            while (ttsService.isSpeaking.value && waitCount < 300) {
                                kotlinx.coroutines.delay(100)
                                waitCount++
                            }

                            // 記錄並結束本輪（用預先分配的訊息ID）
                            addAssistantMessageWithId(aiMessageId, finalAll.trim())
                            currentQuestion = currentQuestion?.copy(
                                userAnswer = userAnswer,
                                aiResponse = com.interviewapp.data.AIResponse(
                                    message = finalAll.trim(),
                                    emotion = emotion,
                                    nextQuestion = "請繼續回答",
                                    feedback = "回答得很好，繼續保持",
                                    isEnding = false
                                ),
                                emotion = emotion
                            )

                            // 所有TTS播放完成後，將狀態轉換回 IDLE，啟用錄音按鈕
                            _recordingState.value = RecordingState.IDLE

                            binding.statusText.text = if (autoProceedToNextQuestionAfterResponse) {
                                proceedToNextPart()
                                "✅ 已切換到下一題"
                            } else {
                                "✅ AI回應播放完成"
                            }
                        }
                    },
                    askFollowUpQuestion = !autoProceedToNextQuestionAfterResponse,
                    mode = interviewMode
                )

                streamResult.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "AI流式回應失敗: ${error.message}")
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

    private fun saveSuggestionToDb(type: String, content: String) {
        val logId = sessionLogId ?: return
        if (content.isBlank()) return
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(this@InterviewActivity)
                db.interviewSuggestionDao().insert(
                    com.youthcareerguide.core.data.model.InterviewSuggestion(
                        id = java.util.UUID.randomUUID().toString(),
                        logId = logId,
                        type = type,
                        content = content.trim(),
                        createdAt = System.currentTimeMillis()
                    )
                )
            } catch (_: Exception) {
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
                    binding.statusText.text = getString(R.string.interview_question_play_complete)
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "問題播放失敗: ${error.message}")
                    binding.statusText.text = getString(R.string.interview_question_play_failed)
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                }

            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放問題異常: ${e.message}")
                binding.statusText.text = getString(R.string.interview_response_play_error)
                Toast.makeText(this@InterviewActivity, "播放問題失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * 播放AI回應
     */
    private fun playAIResponse(response: com.interviewapp.data.AIResponse) {
        binding.statusText.text = getString(R.string.interview_status_speaking)

        lifecycleScope.launch {
            try {
                android.util.Log.d("InterviewActivity", "開始播放AI回應: ${response.message}")

                val result = ttsService.speakWithBaiduTTS(response.message, response.emotion)
                result.onSuccess {
                    android.util.Log.d("InterviewActivity", "AI回應播放成功")
                    if (autoProceedToNextQuestionAfterResponse) {
                        proceedToNextPart()
                        binding.statusText.text = getString(R.string.interview_next_question)
                    } else {
                        binding.statusText.text = getString(R.string.interview_ai_response_complete)
                    }
                }.onFailure { error ->
                    android.util.Log.e("InterviewActivity", "AI回應播放失敗: ${error.message}")
                    binding.statusText.text = getString(R.string.interview_response_play_failed)
                    ErrorHandler.handleTTSError(this@InterviewActivity, error.message ?: "TTS播放失败", showToast = false)
                    // 播放失敗時也遵從同樣策略
                    if (autoProceedToNextQuestionAfterResponse) {
                        proceedToNextPart()
                        binding.statusText.text = getString(R.string.interview_next_question)
                    }
                }

                isSpeaking = true
                // btnPauseResume 是 ImageButton，使用圖標
                binding.btnPauseResume.setImageResource(R.drawable.ic_pause)

            } catch (e: Exception) {
                android.util.Log.e("InterviewActivity", "播放回應異常: ${e.message}")
                binding.statusText.text = getString(R.string.interview_response_play_error)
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
        // btnPauseResume 是 ImageButton，使用圖標
        binding.btnPauseResume.setImageResource(R.drawable.ic_play)
        binding.statusText.text = getString(R.string.interview_speech_paused)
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
     * 從自我介紹文本中嘗試擷取姓名
     * 支援常見句式：
     * - 我叫張三
     * - 我的名字是李四
     * - 我名叫王小明
     * - 我是王小明（會盡量過濾職稱詞）
     * - My name is Alice
     * - I'm Bob / I am Bob
     */
    private fun extractNameFromIntro(text: String): String? {
        val content = text.trim()
        if (content.isEmpty()) return null

        // 常見中文句式
        val patterns = listOf(
            Regex("我叫([\\u4e00-\\u9fa5A-Za-z·•\\s]{2,12})"),
            Regex("我的名字是([\\u4e00-\\u9fa5A-Za-z·•\\s]{2,12})"),
            Regex("我名叫([\\u4e00-\\u9fa5A-Za-z·•\\s]{2,12})"),
            // 避免「我是學生/工程師」這類頭銜，限制為2-6個純中文
            Regex("我是([\\u4e00-\\u9fa5]{2,6})")
        )

        // 英文句式
        val enPatterns = listOf(
            Regex("(?i)my\\s+name\\s+is\\s+([A-Za-z][A-Za-z\\s\\-\\.]{1,30})"),
            Regex("(?i)i\\s*am\\s+([A-Za-z][A-Za-z\\s\\-\\.]{1,30})"),
            Regex("(?i)i'm\\s+([A-Za-z][A-Za-z\\s\\-\\.]{1,30})")
        )

        fun sanitize(candidate: String): String {
            return candidate
                .replace(Regex("[，。、“”\"'!！?？：:；;（）\\(\\)【】\\[\\]]"), "")
                .trim()
        }

        // 先嘗試中文
        for (pattern in patterns) {
            val match = pattern.find(content)
            if (match != null && match.groupValues.size >= 2) {
                val name = sanitize(match.groupValues[1])
                // 過濾明顯不是姓名的詞彙
                val invalidKeywords = listOf("學生", "工程師", "設計師", "老師", "同學", "管理者", "主管", "總監")
                if (name.isNotBlank() && invalidKeywords.none { name.contains(it) }) {
                    return name.take(20)
                }
            }
        }

        // 再嘗試英文
        for (pattern in enPatterns) {
            val match = pattern.find(content)
            if (match != null && match.groupValues.size >= 2) {
                val raw = sanitize(match.groupValues[1])
                // 只取前2-3個單詞當作姓名
                val parts = raw.split(Regex("\\s+")).filter { it.isNotBlank() }
                val limited = parts.take(3).joinToString(" ")
                if (limited.length in 2..30) {
                    return limited
                }
            }
        }

        return null
    }

    /**
     * 結束面試
     */
    private fun endInterview() {
        // 防止重复调用
        if (isEndingInterview) {
            return
        }
        isEndingInterview = true

        lifecycleScope.launch {
            try {
                // 停止计时器
                stopTimer()

                // 停止所有服務
                ttsService.stopSpeaking()

                // 結束錄音
                if (isRecording) {
                    stopRecording()
                }

                // 计算面试时长（仅真实模式）
                val durationMs = if (interviewMode == InterviewMode.REAL) {
                    getInterviewDuration()
                } else {
                    0L
                }

                // 跳轉到總結頁顯示建議與評分
                val intent = android.content.Intent(this@InterviewActivity, FinalSummaryActivity::class.java).apply {
                    putStringArrayListExtra("conversation_entries", ArrayList(conversationEntries))
                    sessionLogId?.let { putExtra("interview_log_id", it) }
                    userSurvey?.let { putExtra("user_survey", it) }
                    putExtra("interview_mode", interviewMode.name)
                    putExtra("interview_language", interviewLanguage.name)
                    if (interviewMode == InterviewMode.REAL) {
                        putExtra("interview_duration_ms", durationMs)
                    }
                }
                startActivity(intent)

                // 可選：結束當前頁
                finish()

            } catch (e: Exception) {
                isEndingInterview = false // 如果出错，重置标志
                Toast.makeText(this@InterviewActivity, getString(R.string.interview_end_failed) + ": ${e.message}", Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this, R.string.interview_all_permissions_granted, Toast.LENGTH_SHORT).show()
                } else {
                    val messageResId = when {
                        deniedPermissions.contains(Manifest.permission.RECORD_AUDIO) ->
                            R.string.interview_audio_permission_required
                        else -> R.string.interview_permission_required
                    }

                    Toast.makeText(this, messageResId, Toast.LENGTH_LONG).show()

                    // 如果錄音權限被拒絕，結束面試
                    if (deniedPermissions.contains(Manifest.permission.RECORD_AUDIO)) {
                        finish()
                    }
                }
            }
        }
    }

    /**
     * 初始化並啟動相機預覽
     */
    private fun startCamera() {
        // 檢查設定中的開關
        val prefs = getSharedPreferences("test_features", MODE_PRIVATE)
        val cameraEnabled = prefs.getBoolean("interview_camera_enabled", true)
        val emotionEnabled = prefs.getBoolean("emotion_recognition_enabled", true)
        
        if (!cameraEnabled) {
            android.util.Log.d(TAG, "面試鏡頭已在設定中關閉")
            binding.cameraPreviewView.visibility = View.GONE
            binding.emotionResultCard.visibility = View.GONE
            return
        }
        
        // 檢查相機權限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.w(TAG, "相機權限未授予")
            return
        }
        
        try {
            val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(this)
            
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    
                    // 設置預覽
                    val preview = androidx.camera.core.Preview.Builder()
                        .build()
                        .also {
                            it.setSurfaceProvider(binding.cameraPreviewView.surfaceProvider)
                        }
                    
                    // 設置圖像分析（用於表情識別）
                    val imageAnalysis = androidx.camera.core.ImageAnalysis.Builder()
                        .setBackpressureStrategy(androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also {
                            it.setAnalyzer(java.util.concurrent.Executors.newSingleThreadExecutor()) { imageProxy ->
                                processImageForEmotion(imageProxy)
                            }
                        }
                    
                    // 選擇前置相機
                    val cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA
                    
                    // 解綁所有用例
                    cameraProvider.unbindAll()
                    
                    // 綁定用例到生命週期
                    cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                    
                    android.util.Log.d(TAG, "相機啟動成功")
                    
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "相機啟動失敗: ${e.message}", e)
                }
            }, ContextCompat.getMainExecutor(this))
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "初始化相機失敗: ${e.message}", e)
        }
    }
    
    /**
     * 處理圖像進行表情識別
     */
    private fun processImageForEmotion(imageProxy: ImageProxy) {
        try {
            // 檢查表情識別開關
            val prefs = getSharedPreferences("test_features", MODE_PRIVATE)
            val emotionEnabled = prefs.getBoolean("emotion_recognition_enabled", true)
            
            if (!emotionEnabled) {
                imageProxy.close()
                // 隱藏表情卡片
                runOnUiThread {
                    binding.emotionResultCard.visibility = View.GONE
                }
                return
            }
            
            // 限制更新頻率
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastEmotionUpdateTime < EMOTION_UPDATE_INTERVAL) {
                imageProxy.close()
                return
            }
            
            // 將 ImageProxy 轉換為 Bitmap
            val bitmap = imageProxyToBitmap(imageProxy)
            
            if (bitmap != null) {
                // 執行表情識別
                emotionDetector.detectEmotion(bitmap) { result ->
                    if (result != null) {
                        lastEmotionUpdateTime = currentTime
                        currentEmotion = result
                        emotionHistory.add(result)
                        
                        // 限制歷史記錄大小
                        if (emotionHistory.size > 100) {
                            emotionHistory.removeAt(0)
                        }
                        
                        // 更新 UI
                        runOnUiThread {
                            updateEmotionUI(result)
                        }
                        
                        // 保存到數據庫
                        saveEmotionToDb(result)
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "表情識別處理失敗: ${e.message}")
        } finally {
            imageProxy.close()
        }
    }
    
    /**
     * 更新表情識別 UI
     */
    private fun updateEmotionUI(result: EmotionDetector.EmotionResult) {
        EmotionUIHelper.updateEmotionUI(this, binding, result, isEnglishInterview())
    }
    
    /**
     * 保存表情數據到數據庫
     */
    private fun saveEmotionToDb(result: EmotionDetector.EmotionResult) {
        val logId = sessionLogId ?: return
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(this@InterviewActivity)
                db.interviewEmotionDao().insert(
                    com.youthcareerguide.core.data.model.InterviewEmotion(
                        id = java.util.UUID.randomUUID().toString(),
                        logId = logId,
                        emotion = result.emotion,
                        emotionEn = result.emotionEn,
                        confidence = result.confidence,
                        timestamp = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                android.util.Log.e(TAG, "保存表情數據失敗: ${e.message}")
            }
        }
    }

    /**
     * 將 ImageProxy 轉換為 Bitmap（修復版本）
     */
    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
        return try {
            val image = imageProxy.image
            if (image == null) {
                android.util.Log.e(TAG, "ImageProxy.image 為 null")
                return null
            }
            
            // 使用 YUV_420_888 格式轉換
            if (imageProxy.format == android.graphics.ImageFormat.YUV_420_888) {
                val yBuffer = image.planes[0].buffer
                val uBuffer = image.planes[1].buffer
                val vBuffer = image.planes[2].buffer
                
                val ySize = yBuffer.remaining()
                val uSize = uBuffer.remaining()
                val vSize = vBuffer.remaining()
                
                val nv21 = ByteArray(ySize + uSize + vSize)
                
                yBuffer.get(nv21, 0, ySize)
                vBuffer.get(nv21, ySize, vSize)
                uBuffer.get(nv21, ySize + vSize, uSize)
                
                val yuvImage = android.graphics.YuvImage(
                    nv21,
                    android.graphics.ImageFormat.NV21,
                    imageProxy.width,
                    imageProxy.height,
                    null
                )
                
                val out = java.io.ByteArrayOutputStream()
                yuvImage.compressToJpeg(
                    android.graphics.Rect(0, 0, imageProxy.width, imageProxy.height),
                    100,
                    out
                )
                
                val imageBytes = out.toByteArray()
                val bitmap = android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                
                // 旋轉圖像以匹配顯示方向
                val matrix = Matrix()
                matrix.postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())
                
                return Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                )
            }
            
            android.util.Log.e(TAG, "不支持的圖像格式: ${imageProxy.format}")
            null
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "ImageProxy 轉換失敗: ${e.message}", e)
            null
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        // 停止计时器
        stopTimer()
        questionCoachJob?.cancel()

        // 停止錄音
        if (isRecording) {
            try {
                mediaRecorder?.stop()
            } catch (e: Exception) {
                android.util.Log.e(TAG, "停止錄音異常: ${e.message}")
            }
        }

        // 釋放資源
        releaseMediaRecorder()
        releaseMediaPlayer()
        cleanupTempAudio()

        // 釋放其他資源
        ttsService.release()
    }
}

