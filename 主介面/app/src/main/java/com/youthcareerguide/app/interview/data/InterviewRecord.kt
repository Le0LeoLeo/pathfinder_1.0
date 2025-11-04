package com.youthcareerguide.app.interview.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.*
import com.youthcareerguide.core.data.model.User

/**
 * 詳細對話記錄數據類
 */
@Parcelize
data class ConversationRecord(
    val question: String, // 面試官問題
    val answer: String, // 求職者回答
    val aiResponse: String?, // AI回應
    val emotion: String?, // 情緒分析結果
    val timestamp: Long, // 時間戳
    val responseTime: Long, // 回答時間（毫秒）
    val questionType: String? = null // 問題類型
) : Parcelable

/**
 * DeepSeek評分詳情數據類
 */
@Parcelize
data class DeepSeekScore(
    val overallScore: Int,
    val communicationScore: Int,
    val technicalScore: Int,
    val problemSolvingScore: Int,
    val confidenceScore: Int,
    val professionalismScore: Int,
    val detailedFeedback: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val recommendation: String,
    val scoringReason: String,
    val rawResponse: String, // DeepSeek原始回應
    val evaluationTimestamp: Long // 評分時間戳
) : Parcelable

/**
 * 面试记录数据类
 */
@Parcelize
data class InterviewRecord(
    val id: String,
    val date: Date,
    val duration: Long, // 面试时长（毫秒）
    val questionsAnswered: Int,
    val overallScore: Int,
    val communicationScore: Int,
    val technicalScore: Int,
    val problemSolvingScore: Int,
    val confidenceScore: Int,
    val professionalismScore: Int,
    val detailedFeedback: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val recommendation: String,
    val user: User?,
    val interviewHistory: List<String>,
    val emotionAnalysis: Map<String, Int>,
    val detailedConversation: List<ConversationRecord>, // 詳細對話記錄
    val deepSeekScore: DeepSeekScore? // DeepSeek評分詳情
) : Parcelable {
    
    /**
     * 获取评分等级
     */
    fun getScoreLevel(): String {
        return when {
            overallScore >= 90 -> "优秀"
            overallScore >= 80 -> "良好"
            overallScore >= 70 -> "中等"
            overallScore >= 60 -> "及格"
            else -> "需要改进"
        }
    }
    
    /**
     * 获取评分颜色
     */
    fun getScoreColor(): String {
        return when {
            overallScore >= 90 -> "#4CAF50" // 绿色
            overallScore >= 80 -> "#8BC34A" // 浅绿色
            overallScore >= 70 -> "#FFC107" // 黄色
            overallScore >= 60 -> "#FF9800" // 橙色
            else -> "#F44336" // 红色
        }
    }
    
    /**
     * 获取格式化的日期
     */
    fun getFormattedDate(): String {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return formatter.format(date)
    }
    
    /**
     * 获取格式化的时长
     */
    fun getFormattedDuration(): String {
        val minutes = duration / (1000 * 60)
        val seconds = (duration % (1000 * 60)) / 1000
        return "${minutes}分${seconds}秒"
    }
}
