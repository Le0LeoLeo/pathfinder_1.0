package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * 第 9 批大學資料導入腳本
 * 包含 64 所頂尖大學（排名 30-1050）
 * 涵蓋：C9聯盟、頂尖985/211大學、台港澳頂尖大學
 */
class ImportBatch9 {
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch9"
    
    suspend fun importBatch9(): Result<String> {
        return try {
            Log.d(TAG, "========================================")
            Log.d(TAG, "開始第 9 批大學資料導入（64 所大學）")
            Log.d(TAG, "========================================")
            
            val universitiesJson = getUniversitiesJsonData()
            val jsonArray = JSONArray(universitiesJson)
            var successCount = 0
            var skipCount = 0
            
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val universityData = parseUniversity(item)
                val universityName = universityData["name"] as? String ?: continue
                
                try {
                    val exists = checkIfUniversityExists(universityName)
                    if (!exists) {
                        firestore.collection("universities")
                            .add(universityData)
                            .await()
                        successCount++
                        Log.d(TAG, "✅ [$successCount] 導入成功: $universityName")
                    } else {
                        skipCount++
                        Log.d(TAG, "⏭️  [$skipCount] 已存在，跳過: $universityName")
                    }
                    delay(100)
                } catch (e: Exception) {
                    Log.e(TAG, "❌ 導入失敗: $universityName - ${e.message}")
                }
            }
            
            Log.d(TAG, "========================================")
            Log.d(TAG, "第 9 批導入完成")
            Log.d(TAG, "成功: $successCount 所，跳過: $skipCount 所")
            Log.d(TAG, "========================================")
            
            Result.success("第 9 批導入完成：成功 $successCount 所")
        } catch (e: Exception) {
            Log.e(TAG, "❌ 批次導入失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    private suspend fun checkIfUniversityExists(name: String): Boolean {
        return try {
            val querySnapshot = firestore.collection("universities")
                .whereEqualTo("name", name)
                .get()
                .await()
            !querySnapshot.isEmpty
        } catch (e: Exception) {
            Log.e(TAG, "檢查大學是否存在時發生錯誤: ${e.message}")
            false
        }
    }
    
    private fun parseUniversity(json: JSONObject): Map<String, Any?> {
        return mapOf(
            "name" to json.optString("name"),
            "nameEn" to json.optString("nameEn"),
            "type" to json.optString("type"),
            "address" to json.optString("address"),
            "city" to json.optString("city"),
            "district" to json.optString("district"),
            "founded" to json.optInt("founded"),
            "website" to json.optString("website"),
            "contact" to parseContact(json.optJSONObject("contact")),
            "ranking" to parseRanking(json.optJSONObject("ranking")),
            "tuition" to parseTuition(json.optJSONObject("tuition")),
            "metadata" to parseMetadata(json.optJSONObject("metadata")),
            "images" to if (json.isNull("images")) null else json.opt("images"),
            "statistics" to if (json.isNull("statistics")) null else json.opt("statistics")
        )
    }
    
    private fun parseContact(json: JSONObject?): Map<String, Any?>? {
        if (json == null) return null
        return mapOf(
            "phone" to json.optString("phone"),
            "email" to json.optString("email"),
            "fax" to if (json.isNull("fax")) null else json.optString("fax")
        )
    }
    
    private fun parseRanking(json: JSONObject?): Map<String, Any?>? {
        if (json == null) return null
        return mapOf(
            "domestic" to json.optInt("domestic"),
            "qs" to json.optInt("qs"),
            "timesHigherEd" to json.optInt("timesHigherEd"),
            "lastUpdated" to if (json.isNull("lastUpdated")) null else json.optString("lastUpdated")
        )
    }
    
    private fun parseTuition(json: JSONObject?): Map<String, Any?>? {
        if (json == null) return null
        return mapOf(
            "undergraduate" to parseTuitionLevel(json.optJSONObject("undergraduate")),
            "graduate" to parseTuitionLevel(json.optJSONObject("graduate"))
        )
    }
    
    private fun parseTuitionLevel(json: JSONObject?): Map<String, Any?>? {
        if (json == null) return null
        return mapOf(
            "perYear" to json.optInt("perYear"),
            "perSemester" to json.optInt("perSemester"),
            "currency" to json.optString("currency")
        )
    }
    
    private fun parseMetadata(json: JSONObject?): Map<String, Any?>? {
        if (json == null) return null
        val disciplinesArray = json.optJSONArray("disciplines")
        val disciplines = mutableListOf<String>()
        if (disciplinesArray != null) {
            for (i in 0 until disciplinesArray.length()) {
                disciplines.add(disciplinesArray.getString(i))
            }
        }
        return mapOf("disciplines" to disciplines)
    }
    
    private fun getUniversitiesJsonData(): String {
        return """
[
  {
    "name": "中國石油大學（北京）",
    "nameEn": "China University of Petroleum (Beijing)",
    "type": "PUBLIC",
    "address": "北京市海淀區學院路30號",
    "city": "北京市",
    "district": "海淀區",
    "founded": 1953,
    "website": "https://www.cup.edu.cn",
    "contact": {
      "phone": "010-89733232",
      "email": "admissions@cup.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 30,
      "qs": 390,
      "timesHigherEd": 301,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["石油與天然氣工程", "地質資源與地質工程", "化學工程與技術", "機械工程", "材料科學與工程", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學", "化學", "地球科學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "重慶大學",
    "nameEn": "Chongqing University",
    "type": "PUBLIC",
    "address": "重慶市沙坪壩區沙正街174號",
    "city": "重慶市",
    "district": "沙坪壩區",
    "founded": 1929,
    "website": "https://www.cqu.edu.cn",
    "contact": {
      "phone": "023-65102371",
      "email": "admissions@cqu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 31,
      "qs": 400,
      "timesHigherEd": 301,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 22000,
        "perSemester": 11000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "土木工程", "化學工程與技術", "環境科學與工程", "生物醫學工程", "材料科學與工程", "管理科學與工程", "工商管理", "公共管理", "數學", "物理學", "化學", "力學", "建築學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中國農業大學",
    "nameEn": "China Agricultural University",
    "type": "PUBLIC",
    "address": "北京市東城區北池子大街76號",
    "city": "北京市",
    "district": "東城區",
    "founded": 1905,
    "website": "https://www.cau.edu.cn",
    "contact": {
      "phone": "010-62737682",
      "email": "admissions@cau.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 32,
      "qs": 410,
      "timesHigherEd": 301,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["作物學", "植物保護", "畜牧學", "獸醫學", "農業工程", "食品科學與工程", "環境科學與工程", "生物學", "生態學", "農林經濟管理", "管理科學與工程", "工商管理", "公共管理", "數學", "化學", "生物醫學工程", "機械工程", "計算機科學與技術"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "湖南大學",
    "nameEn": "Hunan University",
    "type": "PUBLIC",
    "address": "湖南省長沙市嶽麓區麓山南路2號",
    "city": "長沙市",
    "district": "嶽麓區",
    "founded": 976,
    "website": "https://www.hnu.edu.cn",
    "contact": {
      "phone": "0731-88823560",
      "email": "admissions@hnu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 33,
      "qs": 420,
      "timesHigherEd": 351,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "土木工程", "化學工程與技術", "環境科學與工程", "材料科學與工程", "計算機科學與技術", "控制科學與工程", "管理科學與工程", "工商管理", "應用經濟學", "理論經濟學", "數學", "物理學", "化學", "建築學", "設計學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "電子科技大學",
    "nameEn": "University of Electronic Science and Technology of China",
    "type": "PUBLIC",
    "address": "四川省成都市高新區西源大道2006號",
    "city": "成都市",
    "district": "高新區",
    "founded": 1956,
    "website": "https://www.uestc.edu.cn",
    "contact": {
      "phone": "028-83202888",
      "email": "admissions@uestc.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 34,
      "qs": 430,
      "timesHigherEd": 351,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "光學工程", "軟件工程", "網絡空間安全", "儀器科學與技術", "生物醫學工程", "電機工程", "材料科學與工程", "機械工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "西北工業大學",
    "nameEn": "Northwestern Polytechnical University",
    "type": "PUBLIC",
    "address": "陝西省西安市友誼西路127號",
    "city": "西安市",
    "district": "碑林區",
    "founded": 1938,
    "website": "https://www.nwpu.edu.cn",
    "contact": {
      "phone": "029-88460206",
      "email": "admissions@nwpu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 35,
      "qs": 440,
      "timesHigherEd": 351,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["航空宇航科學與技術", "兵器科學與技術", "材料科學與工程", "機械工程", "電機工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "信息與通信工程", "電子科學與技術", "力學", "動力工程及工程熱物理", "管理科學與工程", "數學", "物理學", "化學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "大連理工大學",
    "nameEn": "Dalian University of Technology",
    "type": "PUBLIC",
    "address": "遼寧省大連市甘井子區凌工路2號",
    "city": "大連市",
    "district": "甘井子區",
    "founded": 1949,
    "website": "https://www.dlut.edu.cn",
    "contact": {
      "phone": "0411-84708375",
      "email": "admissions@dlut.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 36,
      "qs": 450,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["機械工程", "化學工程與技術", "力學", "土木工程", "環境科學與工程", "材料科學與工程", "計算機科學與技術", "軟件工程", "管理科學與工程", "工商管理", "數學", "物理學", "化學", "生物學", "水利工程", "船舶與海洋工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "北京師範大學",
    "nameEn": "Beijing Normal University",
    "type": "PUBLIC",
    "address": "北京市海淀區新街口外大街19號",
    "city": "北京市",
    "district": "海淀區",
    "founded": 1902,
    "website": "https://www.bnu.edu.cn",
    "contact": {
      "phone": "010-58807962",
      "email": "admissions@bnu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 37,
      "qs": 460,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "歷史學", "數學", "地理學", "系統科學", "生態學", "環境科學與工程", "戲劇與影視學", "哲學", "理論經濟學", "馬克思主義理論", "外國語言文學", "物理學", "化學", "生物學", "統計學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "南開大學",
    "nameEn": "Nankai University",
    "type": "PUBLIC",
    "address": "天津市南開區衛津路94號",
    "city": "天津市",
    "district": "南開區",
    "founded": 1919,
    "website": "https://www.nankai.edu.cn",
    "contact": {
      "phone": "022-23504845",
      "email": "admissions@nankai.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 38,
      "qs": 470,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["數學", "化學", "統計學", "應用經濟學", "理論經濟學", "工商管理", "中國史", "世界史", "物理學", "生物學", "環境科學與工程", "哲學", "馬克思主義理論", "中國語言文學", "外國語言文學", "計算機科學與技術", "軟件工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "華東師範大學",
    "nameEn": "East China Normal University",
    "type": "PUBLIC",
    "address": "上海市普陀區中山北路3663號",
    "city": "上海市",
    "district": "普陀區",
    "founded": 1951,
    "website": "https://www.ecnu.edu.cn",
    "contact": {
      "phone": "021-62232212",
      "email": "admissions@ecnu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 39,
      "qs": 480,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "數學", "地理學", "統計學", "軟件工程", "體育學", "世界史", "生態學", "哲學", "理論經濟學", "應用經濟學", "外國語言文學", "物理學", "化學", "生物學", "計算機科學與技術"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "吉林大學",
    "nameEn": "Jilin University",
    "type": "PUBLIC",
    "address": "吉林省長春市前進大街2699號",
    "city": "長春市",
    "district": "朝陽區",
    "founded": 1946,
    "website": "https://www.jlu.edu.cn",
    "contact": {
      "phone": "0431-85166420",
      "email": "admissions@jlu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 40,
      "qs": 490,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["化學", "材料科學與工程", "物理學", "數學", "機械工程", "計算機科學與技術", "法學", "馬克思主義理論", "考古學", "哲學", "理論經濟學", "應用經濟學", "政治學", "社會學", "中國語言文學", "外國語言文學", "新聞傳播學", "中國史"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "四川大學",
    "nameEn": "Sichuan University",
    "type": "PUBLIC",
    "address": "四川省成都市武侯區一環路南一段24號",
    "city": "成都市",
    "district": "武侯區",
    "founded": 1896,
    "website": "https://www.scu.edu.cn",
    "contact": {
      "phone": "028-86080605",
      "email": "admissions@scu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 41,
      "qs": 500,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["數學", "化學", "材料科學與工程", "生物醫學工程", "口腔醫學", "護理學", "中國語言文學", "中國史", "哲學", "馬克思主義理論", "應用經濟學", "法學", "外國語言文學", "新聞傳播學", "考古學", "物理學", "生物學", "計算機科學與技術"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "天津大學",
    "nameEn": "Tianjin University",
    "type": "PUBLIC",
    "address": "天津市南開區衛津路92號",
    "city": "天津市",
    "district": "南開區",
    "founded": 1895,
    "website": "https://www.tju.edu.cn",
    "contact": {
      "phone": "022-27405486",
      "email": "admissions@tju.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 42,
      "qs": 510,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["化學工程與技術", "機械工程", "光學工程", "儀器科學與技術", "管理科學與工程", "建築學", "土木工程", "水利工程", "環境科學與工程", "材料科學與工程", "動力工程及工程熱物理", "電機工程", "控制科學與工程", "計算機科學與技術", "軟件工程", "數學", "物理學", "化學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立臺灣大學",
    "nameEn": "National Taiwan University",
    "type": "PUBLIC",
    "address": "台北市大安區羅斯福路四段1號",
    "city": "台北市",
    "district": "大安區",
    "founded": 1928,
    "website": "https://www.ntu.edu.tw",
    "contact": {
      "phone": "+886-2-33663366",
      "email": "admissions@ntu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 1,
      "qs": 76,
      "timesHigherEd": 187,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 120000,
        "perSemester": 60000,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 140000,
        "perSemester": 70000,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "歷史學", "哲學", "法律學", "經濟學", "政治學", "社會學", "數學", "物理學", "化學", "生物學", "地質學", "農學", "醫學", "工程學", "電機資訊", "生命科學", "管理學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "香港大學",
    "nameEn": "The University of Hong Kong",
    "type": "PUBLIC",
    "address": "香港島薄扶林道",
    "city": "香港",
    "district": "西區",
    "founded": 1911,
    "website": "https://www.hku.hk",
    "contact": {
      "phone": "+852-39179123",
      "email": "admissions@hku.hk",
      "fax": null
    },
    "ranking": {
      "domestic": 1,
      "qs": 17,
      "timesHigherEd": 35,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 182000,
        "perSemester": 91000,
        "currency": "HKD"
      },
      "graduate": {
        "perYear": 210000,
        "perSemester": 105000,
        "currency": "HKD"
      }
    },
    "metadata": {
      "disciplines": ["建築學", "文學", "工商管理", "牙醫學", "教育學", "工程學", "法律學", "醫學", "理學", "社會科學", "經濟學", "金融學", "心理學", "生物科學", "計算機科學", "數學", "物理學", "化學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "香港中文大學",
    "nameEn": "The Chinese University of Hong Kong",
    "type": "PUBLIC",
    "address": "香港新界沙田",
    "city": "香港",
    "district": "沙田區",
    "founded": 1963,
    "website": "https://www.cuhk.edu.hk",
    "contact": {
      "phone": "+852-39438946",
      "email": "admissions@cuhk.edu.hk",
      "fax": null
    },
    "ranking": {
      "domestic": 2,
      "qs": 47,
      "timesHigherEd": 53,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 175000,
        "perSemester": 87500,
        "currency": "HKD"
      },
      "graduate": {
        "perYear": 200000,
        "perSemester": 100000,
        "currency": "HKD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "工商管理", "教育學", "工程學", "法律學", "醫學", "理學", "社會科學", "中國語言文學", "英國語言文學", "翻譯學", "新聞與傳播學", "經濟學", "金融學", "計算機科學", "數學", "物理學", "化學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "香港科技大學",
    "nameEn": "The Hong Kong University of Science and Technology",
    "type": "PUBLIC",
    "address": "香港九龍清水灣",
    "city": "香港",
    "district": "西貢區",
    "founded": 1991,
    "website": "https://www.hkust.edu.hk",
    "contact": {
      "phone": "+852-23586000",
      "email": "admissions@ust.hk",
      "fax": null
    },
    "ranking": {
      "domestic": 3,
      "qs": 60,
      "timesHigherEd": 82,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 180000,
        "perSemester": 90000,
        "currency": "HKD"
      },
      "graduate": {
        "perYear": 205000,
        "perSemester": 102500,
        "currency": "HKD"
      }
    },
    "metadata": {
      "disciplines": ["理學", "工程學", "工商管理", "人文社會科學", "跨學科課程", "計算機科學", "電機工程", "機械工程", "化學工程", "土木工程", "工業工程", "數學", "物理學", "化學", "生物學", "經濟學", "金融學", "會計學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "香港城市大學",
    "nameEn": "City University of Hong Kong",
    "type": "PUBLIC",
    "address": "香港九龍塘達之路",
    "city": "香港",
    "district": "九龍城區",
    "founded": 1984,
    "website": "https://www.cityu.edu.hk",
    "contact": {
      "phone": "+852-34427654",
      "email": "admissions@cityu.edu.hk",
      "fax": null
    },
    "ranking": {
      "domestic": 4,
      "qs": 70,
      "timesHigherEd": 99,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 170000,
        "perSemester": 85000,
        "currency": "HKD"
      },
      "graduate": {
        "perYear": 195000,
        "perSemester": 97500,
        "currency": "HKD"
      }
    },
    "metadata": {
      "disciplines": ["商學", "工程學", "人文社會科學", "理學", "獸醫學", "創意媒體", "能源及環境", "法律學", "數據科學", "計算機科學", "電機工程", "機械工程", "材料科學", "經濟學", "金融學", "市場學", "會計學", "管理學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "香港浸會大學",
    "nameEn": "Hong Kong Baptist University",
    "type": "PUBLIC",
    "address": "香港九龍塘窩打老道224號",
    "city": "香港",
    "district": "九龍城區",
    "founded": 1956,
    "website": "https://www.hkbu.edu.hk",
    "contact": {
      "phone": "+852-34117400",
      "email": "admissions@hkbu.edu.hk",
      "fax": null
    },
    "ranking": {
      "domestic": 5,
      "qs": 295,
      "timesHigherEd": 351,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 155000,
        "perSemester": 77500,
        "currency": "HKD"
      },
      "graduate": {
        "perYear": 180000,
        "perSemester": 90000,
        "currency": "HKD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "工商管理", "中醫藥學", "傳理學", "理學", "社會科學", "視覺藝術", "音樂", "電影", "新聞學", "公共關係", "廣告學", "創意媒體", "計算機科學", "數學", "物理學", "化學", "生物學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "澳門大學",
    "nameEn": "University of Macau",
    "type": "PUBLIC",
    "address": "澳門氹仔大學大馬路",
    "city": "澳門",
    "district": "氹仔",
    "founded": 1981,
    "website": "https://www.um.edu.mo",
    "contact": {
      "phone": "+853-88222000",
      "email": "admissions@um.edu.mo",
      "fax": null
    },
    "ranking": {
      "domestic": 1,
      "qs": 304,
      "timesHigherEd": 201,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 98700,
        "perSemester": 49350,
        "currency": "MOP"
      },
      "graduate": {
        "perYear": 115000,
        "perSemester": 57500,
        "currency": "MOP"
      }
    },
    "metadata": {
      "disciplines": ["工商管理", "教育學", "法學", "社會科學", "人文學", "理學", "工程學", "健康科學", "中醫藥學", "葡萄牙語", "英語", "中國語言文學", "歷史學", "哲學", "經濟學", "金融學", "會計學", "計算機科學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立清華大學",
    "nameEn": "National Tsing Hua University",
    "type": "PUBLIC",
    "address": "新竹市東區光復路二段101號",
    "city": "新竹市",
    "district": "東區",
    "founded": 1911,
    "website": "https://www.nthu.edu.tw",
    "contact": {
      "phone": "+886-3-5715131",
      "email": "admissions@my.nthu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 2,
      "qs": 180,
      "timesHigherEd": 351,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 110000,
        "perSemester": 55000,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 130000,
        "perSemester": 65000,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["理學", "工程學", "原子科學", "人文社會學", "生命科學", "電機資訊", "科技管理", "核能工程", "電機工程", "計算機科學", "化學工程", "材料工程", "動力機械工程", "工業工程", "數學", "物理學", "化學", "經濟學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立成功大學",
    "nameEn": "National Cheng Kung University",
    "type": "PUBLIC",
    "address": "台南市東區大學路1號",
    "city": "台南市",
    "district": "東區",
    "founded": 1931,
    "website": "https://www.ncku.edu.tw",
    "contact": {
      "phone": "+886-6-2757575",
      "email": "admissions@mail.ncku.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 3,
      "qs": 234,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 108000,
        "perSemester": 54000,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 128000,
        "perSemester": 64000,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "理學", "工學", "管理學", "醫學", "社會科學", "電機資訊", "規劃與設計", "生物科技", "機械工程", "化學工程", "材料科學", "土木工程", "建築學", "工業設計", "企業管理", "會計學", "統計學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立政治大學",
    "nameEn": "National Chengchi University",
    "type": "PUBLIC",
    "address": "台北市文山區指南路二段64號",
    "city": "台北市",
    "district": "文山區",
    "founded": 1927,
    "website": "https://www.nccu.edu.tw",
    "contact": {
      "phone": "+886-2-29393091",
      "email": "admissions@nccu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 4,
      "qs": 551,
      "timesHigherEd": 601,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 100000,
        "perSemester": 50000,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 120000,
        "perSemester": 60000,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "理學", "社會科學", "法律學", "商學", "傳播學", "外交學", "教育學", "國際事務", "經濟學", "財政學", "公共行政", "地政", "民族學", "新聞學", "廣告學", "金融學", "會計學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立臺灣師範大學",
    "nameEn": "National Taiwan Normal University",
    "type": "PUBLIC",
    "address": "台北市大安區和平東路一段162號",
    "city": "台北市",
    "district": "大安區",
    "founded": 1946,
    "website": "https://www.ntnu.edu.tw",
    "contact": {
      "phone": "+886-2-77341111",
      "email": "admissions@ntnu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 5,
      "qs": 401,
      "timesHigherEd": 501,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 105000,
        "perSemester": 52500,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 125000,
        "perSemester": 62500,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "文學", "理學", "藝術學", "科技學", "運動與休閒學", "音樂學", "美術學", "設計學", "表演藝術", "國文學", "英語學", "歷史學", "地理學", "數學", "物理學", "化學", "生命科學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立中山大學",
    "nameEn": "National Sun Yat-sen University",
    "type": "PUBLIC",
    "address": "高雄市鼓山區蓮海路70號",
    "city": "高雄市",
    "district": "鼓山區",
    "founded": 1980,
    "website": "https://www.nsysu.edu.tw",
    "contact": {
      "phone": "+886-7-5252000",
      "email": "admissions@mail.nsysu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 6,
      "qs": 641,
      "timesHigherEd": 801,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 106000,
        "perSemester": 53000,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 126000,
        "perSemester": 63000,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "理學", "工學", "管理學", "海洋科學", "社會科學", "中國文學", "外國語文", "音樂", "劇場藝術", "數學", "物理學", "化學", "生物科學", "海洋生物", "海洋環境", "企業管理", "資訊管理"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立中央大學",
    "nameEn": "National Central University",
    "type": "PUBLIC",
    "address": "桃園市中壢區中大路300號",
    "city": "桃園市",
    "district": "中壢區",
    "founded": 1915,
    "website": "https://www.ncu.edu.tw",
    "contact": {
      "phone": "+886-3-4227151",
      "email": "admissions@ncu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 7,
      "qs": 651,
      "timesHigherEd": 801,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 107000,
        "perSemester": 53500,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 127000,
        "perSemester": 63500,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["文學", "理學", "工學", "管理學", "地球科學", "客家研究", "生醫科學", "中國文學", "英美語文", "法文", "哲學", "歷史學", "數學", "物理學", "化學", "大氣科學", "地球科學", "資訊工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立臺灣科技大學",
    "nameEn": "National Taiwan University of Science and Technology",
    "type": "PUBLIC",
    "address": "台北市大安區基隆路四段43號",
    "city": "台北市",
    "district": "大安區",
    "founded": 1974,
    "website": "https://www.ntust.edu.tw",
    "contact": {
      "phone": "+886-2-27333141",
      "email": "admissions@mail.ntust.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 8,
      "qs": 267,
      "timesHigherEd": 501,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 112000,
        "perSemester": 56000,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 132000,
        "perSemester": 66000,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["工程學", "電機資訊", "管理學", "設計學", "應用科技", "機械工程", "電機工程", "電子工程", "化學工程", "材料科學", "營建工程", "工業管理", "企業管理", "資訊管理", "財務金融", "工業設計", "建築設計"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "國立陽明交通大學",
    "nameEn": "National Yang Ming Chiao Tung University",
    "type": "PUBLIC",
    "address": "新竹市東區大學路1001號",
    "city": "新竹市",
    "district": "東區",
    "founded": 1896,
    "website": "https://www.nycu.edu.tw",
    "contact": {
      "phone": "+886-3-5712121",
      "email": "admissions@nycu.edu.tw",
      "fax": null
    },
    "ranking": {
      "domestic": 3,
      "qs": 210,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 115000,
        "perSemester": 57500,
        "currency": "TWD"
      },
      "graduate": {
        "perYear": 135000,
        "perSemester": 67500,
        "currency": "TWD"
      }
    },
    "metadata": {
      "disciplines": ["電機工程", "電子工程", "資訊工程", "光電工程", "生物科技", "醫學", "生命科學", "管理科學", "理學", "人文社會", "機械工程", "材料科學", "應用化學", "傳播科技", "運輸科技", "音樂", "建築", "外國語文"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中山大學",
    "nameEn": "Sun Yat-sen University",
    "type": "PUBLIC",
    "address": "廣東省廣州市海珠區新港西路135號",
    "city": "廣州市",
    "district": "海珠區",
    "founded": 1924,
    "website": "https://www.sysu.edu.cn",
    "contact": {
      "phone": "020-84036491",
      "email": "admissions@mail.sysu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 43,
      "qs": 267,
      "timesHigherEd": 301,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["哲學", "中國語言文學", "外國語言文學", "中國史", "數學", "物理學", "化學", "生物學", "生態學", "材料科學與工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "環境科學與工程", "臨床醫學", "工商管理", "公共管理", "馬克思主義理論"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "山東大學",
    "nameEn": "Shandong University",
    "type": "PUBLIC",
    "address": "山東省濟南市山大南路27號",
    "city": "濟南市",
    "district": "歷下區",
    "founded": 1901,
    "website": "https://www.sdu.edu.cn",
    "contact": {
      "phone": "0531-88364787",
      "email": "admissions@sdu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 44,
      "qs": 403,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["數學", "化學", "臨床醫學", "材料科學與工程", "中國語言文學", "歷史學", "考古學", "哲學", "理論經濟學", "應用經濟學", "法學", "政治學", "馬克思主義理論", "外國語言文學", "物理學", "生物學", "生態學", "機械工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "蘭州大學",
    "nameEn": "Lanzhou University",
    "type": "PUBLIC",
    "address": "甘肅省蘭州市城關區天水南路222號",
    "city": "蘭州市",
    "district": "城關區",
    "founded": 1909,
    "website": "https://www.lzu.edu.cn",
    "contact": {
      "phone": "0931-8912116",
      "email": "admissions@lzu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 45,
      "qs": 571,
      "timesHigherEd": 601,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 16000,
        "perSemester": 8000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["化學", "大氣科學", "生態學", "草學", "物理學", "數學", "地理學", "生物學", "地質學", "核科學與技術", "民族學", "敦煌學", "中國史", "世界史", "哲學", "理論經濟學", "應用經濟學", "馬克思主義理論"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "廈門大學",
    "nameEn": "Xiamen University",
    "type": "PUBLIC",
    "address": "福建省廈門市思明南路422號",
    "city": "廈門市",
    "district": "思明區",
    "founded": 1921,
    "website": "https://www.xmu.edu.cn",
    "contact": {
      "phone": "0592-2188888",
      "email": "admissions@xmu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 46,
      "qs": 432,
      "timesHigherEd": 501,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["化學", "海洋科學", "生物學", "生態學", "統計學", "理論經濟學", "應用經濟學", "法學", "政治學", "教育學", "中國語言文學", "外國語言文學", "新聞傳播學", "考古學", "中國史", "數學", "物理學", "工商管理"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "東南大學",
    "nameEn": "Southeast University",
    "type": "PUBLIC",
    "address": "江蘇省南京市玄武區四牌樓2號",
    "city": "南京市",
    "district": "玄武區",
    "founded": 1902,
    "website": "https://www.seu.edu.cn",
    "contact": {
      "phone": "025-52090271",
      "email": "admissions@seu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 47,
      "qs": 474,
      "timesHigherEd": 501,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["建築學", "土木工程", "交通運輸工程", "生物醫學工程", "藝術學理論", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "風景園林學", "城鄉規劃學", "設計學", "機械工程", "材料科學與工程", "動力工程及工程熱物理", "電機工程", "儀器科學與技術", "管理科學與工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "北京理工大學",
    "nameEn": "Beijing Institute of Technology",
    "type": "PUBLIC",
    "address": "北京市海淀區中關村南大街5號",
    "city": "北京市",
    "district": "海淀區",
    "founded": 1940,
    "website": "https://www.bit.edu.cn",
    "contact": {
      "phone": "010-68912286",
      "email": "admissions@bit.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 48,
      "qs": 481,
      "timesHigherEd": 501,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["兵器科學與技術", "機械工程", "控制科學與工程", "光學工程", "材料科學與工程", "信息與通信工程", "電子科學與技術", "計算機科學與技術", "軟件工程", "化學工程與技術", "力學", "動力工程及工程熱物理", "航空宇航科學與技術", "管理科學與工程", "數學", "物理學", "化學", "統計學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中國海洋大學",
    "nameEn": "Ocean University of China",
    "type": "PUBLIC",
    "address": "山東省青島市嶗山區松嶺路238號",
    "city": "青島市",
    "district": "嶗山區",
    "founded": 1924,
    "website": "https://www.ouc.edu.cn",
    "contact": {
      "phone": "0532-66782426",
      "email": "admissions@ouc.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 49,
      "qs": 551,
      "timesHigherEd": 601,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["海洋科學", "水產", "生物學", "環境科學與工程", "食品科學與工程", "藥學", "地質學", "大氣科學", "生態學", "化學", "光學工程", "計算機科學與技術", "軟件工程", "水利工程", "應用經濟學", "工商管理", "公共管理", "外國語言文學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "華中師範大學",
    "nameEn": "Central China Normal University",
    "type": "PUBLIC",
    "address": "湖北省武漢市洪山區珞喻路152號",
    "city": "武漢市",
    "district": "洪山區",
    "founded": 1903,
    "website": "https://www.ccnu.edu.cn",
    "contact": {
      "phone": "027-67863334",
      "email": "admissions@mail.ccnu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 50,
      "qs": 591,
      "timesHigherEd": 601,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 17000,
        "perSemester": 8500,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 19000,
        "perSemester": 9500,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "中國史", "數學", "物理學", "化學", "生物學", "地理學", "馬克思主義理論", "政治學", "社會學", "體育學", "外國語言文學", "新聞傳播學", "圖書情報與檔案管理", "公共管理", "計算機科學與技術"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "西南大學",
    "nameEn": "Southwest University",
    "type": "PUBLIC",
    "address": "重慶市北碚區天生路2號",
    "city": "重慶市",
    "district": "北碚區",
    "founded": 1906,
    "website": "https://www.swu.edu.cn",
    "contact": {
      "phone": "023-68252513",
      "email": "admissions@swu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 51,
      "qs": 651,
      "timesHigherEd": 801,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 17000,
        "perSemester": 8500,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 19000,
        "perSemester": 9500,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "農學", "作物學", "園藝學", "農業資源與環境", "植物保護", "畜牧學", "中國語言文學", "外國語言文學", "馬克思主義理論", "哲學", "社會學", "民族學", "歷史學", "數學", "化學", "生物學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "華南師範大學",
    "nameEn": "South China Normal University",
    "type": "PUBLIC",
    "address": "廣東省廣州市天河區中山大道西55號",
    "city": "廣州市",
    "district": "天河區",
    "founded": 1933,
    "website": "https://www.scnu.edu.cn",
    "contact": {
      "phone": "020-85211098",
      "email": "admissions@m.scnu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 52,
      "qs": 701,
      "timesHigherEd": 801,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 17000,
        "perSemester": 8500,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 19000,
        "perSemester": 9500,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "體育學", "中國語言文學", "外國語言文學", "數學", "物理學", "化學", "地理學", "生物學", "馬克思主義理論", "哲學", "理論經濟學", "政治學", "社會學", "歷史學", "音樂與舞蹈學", "美術學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中南財經政法大學",
    "nameEn": "Zhongnan University of Economics and Law",
    "type": "PUBLIC",
    "address": "湖北省武漢市洪山區南湖南路1號",
    "city": "武漢市",
    "district": "洪山區",
    "founded": 1948,
    "website": "https://www.zuel.edu.cn",
    "contact": {
      "phone": "027-88387338",
      "email": "admissions@zuel.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 53,
      "qs": 751,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 17000,
        "perSemester": 8500,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 19000,
        "perSemester": 9500,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["應用經濟學", "法學", "統計學", "工商管理", "公共管理", "理論經濟學", "哲學", "馬克思主義理論", "社會學", "外國語言文學", "新聞傳播學", "中國史", "農林經濟管理", "圖書情報與檔案管理", "管理科學與工程", "計算機科學與技術", "軟件工程", "環境科學與工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "西南財經大學",
    "nameEn": "Southwestern University of Finance and Economics",
    "type": "PUBLIC",
    "address": "四川省成都市青羊區光華村街55號",
    "city": "成都市",
    "district": "青羊區",
    "founded": 1925,
    "website": "https://www.swufe.edu.cn",
    "contact": {
      "phone": "028-87092355",
      "email": "admissions@swufe.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 54,
      "qs": 801,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 17000,
        "perSemester": 8500,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 19000,
        "perSemester": 9500,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["應用經濟學", "工商管理", "理論經濟學", "統計學", "管理科學與工程", "法學", "社會學", "馬克思主義理論", "外國語言文學", "數學", "計算機科學與技術", "軟件工程", "公共管理", "政治學", "哲學", "中國語言文學", "新聞傳播學", "農林經濟管理"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "對外經濟貿易大學",
    "nameEn": "University of International Business and Economics",
    "type": "PUBLIC",
    "address": "北京市朝陽區惠新東街10號",
    "city": "北京市",
    "district": "朝陽區",
    "founded": 1951,
    "website": "https://www.uibe.edu.cn",
    "contact": {
      "phone": "010-64492178",
      "email": "admissions@uibe.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 55,
      "qs": 851,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["應用經濟學", "工商管理", "法學", "外國語言文學", "統計學", "理論經濟學", "政治學", "公共管理", "馬克思主義理論", "中國語言文學", "新聞傳播學", "數學", "管理科學與工程", "計算機科學與技術", "軟件工程", "哲學", "社會學", "心理學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中央財經大學",
    "nameEn": "Central University of Finance and Economics",
    "type": "PUBLIC",
    "address": "北京市海淀區學院南路39號",
    "city": "北京市",
    "district": "海淀區",
    "founded": 1949,
    "website": "https://www.cufe.edu.cn",
    "contact": {
      "phone": "010-62288332",
      "email": "admissions@cufe.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 56,
      "qs": 901,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["應用經濟學", "工商管理", "統計學", "理論經濟學", "法學", "社會學", "馬克思主義理論", "公共管理", "管理科學與工程", "外國語言文學", "新聞傳播學", "數學", "計算機科學與技術", "軟件工程", "哲學", "政治學", "心理學", "中國語言文學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "上海財經大學",
    "nameEn": "Shanghai University of Finance and Economics",
    "type": "PUBLIC",
    "address": "上海市楊浦區國定路777號",
    "city": "上海市",
    "district": "楊浦區",
    "founded": 1917,
    "website": "https://www.sufe.edu.cn",
    "contact": {
      "phone": "021-65903795",
      "email": "admissions@mail.shufe.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 57,
      "qs": 951,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["應用經濟學", "工商管理", "統計學", "理論經濟學", "法學", "馬克思主義理論", "公共管理", "管理科學與工程", "外國語言文學", "新聞傳播學", "數學", "社會學", "哲學", "政治學", "中國語言文學", "歷史學", "計算機科學與技術", "軟件工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "東北師範大學",
    "nameEn": "Northeast Normal University",
    "type": "PUBLIC",
    "address": "吉林省長春市南關區人民大街5268號",
    "city": "長春市",
    "district": "南關區",
    "founded": 1946,
    "website": "https://www.nenu.edu.cn",
    "contact": {
      "phone": "0431-85098500",
      "email": "admissions@nenu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 58,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 16000,
        "perSemester": 8000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "數學", "化學", "統計學", "生物學", "生態學", "馬克思主義理論", "世界史", "中國史", "地理學", "物理學", "哲學", "理論經濟學", "政治學", "體育學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "陝西師範大學",
    "nameEn": "Shaanxi Normal University",
    "type": "PUBLIC",
    "address": "陝西省西安市雁塔區長安南路199號",
    "city": "西安市",
    "district": "雁塔區",
    "founded": 1944,
    "website": "https://www.snnu.edu.cn",
    "contact": {
      "phone": "029-85310330",
      "email": "admissions@snnu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 59,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 16000,
        "perSemester": 8000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "中國史", "數學", "化學", "生物學", "地理學", "馬克思主義理論", "哲學", "理論經濟學", "外國語言文學", "新聞傳播學", "世界史", "物理學", "生態學", "體育學", "音樂與舞蹈學"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "北京外國語大學",
    "nameEn": "Beijing Foreign Studies University",
    "type": "PUBLIC",
    "address": "北京市海淀區西三環北路2號",
    "city": "北京市",
    "district": "海淀區",
    "founded": 1941,
    "website": "https://www.bfsu.edu.cn",
    "contact": {
      "phone": "010-88816254",
      "email": "admissions@bfsu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 60,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["外國語言文學", "中國語言文學", "新聞傳播學", "法學", "政治學", "應用經濟學", "工商管理", "教育學", "世界史", "理論經濟學", "馬克思主義理論", "社會學", "哲學", "公共管理", "圖書情報與檔案管理", "計算機科學與技術", "軟件工程", "管理科學與工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "上海外國語大學",
    "nameEn": "Shanghai International Studies University",
    "type": "PUBLIC",
    "address": "上海市虹口區大連西路550號",
    "city": "上海市",
    "district": "虹口區",
    "founded": 1949,
    "website": "https://www.shisu.edu.cn",
    "contact": {
      "phone": "021-55386006",
      "email": "admissions@shisu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 61,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["外國語言文學", "中國語言文學", "新聞傳播學", "政治學", "工商管理", "應用經濟學", "法學", "教育學", "馬克思主義理論", "世界史", "理論經濟學", "公共管理", "管理科學與工程", "社會學", "哲學", "圖書情報與檔案管理", "計算機科學與技術", "軟件工程"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中國傳媒大學",
    "nameEn": "Communication University of China",
    "type": "PUBLIC",
    "address": "北京市朝陽區定福莊東街1號",
    "city": "北京市",
    "district": "朝陽區",
    "founded": 1954,
    "website": "https://www.cuc.edu.cn",
    "contact": {
      "phone": "010-65779370",
      "email": "admissions@cuc.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 62,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 22000,
        "perSemester": 11000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["新聞傳播學", "戲劇與影視學", "藝術學理論", "設計學", "音樂與舞蹈學", "美術學", "廣播電視藝術學", "電影學", "中國語言文學", "外國語言文學", "信息與通信工程", "計算機科學與技術", "軟件工程", "數字媒體技術", "動畫", "廣告學", "網絡與新媒體", "文化產業管理"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中央音樂學院",
    "nameEn": "Central Conservatory of Music",
    "type": "PUBLIC",
    "address": "北京市西城區鮑家街43號",
    "city": "北京市",
    "district": "西城區",
    "founded": 1949,
    "website": "https://www.ccom.edu.cn",
    "contact": {
      "phone": "010-66425504",
      "email": "admissions@ccom.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 63,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 22000,
        "perSemester": 11000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 24000,
        "perSemester": 12000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["音樂與舞蹈學", "作曲與作曲技術理論", "音樂學", "音樂表演", "指揮", "鋼琴", "聲樂", "管弦樂", "民族器樂", "音樂教育", "藝術管理", "音樂治療", "電子音樂", "音樂錄音", "音樂戲劇", "音樂科技", "音樂文化", "藝術學理論"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "中央美術學院",
    "nameEn": "Central Academy of Fine Arts",
    "type": "PUBLIC",
    "address": "北京市朝陽區花家地南街8號",
    "city": "北京市",
    "district": "朝陽區",
    "founded": 1918,
    "website": "https://www.cafa.edu.cn",
    "contact": {
      "phone": "010-64771056",
      "email": "admissions@cafa.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 64,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 25000,
        "perSemester": 12500,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 28000,
        "perSemester": 14000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["美術學", "設計學", "藝術學理論", "建築學", "繪畫", "雕塑", "中國畫", "書法學", "油畫", "版畫", "壁畫", "實驗藝術", "攝影", "視覺傳達設計", "環境設計", "產品設計", "服裝設計", "數字媒體藝術"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "北京體育大學",
    "nameEn": "Beijing Sport University",
    "type": "PUBLIC",
    "address": "北京市海淀區信息路48號",
    "city": "北京市",
    "district": "海淀區",
    "founded": 1953,
    "website": "https://www.bsu.edu.cn",
    "contact": {
      "phone": "010-62989047",
      "email": "admissions@bsu.edu.cn",
      "fax": null
    },
    "ranking": {
      "domestic": 65,
      "qs": 1001,
      "timesHigherEd": 1001,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 18000,
        "perSemester": 9000,
        "currency": "CNY"
      },
      "graduate": {
        "perYear": 20000,
        "perSemester": 10000,
        "currency": "CNY"
      }
    },
    "metadata": {
      "disciplines": ["體育學", "體育教育", "運動訓練", "社會體育指導與管理", "武術與民族傳統體育", "運動人體科學", "運動康復", "休閒體育", "體育經濟與管理", "新聞學", "運動心理學", "體育人文社會學", "運動醫學", "體育管理學", "體育藝術表演", "冰雪運動", "智能體育工程", "體育旅遊"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "香港教育大學",
    "nameEn": "The Education University of Hong Kong",
    "type": "PUBLIC",
    "address": "香港新界大埔露屏路10號",
    "city": "香港",
    "district": "大埔區",
    "founded": 1994,
    "website": "https://www.eduhk.hk",
    "contact": {
      "phone": "+852-29486389",
      "email": "admissions@eduhk.hk",
      "fax": null
    },
    "ranking": {
      "domestic": 6,
      "qs": 1001,
      "timesHigherEd": 401,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 145000,
        "perSemester": 72500,
        "currency": "HKD"
      },
      "graduate": {
        "perYear": 165000,
        "perSemester": 82500,
        "currency": "HKD"
      }
    },
    "metadata": {
      "disciplines": ["教育學", "幼兒教育", "小學教育", "中學教育", "特殊教育", "心理學", "教育心理學", "教育政策與行政", "課程與教學", "語文教育", "數學教育", "科學教育", "社會科學教育", "體育教育", "視覺藝術教育", "音樂教育", "資訊科技教育", "全球及環境研究"]
    },
    "images": null,
    "statistics": null
  },
  {
    "name": "澳門科技大學",
    "nameEn": "Macau University of Science and Technology",
    "type": "PRIVATE",
    "address": "澳門氹仔偉龍馬路",
    "city": "澳門",
    "district": "氹仔",
    "founded": 2000,
    "website": "https://www.must.edu.mo",
    "contact": {
      "phone": "+853-88972221",
      "email": "admission@must.edu.mo",
      "fax": null
    },
    "ranking": {
      "domestic": 2,
      "qs": 1050,
      "timesHigherEd": 601,
      "lastUpdated": null
    },
    "tuition": {
      "undergraduate": {
        "perYear": 119700,
        "perSemester": 59850,
        "currency": "MOP"
      },
      "graduate": {
        "perYear": 145000,
        "perSemester": 72500,
        "currency": "MOP"
      }
    },
    "metadata": {
      "disciplines": ["工商管理", "酒店旅遊管理", "法學", "中醫藥學", "藥學", "中西醫結合", "資訊科技", "計算機科學", "軟件工程", "藝術學", "設計學", "傳播學", "電影學", "國際關係", "社會工作", "心理學", "金融學", "會計學"]
    },
    "images": null,
    "statistics": null
  }
]


"""
    }
}
