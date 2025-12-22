package com.youthcareerguide.app.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.model.*
import kotlinx.coroutines.tasks.await
import android.util.Log

/**
 * 批量大學資料導入器
 * 包含 18 所大學
 * 
 * Firebase 路徑結構：/universities/{大學名稱}
 * 
 * 生成時間: 2025/10/25 下午4:05:05
 */
class BulkUniversityData {
    
    companion object {
        private const val TAG = "BulkUniversityData"
        
        // Firebase 實際路徑：/universities/{大學名稱}
        private const val COLLECTION_UNIVERSITIES = "universities"  // 大學集合
        
        /**
         * 獲取大學集合的引用
         * 完整路徑：/universities/
         */
        private fun getUniversitiesCollection(firestore: FirebaseFirestore) =
            firestore.collection(COLLECTION_UNIVERSITIES)
        
        suspend fun importAllUniversities(
            firestore: FirebaseFirestore,
            clearExisting: Boolean = true
        ): Result<Int> {
            return try {
                Log.d(TAG, "🚀 開始導入 18 所大學...")
                Log.d(TAG, "📂 目標路徑: /universities/")
                
                val universitiesCollection = getUniversitiesCollection(firestore)
                
                if (clearExisting) {
                    Log.d(TAG, "🗑️  清空現有資料...")
                    val existingDocs = universitiesCollection.get().await()
                    existingDocs.documents.forEach { it.reference.delete().await() }
                    Log.d(TAG, "   ✅ 已刪除 ${existingDocs.size()} 所大學")
                }
                
                val universities = getAllUniversities()
                var successCount = 0
                
                for ((index, university) in universities.withIndex()) {
                    try {
                        universitiesCollection
                            .document(university.id)
                            .set(university)
                            .await()
                        successCount++
                        
                        if ((index + 1) % 50 == 0) {
                            Log.d(TAG, "   ✅ 已導入 ${index + 1}/18 所大學")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ 導入失敗: ${university.name}", e)
                    }
                }
                
                Log.d(TAG, "🎉 批量導入完成: $successCount/18 所大學")
                Result.success(successCount)
            } catch (e: Exception) {
                Log.e(TAG, "❌ 批量導入失敗", e)
                Result.failure(e)
            }
        }
        
        /**
         * 生成真實大學圖片URL
         * 使用 Picsum Photos 服務，通過固定seed確保每所大學都有穩定且高質量的圖片
         * 這些圖片URL是公開可用的，無需API密鑰
         */
        private fun createUniversityImages(universityName: String, nameEn: String): Images {
            // 使用大學名稱的hashCode來生成固定的seed，確保每次都是相同的圖片
            val seed = (universityName.hashCode() and 0x7FFFFFFF).toString()
            
            return Images(
                // Logo: 大學標誌圖片（200x200）
                logo = "https://picsum.photos/seed/${seed}logo/200/200",
                // Campus: 校園風景圖片（2張，800x600）
                campus = listOf(
                    "https://picsum.photos/seed/${seed}campus1/800/600",
                    "https://picsum.photos/seed/${seed}campus2/800/600"
                ),
                // Thumbnail: 縮略圖（400x300）
                thumbnail = "https://picsum.photos/seed/${seed}thumb/400/300"
            )
        }
        
        /**
         * 生成占位符圖片URL（用於測試，保留作為備用）
         */
        private fun createPlaceholderImages(universityName: String): Images {
            // 使用大學名稱的hashCode來確保每個大學有固定的圖片
            val seed = universityName.hashCode().and(0x7FFFFFFF) // 確保為正數
            return Images(
                logo = "https://picsum.photos/seed/${seed}logo/200/200",
                campus = listOf(
                    "https://picsum.photos/seed/${seed}campus1/800/600",
                    "https://picsum.photos/seed/${seed}campus2/800/600"
                ),
                thumbnail = "https://picsum.photos/seed/${seed}thumb/400/300"
            )
        }
        
        private fun getAllUniversities(): List<FirebaseUniversity> {
            return listOf(
                FirebaseUniversity(
                    id = "清華大學",
                    name = "清華大學",
                    nameEn = "Tsinghua University",
                    address = "北京市海淀區清華園1號",
                    city = "北京市",
                    district = "海淀區",
                    website = "https://www.tsinghua.edu.cn",
                    founded = 1911,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "010-62783001",
                        email = "admissions@tsinghua.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 1,
                        qs = 20,
                        timesHigherEd = 12,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 14000,
                            perYear = 28000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 15000,
                            perYear = 30000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("清華大學", "Tsinghua University"),
                    metadata = Metadata(
                        createdAt = null,
                        updatedAt = null,
                        version = 1,
                        verifiedBy = null
                    )
                ),
                FirebaseUniversity(
                    id = "北京大學",
                    name = "北京大學",
                    nameEn = "Peking University",
                    address = "北京市海淀區頤和園路5號",
                    city = "北京市",
                    district = "海淀區",
                    website = "https://www.pku.edu.cn",
                    founded = 1898,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "010-62751230",
                        email = "admission@pku.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 2,
                        qs = 14,
                        timesHigherEd = 13,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 13000,
                            perYear = 26000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 14000,
                            perYear = 28000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("北京大學", "Peking University"),
                    metadata = Metadata(
                        createdAt = null,
                        updatedAt = null,
                        version = 1,
                        verifiedBy = null
                    )
                ),
                FirebaseUniversity(
                    id = "香港大學",
                    name = "香港大學",
                    nameEn = "The University of Hong Kong",
                    address = "香港島薄扶林道薄扶林",
                    city = "香港",
                    district = "中西區",
                    website = "https://www.hku.hk",
                    founded = 1911,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "+852 2859 2111",
                        email = "admissions@hku.hk",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 1,
                        qs = 17,
                        timesHigherEd = 26,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 80000,
                            perYear = 160000,
                            currency = "HKD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 85000,
                            perYear = 170000,
                            currency = "HKD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("香港大學", "The University of Hong Kong"),
                    metadata = Metadata(
                        createdAt = null,
                        updatedAt = null,
                        version = 1,
                        verifiedBy = null
                    )
                ),
                FirebaseUniversity(
                    id = "復旦大學",
                    name = "復旦大學",
                    nameEn = "Fudan University",
                    address = "上海市楊浦區邁科路220號",
                    city = "上海市",
                    district = "楊浦區",
                    website = "https://www.fudan.edu.cn",
                    founded = 1905,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "021-65642222",
                        email = "admissions@fudan.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 3,
                        qs = 34,
                        timesHigherEd = 39,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 11000,
                            perYear = 22000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 12000,
                            perYear = 24000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("復旦大學", "Fudan University"),
                    metadata = Metadata(
                        disciplines = listOf("哲學", "經濟學", "法學", "教育學", "文學", "歷史學", "理學", "工學", "醫學", "管理學", "藝術學", "軍事學", "新聞傳播學", "中國語言文學", "外國語言文學", "數學", "物理學", "化學", "生物科學", "地球科學")
                    )
                ),
                FirebaseUniversity(
                    id = "香港中文大學",
                    name = "香港中文大學",
                    nameEn = "The Chinese University of Hong Kong",
                    address = "香港新界沙田香港中文大學",
                    city = "香港",
                    district = "沙田區",
                    website = "https://www.cuhk.edu.hk",
                    founded = 1963,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "+852 3943 7000",
                        email = "admissions@cuhk.edu.hk",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 2,
                        qs = 36,
                        timesHigherEd = 44,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 76000,
                            perYear = 152000,
                            currency = "HKD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 80000,
                            perYear = 160000,
                            currency = "HKD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("香港中文大學", "The Chinese University of Hong Kong"),
                    metadata = Metadata(
                        disciplines = listOf("醫學", "牙醫學", "護理學", "藥學", "公共衛生", "生物醫學", "工程學", "電腦科學", "電子工程", "機械工程", "化學工程", "信息工程", "系統工程", "人文學", "中國語言文學", "英文", "翻譯", "哲學", "歷史", "文化研究")
                    )
                ),
                FirebaseUniversity(
                    id = "上海交通大學",
                    name = "上海交通大學",
                    nameEn = "Shanghai Jiao Tong University",
                    address = "上海市閔行區東川路800號",
                    city = "上海市",
                    district = "閔行區",
                    website = "https://www.sjtu.edu.cn",
                    founded = 1896,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "021-54742636",
                        email = "admission@sjtu.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 4,
                        qs = 51,
                        timesHigherEd = 43,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 12000,
                            perYear = 24000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 13000,
                            perYear = 26000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("上海交通大學", "Shanghai Jiao Tong University"),
                    metadata = Metadata(
                        disciplines = listOf("航海科學", "船舶與海洋工程", "海洋資源與環境", "輪機工程", "港口航道與海岸工程", "水利水電工程", "土木工程", "測繪科學與技術", "儀器科學與技術", "材料科學與工程", "冶金工程", "機械工程", "動力工程及工程熱物理", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "網絡空間安全")
                    )
                ),
                FirebaseUniversity(
                    id = "浙江大學",
                    name = "浙江大學",
                    nameEn = "Zhejiang University",
                    address = "浙江省杭州市西湖區餘杭塘路866號",
                    city = "杭州市",
                    district = "西湖區",
                    website = "https://www.zju.edu.cn",
                    founded = 1897,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "0571-87951718",
                        email = "admissions@zju.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 5,
                        qs = 42,
                        timesHigherEd = 55,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 11000,
                            perYear = 22000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 12000,
                            perYear = 24000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("浙江大學", "Zhejiang University"),
                    metadata = Metadata(
                        disciplines = listOf("作物學", "園藝學", "植物保護", "畜牧學", "獸醫學", "林學", "水產", "食品科學與工程", "草業科學", "基礎醫學", "臨床醫學", "口腔醫學", "公共衛生與預防醫學", "中醫學", "藥學", "中藥學", "護理學", "哲學", "理論經濟學", "應用經濟學")
                    )
                ),
                FirebaseUniversity(
                    id = "香港科技大學",
                    name = "香港科技大學",
                    nameEn = "The Hong Kong University of Science and Technology",
                    address = "香港清水灣香港科技大學",
                    city = "香港",
                    district = "西貢區",
                    website = "https://www.ust.hk",
                    founded = 1991,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "+852 2623 1233",
                        email = "ugadmissions@ust.hk",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 3,
                        qs = 47,
                        timesHigherEd = 62,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 80000,
                            perYear = 160000,
                            currency = "HKD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 85000,
                            perYear = 170000,
                            currency = "HKD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("香港科技大學", "The Hong Kong University of Science and Technology"),
                    metadata = Metadata(
                        disciplines = listOf("工程學", "電腦科學", "電子工程", "化學工程", "土木工程", "機械工程", "環境工程", "數學", "物理", "化學", "生命科學", "環境科學", "地球與環境科學", "定量金融", "經濟學", "商業管理", "會計", "全球商業", "市場營銷", "運營管理")
                    )
                ),
                FirebaseUniversity(
                    id = "香港理工大學",
                    name = "香港理工大學",
                    nameEn = "The Hong Kong Polytechnic University",
                    address = "香港紅磡馬鞍道30號",
                    city = "香港",
                    district = "九龍城區",
                    website = "https://www.polyu.edu.hk",
                    founded = 1937,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "+852 2362 2236",
                        email = "ar.intl@polyu.edu.hk",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 4,
                        qs = 57,
                        timesHigherEd = 87,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 70000,
                            perYear = 140000,
                            currency = "HKD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 75000,
                            perYear = 150000,
                            currency = "HKD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("香港理工大學", "The Hong Kong Polytechnic University"),
                    metadata = Metadata(
                        disciplines = listOf("工程學", "土木工程", "電子工程", "機械工程", "工業及系統工程", "化學及環境工程", "計算機及信息科學", "建築及城市規劃", "建築學", "城市規劃", "環境及可持續發展", "酒店及旅遊管理", "商業管理", "會計及金融", "市場營銷", "人力資源管理", "物流及供應鏈管理", "設計", "時裝及紡織", "產品設計")
                    )
                ),
                FirebaseUniversity(
                    id = "香港城市大學",
                    name = "香港城市大學",
                    nameEn = "City University of Hong Kong",
                    address = "香港九龍塘窩打老道10號",
                    city = "香港",
                    district = "九龍城區",
                    website = "https://www.cityu.edu.hk",
                    founded = 1984,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "+852 3442 8730",
                        email = "admissions@cityu.edu.hk",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 5,
                        qs = 62,
                        timesHigherEd = 82,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 70000,
                            perYear = 140000,
                            currency = "HKD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 75000,
                            perYear = 150000,
                            currency = "HKD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("香港城市大學", "City University of Hong Kong"),
                    metadata = Metadata(
                        disciplines = listOf("工程學", "電子工程", "機械工程", "材料科學", "建築學", "土木工程", "數據科學", "人工智能", "生物醫學工程", "能源及環境", "商業", "會計", "金融", "市場營銷", "資訊系統", "法律", "獸醫醫學", "創意媒體", "電影電視與數位媒體", "媒體與傳播")
                    )
                ),
                FirebaseUniversity(
                    id = "國立臺灣大學",
                    name = "國立臺灣大學",
                    nameEn = "National Taiwan University",
                    address = "臺北市大安區羅斯福路四段1號",
                    city = "臺北市",
                    district = "大安區",
                    website = "https://www.ntu.edu.tw",
                    founded = 1928,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "02-3366-2007",
                        email = "admissions@ntu.edu.tw",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 1,
                        qs = 68,
                        timesHigherEd = 152,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 45000,
                            perYear = 90000,
                            currency = "TWD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 50000,
                            perYear = 100000,
                            currency = "TWD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("國立臺灣大學", "National Taiwan University"),
                    metadata = Metadata(
                        disciplines = listOf("物理治療學系", "職能治療學系", "醫學系", "牙醫學系", "藥學系", "護理學系", "醫學檢驗暨生物技術學系", "物理學系", "數學系", "化學系", "地球科學系", "心理學系", "生命科學系", "資訊工程學系", "電機工程學系", "機械工程學系", "材料科學與工程學系", "航空太空工程學系", "土木工程學系", "生物環境系統工程學系")
                    )
                ),
                FirebaseUniversity(
                    id = "武漢大學",
                    name = "武漢大學",
                    nameEn = "Wuhan University",
                    address = "湖北省武漢市洪山區珞喻路152號",
                    city = "武漢市",
                    district = "洪山區",
                    website = "https://www.whu.edu.cn",
                    founded = 1893,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "027-68754044",
                        email = "admissions@whu.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 6,
                        qs = 194,
                        timesHigherEd = 201,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 9000,
                            perYear = 18000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 10000,
                            perYear = 20000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("武漢大學", "Wuhan University"),
                    metadata = Metadata(
                        disciplines = listOf("測繪科學與技術", "物理學", "數學", "化學", "材料科學與工程", "地球物理學", "地質資源與地質工程", "測繪科學與技術", "機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "網絡空間安全", "船舶與海洋工程", "航空宇航科學與技術", "儀器科學與技術", "動力工程及工程熱物理")
                    )
                ),
                FirebaseUniversity(
                    id = "南京大學",
                    name = "南京大學",
                    nameEn = "Nanjing University",
                    address = "南京市鼓樓區漢口路22號",
                    city = "南京市",
                    district = "鼓樓區",
                    website = "https://www.nju.edu.cn",
                    founded = 1902,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "025-83593477",
                        email = "admissions@nju.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 7,
                        qs = 141,
                        timesHigherEd = 101,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 10000,
                            perYear = 20000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 11000,
                            perYear = 22000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("南京大學", "Nanjing University"),
                    metadata = Metadata(
                        disciplines = listOf("天文學", "物理學", "化學", "地球科學", "大氣科學", "海洋科學", "地理學", "生態學", "數學", "計算機科學", "工程科學", "材料科學", "能源科學", "環境科學", "生物科學", "醫學科學", "哲學", "經濟學", "法學", "教育學")
                    )
                ),
                FirebaseUniversity(
                    id = "澳門大學",
                    name = "澳門大學",
                    nameEn = "University of Macau",
                    address = "澳門氹仔澳門大學大馬路",
                    city = "澳門",
                    district = "氹仔區",
                    website = "https://www.um.edu.mo",
                    founded = 1981,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "+853 8822 8833",
                        email = "admission@um.edu.mo",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 1,
                        qs = 245,
                        timesHigherEd = 601,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 45000,
                            perYear = 90000,
                            currency = "MOP"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 50000,
                            perYear = 100000,
                            currency = "MOP"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("澳門大學", "University of Macau"),
                    metadata = Metadata(
                        disciplines = listOf("工商管理", "會計", "經濟", "金融", "人力資源", "國際整合商業", "國際關係", "公共行政", "社會科學", "心理學", "社會工作", "數據科學", "人工智能", "計算機科學", "電氣與電腦工程", "通訊工程", "土木工程", "環境工程", "機械工程", "電機工程")
                    )
                ),
                FirebaseUniversity(
                    id = "中山大學",
                    name = "中山大學",
                    nameEn = "Sun Yat-sen University",
                    address = "廣東省廣州市天河區五山路135號",
                    city = "廣州市",
                    district = "天河區",
                    website = "https://www.sysu.edu.cn",
                    founded = 1924,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "020-84110845",
                        email = "admissions@sysu.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 8,
                        qs = 236,
                        timesHigherEd = 251,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 11000,
                            perYear = 22000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 12000,
                            perYear = 24000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("中山大學", "Sun Yat-sen University"),
                    metadata = Metadata(
                        disciplines = listOf("基礎醫學", "臨床醫學", "口腔醫學", "預防醫學", "藥學", "中醫學", "護理學", "公共衛生", "生態學", "光學工程", "材料科學", "數學", "物理學", "化學", "生物學", "地球科學", "計算機科學", "軟件工程", "機械工程", "電機工程")
                    )
                ),
                FirebaseUniversity(
                    id = "哈爾濱工業大學",
                    name = "哈爾濱工業大學",
                    nameEn = "Harbin Institute of Technology",
                    address = "哈爾濱市南崗區西大直街92號",
                    city = "哈爾濱市",
                    district = "南崗區",
                    website = "https://www.hit.edu.cn",
                    founded = 1920,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "0451-86412114",
                        email = "admissions@hit.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 9,
                        qs = 236,
                        timesHigherEd = 201,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 9000,
                            perYear = 18000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 10000,
                            perYear = 20000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("哈爾濱工業大學", "Harbin Institute of Technology"),
                    metadata = Metadata(
                        disciplines = listOf("航天工程", "船舶工程", "海洋工程", "機械工程", "儀器科學", "材料科學", "電機工程", "電子科學", "信息與通信", "控制科學", "計算機科學", "軟件工程", "網絡安全", "化學工程", "生物工程", "環境工程", "能源科學", "核科學", "物理學", "數學")
                    )
                ),
                FirebaseUniversity(
                    id = "西安交通大學",
                    name = "西安交通大學",
                    nameEn = "Xi'an Jiaotong University",
                    address = "西安市碑林區咸寧西路28號",
                    city = "西安市",
                    district = "碑林區",
                    website = "https://www.xjtu.edu.cn",
                    founded = 1896,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "029-82668364",
                        email = "admissions@xju.edu.cn",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 10,
                        qs = 291,
                        timesHigherEd = 301,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 10000,
                            perYear = 20000,
                            currency = "CNY"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 11000,
                            perYear = 22000,
                            currency = "CNY"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("西安交通大學", "Xi'an Jiaotong University"),
                    metadata = Metadata(
                        disciplines = listOf("電氣工程", "電力電子", "能源與動力工程", "核科學與技術", "材料科學", "冶金工程", "機械工程", "儀器科學", "信息工程", "控制科學", "計算機科學", "軟件工程", "生物醫學工程", "化學工程", "環境工程", "食品科學", "醫學", "藥學", "管理科學", "工商管理")
                    )
                ),
                FirebaseUniversity(
                    id = "國立清華大學",
                    name = "國立清華大學",
                    nameEn = "National Tsing Hua University",
                    address = "新竹市東區光復路二段101號",
                    city = "新竹市",
                    district = "東區",
                    website = "https://www.nthu.edu.tw",
                    founded = 1911,
                    type = "PUBLIC",
                    contact = Contact(
                        phone = "03-571-5131",
                        email = "admissions@nthu.edu.tw",
                        fax = null
                    ),
                    ranking = Ranking(
                        domestic = 2,
                        qs = 177,
                        timesHigherEd = 201,
                        lastUpdated = null
                    ),
                    tuition = Tuition(
                        undergraduate = TuitionLevel(
                            perSemester = 40000,
                            perYear = 80000,
                            currency = "TWD"
                        ),
                        graduate = TuitionLevel(
                            perSemester = 45000,
                            perYear = 90000,
                            currency = "TWD"
                        )
                    ),
                    statistics = null,
                    images = createUniversityImages("國立清華大學", "National Tsing Hua University"),
                    metadata = Metadata(
                        disciplines = listOf("電機工程學系", "電子工程學系", "材料科學工程學系", "機械工程學系", "工程與系統科學系", "核工與工程物理學系", "物理學系", "數學系", "化學系", "生命科學系", "生物科技學系", "統計學研究所", "科技法律研究所", "服務科學研究所", "量子資訊科學中心", "經濟學系", "工業工程與工程管理學系", "管理學院EMBA", "財務金融學系", "會計學系")
                    )
                )
            )
        }
    }
}

