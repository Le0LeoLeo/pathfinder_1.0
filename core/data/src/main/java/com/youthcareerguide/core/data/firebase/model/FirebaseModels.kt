package com.youthcareerguide.core.data.firebase.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Firebase 大學資料模型
 * 
 * 對應 Firestore 文檔結構
 * 使用 @PropertyName 確保欄位名稱正確映射
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */

// ==================== 大學基本資訊 ====================

data class FirebaseUniversity(
    @DocumentId
    val id: String = "",
    
    @PropertyName("name")
    val name: String = "",
    
    @PropertyName("nameEn")
    val nameEn: String? = null,
    
    @PropertyName("city")
    val city: String = "",
    
    @PropertyName("district")
    val district: String? = null,
    
    @PropertyName("address")
    val address: String? = null,
    
    @PropertyName("type")
    val type: String = "PUBLIC",  // PUBLIC, PRIVATE, TECHNICAL, VOCATIONAL
    
    @PropertyName("founded")
    val founded: Int? = null,
    
    @PropertyName("website")
    val website: String? = null,
    
    // 🆕 顶层 URL（按你的需求新增的欄位）
    @PropertyName("url")
    val url: String? = null,
    
    @PropertyName("ranking")
    val ranking: Ranking? = null,
    
    @PropertyName("contact")
    val contact: Contact? = null,
    
    @PropertyName("statistics")
    val statistics: Statistics? = null,
    
    @PropertyName("tuition")
    val tuition: Tuition? = null,
    
    @PropertyName("images")
    val images: Images? = null,
    
    @PropertyName("metadata")
    val metadata: Metadata? = null,

    @PropertyName("admission_scores")
    val admissionScores: AdmissionScores? = null,

    @PropertyName("majors")
    val majors: List<String>? = null
)

data class Ranking(
    @PropertyName("domestic")
    val domestic: Int? = null,
    
    @PropertyName("qs")
    val qs: Int? = null,
    
    @PropertyName("timesHigherEd")
    val timesHigherEd: Int? = null,
    
    @PropertyName("arwu")
    val arwu: Int? = null,  // ARWU (上海交大) 世界大學學術排名
    
    @PropertyName("lastUpdated")
    val lastUpdated: Date? = null  // 🔧 修復：使用 Date 類型以正確反序列化 Firebase Timestamp
)

data class Contact(
    @PropertyName("phone")
    val phone: String? = null,
    
    @PropertyName("email")
    val email: String? = null,
    
    @PropertyName("fax")
    val fax: String? = null
)

data class Statistics(
    @PropertyName("totalStudents")
    val totalStudents: Int? = null,
    
    @PropertyName("undergraduateStudents")
    val undergraduateStudents: Int? = null,
    
    @PropertyName("graduateStudents")
    val graduateStudents: Int? = null,
    
    @PropertyName("internationalStudents")
    val internationalStudents: Int? = null,
    
    @PropertyName("facultyCount")
    val facultyCount: Int? = null
)

data class AdmissionScores(
    @PropertyName("tier")
    val tier: String? = null,
    @PropertyName("updated_at")
    val updatedAt: Date? = null,
    @PropertyName("admission_min")
    val admissionMin: Int? = null
)

data class Tuition(
    @PropertyName("undergraduate")
    val undergraduate: TuitionLevel? = null,
    
    @PropertyName("graduate")
    val graduate: TuitionLevel? = null
)

data class TuitionLevel(
    @PropertyName("perSemester")
    val perSemester: Any? = null,  // 可以是 Int 或 String
    
    @PropertyName("perYear")
    val perYear: Any? = null,  // 可以是 Int 或 String
    
    @PropertyName("currency")
    val currency: String = "TWD"
) {
    // 輔助方法：安全地獲取整數值
    fun getPerSemesterInt(): Int {
        return when (perSemester) {
            is Int -> perSemester
            is Long -> perSemester.toInt()
            is Double -> perSemester.toInt()  // 🆕 支持 Double 類型
            is Float -> perSemester.toInt()   // 🆕 支持 Float 類型
            is String -> perSemester.toIntOrNull() ?: 0
            else -> 0
        }
    }
    
    fun getPerYearInt(): Int {
        return when (perYear) {
            is Int -> perYear
            is Long -> perYear.toInt()
            is Double -> perYear.toInt()  // 🆕 支持 Double 類型
            is Float -> perYear.toInt()   // 🆕 支持 Float 類型
            is String -> perYear.toIntOrNull() ?: 0
            else -> 0
        }
    }
}

