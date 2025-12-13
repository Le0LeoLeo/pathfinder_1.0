package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.delay

/**
 * 第11批大學資料導入
 * 包含20所頂尖大學（中國+港台澳）
 * 
 * 包含：
 * 中國大陸（14所）：
 * - 四川大學
 * - 西北工業大學
 * - 中國科學技術大學
 * - 華中科技大學
 * - 同濟大學
 * - 廈門大學
 * - 北京航空航天大學
 * - 天津大學
 * - 北京師範大學
 * - 東南大學
 * - 大連理工大學
 * - 華南理工大學
 * - 電子科技大學
 * - 山東大學
 * 
 * 香港（3所）：
 * - 香港浸會大學
 * - 嶺南大學
 * - 香港教育大學
 * 
 * 台灣（2所）：
 * - 國立交通大學
 * - 國立成功大學
 * 
 * 澳門（1所）：
 * - 澳門科技大學
 */
class ImportBatch11 {
    private val db = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch11"

    suspend fun importBatch11(): Boolean {
        return try {
            Log.d(TAG, "開始導入第11批大學資料...")
            
            val universities = listOf(
                // 中國大陸大學（14所）
                mapOf(
                    "name" to "四川大學",
                    "nameEn" to "Sichuan University",
                    "address" to "四川省成都市一環路南一段24號",
                    "city" to "成都市",
                    "district" to "武侯區",
                    "founded" to 1896,
                    "contact" to mapOf(
                        "email" to "nic@scu.edu.cn",
                        "phone" to "+86-28-85403116",
                        "fax" to "+86-28-85403260"
                    ),
                    "ranking" to mapOf(
                        "domestic" to 11,
                        "qs" to 351,
                        "timesHigherEd" to 401,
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
                        "disciplines" to listOf("數學", "物理學", "化學", "生物學", "材料科學", "計算機科學", "電機工程", "機械工程", "化學工程", "土木工程", "臨床醫學", "基礎醫學", "口腔醫學", "藥學", "護理學", "公共衛生", "中醫學", "中西醫結合", "經濟學", "工商管理", "公共管理", "法學", "文學", "歷史學", "哲學", "新聞傳播", "藝術學", "體育學", "教育學", "心理學", "社會學", "政治學", "馬克思主義理論", "環境科學", "生態學", "地理學", "水利工程", "建築學", "城市規劃", "軟件工程", "網絡安全")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.scu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "西北工業大學",
                    "nameEn" to "Northwestern Polytechnical University",
                    "address" to "陝西省西安市友誼西路127號",
                    "city" to "西安市",
                    "district" to "碑林區",
                    "founded" to 1938,
                    "contact" to mapOf(
                        "email" to "admission@nwpu.edu.cn",
                        "phone" to "+86-29-88460206",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 12,
                        "qs" to 401,
                        "timesHigherEd" to 501,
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
                        "disciplines" to listOf("航空宇航科學與技術", "兵器科學與技術", "材料科學與工程", "機械工程", "計算機科學與技術", "控制科學與工程", "電子科學與技術", "信息與通信工程", "軟件工程", "數學", "物理學", "化學", "力學", "動力工程及工程熱物理", "電氣工程", "船舶與海洋工程", "交通運輸工程", "管理科學與工程", "工商管理", "公共管理", "設計學", "建築學", "土木工程", "環境科學與工程", "生物醫學工程", "儀器科學與技術", "光學工程", "網絡空間安全")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.nwpu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "中國科學技術大學",
                    "nameEn" to "University of Science and Technology of China",
                    "address" to "安徽省合肥市包河區金寨路96號",
                    "city" to "合肥市",
                    "district" to "包河區",
                    "founded" to 1958,
                    "contact" to mapOf(
                        "email" to "zsb@ustc.edu.cn",
                        "phone" to "+86-551-63602553",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 8,
                        "qs" to 137,
                        "timesHigherEd" to 88,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 25000,
                            "perSemester" to 12500,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 27000,
                            "perSemester" to 13500,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("數學", "物理學", "化學", "天文學", "地球物理學", "生物學", "科學技術史", "材料科學與工程", "計算機科學與技術", "核科學與技術", "安全科學與工程", "環境科學與工程", "軟件工程", "網絡空間安全", "電子科學與技術", "信息與通信工程", "光學工程", "儀器科學與技術", "控制科學與工程", "力學", "機械工程", "動力工程及工程熱物理", "電氣工程", "化學工程與技術", "管理科學與工程", "工商管理", "公共管理", "應用經濟學", "統計學", "哲學", "科技哲學", "馬克思主義理論")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.ustc.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "華中科技大學",
                    "nameEn" to "Huazhong University of Science and Technology",
                    "address" to "湖北省武漢市洪山區珞喻路1037號",
                    "city" to "武漢市",
                    "district" to "洪山區",
                    "founded" to 1952,
                    "contact" to mapOf(
                        "email" to "zsb@hust.edu.cn",
                        "phone" to "+86-27-87542228",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 9,
                        "qs" to 406,
                        "timesHigherEd" to 176,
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
                        "disciplines" to listOf("機械工程", "光學工程", "材料科學與工程", "動力工程及工程熱物理", "電氣工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "建築學", "土木工程", "水利工程", "化學工程與技術", "船舶與海洋工程", "環境科學與工程", "生物醫學工程", "軟件工程", "基礎醫學", "臨床醫學", "公共衛生與預防醫學", "中西醫結合", "藥學", "護理學", "管理科學與工程", "工商管理", "公共管理", "數學", "物理學", "化學", "生物學", "統計學", "力學", "新聞傳播學", "社會學", "哲學", "法學", "教育學", "馬克思主義理論")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.hust.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "同濟大學",
                    "nameEn" to "Tongji University",
                    "address" to "上海市楊浦區四平路1239號",
                    "city" to "上海市",
                    "district" to "楊浦區",
                    "founded" to 1907,
                    "contact" to mapOf(
                        "email" to "admission@tongji.edu.cn",
                        "phone" to "+86-21-65982200",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 13,
                        "qs" to 211,
                        "timesHigherEd" to 251,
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
                        "disciplines" to listOf("建築學", "城鄉規劃學", "風景園林學", "土木工程", "測繪科學與技術", "環境科學與工程", "交通運輸工程", "機械工程", "材料科學與工程", "電氣工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "數學", "物理學", "化學", "生物學", "海洋科學", "地質學", "力學", "動力工程", "電子科學與技術", "信息與通信工程", "化學工程與技術", "生物醫學工程", "管理科學與工程", "工商管理", "公共管理", "應用經濟學", "法學", "馬克思主義理論", "外國語言文學", "設計學", "臨床醫學", "基礎醫學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.tongji.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "廈門大學",
                    "nameEn" to "Xiamen University",
                    "address" to "福建省廈門市思明區思明南路422號",
                    "city" to "廈門市",
                    "district" to "思明區",
                    "founded" to 1921,
                    "contact" to mapOf(
                        "email" to "zsb@xmu.edu.cn",
                        "phone" to "+86-592-2188888",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 14,
                        "qs" to 332,
                        "timesHigherEd" to 301,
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
                        "disciplines" to listOf("化學", "生物學", "海洋科學", "數學", "物理學", "統計學", "生態學", "理論經濟學", "應用經濟學", "法學", "政治學", "教育學", "中國語言文學", "外國語言文學", "新聞傳播學", "考古學", "歷史學", "哲學", "工商管理", "公共管理", "管理科學與工程", "圖書情報與檔案管理", "機械工程", "材料科學與工程", "電子科學與技術", "信息與通信工程", "建築學", "化學工程與技術", "環境科學與工程", "生物醫學工程", "軟件工程", "計算機科學與技術", "基礎醫學", "臨床醫學", "公共衛生與預防醫學", "藥學", "護理學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.xmu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "北京航空航天大學",
                    "nameEn" to "Beihang University",
                    "address" to "北京市海淀區學院路37號",
                    "city" to "北京市",
                    "district" to "海淀區",
                    "founded" to 1952,
                    "contact" to mapOf(
                        "email" to "zsbgs@buaa.edu.cn",
                        "phone" to "+86-10-82317114",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 15,
                        "qs" to 383,
                        "timesHigherEd" to 401,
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
                        "disciplines" to listOf("航空宇航科學與技術", "儀器科學與技術", "材料科學與工程", "軟件工程", "管理科學與工程", "計算機科學與技術", "控制科學與工程", "機械工程", "力學", "信息與通信工程", "電子科學與技術", "電氣工程", "交通運輸工程", "生物醫學工程", "數學", "物理學", "化學", "統計學", "動力工程", "土木工程", "環境科學與工程", "化學工程與技術", "網絡空間安全", "公共管理", "應用經濟學", "外國語言文學", "哲學", "馬克思主義理論", "設計學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.buaa.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "天津大學",
                    "nameEn" to "Tianjin University",
                    "address" to "天津市津南區雅觀路135號",
                    "city" to "天津市",
                    "district" to "津南區",
                    "founded" to 1895,
                    "contact" to mapOf(
                        "email" to "zsb@tju.edu.cn",
                        "phone" to "+86-22-27405486",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 16,
                        "qs" to 334,
                        "timesHigherEd" to 351,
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
                        "disciplines" to listOf("化學工程與技術", "管理科學與工程", "光學工程", "儀器科學與技術", "建築學", "水利工程", "機械工程", "材料科學與工程", "動力工程及工程熱物理", "土木工程", "環境科學與工程", "城鄉規劃學", "化學", "數學", "力學", "電氣工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "生物醫學工程", "船舶與海洋工程", "工商管理", "公共管理", "應用經濟學", "教育學", "風景園林學", "設計學", "藝術學理論")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.tju.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "北京師範大學",
                    "nameEn" to "Beijing Normal University",
                    "address" to "北京市海淀區新街口外大街19號",
                    "city" to "北京市",
                    "district" to "海淀區",
                    "founded" to 1902,
                    "contact" to mapOf(
                        "email" to "zsb@bnu.edu.cn",
                        "phone" to "+86-10-58807962",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 17,
                        "qs" to 272,
                        "timesHigherEd" to 251,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 16000,
                            "perSemester" to 8000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 18000,
                            "perSemester" to 9000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("教育學", "心理學", "中國語言文學", "中國史", "數學", "地理學", "系統科學", "生態學", "環境科學與工程", "戲劇與影視學", "語言學", "哲學", "理論經濟學", "應用經濟學", "政治學", "社會學", "馬克思主義理論", "體育學", "外國語言文學", "新聞傳播學", "考古學", "世界史", "物理學", "化學", "生物學", "統計學", "力學", "計算機科學與技術", "環境科學", "公共管理", "圖書情報與檔案管理", "藝術學理論", "音樂與舞蹈學", "美術學", "設計學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.bnu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "東南大學",
                    "nameEn" to "Southeast University",
                    "address" to "江蘇省南京市玄武區四牌樓2號",
                    "city" to "南京市",
                    "district" to "玄武區",
                    "founded" to 1902,
                    "contact" to mapOf(
                        "email" to "zhaoban@seu.edu.cn",
                        "phone" to "+86-25-52090271",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 18,
                        "qs" to 434,
                        "timesHigherEd" to 401,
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
                        "disciplines" to listOf("建築學", "土木工程", "交通運輸工程", "生物醫學工程", "藝術學理論", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "風景園林學", "城鄉規劃學", "機械工程", "材料科學與工程", "動力工程及工程熱物理", "電氣工程", "儀器科學與技術", "軟件工程", "管理科學與工程", "工商管理", "數學", "物理學", "化學", "生物學", "統計學", "力學", "化學工程與技術", "環境科學與工程", "公共衛生與預防醫學", "哲學", "應用經濟學", "法學", "馬克思主義理論", "外國語言文學", "設計學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.seu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "大連理工大學",
                    "nameEn" to "Dalian University of Technology",
                    "address" to "遼寧省大連市甘井子區凌工路2號",
                    "city" to "大連市",
                    "district" to "甘井子區",
                    "founded" to 1949,
                    "contact" to mapOf(
                        "email" to "zhaosheng@dlut.edu.cn",
                        "phone" to "+86-411-84708375",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 19,
                        "qs" to 401,
                        "timesHigherEd" to 501,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 16000,
                            "perSemester" to 8000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 18000,
                            "perSemester" to 9000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("化學工程與技術", "機械工程", "力學", "土木工程", "環境科學與工程", "管理科學與工程", "工商管理", "水利工程", "化學", "儀器科學與技術", "材料科學與工程", "動力工程及工程熱物理", "控制科學與工程", "計算機科學與技術", "建築學", "城鄉規劃學", "軟件工程", "數學", "物理學", "生物學", "統計學", "船舶與海洋工程", "交通運輸工程", "生物醫學工程", "應用經濟學", "外國語言文學", "馬克思主義理論", "哲學", "設計學")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.dlut.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "華南理工大學",
                    "nameEn" to "South China University of Technology",
                    "address" to "廣東省廣州市天河區五山路381號",
                    "city" to "廣州市",
                    "district" to "天河區",
                    "founded" to 1952,
                    "contact" to mapOf(
                        "email" to "admit@scut.edu.cn",
                        "phone" to "+86-20-87110737",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 20,
                        "qs" to 414,
                        "timesHigherEd" to 501,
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
                        "disciplines" to listOf("化學工程與技術", "輕工技術與工程", "食品科學與工程", "建築學", "材料科學與工程", "機械工程", "控制科學與工程", "管理科學與工程", "工商管理", "土木工程", "環境科學與工程", "生物醫學工程", "風景園林學", "城鄉規劃學", "計算機科學與技術", "軟件工程", "電氣工程", "電子科學與技術", "信息與通信工程", "化學", "數學", "物理學", "生物學", "統計學", "力學", "儀器科學與技術", "動力工程", "設計學", "新聞傳播學", "法學", "外國語言文學", "馬克思主義理論")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.scut.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "電子科技大學",
                    "nameEn" to "University of Electronic Science and Technology of China",
                    "address" to "四川省成都市高新區西源大道2006號",
                    "city" to "成都市",
                    "district" to "高新區",
                    "founded" to 1956,
                    "contact" to mapOf(
                        "email" to "zhaoban@uestc.edu.cn",
                        "phone" to "+86-28-61831137",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 21,
                        "qs" to 451,
                        "timesHigherEd" to 501,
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
                        "disciplines" to listOf("電子科學與技術", "信息與通信工程", "計算機科學與技術", "光學工程", "儀器科學與技術", "控制科學與工程", "軟件工程", "網絡空間安全", "生物醫學工程", "機械工程", "材料科學與工程", "電氣工程", "數學", "物理學", "統計學", "管理科學與工程", "工商管理", "公共管理", "應用經濟學", "外國語言文學", "馬克思主義理論", "新聞傳播學", "生物學", "化學", "力學", "環境科學與工程")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.uestc.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "山東大學",
                    "nameEn" to "Shandong University",
                    "address" to "山東省濟南市歷城區山大南路27號",
                    "city" to "濟南市",
                    "district" to "歷城區",
                    "founded" to 1901,
                    "contact" to mapOf(
                        "email" to "sdbkzs@sdu.edu.cn",
                        "phone" to "+86-531-88364787",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 22,
                        "qs" to 443,
                        "timesHigherEd" to 401,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 16000,
                            "perSemester" to 8000,
                            "currency" to "CNY"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 18000,
                            "perSemester" to 9000,
                            "currency" to "CNY"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("數學", "化學", "臨床醫學", "材料科學與工程", "控制科學與工程", "中國語言文學", "哲學", "應用經濟學", "理論經濟學", "法學", "政治學", "馬克思主義理論", "社會學", "考古學", "中國史", "世界史", "物理學", "生物學", "生態學", "統計學", "力學", "機械工程", "動力工程", "電氣工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "軟件工程", "環境科學與工程", "生物醫學工程", "基礎醫學", "口腔醫學", "公共衛生與預防醫學", "藥學", "護理學", "管理科學與工程", "工商管理", "公共管理", "圖書情報與檔案管理", "外國語言文學", "新聞傳播學", "藝術學理論")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.sdu.edu.cn",
                    "images" to null,
                    "statistics" to null
                ),
                
                // 香港大學（3所）
                mapOf(
                    "name" to "香港浸會大學",
                    "nameEn" to "Hong Kong Baptist University",
                    "address" to "香港九龍塘窩打老道224號",
                    "city" to "香港",
                    "district" to "九龍",
                    "founded" to 1956,
                    "contact" to mapOf(
                        "email" to "admission@hkbu.edu.hk",
                        "phone" to "+852 3411 2220",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 6,
                        "qs" to 295,
                        "timesHigherEd" to 351,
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
                        "disciplines" to listOf("傳理學", "新聞學", "電影電視", "公關及廣告", "視覺藝術", "音樂", "創意媒體", "中醫學", "中藥學", "工商管理", "會計學", "應用經濟學", "財務學", "人力資源管理", "市場學", "計算機科學", "數據科學", "人工智能", "數學", "物理", "化學", "生物", "環境科學", "社會工作", "社會學", "心理學", "地理", "歷史", "中國語言文學", "英文", "翻譯", "宗教及哲學", "體育及康樂管理", "教育學", "通識及跨學科研究")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.hkbu.edu.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "嶺南大學",
                    "nameEn" to "Lingnan University",
                    "address" to "香港屯門青山公路8號",
                    "city" to "香港",
                    "district" to "屯門",
                    "founded" to 1967,
                    "contact" to mapOf(
                        "email" to "admission@ln.edu.hk",
                        "phone" to "+852 2616 8750",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 7,
                        "qs" to 641,
                        "timesHigherEd" to 601,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 130000,
                            "perSemester" to 65000,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 140000,
                            "perSemester" to 70000,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("工商管理", "會計", "財務", "人力資源管理", "市場學及國際商業", "風險及保險管理", "經濟學", "中文", "英文", "當代英語語言文學", "翻譯", "歷史", "哲學", "視覺研究", "文化研究", "社會科學", "政治科學", "社會學及社會政策", "心理學", "數據科學", "當代英語及教育研究", "全球通識教育", "工商管理榮譽學士", "社會科學榮譽學士", "文學士")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.ln.edu.hk",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "香港教育大學",
                    "nameEn" to "The Education University of Hong Kong",
                    "address" to "香港大埔露屏路10號",
                    "city" to "香港",
                    "district" to "大埔",
                    "founded" to 1994,
                    "contact" to mapOf(
                        "email" to "admission@eduhk.hk",
                        "phone" to "+852 2948 6886",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 8,
                        "qs" to 251,
                        "timesHigherEd" to 501,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 135000,
                            "perSemester" to 67500,
                            "currency" to "HKD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 145000,
                            "perSemester" to 72500,
                            "currency" to "HKD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("幼兒教育", "小學教育", "中學教育", "語文教育", "英文教育", "中文教育", "數學教育", "常識教育", "科學教育", "體育教育", "視覺藝術教育", "音樂教育", "通識教育", "資訊科技教育", "STEM教育", "特殊教育", "教育心理學", "教育政策與領導", "教育輔導", "全球及環境研究", "創意藝術與文化", "語言學", "心理學", "社會科學", "人文學", "可持續發展教育", "中國歷史教育", "人工智能與教育科技")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.eduhk.hk",
                    "images" to null,
                    "statistics" to null
                ),
                
                // 台灣大學（2所）
                mapOf(
                    "name" to "國立交通大學",
                    "nameEn" to "National Chiao Tung University",
                    "address" to "新竹市大學路1001號",
                    "city" to "新竹市",
                    "district" to "東區",
                    "founded" to 1896,
                    "contact" to mapOf(
                        "email" to "admission@nctu.edu.tw",
                        "phone" to "+886-3-513-1301",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 3,
                        "qs" to 267,
                        "timesHigherEd" to 301,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 60000,
                            "perSemester" to 30000,
                            "currency" to "TWD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 68000,
                            "perSemester" to 34000,
                            "currency" to "TWD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("電機工程", "資訊工程", "電子工程", "光電工程", "電信工程", "材料科學與工程", "機械工程", "土木工程", "環境工程", "應用化學", "應用數學", "物理", "生物科技", "分子醫學與生物工程", "管理科學", "資訊管理與財務金融", "運輸與物流管理", "工業工程與管理", "外國語文學", "人文社會學", "傳播與科技", "音樂", "建築", "智慧科學與智慧系統", "生物資訊及系統生物", "奈米科技")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.nctu.edu.tw",
                    "images" to null,
                    "statistics" to null
                ),
                mapOf(
                    "name" to "國立成功大學",
                    "nameEn" to "National Cheng Kung University",
                    "address" to "台南市大學路1號",
                    "city" to "台南市",
                    "district" to "東區",
                    "founded" to 1931,
                    "contact" to mapOf(
                        "email" to "em50100@mail.ncku.edu.tw",
                        "phone" to "+886-6-275-7575",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 4,
                        "qs" to 234,
                        "timesHigherEd" to 251,
                        "lastUpdated" to null
                    ),
                    "tuition" to mapOf(
                        "undergraduate" to mapOf(
                            "perYear" to 56000,
                            "perSemester" to 28000,
                            "currency" to "TWD"
                        ),
                        "graduate" to mapOf(
                            "perYear" to 64000,
                            "perSemester" to 32000,
                            "currency" to "TWD"
                        )
                    ),
                    "metadata" to mapOf(
                        "disciplines" to listOf("機械工程", "化學工程", "土木工程", "水利及海洋工程", "工程科學", "系統及船舶機電工程", "航空太空工程", "環境工程", "測量及空間資訊", "資源工程", "材料科學及工程", "電機工程", "資訊工程", "建築", "都市計劃", "工業與資訊管理", "交通管理科學", "企業管理", "會計", "統計", "工業設計", "數學", "物理", "化學", "地球科學", "光電科學與工程", "太空與電漿科學", "醫學", "護理", "藥學", "醫學檢驗生物技術", "物理治療", "職能治療", "生命科學", "生物科技與產業科學", "中國文學", "外國語文", "歷史", "台灣文學", "藝術研究所", "考古", "法律", "政治經濟", "心理", "教育")
                    ),
                    "type" to "PUBLIC",
                    "website" to "https://www.ncku.edu.tw",
                    "images" to null,
                    "statistics" to null
                ),
                
                // 澳門大學（1所）
                mapOf(
                    "name" to "澳門科技大學",
                    "nameEn" to "Macau University of Science and Technology",
                    "address" to "澳門氹仔偉龍馬路",
                    "city" to "澳門",
                    "district" to "氹仔",
                    "founded" to 2000,
                    "contact" to mapOf(
                        "email" to "registry@must.edu.mo",
                        "phone" to "+853 8897 2221",
                        "fax" to null
                    ),
                    "ranking" to mapOf(
                        "domestic" to 2,
                        "qs" to 581,
                        "timesHigherEd" to 801,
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
                        "disciplines" to listOf("資訊科技", "計算機科學", "軟件工程", "電子商務", "數據科學", "人工智能", "工商管理", "會計學", "金融學", "國際旅遊管理", "款待服務管理", "博彩管理", "供應鏈管理", "法律", "國際法", "刑事司法", "法律碩士", "中醫學", "中藥學", "中西醫結合", "護理學", "藥學", "食品與營養科學", "健康科學", "傳播學", "新聞學", "公關與廣告", "電影製作", "視覺藝術", "設計", "建築學", "室內設計", "藝術設計", "數學", "應用數學", "物理", "化學", "材料科學", "環境科學與工程", "國際關係", "政治學", "外交學", "葡萄牙語", "英語", "漢語言文學")
                    ),
                    "type" to "PRIVATE",
                    "website" to "https://www.must.edu.mo",
                    "images" to null,
                    "statistics" to null
                )
            )
            
            // 批量導入
            var successCount = 0
            universities.forEachIndexed { index, university ->
                try {
                    db.collection("universities")
                        .add(university)
                        .await()
                    
                    successCount++
                    Log.d(TAG, "成功導入: ${university["name"]} ($successCount/${universities.size})")
                    
                    // 每5個大學暫停一下，避免請求過快
                    if ((index + 1) % 5 == 0) {
                        delay(500)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "導入失敗: ${university["name"]} - ${e.message}", e)
                }
            }
            
            val isSuccess = successCount == universities.size
            if (isSuccess) {
                Log.d(TAG, "第11批導入完成：成功 $successCount/${universities.size} 所大學")
            } else {
                Log.e(TAG, "第11批導入部分失敗：成功 $successCount/${universities.size} 所大學")
            }
            
            isSuccess
        } catch (e: Exception) {
            Log.e(TAG, "第11批導入失敗", e)
            false
        }
    }
}

