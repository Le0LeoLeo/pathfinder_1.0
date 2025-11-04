package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 大學資料模型 - 整合自大學資料庫
 */
@Entity(tableName = "universities")
@Parcelize
data class University(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val city: String,
    val ranking: Int,
    val tuition: Int,
    val externalRank: Int? = null,
    val externalScore: Double? = null,
    val rankUpdatedAt: Long? = null,
    val rankSourcesJson: String? = null,
    val imageUrl: String? = null,
    val imageDescription: String? = null,
    val imageUpdatedAt: Long? = null,
    val generatedInfo: String? = null, // DeepSeek生成的大學資訊
    val infoGeneratedAt: Long? = null, // 資訊生成時間
    // 日數相關字段
    val foundedYear: Int? = null, // 建校年份
    val academicYears: Int? = null, // 學制年數
    val semestersPerYear: Int? = null, // 每年學期數
    val graduationCredits: Int? = null, // 畢業所需學分
    val courseHours: Int? = null, // 課程時數
    val internshipWeeks: Int? = null, // 實習週數
    val detailedInfo: String? = null // 包含日數信息的詳細資訊
) : Parcelable

/**
 * 大學類型
 */
enum class UniversityType {
    PUBLIC, // 公立大學
    PRIVATE, // 私立大學
    TECHNICAL, // 科技大學
    VOCATIONAL // 職業學校
}

/**
 * 科系資料模型
 */
@Parcelize
data class Department(
    val id: String,
    val name: String,
    val nameEn: String? = null,
    val category: String, // 科系分類
    val description: String? = null,
    val careerProspects: List<String> = emptyList(), // 就業前景
    val requiredSubjects: List<String> = emptyList(), // 必修科目
    val electiveSubjects: List<String> = emptyList(), // 選修科目
    val averageSalary: Int? = null, // 平均薪資
    val employmentRate: Float? = null // 就業率
) : Parcelable

/**
 * 入學要求
 */
@Parcelize
data class AdmissionRequirements(
    val universityId: String,
    val minimumScore: Int? = null, // 最低分數
    val requiredSubjects: List<String> = emptyList(), // 必考科目
    val recommendedSubjects: List<String> = emptyList(), // 建議科目
    val interviewRequired: Boolean = false, // 是否需要面試
    val portfolioRequired: Boolean = false, // 是否需要作品集
    val languageRequirements: List<String> = emptyList(), // 語言要求
    val otherRequirements: List<String> = emptyList() // 其他要求
) : Parcelable
