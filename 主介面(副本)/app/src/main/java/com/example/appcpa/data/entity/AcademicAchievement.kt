package com.example.appcpa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 學術成就記錄
 */
@Entity(tableName = "academic_achievements")
data class AcademicAchievement(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "", // 學科競賽、考試成績、研究項目等
    val level: String = "", // 校級、市級、省級、國家級
    val date: Date = Date(),
    val score: String = "", // 分數或排名
    val certificate: String = "", // 證書文件路徑
    val isVerified: Boolean = false // 是否已驗證
)
