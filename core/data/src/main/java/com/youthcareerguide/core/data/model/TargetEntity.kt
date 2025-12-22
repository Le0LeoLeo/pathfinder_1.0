package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import java.util.Date

/**
 * 目標實體 (Target Entity)
 * 代表用戶設定的升學目標（大學/科系）
 */
@Entity(
    tableName = "targets",
    indices = [Index(value = ["userId"])]
)
data class TargetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /**
     * 用戶 ID
     */
    val userId: String,
    
    /**
     * 目標大學名稱
     */
    val universityName: String,
    
    /**
     * 目標科系名稱
     */
    val majorName: String,
    
    /**
     * 設定日期
     */
    val createdAt: Date,
    
    /**
     * 預計考試/面試日期
     */
    val targetDate: Date,
    
    /**
     * 目前成績/強項描述
     */
    val currentStatus: String,
    
    /**
     * 當前進度 (0-100)
     * 注意：此值由 Milestone 的完成狀態自動計算，不允許手動修改
     */
    val progress: Int = 0,
    
    /**
     * 錄取難度分析（由 AI 生成）
     */
    val difficultyAnalysis: String? = null,
    
    /**
     * 是否為當前活躍目標
     */
    val isActive: Boolean = true,
    
    /**
     * 最後更新時間
     */
    val updatedAt: Date = Date()
)









