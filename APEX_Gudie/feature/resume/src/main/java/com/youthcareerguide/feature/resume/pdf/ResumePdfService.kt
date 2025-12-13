package com.youthcareerguide.feature.resume.pdf

import android.content.Context
import com.youthcareerguide.feature.resume.data.repository.ResumeRepository
import com.youthcareerguide.feature.resume.data.repository.ResumeDataRepository
import com.youthcareerguide.feature.resume.data.repository.UserBasicInfoRepository
import com.youthcareerguide.feature.resume.data.repository.ResumeTemplateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 履历PDF服务
 * 整合数据加载和PDF生成功能
 */
class ResumePdfService(
    private val context: Context,
    private val resumeRepository: ResumeRepository,
    private val resumeDataRepository: ResumeDataRepository,
    private val userBasicInfoRepository: UserBasicInfoRepository,
    private val templateRepository: ResumeTemplateRepository
) {
    
    private val pdfGenerator = PdfGenerator(context)
    
    /**
     * 生成履历PDF
     * @param resumeId 履历ID
     * @return 生成的PDF文件
     */
    suspend fun generateResumePdf(resumeId: String, userId: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. 加载履历基本信息
            val resume = resumeRepository.getResumeById(resumeId).first()
                ?: return@withContext Result.failure(Exception("找不到履历"))
            
            // 2. 加载模板
            val template = templateRepository.getTemplateById(resume.templateId)
                ?: return@withContext Result.failure(Exception("找不到模板"))
            
            // 3. 加载个人基本信息
            val basicInfo = userBasicInfoRepository.getUserBasicInfo(userId).first()
            
            // 4. 加载履历数据项
            val resumeData = resumeDataRepository.getAllResumeData(userId).first()
            
            // 5. 生成PDF
            pdfGenerator.generatePdf(
                resume = resume,
                template = template,
                basicInfo = basicInfo,
                resumeData = resumeData
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 生成履历预览PDF（使用默认模板）
     * @param userId 用户ID
     * @param templateId 模板ID
     * @return 生成的PDF文件
     */
    suspend fun generatePreviewPdf(
        userId: String,
        templateId: String = "simple"
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. 加载模板
            val template = templateRepository.getTemplateById(templateId)
                ?: return@withContext Result.failure(Exception("找不到模板"))
            
            // 2. 加载个人基本信息
            val basicInfo = userBasicInfoRepository.getUserBasicInfo(userId).first()
            
            // 3. 加载所有履历数据（显示的数据项）
            val resumeData = resumeDataRepository.getAllResumeData(userId).first()
                .filter { it.isPublic } // 只显示公开的数据
            
            // 4. 创建临时履历对象
            val tempResume = com.youthcareerguide.feature.resume.data.entity.ResumeEntity(
                id = "preview",
                name = "我的履历",
                originalFileName = null,
                originalFilePath = null,
                copiedFilePath = null,
                ocrText = null,
                aiAnalysis = null,
                templateId = templateId,
                templateData = "{}",
                pdfPath = null,
                createdAt = java.util.Date(),
                updatedAt = java.util.Date()
            )
            
            // 5. 生成PDF
            pdfGenerator.generatePdf(
                resume = tempResume,
                template = template,
                basicInfo = basicInfo,
                resumeData = resumeData
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


