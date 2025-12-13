package com.example.appcpa.data.dao

import androidx.room.*
import com.example.appcpa.data.model.*
import kotlinx.coroutines.flow.Flow

/**
 * 履歷數據訪問對象
 * 提供所有履歷相關的數據庫操作
 */
@Dao
interface ResumeDao {
    
    // ==================== 履歷主表操作 ====================
    
    @Query("SELECT * FROM resumes WHERE studentId = :studentId ORDER BY createTime DESC")
    fun getResumesByStudent(studentId: String): Flow<List<Resume>>
    
    @Query("SELECT * FROM resumes WHERE id = :resumeId")
    suspend fun getResumeById(resumeId: String): Resume?
    
    @Query("SELECT * FROM resumes WHERE studentId = :studentId AND isActive = 1 LIMIT 1")
    suspend fun getActiveResume(studentId: String): Resume?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: Resume)
    
    @Update
    suspend fun updateResume(resume: Resume)
    
    @Delete
    suspend fun deleteResume(resume: Resume)
    
    // ==================== 學術成就操作 ====================
    
    @Query("SELECT * FROM academic_achievements WHERE resumeId = :resumeId ORDER BY date DESC")
    fun getAcademicAchievements(resumeId: String): Flow<List<AcademicAchievement>>
    
    @Query("SELECT * FROM academic_achievements WHERE resumeId = :resumeId AND category = :category ORDER BY date DESC")
    fun getAcademicAchievementsByCategory(resumeId: String, category: String): Flow<List<AcademicAchievement>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicAchievement(achievement: AcademicAchievement)
    
    @Update
    suspend fun updateAcademicAchievement(achievement: AcademicAchievement)
    
    @Delete
    suspend fun deleteAcademicAchievement(achievement: AcademicAchievement)
    
    // ==================== 課外活動操作 ====================
    
    @Query("SELECT * FROM extracurricular_activities WHERE resumeId = :resumeId ORDER BY startDate DESC")
    fun getExtracurricularActivities(resumeId: String): Flow<List<ExtracurricularActivity>>
    
    @Query("SELECT * FROM extracurricular_activities WHERE resumeId = :resumeId AND isOngoing = 1")
    fun getOngoingActivities(resumeId: String): Flow<List<ExtracurricularActivity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtracurricularActivity(activity: ExtracurricularActivity)
    
    @Update
    suspend fun updateExtracurricularActivity(activity: ExtracurricularActivity)
    
    @Delete
    suspend fun deleteExtracurricularActivity(activity: ExtracurricularActivity)
    
    // ==================== 志願服務操作 ====================
    
    @Query("SELECT * FROM volunteer_services WHERE resumeId = :resumeId ORDER BY startDate DESC")
    fun getVolunteerServices(resumeId: String): Flow<List<VolunteerService>>
    
    @Query("SELECT SUM(hours) FROM volunteer_services WHERE resumeId = :resumeId")
    suspend fun getTotalVolunteerHours(resumeId: String): Int?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteerService(service: VolunteerService)
    
    @Update
    suspend fun updateVolunteerService(service: VolunteerService)
    
    @Delete
    suspend fun deleteVolunteerService(service: VolunteerService)
    
    // ==================== 技能證書操作 ====================
    
    @Query("SELECT * FROM skills_certificates WHERE resumeId = :resumeId ORDER BY issueDate DESC")
    fun getSkillCertificates(resumeId: String): Flow<List<SkillCertificate>>
    
    @Query("SELECT * FROM skills_certificates WHERE resumeId = :resumeId AND isVerified = 1")
    fun getVerifiedCertificates(resumeId: String): Flow<List<SkillCertificate>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillCertificate(certificate: SkillCertificate)
    
    @Update
    suspend fun updateSkillCertificate(certificate: SkillCertificate)
    
    @Delete
    suspend fun deleteSkillCertificate(certificate: SkillCertificate)
    
    // ==================== 個人項目操作 ====================
    
    @Query("SELECT * FROM personal_projects WHERE resumeId = :resumeId ORDER BY startDate DESC")
    fun getPersonalProjects(resumeId: String): Flow<List<PersonalProject>>
    
    @Query("SELECT * FROM personal_projects WHERE resumeId = :resumeId AND isOngoing = 1")
    fun getOngoingProjects(resumeId: String): Flow<List<PersonalProject>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalProject(project: PersonalProject)
    
    @Update
    suspend fun updatePersonalProject(project: PersonalProject)
    
    @Delete
    suspend fun deletePersonalProject(project: PersonalProject)
    
    // ==================== 統計數據操作 ====================
    
    @Query("SELECT * FROM resume_statistics WHERE resumeId = :resumeId")
    suspend fun getResumeStatistics(resumeId: String): ResumeStatistics?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResumeStatistics(statistics: ResumeStatistics)
    
    @Update
    suspend fun updateResumeStatistics(statistics: ResumeStatistics)
    
    // ==================== 複合查詢 ====================
    
    @Query("""
        SELECT 
            (SELECT COUNT(*) FROM academic_achievements WHERE resumeId = :resumeId) as achievementCount,
            (SELECT COUNT(*) FROM extracurricular_activities WHERE resumeId = :resumeId) as activityCount,
            (SELECT COALESCE(SUM(hours), 0) FROM volunteer_services WHERE resumeId = :resumeId) as volunteerHours,
            (SELECT COUNT(*) FROM skills_certificates WHERE resumeId = :resumeId) as certificateCount,
            (SELECT COUNT(*) FROM personal_projects WHERE resumeId = :resumeId) as projectCount
    """)
    suspend fun getResumeSummary(resumeId: String): ResumeSummary
    
    // ==================== 時間軸查詢 ====================
    
    @Query("""
        SELECT 'achievement' as type, id, title as name, date, description, category as category
        FROM academic_achievements WHERE resumeId = :resumeId
        UNION ALL
        SELECT 'activity' as type, id, activityName as name, startDate as date, description, organization as category
        FROM extracurricular_activities WHERE resumeId = :resumeId
        UNION ALL
        SELECT 'volunteer' as type, id, serviceName as name, startDate as date, description, organization as category
        FROM volunteer_services WHERE resumeId = :resumeId
        UNION ALL
        SELECT 'certificate' as type, id, certificateName as name, issueDate as date, skillName as description, issuingOrganization as category
        FROM skills_certificates WHERE resumeId = :resumeId
        UNION ALL
        SELECT 'project' as type, id, projectName as name, startDate as date, description, '個人項目' as category
        FROM personal_projects WHERE resumeId = :resumeId
        ORDER BY date DESC
    """)
    fun getTimelineItems(resumeId: String): Flow<List<TimelineItem>>
}

/**
 * 履歷摘要數據類
 */
data class ResumeSummary(
    val achievementCount: Int,
    val activityCount: Int,
    val volunteerHours: Int,
    val certificateCount: Int,
    val projectCount: Int
)

/**
 * 時間軸項目數據類
 */
data class TimelineItem(
    val type: String,
    val id: String,
    val name: String,
    val date: Long,
    val description: String,
    val category: String
)
