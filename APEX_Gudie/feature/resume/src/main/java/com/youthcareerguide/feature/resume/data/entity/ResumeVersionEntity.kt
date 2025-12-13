package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.TypeConverters
import com.youthcareerguide.feature.resume.data.converter.DateConverter
import java.util.Date
import java.util.UUID

/**
 * 履歷版本控制實體類（完整專業版）
 * 用於保存履歷的歷史版本和管理多個履歷變體
 * 
 * 核心功能：
 * 1. 版本歷史追踪
 * 2. 多目標履歷管理（不同學校/公司的版本）
 * 3. 變更對比
 * 4. PDF導出狀態追踪
 * 5. 自動保存支持
 */
@Entity(
    tableName = "resume_versions",
    foreignKeys = [
        ForeignKey(
            entity = ResumeEntity::class,
            parentColumns = ["id"],
            childColumns = ["resumeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["resumeId"]), 
        Index(value = ["versionNumber"]),
        Index(value = ["targetUniversity"]),
        Index(value = ["status"])
    ]
)
@TypeConverters(DateConverter::class)
data class ResumeVersionEntity(
    @PrimaryKey
    val versionId: String = UUID.randomUUID().toString(),
    val userId: String,
    
    // ========== 關聯履歷 ==========
    val resumeId: String,                  // 關聯的主履歷ID
    val versionNumber: Int,                // 版本號：1, 2, 3...
    val parentVersionId: String? = null,   // 父版本ID（基於哪個版本創建）
    
    // ========== 版本標識 ==========
    val versionName: String,               // 版本名稱（如："清華大學申請版"、"北京大學版"）
    val versionTag: String? = null,        // 版本標籤："v1.0", "v2.0-final", "draft-2024-10-30"
    val versionDescription: String? = null,// 版本說明
    val shortName: String? = null,         // 簡稱（如："清華版"）
    
    // ========== 目標信息 ==========
    val targetUniversity: String? = null,  // 目標大學
    val targetMajor: String? = null,       // 目標專業
    val targetDepartment: String? = null,  // 目標系所
    val targetProgram: String? = null,     // 目標項目（如："學士"、"碩士"、"博士"）
    val targetCountry: String? = null,     // 目標國家
    val applicationDeadline: Date? = null, // 申請截止日期
    val applicationYear: Int? = null,      // 申請年份
    val applicationSeason: String? = null, // 申請季節（"春季"、"秋季"）
    
    // ========== 完整內容快照（JSON）==========
    val contentSnapshot: String,           // 完整的履歷數據快照（JSON）
    /**
     * 完整的履歷數據快照格式：
     * {
     *   "basicInfo": {...},
     *   "education": [...],
     *   "certificates": [...],
     *   "awards": [...],
     *   "volunteer": [...],
     *   "skills": [...],
     *   "projects": [...],
     *   "activities": [...],
     *   "publications": [...],
     *   "selfIntroduction": "...",
     *   "coverLetter": "..."
     * }
     */
    
    // ========== 數據引用 ==========
    val includedDataIds: String,           // 包含的數據項ID列表（JSON數組）
    val excludedDataIds: String? = null,   // 排除的數據項ID列表（JSON數組）
    val customOrderIds: String? = null,    // 自定義排序的數據項ID列表（JSON數組）
    
    // ========== 變更追踪 ==========
    val changeSummary: String? = null,     // 變更摘要："新增2項獎項，修改自我介紹"
    val changedFields: String? = null,     // 變更字段（JSON數組）：["awards", "selfIntroduction"]
    val changeCount: Int = 0,              // 變更數量
    val diffFromParent: String? = null,    // 與父版本的差異（JSON）
    
    // ========== PDF 相關 ==========
    val pdfPath: String? = null,           // PDF文件路徑（本地）
    val pdfUrl: String? = null,            // PDF URL（雲端）
    val pdfWatermark: String? = null,      // 水印："draft", "final", "confidential"
    val pdfPassword: String? = null,       // PDF密碼（加密存儲）
    val pdfGeneratedAt: Date? = null,      // PDF生成時間
    val pdfFileSize: Long? = null,         // PDF文件大小（bytes）
    val pdfPageCount: Int? = null,         // PDF頁數
    
    // ========== 模板信息 ==========
    val templateId: String,                // 使用的模板ID
    val templateName: String?,             // 模板名稱快照
    val templateVersion: String? = null,   // 模板版本快照
    val templateSnapshot: String? = null,  // 模板配置快照（JSON）
    val customTemplateConfig: String? = null, // 自定義模板配置（JSON）
    
    // ========== 版本狀態 ==========
    val status: String = "draft",          // "draft", "in_review", "final", "submitted", "accepted", "rejected", "archived"
    val isActive: Boolean = false,         // 是否為當前使用版本
    val isFavorite: Boolean = false,       // 是否為收藏版本
    val isPinned: Boolean = false,         // 是否置頂
    val isLocked: Boolean = false,         // 是否鎖定（禁止編輯）
    val isAutoSave: Boolean = false,       // 是否為自動保存版本
    
    // ========== 完整度和質量 ==========
    val completeness: Int = 0,             // 完整度百分比（0-100）
    val qualityScore: Float? = null,       // 質量評分（0-100）
    val wordCount: Int = 0,                // 字數統計
    val characterCount: Int = 0,           // 字符數統計
    val sectionCount: Int = 0,             // 章節數
    val dataItemCount: Int = 0,            // 數據項數量
    val photoIncluded: Boolean = false,    // 是否包含照片
    
    // ========== AI 分析 ==========
    val aiScore: Float? = null,            // AI評分（0-100）
    val aiSuggestions: String? = null,     // AI建議（JSON數組）
    val aiStrengths: String? = null,       // AI識別的優勢（JSON數組）
    val aiWeaknesses: String? = null,      // AI識別的弱點（JSON數組）
    val aiMatchScore: Float? = null,       // 與目標學校的匹配度（0-100）
    val aiProcessedAt: Date? = null,       // AI處理時間
    
    // ========== 提交和追踪 ==========
    val submittedAt: Date? = null,         // 提交時間
    val submittedTo: String? = null,       // 提交給誰（大學、公司）
    val submittedVia: String? = null,      // 提交方式（"email", "portal", "mail"）
    val confirmationCode: String? = null,  // 確認碼
    val trackingUrl: String? = null,       // 追踪鏈接
    val responseDeadline: Date? = null,    // 回复截止日期
    val responseReceived: Boolean = false, // 是否收到回复
    val responseType: String? = null,      // 回复類型（"accepted", "rejected", "waitlist", "interview"）
    val responseDate: Date? = null,        // 回复日期
    val responseNotes: String? = null,     // 回复備註
    
    // ========== 協作和審閱 ==========
    val reviewers: String? = null,         // 審閱者列表（JSON數組）
    val reviewCount: Int = 0,              // 審閱次數
    val feedbackCount: Int = 0,            // 反饋數量
    val lastReviewedAt: Date? = null,      // 最後審閱時間
    val lastReviewedBy: String? = null,    // 最後審閱者
    val approvalStatus: String? = null,    // 批准狀態（"pending", "approved", "rejected"）
    val approvedBy: String? = null,        // 批准者
    val approvedAt: Date? = null,          // 批准時間
    
    // ========== 分享和導出 ==========
    val shareLink: String? = null,         // 分享鏈接
    val shareLinkExpireAt: Date? = null,   // 分享鏈接過期時間
    val sharePassword: String? = null,     // 分享密碼
    val viewCount: Int = 0,                // 查看次數
    val downloadCount: Int = 0,            // 下載次數
    val lastViewedAt: Date? = null,        // 最後查看時間
    val exportedFormats: String? = null,   // 已導出格式（JSON數組）：["PDF", "DOCX", "HTML"]
    
    // ========== 元數據 ==========
    val createdAt: Date,
    val updatedAt: Date,
    val lastEditedAt: Date?,               // 最後編輯時間
    val createdBy: String? = null,         // 創建者（"user", "auto_save", "ai_optimize"）
    val lastEditedBy: String? = null,      // 最後編輯者
    val deviceInfo: String? = null,        // 設備信息（JSON）
    
    // ========== 備註和標籤 ==========
    val notes: String? = null,             // 備註
    val tags: String? = null,              // 標籤（JSON數組）
    val color: String? = null,             // 顏色標記
    val priority: Int = 0,                 // 優先級（1-5）
    val reminderDate: Date? = null,        // 提醒日期
    
    // ========== 統計和分析 ==========
    val editDuration: Long = 0,            // 編輯時長（秒）
    val saveCount: Int = 0,                // 保存次數
    val fileSize: Long = 0,                // 總文件大小（bytes）
    val backupPath: String? = null         // 備份路徑
) {
    
    /**
     * 版本狀態枚舉
     */
    enum class VersionStatus(val code: String, val displayName: String, val color: String) {
        DRAFT("draft", "草稿", "#9E9E9E"),
        IN_REVIEW("in_review", "審閱中", "#2196F3"),
        FINAL("final", "最終版", "#4CAF50"),
        SUBMITTED("submitted", "已提交", "#FF9800"),
        ACCEPTED("accepted", "已接受", "#8BC34A"),
        REJECTED("rejected", "已拒絕", "#F44336"),
        WAITLIST("waitlist", "候補", "#FFC107"),
        INTERVIEW("interview", "面試邀請", "#9C27B0"),
        ARCHIVED("archived", "已歸檔", "#607D8B")
    }
    
    /**
     * 響應類型枚舉
     */
    enum class ResponseType(val code: String, val displayName: String) {
        ACCEPTED("accepted", "錄取"),
        REJECTED("rejected", "拒絕"),
        WAITLIST("waitlist", "候補"),
        INTERVIEW("interview", "面試"),
        CONDITIONAL("conditional", "有條件錄取")
    }
    
    // ========== 輔助方法 ==========
    
    /**
     * 獲取狀態顯示名稱
     */
    fun getStatusDisplayName(): String {
        return VersionStatus.values().find { it.code == status }?.displayName ?: status
    }
    
    /**
     * 獲取狀態顏色
     */
    fun getStatusColor(): String {
        return VersionStatus.values().find { it.code == status }?.color ?: "#9E9E9E"
    }
    
    /**
     * 檢查是否可以編輯
     */
    fun canEdit(): Boolean {
        return !isLocked && status in listOf("draft", "in_review")
    }
    
    /**
     * 檢查是否已提交
     */
    fun isSubmitted(): Boolean {
        return status in listOf("submitted", "accepted", "rejected", "waitlist", "interview")
    }
    
    /**
     * 檢查是否過期（基於申請截止日期）
     */
    fun isExpired(): Boolean {
        if (applicationDeadline == null) return false
        return Date().after(applicationDeadline)
    }
    
    /**
     * 獲取距離截止日期的天數
     */
    fun getDaysUntilDeadline(): Int? {
        if (applicationDeadline == null) return null
        val diff = applicationDeadline.time - Date().time
        return (diff / (1000 * 60 * 60 * 24)).toInt()
    }
    
    /**
     * 檢查是否需要提醒
     */
    fun needsReminder(): Boolean {
        val daysUntil = getDaysUntilDeadline()
        return daysUntil != null && daysUntil in 1..7 && !isSubmitted()
    }
    
    /**
     * 生成版本摘要
     */
    fun generateSummary(): String {
        return buildString {
            append(versionName)
            if (targetUniversity != null) {
                append(" - $targetUniversity")
            }
            if (targetMajor != null) {
                append(" ($targetMajor)")
            }
            append(" - ${getStatusDisplayName()}")
        }
    }
    
    /**
     * 獲取完整標題
     */
    fun getFullTitle(): String {
        return buildString {
            append("v$versionNumber: $versionName")
            if (versionTag != null) {
                append(" [$versionTag]")
            }
        }
    }
    
    /**
     * 檢查是否有PDF
     */
    fun hasPdf(): Boolean {
        return pdfPath != null || pdfUrl != null
    }
    
    /**
     * 檢查是否有AI分析
     */
    fun hasAiAnalysis(): Boolean {
        return aiScore != null && aiProcessedAt != null
    }
    
    /**
     * 獲取質量等級
     */
    fun getQualityGrade(): String {
        return when {
            qualityScore == null -> "未評分"
            qualityScore >= 90 -> "優秀"
            qualityScore >= 80 -> "良好"
            qualityScore >= 70 -> "中等"
            qualityScore >= 60 -> "及格"
            else -> "需改進"
        }
    }
    
    /**
     * 獲取完整度提示
     */
    fun getCompletenessHint(): String {
        return when {
            completeness >= 90 -> "完整度極高，可以提交"
            completeness >= 75 -> "完整度良好，建議再檢查"
            completeness >= 50 -> "完整度一般，需要補充信息"
            else -> "完整度不足，請添加更多內容"
        }
    }
}

