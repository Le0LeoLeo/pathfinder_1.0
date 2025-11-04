package com.example.appcpa.data.repository

import com.example.appcpa.data.dao.ResumeDao
import com.example.appcpa.data.dao.ResumeSummary
import com.example.appcpa.data.dao.TimelineItem
import com.example.appcpa.data.model.*
import kotlinx.coroutines.flow.Flow
/**
 * 履歷數據倉庫
 * 提供履歷相關的業務邏輯和數據操作
 */
class ResumeRepository(
    private val resumeDao: ResumeDao
) {
    
    // ==================== 履歷主表操作 ====================
    
    fun getResumesByStudent(studentId: String): Flow<List<Resume>> {
        return resumeDao.getResumesByStudent(studentId)
    }
    
    suspend fun getResumeById(resumeId: String): Resume? {
        return resumeDao.getResumeById(resumeId)
    }
    
    suspend fun getActiveResume(studentId: String): Resume? {
        return resumeDao.getActiveResume(studentId)
    }
    
    suspend fun createResume(resume: Resume) {
        resumeDao.insertResume(resume)
    }
    
    suspend fun updateResume(resume: Resume) {
        resumeDao.updateResume(resume)
    }
    
    suspend fun deleteResume(resume: Resume) {
        resumeDao.deleteResume(resume)
    }
    
    // ==================== 學術成就操作 ====================
    
    fun getAcademicAchievements(resumeId: String): Flow<List<AcademicAchievement>> {
        return resumeDao.getAcademicAchievements(resumeId)
    }
    
    fun getAcademicAchievementsByCategory(resumeId: String, category: String): Flow<List<AcademicAchievement>> {
        return resumeDao.getAcademicAchievementsByCategory(resumeId, category)
    }
    
    suspend fun addAcademicAchievement(achievement: AcademicAchievement) {
        resumeDao.insertAcademicAchievement(achievement)
        updateResumeStatistics(achievement.resumeId)
    }
    
    suspend fun updateAcademicAchievement(achievement: AcademicAchievement) {
        resumeDao.updateAcademicAchievement(achievement)
        updateResumeStatistics(achievement.resumeId)
    }
    
    suspend fun deleteAcademicAchievement(achievement: AcademicAchievement) {
        resumeDao.deleteAcademicAchievement(achievement)
        updateResumeStatistics(achievement.resumeId)
    }
    
    // ==================== 課外活動操作 ====================
    
    fun getExtracurricularActivities(resumeId: String): Flow<List<ExtracurricularActivity>> {
        return resumeDao.getExtracurricularActivities(resumeId)
    }
    
    fun getOngoingActivities(resumeId: String): Flow<List<ExtracurricularActivity>> {
        return resumeDao.getOngoingActivities(resumeId)
    }
    
    suspend fun addExtracurricularActivity(activity: ExtracurricularActivity) {
        resumeDao.insertExtracurricularActivity(activity)
        updateResumeStatistics(activity.resumeId)
    }
    
    suspend fun updateExtracurricularActivity(activity: ExtracurricularActivity) {
        resumeDao.updateExtracurricularActivity(activity)
        updateResumeStatistics(activity.resumeId)
    }
    
    suspend fun deleteExtracurricularActivity(activity: ExtracurricularActivity) {
        resumeDao.deleteExtracurricularActivity(activity)
        updateResumeStatistics(activity.resumeId)
    }
    
    // ==================== 志願服務操作 ====================
    
    fun getVolunteerServices(resumeId: String): Flow<List<VolunteerService>> {
        return resumeDao.getVolunteerServices(resumeId)
    }
    
    suspend fun getTotalVolunteerHours(resumeId: String): Int {
        return resumeDao.getTotalVolunteerHours(resumeId) ?: 0
    }
    
    suspend fun addVolunteerService(service: VolunteerService) {
        resumeDao.insertVolunteerService(service)
        updateResumeStatistics(service.resumeId)
    }
    
    suspend fun updateVolunteerService(service: VolunteerService) {
        resumeDao.updateVolunteerService(service)
        updateResumeStatistics(service.resumeId)
    }
    
    suspend fun deleteVolunteerService(service: VolunteerService) {
        resumeDao.deleteVolunteerService(service)
        updateResumeStatistics(service.resumeId)
    }
    
    // ==================== 技能證書操作 ====================
    
    fun getSkillCertificates(resumeId: String): Flow<List<SkillCertificate>> {
        return resumeDao.getSkillCertificates(resumeId)
    }
    
    fun getVerifiedCertificates(resumeId: String): Flow<List<SkillCertificate>> {
        return resumeDao.getVerifiedCertificates(resumeId)
    }
    
    suspend fun addSkillCertificate(certificate: SkillCertificate) {
        resumeDao.insertSkillCertificate(certificate)
        updateResumeStatistics(certificate.resumeId)
    }
    
    suspend fun updateSkillCertificate(certificate: SkillCertificate) {
        resumeDao.updateSkillCertificate(certificate)
        updateResumeStatistics(certificate.resumeId)
    }
    
    suspend fun deleteSkillCertificate(certificate: SkillCertificate) {
        resumeDao.deleteSkillCertificate(certificate)
        updateResumeStatistics(certificate.resumeId)
    }
    
    // ==================== 個人項目操作 ====================
    
    fun getPersonalProjects(resumeId: String): Flow<List<PersonalProject>> {
        return resumeDao.getPersonalProjects(resumeId)
    }
    
    fun getOngoingProjects(resumeId: String): Flow<List<PersonalProject>> {
        return resumeDao.getOngoingProjects(resumeId)
    }
    
    suspend fun addPersonalProject(project: PersonalProject) {
        resumeDao.insertPersonalProject(project)
        updateResumeStatistics(project.resumeId)
    }
    
    suspend fun updatePersonalProject(project: PersonalProject) {
        resumeDao.updatePersonalProject(project)
        updateResumeStatistics(project.resumeId)
    }
    
    suspend fun deletePersonalProject(project: PersonalProject) {
        resumeDao.deletePersonalProject(project)
        updateResumeStatistics(project.resumeId)
    }
    
    // ==================== 統計數據操作 ====================
    
    suspend fun getResumeStatistics(resumeId: String): ResumeStatistics? {
        return resumeDao.getResumeStatistics(resumeId)
    }
    
    suspend fun getResumeSummary(resumeId: String): ResumeSummary {
        return resumeDao.getResumeSummary(resumeId)
    }
    
    // ==================== 時間軸操作 ====================
    
    fun getTimelineItems(resumeId: String): Flow<List<TimelineItem>> {
        return resumeDao.getTimelineItems(resumeId)
    }
    
    // ==================== 私有方法 ====================
    
    private suspend fun updateResumeStatistics(resumeId: String) {
        val summary = getResumeSummary(resumeId)
        val statistics = ResumeStatistics(
            id = "${resumeId}_stats",
            resumeId = resumeId,
            totalAchievements = summary.achievementCount,
            totalActivities = summary.activityCount,
            totalVolunteerHours = summary.volunteerHours,
            totalCertificates = summary.certificateCount,
            totalProjects = summary.projectCount,
            lastUpdated = java.util.Date()
        )
        resumeDao.insertResumeStatistics(statistics)
    }
}
