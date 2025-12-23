package com.interviewapp.emotion

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ImageProxy
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.InterviewEmotion
import kotlinx.coroutines.*
import java.util.UUID

/**
 * 表情分析管理器
 * 負責協調表情檢測和數據記錄
 */
class EmotionAnalyzer(private val context: Context) {

    companion object {
        private const val TAG = "EmotionAnalyzer"
        private const val DETECTION_INTERVAL_MS = 2000L // 每 2 秒檢測一次
        private const val MIN_CONFIDENCE = 0.4f // 最小置信度閾值
    }

    private val emotionDetector = EmotionDetector(context)
    private val database = AppDatabase.getDatabase(context)
    private val emotionDao = database.interviewEmotionDao()
    
    private var analysisJob: Job? = null
    private var isInitialized = false
    
    // 表情統計
    private val emotionHistory = mutableListOf<EmotionDetector.EmotionResult>()
    private var currentLogId: String? = null
    private var currentStage: String? = null
    private var currentQuestion: String? = null

    /**
     * 初始化分析器
     */
    suspend fun initialize(): Boolean = withContext(Dispatchers.IO) {
        if (isInitialized) return@withContext true
        
        val success = emotionDetector.initialize()
        if (success) {
            isInitialized = true
            Log.d(TAG, "表情分析器初始化成功")
        } else {
            Log.e(TAG, "表情分析器初始化失敗")
        }
        success
    }

    /**
     * 開始分析表情
     * @param logId 面試記錄 ID
     */
    fun startAnalysis(logId: String) {
        currentLogId = logId
        emotionHistory.clear()
        
        Log.d(TAG, "開始表情分析: $logId")
    }

    /**
     * 停止分析
     */
    fun stopAnalysis() {
        analysisJob?.cancel()
        analysisJob = null
        currentLogId = null
        
        Log.d(TAG, "停止表情分析")
    }

    /**
     * 更新當前面試階段
     */
    fun updateStage(stage: String) {
        currentStage = stage
    }

    /**
     * 更新當前問題
     */
    fun updateQuestion(question: String) {
        currentQuestion = question
    }

    /**
     * 分析單幀圖像
     * @param bitmap 圖像
     * @param callback 結果回調
     */
    fun analyzeFrame(
        bitmap: Bitmap,
        callback: (EmotionDetector.EmotionResult?) -> Unit
    ) {
        if (!isInitialized) {
            Log.w(TAG, "分析器未初始化")
            callback(null)
            return
        }

        emotionDetector.detectEmotion(bitmap) { result ->
            if (result != null && result.confidence >= MIN_CONFIDENCE) {
                // 記錄到歷史
                emotionHistory.add(result)
                if (emotionHistory.size > 100) {
                    emotionHistory.removeAt(0)
                }
                
                // 保存到數據庫
                saveEmotionToDatabase(result)
                
                callback(result)
            } else {
                callback(null)
            }
        }
    }

    /**
     * 保存表情到數據庫
     */
    private fun saveEmotionToDatabase(result: EmotionDetector.EmotionResult) {
        val logId = currentLogId ?: return
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val emotion = InterviewEmotion(
                    id = UUID.randomUUID().toString(),
                    logId = logId,
                    emotion = result.emotion,
                    emotionEn = result.emotionEn,
                    confidence = result.confidence,
                    timestamp = System.currentTimeMillis(),
                    stage = currentStage,
                    currentQuestion = currentQuestion
                )
                
                emotionDao.insert(emotion)
                Log.d(TAG, "保存表情: ${result.emotion} (${result.getConfidencePercent()}%)")
            } catch (e: Exception) {
                Log.e(TAG, "保存表情失敗: ${e.message}", e)
            }
        }
    }

    /**
     * 獲取表情統計
     */
    fun getEmotionStatistics(): Map<String, Int> {
        val stats = mutableMapOf<String, Int>()
        emotionHistory.forEach { result ->
            stats[result.emotion] = (stats[result.emotion] ?: 0) + 1
        }
        return stats
    }

    /**
     * 獲取主要表情
     */
    fun getDominantEmotion(): String? {
        return getEmotionStatistics()
            .maxByOrNull { it.value }
            ?.key
    }

    /**
     * 獲取積極表情百分比
     */
    fun getPositiveEmotionPercentage(): Float {
        if (emotionHistory.isEmpty()) return 0f
        
        val positiveCount = emotionHistory.count { it.isPositive() }
        return (positiveCount.toFloat() / emotionHistory.size) * 100
    }

    /**
     * 獲取消極表情百分比
     */
    fun getNegativeEmotionPercentage(): Float {
        if (emotionHistory.isEmpty()) return 0f
        
        val negativeCount = emotionHistory.count { it.isNegative() }
        return (negativeCount.toFloat() / emotionHistory.size) * 100
    }

    /**
     * 獲取表情穩定性評分 (0-100)
     * 分數越高表示表情越穩定
     */
    fun getEmotionStabilityScore(): Int {
        if (emotionHistory.size < 5) return 100
        
        // 計算表情變化頻率
        var changes = 0
        for (i in 1 until emotionHistory.size) {
            if (emotionHistory[i].emotion != emotionHistory[i-1].emotion) {
                changes++
            }
        }
        
        val changeRate = changes.toFloat() / emotionHistory.size
        return ((1 - changeRate) * 100).toInt().coerceIn(0, 100)
    }

    /**
     * 獲取表情評分
     * 用於面試結束後的 AI 評分
     */
    fun getEmotionScore(): EmotionScorer.EmotionScore {
        val scorer = EmotionScorer()
        return scorer.calculateEmotionScore(emotionHistory)
    }

    /**
     * 獲取實時表情評分（基於最近的 N 個表情）
     */
    fun getRealtimeScore(recentCount: Int = 20): EmotionScorer.EmotionScore {
        val scorer = EmotionScorer()
        val recentEmotions = emotionHistory.takeLast(recentCount)
        return scorer.calculateEmotionScore(recentEmotions)
    }

    /**
     * 釋放資源
     */
    fun release() {
        stopAnalysis()
        emotionDetector.release()
        emotionHistory.clear()
        isInitialized = false
        
        Log.d(TAG, "表情分析器已釋放")
    }
}

