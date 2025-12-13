package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * 導入第 3 批大學資料（排名 19-25，共 7 所）
 * 
 * 執行方式：
 * 1. 在 Android 應用中調用 importBatch3()
 * 2. 或在測試環境中運行
 */
class ImportBatch3 {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch3"
    
    /**
     * 第 3 批大學資料（JSON 格式）
     */
    private val batch3Data = """
[
  {
    "address": "北京市海淀區學院路37號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bjtu.edu.cn",
      "fax": null,
      "phone": "+86-10-5168-8312"
    },
    "district": "海淀區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "計算機科學與技術", "工商管理", "交通運輸工程", "自然科學"]
    },
    "name": "北京交通大學",
    "nameEn": "Beijing Jiaotong University",
    "ranking": {
      "domestic": 19,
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
    "website": "https://www.bjtu.edu.cn"
  },
  {
    "address": "北京市海淀區西土城路10號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bupt.edu.cn",
      "fax": null,
      "phone": "+86-10-6228-1999"
    },
    "district": "海淀區",
    "founded": 1955,
    "images": null,
    "metadata": {
      "disciplines": ["計算機科學與技術", "工程學", "通信工程", "工商管理", "自然科學"]
    },
    "name": "北京郵電大學",
    "nameEn": "Beijing University of Posts and Telecommunications",
    "ranking": {
      "domestic": 20,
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
    "website": "https://www.bupt.edu.cn"
  },
  {
    "address": "成都市高新西區西源大道2006號",
    "city": "成都市",
    "contact": {
      "email": "admissions@uestc.edu.cn",
      "fax": null,
      "phone": "+86-28-6183-0000"
    },
    "district": "高新西區",
    "founded": 1956,
    "images": null,
    "metadata": {
      "disciplines": ["電子工程", "計算機科學與技術", "工程學", "自然科學", "工商管理"]
    },
    "name": "電子科技大學",
    "nameEn": "University of Electronic Science and Technology of China",
    "ranking": {
      "domestic": 21,
      "lastUpdated": null,
      "qs": 331,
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
    "website": "https://www.uestc.edu.cn"
  },
  {
    "address": "南京市江寧區龍眠大道100號",
    "city": "南京市",
    "contact": {
      "email": "admissions@seu.edu.cn",
      "fax": null,
      "phone": "+86-25-8379-3016"
    },
    "district": "江寧區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "計算機科學與技術", "自然科學", "建築學", "工商管理"]
    },
    "name": "東南大學",
    "nameEn": "Southeast University",
    "ranking": {
      "domestic": 22,
      "lastUpdated": null,
      "qs": 291,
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
    "website": "https://www.seu.edu.cn"
  },
  {
    "address": "合肥市蜀山區丹霞路485號",
    "city": "合肥市",
    "contact": {
      "email": "admissions@ustc.edu.cn",
      "fax": null,
      "phone": "+86-551-6360-2553"
    },
    "district": "蜀山區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["自然科學", "工程學", "計算機科學與技術", "醫學", "工商管理"]
    },
    "name": "中國科學技術大學",
    "nameEn": "University of Science and Technology of China",
    "ranking": {
      "domestic": 23,
      "lastUpdated": null,
      "qs": 137,
      "timesHigherEd": 57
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
    "website": "https://www.ustc.edu.cn"
  },
  {
    "address": "長沙市岳麓區麓山南路932號",
    "city": "長沙市",
    "contact": {
      "email": "admissions@csu.edu.cn",
      "fax": null,
      "phone": "+86-731-8887-6111"
    },
    "district": "岳麓區",
    "founded": 2000,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "醫學", "自然科學", "計算機科學與技術", "工商管理"]
    },
    "name": "中南大學",
    "nameEn": "Central South University",
    "ranking": {
      "domestic": 24,
      "lastUpdated": null,
      "qs": 299,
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
    "website": "https://www.csu.edu.cn"
  },
  {
    "address": "哈爾濱市南崗區學府路52號",
    "city": "哈爾濱市",
    "contact": {
      "email": "admissions@hit.edu.cn",
      "fax": null,
      "phone": "+86-451-8641-2114"
    },
    "district": "南崗區",
    "founded": 1920,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "航空航天工程", "計算機科學與技術", "自然科學", "工商管理"]
    },
    "name": "哈爾濱工業大學",
    "nameEn": "Harbin Institute of Technology",
    "ranking": {
      "domestic": 25,
      "lastUpdated": null,
      "qs": 252,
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
    "website": "https://www.hit.edu.cn"
  }
]
    """.trimIndent()
    
