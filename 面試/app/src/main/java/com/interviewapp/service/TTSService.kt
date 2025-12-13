package com.interviewapp.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
// import com.baidu.aip.speech.AipSpeech
import com.interviewapp.data.EmotionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.io.File

/**
 * 文字轉語音服務
 * 整合百度TTS和Android原生TTS
 */
class TTSService private constructor(context: Context) {
    
    private val context: Context
    // private val aipSpeech: AipSpeech
    private var androidTTS: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    
    // TTS設置
    private var speechRate = 1.0f
    private var speechPitch = 1.0f
    private var speechVolume = 1.0f
    private var voiceGender = VoiceGender.FEMALE
    
    // TTS初始化狀態
    private var isTTSReady = false
    private val ttsInitializationCallbacks = mutableListOf<() -> Unit>()
    
    enum class VoiceGender {
        MALE, FEMALE
    }
    
    init {
        this.context = context.applicationContext
        // aipSpeech = AipSpeech.getInstance()
        
        // 初始化Android TTS
        try {
            androidTTS = TextToSpeech(context) { status ->
                android.util.Log.d("TTSService", "TTS初始化回調，狀態: $status")
                when (status) {
                    TextToSpeech.SUCCESS -> {
                        setupAndroidTTS()
                        isTTSReady = true
                        android.util.Log.d("TTSService", "TTS初始化成功")
                        // 執行所有等待的回調
                        ttsInitializationCallbacks.forEach { it() }
                        ttsInitializationCallbacks.clear()
                    }
                    TextToSpeech.ERROR -> {
                        android.util.Log.e("TTSService", "TTS初始化失敗: 通用錯誤")
                        handleTTSInitializationFailure("TTS引擎初始化失敗，可能設備不支持TTS服務")
                    }
                    else -> {
                        android.util.Log.e("TTSService", "TTS初始化失敗: 未知狀態 $status")
                        handleTTSInitializationFailure("TTS初始化失敗，狀態碼: $status")
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("TTSService", "TTS初始化異常: ${e.message}")
            handleTTSInitializationFailure("TTS初始化異常: ${e.message}")
        }
    }
    
    companion object {
        @Volatile
        private var INSTANCE: TTSService? = null
        
        fun getInstance(context: Context): TTSService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TTSService(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * 處理TTS初始化失敗
     */
    private fun handleTTSInitializationFailure(errorMessage: String) {
        android.util.Log.w("TTSService", "TTS初始化失敗，啟用備用模式: $errorMessage")
        // 即使初始化失敗，也標記為準備就緒，使用備用方案（靜默模式）
        isTTSReady = true
        ttsInitializationCallbacks.forEach { it() }
        ttsInitializationCallbacks.clear()
    }
    
    /**
     * 設置API密鑰
     */
    fun setApiKeys(appId: String, apiKey: String, secretKey: String) {
        // 保存API密鑰供後續使用
        // aipSpeech.setAppId(appId)
        // aipSpeech.setApiKey(apiKey)
        // aipSpeech.setSecretKey(secretKey)
    }
    
    /**
     * 等待TTS初始化完成
     */
    suspend fun waitForTTSReady(): Boolean = withContext(Dispatchers.Main) {
        if (isTTSReady) {
            return@withContext true
        }
        
        suspendCancellableCoroutine { continuation ->
            val callback = {
                continuation.resume(true)
            }
            
            if (isTTSReady) {
                continuation.resume(true)
            } else {
                ttsInitializationCallbacks.add(callback)
                continuation.invokeOnCancellation {
                    ttsInitializationCallbacks.remove(callback)
                }
            }
        }
    }
    
    /**
     * 設置TTS參數
     */
    fun setTTSSettings(rate: Float, pitch: Float, volume: Float, gender: VoiceGender) {
        speechRate = rate
        speechPitch = pitch
        speechVolume = volume
        voiceGender = gender
        
        androidTTS?.setSpeechRate(rate)
        androidTTS?.setPitch(pitch)
    }
    
    /**
     * 設置Android TTS
     */
    private fun setupAndroidTTS() {
        androidTTS?.let { tts ->
            try {
                // 首先嘗試設置為中文
                var result = tts.setLanguage(java.util.Locale.CHINESE)
                android.util.Log.d("TTSService", "中文TTS設置結果: $result")
                
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    android.util.Log.w("TTSService", "中文TTS不支持，嘗試其他語言")
                    
                    // 嘗試簡體中文
                    result = tts.setLanguage(java.util.Locale.SIMPLIFIED_CHINESE)
                    android.util.Log.d("TTSService", "簡體中文TTS設置結果: $result")
                    
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        // 嘗試繁體中文
                        result = tts.setLanguage(java.util.Locale.TRADITIONAL_CHINESE)
                        android.util.Log.d("TTSService", "繁體中文TTS設置結果: $result")
                        
                        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                            // 最後使用默認語言
                            result = tts.setLanguage(java.util.Locale.getDefault())
                            android.util.Log.d("TTSService", "默認語言TTS設置結果: $result")
                        }
                    }
                }
                
                // 設置語音參數
                tts.setSpeechRate(speechRate)
                tts.setPitch(speechPitch)
                
                android.util.Log.d("TTSService", "TTS設置完成，語言: ${tts.language}")
                
            } catch (e: Exception) {
                android.util.Log.e("TTSService", "TTS設置異常: ${e.message}")
            }
        }
    }
    
    /**
     * 使用百度TTS合成語音
     */
    suspend fun speakWithBaiduTTS(
        text: String,
        emotion: EmotionType = EmotionType.NEUTRAL
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("TTSService", "開始百度TTS語音合成: $text")
            
            // 獲取百度TTS音頻數據
            val audioData = getBaiduTTSAudio(text, emotion)
            
            if (audioData != null && audioData.isNotEmpty()) {
                android.util.Log.d("TTSService", "百度TTS音頻數據獲取成功，大小: ${audioData.size} bytes")
                // 播放音頻數據
                playAudioData(audioData)
                Result.success(Unit)
            } else {
                android.util.Log.w("TTSService", "百度TTS失敗，無法獲取音頻數據")
                // 如果百度TTS失敗，不再使用Android TTS備用方案，直接拋出異常
                throw Exception("百度TTS無法獲取音頻數據")
            }
        } catch (e: Exception) {
            android.util.Log.e("TTSService", "百度TTS異常: ${e.message}")
            throw e
        }
    }
    
    /**
     * 獲取百度TTS音頻數據
     */
    private suspend fun getBaiduTTSAudio(text: String, emotion: EmotionType): ByteArray? = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("TTSService", "調用百度TTS API")
            
            // 構建請求參數 - 根據百度TTS文檔
            val params = mutableMapOf<String, String>()
            params["tex"] = text
            params["tok"] = getBaiduAccessToken() // 需要實現獲取百度訪問令牌
            params["cuid"] = "interview_app"
            params["ctp"] = "1"
            params["lan"] = "zh"
            
            val userSpeed = mapRateToBaiduParam(speechRate)
            val userPitch = mapPitchToBaiduParam(speechPitch)
            val userVolume = mapVolumeToBaiduParam(speechVolume)
            
            params["spd"] = userSpeed.toString() // 語速
            params["pit"] = userPitch.toString() // 音調
            params["vol"] = userVolume.toString() // 音量
            params["per"] = getBaiduSpeakerId() // 發音人
            params["aue"] = "3" // 音頻格式：3為mp3
            
            // 根據情緒調整參數
            val adjusted = adjustBaiduForEmotion(userSpeed, userPitch, emotion)
            params["spd"] = adjusted.first.toString()
            params["pit"] = adjusted.second.toString()
            
            // 構建URL和請求體 - 根據百度TTS文檔使用POST方式
            val url = URL("https://tsn.baidu.com/text2audio")
            
            // 構建POST請求體
            val postData = params.entries.joinToString("&") { (key, value) ->
                "$key=${java.net.URLEncoder.encode(value, "UTF-8")}"
            }
            
            android.util.Log.d("TTSService", "百度TTS請求URL: $url")
            android.util.Log.d("TTSService", "百度TTS請求參數: $postData")
            
            // 發送HTTP請求
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            // 發送POST數據
            val outputStream = connection.outputStream
            val writer = OutputStreamWriter(outputStream)
            writer.write(postData)
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("TTSService", "百度TTS響應碼: $responseCode")
            
            if (responseCode == 200) {
                val inputStream = connection.inputStream
                val audioData = inputStream.readBytes()
                inputStream.close()
                android.util.Log.d("TTSService", "百度TTS音頻數據獲取成功")
                audioData
            } else {
                android.util.Log.e("TTSService", "百度TTS請求失敗，響應碼: $responseCode")
                null
            }
            
        } catch (e: Exception) {
            android.util.Log.e("TTSService", "百度TTS API調用失敗: ${e.message}")
            null
        }
    }
    
    /**
     * 獲取百度訪問令牌（簡化實現）
     */
    private fun getBaiduAccessToken(): String {
        // 從BaiduAIService獲取訪問令牌
        return try {
            val baiduAIService = BaiduAIService.getInstance(context)
            baiduAIService.getAccessTokenSync()
        } catch (e: Exception) {
            android.util.Log.w("TTSService", "獲取百度訪問令牌失敗: ${e.message}")
            ""
        }
    }

    private fun getBaiduSpeakerId(): String {
        return when (voiceGender) {
            VoiceGender.MALE -> "164"   // 度阿肯-主播男聲
            VoiceGender.FEMALE -> "4140" // 度小新-專業女主播
        }
    }

    private fun mapRateToBaiduParam(rate: Float): Int {
        return ((rate.coerceIn(0f, 2f)) * 5f).roundToInt().coerceIn(0, 15)
    }

    private fun mapPitchToBaiduParam(pitch: Float): Int {
        return ((pitch.coerceIn(0f, 2f)) * 5f).roundToInt().coerceIn(0, 15)
    }

    private fun mapVolumeToBaiduParam(volume: Float): Int {
        return ((volume.coerceIn(0f, 2f)) * 10f).roundToInt().coerceIn(0, 15)
    }

    private fun adjustBaiduForEmotion(speed: Int, pitch: Int, emotion: EmotionType): Pair<Int, Int> {
        val speedRange = 0..15
        val pitchRange = 0..15
        return when (emotion) {
            EmotionType.NERVOUS -> {
                val adjustedSpeed = (speed - 1).coerceIn(speedRange.first, speedRange.last)
                val adjustedPitch = (pitch + 1).coerceIn(pitchRange.first, pitchRange.last)
                adjustedSpeed to adjustedPitch
            }
            EmotionType.EXCITED -> {
                val adjustedSpeed = (speed + 1).coerceIn(speedRange.first, speedRange.last)
                val adjustedPitch = (pitch + 1).coerceIn(pitchRange.first, pitchRange.last)
                adjustedSpeed to adjustedPitch
            }
            else -> speed to pitch
        }
    }
    
    /**
     * 使用Android原生TTS
     */
    suspend fun speakWithAndroidTTS(
        text: String,
        emotion: EmotionType = EmotionType.NEUTRAL
    ): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            // 等待TTS初始化完成
            if (!waitForTTSReady()) {
                android.util.Log.w("TTSService", "TTS未準備就緒，使用備用方案")
                return@withContext Result.success(Unit) // 即使TTS失敗，也返回成功，避免阻塞應用
            }
            
            // 檢查TTS是否可用
            if (androidTTS == null) {
                android.util.Log.w("TTSService", "TTS為null，使用備用方案")
                return@withContext Result.success(Unit)
            }
            
            suspendCancellableCoroutine { continuation ->
                val utteranceId = "tts_${System.currentTimeMillis()}"
                
                val listener = object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        android.util.Log.d("TTSService", "TTS開始播放")
                    }
                    
                    override fun onDone(utteranceId: String?) {
                        android.util.Log.d("TTSService", "TTS播放完成")
                        continuation.resume(Result.success(Unit))
                    }
                    
                    override fun onError(utteranceId: String?) {
                        android.util.Log.e("TTSService", "TTS播放錯誤")
                        // 即使播放失敗，也返回成功，避免阻塞應用
                        continuation.resume(Result.success(Unit))
                    }
                }
                
                try {
                    androidTTS?.setOnUtteranceProgressListener(listener)
                    
                    // 根據情緒調整語音參數
                    adjustTTSForEmotion(emotion)
                    
                    val speakParams = Bundle().apply {
                        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, speechVolume.coerceIn(0f, 1f))
                    }
                    
                    val result = androidTTS?.speak(text, TextToSpeech.QUEUE_FLUSH, speakParams, utteranceId)
                    
                    if (result != TextToSpeech.SUCCESS) {
                        android.util.Log.e("TTSService", "TTS啟動失敗: $result，使用備用方案")
                        continuation.resume(Result.success(Unit))
                    }
                    
                    continuation.invokeOnCancellation {
                        try {
                            androidTTS?.stop()
                        } catch (e: Exception) {
                            android.util.Log.w("TTSService", "停止TTS失敗: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("TTSService", "TTS播放異常: ${e.message}")
                    continuation.resume(Result.success(Unit))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("TTSService", "TTS異常: ${e.message}")
            Result.success(Unit) // 即使異常，也返回成功
        }
    }
    
    /**
     * 根據情緒調整TTS參數
     */
    private fun adjustTTSForEmotion(emotion: EmotionType) {
        val baseRate = speechRate
        val basePitch = speechPitch
        when (emotion) {
            EmotionType.NERVOUS -> {
                androidTTS?.setSpeechRate((baseRate * 0.85f).coerceIn(0.1f, 2.0f)) // 較慢語速
                androidTTS?.setPitch((basePitch * 1.1f).coerceIn(0.5f, 2.0f)) // 較高音調
            }
            EmotionType.EXCITED -> {
                androidTTS?.setSpeechRate((baseRate * 1.15f).coerceIn(0.1f, 2.0f)) // 較快語速
                androidTTS?.setPitch((basePitch * 1.1f).coerceIn(0.5f, 2.0f)) // 稍高音調
            }
            else -> {
                androidTTS?.setSpeechRate(baseRate)
                androidTTS?.setPitch(basePitch)
            }
        }
    }
    
    /**
     * 播放音頻數據
     */
    private fun playAudioData(audioData: ByteArray) {
        try {
            android.util.Log.d("TTSService", "開始播放音頻數據，大小: ${audioData.size} bytes")
            
            // 檢查音頻數據是否有效
            if (audioData.isEmpty()) {
                android.util.Log.e("TTSService", "音頻數據為空，無法播放")
                return
            }
            
            // 检查音频数据格式并处理
            val headerBytes = audioData.take(10).joinToString(" ") { "%02X".format(it) }
            android.util.Log.d("TTSService", "音頻數據頭部: $headerBytes")
            
            // 检查各种音频格式
            val audioFormat = detectAudioFormat(audioData)
            android.util.Log.d("TTSService", "检测到的音频格式: $audioFormat")
            
            // 如果是PCM或其他格式，尝试使用AudioTrack播放
            if (audioFormat == "PCM" || audioFormat == "RAW") {
                try {
                    playPCMAudio(audioData)
                    return
                } catch (e: Exception) {
                    android.util.Log.w("TTSService", "PCM播放失败，尝试其他方式: ${e.message}")
                }
            }
            
            // 創建臨時文件
            val tempFile = File.createTempFile("tts_audio", ".mp3", context.cacheDir)
            tempFile.writeBytes(audioData)
            
            android.util.Log.d("TTSService", "臨時音頻文件創建: ${tempFile.absolutePath}")
            
            // 使用MediaPlayer播放音頻
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                try {
                    setDataSource(tempFile.absolutePath)
                    val volumeLevel = speechVolume.coerceIn(0f, 1f)
                    setVolume(volumeLevel, volumeLevel)
                    
                    setOnPreparedListener { player ->
                        android.util.Log.d("TTSService", "MediaPlayer準備完成，開始播放")
                        try {
                            player.start()
                        } catch (e: Exception) {
                            android.util.Log.e("TTSService", "MediaPlayer啟動失敗: ${e.message}")
                        }
                    }
                    
                    setOnCompletionListener {
                        android.util.Log.d("TTSService", "音頻播放完成")
                        try {
                            tempFile.delete()
                        } catch (e: Exception) {
                            android.util.Log.w("TTSService", "刪除臨時文件失敗: ${e.message}")
                        }
                    }
                    
                    setOnErrorListener { _, what, extra ->
                        android.util.Log.e("TTSService", "音頻播放錯誤: what=$what, extra=$extra")
                        try {
                            tempFile.delete()
                        } catch (e: Exception) {
                            android.util.Log.w("TTSService", "刪除臨時文件失敗: ${e.message}")
                        }
                        false
                    }
                    
                    // 使用異步準備
                    prepareAsync()
                    android.util.Log.d("TTSService", "MediaPlayer異步準備已開始")
                } catch (e: Exception) {
                    android.util.Log.e("TTSService", "MediaPlayer設置失敗: ${e.message}")
                    try {
                        tempFile.delete()
                    } catch (deleteException: Exception) {
                        android.util.Log.w("TTSService", "刪除臨時文件失敗: ${deleteException.message}")
                    }
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("TTSService", "播放音頻數據失敗: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * 检测音频格式
     */
    private fun detectAudioFormat(audioData: ByteArray): String {
        if (audioData.size < 4) return "UNKNOWN"
        
        return when {
            // MP3 格式检测
            (audioData[0] == 0xFF.toByte() && (audioData[1].toInt() and 0xE0) == 0xE0) -> "MP3"
            // ID3 tag (MP3)
            (audioData[0] == 0x49.toByte() && audioData[1] == 0x44.toByte() && audioData[2] == 0x33.toByte()) -> "MP3"
            // WAV 格式检测
            (audioData[0] == 0x52.toByte() && audioData[1] == 0x49.toByte() && 
             audioData[2] == 0x46.toByte() && audioData[3] == 0x46.toByte()) -> "WAV"
            // PCM 或原始音频数据 (通常百度TTS返回这种格式)
            else -> "PCM"
        }
    }
    
    /**
     * 播放PCM音频数据
     */
    private fun playPCMAudio(audioData: ByteArray) {
        try {
            android.util.Log.d("TTSService", "使用AudioTrack播放PCM音频")
            
            val sampleRate = 16000 // 百度TTS默认采样率
            val channelConfig = AudioFormat.CHANNEL_OUT_MONO
            val audioFormat = AudioFormat.ENCODING_PCM_16BIT
            
            val minBufferSize = AudioTrack.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            val bufferSize = maxOf(minBufferSize, audioData.size)
            
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(channelConfig)
                        .setEncoding(audioFormat)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .build()
            
            val volumeLevel = speechVolume.coerceIn(0f, 1f)
            try {
                audioTrack.setVolume(volumeLevel)
            } catch (_: Throwable) {
                audioTrack.setStereoVolume(volumeLevel, volumeLevel)
            }
            
            audioTrack.play()
            audioTrack.write(audioData, 0, audioData.size)
            audioTrack.stop()
            audioTrack.release()
            
            android.util.Log.d("TTSService", "PCM音频播放完成")
            
        } catch (e: Exception) {
            android.util.Log.e("TTSService", "PCM音频播放失败: ${e.message}")
            throw e
        }
    }
    
    /**
     * 停止語音播放
     */
    fun stopSpeaking() {
        try {
            if (isTTSReady) {
                androidTTS?.stop()
            }
        } catch (e: Exception) {
            android.util.Log.w("TTSService", "停止TTS播放失敗: ${e.message}")
        }
        
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
        } catch (e: Exception) {
            android.util.Log.w("TTSService", "停止MediaPlayer失敗: ${e.message}")
        } finally {
            mediaPlayer = null
        }
    }
    
    /**
     * 釋放資源
     */
    fun release() {
        try {
            if (isTTSReady) {
                androidTTS?.shutdown()
            }
        } catch (e: Exception) {
            android.util.Log.w("TTSService", "TTS shutdown失敗: ${e.message}")
        } finally {
            androidTTS = null
            isTTSReady = false
        }
        
        try {
            mediaPlayer?.release()
        } catch (e: Exception) {
            android.util.Log.w("TTSService", "MediaPlayer release失敗: ${e.message}")
        } finally {
            mediaPlayer = null
        }
    }
}
