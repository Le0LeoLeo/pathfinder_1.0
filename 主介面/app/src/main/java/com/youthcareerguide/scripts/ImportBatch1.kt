package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * 導入第 1 批大學資料（排名 26-43，共 18 所）
 * 
 * 執行方式：
 * 1. 在 Android 應用中調用 importBatch1()
 * 2. 或在測試環境中運行
 */
class ImportBatch1 {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch1"
    
    /**
     * 第 1 批大學資料（JSON 格式）
     */
    private val batch1Data = """
[
  {
    "address": "深圳市南山區學苑大道1068號",
    "city": "深圳市",
    "contact": {
      "email": "admissions@sustech.edu.cn",
      "fax": null,
      "phone": "+86-755-8801-0000"
    },
    "district": "南山區",
    "founded": 2010,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "醫學", "工商管理"]
    },
    "name": "南方科技大學",
    "nameEn": "Southern University of Science and Technology",
    "ranking": {
      "domestic": 26,
      "lastUpdated": null,
      "qs": 284,
      "timesHigherEd": 201
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.sustech.edu.cn"
  },
  {
    "address": "北京市海淀區清華園",
    "city": "北京市",
    "contact": {
      "email": "admissions@ruc.edu.cn",
      "fax": null,
      "phone": "+86-10-6251-1084"
    },
    "district": "海淀區",
    "founded": 1937,
    "images": null,
    "metadata": {
      "disciplines": ["人文學科", "社會科學", "法學", "工商管理", "計算機科學與技術"]
    },
    "name": "中國人民大學",
    "nameEn": "Renmin University of China",
    "ranking": {
      "domestic": 27,
      "lastUpdated": null,
      "qs": 406,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ruc.edu.cn"
  },
  {
    "address": "長春市朝陽區前進大街2699號",
    "city": "長春市",
    "contact": {
      "email": "admissions@jlu.edu.cn",
      "fax": null,
      "phone": "+86-431-8516-6200"
    },
    "district": "朝陽區",
    "founded": 1946,
    "images": null,
    "metadata": {
      "disciplines": ["自然科學", "工程學", "醫學", "人文學科", "社會科學", "計算機科學與技術"]
    },
    "name": "吉林大學",
    "nameEn": "Jilin University",
    "ranking": {
      "domestic": 28,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.jlu.edu.cn"
  },
  {
    "address": "上海市徐匯區梅隴路130號",
    "city": "上海市",
    "contact": {
      "email": "admissions@ecnu.edu.cn",
      "fax": null,
      "phone": "+86-21-6223-3333"
    },
    "district": "徐匯區",
    "founded": 1951,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "人文學科", "社會科學", "自然科學", "心理學", "計算機科學與技術"]
    },
    "name": "華東師範大學",
    "nameEn": "East China Normal University",
    "ranking": {
      "domestic": 29,
      "lastUpdated": null,
      "qs": 321,
      "timesHigherEd": 201
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ecnu.edu.cn"
  },
  {
    "address": "西安市長安區學府中路",
    "city": "西安市",
    "contact": {
      "email": "admissions@nwu.edu.cn",
      "fax": null,
      "phone": "+86-29-8830-8000"
    },
    "district": "長安區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["自然科學", "工程學", "人文學科", "社會科學", "計算機科學與技術"]
    },
    "name": "西北大學",
    "nameEn": "Northwest University",
    "ranking": {
      "domestic": 30,
      "lastUpdated": null,
      "qs": 501,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nwu.edu.cn"
  },
  {
    "address": "長沙市岳麓區岳麓山",
    "city": "長沙市",
    "contact": {
      "email": "admissions@hnu.edu.cn",
      "fax": null,
      "phone": "+86-731-8882-2222"
    },
    "district": "岳麓區",
    "founded": 976,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "人文學科", "社會科學", "計算機科學與技術"]
    },
    "name": "湖南大學",
    "nameEn": "Hunan University",
    "ranking": {
      "domestic": 31,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.hnu.edu.cn"
  },
  {
    "address": "重慶市沙坪壩區沙正街174號",
    "city": "重慶市",
    "contact": {
      "email": "admissions@cqu.edu.cn",
      "fax": null,
      "phone": "+86-23-6510-2333"
    },
    "district": "沙坪壩區",
    "founded": 1929,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "建築學"]
    },
    "name": "重慶大學",
    "nameEn": "Chongqing University",
    "ranking": {
      "domestic": 32,
      "lastUpdated": null,
      "qs": 333,
      "timesHigherEd": 201
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cqu.edu.cn"
  },
  {
    "address": "成都市武侯區一環路南一段24號",
    "city": "成都市",
    "contact": {
      "email": "admissions@scu.edu.cn",
      "fax": null,
      "phone": "+86-28-8540-6422"
    },
    "district": "武侯區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "工程學", "自然科學", "計算機科學與技術", "工商管理", "人文學科"]
    },
    "name": "四川大學",
    "nameEn": "Sichuan University",
    "ranking": {
      "domestic": 33,
      "lastUpdated": null,
      "qs": 304,
      "timesHigherEd": 151
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.scu.edu.cn"
  },
  {
    "address": "大連市甘井子區凌工路2號",
    "city": "大連市",
    "contact": {
      "email": "admissions@dut.edu.cn",
      "fax": null,
      "phone": "+86-411-8470-8333"
    },
    "district": "甘井子區",
    "founded": 1949,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "建築學"]
    },
    "name": "大連理工大學",
    "nameEn": "Dalian University of Technology",
    "ranking": {
      "domestic": 34,
      "lastUpdated": null,
      "qs": 351,
      "timesHigherEd": 201
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.dlut.edu.cn"
  },
  {
    "address": "西安市碑林區友誼西路127號",
    "city": "西安市",
    "contact": {
      "email": "admissions@xidian.edu.cn",
      "fax": null,
      "phone": "+86-29-8189-1234"
    },
    "district": "碑林區",
    "founded": 1931,
    "images": null,
    "metadata": {
      "disciplines": ["電子工程", "計算機科學與技術", "工程學", "自然科學", "工商管理"]
    },
    "name": "西安電子科技大學",
    "nameEn": "Xidian University",
    "ranking": {
      "domestic": 35,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.xidian.edu.cn"
  },
  {
    "address": "廣州市天河區五山路381號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@scau.edu.cn",
      "fax": null,
      "phone": "+86-20-8528-0000"
    },
    "district": "天河區",
    "founded": 1909,
    "images": null,
    "metadata": {
      "disciplines": ["農業科學", "自然科學", "工程學", "工商管理", "社會科學"]
    },
    "name": "華南農業大學",
    "nameEn": "South China Agricultural University",
    "ranking": {
      "domestic": 36,
      "lastUpdated": null,
      "qs": 501,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.scau.edu.cn"
  },
  {
    "address": "上海市松江區人民北路2999號",
    "city": "上海市",
    "contact": {
      "email": "admissions@dhu.edu.cn",
      "fax": null,
      "phone": "+86-21-6779-2111"
    },
    "district": "松江區",
    "founded": 1951,
    "images": null,
    "metadata": {
      "disciplines": ["設計學", "工程學", "工商管理", "自然科學", "計算機科學與技術"]
    },
    "name": "東華大學",
    "nameEn": "Donghua University",
    "ranking": {
      "domestic": 37,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.dhu.edu.cn"
  },
  {
    "address": "福州市倉山區上下店路15號",
    "city": "福州市",
    "contact": {
      "email": "admissions@fzu.edu.cn",
      "fax": null,
      "phone": "+86-591-2286-5000"
    },
    "district": "倉山區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "社會科學"]
    },
    "name": "福州大學",
    "nameEn": "Fuzhou University",
    "ranking": {
      "domestic": 38,
      "lastUpdated": null,
      "qs": 501,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.fzu.edu.cn"
  },
  {
    "address": "蘇州市工業園區仁愛路199號",
    "city": "蘇州市",
    "contact": {
      "email": "admissions@suda.edu.cn",
      "fax": null,
      "phone": "+86-512-6588-0000"
    },
    "district": "工業園區",
    "founded": 1900,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "自然科學", "工程學", "人文學科", "社會科學", "計算機科學與技術"]
    },
    "name": "蘇州大學",
    "nameEn": "Soochow University",
    "ranking": {
      "domestic": 39,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.suda.edu.cn"
  },
  {
    "address": "廣州市天河區華南快速幹線1號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@jnu.edu.cn",
      "fax": null,
      "phone": "+86-20-8522-0111"
    },
    "district": "天河區",
    "founded": 1906,
    "images": null,
    "metadata": {
      "disciplines": ["人文學科", "社會科學", "自然科學", "工程學", "計算機科學與技術", "工商管理"]
    },
    "name": "暨南大學",
    "nameEn": "Jinan University",
    "ranking": {
      "domestic": 40,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.jnu.edu.cn"
  },
  {
    "address": "北京市海淀區上園村3號",
    "city": "北京市",
    "contact": {
      "email": "admissions@cufe.edu.cn",
      "fax": null,
      "phone": "+86-10-6228-8888"
    },
    "district": "海淀區",
    "founded": 1949,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "經濟學", "金融學", "社會科學", "計算機科學與技術"]
    },
    "name": "中央財經大學",
    "nameEn": "Central University of Finance and Economics",
    "ranking": {
      "domestic": 41,
      "lastUpdated": null,
      "qs": 501,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cufe.edu.cn"
  },
  {
    "address": "上海市閔行區劍川路1550號",
    "city": "上海市",
    "contact": {
      "email": "admissions@shu.edu.cn",
      "fax": null,
      "phone": "+86-21-6613-6666"
    },
    "district": "閔行區",
    "founded": 1922,
    "images": null,
    "metadata": {
      "disciplines": ["人文學科", "社會科學", "自然科學", "工程學", "計算機科學與技術"]
    },
    "name": "上海大學",
    "nameEn": "Shanghai University",
    "ranking": {
      "domestic": 42,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shu.edu.cn"
  },
  {
    "address": "北京市海淀區清華園",
    "city": "北京市",
    "contact": {
      "email": "admissions@ucas.ac.cn",
      "fax": null,
      "phone": "+86-10-8267-2999"
    },
    "district": "海淀區",
    "founded": 1978,
    "images": null,
    "metadata": {
      "disciplines": ["自然科學", "工程學", "計算機科學與技術", "醫學", "地球科學"]
    },
    "name": "中國科學院大學",
    "nameEn": "University of Chinese Academy of Sciences",
    "ranking": {
      "domestic": 43,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ucas.ac.cn"
  }
]
    """.trimIndent()
    
