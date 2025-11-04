package com.youthcareerguide.app.interview.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 面试评分数据类
 */
@Parcelize
data class InterviewScore(
    val overallScore: Int, // 总分 (0-100)
    val communicationScore: Int, // 沟通表达能力分数 (0-100)
    val technicalScore: Int, // 技术专业能力分数 (0-100)
    val problemSolvingScore: Int, // 问题解决能力分数 (0-100)
    val confidenceScore: Int, // 自信度与临场表现分数 (0-100)
    val professionalismScore: Int, // 职业素养与专业度分数 (0-100)
    val detailedFeedback: String, // 详细评价
    val strengths: List<String>, // 优点
    val improvements: List<String>, // 改进建议
    val recommendation: String, // 总体建议
    val scoringReason: String, // 评分理由说明
    val interviewDuration: Long, // 面试时长（毫秒）
    val questionsAnswered: Int, // 回答问题数量
    val averageResponseTime: Long, // 平均回答时间（毫秒）
    val emotionAnalysis: Map<String, Int> // 情绪分析统计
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
            overallScore >= 40 -> "待提升"
            else -> "需要改进"
        }
    }
    
    /**
     * 获取评分颜色
     */
    fun getScoreColor(): String {
        return when {
            overallScore >= 90 -> "#4CAF50" // 绿色 - 优秀
            overallScore >= 80 -> "#8BC34A" // 浅绿色 - 良好
            overallScore >= 70 -> "#FFC107" // 黄色 - 中等
            overallScore >= 60 -> "#FF9800" // 橙色 - 及格
            overallScore >= 40 -> "#FF5722" // 深橙色 - 待提升
            else -> "#F44336" // 红色 - 需要改进
        }
    }
    
    /**
     * 获取评分等级描述
     */
    fun getScoreLevelDescription(): String {
        return when {
            overallScore >= 90 -> "表现优秀，展现了出色的专业能力和综合素质"
            overallScore >= 80 -> "表现良好，具备扎实的基础和良好的发展潜力"
            overallScore >= 70 -> "表现中等，有一定基础但仍有提升空间"
            overallScore >= 60 -> "表现及格，基本满足要求但需要持续改进"
            overallScore >= 40 -> "表现待提升，需要加强基础能力和专业素养"
            else -> "表现需要改进，建议进行系统性学习和训练"
        }
    }
}

/**
 * 评分标准
 */
data class ScoreCriteria(
    val communication: CriteriaDetail,
    val technical: CriteriaDetail,
    val problemSolving: CriteriaDetail,
    val confidence: CriteriaDetail,
    val professionalism: CriteriaDetail
)

data class CriteriaDetail(
    val weight: Float, // 权重
    val description: String, // 描述
    val evaluationPoints: List<String> // 评估要点
)
