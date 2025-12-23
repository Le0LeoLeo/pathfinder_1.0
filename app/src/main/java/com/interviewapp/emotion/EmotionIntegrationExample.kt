package com.interviewapp.emotion

import android.graphics.Bitmap
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 表情識別整合示例
 * 展示如何在 InterviewActivity 中使用表情識別和評分功能
 */
class EmotionIntegrationExample : AppCompatActivity() {

    private lateinit var emotionAnalyzer: EmotionAnalyzer
    private var sessionLogId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. 初始化表情分析器
        emotionAnalyzer = EmotionAnalyzer(this)
        
        lifecycleScope.launch {
            val success = emotionAnalyzer.initialize()
            if (success) {
                // 2. 開始分析
                emotionAnalyzer.startAnalysis(sessionLogId)
                
                // 3. 啟動實時評分顯示
                startRealtimeScoring()
            }
        }
    }

    /**
     * 從攝像頭獲取幀並分析
     * 在 CameraX 的 ImageAnalysis.Analyzer 中調用
     */
    private fun analyzeFrame(bitmap: Bitmap) {
        emotionAnalyzer.analyzeFrame(bitmap) { result ->
            result?.let {
                // 顯示當前表情
                runOnUiThread {
                    // tvCurrentEmotion.text = "${it.emotion} (${it.getConfidencePercent()}%)"
                    
                    // 根據表情類型改變 UI
                    when {
                        it.isPositive() -> {
                            // 積極表情：綠色提示
                            // tvEmotionHint.text = "✓ 表情很好！"
                            // tvEmotionHint.setTextColor(Color.GREEN)
                        }
                        it.isNegative() -> {
                            // 消極表情：紅色警告
                            // tvEmotionHint.text = "⚠ 請保持積極表情"
                            // tvEmotionHint.setTextColor(Color.RED)
                        }
                        else -> {
                            // 中性表情：正常
                            // tvEmotionHint.text = "保持專業"
                            // tvEmotionHint.setTextColor(Color.GRAY)
                        }
                    }
                }
            }
        }
    }

    /**
     * 實時顯示表情評分
     * 每 10 秒更新一次
     */
    private fun startRealtimeScoring() {
        lifecycleScope.launch {
            while (isActive) {
                delay(10000) // 10 秒
                
                val realtimeScore = emotionAnalyzer.getRealtimeScore(recentCount = 20)
                
                runOnUiThread {
                    // 顯示實時分數
                    // tvRealtimeScore.text = "表情評分: ${realtimeScore.totalScore}/100"
                    // tvRealtimeGrade.text = realtimeScore.grade
                    
                    // 如果分數過低，給予提示
                    if (realtimeScore.totalScore < 50) {
                        // showEmotionWarning()
                    }
                }
            }
        }
    }

    /**
     * 更新面試階段
     */
    private fun updateInterviewStage(stage: String) {
        emotionAnalyzer.updateStage(stage)
    }

    /**
     * 更新當前問題
     */
    private fun updateCurrentQuestion(question: String) {
        emotionAnalyzer.updateQuestion(question)
    }

    /**
     * 面試結束，獲取最終評分
     */
    private fun endInterview() {
        // 停止分析
        emotionAnalyzer.stopAnalysis()
        
        // 獲取表情評分
        val emotionScore = emotionAnalyzer.getEmotionScore()
        
        // 顯示評分結果
        showEmotionScoreDialog(emotionScore)
        
        // 保存到面試結果
        saveFinalScore(emotionScore)
    }

    /**
     * 顯示表情評分對話框
     */
    private fun showEmotionScoreDialog(score: EmotionScorer.EmotionScore) {
        val message = buildString {
            append("📊 表情分析報告\n\n")
            append("總分: ${score.totalScore}/100\n")
            append("等級: ${score.grade}\n\n")
            
            append("詳細評分:\n")
            append("• 積極度: ${score.positivityScore}/100\n")
            append("• 穩定性: ${score.stabilityScore}/100\n")
            append("• 專業度: ${score.professionalismScore}/100\n\n")
            
            append("表情統計:\n")
            append("• 主要表情: ${score.dominantEmotion}\n")
            append("• 消極表情: ${score.negativeEmotionCount}次\n")
            append("• 表情變化: ${score.emotionChangeCount}次\n\n")
            
            append("表情分佈:\n")
            score.getEmotionPercentages().forEach { (emotion, percentage) ->
                append("• $emotion: ${String.format("%.1f", percentage)}%\n")
            }
            
            append("\n${score.feedback}")
        }
        
        AlertDialog.Builder(this)
            .setTitle("表情評分")
            .setMessage(message)
            .setPositiveButton("確定") { _, _ ->
                // 繼續下一步
            }
            .show()
    }

    /**
     * 保存最終評分
     * 將表情分數整合到面試結果中
     */
    private fun saveFinalScore(emotionScore: EmotionScorer.EmotionScore) {
        lifecycleScope.launch {
            // 假設原有的內容分數
            val contentScore = 75
            
            // 計算綜合分數：內容 70% + 表情 30%
            val finalScore = (contentScore * 0.7 + emotionScore.totalScore * 0.3).toInt()
            
            // 保存到數據庫
            // val result = InterviewResult(
            //     id = UUID.randomUUID().toString(),
            //     userId = currentUserId,
            //     score = finalScore,
            //     contentScore = contentScore,
            //     emotionScore = emotionScore.totalScore,
            //     emotionGrade = emotionScore.grade,
            //     emotionFeedback = emotionScore.feedback,
            //     timestamp = System.currentTimeMillis()
            // )
            // 
            // database.interviewResultDao().insert(result)
        }
    }

    /**
     * 獲取表情統計數據
     */
    private fun getEmotionStatistics() {
        val stats = emotionAnalyzer.getEmotionStatistics()
        val dominant = emotionAnalyzer.getDominantEmotion()
        val positivePercent = emotionAnalyzer.getPositiveEmotionPercentage()
        val negativePercent = emotionAnalyzer.getNegativeEmotionPercentage()
        val stabilityScore = emotionAnalyzer.getEmotionStabilityScore()
        
        // 使用這些數據更新 UI 或生成報告
    }

    override fun onDestroy() {
        super.onDestroy()
        emotionAnalyzer.release()
    }
}