data class Images(
    @PropertyName("logo")
    val logo: String? = null,
    
    @PropertyName("campus")
    val campus: List<String>? = null,
    
    @PropertyName("thumbnail")
    val thumbnail: String? = null
)

data class Metadata(
    @PropertyName("createdAt")
    val createdAt: String? = null,
    
    @PropertyName("updatedAt")
    val updatedAt: String? = null,
    
    @PropertyName("version")
    val version: Int = 1,
    
    @PropertyName("verifiedBy")
    val verifiedBy: String? = null,
    
    // 向後相容：舊資料可能包含 disciplines 欄位
    // 新資料應將學科存儲在 departments 子集合中
    // 注意：Firebase 中可能存儲為字符串（逗號分隔）或列表
    @Deprecated("Use departments sub-collection instead")
    @PropertyName("disciplines")
    val disciplines: Any? = null  // 可以是 String 或 List<String>
)

// ==================== 學科資訊 ====================

data class FirebaseDepartment(
    @DocumentId
    val id: String = "",
    
    @PropertyName("universityId")
    val universityId: String = "",
    
    @PropertyName("name")
    val name: String = "",
    
    @PropertyName("nameEn")
    val nameEn: String? = null,
    
    @PropertyName("college")
    val college: String? = null,
    
    @PropertyName("category")
    val category: String = "",  // ENGINEERING, SCIENCE, ARTS, BUSINESS, etc.
    
    @PropertyName("description")
    val description: String? = null,
    
    @PropertyName("features")
    val features: List<String>? = null,
    
    @PropertyName("degree")
    val degree: DegreeInfo? = null,
    
    @PropertyName("courses")
    val courses: CourseInfo? = null,
    
    @PropertyName("career")
    val career: CareerInfo? = null,
    
    @PropertyName("faculty")
    val faculty: FacultyInfo? = null,
    
    @PropertyName("metadata")
    val metadata: Metadata? = null
)

data class DegreeInfo(
    @PropertyName("bachelor")
    val bachelor: DegreeLevel? = null,
    
    @PropertyName("master")
    val master: DegreeLevel? = null,
    
    @PropertyName("phd")
    val phd: DegreeLevel? = null
)

data class DegreeLevel(
    @PropertyName("available")
    val available: Boolean = false,
    
    @PropertyName("duration")
    val duration: Int = 0,  // 年數
    
    @PropertyName("credits")
    val credits: Int = 0
)

data class CourseInfo(
    @PropertyName("required")
    val required: List<String>? = null,
    
    @PropertyName("elective")
    val elective: List<String>? = null,
    
    @PropertyName("totalRequired")
    val totalRequired: Int = 0,
    
    @PropertyName("totalElective")
    val totalElective: Int = 0
)

data class CareerInfo(
    @PropertyName("prospects")
    val prospects: List<String>? = null,
    
    @PropertyName("employmentRate")
    val employmentRate: Double? = null,
    
    @PropertyName("averageSalary")
    val averageSalary: SalaryInfo? = null
)

data class SalaryInfo(
    @PropertyName("starting")
    val starting: Int = 0,
    
    @PropertyName("threeYears")
    val threeYears: Int = 0,
    
    @PropertyName("fiveYears")
    val fiveYears: Int = 0,
    
    @PropertyName("currency")
    val currency: String = "TWD"
)

data class FacultyInfo(
    @PropertyName("professors")
    val professors: Int = 0,
    
    @PropertyName("associateProfessors")
    val associateProfessors: Int = 0,
    
    @PropertyName("assistantProfessors")
    val assistantProfessors: Int = 0,
    
    @PropertyName("total")
    val total: Int = 0
)

// ==================== 入學要求 ====================

