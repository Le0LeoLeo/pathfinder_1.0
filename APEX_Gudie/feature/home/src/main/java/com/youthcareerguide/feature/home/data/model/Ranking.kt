package com.youthcareerguide.feature.home.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 用户排名模型
 * 用于冲刺模式的竞争排名功能
 */
@Parcelize
data class UserRanking(
    val userId: String,
    val userName: String,
    val avatar: String? = null,
    val totalPoints: Int = 0,
    val rank: Int = 0, // 排名（0表示未上榜）
    val percentile: Float = 0f, // 击败了百分之多少的用户（0-100）
    val achievementsCount: Int = 0,
    val goalsCompleted: Int = 0,
    val level: Int = 1
) : Parcelable {
    /**
     * 获取排名显示文本
     */
    fun getRankDisplay(): String {
        return when {
            rank == 0 -> "未上榜"
            rank <= 3 -> "🏆 第${rank}名"
            rank <= 10 -> "🥇 第${rank}名"
            else -> "第${rank}名"
        }
    }
    
    /**
     * 获取击败百分比显示文本
     */
    fun getPercentileDisplay(): String {
        return "击败了 ${percentile.toInt()}% 的用户"
    }
}

/**
 * 差距分析数据模型
 * 用于冲刺模式的差距分析雷达图
 */
@Parcelize
data class GapAnalysis(
    val userId: String,
    val targetGoal: String, // 目标（如：考上XX大学）
    val dimensions: List<GapDimension> = emptyList() // 各个维度的差距
) : Parcelable

/**
 * 差距维度
 */
@Parcelize
data class GapDimension(
    val name: String, // 维度名称（如：证书、成绩、面试等）
    val currentValue: Float, // 当前值（0-100）
    val targetValue: Float, // 目标值（0-100）
    val gap: Float // 差距值
) : Parcelable {
    /**
     * 计算完成度百分比
     */
    fun getCompletionRate(): Float {
        return if (targetValue > 0) {
            (currentValue / targetValue * 100).coerceIn(0f, 100f)
        } else 0f
    }
}

/**
 * 面试倒计时模型
 */
@Parcelize
data class InterviewCountdown(
    val interviewId: String,
    val interviewTitle: String,
    val interviewDate: Long, // 面试日期时间戳
    val daysRemaining: Int,
    val preparationStatus: PreparationStatus = PreparationStatus.NOT_STARTED
) : Parcelable {
    /**
     * 是否即将开始（3天内）
     */
    fun isApproaching(): Boolean = daysRemaining <= 3 && daysRemaining > 0
    
    /**
     * 是否已过期
     */
    fun isExpired(): Boolean = daysRemaining < 0
    
    /**
     * 获取状态显示文本
     */
    fun getStatusText(): String {
        return when {
            isExpired() -> "已过期"
            daysRemaining == 0 -> "今天面试"
            daysRemaining == 1 -> "明天面试"
            daysRemaining <= 3 -> "还有${daysRemaining}天"
            else -> "还有${daysRemaining}天"
        }
    }
}

/**
 * 准备状态
 */
enum class PreparationStatus(val displayName: String) {
    NOT_STARTED("未开始"),
    IN_PROGRESS("准备中"),
    READY("已准备好"),
    NEED_MORE_WORK("需要更多准备")
}

