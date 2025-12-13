package com.youthcareerguide.app.ui.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.doOnPreDraw
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionInflater
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.card.MaterialCardView
import com.google.android.material.transition.MaterialContainerTransform
import com.google.android.material.transition.MaterialElevationScale
import com.google.android.material.transition.MaterialFadeThrough
import com.youthcareerguide.app.R
// 🎬 動畫擴展
import com.youthcareerguide.app.animation.addBounceEffect
import com.youthcareerguide.app.animation.animateItemsFromRight
import com.youthcareerguide.app.animation.slideInFromBottom
import com.youthcareerguide.app.animation.popIn
import androidx.fragment.app.viewModels
import com.youthcareerguide.app.data.models.NewsItem
import com.youthcareerguide.app.data.models.UserStats
import com.youthcareerguide.app.data.repository.HomeRepository
import com.youthcareerguide.app.ui.home.adapter.NewsCardAdapter
import com.youthcareerguide.app.ui.home.service.StatisticsService
import com.youthcareerguide.core.data.session.UserSession
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

/**
 * 🏠 APEX導師 首頁 Fragment
 * 
 * 極簡主義設計 v2.0
 * - 大量留白，清晰層級
 * - 平坦卡片設計
 * - 正方形快速功能按鈕
 * - 流暢的轉場動畫
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {
    
    private lateinit var repository: HomeRepository
    private var rootView: View? = null
    private lateinit var newsCardAdapter: NewsCardAdapter
    private lateinit var statisticsService: StatisticsService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 🎬 設置 Fragment 轉場動畫
        enterTransition = MaterialFadeThrough().apply {
            duration = 300L
        }
        exitTransition = MaterialElevationScale(false).apply {
            duration = 250L
        }
        reenterTransition = MaterialElevationScale(true).apply {
            duration = 300L
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 使用原本的 XML 佈局，保留所有舊功能
        rootView = inflater.inflate(R.layout.fragment_home, container, false)
        return rootView
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        android.util.Log.d("HomeFragment", "🎯 onViewCreated 被調用")
        
        // 延遲轉場動畫直到視圖準備就緒
        postponeEnterTransition()
        view.doOnPreDraw { startPostponedEnterTransition() }
        
        // 初始化 Repository
        repository = HomeRepository(requireContext())
        
        // 初始化統計服務
        statisticsService = StatisticsService(requireContext())
        
        // 記錄用戶活動（用於統計使用天數）
        recordUserActivity()
        
        // 初始化新聞 RecyclerView
        setupNewsRecyclerView(view)
        
        // 設置點擊事件
        setupClickListeners(view)
        
        // 執行進場動畫
        animatePageEntrance(view)
        
        // 載入數據
        loadData()
    }
    
    /**
     * 設置新聞 RecyclerView
     */
    private fun setupNewsRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.newsRecyclerView)
        
        if (recyclerView == null) {
            android.util.Log.e("HomeFragment", "❌ 找不到 newsRecyclerView！")
            return
        }
        
        android.util.Log.d("HomeFragment", "✅ 找到 newsRecyclerView，開始設置...")
        
        // 確保 RecyclerView 可見
        recyclerView.visibility = View.VISIBLE
        
        // 設置橫向滾動的 LayoutManager
        recyclerView.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )
        
        // 初始化適配器
        newsCardAdapter = NewsCardAdapter { news ->
            showNewsDetailDialog(news)
        }
        
        recyclerView.adapter = newsCardAdapter
        
        // 設置 RecyclerView 嵌套滾動
        recyclerView.isNestedScrollingEnabled = true
        recyclerView.setHasFixedSize(false)
        recyclerView.setItemViewCacheSize(10)
        
        // 🎬 為新聞列表添加從右側滑入的進場動畫
        recyclerView.animateItemsFromRight()
        
        android.util.Log.d("HomeFragment", "✅ RecyclerView 設置完成")
    }
    
    /**
     * 設置所有點擊事件監聯器
     */
    private fun setupClickListeners(view: View) {
        // 🎯 快速操作卡片 (新的 MaterialCardView)
        val actionInterview = view.findViewById<MaterialCardView>(R.id.actionInterview)
        val actionAI = view.findViewById<MaterialCardView>(R.id.actionAI)
        val actionUniversity = view.findViewById<MaterialCardView>(R.id.actionUniversity)
        val actionSettings = view.findViewById<MaterialCardView>(R.id.actionSettings)
        
        // 🎬 添加按壓縮放動畫
        actionInterview?.addBounceEffect()
        actionAI?.addBounceEffect()
        actionUniversity?.addBounceEffect()
        actionSettings?.addBounceEffect()
        
        // 面試練習按鈕
        actionInterview?.setOnClickListener {
            navigateToTab(1) // 切換到面試標籤
            showToast(getString(R.string.entering_interview))
        }
        
        // AI諮詢按鈕
        actionAI?.setOnClickListener {
            navigateToTab(0) // 切換到AI助手標籤
            showToast(getString(R.string.starting_ai))
        }
        
        // 大學查詢按鈕
        actionUniversity?.setOnClickListener {
            navigateToTab(3) // 切換到大學標籤
            showToast(getString(R.string.opening_university))
        }
        
        // 設定按鈕
        actionSettings?.setOnClickListener {
            navigateToTab(4) // 切換到設定標籤
            showToast(getString(R.string.opening_settings))
        }
        
        // 查看全部新聞
        view.findViewById<TextView>(R.id.newsViewAll)?.setOnClickListener {
            // 打開完整新聞列表頁面
            com.youthcareerguide.app.ui.university.UniversityNewsListActivity.start(requireContext())
        }
        
        // 進度卡片
        view.findViewById<MaterialCardView>(R.id.progressCard)?.setOnClickListener {
            navigateToTab(1) // 切換到面試標籤查看詳情
            showToast(getString(R.string.view_progress))
        }
    }
    
    /**
     * 🎬 執行頁面進場動畫 - 交錯動畫效果
     */
    private fun animatePageEntrance(view: View) {
        // Header 區塊淡入
        view.findViewById<LinearLayout>(R.id.headerSection)?.apply {
            alpha = 0f
            animate()
                .alpha(1f)
                .setDuration(400)
                .setStartDelay(100)
                .start()
        }
        
        // 新聞區塊從底部滑入
        view.findViewById<LinearLayout>(R.id.newsSection)?.slideInFromBottom(
            duration = 400,
            startDelay = 150
        )
        
        // 快速操作卡片依序彈出
        view.findViewById<MaterialCardView>(R.id.actionInterview)?.popIn(startDelay = 200)
        view.findViewById<MaterialCardView>(R.id.actionAI)?.popIn(startDelay = 250)
        view.findViewById<MaterialCardView>(R.id.actionUniversity)?.popIn(startDelay = 300)
        view.findViewById<MaterialCardView>(R.id.actionSettings)?.popIn(startDelay = 350)
        
        // 進度卡片最後滑入
        view.findViewById<MaterialCardView>(R.id.progressCard)?.slideInFromBottom(
            duration = 400,
            startDelay = 400
        )
    }
    
    /**
     * 切換到指定的底部導航標籤
     */
    private fun navigateToTab(tabIndex: Int) {
        val activity = requireActivity()
        if (activity is com.youthcareerguide.app.NewUIMainActivity) {
            activity.switchToTab(tabIndex)
        }
    }
    
    /**
     * 記錄用戶活動（用於統計使用天數）
     */
    private fun recordUserActivity() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val userId = UserSession.getCurrentUserId() ?: "default_user"
                statisticsService.recordUserActivity(userId)
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "記錄用戶活動失敗: ${e.message}")
            }
        }
    }
    
    /**
     * 載入所有數據
     */
    private fun loadData() {
        android.util.Log.d("HomeFragment", "🚀 loadData() 開始執行")
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // 並行載入數據
                val statsDeferred = async { repository.getUserStats() }
                val newsDeferred = async { repository.getNewsList() }
                
                // 處理新聞
                launch {
                    try {
                        val newsList = newsDeferred.await()
                        android.util.Log.d("HomeFragment", "✅ [新聞] 加載完成: ${newsList.size} 條")
                        updateNews(newsList)
                    } catch (e: Exception) {
                        android.util.Log.e("HomeFragment", "❌ [新聞] 加載失敗", e)
                    }
                }
                
                // 處理用戶統計
                launch {
                    try {
                        val stats = statsDeferred.await()
                        android.util.Log.d("HomeFragment", "✅ [統計] 加載完成")
                        updateProgressSummary(stats)
                    } catch (e: Exception) {
                        android.util.Log.e("HomeFragment", "❌ [統計] 加載失敗", e)
                    }
                }
                
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "❌ 載入數據時發生錯誤", e)
                showToast(getString(R.string.load_data_error))
            }
        }
    }
    
    /**
     * 更新進度摘要
     */
    private fun updateProgressSummary(stats: UserStats) {
        if (view == null || !isAdded) return
        
        rootView?.findViewById<TextView>(R.id.progressSummary)?.text = when {
            stats.interviewCount > 0 -> getString(R.string.interview_count_format, stats.interviewCount)
            else -> getString(R.string.start_first_interview)
        }
    }
    
    /**
     * 更新新聞列表
     */
    private fun updateNews(newsList: List<NewsItem>) {
        android.util.Log.d("HomeFragment", "📰 更新新聞列表: 共 ${newsList.size} 條新聞")
        
        if (view == null || !isAdded) return
        if (!::newsCardAdapter.isInitialized) return
        
        rootView?.let { view ->
            val recyclerView = view.findViewById<RecyclerView>(R.id.newsRecyclerView)
            if (recyclerView != null) {
                recyclerView.visibility = if (newsList.isEmpty()) View.GONE else View.VISIBLE
                newsCardAdapter.submitList(newsList)
            }
        }
    }
    
    /**
     * 顯示新聞詳情對話框
     */
    private fun showNewsDetailDialog(news: NewsItem) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_news_detail, null)
        
        // 設置標題
        dialogView.findViewById<TextView>(R.id.newsDetailTitle)?.text = news.title
        
        // 設置分類
        dialogView.findViewById<TextView>(R.id.newsDetailCategory)?.text = news.category
        
        // 設置日期
        dialogView.findViewById<TextView>(R.id.newsDetailDate)?.text = news.date
        
        // 設置來源
        val sourceView = dialogView.findViewById<TextView>(R.id.newsDetailSource)
        if (!news.source.isNullOrBlank()) {
            sourceView?.text = news.source
            sourceView?.visibility = View.VISIBLE
        } else {
            sourceView?.visibility = View.GONE
        }
        
        // 設置圖片
        val imageView = dialogView.findViewById<ImageView>(R.id.newsDetailImage)
        if (!news.imageUrl.isNullOrBlank()) {
            imageView?.visibility = View.VISIBLE
            Glide.with(requireContext())
                .load(news.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.color.gray_200)
                .error(R.color.gray_200)
                .centerCrop()
                .into(imageView)
        } else {
            imageView?.visibility = View.GONE
        }
        
        // 設置摘要
        val summaryView = dialogView.findViewById<TextView>(R.id.newsDetailSummary)
        if (!news.summary.isNullOrBlank()) {
            summaryView?.text = news.summary
            summaryView?.visibility = View.VISIBLE
        } else {
            summaryView?.visibility = View.GONE
        }
        
        // 設置在瀏覽器中打開按鈕
        val openButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnOpenInBrowser)
        if (!news.url.isNullOrBlank()) {
            openButton?.visibility = View.VISIBLE
            openButton?.setOnClickListener {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(news.url))
                    startActivity(intent)
                } catch (e: Exception) {
                    showToast(getString(R.string.cannot_open_link))
                }
            }
        } else {
            openButton?.visibility = View.GONE
        }
        
        // 創建對話框
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        // 設置關閉按鈕
        dialogView.findViewById<ImageButton>(R.id.btnClose)?.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
        
        // 設置對話框寬度
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    
    /**
     * 顯示Toast消息
     */
    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        rootView = null
    }
}
