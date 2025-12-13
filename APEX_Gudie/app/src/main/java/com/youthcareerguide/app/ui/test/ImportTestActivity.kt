package com.youthcareerguide.app.ui.test

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

/**
 * 測試導入活動
 * 
 * 用於測試大學資料導入功能
 */
class ImportTestActivity : AppCompatActivity() {
    
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var startButton: Button
    
    private val TAG = "ImportTestActivity"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 創建 UI
        statusText = TextView(this).apply {
            text = "準備導入第 1 批大學資料（18 所）\n\n點擊按鈕開始..."
            textSize = 16f
            setPadding(32, 32, 32, 32)
        }
        
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = android.view.View.GONE
        }
        
        startButton = Button(this).apply {
            text = "🚀 開始導入第 1 批"
            setOnClickListener {
                startImport()
            }
        }
        
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(statusText)
            addView(progressBar)
            addView(startButton)
        })
        
        Log.d(TAG, "ImportTestActivity 已啟動")
        Log.d(TAG, "準備導入第 1 批大學資料（18 所，排名 26-43）")
    }
    
    private fun startImport() {
        Log.d(TAG, "========================================")
        Log.d(TAG, "🚀 用戶點擊開始導入")
        Log.d(TAG, "========================================")
        
        startButton.isEnabled = false
        progressBar.visibility = android.view.View.VISIBLE
        statusText.text = "正在導入中...\n\n📊 第 1 批：18 所大學（排名 26-43）\n\n請查看 logcat 以獲取詳細進度"
        
        lifecycleScope.launch {
            try {
                val startTime = System.currentTimeMillis()
                
                Log.d(TAG, "開始執行導入...")
                val importer = com.youthcareerguide.scripts.ImportBatch1()
                val result = importer.importBatch1()
                
                val elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000.0
                
                val resultText = """
                    🎉 第 1 批導入完成！
                    
                    📊 統計資料：
                    ━━━━━━━━━━━━━━━━━━━━━
                    總計: ${result.totalCount} 所
                    ✅ 成功: ${result.successCount} 所
                    ❌ 失敗: ${result.failureCount} 所
                    ⏭️  跳過: ${result.skippedCount} 所
                    ━━━━━━━━━━━━━━━━━━━━━
                    ⏱️  耗時: ${"%.2f".format(elapsedSeconds)} 秒
                    
                    📈 總進度: ${result.successCount}/500 (${"%.1f".format(result.successCount * 100.0 / 500)}%)
                    
                    ${if (result.failureCount > 0) "⚠️ 有失敗項目，請查看日誌" else "✅ 全部成功！"}
                """.trimIndent()
                
                statusText.text = resultText
                progressBar.visibility = android.view.View.GONE
                startButton.text = "🔄 再次導入"
                startButton.isEnabled = true
                
                Toast.makeText(this@ImportTestActivity, "導入完成！", Toast.LENGTH_SHORT).show()
                
                Log.d(TAG, "========================================")
                Log.d(TAG, "🎉 導入完成")
                Log.d(TAG, resultText)
                Log.d(TAG, "========================================")
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 導入過程中發生錯誤", e)
                statusText.text = "❌ 導入失敗\n\n錯誤：${e.message}\n\n請查看 logcat 以獲取詳細信息"
                progressBar.visibility = android.view.View.GONE
                startButton.text = "🔄 重試"
                startButton.isEnabled = true
                
                Toast.makeText(this@ImportTestActivity, "導入失敗：${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