    data class ImportResult(
        val totalCount: Int,
        val successCount: Int,
        val failureCount: Int,
        val skippedCount: Int,
        val duration: Double
    )
    
    /**
     * 執行第 3 批導入
     */
    suspend fun importBatch3(): ImportResult {
        val startTime = System.currentTimeMillis()
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "🚀 開始導入第 3 批大學資料")
        Log.d(TAG, "========================================")
        
        val jsonArray = JSONArray(batch3Data)
        val totalCount = jsonArray.length()
        var successCount = 0
        var failureCount = 0
        var skippedCount = 0
        
        Log.d(TAG, "📊 資料統計: $totalCount 所大學")
        Log.d(TAG, "")
        
        for (i in 0 until totalCount) {
            val university = jsonArray.getJSONObject(i)
            val name = university.getString("name")
            val ranking = university.getJSONObject("ranking").getInt("domestic")
            val city = university.getString("city")
            val website = university.getString("website")
            
            Log.d(TAG, "[${i + 1}/$totalCount] 處理: $name (排名 #$ranking)")
            Log.d(TAG, "   📍 位置: $city")
            Log.d(TAG, "   🔗 網站: $website")
            
            try {
                // 檢查是否已存在
                val querySnapshot = firestore.collection("universities")
                    .whereEqualTo("name", name)
                    .get()
                    .await()
                
                if (!querySnapshot.isEmpty) {
                    Log.d(TAG, "   ⏭️  已存在，跳過")
                    skippedCount++
                } else {
                    // 導入到 Firebase
                    val data = jsonToMap(university)
                    firestore.collection("universities")
                        .add(data)
                        .await()
                    
                    Log.d(TAG, "   ✅ 導入成功")
                    successCount++
                    
                    // 避免過快請求
                    delay(100)
                }
            } catch (e: Exception) {
                Log.e(TAG, "   ❌ 導入失敗: ${e.message}", e)
                failureCount++
            }
            
            Log.d(TAG, "")
        }
        
        val endTime = System.currentTimeMillis()
        val duration = (endTime - startTime) / 1000.0
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "🎉 批次導入完成")
        Log.d(TAG, "========================================")
        Log.d(TAG, "總計: $totalCount 所")
        Log.d(TAG, "成功: $successCount 所 ✅")
        Log.d(TAG, "失敗: $failureCount 所")
        Log.d(TAG, "跳過: $skippedCount 所")
        Log.d(TAG, "耗時: %.3f 秒".format(duration))
        Log.d(TAG, "========================================")
        
        return ImportResult(
            totalCount = totalCount,
            successCount = successCount,
            failureCount = failureCount,
            skippedCount = skippedCount,
            duration = duration
        )
    }
    
    /**
     * 將 JSONObject 轉換為 Map
     */
    private fun jsonToMap(json: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            var value = json.get(key)
            
            value = when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
            
            map[key] = value
        }
        
        return map
    }
    
    /**
     * 將 JSONArray 轉換為 List
     */
    private fun jsonArrayToList(jsonArray: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        
        for (i in 0 until jsonArray.length()) {
            var value = jsonArray.get(i)
            
            value = when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
            
            list.add(value)
        }
        
        return list
    }
}

