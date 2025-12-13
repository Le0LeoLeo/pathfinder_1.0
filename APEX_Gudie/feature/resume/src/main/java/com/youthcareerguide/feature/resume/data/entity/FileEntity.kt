package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import java.util.UUID

/**
 * 文件管理實體類
 * 用於儲存用戶上傳的獎狀、成績單、證書等文件信息
 */
@Entity(
    tableName = "files",
    foreignKeys = [
        ForeignKey(
            entity = UserBasicInfoEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"]), Index(value = ["academicYear"]), Index(value = ["category"])]
)
data class FileEntity(
    @PrimaryKey
    val fileId: String = UUID.randomUUID().toString(),
    
    // 關聯用戶
    val userId: String,
    
    // 文件基本信息
    val originalFileName: String,
    val fileType: String, // "PDF", "PNG", "JPG", "JPEG"
    val fileSize: Long, // bytes
    val fileMimeType: String,
    
    // 儲存路徑（加密）
    val encryptedFilePath: String,
    val thumbnailPath: String? = null,
    
    // 分類與標籤
    val category: String, // "學業", "競賽", "志工", "證書", "其他"
    val tags: String = "[]", // JSON Array: ["數學", "全國"]
    val description: String? = null,
    
    // 學年歸屬
    val academicYear: String, // "高一", "高二", "高三", "大學"
    val semester: String? = null, // "上學期", "下學期"
    
    // OCR 狀態
    val ocrStatus: String = "pending", // "pending", "processing", "completed", "failed"
    val ocrResultId: String? = null,
    val ocrErrorMessage: String? = null,
    
    // AI 分析狀態
    val aiAnalysisStatus: String = "pending", // "pending", "processing", "completed", "failed", "skipped"
    val aiAnalysisId: String? = null,
    val aiErrorMessage: String? = null,
    
    // 重要性標記
    val importance: String = "medium", // "high", "medium", "low"
    val isFavorite: Boolean = false,
    
    // 元數據
    val uploadedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    
    // 備註
    val remarks: String? = null, // 如：「此證書已公證」
    
    // 審核狀態（可選）
    val verificationStatus: String = "unverified" // "unverified", "verified", "rejected"
)

