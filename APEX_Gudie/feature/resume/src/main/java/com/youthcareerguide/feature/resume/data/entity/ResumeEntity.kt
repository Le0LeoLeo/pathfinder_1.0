package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 履歷實體類
 * 儲存用戶的履歷數據
 */
@Entity(tableName = "resumes")
data class ResumeEntity(
    @PrimaryKey
    val id: String,
    val name: String, // 履歷名稱
    val originalFileName: String?, // 原始文件名
    val originalFilePath: String?, // 原始文件路徑
    val copiedFilePath: String?, // 複製後的文件路徑
    val ocrText: String?, // OCR 提取的文字
    val aiAnalysis: String?, // AI 分析的 JSON 結果
    val templateId: String, // 使用的模板 ID
    val templateData: String, // 模板填充的數據
    val pdfPath: String?, // 生成的 PDF 路徑
    val createdAt: Date,
    val updatedAt: Date,
    val isFavorite: Boolean = false
)
