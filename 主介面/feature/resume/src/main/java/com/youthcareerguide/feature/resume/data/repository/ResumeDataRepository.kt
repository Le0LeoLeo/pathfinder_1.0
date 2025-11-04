package com.youthcareerguide.feature.resume.data.repository

import com.youthcareerguide.feature.resume.data.dao.ResumeDataDao
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 履历数据Repository
 * 管理履历数据项的增删改查
 */
@Singleton
class ResumeDataRepository @Inject constructor(
    private val resumeDataDao: ResumeDataDao
) {

    /**
     * 获取用户的所有履历数据
     */
    fun getAllResumeData(userId: String): Flow<List<ResumeDataEntity>> {
        return resumeDataDao.getAllResumeData(userId)
    }

    /**
     * 根据类型获取履历数据
     */
    fun getResumeDataByType(userId: String, type: ResumeDataEntity.DataType): Flow<List<ResumeDataEntity>> {
        return resumeDataDao.getResumeDataByType(userId, type)
    }

    /**
     * 根据ID获取履历数据
     */
    fun getResumeDataById(id: String): Flow<ResumeDataEntity?> {
        return flow {
            emit(resumeDataDao.getResumeDataById(id))
        }
    }

    /**
     * 获取某类型的数据数量
     */
    fun getCountByType(userId: String, type: ResumeDataEntity.DataType): Flow<Int> {
        return resumeDataDao.getCountByType(userId, type)
    }

    /**
     * 创建履历数据
     */
    suspend fun createResumeData(data: ResumeDataEntity) {
        resumeDataDao.insertResumeData(data)
    }

    /**
     * 更新履历数据
     */
    suspend fun updateResumeData(data: ResumeDataEntity) {
        resumeDataDao.updateResumeData(data)
    }

    /**
     * 删除履历数据
     */
    suspend fun deleteResumeData(data: ResumeDataEntity) {
        resumeDataDao.deleteResumeData(data)
    }

    /**
     * 根据ID删除履历数据
     */
    suspend fun deleteResumeDataById(id: String) {
        resumeDataDao.deleteResumeDataById(id)
    }
}

