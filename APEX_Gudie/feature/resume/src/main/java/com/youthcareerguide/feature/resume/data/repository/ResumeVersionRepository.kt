package com.youthcareerguide.feature.resume.data.repository

import com.youthcareerguide.feature.resume.data.dao.ResumeVersionDao
import com.youthcareerguide.feature.resume.data.entity.ResumeVersionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResumeVersionRepository @Inject constructor(
    private val versionDao: ResumeVersionDao
) {
    // ==================== 版本 CRUD ====================
    
    suspend fun createVersion(version: ResumeVersionEntity): Long = withContext(Dispatchers.IO) {
        versionDao.insertVersion(version)
    }
    
    suspend fun updateVersion(version: ResumeVersionEntity): Unit = withContext(Dispatchers.IO) {
        versionDao.updateVersion(version)
    }
    
    suspend fun deleteVersion(versionId: String): Unit = withContext(Dispatchers.IO) {
        versionDao.deleteVersionById(versionId)
    }
    
    fun getAllVersions(resumeId: String): Flow<List<ResumeVersionEntity>> {
        return versionDao.getAllVersionsByResume(resumeId)
    }
}
