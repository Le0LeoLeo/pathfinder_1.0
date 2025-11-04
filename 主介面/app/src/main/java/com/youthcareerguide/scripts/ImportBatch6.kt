package com.youthcareerguide.scripts

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * 第 6 批大學資料導入
 * 包含：
 * - 香港大學（7 所）
 * - 澳門大學（6 所）
 * - 台灣大學（排名 1-16，16 所）
 * 
 * 總計：29 所
 * 
 * @author System
 * @since 2025-10-26
 */
class ImportBatch6 {
    
    private val firestore = FirebaseFirestore.getInstance()
    
    data class ImportResult(
        val successCount: Int,
        val failCount: Int,
        val skipCount: Int,
        val durationSeconds: Long
    )
    
    /**
     * 執行第 6 批資料導入
     */
    suspend fun importBatch6(): ImportResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        var successCount = 0
        var failCount = 0
        var skipCount = 0
        
        val universities = listOf(
            // ========================================
            // 香港大學（7 所）
            // ========================================
            createUniversity(
                name = "香港中文大學",
                nameEn = "The Chinese University of Hong Kong",
                address = "香港沙田馬料水",
                city = "香港",
                district = "沙田區",
                type = "PUBLIC",
                founded = 1963,
                domesticRanking = 2,
                qsRanking = 36,
                timesHigherEdRanking = 53,
                phone = "+852-3943-7000",
                email = "admissions@cuhk.edu.hk",
                website = "https://www.cuhk.edu.hk",
                undergraduateTuitionPerSemester = 70000,
                undergraduateTuitionPerYear = 140000,
                graduateTuitionPerSemester = 75000,
                graduateTuitionPerYear = 150000,
                currency = "HKD",
                disciplines = listOf("醫學", "工商管理", "工程學", "社會科學", "人文學科", "自然科學", "法學", "教育學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "香港城市大學",
                nameEn = "City University of Hong Kong",
                address = "香港九龍塘達之路200號",
                city = "香港",
                district = "九龍城區",
                type = "PUBLIC",
                founded = 1984,
                domesticRanking = 3,
                qsRanking = 54,
                timesHigherEdRanking = 82,
                phone = "+852-3442-9094",
                email = "admissions@cityu.edu.hk",
                website = "https://www.cityu.edu.hk",
                undergraduateTuitionPerSemester = 65000,
                undergraduateTuitionPerYear = 130000,
                graduateTuitionPerSemester = 70000,
                graduateTuitionPerYear = 140000,
                currency = "HKD",
                disciplines = listOf("工程學", "工商管理", "計算機科學與技術", "社會科學", "人文學科", "自然科學", "法學", "創意媒體")
            ),
            
            createUniversity(
                name = "香港科技大學",
                nameEn = "The Hong Kong University of Science and Technology",
                address = "香港清水灣",
                city = "香港",
                district = "西貢區",
                type = "PUBLIC",
                founded = 1991,
                domesticRanking = 4,
                qsRanking = 60,
                timesHigherEdRanking = 64,
                phone = "+852-2623-1118",
                email = "admissions@ust.hk",
                website = "https://www.ust.hk",
                undergraduateTuitionPerSemester = 70000,
                undergraduateTuitionPerYear = 140000,
                graduateTuitionPerSemester = 75000,
                graduateTuitionPerYear = 150000,
                currency = "HKD",
                disciplines = listOf("工程學", "自然科學", "工商管理", "計算機科學與技術", "環境科學與工程", "社會科學", "人文學科")
            ),
            
            createUniversity(
                name = "香港浸會大學",
                nameEn = "Hong Kong Baptist University",
                address = "香港九龍塘浸會路",
                city = "香港",
                district = "九龍城區",
                type = "PUBLIC",
                founded = 1956,
                domesticRanking = 5,
                qsRanking = 281,
                timesHigherEdRanking = 301,
                phone = "+852-3411-7400",
                email = "admissions@hkbu.edu.hk",
                website = "https://www.hkbu.edu.hk",
                undergraduateTuitionPerSemester = 65000,
                undergraduateTuitionPerYear = 130000,
                graduateTuitionPerSemester = 70000,
                graduateTuitionPerYear = 140000,
                currency = "HKD",
                disciplines = listOf("人文學科", "社會科學", "工商管理", "計算機科學與技術", "傳播學", "藝術學", "自然科學")
            ),
            
            createUniversity(
                name = "香港理工大學",
                nameEn = "The Hong Kong Polytechnic University",
                address = "香港沙田大埔道",
                city = "香港",
                district = "油尖旺區",
                type = "PUBLIC",
                founded = 1937,
                domesticRanking = 6,
                qsRanking = 87,
                timesHigherEdRanking = 87,
                phone = "+852-2333-0600",
                email = "admissions@polyu.edu.hk",
                website = "https://www.polyu.edu.hk",
                undergraduateTuitionPerSemester = 65000,
                undergraduateTuitionPerYear = 130000,
                graduateTuitionPerSemester = 70000,
                graduateTuitionPerYear = 140000,
                currency = "HKD",
                disciplines = listOf("工程學", "工商管理", "設計學", "計算機科學與技術", "環境科學與工程", "社會科學", "人文學科")
            ),
            
            createUniversity(
                name = "嶺南大學",
                nameEn = "Lingnan University",
                address = "香港屯門青山公路",
                city = "香港",
                district = "屯門區",
                type = "PUBLIC",
                founded = 1988,
                domesticRanking = 7,
                qsRanking = 641,
                timesHigherEdRanking = 501,
                phone = "+852-2616-8750",
                email = "admissions@ln.edu.hk",
                website = "https://www.ln.edu.hk",
                undergraduateTuitionPerSemester = 65000,
                undergraduateTuitionPerYear = 130000,
                graduateTuitionPerSemester = 70000,
                graduateTuitionPerYear = 140000,
                currency = "HKD",
                disciplines = listOf("人文學科", "社會科學", "工商管理", "計算機科學與技術", "傳播學")
            ),
            
            createUniversity(
                name = "香港教育大學",
                nameEn = "The Education University of Hong Kong",
                address = "香港九龍塘沙福道",
                city = "香港",
                district = "九龍城區",
                type = "PUBLIC",
                founded = 1994,
                domesticRanking = 8,
                qsRanking = 551,
                timesHigherEdRanking = 401,
                phone = "+852-2948-6886",
                email = "admissions@eduhk.hk",
                website = "https://www.eduhk.hk",
                undergraduateTuitionPerSemester = 65000,
                undergraduateTuitionPerYear = 130000,
                graduateTuitionPerSemester = 70000,
                graduateTuitionPerYear = 140000,
                currency = "HKD",
                disciplines = listOf("教育學", "心理學", "人文學科", "社會科學", "語言學")
            ),
            
            // ========================================
            // 澳門大學（6 所）
            // ========================================
            createUniversity(
                name = "澳門大學",
                nameEn = "University of Macau",
                address = "澳門大學大道",
                city = "澳門",
                district = "氹仔",
                type = "PUBLIC",
                founded = 1981,
                domesticRanking = 1,
                qsRanking = 193,
                timesHigherEdRanking = 201,
                phone = "+853-8822-8833",
                email = "admissions@um.edu.mo",
                website = "https://www.um.edu.mo",
                undergraduateTuitionPerSemester = 55000,
                undergraduateTuitionPerYear = 110000,
                graduateTuitionPerSemester = 60000,
                graduateTuitionPerYear = 120000,
                currency = "MOP",
                disciplines = listOf("工商管理", "工程學", "計算機科學與技術", "社會科學", "人文學科", "法學", "教育學", "自然科學")
            ),
            
            createUniversity(
                name = "澳門科技大學",
                nameEn = "Macau University of Science and Technology",
                address = "澳門氹仔偉龍馬路",
                city = "澳門",
                district = "氹仔",
                type = "PRIVATE",
                founded = 2000,
                domesticRanking = 2,
                qsRanking = 251,
                timesHigherEdRanking = 301,
                phone = "+853-2888-1122",
                email = "admissions@must.edu.mo",
                website = "https://www.must.edu.mo",
                undergraduateTuitionPerSemester = 60000,
                undergraduateTuitionPerYear = 120000,
                graduateTuitionPerSemester = 65000,
                graduateTuitionPerYear = 130000,
                currency = "MOP",
                disciplines = listOf("工程學", "計算機科學與技術", "工商管理", "醫學", "藥學", "社會科學", "人文學科")
            ),
            
            createUniversity(
                name = "澳門理工大學",
                nameEn = "Macao Polytechnic University",
                address = "澳門氹仔徐日昇寅公路",
                city = "澳門",
                district = "氹仔",
                type = "PUBLIC",
                founded = 1992,
                domesticRanking = 3,
                qsRanking = 701,
                timesHigherEdRanking = 601,
                phone = "+853-2883-1698",
                email = "admissions@mpu.edu.mo",
                website = "https://www.mpu.edu.mo",
                undergraduateTuitionPerSemester = 55000,
                undergraduateTuitionPerYear = 110000,
                graduateTuitionPerSemester = 60000,
                graduateTuitionPerYear = 120000,
                currency = "MOP",
                disciplines = listOf("工商管理", "旅遊管理", "公共行政", "設計學", "計算機科學與技術", "語言學")
            ),
            
            createUniversity(
                name = "澳門旅遊學院",
                nameEn = "Macao Institute for Tourism Studies",
                address = "澳門氹仔望德聖母灣大馬路",
                city = "澳門",
                district = "氹仔",
                type = "PUBLIC",
                founded = 1995,
                domesticRanking = 4,
                qsRanking = 801,
                timesHigherEdRanking = 801,
                phone = "+853-2856-1252",
                email = "admissions@iftm.edu.mo",
                website = "https://www.iftm.edu.mo",
                undergraduateTuitionPerSemester = 55000,
                undergraduateTuitionPerYear = 110000,
                graduateTuitionPerSemester = 60000,
                graduateTuitionPerYear = 120000,
                currency = "MOP",
                disciplines = listOf("旅遊管理", "酒店管理", "會展管理", "工商管理", "設計學")
            ),
            
            createUniversity(
                name = "澳門城市大學",
                nameEn = "City University of Macau",
                address = "澳門新口岸羅保博士街1-3號",
                city = "澳門",
                district = "新口岸",
                type = "PRIVATE",
                founded = 1981,
                domesticRanking = 5,
                qsRanking = 901,
                timesHigherEdRanking = 801,
                phone = "+853-2878-1698",
                email = "admissions@cityu.mo",
                website = "https://www.cityu.edu.mo",
                undergraduateTuitionPerSemester = 60000,
                undergraduateTuitionPerYear = 120000,
                graduateTuitionPerSemester = 65000,
                graduateTuitionPerYear = 130000,
                currency = "MOP",
                disciplines = listOf("工商管理", "社會科學", "人文學科", "設計學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "澳門鏡湖護理學院",
                nameEn = "Kiang Wu Nursing College of Macau",
                address = "澳門氹仔蓮花路",
                city = "澳門",
                district = "氹仔",
                type = "PRIVATE",
                founded = 1923,
                domesticRanking = 6,
                qsRanking = 1001,
                timesHigherEdRanking = 1001,
                phone = "+853-8295-6200",
                email = "admissions@kwnc.edu.mo",
                website = "https://www.kwnc.edu.mo",
                undergraduateTuitionPerSemester = 55000,
                undergraduateTuitionPerYear = 110000,
                graduateTuitionPerSemester = 60000,
                graduateTuitionPerYear = 120000,
                currency = "MOP",
                disciplines = listOf("護理學", "健康科學", "公共衛生與預防醫學")
            ),
            
            // ========================================
            // 台灣頂尖大學（排名 1-16，16 所）
            // ========================================
            createUniversity(
                name = "國立台灣大學",
                nameEn = "National Taiwan University",
                address = "台北市中正區中山南路21號",
                city = "台北市",
                district = "中正區",
                type = "PUBLIC",
                founded = 1928,
                domesticRanking = 1,
                qsRanking = 69,
                timesHigherEdRanking = 152,
                phone = "+886-2-3366-3366",
                email = "admissions@ntu.edu.tw",
                website = "https://www.ntu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "醫學", "自然科學", "社會科學", "人文學科", "工商管理", "法學", "農業科學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立台灣師範大學",
                nameEn = "National Taiwan Normal University",
                address = "台北市大安區羅斯福路四段1號",
                city = "台北市",
                district = "大安區",
                type = "PUBLIC",
                founded = 1946,
                domesticRanking = 2,
                qsRanking = 334,
                timesHigherEdRanking = 401,
                phone = "+886-2-7749-1111",
                email = "admissions@ntnu.edu.tw",
                website = "https://www.ntnu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("教育學", "心理學", "語言學", "人文學科", "社會科學", "藝術學", "自然科學")
            ),
            
            createUniversity(
                name = "國立政治大學",
                nameEn = "National Chengchi University",
                address = "台北市松山區八德路四段101號",
                city = "台北市",
                district = "松山區",
                type = "PUBLIC",
                founded = 1927,
                domesticRanking = 3,
                qsRanking = 567,
                timesHigherEdRanking = 501,
                phone = "+886-2-2939-3091",
                email = "admissions@nccu.edu.tw",
                website = "https://www.nccu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("社會科學", "人文學科", "工商管理", "法學", "傳播學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立清華大學",
                nameEn = "National Tsing Hua University",
                address = "新竹市東區光復路二段101號",
                city = "新竹市",
                district = "東區",
                type = "PUBLIC",
                founded = 1911,
                domesticRanking = 4,
                qsRanking = 177,
                timesHigherEdRanking = 201,
                phone = "+886-3-571-5131",
                email = "admissions@nthu.edu.tw",
                website = "https://www.nthu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "自然科學", "計算機科學與技術", "工商管理", "人文學科", "社會科學")
            ),
            
            createUniversity(
                name = "國立陽明交通大學",
                nameEn = "National Yang Ming Chiao Tung University",
                address = "新竹市東區大學路1001號",
                city = "新竹市",
                district = "東區",
                type = "PUBLIC",
                founded = 1896,
                domesticRanking = 5,
                qsRanking = 217,
                timesHigherEdRanking = 201,
                phone = "+886-3-571-2121",
                email = "admissions@nctu.edu.tw",
                website = "https://www.nycu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "計算機科學與技術", "自然科學", "工商管理", "社會科學", "人文學科")
            ),
            
            createUniversity(
                name = "國立成功大學",
                nameEn = "National Cheng Kung University",
                address = "台南市東區大學路1號",
                city = "台南市",
                district = "東區",
                type = "PUBLIC",
                founded = 1931,
                domesticRanking = 6,
                qsRanking = 228,
                timesHigherEdRanking = 301,
                phone = "+886-6-275-7575",
                email = "admissions@ncku.edu.tw",
                website = "https://www.ncku.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "醫學", "自然科學", "工商管理", "社會科學", "人文學科", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立中山大學",
                nameEn = "National Sun Yat-sen University",
                address = "高雄市三民區建工路415號",
                city = "高雄市",
                district = "三民區",
                type = "PUBLIC",
                founded = 1980,
                domesticRanking = 7,
                qsRanking = 294,
                timesHigherEdRanking = 401,
                phone = "+886-7-525-2000",
                email = "admissions@nsysu.edu.tw",
                website = "https://www.nsysu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "自然科學", "工商管理", "社會科學", "人文學科", "海洋科學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立中興大學",
                nameEn = "National Chung Hsing University",
                address = "台中市西區台灣大道三段99號",
                city = "台中市",
                district = "西區",
                type = "PUBLIC",
                founded = 1919,
                domesticRanking = 8,
                qsRanking = 641,
                timesHigherEdRanking = 501,
                phone = "+886-4-2284-0206",
                email = "admissions@nchu.edu.tw",
                website = "https://www.nchu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("農業科學", "工程學", "自然科學", "工商管理", "社會科學", "人文學科", "獸醫學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立台灣科技大學",
                nameEn = "National Taiwan University of Science and Technology",
                address = "台北市中山區遼寧街180號",
                city = "台北市",
                district = "中山區",
                type = "PUBLIC",
                founded = 1974,
                domesticRanking = 9,
                qsRanking = 398,
                timesHigherEdRanking = 401,
                phone = "+886-2-2733-3141",
                email = "admissions@ntust.edu.tw",
                website = "https://www.ntust.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "計算機科學與技術", "工商管理", "設計學", "自然科學", "人文學科")
            ),
            
            createUniversity(
                name = "國立台北教育大學",
                nameEn = "National Taipei University of Education",
                address = "台北市大安區基隆路四段43號",
                city = "台北市",
                district = "大安區",
                type = "PUBLIC",
                founded = 1895,
                domesticRanking = 10,
                qsRanking = 701,
                timesHigherEdRanking = 801,
                phone = "+886-2-2732-1104",
                email = "admissions@ntue.edu.tw",
                website = "https://www.ntue.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("教育學", "心理學", "語言學", "人文學科", "社會科學", "藝術學")
            ),
            
            createUniversity(
                name = "國立台北大學",
                nameEn = "National Taipei University",
                address = "新北市板橋區文化路一段313號",
                city = "新北市",
                district = "板橋區",
                type = "PUBLIC",
                founded = 1955,
                domesticRanking = 11,
                qsRanking = 611,
                timesHigherEdRanking = 501,
                phone = "+886-2-8674-1111",
                email = "admissions@ntpu.edu.tw",
                website = "https://www.ntpu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工商管理", "社會科學", "人文學科", "法學", "公共行政", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立台中教育大學",
                nameEn = "National Taichung University of Education",
                address = "台中市北區雙十路一段51號",
                city = "台中市",
                district = "北區",
                type = "PUBLIC",
                founded = 1899,
                domesticRanking = 12,
                qsRanking = 801,
                timesHigherEdRanking = 801,
                phone = "+886-4-2219-5678",
                email = "admissions@ntcu.edu.tw",
                website = "https://www.ntcu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("教育學", "心理學", "語言學", "人文學科", "社會科學", "藝術學")
            ),
            
            createUniversity(
                name = "國立東華大學",
                nameEn = "National Dong Hwa University",
                address = "花蓮市中正路589號",
                city = "花蓮市",
                district = "花蓮市",
                type = "PUBLIC",
                founded = 1994,
                domesticRanking = 13,
                qsRanking = 611,
                timesHigherEdRanking = 601,
                phone = "+886-3-890-3000",
                email = "admissions@ndhu.edu.tw",
                website = "https://www.ndhu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("教育學", "人文學科", "社會科學", "自然科學", "工商管理", "藝術學")
            ),
            
            createUniversity(
                name = "國立台南大學",
                nameEn = "National University of Tainan",
                address = "台南市中西區民族路二段76號",
                city = "台南市",
                district = "中西區",
                type = "PUBLIC",
                founded = 1898,
                domesticRanking = 14,
                qsRanking = 801,
                timesHigherEdRanking = 801,
                phone = "+886-6-213-3111",
                email = "admissions@ntnu.edu.tw",
                website = "https://www.nutn.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("教育學", "心理學", "語言學", "人文學科", "社會科學", "藝術學")
            ),
            
            createUniversity(
                name = "國立宜蘭大學",
                nameEn = "National Ilan University",
                address = "宜蘭縣宜蘭市神農路一段1號",
                city = "宜蘭市",
                district = "宜蘭市",
                type = "PUBLIC",
                founded = 1926,
                domesticRanking = 15,
                qsRanking = 701,
                timesHigherEdRanking = 801,
                phone = "+886-3-935-7400",
                email = "admissions@niu.edu.tw",
                website = "https://www.niu.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("工程學", "自然科學", "工商管理", "人文學科", "社會科學", "計算機科學與技術")
            ),
            
            createUniversity(
                name = "國立台灣海洋大學",
                nameEn = "National Taiwan Ocean University",
                address = "基隆市中正區北寧路2號",
                city = "基隆市",
                district = "中正區",
                type = "PUBLIC",
                founded = 1953,
                domesticRanking = 16,
                qsRanking = 651,
                timesHigherEdRanking = 601,
                phone = "+886-2-2462-2192",
                email = "admissions@ntou.edu.tw",
                website = "https://www.ntou.edu.tw",
                undergraduateTuitionPerSemester = 45000,
                undergraduateTuitionPerYear = 90000,
                graduateTuitionPerSemester = 50000,
                graduateTuitionPerYear = 100000,
                currency = "TWD",
                disciplines = listOf("海洋科學", "工程學", "自然科學", "工商管理", "計算機科學與技術")
            )
        )
        
        android.util.Log.d("ImportBatch6", "開始導入第 6 批大學資料，共 ${universities.size} 所大學")
        
        for ((index, university) in universities.withIndex()) {
            try {
                // 檢查是否已存在
                val existingQuery = firestore.collection("universities")
                    .whereEqualTo("name", university["name"])
                    .get()
                    .await()
                
                if (existingQuery.isEmpty) {
                    firestore.collection("universities")
                        .add(university)
                        .await()
                    successCount++
                    android.util.Log.d("ImportBatch6", "成功導入 (${index + 1}/${universities.size}): ${university["name"]}")
                } else {
                    skipCount++
                    android.util.Log.d("ImportBatch6", "跳過已存在 (${index + 1}/${universities.size}): ${university["name"]}")
                }
                
                // 延遲避免頻繁寫入
                delay(300)
                
            } catch (e: Exception) {
                failCount++
                android.util.Log.e("ImportBatch6", "導入失敗 (${index + 1}/${universities.size}): ${university["name"]}", e)
            }
        }
        
        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000
        
        android.util.Log.d("ImportBatch6", "第 6 批導入完成 - 成功: $successCount, 失敗: $failCount, 跳過: $skipCount, 耗時: ${durationSeconds}秒")
        
        ImportResult(successCount, failCount, skipCount, durationSeconds)
    }
    
    /**
     * 創建大學資料結構
     */
    private fun createUniversity(
        name: String,
        nameEn: String,
        address: String,
        city: String,
        district: String,
        type: String,
        founded: Int,
        domesticRanking: Int,
        qsRanking: Int,
        timesHigherEdRanking: Int,
        phone: String,
        email: String,
        website: String,
        undergraduateTuitionPerSemester: Int,
        undergraduateTuitionPerYear: Int,
        graduateTuitionPerSemester: Int,
        graduateTuitionPerYear: Int,
        currency: String,
        disciplines: List<String>
    ): Map<String, Any?> {
        return hashMapOf(
            "name" to name,
            "nameEn" to nameEn,
            "address" to address,
            "city" to city,
            "district" to district,
            "type" to type,
            "founded" to founded,
            "ranking" to hashMapOf(
                "domestic" to domesticRanking,
                "qs" to qsRanking,
                "timesHigherEd" to timesHigherEdRanking,
                "lastUpdated" to null
            ),
            "contact" to hashMapOf(
                "phone" to phone,
                "email" to email,
                "fax" to null
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to currency,
                    "perSemester" to undergraduateTuitionPerSemester,
                    "perYear" to undergraduateTuitionPerYear
                ),
                "graduate" to hashMapOf(
                    "currency" to currency,
                    "perSemester" to graduateTuitionPerSemester,
                    "perYear" to graduateTuitionPerYear
                )
            ),
            "website" to website,
            "images" to null,
            "statistics" to null,
            "metadata" to hashMapOf(
                "disciplines" to disciplines
            )
        )
    }
}

