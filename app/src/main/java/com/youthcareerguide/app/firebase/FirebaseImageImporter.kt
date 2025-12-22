package com.youthcareerguide.app.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Firebase 圖片URL導入工具
 * 用於直接將大學圖片URL寫入Firebase
 * 
 * 使用方式：
 * ```kotlin
 * lifecycleScope.launch {
 *     FirebaseImageImporter.importImagesToFirebase()
 * }
 * ```
 */
object FirebaseImageImporter {
    
    private const val TAG = "FirebaseImageImporter"
    
    /**
     * 直接將所有大學的圖片URL導入到Firebase
     * 
     * @param firestore Firebase Firestore 實例（可選，默認為 FirebaseFirestore.getInstance()）
     * @param clearExisting 是否先清空現有資料（默認為 false，只更新圖片）
     * @return 成功導入的大學數量
     */
    suspend fun importImagesToFirebase(
        firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
        clearExisting: Boolean = false
    ): Result<Int> {
        return try {
            Log.d(TAG, "🚀 開始導入大學圖片URL到Firebase...")
            
            // 使用 BulkUniversityData 的導入功能
            // 這會自動包含所有圖片URL
            val result = BulkUniversityData.importAllUniversities(
                firestore = firestore,
                clearExisting = clearExisting
            )
            
            if (result.isSuccess) {
                val count = result.getOrNull() ?: 0
                Log.d(TAG, "✅ 成功導入 $count 所大學的圖片URL")
            } else {
                Log.e(TAG, "❌ 導入失敗: ${result.exceptionOrNull()?.message}")
            }
            
            result
        } catch (e: Exception) {
            Log.e(TAG, "❌ 導入過程發生錯誤", e)
            Result.failure(e)
        }
    }
    
    /**
     * 只更新現有大學的圖片URL（不清空資料）
     * 使用 importAllUniversities 但不清空現有資料
     * 
     * @param firestore Firebase Firestore 實例
     * @return 成功更新的大學數量
     */
    suspend fun updateImagesOnly(
        firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    ): Result<Int> {
        return try {
            Log.d(TAG, "🔄 開始更新現有大學的圖片URL...")
            Log.d(TAG, "   注意：這會更新所有大學資料，包括圖片URL")
            
            // 使用 importAllUniversities，但不清空現有資料
            // 這樣會覆蓋現有資料，包括圖片URL
            val result = BulkUniversityData.importAllUniversities(
                firestore = firestore,
                clearExisting = false  // 不清空，只更新
            )
            
            if (result.isSuccess) {
                val count = result.getOrNull() ?: 0
                Log.d(TAG, "✅ 成功更新 $count 所大學的圖片URL")
            } else {
                Log.e(TAG, "❌ 更新失敗: ${result.exceptionOrNull()?.message}")
            }
            
            result
        } catch (e: Exception) {
            Log.e(TAG, "❌ 更新過程發生錯誤", e)
            Result.failure(e)
        }
    }
}

