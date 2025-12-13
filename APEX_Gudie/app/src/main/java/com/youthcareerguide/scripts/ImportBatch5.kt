package com.youthcareerguide.scripts

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * 導入第 5 批大學資料（台灣大學，共 27 所）
 * 包含：
 * - 台灣大學（排名 17-43）：東海大學、國立台北科技大學、國立高雄科技大學、
 *   國立台北護理健康大學、國立中央大學、逢甲大學、台北醫學大學、國立高雄大學、
 *   淡江大學、陽明大學、世新大學、輔仁大學、國立台灣藝術大學、國立嘉義大學、
 *   國立屏東大學、國立台東大學、高雄醫學大學、銘傳大學、台北市立大學、長庚大學、
 *   中華大學、中原大學、中國醫藥大學、亞洲大學、國立台北商業大學、
 *   國立高雄海洋科技大學、南台科技大學，共 27 所
 * 
 * 執行方式：
 * 1. 在 Android 應用中調用 importBatch5()
 * 2. 或在測試環境中運行
 */
class ImportBatch5 {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch5"
    
    suspend fun importBatch5(): ImportResult {
        val startTime = System.currentTimeMillis()
        var successCount = 0
        var failCount = 0
        var skipCount = 0
        
        try {
            val universities = getUniversitiesData()
            val totalCount = universities.length()
            
            android.util.Log.d(TAG, "開始導入第 5 批大學資料，共 $totalCount 所大學")
            
            for (i in 0 until universities.length()) {
                val university = universities.getJSONObject(i)
                val name = university.getString("name")
                
                try {
                    // 檢查大學是否已存在
                    val existingDoc = firestore.collection("universities")
                        .whereEqualTo("name", name)
                        .get()
                        .await()
                    
                    if (!existingDoc.isEmpty) {
                        android.util.Log.d(TAG, "跳過已存在的大學: $name")
                        skipCount++
                        continue
                    }
                    
                    // 轉換為 Map
                    val universityData = jsonToMap(university)
                    
                    // 寫入 Firestore
                    firestore.collection("universities")
                        .add(universityData)
                        .await()
                    
                    successCount++
                    android.util.Log.d(TAG, "成功導入 ($successCount/$totalCount): $name")
                    
                    // 避免過於頻繁的寫入
                    delay(100)
                    
                } catch (e: Exception) {
                    failCount++
                    android.util.Log.e(TAG, "導入失敗: $name", e)
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e(TAG, "批次導入過程發生錯誤", e)
        }
        
        val endTime = System.currentTimeMillis()
        val duration = (endTime - startTime) / 1000
        
        return ImportResult(successCount, failCount, skipCount, duration)
    }
    
    private fun getUniversitiesData(): JSONArray {
        val jsonString = """
[
  {
    "address": "台中市南區興大路145號",
    "city": "台中市",
    "contact": {
      "email": "admissions@thu.edu.tw",
      "fax": null,
      "phone": "+886-4-2359-0121"
    },
    "district": "南區",
    "founded": 1955,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "社會科學", "人文學科", "自然科學", "計算機科學與技術", "設計學"]
    },
    "name": "東海大學",
    "nameEn": "Tunghai University",
    "ranking": {
      "domestic": 17,
      "lastUpdated": null,
      "qs": 661,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.thu.edu.tw"
  },
  {
    "address": "台北市中山區民權東路三段106號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ntut.edu.tw",
      "fax": null,
      "phone": "+886-2-2771-2171"
    },
    "district": "中山區",
    "founded": 1912,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "計算機科學與技術", "工商管理", "設計學", "自然科學"]
    },
    "name": "國立台北科技大學",
    "nameEn": "National Taipei University of Technology",
    "ranking": {
      "domestic": 18,
      "lastUpdated": null,
      "qs": 510,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ntut.edu.tw"
  },
  {
    "address": "高雄市燕巢區深水路1號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@nkust.edu.tw",
      "fax": null,
      "phone": "+886-7-381-4526"
    },
    "district": "燕巢區",
    "founded": 1997,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "海洋科學", "計算機科學與技術", "社會科學"]
    },
    "name": "國立高雄科技大學",
    "nameEn": "National Kaohsiung University of Science and Technology",
    "ranking": {
      "domestic": 19,
      "lastUpdated": null,
      "qs": 611,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nkust.edu.tw"
  },
  {
    "address": "台北市大安區和平東路一段162號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ntunhs.edu.tw",
      "fax": null,
      "phone": "+886-2-2322-4600"
    },
    "district": "大安區",
    "founded": 1954,
    "images": null,
    "metadata": {
      "disciplines": ["護理學", "醫學", "健康科學", "公共衛生與預防醫學"]
    },
    "name": "國立台北護理健康大學",
    "nameEn": "National Taipei University of Nursing and Health Sciences",
    "ranking": {
      "domestic": 20,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ntunhs.edu.tw"
  },
  {
    "address": "桃園市中壢區中大路300號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@ncu.edu.tw",
      "fax": null,
      "phone": "+886-3-422-7151"
    },
    "district": "中壢區",
    "founded": 1962,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "社會科學", "人文學科"]
    },
    "name": "國立中央大學",
    "nameEn": "National Central University",
    "ranking": {
      "domestic": 21,
      "lastUpdated": null,
      "qs": 474,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ncu.edu.tw"
  },
  {
    "address": "台中市西屯區台灣大道四段1727號",
    "city": "台中市",
    "contact": {
      "email": "admissions@fcu.edu.tw",
      "fax": null,
      "phone": "+886-4-2451-7250"
    },
    "district": "西屯區",
    "founded": 1961,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學", "人文學科"]
    },
    "name": "逢甲大學",
    "nameEn": "Feng Chia University",
    "ranking": {
      "domestic": 22,
      "lastUpdated": null,
      "qs": 651,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.fcu.edu.tw"
  },
  {
    "address": "台北市文山區指南路二段64號",
    "city": "台北市",
    "contact": {
      "email": "admissions@tmu.edu.tw",
      "fax": null,
      "phone": "+886-2-2736-1661"
    },
    "district": "文山區",
    "founded": 1960,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "護理學", "藥學", "公共衛生與預防醫學", "健康科學"]
    },
    "name": "台北醫學大學",
    "nameEn": "Taipei Medical University",
    "ranking": {
      "domestic": 23,
      "lastUpdated": null,
      "qs": 392,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 65000,
        "perYear": 130000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.tmu.edu.tw"
  },
  {
    "address": "高雄市鼓山區蓮海路70號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@nuk.edu.tw",
      "fax": null,
      "phone": "+886-7-591-9000"
    },
    "district": "鼓山區",
    "founded": 2000,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "社會科學", "人文學科", "自然科學"]
    },
    "name": "國立高雄大學",
    "nameEn": "National University of Kaohsiung",
    "ranking": {
      "domestic": 24,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nuk.edu.tw"
  },
  {
    "address": "新北市淡水區英專路151號",
    "city": "新北市",
    "contact": {
      "email": "admissions@tamkang.edu.tw",
      "fax": null,
      "phone": "+886-2-2621-5656"
    },
    "district": "淡水區",
    "founded": 1950,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "社會科學", "人文學科", "計算機科學與技術"]
    },
    "name": "淡江大學",
    "nameEn": "Tamkang University",
    "ranking": {
      "domestic": 25,
      "lastUpdated": null,
      "qs": 611,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.tku.edu.tw"
  },
  {
    "address": "台北市北投區立農街二段155號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ym.edu.tw",
      "fax": null,
      "phone": "+886-2-2826-7000"
    },
    "district": "北投區",
    "founded": 1975,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "護理學", "藥學", "公共衛生與預防醫學", "健康科學"]
    },
    "name": "陽明大學",
    "nameEn": "Yang Ming University",
    "ranking": {
      "domestic": 26,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 65000,
        "perYear": 130000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ym.edu.tw"
  },
  {
    "address": "台北市中山區長春路40號",
    "city": "台北市",
    "contact": {
      "email": "admissions@scu.edu.tw",
      "fax": null,
      "phone": "+886-2-2881-9471"
    },
    "district": "中山區",
    "founded": 1956,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "社會科學", "人文學科", "傳播學", "設計學", "計算機科學與技術"]
    },
    "name": "世新大學",
    "nameEn": "Shih Hsin University",
    "ranking": {
      "domestic": 27,
      "lastUpdated": null,
      "qs": 651,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.shu.edu.tw"
  },
  {
    "address": "新北市新店區安忠路99號",
    "city": "新北市",
    "contact": {
      "email": "admissions@fu.edu.tw",
      "fax": null,
      "phone": "+886-2-2905-2000"
    },
    "district": "新店區",
    "founded": 1961,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "人文學科", "社會科學", "設計學", "工程學", "計算機科學與技術"]
    },
    "name": "輔仁大學",
    "nameEn": "Fu Jen Catholic University",
    "ranking": {
      "domestic": 28,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.fju.edu.tw"
  },
  {
    "address": "台北市大安區和平東路二段134號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ntua.edu.tw",
      "fax": null,
      "phone": "+886-2-2365-4362"
    },
    "district": "大安區",
    "founded": 1923,
    "images": null,
    "metadata": {
      "disciplines": ["藝術學", "設計學", "傳播學", "表演藝術", "人文學科"]
    },
    "name": "國立台灣藝術大學",
    "nameEn": "National Taiwan University of Arts",
    "ranking": {
      "domestic": 29,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ntua.edu.tw"
  },
  {
    "address": "嘉義市鹿草鄉山中村600號",
    "city": "嘉義市",
    "contact": {
      "email": "admissions@ncyu.edu.tw",
      "fax": null,
      "phone": "+886-5-271-7000"
    },
    "district": "鹿草鄉",
    "founded": 1919,
    "images": null,
    "metadata": {
      "disciplines": ["農業科學", "工程學", "自然科學", "工商管理", "社會科學", "人文學科"]
    },
    "name": "國立嘉義大學",
    "nameEn": "National Chiayi University",
    "ranking": {
      "domestic": 30,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ncyu.edu.tw"
  },
  {
    "address": "屏東市學府路1號",
    "city": "屏東市",
    "contact": {
      "email": "admissions@nptu.edu.tw",
      "fax": null,
      "phone": "+886-8-766-3800"
    },
    "district": "屏東市",
    "founded": 1940,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "人文學科", "社會科學", "自然科學"]
    },
    "name": "國立屏東大學",
    "nameEn": "National Pingtung University",
    "ranking": {
      "domestic": 31,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nptu.edu.tw"
  },
  {
    "address": "台東市大學路二段369號",
    "city": "台東市",
    "contact": {
      "email": "admissions@nttu.edu.tw",
      "fax": null,
      "phone": "+886-89-318-855"
    },
    "district": "台東市",
    "founded": 1948,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "人文學科", "社會科學", "自然科學", "藝術學"]
    },
    "name": "國立台東大學",
    "nameEn": "National Taitung University",
    "ranking": {
      "domestic": 32,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nttu.edu.tw"
  },
  {
    "address": "高雄市苓雅區和平一路116號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@kmu.edu.tw",
      "fax": null,
      "phone": "+886-7-312-1101"
    },
    "district": "苓雅區",
    "founded": 1954,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "藥學", "護理學", "公共衛生與預防醫學", "健康科學"]
    },
    "name": "高雄醫學大學",
    "nameEn": "Kaohsiung Medical University",
    "ranking": {
      "domestic": 33,
      "lastUpdated": null,
      "qs": 551,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 65000,
        "perYear": 130000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.kmu.edu.tw"
  },
  {
    "address": "新北市中和區工專路111號",
    "city": "新北市",
    "contact": {
      "email": "admissions@ntnu.edu.tw",
      "fax": null,
      "phone": "+886-2-2222-5066"
    },
    "district": "中和區",
    "founded": 1975,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "人文學科"]
    },
    "name": "銘傳大學",
    "nameEn": "Ming Chuan University",
    "ranking": {
      "domestic": 34,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.mcu.edu.tw"
  },
  {
    "address": "台北市松山區三民路56號",
    "city": "台北市",
    "contact": {
      "email": "admissions@utaipei.edu.tw",
      "fax": null,
      "phone": "+886-2-2311-3040"
    },
    "district": "松山區",
    "founded": 1949,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "計算機科學與技術", "社會科學", "人文學科"]
    },
    "name": "台北市立大學",
    "nameEn": "University of Taipei",
    "ranking": {
      "domestic": 35,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.utaipei.edu.tw"
  },
  {
    "address": "桃園市龜山區大同路20號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@cgu.edu.tw",
      "fax": null,
      "phone": "+886-3-211-8800"
    },
    "district": "龜山區",
    "founded": 1964,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "護理學", "藥學", "工程學", "計算機科學與技術", "工商管理"]
    },
    "name": "長庚大學",
    "nameEn": "Chang Gung University",
    "ranking": {
      "domestic": 36,
      "lastUpdated": null,
      "qs": 581,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 65000,
        "perYear": 130000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.cgu.edu.tw"
  },
  {
    "address": "新竹市東區光復路一段101號",
    "city": "新竹市",
    "contact": {
      "email": "admissions@nhu.edu.tw",
      "fax": null,
      "phone": "+886-3-518-6055"
    },
    "district": "東區",
    "founded": 1964,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "工程學", "設計學", "人文學科", "社會科學", "計算機科學與技術"]
    },
    "name": "中華大學",
    "nameEn": "Chung Hua University",
    "ranking": {
      "domestic": 37,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.chu.edu.tw"
  },
  {
    "address": "桃園市中壢區中北路200號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@cyu.edu.tw",
      "fax": null,
      "phone": "+886-3-265-9999"
    },
    "district": "中壢區",
    "founded": 1989,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "計算機科學與技術", "設計學", "社會科學", "人文學科"]
    },
    "name": "中原大學",
    "nameEn": "Chung Yuan Christian University",
    "ranking": {
      "domestic": 38,
      "lastUpdated": null,
      "qs": 651,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.cycu.edu.tw"
  },
  {
    "address": "台中市北屯區經貿路一段100號",
    "city": "台中市",
    "contact": {
      "email": "admissions@csmu.edu.tw",
      "fax": null,
      "phone": "+886-4-2233-6666"
    },
    "district": "北屯區",
    "founded": 2001,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "藥學", "護理學", "健康科學", "公共衛生與預防醫學"]
    },
    "name": "中國醫藥大學",
    "nameEn": "China Medical University, Taiwan",
    "ranking": {
      "domestic": 39,
      "lastUpdated": null,
      "qs": 541,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 65000,
        "perYear": 130000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.cmu.edu.tw"
  },
  {
    "address": "台中市西屯區安和路1號",
    "city": "台中市",
    "contact": {
      "email": "admissions@asia.edu.tw",
      "fax": null,
      "phone": "+886-4-2332-3456"
    },
    "district": "西屯區",
    "founded": 2001,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "計算機科學與技術", "健康科學", "社會科學", "人文學科"]
    },
    "name": "亞洲大學",
    "nameEn": "Asia University, Taiwan",
    "ranking": {
      "domestic": 40,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.asia.edu.tw"
  },
  {
    "address": "台北市松山區敦化北路199號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ntub.edu.tw",
      "fax": null,
      "phone": "+886-2-2322-6177"
    },
    "district": "松山區",
    "founded": 1949,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "傳播學", "社會科學", "人文學科"]
    },
    "name": "國立台北商業大學",
    "nameEn": "National Taipei University of Business",
    "ranking": {
      "domestic": 41,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ntub.edu.tw"
  },
  {
    "address": "高雄市小港區松和路3號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@nkmu.edu.tw",
      "fax": null,
      "phone": "+886-7-781-1151"
    },
    "district": "小港區",
    "founded": 1967,
    "images": null,
    "metadata": {
      "disciplines": ["海洋科學", "工程學", "工商管理", "社會科學", "人文學科"]
    },
    "name": "國立高雄海洋科技大學",
    "nameEn": "National Kaohsiung University of Marine Technology",
    "ranking": {
      "domestic": 42,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nkmu.edu.tw"
  },
  {
    "address": "台南市安平區安平路99號",
    "city": "台南市",
    "contact": {
      "email": "admissions@stust.edu.tw",
      "fax": null,
      "phone": "+886-6-253-3131"
    },
    "district": "安平區",
    "founded": 1969,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "人文學科"]
    },
    "name": "南台科技大學",
    "nameEn": "Southern Taiwan University of Science and Technology",
    "ranking": {
      "domestic": 43,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.stust.edu.tw"
  }
]
        """.trimIndent()
        
        return JSONArray(jsonString)
    }
    
    private fun jsonToMap(jsonObject: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        
        jsonObject.keys().forEach { key ->
            val value = jsonObject.get(key)
            map[key] = when (value) {
                is JSONObject -> jsonObjectToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
        }
        
        return map
    }
    
    private fun jsonObjectToMap(jsonObject: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        
        jsonObject.keys().forEach { key ->
            val value = jsonObject.get(key)
            map[key] = when (value) {
                is JSONObject -> jsonObjectToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
        }
        
        return map
    }
    
    private fun jsonArrayToList(jsonArray: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        
        for (i in 0 until jsonArray.length()) {
            val value = jsonArray.get(i)
            list.add(when (value) {
                is JSONObject -> jsonObjectToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            })
        }
        
        return list
    }
    
    data class ImportResult(
        val successCount: Int,
        val failCount: Int,
        val skipCount: Int,
        val durationSeconds: Long
    )
}

