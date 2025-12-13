package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 履歷資料模型
 */
@Entity(tableName = "resumes")
@Parcelize
data class Resume(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val personalInfo: String, // JSON string
    val education: String = "", // JSON string
    val experience: String = "", // JSON string
    val skills: String = "", // JSON string
    val projects: String = "", // JSON string
    val achievements: String = "", // JSON string
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Parcelable

/**
 * 個人資訊
 */
@Parcelize
data class PersonalInfo(
    val name: String,
    val email: String,
    val phone: String? = null,
    val address: String? = null,
    val linkedin: String? = null,
    val github: String? = null,
    val summary: String? = null // 個人簡介
) : Parcelable

/**
 * 教育背景
 */
@Parcelize
data class Education(
    val id: String,
    val school: String,
    val degree: String,
    val major: String? = null,
    val startDate: String,
    val endDate: String? = null,
    val gpa: Float? = null,
    val description: String? = null
) : Parcelable

/**
 * 工作經驗
 */
@Parcelize
data class Experience(
    val id: String,
    val company: String,
    val position: String,
    val startDate: String,
    val endDate: String? = null,
    val description: String? = null,
    val achievements: List<String> = emptyList()
) : Parcelable

/**
 * 技能
 */
@Parcelize
data class Skill(
    val id: String,
    val name: String,
    val level: SkillLevel,
    val category: String? = null
) : Parcelable

/**
 * 技能等級
 */
enum class SkillLevel {
    BEGINNER, // 初級
    INTERMEDIATE, // 中級
    ADVANCED, // 高級
    EXPERT // 專家
}

/**
 * 專案經驗
 */
@Parcelize
data class Project(
    val id: String,
    val name: String,
    val description: String,
    val technologies: List<String> = emptyList(),
    val startDate: String,
    val endDate: String? = null,
    val url: String? = null,
    val achievements: List<String> = emptyList()
) : Parcelable

/**
 * 成就/獎項
 */
@Parcelize
data class Achievement(
    val id: String,
    val title: String,
    val description: String? = null,
    val date: String,
    val issuer: String? = null
) : Parcelable
