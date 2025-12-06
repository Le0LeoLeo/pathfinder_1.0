package com.youthcareerguide.feature.home.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * 用户成就模型
 * 用于激励机制，记录用户获得的各类成就和徽章
 */
@Entity(tableName = "user_achievements")
@Parcelize
data class Achievement(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val achievementType: AchievementType,
    val title: String,
    val description: String = "",
    val icon: String = "", // 图标资源名称或URL
    val rarity: AchievementRarity = AchievementRarity.COMMON,
    val points: Int = 0, // 获得的积分
    val unlockedAt: Long = System.currentTimeMillis(),
    val progress: Int = 0, // 当前进度（0-100）
    val target: Int = 100 // 解锁目标值
) : Parcelable {
    /**
     * 是否已解锁
     */
    fun isUnlocked(): Boolean = progress >= target
    
    /**
     * 获取进度百分比
     */
    fun getProgressPercentage(): Int = (progress.toFloat() / target.toFloat() * 100).toInt().coerceIn(0, 100)
}

/**
 * 成就类型
 */
enum class AchievementType(val displayName: String) {
    FIRST_STEP("初出茅庐"),        // 首次使用
    INTERVIEW_MASTER("面试达人"),   // 完成10次面试
    STUDY_STREAK("学习连胜"),      // 连续学习N天
    GOAL_COMPLETER("目标完成者"),   // 完成第一个目标
    PERFECT_SCORE("满分王"),       // 获得满分
    CERTIFICATE_COLLECTOR("证书收集者"), // 获得N个证书
    UNIVERSITY_ADMITTED("金榜题名"),  // 被大学录取
    DAILY_VISITOR("每日访客"),     // 连续使用N天
    SPEED_DEMON("速度恶魔"),       // 快速完成目标
    HELPER("助人为乐"),          // 帮助他人
    OTHER("其他")
}

/**
 * 成就稀有度
 */
enum class AchievementRarity(val displayName: String, val color: String) {
    COMMON("普通", "#4CAF50"),
    RARE("稀有", "#2196F3"),
    EPIC("史诗", "#9C27B0"),
    LEGENDARY("传说", "#FF9800")
}

/**
 * 积分记录模型
 */
@Entity(tableName = "user_points")
@Parcelize
data class PointsRecord(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val points: Int, // 积分变化（正数为获得，负数为消耗）
    val source: PointsSource, // 积分来源
    val description: String = "",
    val relatedId: String? = null, // 关联的ID（如目标ID、任务ID等）
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable

/**
 * 积分来源
 */
enum class PointsSource(val displayName: String) {
    TASK_COMPLETED("完成任务"),
    GOAL_ACHIEVED("达成目标"),
    ACHIEVEMENT_UNLOCKED("解锁成就"),
    DAILY_LOGIN("每日登录"),
    INTERVIEW_COMPLETED("完成面试"),
    CERTIFICATE_OBTAINED("获得证书"),
    STUDY_STREAK("学习连胜"),
    RANKING_UP("排名上升"),
    OTHER("其他")
}

/**
 * 用户积分统计
 */
@Parcelize
data class PointsSummary(
    val totalPoints: Int = 0,
    val currentLevel: Int = 1,
    val pointsToNextLevel: Int = 100,
    val todayPoints: Int = 0,
    val weekPoints: Int = 0,
    val monthPoints: Int = 0
) : Parcelable {
    /**
     * 计算等级（每1000积分升一级）
     */
    fun calculateLevel(totalPoints: Int): Int {
        return (totalPoints / 1000) + 1
    }
    
    /**
     * 计算到下一级需要的积分
     */
    fun calculatePointsToNextLevel(totalPoints: Int): Int {
        val currentLevel = calculateLevel(totalPoints)
        val nextLevelPoints = currentLevel * 1000
        return (nextLevelPoints - totalPoints).coerceAtLeast(0)
    }
}

