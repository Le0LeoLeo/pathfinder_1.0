package com.youthcareerguide.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "awards")
data class Award(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String, // 獎項名稱
    val issuingOrganization: String, // 頒獎單位
    val dateReceived: Date, // 獲獎時間
    val gradeOrDetails: String, // 成績/等級/相關細節
    val documentPath: String? = null, // 文件路徑
    val createdAt: Date = Date()
)
