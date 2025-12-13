package com.youthcareerguide.app

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.youthcareerguide.scripts.ImportBatch1
import kotlinx.coroutines.runBlocking

/**
 * 執行導入腳本的入口點
 * 
 * 使用方式：
 * 在 MainActivity 或任何 Activity 中調用：
 * 
 * lifecycleScope.launch {
 *     ImportExecutor.executeImport(applicationContext)
 * }
 */
object ImportExecutor {
    
    private const val TAG = "ImportExecutor"
    
    /**
     * 執行導入（需要在協程中調用）
     */
    suspend fun executeImport(application: Application): ImportResult {
        Log.d(TAG, "========================================")
        Log.d(TAG, "🚀 開始執行批次導入")
        Log.d(TAG, "========================================")
        
        // 確保 Firebase 已初始化
        try {
            FirebaseApp.getInstance()
            Log.d(TAG, "✅ Firebase 已初始化")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Firebase 未初始化", e)
            return ImportBatch1.ImportResult(
                totalCount = 0,
                successCount = 0,
                failureCount = 0,
                skippedCount = 0,
                duration = 0,
                failedItems = listOf()
            )
        }
        
        val startTime = System.currentTimeMillis()
        
        // 執行第 1 批導入
        Log.d(TAG, "📥 開始導入第 1 批...")
        val importer = ImportBatch1()
        val result = importer.importBatch1()
        
        val elapsedTime = System.currentTimeMillis() - startTime
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "🎉 導入完成")
        Log.d(TAG, "========================================")
        Log.d(TAG, "總計: ${result.totalCount} 所")
        Log.d(TAG, "成功: ${result.successCount} 所")
        Log.d(TAG, "失敗: ${result.failureCount} 所")
        Log.d(TAG, "跳過: ${result.skippedCount} 所")
        Log.d(TAG, "耗時: ${result.duration / 1000.0} 秒")
        Log.d(TAG, "========================================")
        
        return result
    }
    
    /**
     * 在非協程環境中同步執行（僅用於測試）
     */
    fun executeImportBlocking(application: Application): ImportResult = runBlocking {
        executeImport(application)
    }
}

/**
 * 導入結果（使用 ImportBatch1.ImportResult）
 */
typealias ImportResult = com.youthcareerguide.scripts.ImportBatch1.ImportResult

