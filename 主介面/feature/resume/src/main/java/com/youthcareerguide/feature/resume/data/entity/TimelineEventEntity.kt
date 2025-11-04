package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import java.util.UUID

/**
 * 時間軸事件實體類
 * 用於記錄高一至高三的成長軌跡
 */
@Entity(
    tableName = "timeline_events",
    foreignKeys = [
        ForeignKey(
            entity = UserBasicInfoEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["academicYear"]),
        Index(value = ["eventDate"]),
        Index(value = ["eventType"])
    ]
)
data class TimelineEventEntity(
    @PrimaryKey
    val eventId: String = UUID.randomUUID().toString(),
    
    // 關聯用戶
    val userId: String,
    
    // 學年信息
    val academicYear: String, // "高一", "高二", "高三"
    val semester: String? = null, // "上學期", "下學期", "暑假"
    val academicYearFull: String, // "2023-2024"
    
    // 事件類型
    val eventType: String, // "award", "volunteer", "activity", "achievement", "competition", "certificate"
    val eventCategory: String, // "學業", "競賽", "志工", "社團", "體育", "藝術", "其他"
    
    // 事件內容
    val title: String,
    val description: String? = null,
    val detailedContent: String? = null, // 詳細描述
    
    // 關聯文件（JSON Array）
    val fileIds: String = "[]", // ["file-uuid-1", "file-uuid-2"]
    val fileCount: Int = 0,
    
    // 日期信息
    val eventDate: Long, // 事件發生日期
    val eventDateEnd: Long? = null, // 結束日期（如果是長期活動）
    val duration: String? = null, // "3個月", "1學期"
    
    // 成就與結果
    val achievement: String? = null, // "獲得第一名", "服務100小時"
    val award: String? = null, // 獎項名稱
    val issuer: String? = null, // 頒發單位
    val location: String? = null, // 地點
    
    // 顯示順序與重要性
    val displayOrder: Int = 0, // 自訂排序
    val importance: String = "medium", // "high", "medium", "low"
    val isHighlight: Boolean = false, // 是否為亮點事件
    val isFeatured: Boolean = false, // 是否在履歷中重點展示
    
    // 標籤
    val tags: String = "[]", // JSON Array: ["領導力", "團隊合作"]
    
    // 影響與學習
    val impact: String? = null, // 影響力描述
    val learnings: String? = null, // 學到什麼
    val skills: String? = null, // 培養的技能
    
    // 驗證信息
    val isVerified: Boolean = false,
    val verificationDocument: String? = null, // 證明文件 ID
    
    // 狀態
    val status: String = "active", // "active", "archived", "draft"
    
    // 元數據
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    
    // 備註
    val notes: String? = null,
    
    // 統計
    val viewCount: Int = 0,
    val exportCount: Int = 0
)

