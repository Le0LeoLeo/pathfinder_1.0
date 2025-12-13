# 🎙️ TTS、SST 和千帆 API 采用方式详解

## 📋 目录

1. [TTS (Text-to-Speech) 文本转语音](#1-tts-text-to-speech-文本转语音)
2. [SST/ASR (Speech-to-Text) 语音转文本](#2-sstasr-speech-to-text-语音转文本)
3. [千帆 API 采用方式](#3-千帆-api-采用方式)

---

## 1. TTS (Text-to-Speech) 文本转语音

### 1.1 概述

TTS 用于将文本转换为语音播放，在面试功能中用于AI提问的语音播放。

### 1.2 技术选型

**使用 Android 原生 TextToSpeech API**

- ✅ 无需第三方SDK
- ✅ 支持中文语音合成
- ✅ 系统级集成，性能稳定
- ✅ 支持多种语言和语音引擎

### 1.3 实现步骤

#### 步骤 1: 添加权限

**文件**: `app/src/main/AndroidManifest.xml`

```xml
<!-- TTS 不需要额外权限，但需要检查引擎可用性 -->
```

#### 步骤 2: 创建 TTS 服务类

**文件**: `app/src/main/java/com/youthcareerguide/app/service/TextToSpeechService.kt`

```kotlin
package com.youthcareerguide.app.service

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

class TextToSpeechService(
    private val context: Context
) : TextToSpeech.OnInitListener {
    
    companion object {
        private const val TAG = "TextToSpeechService"
    }
    
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val pendingUtterances = mutableListOf<String>()
    
    /**
     * 初始化 TTS 引擎
     */
    fun initialize() {
        tts = TextToSpeech(context, this)
    }
    
    /**
     * TTS 初始化回调
     */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // 设置语言为中文
            val result = tts?.setLanguage(Locale.CHINESE)
            
            if (result == TextToSpeech.LANG_MISSING_DATA || 
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "中文语音数据缺失或不支持")
            } else {
                isInitialized = true
                Log.d(TAG, "TTS 初始化成功")
                
                // 播放待播放的语音
                pendingUtterances.forEach { text ->
                    speak(text)
                }
                pendingUtterances.clear()
            }
        } else {
            Log.e(TAG, "TTS 初始化失败")
        }
    }
    
    /**
     * 播放语音
     * @param text 要播放的文本
     * @param queueMode 队列模式（QUEUE_ADD: 添加到队列, QUEUE_FLUSH: 清空队列后播放）
     */
    fun speak(
        text: String,
        queueMode: Int = TextToSpeech.QUEUE_ADD
    ) {
        if (!isInitialized) {
            Log.w(TAG, "TTS 未初始化，添加到待播放队列")
            pendingUtterances.add(text)
            return
        }
        
        tts?.let { engine ->
            // 设置语音参数
            val params = android.os.Bundle().apply {
                // 可以设置音量、语速等参数
            }
            
            // 播放语音
            val result = engine.speak(
                text,
                queueMode,
                params,
                "utterance_${System.currentTimeMillis()}"
            )
            
            if (result == TextToSpeech.ERROR) {
                Log.e(TAG, "语音播放失败: $text")
            } else {
                Log.d(TAG, "开始播放语音: $text")
            }
        }
    }
    
    /**
     * 停止播放
     */
    fun stop() {
        tts?.stop()
        Log.d(TAG, "停止语音播放")
    }
    
    /**
     * 设置语速
     * @param speed 语速 (0.5f - 2.0f, 1.0f 为正常速度)
     */
    fun setSpeechRate(speed: Float) {
        tts?.setSpeechRate(speed)
    }
    
    /**
     * 设置音调
     * @param pitch 音调 (0.5f - 2.0f, 1.0f 为正常音调)
     */
    fun setPitch(pitch: Float) {
        tts?.setPitch(pitch)
    }
    
    /**
     * 设置语音播放监听器
     */
    fun setOnUtteranceProgressListener(listener: UtteranceProgressListener) {
        tts?.setOnUtteranceProgressListener(listener)
    }
    
    /**
     * 释放资源
     */
    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        Log.d(TAG, "TTS 资源已释放")
    }
}
```

#### 步骤 3: 在 Activity 中使用

**文件**: `app/src/main/java/com/youthcareerguide/app/ui/interview/InterviewActivity.kt`

```kotlin
class InterviewActivity : AppCompatActivity() {
    
    private lateinit var ttsService: TextToSpeechService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化 TTS 服务
        ttsService = TextToSpeechService(this)
        ttsService.initialize()
        
        // 设置语速和音调
        ttsService.setSpeechRate(1.0f)  // 正常语速
        ttsService.setPitch(1.0f)       // 正常音调
        
        // 设置播放监听器
        ttsService.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.d(TAG, "语音播放开始")
                // 更新UI：显示"正在播放"状态
            }
            
            override fun onDone(utteranceId: String?) {
                Log.d(TAG, "语音播放完成")
                // 更新UI：隐藏"正在播放"状态
            }
            
            override fun onError(utteranceId: String?) {
                Log.e(TAG, "语音播放出错")
                // 显示错误提示
            }
        })
    }
    
    /**
     * AI 提问时播放语音
     */
    private fun askQuestion(question: String) {
        // 显示问题文本
        binding.tvQuestion.text = question
        
        // 播放语音
        ttsService.speak(question, TextToSpeech.QUEUE_FLUSH)
    }
    
    /**
     * 停止播放
     */
    private fun stopSpeaking() {
        ttsService.stop()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 释放 TTS 资源
        ttsService.release()
    }
}
```

### 1.4 配置说明

#### 语言设置

```kotlin
// 简体中文
tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)

// 繁体中文
tts?.setLanguage(Locale.TRADITIONAL_CHINESE)

// 英文
tts?.setLanguage(Locale.ENGLISH)
```

#### 语速和音调

```kotlin
// 语速范围：0.5f - 2.0f
// 0.5f = 慢速，1.0f = 正常，2.0f = 快速
ttsService.setSpeechRate(1.2f)  // 稍快

// 音调范围：0.5f - 2.0f
// 0.5f = 低音，1.0f = 正常，2.0f = 高音
ttsService.setPitch(1.1f)  // 稍高
```

### 1.5 最佳实践

1. **初始化检查**
   - 在 `onInit` 中检查初始化状态
   - 处理语言数据缺失的情况

2. **队列管理**
   - 使用 `QUEUE_FLUSH` 立即播放新内容
   - 使用 `QUEUE_ADD` 添加到播放队列

3. **资源管理**
   - 在 `onDestroy` 中调用 `release()` 释放资源
   - 避免内存泄漏

4. **错误处理**
   - 监听播放错误
   - 提供降级方案（仅显示文本）

---

## 2. SST/ASR (Speech-to-Text) 语音转文本

### 2.1 概述

SST/ASR 用于将用户的语音转换为文字，在面试功能中用于识别用户的回答。

### 2.2 技术选型

**使用百度语音识别 API**

- ✅ 高准确率的中文识别
- ✅ 支持实时识别
- ✅ 支持离线识别（可选）
- ✅ 支持多种音频格式

### 2.3 实现步骤

#### 步骤 1: 添加依赖和权限

**文件**: `app/build.gradle`

```gradle
dependencies {
    // 百度语音识别 SDK（如果需要）
    // implementation 'com.baidu.speech:speech-sdk:xxx'
    
    // 或者使用 HTTP API（推荐）
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

**文件**: `app/src/main/AndroidManifest.xml`

```xml
<!-- 网络权限 -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- 录音权限 -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

#### 步骤 2: 配置 API Key

**文件**: `local.properties`

```properties
# 百度语音识别 API
BAIDU_ASR_API_KEY=your_baidu_asr_api_key
BAIDU_ASR_SECRET_KEY=your_baidu_asr_secret_key
```

**文件**: `app/build.gradle`

```gradle
android {
    defaultConfig {
        // 从 local.properties 读取 API Key
        def localProps = new Properties()
        def localPropsFile = rootProject.file('local.properties')
        if (localPropsFile.exists()) {
            localProps.load(new FileInputStream(localPropsFile))
            def asrApiKey = localProps.getProperty('BAIDU_ASR_API_KEY', "")
            def asrSecretKey = localProps.getProperty('BAIDU_ASR_SECRET_KEY', "")
            buildConfigField 'String', 'BAIDU_ASR_API_KEY', '"' + asrApiKey + '"'
            buildConfigField 'String', 'BAIDU_ASR_SECRET_KEY', '"' + asrSecretKey + '"'
        }
    }
}
```

#### 步骤 3: 创建语音识别服务

**文件**: `app/src/main/java/com/youthcareerguide/app/service/BaiduASRService.kt`

```kotlin
package com.youthcareerguide.app.service

import android.content.Context
import android.media.MediaRecorder
import android.util.Base64
import android.util.Log
import com.youthcareerguide.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class BaiduASRService(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "BaiduASRService"
        
        // 百度语音识别 API 端点
        private const val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
        private const val ASR_URL = "https://vop.baidu.com/server_api"
        
        // API 配置
        private val API_KEY = BuildConfig.BAIDU_ASR_API_KEY
        private val SECRET_KEY = BuildConfig.BAIDU_ASR_SECRET_KEY
        
        // 音频格式
        private const val AUDIO_FORMAT = "pcm"
        private const val SAMPLE_RATE = 16000  // 16kHz 采样率
        private const val CHANNEL = 1         // 单声道
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    
    private var accessToken: String? = null
    private var tokenExpireTime: Long = 0
    
    /**
     * 获取 Access Token
     */
    private suspend fun getAccessToken(): String = withContext(Dispatchers.IO) {
        // 检查 token 是否过期（提前5分钟刷新）
        val currentTime = System.currentTimeMillis()
        if (accessToken != null && currentTime < tokenExpireTime - 5 * 60 * 1000) {
            return@withContext accessToken!!
        }
        
        val url = "$TOKEN_URL?grant_type=client_credentials&client_id=$API_KEY&client_secret=$SECRET_KEY"
        
        val request = Request.Builder()
            .url(url)
            .post("".toRequestBody("application/json".toMediaType()))
            .build()
        
        try {
            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                accessToken = json.optString("access_token")
                val expiresIn = json.optInt("expires_in", 2592000) // 默认30天
                tokenExpireTime = currentTime + expiresIn * 1000L
                
                Log.d(TAG, "获取 Access Token 成功")
                return@withContext accessToken!!
            } else {
                throw Exception("获取 Token 失败: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "获取 Access Token 异常", e)
            throw e
        }
    }
    
    /**
     * 识别音频文件
     * @param audioFile 音频文件路径
     * @return 识别结果文本
     */
    suspend fun recognizeAudio(audioFile: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 1. 获取 Access Token
            val token = getAccessToken()
            
            // 2. 读取音频文件并转换为 Base64
            val audioBytes = audioFile.readBytes()
            val audioBase64 = Base64.encodeToString(audioBytes, Base64.NO_WRAP)
            
            // 3. 构建请求参数
            val requestBody = JSONObject().apply {
                put("format", AUDIO_FORMAT)
                put("rate", SAMPLE_RATE)
                put("channel", CHANNEL)
                put("cuid", android.provider.Settings.Secure.getString(
                    context.contentResolver,
                    android.provider.Settings.Secure.ANDROID_ID
                ))
                put("len", audioBytes.size)
                put("speech", audioBase64)
                put("token", token)
            }
            
            // 4. 发送识别请求
            val request = Request.Builder()
                .url(ASR_URL)
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()
            
            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                
                if (json.optInt("err_no") == 0) {
                    val resultArray = json.optJSONArray("result")
                    val recognizedText = resultArray?.optString(0) ?: ""
                    
                    Log.d(TAG, "识别成功: $recognizedText")
                    return@withContext Result.success(recognizedText)
                } else {
                    val errorMsg = json.optString("err_msg", "识别失败")
                    Log.e(TAG, "识别失败: $errorMsg")
                    return@withContext Result.failure(Exception(errorMsg))
                }
            } else {
                throw Exception("API 请求失败: ${response.code}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "语音识别异常", e)
            return@withContext Result.failure(e)
        }
    }
    
    /**
     * 实时识别（流式识别）
     * 注意：这需要百度 SDK 支持，或使用 WebSocket
     */
    suspend fun startRealTimeRecognition(
        onResult: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        // 实现实时识别逻辑
        // 可以使用百度 SDK 或 WebSocket 连接
    }
}
```

#### 步骤 4: 录音管理

**文件**: `app/src/main/java/com/youthcareerguide/app/service/AudioRecorderService.kt`

```kotlin
package com.youthcareerguide.app.service

import android.content.Context
import android.media.MediaRecorder
import android.util.Log
import java.io.File
import java.io.IOException

class AudioRecorderService(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "AudioRecorderService"
        private const val AUDIO_SAMPLE_RATE = 16000  // 16kHz
        private const val AUDIO_CHANNEL = 1          // 单声道
        private const val AUDIO_ENCODING = android.media.AudioFormat.ENCODING_PCM_16BIT
    }
    
    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var isRecording = false
    
    /**
     * 开始录音
     * @return 录音文件路径
     */
    fun startRecording(): File? {
        if (isRecording) {
            Log.w(TAG, "已经在录音中")
            return outputFile
        }
        
        try {
            // 创建临时音频文件
            outputFile = File(context.cacheDir, "recording_${System.currentTimeMillis()}.pcm")
            
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.RAW_AMR)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setAudioSamplingRate(AUDIO_SAMPLE_RATE)
                setAudioChannels(AUDIO_CHANNEL)
                setOutputFile(outputFile!!.absolutePath)
                
                prepare()
                start()
            }
            
            isRecording = true
            Log.d(TAG, "开始录音: ${outputFile?.absolutePath}")
            return outputFile
        } catch (e: IOException) {
            Log.e(TAG, "录音启动失败", e)
            release()
            return null
        }
    }
    
    /**
     * 停止录音
     * @return 录音文件
     */
    fun stopRecording(): File? {
        if (!isRecording) {
            Log.w(TAG, "未在录音")
            return null
        }
        
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false
            
            Log.d(TAG, "停止录音: ${outputFile?.absolutePath}")
            return outputFile
        } catch (e: Exception) {
            Log.e(TAG, "停止录音失败", e)
            release()
            return null
        }
    }
    
    /**
     * 释放资源
     */
    fun release() {
        try {
            mediaRecorder?.release()
        } catch (e: Exception) {
            Log.e(TAG, "释放录音器失败", e)
        }
        mediaRecorder = null
        isRecording = false
    }
    
    /**
     * 检查是否正在录音
     */
    fun isRecording(): Boolean = isRecording
}
```

#### 步骤 5: 在 Activity 中使用

**文件**: `app/src/main/java/com/youthcareerguide/app/ui/interview/InterviewActivity.kt`

```kotlin
class InterviewActivity : AppCompatActivity() {
    
    private lateinit var audioRecorder: AudioRecorderService
    private lateinit var asrService: BaiduASRService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化服务
        audioRecorder = AudioRecorderService(this)
        asrService = BaiduASRService(this)
        
        // 请求录音权限
        requestRecordAudioPermission()
    }
    
    /**
     * 开始录音
     */
    private fun startRecording() {
        val audioFile = audioRecorder.startRecording()
        if (audioFile != null) {
            // 更新UI：显示"正在录音"
            binding.btnRecord.text = "录音中..."
        }
    }
    
    /**
     * 停止录音并识别
     */
    private fun stopRecordingAndRecognize() {
        val audioFile = audioRecorder.stopRecording()
        if (audioFile != null) {
            // 更新UI：显示"识别中..."
            binding.btnRecord.text = "识别中..."
            
            // 异步识别
            lifecycleScope.launch {
                val result = asrService.recognizeAudio(audioFile)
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
                }
                
                // 更新UI
                binding.btnRecord.text = "按住说话"
            }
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

### 2.4 配置说明

#### API Key 获取

1. 访问 [百度AI开放平台](https://ai.baidu.com/)
2. 注册并登录
3. 创建应用，选择"语音识别"服务
4. 获取 API Key 和 Secret Key
5. 配置到 `local.properties`

#### 音频格式要求

- **格式**: PCM (推荐) 或 WAV
- **采样率**: 16000 Hz
- **声道**: 单声道
- **编码**: 16-bit PCM

### 2.5 最佳实践

1. **Token 管理**
   - 缓存 Access Token
   - 提前刷新过期 Token
   - 避免频繁请求 Token

2. **音频处理**
   - 使用合适的采样率和格式
   - 控制录音时长
   - 及时释放录音资源

3. **错误处理**
   - 处理网络错误
   - 处理识别失败
   - 提供重试机制

4. **性能优化**
   - 使用协程异步处理
   - 压缩音频文件（如需要）
   - 批量识别优化

---

## 3. 千帆 API 采用方式

### 3.1 概述

千帆 API 是百度的大模型平台，提供强大的 AI 对话能力，支持 Web Search 功能。

### 3.2 技术选型

**使用千帆 API HTTP 接口**

- ✅ 支持多种大模型（ERNIE、DeepSeek等）
- ✅ 支持 Web Search 实时搜索
- ✅ RESTful API，易于集成
- ✅ 支持流式输出

### 3.3 实现步骤

#### 步骤 1: 配置 API Key

**文件**: `local.properties`

```properties
# 百度千帆 API
BAIDU_QIANFAN_API_KEY=your_qianfan_api_key
BAIDU_QIANFAN_SECRET_KEY=your_qianfan_secret_key
```

**文件**: `app/build.gradle`

```gradle
android {
    defaultConfig {
        def localProps = new Properties()
        def localPropsFile = rootProject.file('local.properties')
        if (localPropsFile.exists()) {
            localProps.load(new FileInputStream(localPropsFile))
            def qianfanApiKey = localProps.getProperty('BAIDU_QIANFAN_API_KEY', "")
            def qianfanSecretKey = localProps.getProperty('BAIDU_QIANFAN_SECRET_KEY', "")
            buildConfigField 'String', 'BAIDU_QIANFAN_API_KEY', '"' + qianfanApiKey + '"'
            buildConfigField 'String', 'BAIDU_QIANFAN_SECRET_KEY', '"' + qianfanSecretKey + '"'
        }
    }
}
```

#### 步骤 2: 创建千帆 API 服务

**文件**: `core/data/src/main/java/com/youthcareerguide/core/data/service/QianfanAIService.kt`

```kotlin
package com.youthcareerguide.core.data.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.app.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QianfanAIService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val TAG = "QianfanAIService"
        
        // 千帆 API 端点
        private const val QIANFAN_API_URL = "https://qianfan.baidubce.com/v2/chat/completions"
        
        // 默认模型
        private const val DEFAULT_MODEL = "deepseek-v3.1-250821"
        
        // API Key（从 BuildConfig 读取）
        private val API_KEY = BuildConfig.BAIDU_QIANFAN_API_KEY
        private val SECRET_KEY = BuildConfig.BAIDU_QIANFAN_SECRET_KEY
    }
    
    /**
     * 调用千帆 API
     * @param prompt 提示词
     * @param enableWebSearch 是否启用网络搜索
     * @param model 模型名称（可选）
     * @return AI 响应文本
     */
    suspend fun callQianfanAPI(
        prompt: String,
        enableWebSearch: Boolean = true,
        model: String = DEFAULT_MODEL
    ): Result<String> = withContext(Dispatchers.IO) {
        
        try {
            Log.d(TAG, "🚀 开始调用千帆AI")
            Log.d(TAG, "   提示词: $prompt")
            Log.d(TAG, "   模型: $model")
            Log.d(TAG, "   Web Search: $enableWebSearch")
            
            // 1. 构建请求数据
            val requestData = JSONObject().apply {
                put("model", model)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("temperature", 0.3)  // 降低随机性，提高准确性
                put("max_tokens", 1500)  // 最大输出长度
                put("stream", false)      // 非流式输出
                
                // 启用 Web Search（实时网络搜索）
                if (enableWebSearch) {
                    put("web_search", JSONObject().apply {
                        put("enable", true)
                    })
                }
            }
            
            // 2. 发送 HTTP 请求
            val url = URL(QIANFAN_API_URL)
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $API_KEY")
                doOutput = true
                connectTimeout = 60000   // 连接超时 60 秒
                readTimeout = 120000    // 读取超时 120 秒（Web Search 需要更长时间）
            }
            
            // 3. 写入请求体
            connection.outputStream.use { output ->
                output.write(requestData.toString().toByteArray(Charsets.UTF_8))
            }
            
            Log.d(TAG, "📡 发送千帆API请求...")
            Log.d(TAG, "📤 请求数据: ${requestData.toString().take(200)}...")
            
            // 4. 读取响应
            val responseCode = connection.responseCode
            Log.d(TAG, "📥 响应码: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val responseBody = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                Log.d(TAG, "📄 响应内容: ${responseBody.take(500)}...")
                
                // 5. 解析响应
                val jsonResponse = JSONObject(responseBody)
                val choices = jsonResponse.getJSONArray("choices")
                val firstChoice = choices.getJSONObject(0)
                val message = firstChoice.getJSONObject("message")
                val content = message.getString("content")
                
                Log.d(TAG, "✅ 千帆AI响应: ${content.take(200)}...")
                return@withContext Result.success(content)
            } else {
                // 读取错误响应
                val errorBody = connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                Log.e(TAG, "❌ API 请求失败: $responseCode")
                Log.e(TAG, "   错误详情: $errorBody")
                
                val error = Exception("千帆API请求失败: $responseCode - $errorBody")
                return@withContext Result.failure(error)
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 千帆API调用异常", e)
            return@withContext Result.failure(e)
        }
    }
    
    /**
     * 获取入学信息（带 Web Search）
     * @param universityName 大学名称
     * @param year 年份
     * @return 入学信息响应
     */
    suspend fun getAdmissionInfo(
        universityName: String,
        year: Int
    ): Result<AdmissionInfoResponse> = withContext(Dispatchers.IO) {
        
        try {
            // 构建提示词
            val prompt = """
                请搜索并提供 $universityName ${year}年的入学信息，包括：
                1. 各科目分数要求（语文、数学、英语、综合）
                2. 招生名额（总计、一般名额、特殊招生名额）
                3. 入学要求列表
                4. 热门科系（列出3-5个）
                5. 特殊招生途径
                
                请以JSON格式返回，格式如下：
                {
                  "scoreBreakdown": {
                    "chinese": "分数范围",
                    "math": "分数范围",
                    "english": "分数范围",
                    "comprehensive": "分数范围"
                  },
                  "quota": {
                    "total": 数字,
                    "general": 数字,
                    "special": 数字
                  },
                  "requirements": ["要求1", "要求2", ...],
                  "popularDepartments": ["科系1", "科系2", ...],
                  "specialAdmissions": ["途径1", "途径2", ...]
                }
                
                只返回JSON，不要其他文字。
            """.trimIndent()
            
            // 调用 API（启用 Web Search）
            val result = callQianfanAPI(prompt, enableWebSearch = true)
            
            result.onSuccess { aiResponse ->
                // 解析 JSON 响应
                val parsedResponse = parseAIResponse(aiResponse, universityName, year)
                return@withContext Result.success(parsedResponse)
            }.onFailure { error ->
                return@withContext Result.failure(error)
            }
        } catch (e: Exception) {
            Log.e(TAG, "获取入学信息失败", e)
            return@withContext Result.failure(e)
        }
    }
    
    /**
     * 解析 AI 响应为结构化数据
     */
    private fun parseAIResponse(
        aiResponse: String,
        universityName: String,
        year: Int
    ): AdmissionInfoResponse {
        try {
            // 提取 JSON 部分（AI 可能在前后添加说明文字）
            val jsonStart = aiResponse.indexOf("{")
            val jsonEnd = aiResponse.lastIndexOf("}") + 1
            
            if (jsonStart < 0 || jsonEnd <= jsonStart) {
                throw Exception("无法找到有效的 JSON 数据")
            }
            
            val jsonString = aiResponse.substring(jsonStart, jsonEnd)
            val jsonData = JSONObject(jsonString)
            
            // 解析各个字段
            val scoreBreakdown = jsonData.optJSONObject("scoreBreakdown")?.let {
                ScoreBreakdown(
                    chinese = it.optString("chinese", "待查询"),
                    math = it.optString("math", "待查询"),
                    english = it.optString("english", "待查询"),
                    comprehensive = it.optString("comprehensive", "待查询")
                )
            } ?: ScoreBreakdown()
            
            val quota = jsonData.optJSONObject("quota")?.let {
                Quota(
                    total = it.optInt("total", 0),
                    general = it.optInt("general", 0),
                    special = it.optInt("special", 0)
                )
            } ?: Quota()
            
            val requirements = mutableListOf<String>()
            jsonData.optJSONArray("requirements")?.let { array ->
                for (i in 0 until array.length()) {
                    requirements.add(array.getString(i))
                }
            }
            
            val popularDepartments = mutableListOf<String>()
            jsonData.optJSONArray("popularDepartments")?.let { array ->
                for (i in 0 until array.length()) {
                    popularDepartments.add(array.getString(i))
                }
            }
            
            val specialAdmissions = mutableListOf<String>()
            jsonData.optJSONArray("specialAdmissions")?.let { array ->
                for (i in 0 until array.length()) {
                    specialAdmissions.add(array.getString(i))
                }
            }
            
            return AdmissionInfoResponse(
                universityName = universityName,
                year = year,
                scoreBreakdown = scoreBreakdown,
                quota = quota,
                requirements = requirements,
                popularDepartments = popularDepartments,
                specialAdmissions = specialAdmissions
            )
        } catch (e: Exception) {
            Log.e(TAG, "解析 AI 响应失败", e)
            // 返回默认响应
            return AdmissionInfoResponse(
                universityName = universityName,
                year = year
            )
        }
    }
}

// 数据类定义
data class AdmissionInfoResponse(
    val universityName: String,
    val year: Int,
    val scoreBreakdown: ScoreBreakdown = ScoreBreakdown(),
    val quota: Quota = Quota(),
    val requirements: List<String> = emptyList(),
    val popularDepartments: List<String> = emptyList(),
    val specialAdmissions: List<String> = emptyList()
)

data class ScoreBreakdown(
    val chinese: String = "待查询",
    val math: String = "待查询",
    val english: String = "待查询",
    val comprehensive: String = "待查询"
)

data class Quota(
    val total: Int = 0,
    val general: Int = 0,
    val special: Int = 0
)
```

#### 步骤 3: 使用示例

**文件**: `feature/university/src/main/java/com/youthcareerguide/feature/university/UniversityDetailViewModel.kt`

```kotlin
class UniversityDetailViewModel @Inject constructor(
    private val qianfanService: QianfanAIService
) : ViewModel() {
    
    private val _admissionInfo = MutableStateFlow<AdmissionInfoResponse?>(null)
    val admissionInfo: StateFlow<AdmissionInfoResponse?> = _admissionInfo.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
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

### 3.4 配置说明

#### API Key 获取

1. 访问 [百度千帆控制台](https://console.bce.baidu.com/qianfan/ais/console/applicationConsole/application)
2. 注册并登录
3. 创建应用
4. 获取 API Key 和 Secret Key
5. 配置到 `local.properties`

#### 支持的模型

- `deepseek-v3.1-250821` - DeepSeek 模型（推荐）
- `ernie-4.0-8k` - ERNIE 4.0 模型
- `ernie-3.5-8k` - ERNIE 3.5 模型
- 更多模型请参考千帆文档

#### Web Search 功能

启用 Web Search 后，AI 会实时搜索网络信息，适合获取最新数据：

```kotlin
// 启用 Web Search
qianfanService.callQianfanAPI(
    prompt = "请搜索2024年北京大学入学要求",
    enableWebSearch = true
)
```

### 3.5 最佳实践

1. **提示词设计**
   - 明确指定输出格式（JSON）
   - 提供示例格式
   - 要求只返回 JSON，不要其他文字

2. **错误处理**
   - 处理网络超时（Web Search 需要更长时间）
   - 处理 JSON 解析失败
   - 提供降级方案

3. **性能优化**
   - 使用协程异步调用
   - 缓存常用结果
   - 控制请求频率

4. **成本控制**
   - Web Search 会产生额外费用
   - 合理使用缓存
   - 避免重复请求

---

## 📝 总结

### TTS (文本转语音)
- ✅ 使用 Android 原生 TextToSpeech API
- ✅ 支持中文语音合成
- ✅ 简单易用，无需第三方 SDK

### SST/ASR (语音转文本)
- ✅ 使用百度语音识别 API
- ✅ 高准确率中文识别
- ✅ 支持实时和离线识别

### 千帆 API
- ✅ 百度大模型平台
- ✅ 支持 Web Search 实时搜索
- ✅ RESTful API，易于集成

---

## 🔗 相关文档

- [Android TextToSpeech 文档](https://developer.android.com/reference/android/speech/tts/TextToSpeech)
- [百度语音识别 API 文档](https://ai.baidu.com/ai-doc/SPEECH/Vk38lxily)
- [百度千帆 API 文档](https://cloud.baidu.com/doc/WENXINWORKSHOP/s/clntwmv7t)

---

**最后更新**: 2025-01-XX  
**版本**: 1.0