data class FirebaseAdmission(
    @DocumentId
    val id: String = "",
    
    @PropertyName("universityId")
    val universityId: String = "",
    
    @PropertyName("year")
    val year: Int = 0,
    
    @PropertyName("level")
    val level: String = "UNDERGRADUATE",  // UNDERGRADUATE, GRADUATE, PHD
    
    @PropertyName("department")
    val department: String? = null,
    
    @PropertyName("generalAdmission")
    val generalAdmission: GeneralAdmissionInfo? = null,
    
    @PropertyName("languageRequirements")
    val languageRequirements: LanguageRequirements? = null,
    
    @PropertyName("internationalStudents")
    val internationalStudents: InternationalStudentInfo? = null,
    
    @PropertyName("applicationPeriod")
    val applicationPeriod: ApplicationPeriod? = null,
    
    @PropertyName("quota")
    val quota: QuotaInfo? = null,
    
    @PropertyName("metadata")
    val metadata: Metadata? = null
)

data class GeneralAdmissionInfo(
    @PropertyName("method")
    val method: String = "",  // GSAT, AST, etc.
    
    @PropertyName("minimumScore")
    val minimumScore: Int = 0,
    
    @PropertyName("subjectWeights")
    val subjectWeights: Map<String, Double>? = null,
    
    @PropertyName("requiredSubjects")
    val requiredSubjects: List<String>? = null,
    
    @PropertyName("secondStage")
    val secondStage: SecondStageInfo? = null
)

data class SecondStageInfo(
    @PropertyName("required")
    val required: Boolean = false,
    
    @PropertyName("components")
    val components: List<String>? = null,  // interview, portfolio, exam
    
    @PropertyName("weight")
    val weight: Double = 0.0
)

data class LanguageRequirements(
    @PropertyName("english")
    val english: EnglishRequirement? = null
)

data class EnglishRequirement(
    @PropertyName("toefl")
    val toefl: ScoreRequirement? = null,
    
    @PropertyName("ielts")
    val ielts: ScoreRequirement? = null,
    
    @PropertyName("gept")
    val gept: GeptRequirement? = null
)

data class ScoreRequirement(
    @PropertyName("minimum")
    val minimum: Int = 0,
    
    @PropertyName("recommended")
    val recommended: Int? = null
)

data class GeptRequirement(
    @PropertyName("minimum")
    val minimum: String = ""  // HIGH_INTERMEDIATE, etc.
)

data class InternationalStudentInfo(
    @PropertyName("available")
    val available: Boolean = false,
    
    @PropertyName("requirements")
    val requirements: List<String>? = null,
    
    @PropertyName("applicationDeadline")
    val applicationDeadline: String? = null
)

data class ApplicationPeriod(
    @PropertyName("start")
    val start: String = "",
    
    @PropertyName("end")
    val end: String = ""
)

data class QuotaInfo(
    @PropertyName("total")
    val total: Int = 0,
    
    @PropertyName("general")
    val general: Int = 0,
    
    @PropertyName("special")
    val special: Int = 0
)

// ==================== 校園設施 ====================

data class FirebaseFacility(
    @DocumentId
    val id: String = "",
    
    @PropertyName("universityId")
    val universityId: String = "",
    
    @PropertyName("name")
    val name: String = "",
    
    @PropertyName("nameEn")
    val nameEn: String? = null,
    
    @PropertyName("type")
    val type: String = "",  // LIBRARY, LAB, DORMITORY, SPORTS, etc.
    
    @PropertyName("description")
    val description: String? = null,
    
    @PropertyName("specifications")
    val specifications: FacilitySpecs? = null,
    
    @PropertyName("services")
    val services: List<String>? = null,
    
    @PropertyName("openingHours")
    val openingHours: OpeningHours? = null,
    
    @PropertyName("location")
    val location: LocationInfo? = null,
    
    @PropertyName("images")
    val images: List<String>? = null,
    
    @PropertyName("metadata")
    val metadata: Metadata? = null
)

