package com.youthcareerguide.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "volunteer_records")
data class VolunteerRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val organizationName: String, // 機構名稱
    val activityName: String, // 活動名稱
    val hours: Int, // 服務時數
    val startDate: Date, // 開始日期
    val endDate: Date, // 結束日期
    val description: String, // 服務內容描述
    val documentPath: String? = null, // 證明文件路徑
    val createdAt: Date = Date()
)
