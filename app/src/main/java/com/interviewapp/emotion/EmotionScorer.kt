package com.interviewapp.emotion

import android.util.Log
import kotlin.math.max
import kotlin.math.min

/**
 * 表情評分系統
 * 基於面試表情數據評估專業表現
 * 
 * 評分標準：
 * - 專業面試應保持穩定、自信、積極的表情
 * - 過多的消極表情（生氣、恐懼、悲傷）會降低分數
 * - 表情變化過於頻繁表示緊張不穩定
 * - 理想狀態：中性、開心、適度驚訝
 */
class EmotionScorer {

    companion object {
        private const val TAG = "EmotionScorer"
        
        // 表情權重（用於計算專業度分數）
        private val EMOTION_WEIGHTS = mapOf(
            "Happy" to 1.0,      // 開心：積極，適合面試
            "Neutral" to 0.9,    // 中性：專業，最理想
            "Surprise" to 0.6,   // 驚訝：適度可以，過多不好
            "Sad" to -0.8,       // 悲傷：消極，不適合
            "Fear" to -1.0,      // 恐懼：非常消極，顯示緊張
            "Angry" to -1.2,     // 生氣：最不適合面試
            "Disgust" to -0.9    // 厭惡：消極，不專業
        )
        
        // 評分等級
        const val GRADE_EXCELLENT = "優秀"
        const val GRADE_GOOD = "良好"
        const val GRADE_FAIR = "一般"
        const val GRADE_POOR = "需改進"
        
        const val GRADE_EXCELLENT_EN = "Excellent"
        const val GRADE_GOOD_EN = "Good"
        const val GRADE_FAIR_EN = "Fair"
        const val GRADE_POOR_EN = "Needs Improvement"
    }

    /**
     * 計算表情專業度總分 (0-100)
     * 
     * 評分維度：
     * 1. 表情積極度 (40%)
     * 2. 表情穩定性 (30%)
     * 3. 專業表情佔比 (30%)
     */
    fun calculateEmotionScore(emotions: List<EmotionDetector.EmotionResult>): EmotionScore {
        if (emotions.isEmpty()) {
            return EmotionScore(
                totalScore = 0,
                positivityScore = 0,
                stabilityScore = 0,
                professionalismScore = 0,
                grade = GRADE_POOR,
                gradeEn = GRADE_POOR_EN,
                feedback = "無表情數據",
                feedbackEn = "No emotion data"
            )
        }

        // 1. 計算表情積極度 (0-100)
        val positivityScore = calculatePositivityScore(emotions)
        
        // 2. 計算表情穩定性 (0-100)
        val stabilityScore = calculateStabilityScore(emotions)
        
        // 3. 計算專業表情佔比 (0-100)
        val professionalismScore = calculateProfessionalismScore(emotions)
        
        // 加權總分
        val totalScore = (
            positivityScore * 0.4 +
            stabilityScore * 0.3 +
            professionalismScore * 0.3
        ).toInt().coerceIn(0, 100)
        
        // 確定等級
        val (grade, gradeEn) = getGrade(totalScore)
        
        // 生成反饋
        val (feedback, feedbackEn) = generateFeedback(
            totalScore,
            positivityScore,
            stabilityScore,
            professionalismScore,
            emotions
        )
        
        Log.d(TAG, "表情評分: 總分=$totalScore, 積極度=$positivityScore, 穩定性=$stabilityScore, 專業度=$professionalismScore")
        
        return EmotionScore(
            totalScore = totalScore,
            positivityScore = positivityScore.toInt(),
            stabilityScore = stabilityScore.toInt(),
            professionalismScore = professionalismScore.toInt(),
            grade = grade,
            gradeEn = gradeEn,
            feedback = feedback,
            feedbackEn = feedbackEn,
            emotionDistribution = getEmotionDistribution(emotions),
            dominantEmotion = getDominantEmotion(emotions),
            negativeEmotionCount = countNegativeEmotions(emotions),
            emotionChangeCount = countEmotionChanges(emotions)
        )
    }