data class FacilitySpecs(
    @PropertyName("area")
    val area: Int? = null,  // 平方米
    
    @PropertyName("floors")
    val floors: Int? = null,
    
    @PropertyName("capacity")
    val capacity: Int? = null,
    
    @PropertyName("books")
    val books: Int? = null,
    
    @PropertyName("journals")
    val journals: Int? = null,
    
    @PropertyName("electronicResources")
    val electronicResources: Boolean? = null
)

data class OpeningHours(
    @PropertyName("weekday")
    val weekday: TimeSlot? = null,
    
    @PropertyName("weekend")
    val weekend: TimeSlot? = null,
    
    @PropertyName("holiday")
    val holiday: String? = null  // CLOSED or special hours
)

data class TimeSlot(
    @PropertyName("open")
    val open: String = "",
    
    @PropertyName("close")
    val close: String = ""
)

data class LocationInfo(
    @PropertyName("building")
    val building: String? = null,
    
    @PropertyName("address")
    val address: String? = null,
    
    @PropertyName("coordinates")
    val coordinates: Coordinates? = null
)

data class Coordinates(
    @PropertyName("latitude")
    val latitude: Double = 0.0,
    
    @PropertyName("longitude")
    val longitude: Double = 0.0
)

// ==================== 大學新聞 ====================

data class FirebaseUniversityNews(
    @DocumentId
    val id: String = "",
    
    @PropertyName("universityId")
    val universityId: String = "",
    
    @PropertyName("title")
    val title: String = "",
    
    @PropertyName("summary")
    val summary: String? = null,
    
    @PropertyName("content")
    val content: String? = null,
    
    @PropertyName("category")
    val category: String = "",  // ACADEMIC, INTERNATIONAL_COOPERATION, EVENT, etc.
    
    @PropertyName("publishedAt")
    val publishedAt: String = "",
    
    @PropertyName("author")
    val author: String? = null,
    
    @PropertyName("tags")
    val tags: List<String>? = null,
    
    @PropertyName("images")
    val images: List<NewsImage>? = null,
    
    @PropertyName("relatedLinks")
    val relatedLinks: List<RelatedLink>? = null,
    
    @PropertyName("metadata")
    val metadata: NewsMetadata? = null
)

data class NewsImage(
    @PropertyName("url")
    val url: String = "",
    
    @PropertyName("caption")
    val caption: String? = null
)

data class RelatedLink(
    @PropertyName("title")
    val title: String = "",
    
    @PropertyName("url")
    val url: String = ""
)

data class NewsMetadata(
    @PropertyName("views")
    val views: Int = 0,
    
    @PropertyName("likes")
    val likes: Int = 0,
    
    @PropertyName("createdAt")
    val createdAt: String? = null,
    
    @PropertyName("updatedAt")
    val updatedAt: String? = null
)

// ==================== 使用者收藏 ====================

data class FirebaseUserFavorite(
    @DocumentId
    val id: String = "",
    
    @PropertyName("userId")
    val userId: String = "",
    
    @PropertyName("universityId")
    val universityId: String = "",
    
    @PropertyName("type")
    val type: String = "UNIVERSITY",  // UNIVERSITY, DEPARTMENT
    
    @PropertyName("notes")
    val notes: String? = null,
    
    @PropertyName("tags")
    val tags: List<String>? = null,
    
    @PropertyName("createdAt")
    val createdAt: String? = null,
    
    @PropertyName("updatedAt")
    val updatedAt: String? = null
)

// ==================== 使用者角色 ====================

data class FirebaseUserRole(
    @DocumentId
    val uid: String = "",
    
    @PropertyName("email")
    val email: String = "",
    
    @PropertyName("role")
    val role: String = "student",  // admin, editor, student, guest
    
    @PropertyName("permissions")
    val permissions: List<String>? = null,
    
    @PropertyName("displayName")
    val displayName: String? = null,
    
    @PropertyName("photoUrl")
    val photoUrl: String? = null,
    
    @ServerTimestamp
    @PropertyName("createdAt")
    val createdAt: Date? = null,
    
    @ServerTimestamp
    @PropertyName("lastLogin")
    val lastLogin: Date? = null
)

// ==================== 轉換函數 ====================

/**
 * 將 FirebaseUniversity 轉換為 University (Room 實體)
 * 完整映射所有 Firebase 資料欄位
 */
