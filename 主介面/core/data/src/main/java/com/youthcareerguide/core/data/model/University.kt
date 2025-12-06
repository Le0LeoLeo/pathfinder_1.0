package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 大學資料模型 - 整合自大學資料庫（支援 Firebase 完整資料結構）
 * 
 * ✅ 性能優化：添加索引以加速查詢
 * - name: 用於搜尋大學名稱
 * - qsRanking: 用於按 QS 排名排序
 * - city: 用於按地區篩選
 * - ranking: 用於按國內排名排序
 */
@Entity(
    tableName = "universities",
    indices = [
        Index(value = ["name"], name = "idx_university_name"),           // 大學名稱搜尋
        Index(value = ["qsRanking"], name = "idx_university_qs_ranking"), // QS 排名排序
        Index(value = ["city"], name = "idx_university_city"),            // 地區篩選
        Index(value = ["ranking"], name = "idx_university_ranking"),      // 國內排名排序
        Index(value = ["firebaseId"], name = "idx_university_firebase_id", unique = true) // Firebase ID（唯一索引）
    ]
)
@Parcelize
data class University(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseId: String? = null, // Firebase 文檔 ID
    val name: String,
    val nameEn: String? = null, // 英文名稱
    val city: String,
    val district: String? = null, // 區域
    val address: String? = null, // 地址
    val type: String = "PUBLIC", // 大學類型: PUBLIC, PRIVATE, TECHNICAL, VOCATIONAL
    val website: String? = null, // 官方網站
    
    // 排名資訊
    val ranking: Int, // 國內排名
    val qsRanking: Int? = null, // QS 世界大學排名
    val timesRanking: Int? = null, // Times Higher Education 排名
    val arwuRanking: Int? = null, // ARWU (上海交大) 世界大學學術排名
    val rankUpdatedAt: String? = null, // 排名更新時間
    val externalRank: Int? = null, // 外部排名（保留舊欄位）
    val externalScore: Double? = null,
    val rankSourcesJson: String? = null,
    
    // 聯絡資訊
    val phone: String? = null, // 電話
    val email: String? = null, // 電子郵件
    val fax: String? = null, // 傳真
    
    // 學費資訊
    val tuition: Int, // 大學部每年學費（保留舊欄位以相容性）
    val undergraduateTuitionPerSemester: Int? = null, // 大學部每學期學費
    val undergraduateTuitionPerYear: Int? = null, // 大學部每年學費
    val graduateTuitionPerSemester: Int? = null, // 研究所每學期學費
    val graduateTuitionPerYear: Int? = null, // 研究所每年學費
    val tuitionCurrency: String? = "TWD", // 學費幣別
    
    // 統計資訊
    val totalStudents: Int? = null, // 總學生數
    val undergraduateStudents: Int? = null, // 大學部學生數
    val graduateStudents: Int? = null, // 研究所學生數
    val internationalStudents: Int? = null, // 國際學生數
    val facultyCount: Int? = null, // 教職員數
    
    // 圖片資訊
    val imageUrl: String? = null,
    val logoUrl: String? = null, // Logo 圖片
    val thumbnailUrl: String? = null, // 縮圖
    val imageDescription: String? = null,
    val imageUpdatedAt: Long? = null,
    
    // AI 生成資訊
    val generatedInfo: String? = null, // DeepSeek生成的大學資訊
    val infoGeneratedAt: Long? = null, // 資訊生成時間
    
    // 日數相關字段
    val foundedYear: Int? = null, // 建校年份
    val academicYears: Int? = null, // 學制年數
    val semestersPerYear: Int? = null, // 每年學期數
    val graduationCredits: Int? = null, // 畢業所需學分
    val courseHours: Int? = null, // 課程時數
    val internshipWeeks: Int? = null, // 實習週數
    val detailedInfo: String? = null, // 包含日數信息的詳細資訊
    
    // 元數據
    val createdAt: String? = null, // 創建時間
    val updatedAt: String? = null, // 更新時間
    val version: Int = 1, // 版本號
    val verifiedBy: String? = null // 驗證者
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
