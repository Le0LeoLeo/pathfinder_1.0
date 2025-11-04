package com.youthcareerguide.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.FragmentHomeBinding
import com.youthcareerguide.app.ui.home.adapter.RecentActivityAdapter
import com.youthcareerguide.app.ui.home.adapter.QuickActionAdapter
import com.youthcareerguide.app.ui.home.data.RecentActivity
import com.youthcareerguide.app.ui.home.data.QuickAction
import com.youthcareerguide.app.ui.home.viewmodel.HomeViewModel
import com.youthcareerguide.app.ui.home.service.StatisticsService
import com.youthcareerguide.app.ui.home.service.DailyTipService
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager

/**
 * 首頁 Fragment - 整合功能模組
 */
class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding ?: throw IllegalStateException("Fragment binding is null. Make sure to call this method after onCreateView and before onDestroyView.")
    
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var quickActionAdapter: QuickActionAdapter
    private lateinit var recentActivityAdapter: RecentActivityAdapter
    private lateinit var statisticsService: StatisticsService
    private lateinit var dailyTipService: DailyTipService
    private lateinit var userProfileManager: UserProfileManager
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()
        loadData()
    }
    
    private fun setupViewModel() {
        // 初始化 UserRepository
        val database = com.youthcareerguide.core.data.database.AppDatabase.getDatabase(requireContext())
        val userRepository = com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl(database.userDao())
        
        // 創建 HomeViewModel 並傳入 UserRepository 和 Context
        homeViewModel = HomeViewModel(userRepository, requireContext())
        
        statisticsService = StatisticsService(requireContext())
        dailyTipService = DailyTipService(requireContext())
        userProfileManager = UserProfileManager(requireContext())
    }
    
    private fun setupRecyclerViews() {
        // 快速功能 RecyclerView
        quickActionAdapter = QuickActionAdapter { quickAction ->
            when (quickAction.id) {
                "1" -> findNavController().navigate(R.id.action_home_to_interview)
                "2" -> findNavController().navigate(R.id.action_home_to_resume)
                "3" -> findNavController().navigate(R.id.action_home_to_ai_assistant)
                "4" -> findNavController().navigate(R.id.action_home_to_university)
            }
        }
        
        binding.recyclerViewQuickActions.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = quickActionAdapter
        }
        
        // 最新動態 RecyclerView
        recentActivityAdapter = RecentActivityAdapter()
        binding.recyclerViewRecentActivity.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recentActivityAdapter
        }
    }
    
    private fun setupClickListeners() {
        // 保持原有的按鈕點擊事件作為備用
        binding.btnInterviewTest.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_interview)
        }
        
        
        binding.btnAiAssistant.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_ai_assistant)
        }
        
        binding.btnUniversityData.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_university)
        }
        
        // 刷新按鈕
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadData()
            refreshDailyTip()
        }
        
        // 設定按鈕
        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_settings)
        }
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.uiState.collect { uiState ->
                binding.swipeRefreshLayout.isRefreshing = uiState.isLoading
                
                uiState.error?.let { error ->
                    // 顯示錯誤訊息
                    binding.textViewError.text = error
                    binding.textViewError.visibility = View.VISIBLE
                } ?: run {
                    binding.textViewError.visibility = View.GONE
                }
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            homeViewModel.user.collect { user ->
                user?.let {
                    updateUserInfo(it)
                }
            }
        }
    }
    
    private fun loadData() {
        homeViewModel.refresh()
        loadQuickActions()
        loadRecentActivities()
        loadStatistics()
        loadDailyTip()
        updateDateDisplay()
        
        // 從註冊表更新歡迎信息
        updateWelcomeFromRegistry()
    }
    
    /**
     * 更新日期显示 (基于 XML 设计规范)
     */
    private fun updateDateDisplay() {
        val calendar = java.util.Calendar.getInstance()
        val dateFormat = SimpleDateFormat("M月d日 E", java.util.Locale.TRADITIONAL_CHINESE)
        val dateString = dateFormat.format(calendar.time)
        binding.textViewDate.text = dateString
    }
    
    private fun loadQuickActions() {
        // 基于 XML 设计规范的快速功能数据 - 使用字符串资源
        val quickActions = listOf(
            QuickAction(
                id = "1",
                name = getString(R.string.quick_action_interview),
                iconEmoji = getString(R.string.emoji_interview),
                iconColor = getString(R.string.color_interview_bg),
                linkUrl = "/interview/test"
            ),
            QuickAction(
                id = "2",
                name = getString(R.string.quick_action_resume),
                iconEmoji = getString(R.string.emoji_resume),
                iconColor = getString(R.string.color_resume_bg),
                linkUrl = "/resume/edit"
            ),
            QuickAction(
                id = "3",
                name = getString(R.string.quick_action_ai),
                iconEmoji = getString(R.string.emoji_ai),
                iconColor = getString(R.string.color_ai_bg),
                linkUrl = "/ai/assistant"
            ),
            QuickAction(
                id = "4",
                name = getString(R.string.quick_action_university),
                iconEmoji = getString(R.string.emoji_university),
                iconColor = getString(R.string.color_university_bg),
                linkUrl = "/university/data"
            )
        )
        quickActionAdapter.submitList(quickActions)
    }
    
    private fun loadRecentActivities() {
        // 基于 XML 设计规范的最新动态数据 - 使用字符串资源
        val activities = listOf(
            RecentActivity(
                id = "a1",
                type = "test_completion",
                mainText = getString(R.string.activity_interview_complete),
                subText = getString(R.string.activity_interview_detail),
                iconEmoji = getString(R.string.emoji_web),
                lastActivityDaysAgo = 0
            ),
            RecentActivity(
                id = "a2",
                type = "data_browsing",
                mainText = getString(R.string.activity_university_browse),
                subText = getString(R.string.activity_university_detail),
                iconEmoji = getString(R.string.emoji_book),
                lastActivityDaysAgo = 1
            ),
            RecentActivity(
                id = "a3",
                type = "resume_update",
                mainText = getString(R.string.activity_resume_update),
                subText = getString(R.string.activity_resume_detail),
                iconEmoji = getString(R.string.emoji_edit),
                lastActivityDaysAgo = 3
            )
        )
        recentActivityAdapter.submitList(activities)
    }
    
    private fun updateUserInfo(user: com.youthcareerguide.core.data.model.User) {
        // 優先從註冊表獲取用戶姓名，如果沒有則使用數據庫中的姓名
        val userName = userProfileManager.getUserNameOrDefault(user.name)
        binding.textViewWelcome.text = "歡迎回來，${userName}！"
        binding.textViewSubtitle.text = "準備好探索你的職涯道路了嗎？"
    }
    
    /**
     * 更新歡迎信息（僅使用註冊表中的姓名）
     */
    private fun updateWelcomeFromRegistry() {
        val userName = userProfileManager.getUserNameOrDefault("用戶")
        binding.textViewWelcome.text = "歡迎回來，${userName}！"
        binding.textViewSubtitle.text = "準備好探索你的職涯道路了嗎？"
    }
    
    /**
     * 加載統計數據
     */
    private fun loadStatistics() {
        // 檢查 binding 是否可用
        if (_binding == null) {
            android.util.Log.w("HomeFragment", "Binding is null, skipping statistics load")
            return
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val statistics = statisticsService.getAllStatistics()
                
                // 再次檢查 binding 是否仍然可用
                if (_binding == null) {
                    android.util.Log.w("HomeFragment", "Binding became null during statistics load")
                    return@launch
                }
                
                // 更新面試次數
                binding.interviewCount.text = statistics.interviewCount.toString()
                
                // 更新面試分數平均值
                binding.averageScore.text = if (statistics.averageScore > 0) {
                    "${statistics.averageScore}分"
                } else {
                    "0分"
                }
                
                // 更新使用天數
                binding.studyDays.text = statistics.usageDays.toString()
                
                android.util.Log.d("HomeFragment", "統計數據加載成功: 面試${statistics.interviewCount}次, 平均分數${statistics.averageScore}分, 使用${statistics.usageDays}天")
                
                
            } catch (e: kotlinx.coroutines.CancellationException) {
                android.util.Log.w("HomeFragment", "統計數據加載被取消: ${e.message}")
                // 協程被取消時不需要設置默認值，因為 Fragment 可能已經被銷毀
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "加載統計數據失敗: ${e.message}")
                
                // 檢查 binding 是否仍然可用
                if (_binding == null) {
                    android.util.Log.w("HomeFragment", "Binding is null, cannot set default values")
                    return@launch
                }
                
                // 設置默認值
                binding.interviewCount.text = "0"
                binding.averageScore.text = "0分"
                binding.studyDays.text = "1"
            }
        }
    }
    
    /**
     * 加載每日小貼士
     */
    private fun loadDailyTip() {
        // 檢查 binding 是否可用
        if (_binding == null) {
            android.util.Log.w("HomeFragment", "Binding is null, skipping daily tip load")
            return
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // 先顯示緩存的小貼士（如果有的話）
                val cachedTip = dailyTipService.getCachedTip()
                if (!cachedTip.isNullOrEmpty()) {
                    binding.dailyTipText.text = cachedTip
                    android.util.Log.d("HomeFragment", "顯示緩存的小貼士: $cachedTip")
                } else {
                    // 如果沒有緩存，顯示加載狀態
                    binding.dailyTipText.text = "正在生成今日小貼士..."
                }
                
                // 嘗試獲取今日小貼士
                val result = dailyTipService.getTodayTip()
                
                // 再次檢查 binding 是否仍然可用
                if (_binding == null) {
                    android.util.Log.w("HomeFragment", "Binding became null during daily tip load")
                    return@launch
                }
                
                result.onSuccess { tip ->
                    binding.dailyTipText.text = tip
                    android.util.Log.d("HomeFragment", "小貼士加載成功: $tip")
                }.onFailure { error ->
                    android.util.Log.e("HomeFragment", "小貼士加載失敗: ${error.message}")
                    // 保持當前顯示的內容（緩存或默認）
                }
                
            } catch (e: kotlinx.coroutines.CancellationException) {
                android.util.Log.w("HomeFragment", "小貼士加載被取消: ${e.message}")
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "小貼士加載異常: ${e.message}")
                
                // 檢查 binding 是否仍然可用
                if (_binding == null) {
                    android.util.Log.w("HomeFragment", "Binding is null, cannot set default tip")
                    return@launch
                }
                
                // 設置默認小貼士
                binding.dailyTipText.text = "面試時保持自信，展現你的學習能力和解決問題的思維。"
            }
        }
    }
    
    /**
     * 刷新每日小貼士（強制生成新的）
     */
    private fun refreshDailyTip() {
        // 檢查 binding 是否可用
        if (_binding == null) {
            android.util.Log.w("HomeFragment", "Binding is null, skipping daily tip refresh")
            return
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                android.util.Log.d("HomeFragment", "開始刷新小貼士")
                
                // 顯示加載狀態
                binding.dailyTipText.text = "正在生成新的小貼士..."
                
                val result = dailyTipService.refreshTip()
                
                // 再次檢查 binding 是否仍然可用
                if (_binding == null) {
                    android.util.Log.w("HomeFragment", "Binding became null during daily tip refresh")
                    return@launch
                }
                
                result.onSuccess { tip ->
                    binding.dailyTipText.text = tip
                    android.util.Log.d("HomeFragment", "小貼士刷新成功: $tip")
                }.onFailure { error ->
                    android.util.Log.e("HomeFragment", "小貼士刷新失敗: ${error.message}")
                    // 刷新失敗時保持當前內容
                }
                
            } catch (e: kotlinx.coroutines.CancellationException) {
                android.util.Log.w("HomeFragment", "小貼士刷新被取消: ${e.message}")
            } catch (e: Exception) {
                android.util.Log.e("HomeFragment", "小貼士刷新異常: ${e.message}")
            }
        }
    }
    
    private fun getTimeAgo(timeInMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timeInMillis
        
        return when {
            diff < 60 * 1000 -> "剛剛"
            diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} 分鐘前"
            diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} 小時前"
            else -> "${diff / (24 * 60 * 60 * 1000)} 天前"
        }
    }
    
    /**
     * 生成更具體的時間描述
     */
    private fun getActivityTimeDescription(activityTitle: String, timeInMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timeInMillis
        val days = diff / (24 * 60 * 60 * 1000)
        
        return when (activityTitle) {
            "完成面試測試" -> "上次完成面試測試的日數: $days 天"
            "瀏覽大學資料" -> "上次瀏覽大學資料的日數: $days 天"
            else -> getTimeAgo(timeInMillis)
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
