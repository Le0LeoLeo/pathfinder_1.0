package com.example.appcpa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 個人項目記錄
 */
@Entity(tableName = "personal_projects")
data class PersonalProject(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val projectName: String = "",
    val description: String = "",
    val technologies: List<String> = emptyList(),
    val startDate: Date = Date(),
    val endDate: Date? = null,
    val projectUrl: String = "",
    val githubUrl: String = "",
    val images: List<String> = emptyList(),
    val achievements: String = "",
    val isOngoing: Boolean = false
)
