package com.youthcareerguide.app.interview.service

import android.content.Context
import com.youthcareerguide.app.interview.data.EmotionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 情緒檢測服務
 * 整合多種情緒檢測方式，包括JavaScript模型
 */
class EmotionDetectionService private constructor(context: Context) {
    
    private val context: Context
    private var isDetecting = false
    private val jsEmotionService: JavaScriptEmotionDetectionService
    
    init {
        this.context = context.applicationContext
        this.jsEmotionService = JavaScriptEmotionDetectionService.getInstance(context)
    }
    
    companion object {
        @Volatile
        private var INSTANCE: EmotionDetectionService? = null
        
        fun getInstance(context: Context): EmotionDetectionService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: EmotionDetectionService(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * 開始情緒檢測
     */
    suspend fun startEmotionDetection() {
        isDetecting = true
        // 初始化JavaScript情緒檢測服務
        jsEmotionService.initialize()
    }
    
    /**
     * 停止情緒檢測
     */
    fun stopEmotionDetection() {
        isDetecting = false
        // 清理JavaScript服務資源
        jsEmotionService.cleanup()
    }
    
    /**
     * 檢測文本情緒
     */
    suspend fun detectTextEmotion(text: String): Result<EmotionType> = withContext(Dispatchers.IO) {
        try {
            if (!isDetecting) {
                return@withContext Result.success(EmotionType.NEUTRAL)
            }
            
            // 簡單的關鍵詞檢測
            val emotion = analyzeTextEmotion(text)
            Result.success(emotion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 分析文本情緒
     */
    private fun analyzeTextEmotion(text: String): EmotionType {
        val confidentKeywords = listOf("我擅長", "我熟悉", "我有經驗", "我了解", "我掌握", "我精通")
        val nervousKeywords = listOf("我不太", "我不確定", "我可能", "我不太會", "我擔心", "我害怕")
        val excitedKeywords = listOf("我很喜歡", "我熱愛", "我感興趣", "我興奮", "我激動", "我期待")
        
        val lowerText = text.lowercase()
        
        when {
            confidentKeywords.any { lowerText.contains(it) } -> return EmotionType.CONFIDENT
            nervousKeywords.any { lowerText.contains(it) } -> return EmotionType.NERVOUS
            excitedKeywords.any { lowerText.contains(it) } -> return EmotionType.EXCITED
            else -> return EmotionType.NEUTRAL
        }
    }
    
    /**
     * 檢測語音情緒（使用JavaScript模型）
     */
    suspend fun detectVoiceEmotion(audioData: ByteArray): Result<EmotionType> = withContext(Dispatchers.IO) {
        try {
            if (!isDetecting) {
                return@withContext Result.success(EmotionType.NEUTRAL)
            }
            
            // 使用JavaScript模型進行情緒檢測
            val result = jsEmotionService.detectEmotionFromAudio(audioData)
            if (result.isSuccess) {
                val emotion = result.getOrNull() ?: EmotionType.NEUTRAL
                android.util.Log.d("EmotionDetectionService", "JavaScript模型情緒檢測結果: $emotion")
                Result.success(emotion)
            } else {
                // 如果JavaScript模型失敗，回退到簡單的音頻長度檢測
                val audioLength = audioData.size
                val emotion = when {
                    audioLength < 1000 -> EmotionType.NERVOUS
                    audioLength > 10000 -> EmotionType.CONFIDENT
                    else -> EmotionType.NEUTRAL
                }
                android.util.Log.d("EmotionDetectionService", "回退情緒檢測結果: $emotion (音頻長度: $audioLength)")
                Result.success(emotion)
            }
        } catch (e: Exception) {
            android.util.Log.e("EmotionDetectionService", "語音情緒檢測失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 綜合情緒檢測
     */
    suspend fun detectCombinedEmotion(
        text: String,
        audioData: ByteArray? = null
    ): Result<EmotionType> = withContext(Dispatchers.IO) {
        try {
            if (!isDetecting) {
                return@withContext Result.success(EmotionType.NEUTRAL)
            }
            
            // 使用JavaScript服務進行綜合情緒檢測
            val result = jsEmotionService.detectCombinedEmotion(text, audioData)
            if (result.isSuccess) {
                val emotion = result.getOrNull() ?: EmotionType.NEUTRAL
                android.util.Log.d("EmotionDetectionService", "綜合情緒檢測結果: $emotion")
                Result.success(emotion)
            } else {
                // 如果JavaScript服務失敗，回退到文本分析
                val textEmotion = analyzeTextEmotion(text)
                android.util.Log.d("EmotionDetectionService", "回退文本情緒檢測結果: $textEmotion")
                Result.success(textEmotion)
            }
        } catch (e: Exception) {
            android.util.Log.e("EmotionDetectionService", "綜合情緒檢測失敗: ${e.message}")
            Result.failure(e)
        }
    }
}
