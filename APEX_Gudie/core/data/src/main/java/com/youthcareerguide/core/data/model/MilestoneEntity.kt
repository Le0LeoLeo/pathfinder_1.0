package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.ColumnInfo
import java.util.Date

/**
 * 里程碑實體 (Milestone Entity)
 * 代表目標的待辦事項/里程碑
 */
@Entity(
    tableName = "milestones",
    foreignKeys = [
        ForeignKey(
            entity = TargetEntity::class,
            parentColumns = ["id"],
            childColumns = ["targetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["targetId"]), Index(value = ["targetId", "status"])]
)
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /**
     * 關聯的目標 ID
     */
    @ColumnInfo(name = "targetId")
    val targetId: Long,
    
    /**
     * 里程碑名稱（如"英語達標"）
     */
    val name: String,
    
    /**
     * 權重（百分比，總和應為 100%）
     */
    val weight: Int,
    
    /**
     * 狀態：DONE（已完成）或 PENDING（待完成）
     */
    val status: MilestoneStatus,
    
    /**
     * 完成日期（如果已完成）
     */
    val completedAt: Date? = null,
    
    /**
     * 創建日期
     */
    val createdAt: Date,
    
    /**
     * 描述（可選）
     */
    val description: String? = null
)

/**
 * 里程碑狀態
 */
enum class MilestoneStatus {
    PENDING,  // 待完成
    DONE     // 已完成
}