    /**
     * 計算表情積極度分數
     * 基於表情權重的加權平均
     */
    private fun calculatePositivityScore(emotions: List<EmotionDetector.EmotionResult>): Double {
        val weightedSum = emotions.sumOf { emotion ->
            val weight = EMOTION_WEIGHTS[emotion.emotionEn] ?: 0.0
            val confidence = emotion.confidence.toDouble()
            weight * confidence
        }
        
        val totalConfidence = emotions.sumOf { it.confidence.toDouble() }
        val avgWeight = if (totalConfidence > 0) weightedSum / totalConfidence else 0.0
        
        // 將 [-1.2, 1.0] 映射到 [0, 100]
        return ((avgWeight + 1.2) / 2.2 * 100).coerceIn(0.0, 100.0)
    }

    /**
     * 計算表情穩定性分數
     * 表情變化越少，分數越高
     */
    private fun calculateStabilityScore(emotions: List<EmotionDetector.EmotionResult>): Double {
        if (emotions.size < 2) return 100.0
        
        var changes = 0
        for (i in 1 until emotions.size) {
            if (emotions[i].emotionEn != emotions[i-1].emotionEn) {
                changes++
            }
        }
        
        val changeRate = changes.toDouble() / emotions.size
        return ((1 - changeRate) * 100).coerceIn(0.0, 100.0)
    }

    /**
     * 計算專業表情佔比
     * 中性和開心表情佔比越高，分數越高
     */
    private fun calculateProfessionalismScore(emotions: List<EmotionDetector.EmotionResult>): Double {
        val professionalEmotions = listOf("Neutral", "Happy")
        val professionalCount = emotions.count { it.emotionEn in professionalEmotions }
        
        return (professionalCount.toDouble() / emotions.size * 100).coerceIn(0.0, 100.0)
    }

    /**
     * 根據分數確定等級
     */
    private fun getGrade(score: Int): Pair<String, String> {
        return when {
            score >= 85 -> GRADE_EXCELLENT to GRADE_EXCELLENT_EN
            score >= 70 -> GRADE_GOOD to GRADE_GOOD_EN
            score >= 50 -> GRADE_FAIR to GRADE_FAIR_EN
            else -> GRADE_POOR to GRADE_POOR_EN
        }
    }

    /**
     * 生成詳細反饋
     */
    private fun generateFeedback(
        totalScore: Int,
        positivityScore: Double,
        stabilityScore: Double,
        professionalismScore: Double,
        emotions: List<EmotionDetector.EmotionResult>
    ): Pair<String, String> {
        val feedbackCn = buildString {
            when {
                totalScore >= 85 -> {
                    append("表現優秀！您在面試中保持了專業、自信的表情。")
                }
                totalScore >= 70 -> {
                    append("表現良好。整體表情控制得當，展現出積極的態度。")
                }
                totalScore >= 50 -> {
                    append("表現一般。建議在面試中保持更穩定、積極的表情。")
                }
                else -> {
                    append("需要改進。面試中應保持專業、自信的表情。")
                }
            }
            
            append("\n\n具體建議：\n")
            
            // 積極度反饋
            if (positivityScore < 60) {
                append("• 減少消極表情（如生氣、恐懼、悲傷），保持微笑和自信\n")
            }
            
            // 穩定性反饋
            if (stabilityScore < 60) {
                append("• 表情變化過於頻繁，建議保持穩定的表情狀態\n")
            }
            
            // 專業度反饋
            if (professionalismScore < 60) {
                append("• 增加中性和微笑表情的比例，展現專業形象\n")
            }
            
            // 消極表情警告
            val negativeCount = countNegativeEmotions(emotions)
            if (negativeCount > emotions.size * 0.3) {
                append("• 消極表情過多（${negativeCount}次），這可能影響面試官的印象\n")
            }
            
            // 積極建議
            if (totalScore >= 70) {
                append("• 繼續保持這種積極、專業的狀態！")
            }
        }
        
        val feedbackEn = buildString {
            when {
                totalScore >= 85 -> {
                    append("Excellent performance! You maintained professional and confident expressions throughout the interview.")
                }
                totalScore >= 70 -> {
                    append("Good performance. Your facial expressions were well-controlled and showed a positive attitude.")
                }
                totalScore >= 50 -> {
                    append("Fair performance. Consider maintaining more stable and positive expressions during interviews.")
                }
                else -> {
                    append("Needs improvement. Try to maintain professional and confident expressions during interviews.")
                }
            }
            
            append("\n\nSpecific suggestions:\n")
            
            if (positivityScore < 60) {
                append("• Reduce negative expressions (anger, fear, sadness) and maintain a smile\n")
            }
            
            if (stabilityScore < 60) {
                append("• Your expressions changed too frequently; try to maintain stability\n")
            }
            
            if (professionalismScore < 60) {
                append("• Increase neutral and smiling expressions to project professionalism\n")
            }
            
            val negativeCount = countNegativeEmotions(emotions)
            if (negativeCount > emotions.size * 0.3) {
                append("• Too many negative expressions ($negativeCount times) may affect the interviewer's impression\n")
            }
            
            if (totalScore >= 70) {
                append("• Keep up this positive and professional demeanor!")
            }
        }
        
        return feedbackCn to feedbackEn
    }