    /**
     * 執行導入
     */
    suspend fun importBatch1(): ImportResult {
        Log.d(TAG, "========================================")
        Log.d(TAG, "📥 開始導入第 1 批大學資料")
        Log.d(TAG, "========================================")
        
        val startTime = System.currentTimeMillis()
        
        val jsonArray = JSONArray(batch1Data)
        val totalCount = jsonArray.length()
        
        var successCount = 0
        var failureCount = 0
        var skippedCount = 0
        
        val failedItems = mutableListOf<FailedItem>()
        
        Log.d(TAG, "📊 資料統計: $totalCount 所大學")
        Log.d(TAG, "")
        
        for (i in 0 until totalCount) {
            val jsonObject = jsonArray.getJSONObject(i)
            val name = jsonObject.getString("name")
            val ranking = jsonObject.getJSONObject("ranking").getInt("domestic")
            
            Log.d(TAG, "[${ i + 1}/$totalCount] 處理: $name (排名 #$ranking)")
            
            try {
                // 檢查是否已存在
                val querySnapshot = firestore.collection("universities")
                    .whereEqualTo("name", name)
                    .get()
                    .await()
                
                if (!querySnapshot.isEmpty) {
                    Log.d(TAG, "   ⏭️  已存在，跳過")
                    skippedCount++
                    continue
                }
                
                // 轉換並寫入資料
                val universityData = convertToFirebaseFormat(jsonObject)
                
                firestore.collection("universities")
                    .add(universityData)
                    .await()
                
                Log.d(TAG, "   ✅ 導入成功")
                successCount++
                
                // 延遲 500ms 以保護 Firebase
                delay(500)
                
            } catch (e: Exception) {
                Log.e(TAG, "   ❌ 導入失敗: ${e.message}", e)
                failureCount++
                failedItems.add(FailedItem(name, e.message ?: "未知錯誤"))
            }
            
            Log.d(TAG, "")
        }
        
        val duration = System.currentTimeMillis() - startTime
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "🎉 批次導入完成")
        Log.d(TAG, "========================================")
        Log.d(TAG, "總計: $totalCount 所")
        Log.d(TAG, "成功: $successCount 所")
        Log.d(TAG, "失敗: $failureCount 所")
        Log.d(TAG, "跳過: $skippedCount 所")
        Log.d(TAG, "耗時: ${duration / 1000.0} 秒")
        Log.d(TAG, "========================================")
        