fun FirebaseUniversity.toUniversity(): com.youthcareerguide.core.data.model.University {
    // 🆕 詳細記錄學費轉換過程
    android.util.Log.d("FirebaseModels", "🔄 toUniversity() - 轉換: ${this.name}")
    android.util.Log.d("FirebaseModels", "   原始數據:")
    android.util.Log.d("FirebaseModels", "   - tuition object: ${this.tuition}")
    android.util.Log.d("FirebaseModels", "   - undergraduate: ${this.tuition?.undergraduate}")
    android.util.Log.d("FirebaseModels", "   - undergraduate.perYear: ${this.tuition?.undergraduate?.perYear}")
    android.util.Log.d("FirebaseModels", "   - undergraduate.perSemester: ${this.tuition?.undergraduate?.perSemester}")
    
    val undergradPerYear = this.tuition?.undergraduate?.getPerYearInt() ?: 0
    val undergradPerSemester = this.tuition?.undergraduate?.getPerSemesterInt()
    
    android.util.Log.d("FirebaseModels", "   轉換結果:")
    android.util.Log.d("FirebaseModels", "   - undergraduateTuitionPerYear: $undergradPerYear")
    android.util.Log.d("FirebaseModels", "   - undergraduateTuitionPerSemester: $undergradPerSemester")
    android.util.Log.d("FirebaseModels", "   - tuition (legacy): $undergradPerYear")
    
    return com.youthcareerguide.core.data.model.University(
        id = 0, // Room 會自動生成 ID
        firebaseId = this.id, // 保存 Firebase 文檔 ID
        
        // 基本資訊
        name = this.name,
        nameEn = this.nameEn,
        city = this.city,
        district = this.district,
        address = this.address,
        type = this.type,
        website = this.website,
        
        // 排名資訊
        ranking = this.ranking?.domestic ?: Int.MAX_VALUE,
        qsRanking = this.ranking?.qs,
        timesRanking = this.ranking?.timesHigherEd,
        arwuRanking = this.ranking?.arwu,  // ARWU排名
        rankUpdatedAt = this.ranking?.lastUpdated?.toString(),  // 🔧 修復：將 Date 轉換為 String
        externalRank = this.ranking?.qs, // 保留舊欄位以相容性
        externalScore = null,
        rankSourcesJson = null,
        
        // 聯絡資訊
        phone = this.contact?.phone,
        email = this.contact?.email,
        fax = this.contact?.fax,
        
        // 學費資訊
        tuition = undergradPerYear, // 保留舊欄位以相容性
        undergraduateTuitionPerSemester = undergradPerSemester,
        undergraduateTuitionPerYear = undergradPerYear,
        graduateTuitionPerSemester = this.tuition?.graduate?.getPerSemesterInt(),
        graduateTuitionPerYear = this.tuition?.graduate?.getPerYearInt(),
        tuitionCurrency = this.tuition?.undergraduate?.currency ?: "TWD",
        
        // 統計資訊
        totalStudents = this.statistics?.totalStudents,
        undergraduateStudents = this.statistics?.undergraduateStudents,
        graduateStudents = this.statistics?.graduateStudents,
        internationalStudents = this.statistics?.internationalStudents,
        facultyCount = this.statistics?.facultyCount,
        
        // 圖片資訊
        imageUrl = this.images?.campus?.firstOrNull(),
        logoUrl = this.images?.logo,
        thumbnailUrl = this.images?.thumbnail,
        imageDescription = null,
        imageUpdatedAt = null,
        
        // AI 生成資訊
        generatedInfo = null,
        infoGeneratedAt = null,
        
        // 日數相關字段
        foundedYear = this.founded,
        academicYears = null,
        semestersPerYear = null,
        graduationCredits = null,
        courseHours = null,
        internshipWeeks = null,
        detailedInfo = null,
        
        // 元數據
        createdAt = this.metadata?.createdAt,
        updatedAt = this.metadata?.updatedAt,
        version = this.metadata?.version ?: 1,
        verifiedBy = this.metadata?.verifiedBy
    )
}

