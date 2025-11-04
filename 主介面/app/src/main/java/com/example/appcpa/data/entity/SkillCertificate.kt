package com.example.appcpa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 技能證書記錄
 */
@Entity(tableName = "skills_certificates")
data class SkillCertificate(
    @PrimaryKey
    val id: String = "",
    val resumeId: String = "",
    val skillName: String = "",
    val certificateName: String = "",
    val issuingOrganization: String = "",
    val issueDate: Date = Date(),
    val expiryDate: Date? = null,
    val level: String = "", // 初級、中級、高級
    val gradeOrDetails: String = "", // 成績或詳細信息
    val certificateFile: String = "",
    val isVerified: Boolean = false
)