        if (failedItems.isNotEmpty()) {
            Log.w(TAG, "")
            Log.w(TAG, "❌ 失敗項目:")
            failedItems.forEach { item ->
                Log.w(TAG, "   - ${item.name}: ${item.reason}")
            }
        }
        
        return ImportResult(
            totalCount = totalCount,
            successCount = successCount,
            failureCount = failureCount,
            skippedCount = skippedCount,
            duration = duration,
            failedItems = failedItems
        )
    }
    
    /**
     * 轉換為 Firebase 格式
     */
    private fun convertToFirebaseFormat(jsonObject: JSONObject): Map<String, Any?> {
        val data = mutableMapOf<String, Any?>()
        
        // 基本資訊
        data["name"] = jsonObject.getString("name")
        data["englishName"] = jsonObject.optString("nameEn", null)
        data["location"] = jsonObject.optString("city", null)
        data["type"] = when (jsonObject.optString("type", "PUBLIC")) {
            "PUBLIC" -> "國立"
            "PRIVATE" -> "私立"
            else -> "其他"
        }
        data["website"] = jsonObject.optString("website", null)
        
        // 排名資訊
        val rankingJson = jsonObject.optJSONObject("ranking")
        if (rankingJson != null) {
            val ranking = mutableMapOf<String, Any?>()
            ranking["qs"] = rankingJson.optInt("qs", 0).takeIf { it > 0 }
            ranking["the"] = rankingJson.optInt("timesHigherEd", 0).takeIf { it > 0 }
            ranking["taiwan"] = rankingJson.optInt("domestic", 0).takeIf { it > 0 }
            data["ranking"] = ranking
        }
        
        // 簡介（從學科生成）
        val disciplinesJson = jsonObject.optJSONObject("metadata")?.optJSONArray("disciplines")
        if (disciplinesJson != null) {
            val disciplines = mutableListOf<String>()
            for (i in 0 until disciplinesJson.length()) {
                disciplines.add(disciplinesJson.getString(i))
            }
            data["features"] = disciplines
            data["description"] = "${data["name"]}擅長${disciplines.joinToString("、")}等領域"
        }
        
        // 創立年份
        data["establishedYear"] = jsonObject.optInt("founded", 0).takeIf { it > 0 }
        
        // 聯絡資訊
        val contactJson = jsonObject.optJSONObject("contact")
        if (contactJson != null) {
            data["phone"] = contactJson.optString("phone", null)
            data["email"] = contactJson.optString("email", null)
        }
        
        // 地址資訊
        data["address"] = jsonObject.optString("address", null)
        data["district"] = jsonObject.optString("district", null)
        
        // 學費資訊
        val tuitionJson = jsonObject.optJSONObject("tuition")
        if (tuitionJson != null) {
            val undergrad = tuitionJson.optJSONObject("undergraduate")
            if (undergrad != null) {
                data["tuitionPerYear"] = undergrad.optInt("perYear", 0).takeIf { it > 0 }
            }
        }
        
        // 時間戳
        val now = System.currentTimeMillis()
        data["createdAt"] = now
        data["updatedAt"] = now
        
        return data
    }
    
    /**
     * 導入結果
     */
    data class ImportResult(
        val totalCount: Int,
        val successCount: Int,
        val failureCount: Int,
        val skippedCount: Int,
        val duration: Long,
        val failedItems: List<FailedItem>
    )
    
    /**
     * 失敗項目
     */
    data class FailedItem(
        val name: String,
        val reason: String
    )
}

/**
 * 使用範例：
 * 
 * ```kotlin
 * // 在 Activity 或 ViewModel 中
 * lifecycleScope.launch {
 *     val importer = ImportBatch1()
 *     val result = importer.importBatch1()
 *     
 *     // 顯示結果
 *     Toast.makeText(this, "導入完成：成功 ${result.successCount}/${result.totalCount}", Toast.LENGTH_LONG).show()
 * }
 * ```
 */

