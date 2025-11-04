package com.resumebuilder.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.resumebuilder.ai.data.local.converter.Converters

/**
 * 履历实体类
 */
@Entity(tableName = "resumes")
@TypeConverters(Converters::class)
data class ResumeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 基本信息
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    
    // 原始文件信息
    val originalFilePath: String? = null,
    val originalFileName: String? = null,
    val copiedFilePath: String? = null, // app内部存储的副本路径
    
    // OCR提取的原始文本
    val ocrRawText: String? = null,
    val ocrProcessedAt: Long? = null,
    
    // AI分析结果（JSON格式）
    val aiAnalysisResult: String? = null,
    val aiProcessedAt: Long? = null,
    
    // 选择的模板
    val templateId: String? = null,
    val templateName: String? = null,
    
    // 用户编辑后的内容（JSON格式）
    val editedContent: String? = null,
    
    // 生成的PDF路径
    val generatedPdfPath: String? = null,
    val generatedAt: Long? = null,
    
    // 状态
    val status: ResumeStatus = ResumeStatus.DRAFT
)

enum class ResumeStatus {
    DRAFT,          // 草稿
    OCR_PROCESSING, // OCR处理中
    AI_ANALYZING,   // AI分析中
    READY,          // 准备就绪
    GENERATED       // 已生成
}

