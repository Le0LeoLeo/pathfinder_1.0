package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.delay

/**
 * 第10批大學資料導入
 * 包含19所頂尖大學（含詳細學科資訊）
 * 
 * 包含：
 * - 清華大學（北京）
 * - 北京大學
 * - 香港大學
 * - 復旦大學
 * - 香港中文大學
 * - 上海交通大學
 * - 浙江大學
 * - 香港科技大學
 * - 香港理工大學
 * - 香港城市大學
 * - 國立臺灣大學
 * - 武漢大學
 * - 南京大學
 * - 澳門大學
 * - 中山大學
 * - 哈爾濱工業大學
 * - 西安交通大學
 * - 國立清華大學
 * - 國立成功大學
 */
class ImportBatch10 {
    private val db = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch10"

    suspend fun importBatch10(): Boolean {
        return try {
            Log.d(TAG, "開始導入第10批大學資料...")
            
            val universities = listOf(
                mapOf(
                    "name" to "清華大學",
                    "nameEn" to "Tsinghua University",
                    "address" to "北京市海淀區清華園1號",
                    "city" to "北京市",
                    "district" to "海淀區",
                    "founded" to 1911,
                    "contact" to mapOf(
                        "email" to "admissions@tsinghua.edu.cn",
                        "phone" to "010-62783001",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 1,
                        "qs" to 20,
                        "timesHigherEd" to 12,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 28000,
                            "perSemester" to 14000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 30000,
                            "perSemester" to 15000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("土木水利工程", "儀器科學與技術", "電機工程", "電子科學與技術", "計算機科學與技術", "測繪科學與技術", "化學工程與技術", "機械工程", "材料科學與工程", "動力工程及工程熱物理", "物理學", "化學", "數學", "力學", "哲學", "經濟學", "法學", "馬克思主義理論", "教育學", "外語文學", "新聞傳播學", "藝術學理論", "歷史學", "管理科學與工程", "公共管理", "工商管理", "農林科學", "臨床醫學", "基礎醫學", "藥學", "中醫學", "生物醫學工程", "環境科學與工程", "生物學", "生態學", "統計學", "軟件工程", "網絡空間安全", "航空宇航科學與技術", "船舶與海洋工程", "核科學與技術", "建築學", "城市規劃", "風景園林學", "設計學", "藝術學", "體育學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.tsinghua.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "北京大學",
                    "nameEn" to "Peking University",
                    "address" to "北京市海淀區頤和園路5號",
                    "city" to "北京市",
                    "district" to "海淀區",
                    "founded" to 1898,
                    "contact" to mapOf(
                        "email" to "admission@pku.edu.cn",
                        "phone" to "010-62751230",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 2,
                        "qs" to 14,
                        "timesHigherEd" to 13,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 26000,
                            "perSemester" to 13000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 28000,
                            "perSemester" to 14000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("哲學", "宗教學", "語言學", "中國語言文學", "外國語言文學", "翻譯", "新聞傳播學", "考古學", "歷史學", "數學", "物理學", "化學", "天文學", "地理學", "大氣科學", "海洋科學", "地球物理學", "地質學", "生物學", "心理學", "統計學", "力學", "機械工程", "精密儀器", "電機工程", "電子科學與技術", "自動化", "計算機科學與技術", "軟件工程", "建築學", "土木工程", "化學工程與技術", "船舶與海洋工程", "航空宇航科學與技術", "兵器科學與技術", "核科學與技術", "材料科學與工程", "動力工程", "電氣工程", "測繪科學與技術", "環境科學與工程", "生物醫學工程", "食品科學與工程", "安全科學與工程", "生物工程", "林學", "景觀建築學", "草業科學", "基礎醫學", "臨床醫學", "口腔醫學", "公共衛生與預防醫學", "中醫學", "中西醫結合", "藥學", "中藥學", "軍事醫學", "護理學", "管理科學與工程", "工商管理", "農林經濟管理", "公共管理", "圖書情報與檔案管理", "經濟學", "財政學", "金融學", "經濟史", "西方經濟學", "世界經濟", "人口資源與環境經濟學", "產業經濟", "國民經濟管理", "勞動經濟學", "區域經濟學", "貿易經濟", "會計學", "企業管理", "旅遊管理", "農業經濟管理", "法學", "政治學", "社會學", "民族學", "馬克思主義理論", "教育學", "體育學", "藝術學理論", "音樂與舞蹈學", "戲劇與影視學", "美術學", "設計學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.pku.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "香港大學",
                    "nameEn" to "The University of Hong Kong",
                    "address" to "香港島薄扶林道薄扶林",
                    "city" to "香港",
                    "district" to "中西區",
                    "founded" to 1911,
                    "contact" to mapOf(
                        "email" to "admissions@hku.hk",
                        "phone" to "+852 2859 2111",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 1,
                        "qs" to 17,
                        "timesHigherEd" to 26,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 160000,
                            "perSemester" to 80000,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 170000,
                            "perSemester" to 85000,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("醫學", "牙醫學", "工程學", "建築學", "經濟及金融", "商業管理", "人文及社會科學", "教育學", "法律", "科學", "數學", "物理", "化學", "生物", "地球科學", "計算機科學", "數據科學", "社會科學", "心理學", "語言學", "歷史", "哲學", "藝術", "音樂", "視覺藝術", "電影及媒體", "新聞及傳媒", "亞洲研究", "中國研究", "國際研究", "環境科學", "可持續發展", "公共衛生", "護理學", "藥劑學", "生物醫學", "神經科學", "免疫學", "流行病學", "社會工作", "地理", "政治及公共行政", "社會政策", "人類學", "社會學", "翻譯及口譯")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.hku.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "復旦大學",
                    "nameEn" to "Fudan University",
                    "address" to "上海市楊浦區邁科路220號",
                    "city" to "上海市",
                    "district" to "楊浦區",
                    "founded" to 1905,
                    "contact" to mapOf(
                        "email" to "admissions@fudan.edu.cn",
                        "phone" to "021-65642222",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 3,
                        "qs" to 34,
                        "timesHigherEd" to 39,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 22000,
                            "perSemester" to 11000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 24000,
                            "perSemester" to 12000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("哲學", "經濟學", "法學", "教育學", "文學", "歷史學", "理學", "工學", "醫學", "管理學", "藝術學", "軍事學", "新聞傳播學", "中國語言文學", "外國語言文學", "數學", "物理學", "化學", "生物科學", "地球科學", "環境科學", "計算機科學", "軟件工程", "機械工程", "電機工程", "電子科學", "材料科學", "化學工程", "生物醫學工程", "臨床醫學", "基礎醫學", "預防醫學", "口腔醫學", "藥學", "中醫學", "護理學", "公共衛生", "工商管理", "會計學", "財務管理", "國際經濟貿易", "馬克思主義理論", "社會學", "心理學", "體育學", "美術學", "音樂學", "戲劇與影視學", "設計學", "新聞學", "廣播電視學", "廣告學", "網絡與新媒體", "國際關係", "外交學", "政治學", "公共管理", "行政管理", "土地資源管理", "城市管理", "圖書情報", "檔案學", "生態學", "海洋科學", "天文學", "統計學", "應用經濟學", "理論經濟學", "金融學", "產業經濟", "財政學", "經濟史", "西方經濟學", "世界經濟", "人口資源環境經濟學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.fudan.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "香港中文大學",
                    "nameEn" to "The Chinese University of Hong Kong",
                    "address" to "香港新界沙田香港中文大學",
                    "city" to "香港",
                    "district" to "沙田區",
                    "founded" to 1963,
                    "contact" to mapOf(
                        "email" to "admissions@cuhk.edu.hk",
                        "phone" to "+852 3943 7000",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 2,
                        "qs" to 36,
                        "timesHigherEd" to 44,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 152000,
                            "perSemester" to 76000,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 160000,
                            "perSemester" to 80000,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("醫學", "牙醫學", "護理學", "藥學", "公共衛生", "生物醫學", "工程學", "電腦科學", "電子工程", "機械工程", "化學工程", "信息工程", "系統工程", "人文學", "中國語言文學", "英文", "翻譯", "哲學", "歷史", "文化研究", "音樂", "藝術", "教育學", "體育教育", "社會科學", "心理學", "社會工作", "政策研究", "新聞與傳播", "全球研究", "經濟學", "金融", "商業管理", "會計", "市場營銷", "量化金融", "法律", "法律與科技", "環境科學", "地球系統科學", "數學", "物理", "化學", "生命科學", "統計學", "數據科學", "地理與資源管理", "建築", "景觀", "城市規劃", "語言學", "人類學", "社會學", "政治與公共行政", "亞洲研究", "中文研究", "日本研究", "韓國研究", "法國研究", "德國研究")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.cuhk.edu.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "上海交通大學",
                    "nameEn" to "Shanghai Jiao Tong University",
                    "address" to "上海市閔行區東川路800號",
                    "city" to "上海市",
                    "district" to "閔行區",
                    "founded" to 1896,
                    "contact" to mapOf(
                        "email" to "admission@sjtu.edu.cn",
                        "phone" to "021-54742636",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 4,
                        "qs" to 51,
                        "timesHigherEd" to 43,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 24000,
                            "perSemester" to 12000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 26000,
                            "perSemester" to 13000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("航海科學", "船舶與海洋工程", "海洋資源與環境", "輪機工程", "港口航道與海岸工程", "水利水電工程", "土木工程", "測繪科學與技術", "儀器科學與技術", "材料科學與工程", "冶金工程", "機械工程", "動力工程及工程熱物理", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "網絡空間安全", "化學工程與技術", "生物醫學工程", "環境科學與工程", "農業工程", "食品科學與工程", "醫學技術", "藥學", "基礎醫學", "臨床醫學", "口腔醫學", "公共衛生與預防醫學", "管理科學與工程", "工商管理", "公共管理", "馬克思主義理論", "中國語言文學", "外國語言文學", "新聞傳播學", "藝術學理論", "數學", "物理學", "化學", "天文學", "地理學", "大氣科學", "海洋科學", "地球物理學", "地質資源與地質工程", "生物學", "系統生物學", "生態學", "統計學", "力學", "哲學", "經濟學", "財政學", "金融學", "國際貿易", "法學", "政治學", "社會學", "民族學", "教育學", "心理學", "體育學", "歷史學", "考古學", "設計學", "戲劇與影視學", "音樂與舞蹈學", "美術學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.sjtu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "浙江大學",
                    "nameEn" to "Zhejiang University",
                    "address" to "浙江省杭州市西湖區餘杭塘路866號",
                    "city" to "杭州市",
                    "district" to "西湖區",
                    "founded" to 1897,
                    "contact" to mapOf(
                        "email" to "admissions@zju.edu.cn",
                        "phone" to "0571-87951718",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 5,
                        "qs" to 42,
                        "timesHigherEd" to 55,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 22000,
                            "perSemester" to 11000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 24000,
                            "perSemester" to 12000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("作物學", "園藝學", "植物保護", "畜牧學", "獸醫學", "林學", "水產", "食品科學與工程", "草業科學", "基礎醫學", "臨床醫學", "口腔醫學", "公共衛生與預防醫學", "中醫學", "藥學", "中藥學", "護理學", "哲學", "理論經濟學", "應用經濟學", "法學", "馬克思主義理論", "社會學", "民族學", "政治學", "教育學", "心理學", "體育學", "中國語言文學", "外國語言文學", "新聞傳播學", "藝術學理論", "歷史學", "考古學", "數學", "物理學", "化學", "天文學", "地理學", "大氣科學", "海洋科學", "地球物理學", "地質資源與地質工程", "生物學", "系統生物學", "生態學", "統計學", "力學", "機械工程", "儀器科學與技術", "材料科學與工程", "冶金工程", "動力工程及工程熱物理", "電氣工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "網絡空間安全", "化學工程與技術", "輕工技術與工程", "生物醫學工程", "環境科學與工程", "農業工程", "安全科學與工程", "醫學技術", "管理科學與工程", "工商管理", "公共管理", "圖書情報與檔案管理", "農林經濟管理")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.zju.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "香港科技大學",
                    "nameEn" to "The Hong Kong University of Science and Technology",
                    "address" to "香港清水灣香港科技大學",
                    "city" to "香港",
                    "district" to "西貢區",
                    "founded" to 1991,
                    "contact" to mapOf(
                        "email" to "ugadmissions@ust.hk",
                        "phone" to "+852 2623 1233",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 3,
                        "qs" to 47,
                        "timesHigherEd" to 62,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 160000,
                            "perSemester" to 80000,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 170000,
                            "perSemester" to 85000,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("工程學", "電腦科學", "電子工程", "化學工程", "土木工程", "機械工程", "環境工程", "數學", "物理", "化學", "生命科學", "環境科學", "地球與環境科學", "定量金融", "經濟學", "商業管理", "會計", "全球商業", "市場營銷", "運營管理", "人文學", "社會科學", "哲學", "心理學", "政治科學", "社會學", "人類學", "環境科學與可持續發展", "全球中國研究", "語言及跨文化溝通", "國際研究", "公共政策", "風險管理與商業智能", "生物科技", "神經科學", "分子醫學", "環境管理與技術", "金融科技", "人工智能", "數據科學", "可持續能源工程", "生物醫學工程", "海洋科學", "空間科學與技術")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.ust.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "香港理工大學",
                    "nameEn" to "The Hong Kong Polytechnic University",
                    "address" to "香港紅磡馬鞍道30號",
                    "city" to "香港",
                    "district" to "九龍城區",
                    "founded" to 1937,
                    "contact" to mapOf(
                        "email" to "ar.intl@polyu.edu.hk",
                        "phone" to "+852 2362 2236",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 4,
                        "qs" to 57,
                        "timesHigherEd" to 87,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 140000,
                            "perSemester" to 70000,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 150000,
                            "perSemester" to 75000,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("工程學", "土木工程", "電子工程", "機械工程", "工業及系統工程", "化學及環境工程", "計算機及信息科學", "建築及城市規劃", "建築學", "城市規劃", "環境及可持續發展", "酒店及旅遊管理", "商業管理", "會計及金融", "市場營銷", "人力資源管理", "物流及供應鏈管理", "設計", "時裝及紡織", "產品設計", "傳播設計", "健康科學", "護理學", "職業治療", "物理治療", "放射治療", "眼科視光", "醫學實驗室科學", "人文學", "中文及雙語研究", "英文", "翻譯及口譯", "社會科學", "應用社會科學", "亞洲研究", "社會政策", "心理學", "新聞及傳播", "媒體及傳播", "法律", "法律及刑法", "建設及房地產", "測量及數量測量", "建築服務工程", "設施管理", "物業發展")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.polyu.edu.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "香港城市大學",
                    "nameEn" to "City University of Hong Kong",
                    "address" to "香港九龍塘窩打老道10號",
                    "city" to "香港",
                    "district" to "九龍城區",
                    "founded" to 1984,
                    "contact" to mapOf(
                        "email" to "admissions@cityu.edu.hk",
                        "phone" to "+852 3442 8730",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 5,
                        "qs" to 62,
                        "timesHigherEd" to 82,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 140000,
                            "perSemester" to 70000,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 150000,
                            "perSemester" to 75000,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("工程學", "電子工程", "機械工程", "材料科學", "建築學", "土木工程", "數據科學", "人工智能", "生物醫學工程", "能源及環境", "商業", "會計", "金融", "市場營銷", "資訊系統", "法律", "獸醫醫學", "創意媒體", "電影電視與數位媒體", "媒體與傳播", "新聞學", "公共關係與廣告", "人文學", "中文", "英文", "語言學", "翻譯", "亞洲及國際研究", "社會科學", "亞洲及政策研究", "公共政策與政治", "社會與行為科學", "心理學", "社會服務管理", "教育及人文", "法語", "德語", "西班牙語", "日本研究", "韓國研究", "科學及工程", "計算機科學", "化學", "物理", "數學", "生物", "環境科學", "海洋科學", "獸醫醫學", "法醫科學", "視覺科學", "健康科學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.cityu.edu.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "國立臺灣大學",
                    "nameEn" to "National Taiwan University",
                    "address" to "臺北市大安區羅斯福路四段1號",
                    "city" to "臺北市",
                    "district" to "大安區",
                    "founded" to 1928,
                    "contact" to mapOf(
                        "email" to "admissions@ntu.edu.tw",
                        "phone" to "02-3366-2007",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 1,
                        "qs" to 68,
                        "timesHigherEd" to 152,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 90000,
                            "perSemester" to 45000,
                            "currency" to "TWD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 100000,
                            "perSemester" to 50000,
                            "currency" to "TWD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("物理治療學系", "職能治療學系", "醫學系", "牙醫學系", "藥學系", "護理學系", "醫學檢驗暨生物技術學系", "物理學系", "數學系", "化學系", "地球科學系", "心理學系", "生命科學系", "資訊工程學系", "電機工程學系", "機械工程學系", "材料科學與工程學系", "航空太空工程學系", "土木工程學系", "生物環境系統工程學系", "化學工程學系", "測量及空間資訊學系", "工商管理學系", "會計學系", "財務金融學系", "國際企業學系", "資訊管理學系", "定量金融碩士學程", "經濟學系", "外國語文學系", "中文系", "歷史學系", "哲學系", "人類學系", "社會學系", "社會工作學系", "新聞學研究所", "圖書資訊學系", "法律學系", "法律學研究所", "政治學系", "公共事務學碩士學程", "教育學系", "教育學研究所", "體育學系", "藝術史研究所", "戲劇學系", "音樂學研究所", "農藝學系", "園藝學系", "昆蟲學系", "森林環境暨資源學系", "動物科學技術學系", "獸醫學系", "生物產業科學系", "海洋生物研究所", "海洋科技與事務研究所", "分子與細胞生物學研究所", "生技醫藥研究所", "應用力學研究所", "水資源管理與工程碩士學程", "農業化學研究所", "微生物學研究所", "植物病理與微生物學系", "國際農學碩士學位學程", "國際碩士學程在農業科技與發展", "國際農業青年領袖學程", "國際獸醫科學與生物技術碩士學程", "國際健康科學與技術學程", "半導體技術與管理學程", "智慧製造跨院系專班", "智慧城市產業人才培育專班", "智慧醫療產業人才培育專班")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.ntu.edu.tw",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "武漢大學",
                    "nameEn" to "Wuhan University",
                    "address" to "湖北省武漢市洪山區珞喻路152號",
                    "city" to "武漢市",
                    "district" to "洪山區",
                    "founded" to 1893,
                    "contact" to mapOf(
                        "email" to "admissions@whu.edu.cn",
                        "phone" to "027-68754044",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 6,
                        "qs" to 194,
                        "timesHigherEd" to 201,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 18000,
                            "perSemester" to 9000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 20000,
                            "perSemester" to 10000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("測繪科學與技術", "物理學", "數學", "化學", "材料科學與工程", "地球物理學", "地質資源與地質工程", "機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "網絡空間安全", "船舶與海洋工程", "航空宇航科學與技術", "儀器科學與技術", "動力工程及工程熱物理", "化學工程與技術", "生物醫學工程", "環境科學與工程", "安全科學與工程", "基礎醫學", "臨床醫學", "口腔醫學", "預防醫學", "中醫學", "藥學", "管理科學與工程", "工商管理", "公共管理", "圖書情報與檔案管理", "哲學", "經濟學", "法學", "馬克思主義理論", "社會學", "民族學", "政治學", "教育學", "心理學", "體育學", "中國語言文學", "外國語言文學", "新聞傳播學", "藝術學理論", "歷史學", "考古學", "天文學", "地理學", "大氣科學", "海洋科學", "生物學", "系統生物學", "生態學", "統計學", "力學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.whu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "南京大學",
                    "nameEn" to "Nanjing University",
                    "address" to "南京市鼓樓區漢口路22號",
                    "city" to "南京市",
                    "district" to "鼓樓區",
                    "founded" to 1902,
                    "contact" to mapOf(
                        "email" to "admissions@nju.edu.cn",
                        "phone" to "025-83593477",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 7,
                        "qs" to 141,
                        "timesHigherEd" to 101,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 20000,
                            "perSemester" to 10000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 22000,
                            "perSemester" to 11000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("天文學", "物理學", "化學", "地球科學", "大氣科學", "海洋科學", "地理學", "生態學", "數學", "計算機科學", "工程科學", "材料科學", "能源科學", "環境科學", "生物科學", "醫學科學", "哲學", "經濟學", "法學", "教育學", "文學", "歷史學", "管理學", "藝術學", "軍事學", "整合創新", "天文與空間科學", "化學化工", "生命科學", "工程與應用科學", "地球科學與工程", "信息科學與工程", "人文與社會科學", "商學與管理", "醫學科學", "藝術學院", "海外教育學院", "繼續教育學院", "哲學系", "經濟系", "國際商務", "財政系", "金融學系", "工商管理", "會計學", "馬克思主義學院", "外國語學院", "新聞與傳播學院", "政府管理學院", "社會學院", "亞洲太平洋研究院", "人文學院", "商學院", "法學院", "社會科學院", "工程管理學院", "環境學院", "建築學院", "化學化工學院", "大地測量與測繪工程", "土木工程", "電氣工程", "能源與環境", "信息科學與工程", "材料科學與工程", "生命科學學院", "醫學院", "數學系", "物理學院", "天文與空間科學學院")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.nju.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "澳門大學",
                    "nameEn" to "University of Macau",
                    "address" to "澳門氹仔澳門大學大馬路",
                    "city" to "澳門",
                    "district" to "氹仔區",
                    "founded" to 1981,
                    "contact" to mapOf(
                        "email" to "admission@um.edu.mo",
                        "phone" to "+853 8822 8833",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 1,
                        "qs" to 245,
                        "timesHigherEd" to 601,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 90000,
                            "perSemester" to 45000,
                            "currency" to "MOP"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 100000,
                            "perSemester" to 50000,
                            "currency" to "MOP"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("工商管理", "會計", "經濟", "金融", "人力資源", "國際整合商業", "國際關係", "公共行政", "社會科學", "心理學", "社會工作", "數據科學", "人工智能", "計算機科學", "電氣與電腦工程", "通訊工程", "土木工程", "環境工程", "機械工程", "電機工程", "生物醫學工程", "化學與生物工程", "材料工程", "電力工程", "中文", "英文", "葡文", "日文", "韓文", "德文", "法文", "西班牙文", "翻譯", "應用語言學", "教育", "教育科技", "體育", "音樂", "視覺藝術", "歷史", "哲學", "文學", "媒體", "電影", "數位媒體", "法律", "全球法律研究", "中葡法律", "國際商業法", "科技法", "醫學", "生物醫學", "中醫", "藥學", "護理", "公共衛生", "酒店管理", "旅遊管理", "會展管理", "文化遺產", "環境科學", "地球科學", "數學", "物理", "化學", "生物", "統計", "應用數學", "應用物理", "應用化學", "應用生物", "網絡安全", "大數據", "創新創業", "可持續發展")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.um.edu.mo",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "中山大學",
                    "nameEn" to "Sun Yat-sen University",
                    "address" to "廣東省廣州市天河區五山路135號",
                    "city" to "廣州市",
                    "district" to "天河區",
                    "founded" to 1924,
                    "contact" to mapOf(
                        "email" to "admissions@sysu.edu.cn",
                        "phone" to "020-84110845",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 8,
                        "qs" to 236,
                        "timesHigherEd" to 251,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 22000,
                            "perSemester" to 11000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 24000,
                            "perSemester" to 12000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("基礎醫學", "臨床醫學", "口腔醫學", "預防醫學", "藥學", "中醫學", "護理學", "公共衛生", "生態學", "光學工程", "材料科學", "數學", "物理學", "化學", "生物學", "地球科學", "計算機科學", "軟件工程", "機械工程", "電機工程", "電子科學", "信息工程", "控制工程", "化學工程", "生物工程", "環境工程", "食品科學", "海洋科學", "醫學光學", "植物保護", "工商管理", "會計學", "財務管理", "人力資源", "國際貿易", "馬克思主義", "哲學", "經濟學", "法學", "教育學", "文學", "歷史學", "外語", "新聞傳播", "藝術學", "軍事學", "管理科學", "公共管理", "圖書情報")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.sysu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "哈爾濱工業大學",
                    "nameEn" to "Harbin Institute of Technology",
                    "address" to "哈爾濱市南崗區西大直街92號",
                    "city" to "哈爾濱市",
                    "district" to "南崗區",
                    "founded" to 1920,
                    "contact" to mapOf(
                        "email" to "admissions@hit.edu.cn",
                        "phone" to "0451-86412114",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 9,
                        "qs" to 236,
                        "timesHigherEd" to 201,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 18000,
                            "perSemester" to 9000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 20000,
                            "perSemester" to 10000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("航天工程", "船舶工程", "海洋工程", "機械工程", "儀器科學", "材料科學", "電機工程", "電子科學", "信息與通信", "控制科學", "計算機科學", "軟件工程", "網絡安全", "化學工程", "生物工程", "環境工程", "能源科學", "核科學", "物理學", "數學", "化學", "力學", "管理科學", "工商管理", "公共管理", "馬克思主義", "外語", "人文社會", "設計學", "藝術學", "體育學", "測繪科學", "土木工程", "航空宇航", "兵器科學", "焊接技術", "電磁與微波", "光電工程", "精密測量", "材料加工", "車輛工程", "熱能工程", "流體機械", "內燃機", "機械電子", "工業工程", "生物醫學工程", "電信工程", "自動化", "計算機應用", "軟體工程", "信息安全", "生物信息學", "環境科學", "資源利用", "安全工程", "給排水", "結構工程", "橋梁工程", "岩土工程", "防災減災", "哲學", "經濟學", "法學", "教育學", "文學", "歷史學", "理學", "工學", "農學", "醫學", "管理學", "藝術學", "軍事學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.hit.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "西安交通大學",
                    "nameEn" to "Xi'an Jiaotong University",
                    "address" to "西安市碑林區咸寧西路28號",
                    "city" to "西安市",
                    "district" to "碑林區",
                    "founded" to 1896,
                    "contact" to mapOf(
                        "email" to "admissions@xju.edu.cn",
                        "phone" to "029-82668364",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 10,
                        "qs" to 291,
                        "timesHigherEd" to 301,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 20000,
                            "perSemester" to 10000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 22000,
                            "perSemester" to 11000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("電氣工程", "電力電子", "能源與動力工程", "核科學與技術", "材料科學", "冶金工程", "機械工程", "儀器科學", "信息工程", "控制科學", "計算機科學", "軟件工程", "生物醫學工程", "化學工程", "環境工程", "食品科學", "醫學", "藥學", "管理科學", "工商管理", "公共管理", "馬克思主義", "哲學", "經濟學", "法學", "教育學", "文學", "歷史學", "外語", "藝術學", "體育學", "數學", "物理學", "化學", "生物學", "地球科學", "心理學", "統計學", "力學", "電機工程", "電子科學", "信息與通信", "自動化", "網絡空間安全", "能源與環境", "生物工程", "醫學技術", "金融工程", "創新創業", "國際教育", "繼續教育")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.xjtu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "國立清華大學",
                    "nameEn" to "National Tsing Hua University",
                    "address" to "新竹市東區光復路二段101號",
                    "city" to "新竹市",
                    "district" to "東區",
                    "founded" to 1911,
                    "contact" to mapOf(
                        "email" to "admissions@nthu.edu.tw",
                        "phone" to "03-571-5131",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 2,
                        "qs" to 177,
                        "timesHigherEd" to 201,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 80000,
                            "perSemester" to 40000,
                            "currency" to "TWD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 90000,
                            "perSemester" to 45000,
                            "currency" to "TWD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("電機工程學系", "電子工程學系", "材料科學工程學系", "機械工程學系", "工程與系統科學系", "核工與工程物理學系", "物理學系", "數學系", "化學系", "生命科學系", "生物科技學系", "統計學研究所", "科技法律研究所", "服務科學研究所", "量子資訊科學中心", "經濟學系", "工業工程與工程管理學系", "管理學院EMBA", "財務金融學系", "會計學系", "企業管理學系", "管理學院DBA", "人文社會學系", "歷史研究所", "語言學研究所", "哲學研究所", "社會學研究所", "教育與學習科學系", "教育研究所", "外國語文學系", "中文系", "藝術研究所", "音樂學研究所", "應用藝術研究所", "傳播與科技學系", "傳播研究所", "新聞研究所", "法律學系", "法律研究所", "政治學系", "政治研究所", "亞洲研究所", "國際事務與外交學院", "公共事務碩士學位學程", "清華學院", "跨領域科學研究所", "系統神經科學研究所", "分子與細胞生物學研究所", "分子醫學與生物科技研究所", "奈米工程與系統科學研究所", "光電工程學系", "光電工程研究所", "量子光電科學與技術中心", "精密儀器工程學系", "精密儀器工程研究所", "航空系統工程學系", "航空工程研究所", "工程系統管理碩士學位學程", "工程系統管理博士學位學程", "半導體研究所", "人工智慧技術與應用碩士學位學程", "智慧製造跨域學程", "人工智慧跨院碩士學位學程", "智慧城市碩士學位學程", "智慧醫療跨域學程", "量子運算與量子資訊碩士學位學程", "量子運算與量子資訊博士學位學程", "量子科學與工程博士學位學程", "不分系學士學位學程", "跨領域專班", "跨領域學程", "跨領域科學院", "科技領導碩士學位學程", "科技領導博士學位學程", "智慧運算學院", "智慧運算學士學位學程", "智慧運算碩士學位學程", "智慧運算博士學位學程", "量子資訊科學碩士學位學程", "量子資訊科學博士學位學程", "量子科學與工程學士學位學程")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.nthu.edu.tw",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "國立成功大學",
                    "nameEn" to "National Cheng Kung University",
                    "address" to "臺南市東區大學路1號",
                    "city" to "臺南市",
                    "district" to "東區",
                    "founded" to 1931,
                    "contact" to mapOf(
                        "email" to "admissions@mail.ncku.edu.tw",
                        "phone" to "06-2757575",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 3,
                        "qs" to 234,
                        "timesHigherEd" to 301,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 80000,
                            "perSemester" to 40000,
                            "currency" to "TWD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 90000,
                            "perSemester" to 45000,
                            "currency" to "TWD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("機械工程學系", "航太工程學系", "材料科學工程學系", "電機工程學系", "電子工程學系", "計算機科學與工程學系", "資訊工程學系", "土木工程學系", "水資源及環境工程學系", "環境工程學系", "化學工程學系", "生醫工程學系", "系統工程與航太科技研究所", "工程科學系", "航空太空工程學系", "測量及空間資訊工程學系", "應用數學系", "統計學研究所", "物理學系", "光電科學與工程學系", "化學系", "地球科學系", "資源工程學系", "生命科學系", "生物科技與產業學系", "生物醫學研究所", "醫學系", "藥學系", "護理學系", "公共衛生學系", "職業治療學系", "物理治療學系", "醫事放射暨影像學系", "牙醫學系", "口腔生物研究所", "中文系", "外國語文學系", "歷史學系", "哲學系", "人類學系", "社會學系", "新聞學系", "傳播學系", "政治學系", "法律學系", "經濟學系", "企業管理學系", "會計學系", "財務金融學系", "國際企業學系", "資訊管理學系", "教育學系", "體育學系", "藝術學系", "音樂學系", "戲劇學系", "建築學系", "都市計劃學系", "工業設計系", "景觀建築學系")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.ncku.edu.tw",
                    "images" to null,
                    "statistics" to null
                )
            )

            var successCount = 0
            var skipCount = 0
            var errorCount = 0

            for (university in universities) {
                try {
                    val name = university["name"] as String
                    
                    // 檢查是否已存在
                    val existingDocs = db.collection("universities")
                        .whereEqualTo("name", name)
                        .get()
                        .await()
                    
                    if (existingDocs.isEmpty) {
                        // 不存在，則新增
                        db.collection("universities")
                            .add(university)
                            .await()
                        
                        successCount++
                        Log.d(TAG, "✅ 成功導入: $name")
                    } else {
                        // 已存在，跳過
                        skipCount++
                        Log.d(TAG, "⏭️ 跳過（已存在）: $name")
                    }
                    
                    // 延遲避免請求過快
                    delay(100)
                    
                } catch (e: Exception) {
                    errorCount++
                    Log.e(TAG, "❌ 導入失敗: ${university["name"]}", e)
                }
            }
            
            val summary = """
                第10批導入完成:
                - 成功: $successCount 所
                - 跳過: $skipCount 所
                - 失敗: $errorCount 所
                - 總計: ${universities.size} 所
            """.trimIndent()
            
            Log.d(TAG, summary)
            true
            
        } catch (e: Exception) {
            Log.e(TAG, "第10批導入過程發生錯誤", e)
            false
        }
    }
}

