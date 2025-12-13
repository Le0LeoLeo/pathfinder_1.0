package com.youthcareerguide.app.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.model.*
import kotlinx.coroutines.tasks.await

/**
 * Firebase 數據導入工具
 * 
 * 用於導入初始測試數據到 Firestore
 */
class FirebaseDataImporter(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val TAG = "FirebaseDataImporter"
        private const val COLLECTION_UNIVERSITIES = "universities"  // Firebase 集合名稱為 "universities"
        
        // 已知的大學列表（實際數據路徑：/universities/{大學名稱}）
        // 根據 Firebase 實際數據更新
        private val KNOWN_UNIVERSITIES = listOf(
            "上海交通大學",
            "中國海洋大學",
            "中國科學院大學",
            "南京大學",
            "復旦大學",
            "同濟大學",
            "東北大學",
            "浙江大學"
        )
    }
    
    /**
     * 檢查 Firestore 中是否已有數據
     * 
     * 檢查實際的大學數據路徑 /universities/{大學名稱}
     */
    suspend fun hasData(): Boolean {
        return try {
            Log.d(TAG, "🔍 開始檢查 Firestore 數據...")
            Log.d(TAG, "   集合: $COLLECTION_UNIVERSITIES")
            Log.d(TAG, "   檢查已知大學: ${KNOWN_UNIVERSITIES.joinToString(", ")}")
            
            // 檢查第一所已知大學是否存在
            val firstUniversity = KNOWN_UNIVERSITIES.firstOrNull()
            if (firstUniversity == null) {
                Log.w(TAG, "⚠️ 沒有配置已知大學列表")
                return false
            }
            
            // 檢查路徑：/universities/{大學名稱}
            val snapshot = firestore.collection(COLLECTION_UNIVERSITIES)
                .document(firstUniversity)
                .get(com.google.firebase.firestore.Source.SERVER)
                .await()
            
            Log.d(TAG, "📊 查詢完成")
            Log.d(TAG, "   檢查大學: $firstUniversity")
            Log.d(TAG, "   文檔存在: ${snapshot.exists()}")
            
            val hasData = snapshot.exists()
            
            if (hasData) {
                Log.d(TAG, "   文檔 ID: ${snapshot.id}")
                Log.d(TAG, "   文檔數據: ${snapshot.data}")
                Log.d(TAG, "✅ Firestore 數據檢查: 已有數據")
                Log.d(TAG, "   路徑: /universities/$firstUniversity")
            } else {
                Log.w(TAG, "⚠️ Firestore 數據檢查: 無數據")
                Log.w(TAG, "   路徑: /universities/$firstUniversity")
                Log.w(TAG, "   請確認 Firebase 中是否有大學數據")
            }
            
            hasData
        } catch (e: Exception) {
            Log.e(TAG, "❌ 檢查數據時發生錯誤: ${e.message}", e)
            Log.e(TAG, "   異常類型: ${e.javaClass.simpleName}")
            Log.e(TAG, "   堆棧跟蹤: ${e.stackTraceToString()}")
            Log.e(TAG, "   可能原因: 1. 網路連接問題 2. Firebase 權限問題 3. 路徑不存在")
            false
        }
    }
    
    /**
     * 導入台灣前 10 所大學的測試數據
     */
    suspend fun importSampleData(): Result<Int> {
        return try {
            Log.d(TAG, "🚀 開始導入測試數據...")
            
            // 導入大學基本資料
            val universities = getSampleUniversities()
            var successCount = 0
            
            for (university in universities) {
                try {
                    firestore.collection(COLLECTION_UNIVERSITIES)
                        .document(university.id)
                        .set(university)
                        .await()
                    
                    successCount++
                    Log.d(TAG, "✅ 成功導入大學: ${university.name}")
                    
                    // 導入該大學的學科資料
                    importDepartmentsForUniversity(university.id)
                    
                    // 導入該大學的入學要求
                    importAdmissionsForUniversity(university.id)
                    
                    // 導入該大學的設施
                    importFacilitiesForUniversity(university.id)
                    
                    // 導入該大學的新聞
                    importNewsForUniversity(university.id)
                    
                } catch (e: Exception) {
                    Log.e(TAG, "❌ 導入失敗: ${university.name}", e)
                }
            }
            
            Log.d(TAG, "🎉 數據導入完成: $successCount/${universities.size} 所大學（含完整資料）")
            Result.success(successCount)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 數據導入失敗", e)
            Result.failure(e)
        }
    }
    
    /**
     * 為指定大學導入學科資料
     */
    private suspend fun importDepartmentsForUniversity(universityId: String) {
        try {
            val departments = getSampleDepartments(universityId)
            for (department in departments) {
                firestore.collection(COLLECTION_UNIVERSITIES)
                    .document(universityId)
                    .collection("departments")
                    .document(department.id)
                    .set(department)
                    .await()
            }
            Log.d(TAG, "  📚 導入 ${departments.size} 個學科")
        } catch (e: Exception) {
            Log.e(TAG, "  ❌ 學科導入失敗: $universityId", e)
        }
    }
    
    /**
     * 為指定大學導入入學要求
     */
    private suspend fun importAdmissionsForUniversity(universityId: String) {
        try {
            val admissions = getSampleAdmissions(universityId)
            for (admission in admissions) {
                firestore.collection(COLLECTION_UNIVERSITIES)
                    .document(universityId)
                    .collection("admissions")
                    .document(admission.id)
                    .set(admission)
                    .await()
            }
            Log.d(TAG, "  📝 導入 ${admissions.size} 個入學要求")
        } catch (e: Exception) {
            Log.e(TAG, "  ❌ 入學要求導入失敗: $universityId", e)
        }
    }
    
    /**
     * 為指定大學導入設施資料
     */
    private suspend fun importFacilitiesForUniversity(universityId: String) {
        try {
            val facilities = getSampleFacilities(universityId)
            for (facility in facilities) {
                firestore.collection(COLLECTION_UNIVERSITIES)
                    .document(universityId)
                    .collection("facilities")
                    .document(facility.id)
                    .set(facility)
                    .await()
            }
            Log.d(TAG, "  🏢 導入 ${facilities.size} 個設施")
        } catch (e: Exception) {
            Log.e(TAG, "  ❌ 設施導入失敗: $universityId", e)
        }
    }
    
    /**
     * 為指定大學導入新聞資料
     */
    private suspend fun importNewsForUniversity(universityId: String) {
        try {
            val news = getSampleNews(universityId)
            for (newsItem in news) {
                firestore.collection(COLLECTION_UNIVERSITIES)
                    .document(universityId)
                    .collection("news")
                    .document(newsItem.id)
                    .set(newsItem)
                    .await()
            }
            Log.d(TAG, "  📰 導入 ${news.size} 則新聞")
        } catch (e: Exception) {
            Log.e(TAG, "  ❌ 新聞導入失敗: $universityId", e)
        }
    }
    
    /**
     * 獲取台灣前 10 所大學的樣本數據
     */
    private fun getSampleUniversities(): List<FirebaseUniversity> {
        return listOf(
            // 1. 國立台灣大學
            FirebaseUniversity(
                id = "ntu",
                name = "國立台灣大學",
                nameEn = "National Taiwan University",
                type = "PUBLIC",
                city = "台北市",
                district = "大安區",
                address = "台北市大安區羅斯福路四段1號",
                website = "https://www.ntu.edu.tw",
                founded = 1928,
                ranking = Ranking(domestic = 1, qs = 69, timesHigherEd = 113, lastUpdated = java.util.Date()),
                contact = Contact(phone = "02-3366-3366", email = "contact@ntu.edu.tw", fax = "02-2362-7651"),
                statistics = Statistics(
                    totalStudents = 33000,
                    undergraduateStudents = 17000,
                    graduateStudents = 16000,
                    internationalStudents = 3500,
                    facultyCount = 2100
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 56000, perSemester = 28000),
                    graduate = TuitionLevel(perYear = 60000, perSemester = 30000)
                )
            ),
            
            // 2. 國立清華大學
            FirebaseUniversity(
                id = "nthu",
                name = "國立清華大學",
                nameEn = "National Tsing Hua University",
                type = "PUBLIC",
                city = "新竹市",
                district = "東區",
                address = "新竹市東區光復路二段101號",
                website = "https://www.nthu.edu.tw",
                founded = 1956,
                ranking = Ranking(domestic = 2, qs = 180, timesHigherEd = 301, lastUpdated = java.util.Date()),
                contact = Contact(phone = "03-571-5131", email = "contact@nthu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 16500,
                    undergraduateStudents = 8000,
                    graduateStudents = 8500,
                    internationalStudents = 1800,
                    facultyCount = 900
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            ),
            
            // 3. 國立陽明交通大學
            FirebaseUniversity(
                id = "nycu",
                name = "國立陽明交通大學",
                nameEn = "National Yang Ming Chiao Tung University",
                type = "PUBLIC",
                city = "新竹市",
                district = "東區",
                address = "新竹市東區大學路1001號",
                website = "https://www.nycu.edu.tw",
                founded = 2021,
                ranking = Ranking(domestic = 3, qs = 254, timesHigherEd = 401, lastUpdated = java.util.Date()),
                contact = Contact(phone = "03-513-1313", email = "contact@nycu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 18000,
                    undergraduateStudents = 9000,
                    graduateStudents = 9000,
                    internationalStudents = 2000,
                    facultyCount = 1000
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            ),
            
            // 4. 國立成功大學
            FirebaseUniversity(
                id = "ncku",
                name = "國立成功大學",
                nameEn = "National Cheng Kung University",
                type = "PUBLIC",
                city = "台南市",
                district = "東區",
                address = "台南市東區大學路1號",
                website = "https://www.ncku.edu.tw",
                founded = 1931,
                ranking = Ranking(domestic = 4, qs = 234, timesHigherEd = 501, lastUpdated = java.util.Date()),
                contact = Contact(phone = "06-275-7575", email = "contact@ncku.edu.tw"),
                statistics = Statistics(
                    totalStudents = 22500,
                    undergraduateStudents = 12000,
                    graduateStudents = 10500,
                    internationalStudents = 2200,
                    facultyCount = 1300
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            ),
            
            // 5. 國立政治大學
            FirebaseUniversity(
                id = "nccu",
                name = "國立政治大學",
                nameEn = "National Chengchi University",
                type = "PUBLIC",
                city = "台北市",
                district = "文山區",
                address = "台北市文山區指南路二段64號",
                website = "https://www.nccu.edu.tw",
                founded = 1927,
                ranking = Ranking(domestic = 5, qs = 511, timesHigherEd = 601, lastUpdated = java.util.Date()),
                contact = Contact(phone = "02-2939-3091", email = "contact@nccu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 16000,
                    undergraduateStudents = 8500,
                    graduateStudents = 7500,
                    internationalStudents = 1500,
                    facultyCount = 750
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 52000, perSemester = 26000),
                    graduate = TuitionLevel(perYear = 56000, perSemester = 28000)
                )
            ),
            
            // 6. 國立中央大學
            FirebaseUniversity(
                id = "ncu",
                name = "國立中央大學",
                nameEn = "National Central University",
                type = "PUBLIC",
                city = "桃園市",
                district = "中壢區",
                address = "桃園市中壢區中大路300號",
                website = "https://www.ncu.edu.tw",
                founded = 1962,
                ranking = Ranking(domestic = 6, qs = 701, timesHigherEd = 801, lastUpdated = java.util.Date()),
                contact = Contact(phone = "03-422-7151", email = "contact@ncu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 13000,
                    undergraduateStudents = 7000,
                    graduateStudents = 6000,
                    internationalStudents = 1200,
                    facultyCount = 650
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            ),
            
            // 7. 國立中山大學
            FirebaseUniversity(
                id = "nsysu",
                name = "國立中山大學",
                nameEn = "National Sun Yat-sen University",
                type = "PUBLIC",
                city = "高雄市",
                district = "鼓山區",
                address = "高雄市鼓山區蓮海路70號",
                website = "https://www.nsysu.edu.tw",
                founded = 1980,
                ranking = Ranking(domestic = 7, qs = 801, timesHigherEd = 1001, lastUpdated = java.util.Date()),
                contact = Contact(phone = "07-525-2000", email = "contact@nsysu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 10000,
                    undergraduateStudents = 5500,
                    graduateStudents = 4500,
                    internationalStudents = 1000,
                    facultyCount = 550
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            ),
            
            // 8. 國立台灣師範大學
            FirebaseUniversity(
                id = "ntnu",
                name = "國立台灣師範大學",
                nameEn = "National Taiwan Normal University",
                type = "PUBLIC",
                city = "台北市",
                district = "大安區",
                address = "台北市大安區和平東路一段162號",
                website = "https://www.ntnu.edu.tw",
                founded = 1946,
                ranking = Ranking(domestic = 8, qs = 401, timesHigherEd = 601, lastUpdated = java.util.Date()),
                contact = Contact(phone = "02-7749-1111", email = "contact@ntnu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 15500,
                    undergraduateStudents = 8000,
                    graduateStudents = 7500,
                    internationalStudents = 1400,
                    facultyCount = 800
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 52000, perSemester = 26000),
                    graduate = TuitionLevel(perYear = 56000, perSemester = 28000)
                )
            ),
            
            // 9. 國立台灣科技大學
            FirebaseUniversity(
                id = "ntust",
                name = "國立台灣科技大學",
                nameEn = "National Taiwan University of Science and Technology",
                type = "PUBLIC",
                city = "台北市",
                district = "大安區",
                address = "台北市大安區基隆路四段43號",
                website = "https://www.ntust.edu.tw",
                founded = 1974,
                ranking = Ranking(domestic = 9, qs = 267, timesHigherEd = 801, lastUpdated = java.util.Date()),
                contact = Contact(phone = "02-2737-6000", email = "contact@ntust.edu.tw"),
                statistics = Statistics(
                    totalStudents = 10500,
                    undergraduateStudents = 5500,
                    graduateStudents = 5000,
                    internationalStudents = 1300,
                    facultyCount = 550
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            ),
            
            // 10. 國立中興大學
            FirebaseUniversity(
                id = "nchu",
                name = "國立中興大學",
                nameEn = "National Chung Hsing University",
                type = "PUBLIC",
                city = "台中市",
                district = "南區",
                address = "台中市南區興大路145號",
                website = "https://www.nchu.edu.tw",
                founded = 1919,
                ranking = Ranking(domestic = 10, qs = 601, timesHigherEd = 801, lastUpdated = java.util.Date()),
                contact = Contact(phone = "04-2284-0111", email = "contact@nchu.edu.tw"),
                statistics = Statistics(
                    totalStudents = 14000,
                    undergraduateStudents = 7500,
                    graduateStudents = 6500,
                    internationalStudents = 1100,
                    facultyCount = 700
                ),
                tuition = Tuition(
                    undergraduate = TuitionLevel(perYear = 54000, perSemester = 27000),
                    graduate = TuitionLevel(perYear = 58000, perSemester = 29000)
                )
            )
        )
    }
    
    /**
     * 獲取樣本學科資料
     */
    private fun getSampleDepartments(universityId: String): List<FirebaseDepartment> {
        return listOf(
            FirebaseDepartment(
                id = "${universityId}_cs",
                universityId = universityId,
                name = "資訊工程學系",
                nameEn = "Department of Computer Science",
                college = "工學院",
                category = "ENGINEERING",
                description = "培養學生具備資訊科技專業知識與實務能力，包括軟體工程、人工智慧、資料科學等領域。",
                features = listOf(
                    "業界合作實習機會",
                    "國際交流計畫",
                    "豐富的研究資源",
                    "頂尖師資團隊"
                )
            ),
            FirebaseDepartment(
                id = "${universityId}_ee",
                universityId = universityId,
                name = "電機工程學系",
                nameEn = "Department of Electrical Engineering",
                college = "工學院",
                category = "ENGINEERING",
                description = "涵蓋電力系統、通訊工程、控制工程等領域，培養電機工程專業人才。",
                features = listOf(
                    "完善的實驗設備",
                    "產學合作計畫",
                    "國際認證課程"
                )
            ),
            FirebaseDepartment(
                id = "${universityId}_ba",
                universityId = universityId,
                name = "企業管理學系",
                nameEn = "Department of Business Administration",
                college = "管理學院",
                category = "BUSINESS",
                description = "培養具備國際視野的管理人才，課程包括策略管理、行銷、財務等領域。",
                features = listOf(
                    "國際雙聯學位",
                    "企業實習計畫",
                    "MBA預備課程"
                )
            )
        )
    }
    
    /**
     * 獲取樣本入學要求資料
     */
    private fun getSampleAdmissions(universityId: String): List<FirebaseAdmission> {
        return listOf(
            FirebaseAdmission(
                id = "${universityId}_2024_undergrad",
                universityId = universityId,
                year = 2024,
                level = "UNDERGRADUATE",
                department = "全系所",
                generalAdmission = GeneralAdmissionInfo(
                    method = "學測申請入學",
                    minimumScore = 50,
                    requiredSubjects = listOf("國文", "英文", "數學", "自然")
                ),
                applicationPeriod = ApplicationPeriod(
                    start = "2024-03-01",
                    end = "2024-03-15"
                ),
                quota = QuotaInfo(
                    total = 1500,
                    general = 1200,
                    special = 300
                )
            ),
            FirebaseAdmission(
                id = "${universityId}_2024_graduate",
                universityId = universityId,
                year = 2024,
                level = "GRADUATE",
                department = "全系所",
                generalAdmission = GeneralAdmissionInfo(
                    method = "書面審查 + 口試",
                    minimumScore = 0,
                    requiredSubjects = listOf("研究計畫", "推薦信")
                ),
                applicationPeriod = ApplicationPeriod(
                    start = "2024-03-01",
                    end = "2024-03-31"
                ),
                quota = QuotaInfo(
                    total = 800,
                    general = 650,
                    special = 150
                )
            )
        )
    }
    
    /**
     * 獲取樣本設施資料
     */
    private fun getSampleFacilities(universityId: String): List<FirebaseFacility> {
        return listOf(
            FirebaseFacility(
                id = "${universityId}_library",
                universityId = universityId,
                name = "總圖書館",
                nameEn = "Main Library",
                type = "LIBRARY",
                description = "館藏豐富的現代化圖書館，提供安靜的閱讀空間與多元學習資源。",
                specifications = FacilitySpecs(
                    area = 15000,
                    floors = 8,
                    capacity = 2000,
                    books = 1000000,
                    journals = 5000,
                    electronicResources = true
                ),
                services = listOf(
                    "24小時自習室",
                    "電子資料庫",
                    "影印服務",
                    "研究小間",
                    "多媒體視聽室"
                ),
                openingHours = OpeningHours(
                    weekday = TimeSlot(open = "08:00", close = "22:00"),
                    weekend = TimeSlot(open = "09:00", close = "17:00"),
                    holiday = "CLOSED"
                )
            ),
            FirebaseFacility(
                id = "${universityId}_gym",
                universityId = universityId,
                name = "體育館",
                nameEn = "Sports Center",
                type = "SPORTS",
                description = "設備完善的運動設施，包括籃球場、游泳池、健身房等。",
                specifications = FacilitySpecs(
                    area = 8000,
                    floors = 3,
                    capacity = 500
                ),
                services = listOf(
                    "籃球場",
                    "排球場",
                    "游泳池",
                    "健身房",
                    "韻律教室"
                ),
                openingHours = OpeningHours(
                    weekday = TimeSlot(open = "06:00", close = "22:00"),
                    weekend = TimeSlot(open = "08:00", close = "20:00")
                )
            ),
            FirebaseFacility(
                id = "${universityId}_dormitory",
                universityId = universityId,
                name = "學生宿舍",
                nameEn = "Student Dormitory",
                type = "DORMITORY",
                description = "舒適安全的住宿環境，提供各式宿舍選擇。",
                specifications = FacilitySpecs(
                    floors = 12,
                    capacity = 2000
                ),
                services = listOf(
                    "24小時保全",
                    "洗衣間",
                    "交誼廳",
                    "自習室",
                    "廚房"
                )
            )
        )
    }
    
    /**
     * 獲取樣本新聞資料
     */
    private fun getSampleNews(universityId: String): List<FirebaseUniversityNews> {
        return listOf(
            FirebaseUniversityNews(
                id = "${universityId}_news_001",
                universityId = universityId,
                title = "本校與國際知名大學簽訂合作協議",
                summary = "擴展國際交流合作，提供學生更多海外學習機會",
                category = "INTERNATIONAL_COOPERATION",
                publishedAt = "2024-10-20",
                author = "國際事務處",
                tags = listOf("國際合作", "交流計畫", "雙聯學位")
            ),
            FirebaseUniversityNews(
                id = "${universityId}_news_002",
                universityId = universityId,
                title = "研究團隊獲得科技部重大研究計畫補助",
                summary = "本校教授帶領團隊在人工智慧領域取得重大突破",
                category = "ACADEMIC",
                publishedAt = "2024-10-15",
                author = "研發處",
                tags = listOf("研究", "人工智慧", "科技部")
            ),
            FirebaseUniversityNews(
                id = "${universityId}_news_003",
                universityId = universityId,
                title = "年度校園開放日即將舉行",
                summary = "歡迎高中生及家長蒞臨參觀，了解本校特色與學習環境",
                category = "EVENT",
                publishedAt = "2024-10-10",
                author = "教務處",
                tags = listOf("校園開放日", "招生", "參訪")
            )
        )
    }
}
