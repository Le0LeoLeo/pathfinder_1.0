package com.youthcareerguide.app.test

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * 測試 Firebase 中實際存在的大學列表
 * 
 * 使用方法：
 * ```kotlin
 * lifecycleScope.launch {
 *     val firestore = FirebaseFirestore.getInstance()
 *     FirebaseUniversityListTester.testUniversityList(firestore)
 * }
 * ```
 * 
 * 查看結果：
 * ```bash
 * adb logcat | grep "UniversityListTest"
 * ```
 */
object FirebaseUniversityListTester {
    private const val TAG = "UniversityListTest"
    
    // 測試的大學名稱列表（包含所有可能的大學）
    private val TEST_UNIVERSITIES = listOf(
        // 原始 10 所
        "清華大學",
        "北京大學",
        "香港大學",
        "復旦大學",
        "香港中文大學",
        "上海交通大學",
        "浙江大學",
        
        // 新增的 8 所
        "香港科技大學",
        "香港理工大學",
        "香港城市大學",
        "國立臺灣大學",
        "武漢大學",
        "南京大學",
        "澳門大學",
        "中山大學",
        "哈爾濱工業大學",
        "西安交通大學",
        "國立清華大學",
        
        // FirebaseDataImporter.kt 中的大學
        "中國海洋大學",
        "中國科學院大學",
        "同濟大學",
        "東北大學",
        
        // 其他可能的大學
        "中國科學技術大學",
        "中國人民大學",
        "華中科技大學",
        "四川大學",
        "北京師範大學",
        "南開大學",
        "天津大學",
        "東南大學",
        "大連理工大學",
        "山東大學",
        "廈門大學",
        "吉林大學",
        "湖南大學",
        "重慶大學",
        "電子科技大學",
        "西北工業大學",
        "中南大學",
        "蘭州大學",
        "華南理工大學",
        "北京理工大學",
        "北京航空航天大學",
        "中國農業大學",
        "香港浸會大學",
        "嶺南大學",
        "香港教育大學",
        "國立成功大學",
        "國立交通大學",
        "國立政治大學"
    )
    
    /**
     * 測試 Firebase 中實際存在的大學
     * 路徑：/uni/uni/{大學名稱}/{大學名稱}
     */
    suspend fun testUniversityList(firestore: FirebaseFirestore) {
        Log.d(TAG, "========================================")
        Log.d(TAG, "開始測試 Firebase 大學列表")
        Log.d(TAG, "========================================")
        Log.d(TAG, "")
        
        val existingUniversities = mutableListOf<String>()
        val missingUniversities = mutableListOf<String>()
        
        Log.d(TAG, "📋 測試 ${TEST_UNIVERSITIES.size} 所大學...")
        Log.d(TAG, "")
        
        for ((index, universityName) in TEST_UNIVERSITIES.withIndex()) {
            try {
                Log.d(TAG, "[${index + 1}/${TEST_UNIVERSITIES.size}] 檢查: $universityName")
                
                // 測試路徑：/uni/uni/{大學名稱}/{大學名稱}
                val docRef = firestore.collection("uni")
                    .document("uni")
                    .collection(universityName)
                    .document(universityName)
                
                val snapshot = docRef.get().await()
                
                if (snapshot.exists()) {
                    existingUniversities.add(universityName)
                    val data = snapshot.data
                    val name = data?.get("name") as? String ?: "無名稱"
                    val city = data?.get("city") as? String ?: "無城市"
                    val ranking = (data?.get("ranking") as? Map<*, *>)?.get("domestic") as? Number
                    
                    Log.d(TAG, "   ✅ 存在！")
                    Log.d(TAG, "      名稱: $name")
                    Log.d(TAG, "      城市: $city")
                    if (ranking != null) {
                        Log.d(TAG, "      排名: ${ranking.toInt()}")
                    }
                } else {
                    missingUniversities.add(universityName)
                    Log.d(TAG, "   ❌ 不存在")
                }
                
                Log.d(TAG, "")
                
            } catch (e: Exception) {
                missingUniversities.add(universityName)
                Log.e(TAG, "   ❌ 查詢失敗: ${e.message}")
                Log.d(TAG, "")
            }
        }
        
        // 輸出總結
        Log.d(TAG, "========================================")
        Log.d(TAG, "測試完成")
        Log.d(TAG, "========================================")
        Log.d(TAG, "")
        Log.d(TAG, "📊 統計：")
        Log.d(TAG, "   ✅ 存在: ${existingUniversities.size} 所")
        Log.d(TAG, "   ❌ 不存在: ${missingUniversities.size} 所")
        Log.d(TAG, "")
        
        if (existingUniversities.isNotEmpty()) {
            Log.d(TAG, "✅ Firebase 中實際存在的大學：")
            existingUniversities.forEachIndexed { index, name ->
                Log.d(TAG, "   ${index + 1}. $name")
            }
            Log.d(TAG, "")
        }
        
        if (missingUniversities.isNotEmpty()) {
            Log.d(TAG, "❌ Firebase 中不存在的大學：")
            missingUniversities.forEachIndexed { index, name ->
                Log.d(TAG, "   ${index + 1}. $name")
            }
            Log.d(TAG, "")
        }
        
        // 生成代碼
        Log.d(TAG, "========================================")
        Log.d(TAG, "📝 可用於代碼的大學列表：")
        Log.d(TAG, "========================================")
        Log.d(TAG, "")
        Log.d(TAG, "private val KNOWN_UNIVERSITIES = listOf(")
        existingUniversities.forEach { name ->
            Log.d(TAG, "    \"$name\",")
        }
        Log.d(TAG, ")")
        Log.d(TAG, "")
        Log.d(TAG, "========================================")
    }
    
    /**
     * 測試 /uni/uni/所有大學/ 路徑（備選路徑）
     */
    suspend fun testAlternativePath(firestore: FirebaseFirestore) {
        Log.d(TAG, "========================================")
        Log.d(TAG, "測試備選路徑：/uni/uni/所有大學/")
        Log.d(TAG, "========================================")
        Log.d(TAG, "")
        
        try {
            val collectionRef = firestore.collection("uni")
                .document("uni")
                .collection("所有大學")
            
            val snapshot = collectionRef.limit(10).get().await()
            
            Log.d(TAG, "✅ 找到 ${snapshot.size()} 個文檔")
            Log.d(TAG, "")
            
            snapshot.documents.forEachIndexed { index, doc ->
                Log.d(TAG, "[${index + 1}] ID: ${doc.id}")
                val name = doc.getString("name") ?: "無名稱"
                val city = doc.getString("city") ?: "無城市"
                Log.d(TAG, "    名稱: $name")
                Log.d(TAG, "    城市: $city")
                Log.d(TAG, "")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 查詢失敗", e)
        }
        
        Log.d(TAG, "========================================")
    }
}

