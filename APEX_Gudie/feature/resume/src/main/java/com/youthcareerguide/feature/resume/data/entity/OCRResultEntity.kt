package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import java.util.UUID

/**
 * OCR 識別結果實體類
 * 儲存百度 OCR 的識別結果
 */
@Entity(
    tableName = "ocr_results",
    foreignKeys = [
        ForeignKey(
            entity = FileEntity::class,
            parentColumns = ["fileId"],
            childColumns = ["fileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["fileId"]), Index(value = ["userId"])]
)
data class OCRResultEntity(
    @PrimaryKey
    val ocrId: String = UUID.randomUUID().toString(),
    
    // 關聯
    val fileId: String,
    val userId: String,
    
    // OCR 原始結果
    val rawText: String, // 完整的識別文字
    val confidence: Double, // 識別信心度 0-1
    val language: String, // "CHN_ENG", "CHN", "ENG"
    
    // 結構化數據（JSON）
    val structuredData: String? = null, // 解析後的結構化數據
    /**
     * 結構化數據範例：
     * {
     *   "award_name": "全國科展第一名",
     *   "date": "2024-05-15",
     *   "issuer": "教育部",
     *   "recipient": "王小明"
     * }
     */
    
    // 用戶修正
    val correctedText: String? = null, // 用戶修正後的文字
    val isCorrected: Boolean = false,
    val correctedFields: String? = null, // JSON: 記錄哪些欄位被修正
    
    // 識別詳細信息
    val wordsCount: Int = 0,
    val linesCount: Int = 0,
    val orientation: Int = 0, // 圖片方向
    
    // 表格識別結果（成績單專用）
    val isTable: Boolean = false,
    val tableData: String? = null, // JSON 格式的表格數據
    
    // 識別引擎信息
    val ocrEngine: String = "baidu", // "baidu", "google", "local"
    val engineVersion: String? = null,
    
    // 處理時間
    val processingTimeMs: Long = 0,
    val processedAt: Long = System.currentTimeMillis(),
    val correctedAt: Long? = null
)

