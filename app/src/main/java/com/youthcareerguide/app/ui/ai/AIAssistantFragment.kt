package com.youthcareerguide.app.ui.ai

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.ui.ai_assistant.AiChatComposeActivity
import com.youthcareerguide.core.data.session.UserModeManagerObject
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.feature.home.HomeViewModel
import com.youthcareerguide.feature.home.DashboardData
import com.youthcareerguide.feature.home.InspirationCard
import com.youthcareerguide.feature.home.InspirationType
import com.youthcareerguide.app.ui.ai.DiscoveryFlowScreen
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * AI助手Fragment
 * 使用新UI布局，集成AI助手功能
 * 包含模式切换功能：冲刺模式（仪表板）和探索模式（发现流）
 */
@AndroidEntryPoint
class AIAssistantFragment : Fragment() {

    private val homeViewModel: HomeViewModel by viewModels()
    private var currentModeContentView: View? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // 使用新UI布局文件
        return inflater.inflate(R.layout.fragment_ai_assistant, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAIAssistant(view)
        
        // 🆕 監聽用戶模式變化，動態切換 UI
        observeUserMode(view)
        
        // 🆕 立即根據當前模式顯示內容（不等待 Flow 發出值）
        val currentMode = UserModeManagerObject.getUserMode(requireContext())
        updateUIForMode(view, currentMode)
    }
    
    private fun setupAIAssistant(view: View) {
        // 心理輔導（職業建議）- 顯示場景選擇
        view.findViewById<CardView>(R.id.cardCareer)?.setOnClickListener {
            val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
                putExtra("chat_type", "career")
                putExtra("show_scenarios", true)  // 顯示職場場景選擇
            }
            startActivity(intent)
        }
        
        // 面試準備
        view.findViewById<CardView>(R.id.cardInterview)?.setOnClickListener {
            startAiChat("interview")
        }
        
        // 大學選擇
        view.findViewById<CardView>(R.id.cardUniversity)?.setOnClickListener {
            startAiChat("university")
        }
        
        // 職涯規劃 - 啟用結構化輸出
        view.findViewById<CardView>(R.id.cardCareerPlanning)?.setOnClickListener {
            val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
                putExtra("chat_type", "career_planning")
                putExtra("structured_output", true)  // 啟用結構化輸出
            }
            startActivity(intent)
        }
    }
    
    /**
     * 🆕 監聽用戶模式變化，根據模式顯示不同的內容
     */
    private fun observeUserMode(view: View) {
        viewLifecycleOwner.lifecycleScope.launch {
            UserModeManagerObject.observeMode(requireContext()).collectLatest { mode ->
                android.util.Log.d("AIAssistantFragment", "🔄 用戶模式已切換: ${mode.displayName}")
                updateUIForMode(view, mode)
            }
        }
    }
    
    /**
     * 🆕 根據用戶模式更新 UI
     */
    private fun updateUIForMode(view: View, mode: UserMode) {
        val modeContentContainer = view.findViewById<ViewGroup>(R.id.modeContentContainer)
        
        if (modeContentContainer == null) {
            android.util.Log.e("AIAssistantFragment", "❌ 找不到 modeContentContainer")
            return
        }
        
        // 移除舊的模式內容（如果存在）
        currentModeContentView?.let {
            modeContentContainer.removeView(it)
            currentModeContentView = null
        }
        
        when (mode) {
            UserMode.SPRINT -> {
                // 衝刺模式：顯示儀表板
                val dashboardView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.layout_dashboard_sprint, modeContentContainer, false)
                modeContentContainer.addView(dashboardView)
                currentModeContentView = dashboardView
                
                // 觀察儀表板數據並更新 UI
                viewLifecycleOwner.lifecycleScope.launch {
                    homeViewModel.dashboardData.collectLatest { dashboardData ->
                        if (dashboardData != null && currentModeContentView == dashboardView) {
                            updateDashboardUI(dashboardView, dashboardData)
                        }
                    }
                }
                
                android.util.Log.d("AIAssistantFragment", "🚀 顯示衝刺模式 UI（儀表板）")
            }
            UserMode.EXPLORE -> {
                // 探索模式：顯示發現流內容（使用 Compose）
                val composeView = ComposeView(requireContext()).apply {
                    setViewCompositionStrategy(
                        ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
                    )
                    // 🔧 修復：設置明確的布局參數，避免無限高度約束
                    layoutParams = android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setContent {
                        com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme {
                            DiscoveryFlowScreen(
                                viewModel = homeViewModel,
                                onCardClick = { card ->
                                    android.util.Log.d("AIAssistantFragment", "點擊發現流卡片: ${card.title}")
                                    // 打開詳情頁面
                                    DiscoveryDetailActivity.start(requireActivity(), card)
                                }
                            )
                        }
                    }
                }
                modeContentContainer.addView(composeView)
                currentModeContentView = composeView
                
                android.util.Log.d("AIAssistantFragment", "🧭 顯示探索模式 UI（發現流 Compose）")
            }
        }
    }
    
    /**
     * 更新儀表板 UI
     */
    private fun updateDashboardUI(dashboardView: View, data: DashboardData) {
        // 更新目標達成率
        val rateText = dashboardView.findViewById<TextView>(R.id.goalCompletionRateText)
        val progressBar = dashboardView.findViewById<android.widget.ProgressBar>(R.id.goalProgressBar)
        val ratePercent = (data.goalCompletionRate * 100).toInt()
        rateText?.text = "${ratePercent}%"
        progressBar?.progress = ratePercent
        
        // 更新待辦事項
        val tasksContainer = dashboardView.findViewById<LinearLayout>(R.id.pendingTasksContainer)
        tasksContainer?.removeAllViews()
        data.pendingTasks.forEach { task ->
            val taskView = TextView(requireContext()).apply {
                text = "• $task"
                textSize = 14f
                setTextColor(resources.getColor(R.color.gray_600, null))
                setPadding(0, 8, 0, 8)
            }
            tasksContainer?.addView(taskView)
        }
        
        // 更新面試倒數
        val countdownText = dashboardView.findViewById<TextView>(R.id.interviewCountdownText)
        countdownText?.text = "${data.interviewCountdown} 天"
        
        // 更新成就
        val achievementsContainer = dashboardView.findViewById<LinearLayout>(R.id.achievementsContainer)
        achievementsContainer?.removeAllViews()
        data.recentAchievements.take(2).forEach { achievement ->
            val achievementView = TextView(requireContext()).apply {
                text = "🏆 $achievement"
                textSize = 12f
                setTextColor(resources.getColor(R.color.gray_600, null))
                setPadding(0, 4, 0, 4)
            }
            achievementsContainer?.addView(achievementView)
        }
    }
    
    private fun startAiChat(chatType: String) {
        // 使用 Compose 版本的 AI 聊天界面（帶側邊欄歷史記錄功能）
        val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
            putExtra("chat_type", chatType)
        }
        startActivity(intent)
    }
}

