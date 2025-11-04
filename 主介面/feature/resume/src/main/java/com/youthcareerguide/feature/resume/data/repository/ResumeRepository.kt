package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import com.youthcareerguide.feature.resume.data.dao.*
import com.youthcareerguide.feature.resume.data.entity.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResumeRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val resumeDao: ResumeDao,
    private val userBasicInfoDao: UserBasicInfoDao,
    private val templateDao: ResumeTemplateDao,
    private val fileRepository: FileRepository,
    private val ocrRepository: OCRRepository,
    private val aiRepository: AIAnalysisRepository,
    private val timelineRepository: TimelineRepository,
    private val versionRepository: ResumeVersionRepository
) {
    // ==================== 履歷 CRUD ====================
    
    suspend fun createResume(resume: ResumeEntity): Long = withContext(Dispatchers.IO) {
        resumeDao.insertResume(resume)
        return@withContext 0L // Room insert 返回 Unit，我们返回假ID
    }
    
    suspend fun updateResume(resume: ResumeEntity): Unit = withContext(Dispatchers.IO) {
        resumeDao.updateResume(resume)
    }
    
    suspend fun deleteResume(resumeId: String): Unit = withContext(Dispatchers.IO) {
        resumeDao.deleteResumeById(resumeId)
    }
    
    fun getResumeById(resumeId: String): Flow<ResumeEntity?> = flow {
        val resume = withContext(Dispatchers.IO) {
            resumeDao.getResumeById(resumeId)
        }
        emit(resume)
    }
    
    fun getAllResumes(): Flow<List<ResumeEntity>> {
        return resumeDao.getAllResumes()
    }
    
    suspend fun getResumeByIdOnce(resumeId: String): ResumeEntity? = withContext(Dispatchers.IO) {
        resumeDao.getResumeById(resumeId)
    }
    
    // ==================== 模板管理 ====================
    
    fun getAllActiveTemplates(): Flow<List<ResumeTemplateEntity>> {
        return templateDao.getAllActiveTemplates()
    }
    
    suspend fun getTemplateById(templateId: String): ResumeTemplateEntity? = withContext(Dispatchers.IO) {
        templateDao.getTemplateById(templateId)
    }
    
    fun getDefaultTemplates(): Flow<List<ResumeTemplateEntity>> = flow {
        val templates = withContext(Dispatchers.IO) {
            templateDao.getDefaultTemplates()
        }
        emit(templates)
    }
}


