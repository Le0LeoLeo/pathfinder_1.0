package com.youthcareerguide.feature.home.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * 用户目标模型
 * 用于冲刺模式，记录用户设定的各类目标
 */
@Entity(tableName = "user_goals")
@Parcelize
data class Goal(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String = "",
    val category: String, // GoalCategory 枚举值（存储为String）
    val targetValue: Int, // 目标值（如：需要考取的证书数量）
    val currentValue: Int = 0, // 当前进度值
    val targetDate: Long? = null, // 目标截止日期（时间戳）
    val status: String = GoalStatus.IN_PROGRESS.name, // GoalStatus 枚举值（存储为String）
    val priority: Int = 5, // 优先级 1-10
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) : Parcelable {
    /**
     * 计算达成率（0-100）
     */
    fun getCompletionRate(): Int {
        return if (targetValue > 0) {
            ((currentValue.toFloat() / targetValue.toFloat()) * 100).toInt().coerceIn(0, 100)
        } else 0
    }
    
    /**
     * 获取目标类别枚举
     */
    fun getCategory(): GoalCategory {
        return GoalCategory.values().find { it.name == category } ?: GoalCategory.OTHER
    }
    
    /**
     * 获取目标状态枚举
     */
    fun getStatus(): GoalStatus {
        return GoalStatus.values().find { it.name == status } ?: GoalStatus.IN_PROGRESS
    }
    
    /**
     * 是否已完成
     */
    fun isCompleted(): Boolean = getStatus() == GoalStatus.COMPLETED || currentValue >= targetValue
    
    /**
     * 剩余天数（如果设置了目标日期）
     */
    fun getDaysRemaining(): Int? {
        return targetDate?.let { target ->
            val now = System.currentTimeMillis()
            val diff = target - now
            if (diff > 0) {
                (diff / (24 * 60 * 60 * 1000)).toInt()
            } else null
        }
    }
}

/**
 * 目标类别
 */
enum class GoalCategory(val displayName: String) {
    CERTIFICATE("证书"),           // 证书目标
    INTERVIEW_SCORE("面试成绩"),    // 面试成绩目标
    UNIVERSITY_ADMISSION("大学录取"), // 大学录取目标
    ACADEMIC_ACHIEVEMENT("学术成就"), // 学术成就目标
    SKILL_DEVELOPMENT("技能发展"),   // 技能发展目标
    OTHER("其他")
}

/**
 * 目标状态
 */
enum class GoalStatus(val displayName: String) {
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    PAUSED("已暂停"),
    CANCELLED("已取消")
}

/**
 * 待办任务模型
 */
@Entity(tableName = "user_tasks")
@Parcelize
data class Task(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val goalId: String? = null, // 关联的目标ID（如果有）
    val title: String,
    val description: String = "",
    val category: String, // TaskCategory 枚举值（存储为String）
    val dueDate: Long? = null, // 截止日期
    val status: String = TaskStatus.PENDING.name, // TaskStatus 枚举值（存储为String）
    val priority: Int = 5, // 优先级 1-10
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) : Parcelable {
    /**
     * 获取任务类别枚举
     */
    fun getCategory(): TaskCategory {
        return TaskCategory.values().find { it.name == category } ?: TaskCategory.OTHER
    }
    
    /**
     * 获取任务状态枚举
     */
    fun getStatus(): TaskStatus {
        return TaskStatus.values().find { it.name == status } ?: TaskStatus.PENDING
    }
    
    /**
     * 是否已过期
     */
    fun isOverdue(): Boolean {
        return dueDate != null && 
               getStatus() != TaskStatus.COMPLETED && 
               System.currentTimeMillis() > dueDate
    }
    
    /**
     * 剩余天数
     */
    fun getDaysRemaining(): Int? {
        return dueDate?.let { due ->
            val now = System.currentTimeMillis()
            val diff = due - now
            (diff / (24 * 60 * 60 * 1000)).toInt()
        }
    }
}

/**
 * 任务类别
 */
enum class TaskCategory(val displayName: String) {
    STUDY("学习"),
    PRACTICE("练习"),
    PREPARATION("准备"),
    APPLICATION("申请"),
    REVIEW("复习"),
    OTHER("其他")
}

/**
 * 任务状态
 */
enum class TaskStatus(val displayName: String) {
    PENDING("待办"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    CANCELLED("已取消")
}

