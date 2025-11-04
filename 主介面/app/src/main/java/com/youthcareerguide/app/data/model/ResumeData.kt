package com.youthcareerguide.app.data.model

/**
 * 履歷數據模型
 */
data class ResumeData(
    val id: String,
    val studentId: String,
    val studentName: String,
    val grade: String,
    val semester: String,
    val academicYear: String,
    val createTime: Long,
    val updateTime: Long,
    val isActive: Boolean,
    val version: Int
)

/**
 * 學術成就數據模型
 */
data class AcademicAchievement(
    val id: String,
    val resumeId: String,
    val title: String,
    val description: String,
    val category: String,
    val date: Long,
    val level: String? = null,
    val organization: String? = null
)

/**
 * 課外活動數據模型
 */
data class ExtracurricularActivity(
    val id: String,
    val resumeId: String,
    val activityName: String,
    val description: String,
    val organization: String,
    val startDate: Long,
    val endDate: Long? = null,
    val isOngoing: Boolean = false,
    val role: String? = null
)

/**
 * 志願服務數據模型
 */
data class VolunteerService(
    val id: String,
    val resumeId: String,
    val serviceName: String,
    val description: String,
    val organization: String,
    val startDate: Long,
    val endDate: Long? = null,
    val hours: Int? = null,
    val isOngoing: Boolean = false
)

/**
 * 技能證書數據模型
 */
data class SkillCertificate(
    val id: String,
    val resumeId: String,
    val certificateName: String,
    val skillName: String,
    val issuingOrganization: String,
    val issueDate: Long,
    val expiryDate: Long? = null,
    val isVerified: Boolean = false
)

/**
 * 個人項目數據模型
 */
data class PersonalProject(
    val id: String,
    val resumeId: String,
    val projectName: String,
    val description: String,
    val startDate: Long,
    val endDate: Long? = null,
    val isOngoing: Boolean = false,
    val technologies: List<String> = emptyList()
)

/**
 * 時間軸項目數據模型
 */
data class TimelineItem(
    val type: String,
    val id: String,
    val name: String,
    val date: Long,
    val description: String,
    val category: String
)
