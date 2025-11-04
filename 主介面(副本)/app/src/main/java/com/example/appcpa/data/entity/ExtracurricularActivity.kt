package com.example.appcpa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 課外活動記錄
 */
@Entity(tableName = "extracurricular_activities")
data class ExtracurricularActivity(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val activityName: String = "",
    val organization: String = "", // 組織或社團名稱
    val position: String = "", // 擔任職務
    val startDate: Date = Date(),
    val endDate: Date? = null,
    val description: String = "",
    val skills: List<String> = emptyList(), // 培養的技能
    val achievements: String = "", // 活動成果
    val isOngoing: Boolean = false // 是否仍在進行
)
