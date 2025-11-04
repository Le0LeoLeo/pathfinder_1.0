package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 履歷模板實體類
 * 儲存履歷模板的配置信息
 */
@Entity(tableName = "resume_templates")
data class ResumeTemplateEntity(
    @PrimaryKey
    val id: String,
    val name: String, // 模板名稱
    val description: String, // 模板描述
    val category: String, // 模板分類（簡約、專業、創意、現代）
    val previewImagePath: String?, // 預覽圖片路徑
    val templateConfig: String, // 模板配置 JSON
    val isDefault: Boolean = false, // 是否為預設模板
    val isActive: Boolean = true, // 是否啟用
    val createdAt: Date,
    val updatedAt: Date
)
