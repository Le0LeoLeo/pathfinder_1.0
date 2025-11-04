package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import android.net.Uri
import com.youthcareerguide.feature.resume.data.dao.ResumeDataDao
import com.youthcareerguide.feature.resume.data.dao.UserBasicInfoDao
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.model.ResumeStatistics
import com.youthcareerguide.feature.resume.data.model.DocumentExtractionResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.*

/**
 * 履历仓库
 */
class ResumeRepository(
    private val context: Context,
    private val userBasicInfoDao: UserBasicInfoDao,
    private val resumeDataDao: ResumeDataDao,
    private val baiduOcrRepository: BaiduOcrRepository,
    private val deepSeekRepository: DeepSeekRepository
) {
    
    /**
     * 获取用户基本信息
     */
    fun getUserBasicInfo(userId: String): Flow<UserBasicInfoEntity?> {
        return userBasicInfoDao.getUserBasicInfo(userId)
    }
    
    /**
     * 保存用户基本信息
     */
    suspend fun saveUserBasicInfo(userBasicInfo: UserBasicInfoEntity) {
        userBasicInfoDao.insertUserBasicInfo(userBasicInfo)
    }
    
    /**
     * 获取所有履历资料
     */
    fun getAllResumeData(userId: String): Flow<List<ResumeDataEntity>> {
        return resumeDataDao.getAllResumeData(userId)
    }
    
    /**
     * 根据类型获取履历资料
     */
    fun getResumeDataByType(userId: String, type: ResumeDataEntity.DataType): Flow<List<ResumeDataEntity>> {
        return resumeDataDao.getResumeDataByType(userId, type)
    }
    
    /**
     * 获取履历统计
     */
    fun getResumeStatistics(userId: String): Flow<ResumeStatistics> {
        val certificateCount = resumeDataDao.getCountByType(userId, ResumeDataEntity.DataType.CERTIFICATE)
        val volunteerCount = resumeDataDao.getCountByType(userId, ResumeDataEntity.DataType.VOLUNTEER)
        val awardCount = resumeDataDao.getCountByType(userId, ResumeDataEntity.DataType.AWARD)
        val transcripts = resumeDataDao.getResumeDataByType(userId, ResumeDataEntity.DataType.TRANSCRIPT)
        
        return combine(certificateCount, volunteerCount, awardCount, transcripts) { cert, vol, award, trans ->
            val hasGrade10 = trans.any { it.details?.contains("高一") == true || it.details?.contains("GRADE_10") == true }
            val hasGrade11 = trans.any { it.details?.contains("高二") == true || it.details?.contains("GRADE_11") == true }
            val hasGrade12 = trans.any { it.details?.contains("高三") == true || it.details?.contains("GRADE_12") == true }
            
            ResumeStatistics(
                certificateCount = cert,
                volunteerHours = vol,
                awardCount = award,
                hasGrade10Transcript = hasGrade10,
                hasGrade11Transcript = hasGrade11,
                hasGrade12Transcript = hasGrade12
            )
        }
    }
    
    /**
     * 添加履历资料
     */
    suspend fun addResumeData(resumeData: ResumeDataEntity) {
        resumeDataDao.insertResumeData(resumeData)
    }
    
    /**
     * 更新履历资料
     */
    suspend fun updateResumeData(resumeData: ResumeDataEntity) {
        resumeDataDao.updateResumeData(resumeData)
    }
    
    /**
     * 删除履历资料
     */
    suspend fun deleteResumeData(resumeData: ResumeDataEntity) {
        resumeDataDao.deleteResumeData(resumeData)
    }
    
    /**
     * 从文件提取资料信息
     */
    suspend fun extractDataFromFile(uri: Uri, dataType: ResumeDataEntity.DataType): Result<DocumentExtractionResult> {
        return try {
            // Step 1: 使用百度OCR提取文字
            val ocrResult = baiduOcrRepository.extractTextFromFile(uri)
            if (ocrResult.isFailure) {
                return Result.failure(ocrResult.exceptionOrNull() ?: Exception("OCR失败"))
            }
            
            val ocrText = ocrResult.getOrNull() ?: ""
            
            // Step 2: 使用DeepSeek AI分析文本
            val aiResult = deepSeekRepository.extractDocumentInfo(ocrText, dataType)
            if (aiResult.isFailure) {
                return Result.failure(aiResult.exceptionOrNull() ?: Exception("AI分析失败"))
            }
            
            Result.success(aiResult.getOrNull()!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


