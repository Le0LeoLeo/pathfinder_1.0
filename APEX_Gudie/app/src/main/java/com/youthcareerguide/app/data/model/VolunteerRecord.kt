package com.youthcareerguide.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 義工記錄資料模型
 */
@Entity(tableName = "volunteer_records")
data class VolunteerRecord(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val organizationName: String = "",
    val activityName: String = "",
    val startDate: Date = Date(),
    val endDate: Date = Date(),
    val hours: Int = 0,
    val description: String = "",
    val filePath: String = "",
    val extractedText: String = "",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    /**
     * 獲取顯示格式：活動名稱-機構名稱-時數
     */
    fun getDisplayFormat(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val startFormatted = dateFormat.format(startDate)
        val endFormatted = dateFormat.format(endDate)
        return "$activityName - $organizationName - ${hours}小時 ($startFormatted ~ $endFormatted)"
    }
}
