package com.youthcareerguide.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "certificates")
data class Certificate(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String, // 證書名稱
    val issuingOrganization: String, // 發證單位
    val dateObtained: Date, // 取得時間
    val gradeOrDetails: String, // 成績/等級/相關細節
    val documentPath: String? = null, // 文件路徑
    val createdAt: Date = Date()
)