    /**
     * 獲取表情分佈
     */
    private fun getEmotionDistribution(emotions: List<EmotionDetector.EmotionResult>): Map<String, Int> {
        return emotions.groupingBy { it.emotion }.eachCount()
    }

    /**
     * 獲取主要表情
     */
    private fun getDominantEmotion(emotions: List<EmotionDetector.EmotionResult>): String {
        return emotions.groupingBy { it.emotion }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "未知"
    }

    /**
     * 統計消極表情次數
     */
    private fun countNegativeEmotions(emotions: List<EmotionDetector.EmotionResult>): Int {
        return emotions.count { it.isNegative() }
    }

    /**
     * 統計表情變化次數
     */
    private fun countEmotionChanges(emotions: List<EmotionDetector.EmotionResult>): Int {
        if (emotions.size < 2) return 0
        
        var changes = 0
        for (i in 1 until emotions.size) {
            if (emotions[i].emotionEn != emotions[i-1].emotionEn) {
                changes++
            }
        }
        return changes
    }

    /**
     * 表情評分結果
     */
    data class EmotionScore(
        val totalScore: Int,              // 總分 (0-100)
        val positivityScore: Int,         // 積極度分數 (0-100)
        val stabilityScore: Int,          // 穩定性分數 (0-100)
        val professionalismScore: Int,    // 專業度分數 (0-100)
        val grade: String,                // 等級（中文）
        val gradeEn: String,              // 等級（英文）
        val feedback: String,             // 反饋（中文）
        val feedbackEn: String,           // 反饋（英文）
        val emotionDistribution: Map<String, Int> = emptyMap(), // 表情分佈
        val dominantEmotion: String = "",                        // 主要表情
        val negativeEmotionCount: Int = 0,                       // 消極表情次數
        val emotionChangeCount: Int = 0                          // 表情變化次數
    ) {
        /**
         * 獲取評分顏色（用於 UI 顯示）
         */
        fun getScoreColor(): String {
            return when {
                totalScore >= 85 -> "#4CAF50" // 綠色
                totalScore >= 70 -> "#8BC34A" // 淺綠
                totalScore >= 50 -> "#FFC107" // 黃色
                else -> "#F44336"             // 紅色
            }
        }
        
        /**
         * 是否通過（分數 >= 60）
         */
        fun isPassed(): Boolean = totalScore >= 60
        
        /**
         * 獲取表情分佈百分比
         */
        fun getEmotionPercentages(): Map<String, Double> {
            val total = emotionDistribution.values.sum()
            if (total == 0) return emptyMap()
            
            return emotionDistribution.mapValues { (_, count) ->
                (count.toDouble() / total * 100)
            }
        }
    }
}









