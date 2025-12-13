package com.youthcareerguide.app.data.model

import com.google.gson.Gson
import java.util.Date

/**
 * 統一的履歷資料模型
 * 整合基本資料和履歷內容，避免重複填寫
 */
data class UnifiedResumeData(
    // 基本資料
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val postalCode: String = "",
    
    // 履歷內容
    val experience: String = "",
    val education: String = "",
    val skills: String = "",
    val projects: String = "",
    val achievements: String = "",
    
    // 其他資料
    val certificates: List<Certificate> = emptyList(),
    val awards: List<Award> = emptyList(),
    val gradeReports: List<GradeReport> = emptyList(),
    
    // 元數據
    val userId: String = "",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    
    /**
     * 轉換為UserProfile
     */
    fun toUserProfile(): UserProfile {
        return UserProfile(
            userId = userId.ifEmpty { "user_${System.currentTimeMillis()}" },
            name = name,
            email = email,
            phone = phone,
            city = city,
            postalCode = postalCode,
            isProfileComplete = isProfileComplete(),
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
    
    /**
     * 轉換為Resume (core模組的Resume)
     */
    fun toResume(): com.youthcareerguide.core.data.model.Resume {
        return com.youthcareerguide.core.data.model.Resume(
            id = "resume_${System.currentTimeMillis()}",
            userId = userId.ifEmpty { "user_${System.currentTimeMillis()}" },
            title = if (name.isNotEmpty()) "$name 的履歷" else "我的履歷",
            personalInfo = createPersonalInfoJson(),
            education = education,
            experience = experience,
            skills = skills,
            projects = projects,
            achievements = achievements,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }
    
    /**
     * 檢查基本資料是否完整
     */
    fun isProfileComplete(): Boolean {
        return name.isNotBlank() && email.isNotBlank()
    }
    
    /**
     * 檢查履歷內容是否完整
     */
    fun isResumeComplete(): Boolean {
        return isProfileComplete() && (experience.isNotBlank() || education.isNotBlank() || skills.isNotBlank())
    }
    
    /**
     * 創建個人資訊JSON
     */
    private fun createPersonalInfoJson(): String {
        val personalInfo = mapOf(
            "name" to name,
            "email" to email,
            "phone" to phone,
            "city" to city,
            "postalCode" to postalCode
        )
        return Gson().toJson(personalInfo)
    }
    
    /**
     * 從UserProfile創建UnifiedResumeData
     */
    companion object {
        fun fromUserProfile(userProfile: UserProfile): UnifiedResumeData {
            return UnifiedResumeData(
                name = userProfile.name,
                email = userProfile.email,
                phone = userProfile.phone,
                city = userProfile.city,
                postalCode = userProfile.postalCode,
                userId = userProfile.userId,
                createdAt = userProfile.createdAt,
                updatedAt = userProfile.updatedAt
            )
        }
        
        /**
         * 從Resume創建UnifiedResumeData
         */
        fun fromResume(resume: com.youthcareerguide.core.data.model.Resume): UnifiedResumeData {
            val personalInfo = parsePersonalInfoJson(resume.personalInfo)
            return UnifiedResumeData(
                name = personalInfo["name"] ?: "",
                email = personalInfo["email"] ?: "",
                phone = personalInfo["phone"] ?: "",
                city = personalInfo["city"] ?: "",
                postalCode = personalInfo["postalCode"] ?: "",
                experience = resume.experience,
                education = resume.education,
                skills = resume.skills,
                projects = resume.projects,
                achievements = resume.achievements,
                userId = resume.userId,
                createdAt = Date(resume.createdAt),
                updatedAt = Date(resume.updatedAt)
            )
        }
        
        /**
         * 解析個人資訊JSON
         */
        private fun parsePersonalInfoJson(json: String): Map<String, String> {
            return try {
                Gson().fromJson(json, Map::class.java) as? Map<String, String> ?: emptyMap()
            } catch (e: Exception) {
                emptyMap()
            }
        }
    }
}
