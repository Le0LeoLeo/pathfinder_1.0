package com.youthcareerguide.app.test

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.service.UniversityNewsService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SerpAPI 測試 Activity
 * 用於測試 Google News API 集成和緩存功能
 */
@AndroidEntryPoint
class SerpApiTestActivity : AppCompatActivity() {
    
    @Inject
    lateinit var newsService: UniversityNewsService
    
    private lateinit var statusText: TextView
    private lateinit var resultText: TextView
    private lateinit var progressBar: ProgressBar
    
    companion object {
        private const val TAG = "SerpApiTestActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 創建簡單的測試 UI
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        
        // 標題
        TextView(this).apply {
            text = "SerpAPI 新聞測試"
            textSize = 24f
            setPadding(0, 0, 0, 32)
            layout.addView(this)
        }
        
        // 狀態文本
        statusText = TextView(this).apply {
            text = "準備測試..."
            textSize = 16f
            setPadding(0, 0, 0, 16)
            layout.addView(this)
        }
        
        // 進度條
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = android.view.View.GONE
            layout.addView(this, android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        
        // 測試按鈕
        Button(this).apply {
            text = "測試獲取新聞（使用緩存）"
            setOnClickListener { testFetchNews() }
            layout.addView(this)
        }
        
        Button(this).apply {
            text = "強制刷新新聞（跳過緩存）"
            setOnClickListener { testRefreshNews() }
            layout.addView(this)
        }
        
        Button(this).apply {
            text = "搜索台大新聞"
            setOnClickListener { testSearchNews("台大") }
            layout.addView(this)
        }
        
        Button(this).apply {
            text = "查看緩存統計"
            setOnClickListener { testCacheStats() }
            layout.addView(this)
        }
        
        // 結果文本（滾動視圖）
        val scrollView = android.widget.ScrollView(this)
        resultText = TextView(this).apply {
            text = "測試結果將顯示在這裡..."
            textSize = 14f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFF0F0F0.toInt())
        }
        scrollView.addView(resultText)
        layout.addView(scrollView, android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        
        setContentView(layout)
        
        Log.d(TAG, "✅ SerpApiTestActivity 創建完成")
    }
    
    /**
     * 測試獲取新聞（使用緩存）
     */
    private fun testFetchNews() {
        lifecycleScope.launch {
            try {
                statusText.text = "📡 正在獲取新聞..."
                progressBar.visibility = android.view.View.VISIBLE
                resultText.text = "請等待..."
                
                Log.d(TAG, "開始測試 fetchUniversityNews()")
                val startTime = System.currentTimeMillis()
                
                val news = newsService.fetchUniversityNews()
                
                val duration = System.currentTimeMillis() - startTime
                
                Log.d(TAG, "✅ 獲取到 ${news.size} 條新聞，耗時 ${duration}ms")
                
                statusText.text = "✅ 成功獲取 ${news.size} 條新聞（耗時 ${duration}ms）"
                
                val result = StringBuilder()
                result.append("=== 新聞列表 ===\n\n")
                news.forEachIndexed { index, item ->
                    result.append("【${index + 1}】${item.title}\n")
                    result.append("來源: ${item.source}\n")
                    result.append("時間: ${item.publishTime}\n")
                    result.append("摘要: ${item.summary.take(100)}...\n")
                    result.append("URL: ${item.url}\n")
                    result.append("\n")
                }
                
                resultText.text = result.toString()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 測試失敗", e)
                statusText.text = "❌ 測試失敗: ${e.message}"
                resultText.text = "錯誤詳情:\n${e.stackTraceToString()}"
            } finally {
                progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    /**
     * 測試強制刷新新聞
     */
    private fun testRefreshNews() {
        lifecycleScope.launch {
            try {
                statusText.text = "🔄 正在強制刷新新聞..."
                progressBar.visibility = android.view.View.VISIBLE
                resultText.text = "請等待..."
                
                Log.d(TAG, "開始測試 refreshNews()")
                val startTime = System.currentTimeMillis()
                
                val news = newsService.refreshNews()
                
                val duration = System.currentTimeMillis() - startTime
                
                Log.d(TAG, "✅ 刷新獲取到 ${news.size} 條新聞，耗時 ${duration}ms")
                
                statusText.text = "✅ 刷新成功 ${news.size} 條新聞（耗時 ${duration}ms）"
                
                val result = StringBuilder()
                result.append("=== 刷新的新聞列表 ===\n\n")
                news.forEachIndexed { index, item ->
                    result.append("【${index + 1}】${item.title}\n")
                    result.append("來源: ${item.source}\n")
                    result.append("時間: ${item.publishTime}\n")
                    result.append("\n")
                }
                
                resultText.text = result.toString()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 刷新測試失敗", e)
                statusText.text = "❌ 刷新失敗: ${e.message}"
                resultText.text = "錯誤詳情:\n${e.stackTraceToString()}"
            } finally {
                progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    /**
     * 測試搜索特定大學新聞
     */
    private fun testSearchNews(keyword: String) {
        lifecycleScope.launch {
            try {
                statusText.text = "🔍 正在搜索 \"$keyword\" 相關新聞..."
                progressBar.visibility = android.view.View.VISIBLE
                resultText.text = "請等待..."
                
                Log.d(TAG, "開始測試 searchUniversityNews($keyword)")
                val startTime = System.currentTimeMillis()
                
                val news = newsService.searchUniversityNews(keyword)
                
                val duration = System.currentTimeMillis() - startTime
                
                Log.d(TAG, "✅ 搜索到 ${news.size} 條新聞，耗時 ${duration}ms")
                
                statusText.text = "✅ 找到 ${news.size} 條 \"$keyword\" 相關新聞"
                
                val result = StringBuilder()
                result.append("=== \"$keyword\" 相關新聞 ===\n\n")
                if (news.isEmpty()) {
                    result.append("未找到相關新聞\n")
                } else {
                    news.forEachIndexed { index, item ->
                        result.append("【${index + 1}】${item.title}\n")
                        result.append("來源: ${item.source}\n")
                        result.append("\n")
                    }
                }
                
                resultText.text = result.toString()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 搜索測試失敗", e)
                statusText.text = "❌ 搜索失敗: ${e.message}"
                resultText.text = "錯誤詳情:\n${e.stackTraceToString()}"
            } finally {
                progressBar.visibility = android.view.View.GONE
            }
        }
    }
    
    /**
     * 測試緩存統計
     */
    private fun testCacheStats() {
        lifecycleScope.launch {
            try {
                statusText.text = "📊 正在獲取緩存統計..."
                progressBar.visibility = android.view.View.VISIBLE
                
                val stats = newsService.getCacheStats()
                
                Log.d(TAG, "✅ 緩存統計: $stats")
                
                statusText.text = "✅ 緩存統計獲取成功"
                
                val result = StringBuilder()
                result.append("=== 緩存統計信息 ===\n\n")
                result.append("總緩存數量: ${stats.totalCount}\n")
                result.append("有效緩存數量: ${stats.validCount}\n")
                result.append("過期緩存數量: ${stats.expiredCount}\n")
                result.append("\n")
                result.append("緩存有效期: 1小時\n")
                result.append("當前時間: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}\n")
                
                resultText.text = result.toString()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 獲取緩存統計失敗", e)
                statusText.text = "❌ 獲取統計失敗: ${e.message}"
                resultText.text = "錯誤詳情:\n${e.stackTraceToString()}"
            } finally {
                progressBar.visibility = android.view.View.GONE
            }
        }
    }
}

