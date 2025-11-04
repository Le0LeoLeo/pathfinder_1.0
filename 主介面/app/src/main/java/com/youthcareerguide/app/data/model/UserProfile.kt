package com.youthcareerguide.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 用戶基本資料模型
 */
@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val phoneNumber: String = "", // 電話號碼（兼容欄位）
    val city: String = "",
    val postalCode: String = "",
    val dreamUniversity: String = "", // 理想大學
    val dreamMajor: String = "", // 理想學科/專業
    val interests: String = "", // 興趣領域
    val photoUrl: String = "", // 證件照路徑（用於履歷）
    val isProfileComplete: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

/**
 * 證書資料模型
 */
@Entity(tableName = "certificates")
data class Certificate(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val certificateName: String = "",
    val issuingOrganization: String = "",
    val issueDate: Date = Date(),
    val grade: String = "", // 成績/等級/相關細節
    val filePath: String = "", // 原始文件路徑
    val extractedText: String = "", // OCR提取的文字
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    /**
     * 獲取顯示格式：證書類別-發證單位-日期-成績/等級/相關細節
     */
    fun getDisplayFormat(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formattedDate = dateFormat.format(issueDate)
        return "$certificateName - $issuingOrganization - $formattedDate - $grade"
    }
}

/**
 * 獎項資料模型
 */
@Entity(tableName = "awards")
data class Award(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val awardName: String = "",
    val issuingOrganization: String = "",
    val awardDate: Date = Date(),
    val level: String = "", // 校級、市級、省級、國家級等
    val description: String = "",
    val filePath: String = "",
    val extractedText: String = "",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    /**
     * 獲取顯示格式：獎項類別-頒獎機構-日期-等級
     */
    fun getDisplayFormat(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formattedDate = dateFormat.format(awardDate)
        return "$awardName - $issuingOrganization - $formattedDate - $level"
    }
}

/**
 * 成績表資料模型
 */
@Entity(tableName = "grade_reports")
data class GradeReport(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val gradeLevel: String = "", // 高一、高二、高三
    val semester: String = "", // 上學期、下學期
    val academicYear: String = "", // 學年度
    val subjects: String = "", // JSON格式存儲各科成績
    val overallGpa: Float = 0.0f,
    val ranking: String = "",
    val filePath: String = "",
    val extractedText: String = "",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    /**
     * 獲取顯示格式：成績表類別-學年度-學期-總平均
     */
    fun getDisplayFormat(): String {
        return "$gradeLevel 成績表 - $academicYear - $semester - 總平均: $overallGpa"
    }
}



/**
 * AI處理結果模型
 */
data class AiProcessingResult(
    val success: Boolean,
    val extractedData: Map<String, String>,
    val confidence: Float = 0.0f,
    val error: String? = null
)