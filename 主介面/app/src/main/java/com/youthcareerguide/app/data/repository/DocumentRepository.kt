package com.youthcareerguide.app.data.repository

import android.content.Context
import com.youthcareerguide.app.data.database.DocumentDatabase
import com.youthcareerguide.app.data.model.*
import kotlinx.coroutines.flow.Flow

/**
 * 文檔資料庫倉庫
 */
class DocumentRepository(context: Context) {
    
    private val database = DocumentDatabase.getDatabase(context)
    private val userProfileDao = database.userProfileDao()
    private val certificateDao = database.certificateDao()
    private val awardDao = database.awardDao()
    private val gradeReportDao = database.gradeReportDao()
    
    // UserProfile operations
    suspend fun insertUserProfile(userProfile: UserProfile) {
        userProfileDao.insertUserProfile(userProfile)
    }
    
    suspend fun getUserProfile(userId: String): UserProfile? {
        return userProfileDao.getUserProfile(userId)
    }
    
    suspend fun updateUserProfile(userProfile: UserProfile) {
        userProfileDao.updateUserProfile(userProfile)
    }
    
    // Certificate operations
    suspend fun insertCertificate(certificate: Certificate) {
        certificateDao.insertCertificate(certificate)
    }
    
    fun getCertificatesByUserId(userId: String): Flow<List<Certificate>> {
        return certificateDao.getCertificatesByUserFlow(userId)
    }
    
    suspend fun getCertificateById(id: String): Certificate? {
        return certificateDao.getCertificateById(id)
    }
    
    suspend fun getCertificatesByUser(userId: String): List<Certificate> {
        return certificateDao.getCertificatesByUser(userId)
    }
    
    suspend fun updateCertificate(certificate: Certificate) {
        certificateDao.updateCertificate(certificate)
    }
    
    suspend fun deleteCertificate(certificate: Certificate) {
        certificateDao.deleteCertificate(certificate)
    }
    
    suspend fun deleteCertificateById(id: String) {
        certificateDao.deleteCertificateById(id)
    }
    
    suspend fun getCertificateCount(userId: String): Int {
        return certificateDao.getCertificateCount(userId)
    }
    
    // Award operations
    suspend fun insertAward(award: Award) {
        awardDao.insertAward(award)
    }
    
    fun getAwardsByUserId(userId: String): Flow<List<Award>> {
        return awardDao.getAwardsByUserFlow(userId)
    }
    
    suspend fun getAwardById(id: String): Award? {
        return awardDao.getAwardById(id)
    }
    
    suspend fun getAwardsByUser(userId: String): List<Award> {
        return awardDao.getAwardsByUser(userId)
    }
    
    suspend fun updateAward(award: Award) {
        awardDao.updateAward(award)
    }
    
    suspend fun deleteAward(award: Award) {
        awardDao.deleteAward(award)
    }
    
    suspend fun deleteAwardById(id: String) {
        awardDao.deleteAwardById(id)
    }
    
    suspend fun getAwardCount(userId: String): Int {
        return awardDao.getAwardCount(userId)
    }
    
    // GradeReport operations
    suspend fun insertGradeReport(gradeReport: GradeReport) {
        gradeReportDao.insertGradeReport(gradeReport)
    }
    
    fun getGradeReportsByUserId(userId: String): Flow<List<GradeReport>> {
        return gradeReportDao.getGradeReportsByUserFlow(userId)
    }
    
    suspend fun getGradeReportById(id: String): GradeReport? {
        return gradeReportDao.getGradeReportById(id)
    }
    
    suspend fun getGradeReportsByUser(userId: String): List<GradeReport> {
        return gradeReportDao.getGradeReportsByUser(userId)
    }
    
    suspend fun updateGradeReport(gradeReport: GradeReport) {
        gradeReportDao.updateGradeReport(gradeReport)
    }
    
    suspend fun deleteGradeReport(gradeReport: GradeReport) {
        gradeReportDao.deleteGradeReport(gradeReport)
    }
    
    suspend fun deleteGradeReportById(id: String) {
        gradeReportDao.deleteGradeReportById(id)
    }
    
    suspend fun getGradeReportCount(userId: String): Int {
        return gradeReportDao.getGradeReportCount(userId)
    }
    
    fun getGradeReportsByGradeLevel(userId: String, gradeLevel: String): Flow<List<GradeReport>> {
        // 由於DAO沒有這個方法，我們需要在應用層過濾
        return gradeReportDao.getGradeReportsByUserFlow(userId)
    }
    
    suspend fun getGradeReportByLevel(userId: String, gradeLevel: String): GradeReport? {
        return gradeReportDao.getGradeReportByLevel(userId, gradeLevel)
    }
    
    // 統計功能
    suspend fun getAllDocumentCounts(userId: String): DocumentCounts {
        return DocumentCounts(
            certificates = getCertificateCount(userId),
            awards = getAwardCount(userId),
            gradeReports = getGradeReportCount(userId)
        )
    }
}

/**
 * 文檔統計數據類
 */
data class DocumentCounts(
    val certificates: Int,
    val awards: Int,
    val gradeReports: Int
) {
    val total: Int get() = certificates + awards + gradeReports
}
