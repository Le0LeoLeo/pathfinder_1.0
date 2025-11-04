package com.example.appcpa.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 學生履歷主表
 * 記錄學生從高一到高三的完整履歷信息
 */
@Entity(tableName = "resumes")
data class Resume(
    @PrimaryKey
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val grade: String = "", // 高一、高二、高三
    val semester: String = "", // 上學期、下學期
    val academicYear: String = "", // 學年度，如 2023-2024
    val createTime: Date = Date(),
    val updateTime: Date = Date(),
    val isActive: Boolean = true, // 是否為當前活躍履歷
    val version: Int = 1 // 履歷版本號
)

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

/**
 * 志願服務記錄
 */
@Entity(tableName = "volunteer_services")
data class VolunteerService(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val serviceName: String = "",
    val organization: String = "",
    val location: String = "",
    val startDate: Date = Date(),
    val endDate: Date? = null,
    val hours: Int = 0, // 服務時數
    val description: String = "",
    val impact: String = "", // 服務影響
    val certificate: String = "" // 服務證明
)

/**
 * 技能證書記錄
 */
@Entity(tableName = "skills_certificates")
data class SkillCertificate(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val skillName: String = "",
    val certificateName: String = "",
    val issuingOrganization: String = "",
    val issueDate: Date = Date(),
    val expiryDate: Date? = null,
    val level: String = "", // 初級、中級、高級
    val score: String = "",
    val certificateFile: String = "",
    val isVerified: Boolean = false
)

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

/**
 * 履歷統計數據
 */
@Entity(tableName = "resume_statistics")
data class ResumeStatistics(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val totalAchievements: Int = 0,
    val totalActivities: Int = 0,
    val totalVolunteerHours: Int = 0,
    val totalCertificates: Int = 0,
    val totalProjects: Int = 0,
    val lastUpdated: Date = Date()
)
