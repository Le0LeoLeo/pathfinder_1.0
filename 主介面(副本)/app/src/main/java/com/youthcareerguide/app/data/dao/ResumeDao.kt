package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.model.*
import kotlinx.coroutines.flow.Flow

/**
 * 履歷資料存取物件
 * 整合所有履歷相關的資料操作
 */
@Dao
interface ResumeDao {
    // UserProfile
    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    fun getUserProfile(userId: String): Flow<UserProfile?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)
    
    @Update
    suspend fun updateUserProfile(userProfile: UserProfile)
    
    // Certificate
    @Query("SELECT * FROM certificates WHERE userId = :userId ORDER BY dateObtained DESC")
    fun getAllCertificates(userId: String): Flow<List<Certificate>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: Certificate)
    
    @Update
    suspend fun updateCertificate(certificate: Certificate)
    
    @Delete
    suspend fun deleteCertificate(certificate: Certificate)
    
    @Query("SELECT COUNT(*) FROM certificates WHERE userId = :userId")
    fun getCertificateCount(userId: String): Flow<Int>
    
    // Award
    @Query("SELECT * FROM awards WHERE userId = :userId ORDER BY dateReceived DESC")
    fun getAllAwards(userId: String): Flow<List<Award>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAward(award: Award)
    
    @Update
    suspend fun updateAward(award: Award)
    
    @Delete
    suspend fun deleteAward(award: Award)
    
    @Query("SELECT COUNT(*) FROM awards WHERE userId = :userId")
    fun getAwardCount(userId: String): Flow<Int>
    
    // VolunteerRecord
    @Query("SELECT * FROM volunteer_records WHERE userId = :userId ORDER BY startDate DESC")
    fun getAllVolunteerRecords(userId: String): Flow<List<VolunteerRecord>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteerRecord(volunteerRecord: VolunteerRecord)
    
    @Update
    suspend fun updateVolunteerRecord(volunteerRecord: VolunteerRecord)
    
    @Delete
    suspend fun deleteVolunteerRecord(volunteerRecord: VolunteerRecord)
    
    @Query("SELECT SUM(hours) FROM volunteer_records WHERE userId = :userId")
    fun getTotalVolunteerHours(userId: String): Flow<Int>
    
    // GradeReport
    @Query("SELECT * FROM grade_reports WHERE userId = :userId ORDER BY level, semester")
    fun getAllGradeReports(userId: String): Flow<List<GradeReport>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeReport(gradeReport: GradeReport)
    
    @Update
    suspend fun updateGradeReport(gradeReport: GradeReport)
    
    @Delete
    suspend fun deleteGradeReport(gradeReport: GradeReport)
    
    @Query("SELECT * FROM grade_reports WHERE userId = :userId AND level = :gradeLevel")
    fun getGradeReportsByLevel(userId: String, gradeLevel: String): Flow<List<GradeReport>>
}
