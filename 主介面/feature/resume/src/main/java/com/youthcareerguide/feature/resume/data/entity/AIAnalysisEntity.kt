package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import java.util.UUID

/**
 * AI 分析結果實體類
 * 儲存 DeepSeek AI 對履歷內容的分析結果
 */
@Entity(
    tableName = "ai_analyses",
    foreignKeys = [
        ForeignKey(
            entity = OCRResultEntity::class,
            parentColumns = ["ocrId"],
            childColumns = ["ocrId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FileEntity::class,
            parentColumns = ["fileId"],
            childColumns = ["fileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["ocrId"]), Index(value = ["fileId"]), Index(value = ["userId"])]
)
data class AIAnalysisEntity(
    @PrimaryKey
    val analysisId: String = UUID.randomUUID().toString(),
    
    // 關聯
    val ocrId: String,
    val fileId: String,
    val userId: String,
    
    // 合理性評分
    val reasonabilityScore: Int, // 0-100
    val scoreBreakdown: String? = null, // JSON: 各項評分細節
    /**
     * {
     *   "time_logic": 90,
     *   "content_credibility": 85,
     *   "description_quality": 95
     * }
     */
    
    // 問題清單（JSON Array）
    val issues: String = "[]",
    /**
     * [
     *   {
     *     "type": "邏輯矛盾",
     *     "severity": "high",
     *     "description": "獎項日期在學期日期之後",
     *     "location": "第2行",
     *     "suggestion": "請檢查日期是否正確"
     *   }
     * ]
     */
    
    // 整體評估
    val overallAssessment: String,
    val assessmentCategory: String = "good", // "excellent", "good", "fair", "poor"
    
    // 建議修改（JSON Array）
    val suggestions: String = "[]",
    /**
     * [
     *   {
     *     "field": "award_date",
     *     "current": "2024年5月",
     *     "suggested": "2024-05-15",
     *     "reason": "日期格式統一"
     *   }
     * ]
     */
    
    // 檢測到的問題類型
    val hasLogicError: Boolean = false,
    val hasExaggeration: Boolean = false,
    val hasContradiction: Boolean = false,
    val hasFormatIssue: Boolean = false,
    
    // AI 模型信息
    val aiModel: String = "deepseek-chat",
    val modelVersion: String? = null,
    
    // 用戶反饋
    val userFeedback: String? = null, // "accepted", "rejected", "modified", "ignored"
    val userFeedbackComment: String? = null,
    val feedbackAt: Long? = null,
    
    // 處理信息
    val processingTimeMs: Long = 0,
    val analyzedAt: Long = System.currentTimeMillis(),
    
    // 原始 AI 響應（用於調試）
    val rawResponse: String? = null
)

