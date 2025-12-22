package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * 導入第 2 批大學資料（排名 13-18，共 6 所）
 * 
 * 執行方式：
 * 1. 在 Android 應用中調用 importBatch2()
 * 2. 或在測試環境中運行
 */
class ImportBatch2 {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch2"
    
    /**
     * 第 2 批大學資料（JSON 格式）
     */
    private val batch2Data = """
[
  {
    "address": "天津市南開區衛津路94號",
    "city": "天津市",
    "contact": {
      "email": "admissions@nankai.edu.cn",
      "fax": null,
      "phone": "+86-22-2350-8485"
    },
    "district": "南開區",
    "founded": 1919,
    "images": null,
    "metadata": {
      "disciplines": ["自然科學", "人文學科", "社會科學", "工商管理", "計算機科學與技術"]
    },
    "name": "南開大學",
    "nameEn": "Nankai University",
    "ranking": {
      "domestic": 13,
      "lastUpdated": null,
      "qs": 306,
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
    "website": "https://www.nankai.edu.cn"
  },
  {
    "address": "天津市津南區海河教育園區雅觀路135號",
    "city": "天津市",
    "contact": {
      "email": "admissions@tju.edu.cn",
      "fax": null,
      "phone": "+86-22-2740-5474"
    },
    "district": "津南區",
    "founded": 1895,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "建築學"]
    },
    "name": "天津大學",
    "nameEn": "Tianjin University",
    "ranking": {
      "domestic": 14,
      "lastUpdated": null,
      "qs": 275,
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
    "website": "https://www.tju.edu.cn"
  },
  {
    "address": "上海市浦東新區張江高科技園區科苑路1515號",
    "city": "上海市",
    "contact": {
      "email": "admissions@usst.edu.cn",
      "fax": null,
      "phone": "+86-21-5027-9999"
    },
    "district": "浦東新區",
    "founded": 1906,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "設計學"]
    },
    "name": "上海科技大學",
    "nameEn": "University of Shanghai for Science and Technology",
    "ranking": {
      "domestic": 15,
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
    "website": "https://www.usst.edu.cn"
  },
  {
    "address": "北京市昌平區沙河高教園區",
    "city": "北京市",
    "contact": {
      "email": "admissions@bnu.edu.cn",
      "fax": null,
      "phone": "+86-10-5880-6183"
    },
    "district": "昌平區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "人文學科", "社會科學", "自然科學", "心理學"]
    },
    "name": "北京師範大學",
    "nameEn": "Beijing Normal University",
    "ranking": {
      "domestic": 16,
      "lastUpdated": null,
      "qs": 272,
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
    "website": "https://www.bnu.edu.cn"
  },
  {
    "address": "廣州市番禺區大學城外環西路230號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@sysu.edu.cn",
      "fax": null,
      "phone": "+86-20-8403-6477"
    },
    "district": "番禺區",
    "founded": 1924,
    "images": null,
    "metadata": {
      "disciplines": ["醫學", "自然科學", "人文學科", "社會科學", "工商管理", "計算機科學與技術"]
    },
    "name": "中山大學",
    "nameEn": "Sun Yat-sen University",
    "ranking": {
      "domestic": 17,
      "lastUpdated": null,
      "qs": 236,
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
    "website": "https://www.sysu.edu.cn"
  },
  {
    "address": "武漢市洪山區珞喻路1037號",
    "city": "武漢市",
    "contact": {
      "email": "admissions@hust.edu.cn",
      "fax": null,
      "phone": "+86-27-8754-2111"
    },
    "district": "洪山區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "醫學", "自然科學", "計算機科學與技術", "工商管理"]
    },
    "name": "華中科技大學",
    "nameEn": "Huazhong University of Science and Technology",
    "ranking": {
      "domestic": 18,
      "lastUpdated": null,
      "qs": 307,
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
    "website": "https://www.hust.edu.cn"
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
     * 執行第 2 批導入
     */
    suspend fun importBatch2(): ImportResult {
        val startTime = System.currentTimeMillis()
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "🚀 開始導入第 2 批大學資料")
        Log.d(TAG, "========================================")
        
        val jsonArray = JSONArray(batch2Data)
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