/**
 * 使用示例：在 InterviewActivity 中的實際整合
 */
/*
class InterviewActivity : BaseActivity() {
    
    private lateinit var emotionAnalyzer: EmotionAnalyzer
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化表情分析器
        emotionAnalyzer = EmotionAnalyzer(this)
        lifecycleScope.launch {
            if (emotionAnalyzer.initialize()) {
                emotionAnalyzer.startAnalysis(sessionLogId)
            }
        }
        
        // 設置攝像頭
        startCamera()
    }
    
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            
            // 預覽
            val preview = Preview.Builder().build()
            
            // 圖像分析（用於表情識別）
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            
            imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this)) { imageProxy ->
                // 每 2 秒分析一次
                if (System.currentTimeMillis() - lastAnalysisTime > 2000) {
                    val bitmap = imageProxy.toBitmap()
                    
                    emotionAnalyzer.analyzeFrame(bitmap) { result ->
                        result?.let {
                            tvCurrentEmotion.text = "${it.emotion} (${it.getConfidencePercent()}%)"
                        }
                    }
                    
                    lastAnalysisTime = System.currentTimeMillis()
                }
                
                imageProxy.close()
            }
            
            // 綁定用例
            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis)
            
        }, ContextCompat.getMainExecutor(this))
    }
    
    private fun endInterview() {
        val emotionScore = emotionAnalyzer.getEmotionScore()
        
        // 顯示結果
        showEmotionScoreDialog(emotionScore)
        
        // 保存
        saveFinalScore(emotionScore)
    }
}
*/









