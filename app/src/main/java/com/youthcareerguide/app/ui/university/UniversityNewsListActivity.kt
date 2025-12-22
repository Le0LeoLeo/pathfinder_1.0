package com.youthcareerguide.app.ui.university

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.dao.CachedNewsDao
import com.youthcareerguide.app.data.database.DocumentDatabase
import com.youthcareerguide.app.service.CachedUniversityNewsService
import kotlinx.coroutines.launch

/**
 * 大學新聞列表頁面
 * 顯示所有新聞，支持下拉刷新
 */
class UniversityNewsListActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "UniversityNewsListActivity"
        
        /**
         * 啟動此 Activity
         */
        fun start(context: Context) {
            val intent = Intent(context, UniversityNewsListActivity::class.java)
            context.startActivity(intent)
        }
    }
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var toolbar: MaterialToolbar
    private lateinit var adapter: NewsListAdapter
    
    private lateinit var newsService: CachedUniversityNewsService
    private var newsList: List<CachedUniversityNewsService.NewsData> = emptyList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_university_news_list)
        
        // 初始化服務
        val database = DocumentDatabase.getDatabase(this)
        newsService = CachedUniversityNewsService(database.cachedNewsDao(), this)
        
        // 初始化視圖
        initViews()
        
        // 載入新聞
        loadNews()
    }
    
    private fun initViews() {
        // Toolbar
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "即時大學資訊"
        }
        
        // SwipeRefreshLayout
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout)
        swipeRefreshLayout.setOnRefreshListener {
            refreshNews()
        }
        swipeRefreshLayout.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
        
        // RecyclerView
        recyclerView = findViewById(R.id.recycler_view_news)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = NewsListAdapter(newsList) { news ->
            // 點擊新聞項目 - 顯示選項對話框
            showNewsOptionsDialog(news)
        }
        recyclerView.adapter = adapter
    }
    
    /**
     * 載入新聞
     */
    private fun loadNews() {
        swipeRefreshLayout.isRefreshing = true
        
        lifecycleScope.launch {
            try {
                newsList = newsService.fetchUniversityNews()
                adapter.updateData(newsList)
                
                Log.d(TAG, "✅ 載入了 ${newsList.size} 條新聞")
                
                // 顯示緩存統計
                val stats = newsService.getCacheStats()
                Log.d(TAG, "📊 緩存統計: 總計=${stats.totalCount}, 有效=${stats.validCount}, 過期=${stats.expiredCount}")
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 載入新聞失敗", e)
                Toast.makeText(this@UniversityNewsListActivity, "載入失敗：${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                swipeRefreshLayout.isRefreshing = false
            }
        }
    }
    
    /**
     * 刷新新聞
     */
    private fun refreshNews() {
        lifecycleScope.launch {
            try {
                newsList = newsService.forceRefresh()
                adapter.updateData(newsList)
                
                Toast.makeText(this@UniversityNewsListActivity, "已刷新 ${newsList.size} 條新聞", Toast.LENGTH_SHORT).show()
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 刷新新聞失敗", e)
                Toast.makeText(this@UniversityNewsListActivity, "刷新失敗：${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                swipeRefreshLayout.isRefreshing = false
            }
        }
    }
    
    /**
     * 顯示新聞操作對話框
     */
    private fun showNewsOptionsDialog(news: CachedUniversityNewsService.NewsData) {
        val options = arrayOf("在瀏覽器中打開", "深度分析（AI）")
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(news.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        // 在瀏覽器中打開
                        val browserIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(news.url))
                        startActivity(browserIntent)
                    }
                    1 -> {
                        // 深度分析（AI）- 传入 API 返回的 summary
                        NewsAnalysisActivity.start(this, news.url, news.title, news.summary)
                    }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}

/**
 * 新聞列表適配器
 */
class NewsListAdapter(
    private var newsList: List<CachedUniversityNewsService.NewsData>,
    private val onItemClick: (CachedUniversityNewsService.NewsData) -> Unit
) : RecyclerView.Adapter<NewsViewHolder>() {
    
    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): NewsViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_university_news, parent, false)
        return NewsViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(newsList[position], onItemClick)
    }
    
    override fun getItemCount(): Int = newsList.size
    
    fun updateData(newData: List<CachedUniversityNewsService.NewsData>) {
        newsList = newData
        notifyDataSetChanged()
    }
}

/**
 * 新聞項目 ViewHolder
 */
class NewsViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
    
    private val titleTextView: android.widget.TextView = itemView.findViewById(R.id.text_news_title)
    private val summaryTextView: android.widget.TextView = itemView.findViewById(R.id.text_news_summary)
    private val sourceTextView: android.widget.TextView = itemView.findViewById(R.id.text_news_source)
    private val timeTextView: android.widget.TextView = itemView.findViewById(R.id.text_news_time)
    
    fun bind(news: CachedUniversityNewsService.NewsData, onItemClick: (CachedUniversityNewsService.NewsData) -> Unit) {
        titleTextView.text = news.title
        summaryTextView.text = news.summary
        sourceTextView.text = news.source
        timeTextView.text = news.publishTime
        
        itemView.setOnClickListener {
            onItemClick(news)
        }
    }
}

