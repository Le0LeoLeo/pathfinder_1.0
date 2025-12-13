# TTS、ASR 和千帆 API 使用示例

本文档提供 TTS、ASR 和千帆 API 的实际使用示例。

**注意**：本项目使用 1.0 版本的现有实现，所有服务类位于 `app/src/main/java/com/youthcareerguide/app/interview/service/` 目录下。

## 📋 目录

1. [TTS (Text-to-Speech) 使用示例](#1-tts-text-to-speech-使用示例)
2. [ASR (Speech-to-Text) 使用示例](#2-asr-speech-to-text-使用示例)
3. [千帆 API 使用示例](#3-千帆-api-使用示例)

---

## 1. TTS (Text-to-Speech) 使用示例

### 1.1 基本使用（使用 1.0 版本的 TTSService）

```kotlin
import com.youthcareerguide.app.interview.service.TTSService

class InterviewActivity : AppCompatActivity() {
    
    private lateinit var ttsService: TTSService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化 TTS 服务（单例模式）
        ttsService = TTSService.getInstance(this)
        
        // 等待 TTS 初始化完成
        lifecycleScope.launch {
            val isReady = ttsService.waitForTTSReady()
            if (isReady) {
                Log.d(TAG, "TTS 初始化完成")
            }
        }
        
        // 设置 TTS 参数
        ttsService.setTTSSettings(
            rate = 1.0f,      // 正常语速
            pitch = 1.0f,     // 正常音调
            gender = TTSService.VoiceGender.FEMALE  // 女声
        )
    }
    
    /**
     * AI 提问时播放语音（使用百度 TTS）
     */
    private fun askQuestion(question: String) {
        lifecycleScope.launch {
            // 显示问题文本
            binding.tvQuestion.text = question
            
            // 使用百度 TTS 播放（推荐，音质更好）
            val speechSpeed = 5  // 语速：1-15，5为正常
            val result = ttsService.speakWithBaiduTTS(
                text = question,
                emotion = EmotionType.NEUTRAL,
                speechSpeed = speechSpeed
            )
            
            result.onSuccess { ttsResult ->
                Log.d(TAG, "语音播放成功，时长: ${ttsResult.duration}ms")
            }.onFailure { error ->
                Log.e(TAG, "语音播放失败: ${error.message}")
                // 如果百度 TTS 失败，可以使用 Android 原生 TTS 作为备用
                ttsService.speakWithAndroidTTS(question, EmotionType.NEUTRAL)
            }
        }
    }
    
    /**
     * 使用 Android 原生 TTS（备用方案）
     */
    private fun askQuestionWithAndroidTTS(question: String) {
        lifecycleScope.launch {
            val result = ttsService.speakWithAndroidTTS(
                text = question,
                emotion = EmotionType.NEUTRAL
            )
            result.onSuccess {
                Log.d(TAG, "Android TTS 播放成功")
            }.onFailure { error ->
                Log.e(TAG, "Android TTS 播放失败: ${error.message}")
            }
        }
    }
    
    /**
     * 停止播放
     */
    private fun stopSpeaking() {
        ttsService.stopSpeaking()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // TTSService 是单例，不需要手动释放
        // 但可以停止当前播放
        ttsService.stopSpeaking()
    }
}
```

### 1.2 语言设置

```kotlin
// 在初始化后设置语言
ttsService.setOnInitListener { status ->
    if (status == TextToSpeech.SUCCESS) {
        // 简体中文
        tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
        
        // 繁体中文
        // tts?.setLanguage(Locale.TRADITIONAL_CHINESE)
        
        // 英文
        // tts?.setLanguage(Locale.ENGLISH)
    }
}
```

### 1.3 语速和音调调整

```kotlin
// 语速范围：0.5f - 2.0f
// 0.5f = 慢速，1.0f = 正常，2.0f = 快速
ttsService.setSpeechRate(1.2f)  // 稍快

// 音调范围：0.5f - 2.0f
// 0.5f = 低音，1.0f = 正常，2.0f = 高音
ttsService.setPitch(1.1f)  // 稍高
```

---

## 2. ASR (Speech-to-Text) 使用示例

### 2.1 基本使用（使用 1.0 版本的 BaiduAIService）

```kotlin
import com.youthcareerguide.app.interview.service.BaiduAIService
import android.media.MediaRecorder
import java.io.File

class InterviewActivity : AppCompatActivity() {
    
    private lateinit var baiduAIService: BaiduAIService
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化百度 AI 服务（单例模式）
        baiduAIService = BaiduAIService.getInstance(this)
        
        // 请求录音权限
        requestRecordAudioPermission()
    }
    
    /**
     * 开始录音
     */
    private fun startRecording() {
        try {
            // 创建临时音频文件
            audioFile = File.createTempFile("audio_", ".amr", cacheDir)
            
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.AMR_NB)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(audioFile?.absolutePath)
                
                try {
                    prepare()
                    start()
                    // 更新UI：显示"正在录音"
                    binding.btnRecord.text = "录音中..."
                    Log.d(TAG, "开始录音")
                } catch (e: Exception) {
                    Log.e(TAG, "录音准备失败: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "录音初始化失败: ${e.message}")
        }
    }
    
    /**
     * 停止录音并识别
     */
    private fun stopRecordingAndRecognize() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            
            // 读取音频文件
            val audioData = audioFile?.readBytes()
            if (audioData != null) {
                // 更新UI：显示"识别中..."
                binding.btnRecord.text = "识别中..."
                
                // 异步识别
                lifecycleScope.launch {
                    val result = baiduAIService.speechToText(audioData)
                    result.onSuccess { recognizedText ->
                        // 显示识别结果
                        binding.tvAnswer.text = recognizedText
                        Log.d(TAG, "识别结果: $recognizedText")
                    }.onFailure { error ->
                        // 显示错误
                        Toast.makeText(
                            this@InterviewActivity,
                            "识别失败: ${error.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.e(TAG, "识别失败: ${error.message}")
                    }
                    
                    // 更新UI
                    binding.btnRecord.text = "按住说话"
                    
                    // 删除临时文件
                    audioFile?.delete()
                    audioFile = null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "停止录音失败: ${e.message}")
        }
    }
    
    /**
     * 请求录音权限
     */
    private fun requestRecordAudioPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQUEST_RECORD_AUDIO_PERMISSION
            )
        }
    }
}
```

### 2.2 权限配置

**AndroidManifest.xml**:

```xml
<!-- 网络权限 -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- 录音权限 -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

### 2.3 API Key 配置

**app/src/main/res/values/strings.xml**:

```xml
<string name="baidu_api_key">your_baidu_api_key</string>
<string name="baidu_secret_key">your_baidu_secret_key</string>
```

---

## 3. 千帆 API 使用示例

### 3.1 基本使用（使用 1.0 版本的 BaiduAIService）

```kotlin
import com.youthcareerguide.app.interview.service.BaiduAIService
import com.youthcareerguide.app.interview.data.EmotionType

class InterviewActivity : AppCompatActivity() {
    
    private lateinit var baiduAIService: BaiduAIService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化百度 AI 服务（单例模式）
        baiduAIService = BaiduAIService.getInstance(this)
    }
    
    /**
     * 生成面试AI回应
     */
    private fun generateAIResponse(userInput: String, emotion: EmotionType) {
        lifecycleScope.launch {
            val result = baiduAIService.generateInterviewResponse(
                userInput = userInput,
                emotion = emotion,
                sessionHistory = emptyList(),  // 可以传入历史对话
                user = currentUser  // 可选的用户信息
            )
            
            result.onSuccess { aiResponse ->
                Log.d(TAG, "AI回应: ${aiResponse.message}")
                // 显示AI回应
                binding.tvAIResponse.text = aiResponse.message
                
                // 播放AI回应（使用TTS）
                playAIResponse(aiResponse)
            }.onFailure { error ->
                Log.e(TAG, "生成AI回应失败: ${error.message}")
                Toast.makeText(
                    this@InterviewActivity,
                    "AI回应生成失败: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    /**
     * 生成初始面试问题
     */
    private fun generateInitialQuestion(user: User) {
        lifecycleScope.launch {
            val result = baiduAIService.generateInitialQuestion(user)
            
            result.onSuccess { question ->
                Log.d(TAG, "初始问题: $question")
                // 显示问题
                binding.tvQuestion.text = question
                
                // 播放问题（使用TTS）
                askQuestion(question)
            }.onFailure { error ->
                Log.e(TAG, "生成初始问题失败: ${error.message}")
            }
        }
    }
    
    /**
     * 生成跟进问题
     */
    private fun generateFollowUpQuestion(sessionHistory: List<String>, user: User?) {
        lifecycleScope.launch {
            val result = baiduAIService.generateFollowUpQuestion(
                sessionHistory = sessionHistory,
                user = user,
                difficulty = "中等"  // 可选：简单、中等、困难
            )
            
            result.onSuccess { question ->
                Log.d(TAG, "跟进问题: $question")
                // 显示问题
                binding.tvQuestion.text = question
                
                // 播放问题（使用TTS）
                askQuestion(question)
            }.onFailure { error ->
                Log.e(TAG, "生成跟进问题失败: ${error.message}")
            }
        }
    }
}
```

### 3.2 使用千帆 API 的通用方法（core/data 模块）

如果需要直接调用千帆 API（不通过 BaiduAIService），可以使用 `QianfanAIService`：

```kotlin
import com.youthcareerguide.core.data.service.QianfanAIService

class UniversityDetailViewModel @Inject constructor(
    private val qianfanService: QianfanAIService
) : ViewModel() {
    
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    /**
     * 调用千帆AI
     */
    fun callAI(prompt: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            val result = qianfanService.callQianfanAPI(
                prompt = prompt,
                enableWebSearch = true,  // 启用网络搜索
                model = "ERNIE-4.5-Turbo"  // 可选，默认使用ERNIE-4.5-Turbo
            )
            
            result.onSuccess { response ->
                _aiResponse.value = response
                Log.d(TAG, "千帆AI响应: $response")
            }.onFailure { error ->
                Log.e(TAG, "千帆AI调用失败", error)
                // 显示错误提示
            }
            
            _isLoading.value = false
        }
    }
}
```

### 3.3 获取入学信息（使用 core/data 模块的 QianfanAIService）

```kotlin
import com.youthcareerguide.core.data.service.QianfanAIService

class UniversityDetailViewModel @Inject constructor(
    private val qianfanService: QianfanAIService
) : ViewModel() {
    
    /**
     * 获取入学信息
     */
    fun fetchAdmissionInfo(universityName: String, year: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            
            val result = qianfanService.getAdmissionInfo(universityName, year)
            
            result.onSuccess { info ->
                _admissionInfo.value = info
                Log.d(TAG, "获取入学信息成功: ${info.universityName}")
            }.onFailure { error ->
                Log.e(TAG, "获取入学信息失败", error)
                // 显示错误提示
            }
            
            _isLoading.value = false
        }
    }
}
```

### 3.4 API Key 配置

**app/src/main/res/values/strings.xml**:

```xml
<!-- 百度 AI 服务（用于语音识别和TTS） -->
<string name="baidu_app_id">your_baidu_app_id</string>
<string name="baidu_api_key">your_baidu_api_key</string>
<string name="baidu_secret_key">your_baidu_secret_key</string>

<!-- 千帆 API（用于AI对话） -->
<string name="qianfan_api_key">your_qianfan_api_key</string>
<string name="qianfan_secret_key">your_qianfan_secret_key</string>

<!-- DeepSeek API（备用AI服务） -->
<string name="deepseek_api_key">your_deepseek_api_key</string>
```

**或者使用 local.properties 配置（推荐，更安全）**:

```properties
# 在 local.properties 中配置（不会提交到 Git）
BAIDU_QIANFAN_API_KEY=your_qianfan_api_key
BAIDU_QIANFAN_SECRET_KEY=your_qianfan_secret_key
DEEPSEEK_API_KEY=your_deepseek_api_key
```

### 3.5 支持的模型

```kotlin
// ERNIE 4.5 Turbo 模型（推荐，默认）
qianfanService.callQianfanAPI(
    prompt = "你的问题",
    model = "ERNIE-4.5-Turbo"
)

// ERNIE 4.0 模型
qianfanService.callQianfanAPI(
    prompt = "你的问题",
    model = "ernie-4.0-8k"
)

// DeepSeek 模型（备用）
qianfanService.callQianfanAPI(
    prompt = "你的问题",
    model = "deepseek-v3.1-250821"  // 备用模型，主模型为 ERNIE-4.5-Turbo
)

// ERNIE 3.5 模型
qianfanService.callQianfanAPI(
    prompt = "你的问题",
    model = "ernie-3.5-8k"
)
```

### 3.6 Web Search 功能

启用 Web Search 后，AI 会实时搜索网络信息，适合获取最新数据：

```kotlin
// 启用 Web Search（推荐用于获取实时数据）
qianfanService.callQianfanAPI(
    prompt = "请搜索2024年北京大学入学要求",
    enableWebSearch = true
)

// 禁用 Web Search（仅使用模型知识库）
qianfanService.callQianfanAPI(
    prompt = "请解释什么是机器学习",
    enableWebSearch = false
)
```

---

## 📝 完整示例：面试功能集成（使用 1.0 版本实现）

```kotlin
import com.youthcareerguide.app.interview.service.BaiduAIService
import com.youthcareerguide.app.interview.service.TTSService
import com.youthcareerguide.app.interview.data.EmotionType
import android.media.MediaRecorder
import java.io.File

class InterviewActivity : AppCompatActivity() {
    
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var ttsService: TTSService
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    private val sessionHistory = mutableListOf<String>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化所有服务（都是单例模式）
        baiduAIService = BaiduAIService.getInstance(this)
        ttsService = TTSService.getInstance(this)
        
        // 等待 TTS 初始化
        lifecycleScope.launch {
            ttsService.waitForTTSReady()
        }
    }
    
    /**
     * 完整的面试流程
     */
    private fun conductInterview(user: User) {
        lifecycleScope.launch {
            // 1. 生成初始面试问题
            val questionResult = baiduAIService.generateInitialQuestion(user)
            
            questionResult.onSuccess { question ->
                // 2. 显示问题
                binding.tvQuestion.text = question
                
                // 3. 播放问题语音（TTS）
                val speechSpeed = 5
                ttsService.speakWithBaiduTTS(question, EmotionType.NEUTRAL, speechSpeed)
                    .onSuccess {
                        Log.d(TAG, "问题播放完成")
                        // 4. 开始录音，等待用户回答
                        startRecording()
                    }
            }
        }
    }
    
    /**
     * 处理用户回答
     */
    private fun processAnswer() {
        lifecycleScope.launch {
            // 1. 停止录音
            stopRecording()
            
            // 2. 读取音频数据
            val audioData = audioFile?.readBytes()
            if (audioData != null) {
                // 3. 语音识别（ASR）
                val recognitionResult = baiduAIService.speechToText(audioData)
                
                recognitionResult.onSuccess { answer ->
                    Log.d(TAG, "识别结果: $answer")
                    
                    // 添加到历史记录
                    sessionHistory.add("用户回答：$answer")
                    
                    // 4. 检测情绪
                    val emotionResult = baiduAIService.detectEmotion(answer)
                    val emotion = emotionResult.getOrElse { EmotionType.NEUTRAL }
                    
                    // 5. 生成AI回应
                    val aiResponseResult = baiduAIService.generateInterviewResponse(
                        userInput = answer,
                        emotion = emotion,
                        sessionHistory = sessionHistory,
                        user = currentUser
                    )
                    
                    aiResponseResult.onSuccess { aiResponse ->
                        // 6. 播放AI回应（TTS）
                        val speechSpeed = 5
                        ttsService.speakWithBaiduTTS(
                            aiResponse.message,
                            aiResponse.emotion,
                            speechSpeed
                        ).onSuccess {
                            // 7. 生成下一个问题
                            generateNextQuestion()
                        }
                    }
                }
            }
        }
    }
    
    /**
     * 生成下一个问题
     */
    private fun generateNextQuestion() {
        lifecycleScope.launch {
            val questionResult = baiduAIService.generateFollowUpQuestion(
                sessionHistory = sessionHistory,
                user = currentUser,
                difficulty = "中等"
            )
            
            questionResult.onSuccess { question ->
                binding.tvQuestion.text = question
                sessionHistory.add("面试官：$question")
                
                // 播放问题
                val speechSpeed = 5
                ttsService.speakWithBaiduTTS(question, EmotionType.NEUTRAL, speechSpeed)
            }
        }
    }
    
    /**
     * 开始录音
     */
    private fun startRecording() {
        try {
            audioFile = File.createTempFile("audio_", ".amr", cacheDir)
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.AMR_NB)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(audioFile?.absolutePath)
                prepare()
                start()
            }
        } catch (e: Exception) {
            Log.e(TAG, "录音失败: ${e.message}")
        }
    }
    
    /**
     * 停止录音
     */
    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
        } catch (e: Exception) {
            Log.e(TAG, "停止录音失败: ${e.message}")
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 停止录音
        stopRecording()
        // 停止TTS播放
        ttsService.stopSpeaking()
        // 删除临时文件
        audioFile?.delete()
    }
}
```

---

## 📁 文件位置

1.0 版本的服务类位于以下位置：

- **TTS 服务**: `app/src/main/java/com/youthcareerguide/app/interview/service/TTSService.kt`
- **ASR 服务**: `app/src/main/java/com/youthcareerguide/app/interview/service/BaiduAIService.kt`
  - `speechToText()` - 语音识别方法
- **千帆 API 服务**: 
  - 面试模块：`app/src/main/java/com/youthcareerguide/app/interview/service/BaiduAIService.kt`
    - `callQianfanAPI()` - 内部调用千帆API
    - `generateInterviewResponse()` - 生成面试回应
    - `generateInitialQuestion()` - 生成初始问题
    - `generateFollowUpQuestion()` - 生成跟进问题
  - 数据模块：`core/data/src/main/java/com/youthcareerguide/core/data/service/QianfanAIService.kt`
    - `callQianfanAPI()` - 通用千帆API调用方法
    - `getAdmissionInfo()` - 获取入学信息

## 🔗 相关文档

- [TTS、SST 和千帆 API 采用方式详解](./TTS_SST_千帆API采用方式详解.md)
- [Android TextToSpeech 文档](https://developer.android.com/reference/android/speech/tts/TextToSpeech)
- [百度语音识别 API 文档](https://ai.baidu.com/ai-doc/SPEECH/Vk38lxily)
- [百度千帆 API 文档](https://cloud.baidu.com/doc/WENXINWORKSHOP/s/clntwmv7t)

---

**最后更新**: 2025-01-XX  
**版本**: 1.0（使用现有实现）

