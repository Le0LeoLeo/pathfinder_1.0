package com.youthcareerguide.core.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.model.*
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase 範例資料產生器
 * 
 * 用途：
 * - 生成測試資料
 * - 初始化資料庫
 * - 開發測試
 * 
 * ⚠️ 警告：此類別僅用於開發和測試環境！
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */
@Singleton
class FirebaseSampleDataGenerator @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    companion object {
        private const val TAG = "SampleDataGenerator"
        private const val COLLECTION_UNIVERSITIES = "uni"  // 修正：Firebase 集合名稱為 "uni"
    }
    
    /**
     * 產生完整的範例資料集
     */
    suspend fun generateAllSampleData(): Result<Int> = try {
        var totalCount = 0
        
        // 1. 產生大學資料
        totalCount += generateSampleUniversities()
        
        // 2. 產生學科資料
        totalCount += generateSampleDepartments()
        
        // 3. 產生入學要求
        totalCount += generateSampleAdmissions()
        
        // 4. 產生校園設施
        totalCount += generateSampleFacilities()
        
        // 5. 產生大學新聞
        totalCount += generateSampleNews()
        
        Result.success(totalCount)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 產生範例大學資料
     */
    private suspend fun generateSampleUniversities(): Int {
        val universities = listOf(
            createSampleUniversity(
                id = "ntu",
                name = "國立臺灣大學",
                nameEn = "National Taiwan University",
                city = "台北市",
                ranking = 1,
                tuition = 56000
            ),
            createSampleUniversity(
                id = "ncku",
                name = "國立成功大學",
                nameEn = "National Cheng Kung University",
                city = "台南市",
                ranking = 2,
                tuition = 54000
            ),
            createSampleUniversity(
                id = "nthu",
                name = "國立清華大學",
                nameEn = "National Tsing Hua University",
                city = "新竹市",
                ranking = 3,
                tuition = 55000
            ),
            createSampleUniversity(
                id = "nctu",
                name = "國立陽明交通大學",
                nameEn = "National Yang Ming Chiao Tung University",
                city = "新竹市",
                ranking = 4,
                tuition = 55000
            ),
            createSampleUniversity(
                id = "ncu",
                name = "國立中央大學",
                nameEn = "National Central University",
                city = "桃園市",
                ranking = 5,
                tuition = 53000
            )
        )
        
        universities.forEach { university ->
            firestore.collection(COLLECTION_UNIVERSITIES)
                .document(university.id)
                .set(university)
                .await()
        }
        
        return universities.size
    }
    
    /**
     * 產生範例學科資料
     */
    private suspend fun generateSampleDepartments(): Int {
        val departments = listOf(
            // 台大資工系
            FirebaseDepartment(
                id = "ntu_csie",
                universityId = "ntu",
                name = "資訊工程學系",
                nameEn = "Department of Computer Science and Information Engineering",
                college = "電資學院",
                category = "ENGINEERING",
                description = "培養具備資訊科技專業知識與創新能力的人才",
                features = listOf(
                    "AI 與機器學習",
                    "系統與網路",
                    "軟體工程",
                    "資料科學"
                ),
                degree = DegreeInfo(
                    bachelor = DegreeLevel(true, 4, 128),
                    master = DegreeLevel(true, 2, 24),
                    phd = DegreeLevel(true, 4, 18)
                ),
                courses = CourseInfo(
                    required = listOf(
                        "計算機程式設計",
                        "資料結構",
                        "演算法",
                        "作業系統",
                        "計算機組織"
                    ),
                    elective = listOf(
                        "人工智慧",
                        "機器學習",
                        "資料庫系統",
                        "雲端計算"
                    ),
                    totalRequired = 60,
                    totalElective = 68
                ),
                career = CareerInfo(
                    prospects = listOf(
                        "軟體工程師",
                        "資料科學家",
                        "系統架構師",
                        "AI 工程師"
                    ),
                    employmentRate = 98.5,
                    averageSalary = SalaryInfo(
                        starting = 55000,
                        threeYears = 75000,
                        fiveYears = 95000
                    )
                ),
                faculty = FacultyInfo(
                    professors = 15,
                    associateProfessors = 20,
                    assistantProfessors = 10,
                    total = 45
                )
            ),
            
            // 成大電機系
            FirebaseDepartment(
                id = "ncku_ee",
                universityId = "ncku",
                name = "電機工程學系",
                nameEn = "Department of Electrical Engineering",
                college = "電資學院",
                category = "ENGINEERING",
                description = "培養電機工程領域的專業人才",
                features = listOf(
                    "電力系統",
                    "控制系統",
                    "通訊系統",
                    "半導體技術"
                ),
                degree = DegreeInfo(
                    bachelor = DegreeLevel(true, 4, 130),
                    master = DegreeLevel(true, 2, 24),
                    phd = DegreeLevel(true, 4, 18)
                ),
                career = CareerInfo(
                    prospects = listOf(
                        "電機工程師",
                        "硬體工程師",
                        "系統整合工程師"
                    ),
                    employmentRate = 97.5,
                    averageSalary = SalaryInfo(
                        starting = 52000,
                        threeYears = 70000,
                        fiveYears = 90000
                    )
                )
            )
        )
        
        departments.forEach { dept ->
            firestore.collection(COLLECTION_UNIVERSITIES)
                .document(dept.universityId)
                .collection("departments")
                .document(dept.id)
                .set(dept)
                .await()
        }
        
        return departments.size
    }
    
    /**
     * 產生範例入學要求
     */
    private suspend fun generateSampleAdmissions(): Int {
        val admissions = listOf(
            FirebaseAdmission(
                id = "ntu_2025_ug",
                universityId = "ntu",
                year = 2025,
                level = "UNDERGRADUATE",
                generalAdmission = GeneralAdmissionInfo(
                    method = "GSAT",
                    minimumScore = 56,
                    subjectWeights = mapOf(
                        "chinese" to 1.0,
                        "english" to 2.0,
                        "math" to 2.0,
                        "science" to 1.5
                    ),
                    requiredSubjects = listOf("chinese", "english", "math"),
                    secondStage = SecondStageInfo(
                        required = true,
                        components = listOf("interview", "portfolio"),
                        weight = 0.5
                    )
                ),
                languageRequirements = LanguageRequirements(
                    english = EnglishRequirement(
                        toefl = ScoreRequirement(minimum = 79, recommended = 90),
                        ielts = ScoreRequirement(minimum = 6, recommended = 7),
                        gept = GeptRequirement(minimum = "HIGH_INTERMEDIATE")
                    )
                ),
                applicationPeriod = ApplicationPeriod(
                    start = "2024-12-01T00:00:00Z",
                    end = "2025-02-28T23:59:59Z"
                ),
                quota = QuotaInfo(
                    total = 100,
                    general = 80,
                    special = 20
                )
            )
        )
        
        admissions.forEach { admission ->
            firestore.collection(COLLECTION_UNIVERSITIES)
                .document(admission.universityId)
                .collection("admissions")
                .document(admission.id)
                .set(admission)
                .await()
        }
        
        return admissions.size
    }
    
    /**
     * 產生範例校園設施
     */
    private suspend fun generateSampleFacilities(): Int {
        val facilities = listOf(
            FirebaseFacility(
                id = "ntu_library",
                universityId = "ntu",
                name = "總圖書館",
                nameEn = "Main Library",
                type = "LIBRARY",
                description = "藏書豐富的現代化圖書館",
                specifications = FacilitySpecs(
                    area = 23000,
                    floors = 6,
                    capacity = 3000,
                    books = 500000,
                    journals = 15000,
                    electronicResources = true
                ),
                services = listOf(
                    "自習室",
                    "討論室預約",
                    "電子資源檢索",
                    "影印服務"
                ),
                openingHours = OpeningHours(
                    weekday = TimeSlot("08:00", "22:00"),
                    weekend = TimeSlot("09:00", "17:00"),
                    holiday = "CLOSED"
                ),
                location = LocationInfo(
                    building = "總圖書館",
                    address = "台北市大安區羅斯福路四段1號",
                    coordinates = Coordinates(25.0173, 121.5397)
                )
            )
        )
        
        facilities.forEach { facility ->
            firestore.collection(COLLECTION_UNIVERSITIES)
                .document(facility.universityId)
                .collection("facilities")
                .document(facility.id)
                .set(facility)
                .await()
        }
        
        return facilities.size
    }
    
    /**
     * 產生範例新聞
     */
    private suspend fun generateSampleNews(): Int {
        val newsList = listOf(
            FirebaseUniversityNews(
                id = "news_001",
                universityId = "ntu",
                title = "台大與國際頂尖大學簽署合作協議",
                summary = "本校與美國史丹佛大學簽署學術合作協議，將在AI研究領域進行深度合作",
                content = "國立臺灣大學今日宣布與美國史丹佛大學簽署全面學術合作協議...",
                category = "INTERNATIONAL_COOPERATION",
                publishedAt = "2024-10-20T10:00:00Z",
                author = "秘書室",
                tags = listOf("國際合作", "學術交流", "AI研究"),
                metadata = NewsMetadata(
                    views = 1250,
                    likes = 85,
                    createdAt = "2024-10-20T09:00:00Z",
                    updatedAt = "2024-10-20T10:00:00Z"
                )
            ),
            FirebaseUniversityNews(
                id = "news_002",
                universityId = "ntu",
                title = "台大團隊研發新型AI演算法獲國際肯定",
                summary = "資工系團隊研發的新型機器學習演算法在國際頂尖期刊發表",
                content = "台大資工系研究團隊歷經三年研發...",
                category = "ACADEMIC_ACHIEVEMENT",
                publishedAt = "2024-10-18T14:30:00Z",
                author = "研發處",
                tags = listOf("AI", "研究成果", "機器學習"),
                metadata = NewsMetadata(
                    views = 890,
                    likes = 62,
                    createdAt = "2024-10-18T14:00:00Z",
                    updatedAt = "2024-10-18T14:30:00Z"
                )
            )
        )
        
        newsList.forEach { news ->
            firestore.collection(COLLECTION_UNIVERSITIES)
                .document(news.universityId)
                .collection("news")
                .document(news.id)
                .set(news)
                .await()
        }
        
        return newsList.size
    }
    
    /**
     * 創建範例大學
     */
    private fun createSampleUniversity(
        id: String,
        name: String,
        nameEn: String,
        city: String,
        ranking: Int,
        tuition: Int
    ): FirebaseUniversity {
        return FirebaseUniversity(
            id = id,
            name = name,
            nameEn = nameEn,
            city = city,
            district = "大安區",
            type = "PUBLIC",
            founded = 1928,
            website = "https://www.${id}.edu.tw",
            ranking = Ranking(
                domestic = ranking,
                qs = ranking * 20 + 50,
                timesHigherEd = ranking * 25 + 80,
                lastUpdated = java.util.Date()  // 🔧 修復：使用 Date 對象而非 String
            ),
            contact = Contact(
                phone = "+886-2-3366-3366",
                email = "info@${id}.edu.tw"
            ),
            statistics = Statistics(
                totalStudents = 30000,
                undergraduateStudents = 15000,
                graduateStudents = 15000,
                internationalStudents = 3000,
                facultyCount = 2000
            ),
            tuition = Tuition(
                undergraduate = TuitionLevel(
                    perSemester = tuition / 2,
                    perYear = tuition,
                    currency = "TWD"
                )
            ),
            metadata = Metadata(
                createdAt = "2024-01-01T00:00:00Z",
                updatedAt = "2024-10-25T00:00:00Z",
                version = 1,
                verifiedBy = "sample_data_generator"
            )
        )
    }
    
    /**
     * 清除所有範例資料
     */
    suspend fun clearAllSampleData(): Result<Int> = try {
        var count = 0
        
        // 清除大學資料（包括子集合）
        val universities = firestore.collection(COLLECTION_UNIVERSITIES).get().await()
        universities.documents.forEach { doc ->
            // 清除子集合
            clearSubcollections(doc.reference.path)
            doc.reference.delete().await()
            count++
        }
        
        Result.success(count)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 清除子集合
     */
    private suspend fun clearSubcollections(documentPath: String) {
        val subcollections = listOf("departments", "admissions", "facilities", "news")
        
        subcollections.forEach { subcollection ->
            val docs = firestore.collection("$documentPath/$subcollection").get().await()
            docs.documents.forEach { it.reference.delete().await() }
        }
    }
}

