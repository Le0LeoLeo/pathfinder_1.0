package com.example.appcpa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 志願服務記錄
 */
@Entity(tableName = "volunteer_services")
data class VolunteerService(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val serviceName: String = "",
    val organization: String = "",
    val location: String = "",
    val startDate: Date = Date(),
    val endDate: Date? = null,
    val hours: Int = 0, // 服務時數
    val description: String = "",
    val impact: String = "", // 服務影響
    val certificate: String = "" // 服務證明
)
