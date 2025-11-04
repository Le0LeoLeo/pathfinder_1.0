package com.youthcareerguide.app.testing

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import kotlinx.coroutines.tasks.await

/**
 * Firebase 路徑驗證測試工具
 * 
 * 用於驗證 Firebase 資料庫路徑結構是否正確
 * 
 * Firebase 實際路徑：/uni/uni/所有大學/
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-26
 */
object FirebasePathTester {
    
    private const val TAG = "FirebasePathTester"
    
    /**
     * 測試完整的 Firebase 路徑結構
     * 
     * 會測試以下路徑：
     * 1. /uni/ (第一層集合)
     * 2. /uni/uni/ (第二層文檔)
     * 3. /uni/uni/所有大學/ (第三層子集合 - 實際存放大學資料)
     */
    suspend fun testFirebasePath(firestore: FirebaseFirestore) {
        Log.d(TAG, "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        Log.d(TAG, "🔍 開始測試 Firebase 路徑結構...")
        Log.d(TAG, "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        
        try {
            // 測試 1: 第一層集合 /uni/
            Log.d(TAG, "\n【測試 1】第一層集合：/uni/")
            testFirstLevelCollection(firestore)
            
            // 測試 2: 第二層文檔 /uni/uni/
            Log.d(TAG, "\n【測試 2】第二層文檔：/uni/uni/")
            testSecondLevelDocument(firestore)
            
            // 測試 3: 第三層子集合 /uni/uni/所有大學/
            Log.d(TAG, "\n【測試 3】第三層子集合：/uni/uni/所有大學/")
            testThirdLevelSubcollection(firestore)
            
            // 測試 4: 實際讀取大學資料
            Log.d(TAG, "\n【測試 4】讀取大學資料")
            testReadUniversities(firestore)
            
            Log.d(TAG, "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            Log.d(TAG, "✅ 所有測試完成！")
            Log.d(TAG, "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 測試失敗", e)
        }
    }
    
    /**
     * 測試第一層集合 /uni/
     */
    private suspend fun testFirstLevelCollection(firestore: FirebaseFirestore) {
        try {
            val snapshot = firestore.collection("uni").get().await()
            Log.d(TAG, "  ✓ 集合存在: /uni/")
            Log.d(TAG, "  ✓ 文檔數量: ${snapshot.size()}")
            
            if (snapshot.isEmpty) {
                Log.w(TAG, "  ⚠️ 警告：集合為空！")
            } else {
                snapshot.documents.forEach { doc ->
                    Log.d(TAG, "  ✓ 找到文檔: ${doc.id}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "  ✗ 集合不存在或無法訪問: /uni/", e)
        }
    }
    
    /**
     * 測試第二層文檔 /uni/uni/
     */
    private suspend fun testSecondLevelDocument(firestore: FirebaseFirestore) {
        try {
            val docRef = firestore.collection("uni").document("uni")
            val snapshot = docRef.get().await()
            
            if (snapshot.exists()) {
                Log.d(TAG, "  ✓ 文檔存在: /uni/uni/")
                Log.d(TAG, "  ✓ 文檔資料: ${snapshot.data}")
            } else {
                Log.w(TAG, "  ⚠️ 文檔不存在（這是正常的，因為它可能只是子集合的父文檔）")
            }
            
            // 列出子集合
            Log.d(TAG, "  ℹ️  嘗試列出子集合...")
            // 注意：listCollections() 需要 Admin SDK，客戶端 SDK 無法使用
            // 所以我們直接嘗試訪問已知的子集合
            
        } catch (e: Exception) {
            Log.e(TAG, "  ✗ 無法訪問文檔: /uni/uni/", e)
        }
    }
    
    /**
     * 測試第三層子集合 /uni/uni/所有大學/
     */
    private suspend fun testThirdLevelSubcollection(firestore: FirebaseFirestore) {
        try {
            val snapshot = firestore.collection("uni")
                .document("uni")
                .collection("所有大學")
                .get()
                .await()
            
            Log.d(TAG, "  ✓ 子集合存在: /uni/uni/所有大學/")
            Log.d(TAG, "  ✓ 大學數量: ${snapshot.size()}")
            
            if (snapshot.isEmpty) {
                Log.w(TAG, "  ⚠️ 警告：子集合為空！請先導入資料。")
            } else {
                // 顯示前 5 所大學
                Log.d(TAG, "  ✓ 大學列表（前 5 所）：")
                snapshot.documents.take(5).forEach { doc ->
                    val name = doc.getString("name") ?: doc.id
                    Log.d(TAG, "    - ${doc.id}: $name")
                }
                
                if (snapshot.size() > 5) {
                    Log.d(TAG, "    ... 還有 ${snapshot.size() - 5} 所大學")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "  ✗ 子集合不存在或無法訪問: /uni/uni/所有大學/", e)
        }
    }
    
    /**
     * 測試實際讀取大學資料
     */
    private suspend fun testReadUniversities(firestore: FirebaseFirestore) {
        try {
            val snapshot = firestore.collection("uni")
                .document("uni")
                .collection("所有大學")
                .limit(1)
                .get()
                .await()
            
            if (snapshot.isEmpty) {
                Log.w(TAG, "  ⚠️ 沒有資料可讀取")
                return
            }
            
            val doc = snapshot.documents.first()
            Log.d(TAG, "  ✓ 成功讀取資料")
            Log.d(TAG, "  ✓ 文檔 ID: ${doc.id}")
            
            try {
                val university = doc.toObject(FirebaseUniversity::class.java)
                if (university != null) {
                    Log.d(TAG, "  ✓ 成功轉換為 FirebaseUniversity 物件")
                    Log.d(TAG, "  ✓ 大學名稱: ${university.name}")
                    Log.d(TAG, "  ✓ 城市: ${university.city}")
                    Log.d(TAG, "  ✓ 類型: ${university.type}")
                    university.ranking?.let {
                        Log.d(TAG, "  ✓ 國內排名: ${it.domestic}")
                    }
                } else {
                    Log.w(TAG, "  ⚠️ 無法轉換為物件（資料格式可能不匹配）")
                }
            } catch (e: Exception) {
                Log.e(TAG, "  ✗ 轉換物件失敗", e)
                Log.d(TAG, "  ℹ️  原始資料: ${doc.data}")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "  ✗ 讀取資料失敗", e)
        }
    }
    
    /**
     * 簡化版測試：快速驗證路徑是否可訪問
     */
    suspend fun quickTest(firestore: FirebaseFirestore): Boolean {
        return try {
            val snapshot = firestore.collection("uni")
                .document("uni")
                .collection("所有大學")
                .limit(1)
                .get()
                .await()
            
            val success = !snapshot.isEmpty
            
            if (success) {
                Log.i(TAG, "✅ 路徑驗證成功：/uni/uni/所有大學/")
                Log.i(TAG, "✅ 找到 ${snapshot.size()} 筆資料")
            } else {
                Log.w(TAG, "⚠️ 路徑存在但沒有資料：/uni/uni/所有大學/")
            }
            
            success
        } catch (e: Exception) {
            Log.e(TAG, "❌ 路徑驗證失敗：/uni/uni/所有大學/", e)
            false
        }
    }
    
    /**
     * 測試錯誤路徑（用於對比）
     */
    suspend fun testWrongPaths(firestore: FirebaseFirestore) {
        Log.d(TAG, "\n🔍 測試錯誤路徑（這些應該失敗或為空）...")
        
        // 錯誤路徑 1: 直接使用 /uni/ 集合
        Log.d(TAG, "\n【錯誤路徑 1】/uni/ (應該為空或只有一個 'uni' 文檔)")
        try {
            val snapshot1 = firestore.collection("uni").get().await()
            Log.d(TAG, "  結果: ${snapshot1.size()} 個文檔")
        } catch (e: Exception) {
            Log.d(TAG, "  結果: 失敗 - ${e.message}")
        }
        
        // 錯誤路徑 2: 使用 /universities/ 集合（不存在）
        Log.d(TAG, "\n【錯誤路徑 2】/universities/ (應該不存在)")
        try {
            val snapshot2 = firestore.collection("universities").get().await()
            Log.d(TAG, "  結果: ${snapshot2.size()} 個文檔")
            if (snapshot2.isEmpty) {
                Log.d(TAG, "  ✓ 正確：集合不存在或為空")
            }
        } catch (e: Exception) {
            Log.d(TAG, "  結果: 失敗 - ${e.message}")
        }
        
        // 錯誤路徑 3: 使用 /uni/所有大學/ (缺少中間文檔)
        Log.d(TAG, "\n【錯誤路徑 3】/uni/所有大學/ (缺少中間的 'uni' 文檔)")
        try {
            val snapshot3 = firestore.collection("uni")
                .document("所有大學")
                .get()
                .await()
            Log.d(TAG, "  結果: 文檔存在=${snapshot3.exists()}")
        } catch (e: Exception) {
            Log.d(TAG, "  結果: 失敗 - ${e.message}")
        }
        
        Log.d(TAG, "\n✅ 對比測試完成")
    }
    
    /**
     * 完整測試套件
     */
    suspend fun runFullTestSuite(firestore: FirebaseFirestore) {
        Log.d(TAG, "\n" + "=".repeat(50))
        Log.d(TAG, "🧪 開始完整測試套件")
        Log.d(TAG, "=".repeat(50))
        
        // 1. 正確路徑測試
        testFirebasePath(firestore)
        
        // 2. 錯誤路徑對比測試
        testWrongPaths(firestore)
        
        // 3. 快速驗證
        Log.d(TAG, "\n【快速驗證】")
        val isValid = quickTest(firestore)
        
        Log.d(TAG, "\n" + "=".repeat(50))
        if (isValid) {
            Log.d(TAG, "🎉 測試套件完成：路徑配置正確！")
        } else {
            Log.w(TAG, "⚠️ 測試套件完成：路徑配置可能有問題")
        }
        Log.d(TAG, "=".repeat(50) + "\n")
    }
}

/**
 * 在 Activity 或 Fragment 中使用範例：
 * 
 * ```kotlin
 * // 在 onCreate 或其他適當位置
 * lifecycleScope.launch {
 *     val firestore = FirebaseFirestore.getInstance()
 *     
 *     // 快速測試
 *     FirebasePathTester.quickTest(firestore)
 *     
 *     // 或完整測試
 *     FirebasePathTester.runFullTestSuite(firestore)
 * }
 * ```
 * 
 * 在 Logcat 中查看結果：
 * ```
 * adb logcat | grep "FirebasePathTester"
 * ```
 */

