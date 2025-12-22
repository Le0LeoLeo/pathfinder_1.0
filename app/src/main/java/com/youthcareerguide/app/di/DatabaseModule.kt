package com.youthcareerguide.app.di

import android.content.Context
import androidx.room.Room
// 移除不存在的 appcpa 依賴
// import com.example.appcpa.data.database.AppDatabase as AppcpaDatabase
// import com.example.appcpa.data.dao.ResumeDao as AppcpaResumeDao
import com.youthcareerguide.app.data.database.DocumentDatabase
import com.youthcareerguide.app.data.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import javax.inject.Qualifier

/**
 * 限定符：用於區分不同的 ResumeDao
 */
// 移除不需要的限定符
// @Qualifier
// @Retention(AnnotationRetention.BINARY)
// annotation class AppcpaResumeDaoQualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DocumentResumeDaoQualifier

/**
 * 資料庫模組
 * 提供所有資料庫和 DAO 的依賴注入
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    // 移除不存在的 AppcpaDatabase 提供方法
    // @Provides
    // @Singleton
    // fun provideAppcpaDatabase(@ApplicationContext context: Context): AppcpaDatabase {
    //     return Room.databaseBuilder(
    //         context.applicationContext,
    //         AppcpaDatabase::class.java,
    //         "app_database"
    //     )
    //     .fallbackToDestructiveMigration()
    //     .build()
    // }
    
    @Provides
    @Singleton
    fun provideDocumentDatabase(@ApplicationContext context: Context): DocumentDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            DocumentDatabase::class.java,
            "document_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    
    // 移除不存在的 AppcpaResumeDao 提供方法
    // @Provides
    // @AppcpaResumeDaoQualifier
    // fun provideAppcpaResumeDao(database: AppcpaDatabase): AppcpaResumeDao {
    //     return database.resumeDao()
    // }
    
    // Create a combined ResumeDao for UserSetupViewModel and ResumeViewModel
    @Provides
    @DocumentResumeDaoQualifier
    fun provideResumeDao(documentDatabase: DocumentDatabase): ResumeDao {
        return object : ResumeDao {
            private val userProfileDao = documentDatabase.userProfileDao()
            private val certificateDao = documentDatabase.certificateDao()
            private val awardDao = documentDatabase.awardDao()
            private val gradeReportDao = documentDatabase.gradeReportDao()
            private val volunteerRecordDao = documentDatabase.volunteerRecordDao()
            
            override fun getUserProfile(userId: String) = userProfileDao.getUserProfileFlow(userId)
            override suspend fun insertUserProfile(userProfile: com.youthcareerguide.app.data.model.UserProfile) = userProfileDao.insertUserProfile(userProfile)
            override suspend fun updateUserProfile(userProfile: com.youthcareerguide.app.data.model.UserProfile) = userProfileDao.updateUserProfile(userProfile)
            
            override fun getAllCertificates(userId: String) = certificateDao.getCertificatesByUserFlow(userId)
            override suspend fun getCertificateById(certificateId: String) = certificateDao.getCertificateById(certificateId)
            override suspend fun insertCertificate(certificate: com.youthcareerguide.app.data.model.Certificate) = certificateDao.insertCertificate(certificate)
            override suspend fun updateCertificate(certificate: com.youthcareerguide.app.data.model.Certificate) = certificateDao.updateCertificate(certificate)
            override suspend fun deleteCertificate(certificate: com.youthcareerguide.app.data.model.Certificate) = certificateDao.deleteCertificate(certificate)
            override suspend fun deleteCertificateById(certificateId: String) = certificateDao.deleteCertificateById(certificateId)
            override fun getCertificateCount(userId: String) = kotlinx.coroutines.flow.flow { emit(certificateDao.getCertificateCount(userId)) }
            
            override fun getAllAwards(userId: String) = awardDao.getAwardsByUserFlow(userId)
            override suspend fun getAwardById(awardId: String) = awardDao.getAwardById(awardId)
            override suspend fun insertAward(award: com.youthcareerguide.app.data.model.Award) = awardDao.insertAward(award)
            override suspend fun updateAward(award: com.youthcareerguide.app.data.model.Award) = awardDao.updateAward(award)
            override suspend fun deleteAward(award: com.youthcareerguide.app.data.model.Award) = awardDao.deleteAward(award)
            override suspend fun deleteAwardById(awardId: String) = awardDao.deleteAwardById(awardId)
            override fun getAwardCount(userId: String) = kotlinx.coroutines.flow.flow { emit(awardDao.getAwardCount(userId)) }
            
            override fun getAllVolunteerRecords(userId: String) = volunteerRecordDao.getVolunteerRecordsByUserFlow(userId)
            override suspend fun getVolunteerRecordById(recordId: String) = volunteerRecordDao.getVolunteerRecordById(recordId)
            override suspend fun insertVolunteerRecord(volunteerRecord: com.youthcareerguide.app.data.model.VolunteerRecord) = volunteerRecordDao.insertVolunteerRecord(volunteerRecord)
            override suspend fun updateVolunteerRecord(volunteerRecord: com.youthcareerguide.app.data.model.VolunteerRecord) = volunteerRecordDao.updateVolunteerRecord(volunteerRecord)
            override suspend fun deleteVolunteerRecord(volunteerRecord: com.youthcareerguide.app.data.model.VolunteerRecord) = volunteerRecordDao.deleteVolunteerRecord(volunteerRecord)
            override suspend fun deleteVolunteerRecordById(recordId: String) = volunteerRecordDao.deleteVolunteerRecordById(recordId)
            override fun getTotalVolunteerHours(userId: String) = kotlinx.coroutines.flow.flow { emit(volunteerRecordDao.getTotalVolunteerHours(userId)) }
            
            override fun getAllGradeReports(userId: String) = gradeReportDao.getGradeReportsByUserFlow(userId)
            override suspend fun getGradeReportById(reportId: String) = gradeReportDao.getGradeReportById(reportId)
            override suspend fun insertGradeReport(gradeReport: com.youthcareerguide.app.data.model.GradeReport) = gradeReportDao.insertGradeReport(gradeReport)
            override suspend fun updateGradeReport(gradeReport: com.youthcareerguide.app.data.model.GradeReport) = gradeReportDao.updateGradeReport(gradeReport)
            override suspend fun deleteGradeReport(gradeReport: com.youthcareerguide.app.data.model.GradeReport) = gradeReportDao.deleteGradeReport(gradeReport)
            override suspend fun deleteGradeReportById(reportId: String) = gradeReportDao.deleteGradeReportById(reportId)
            override fun getGradeReportsByLevel(userId: String, gradeLevel: String) = gradeReportDao.getGradeReportsByLevelFlow(userId, gradeLevel)
        }
    }
    
    @Provides
    fun provideUserProfileDao(database: DocumentDatabase): UserProfileDao {
        return database.userProfileDao()
    }
    
    @Provides
    fun provideCertificateDao(database: DocumentDatabase): CertificateDao {
        return database.certificateDao()
    }
    
    @Provides
    fun provideAwardDao(database: DocumentDatabase): AwardDao {
        return database.awardDao()
    }
    
    @Provides
    fun provideGradeReportDao(database: DocumentDatabase): GradeReportDao {
        return database.gradeReportDao()
    }
    
    @Provides
    fun provideVolunteerRecordDao(database: DocumentDatabase): VolunteerRecordDao {
        return database.volunteerRecordDao()
    }
}
