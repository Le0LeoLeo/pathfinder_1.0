package com.youthcareerguide.app.ui.ai_assistant

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.google.android.material.transition.MaterialFadeThrough
import com.youthcareerguide.app.R
// 🎬 APEX Motion System
import com.youthcareerguide.app.animation.applyCardBounceAnimation
import com.youthcareerguide.app.animation.slideInFromBottom
import com.youthcareerguide.app.animation.fadeIn

/**
 * AI 助手 Fragment - 整合功能模組
 * 使用新UI布局，集成AI助手功能
 * 
 * 🎬 動畫效果:
 * - 頁面進場: 標題淡入 + 卡片交錯滑入
 * - 卡片互動: 按壓縮放反饋
 */
class AiAssistantFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 🎬 Fragment 轉場動畫
        enterTransition = MaterialFadeThrough().apply {
            duration = 300L
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_ai_assistant, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAIAssistant(view)
        
        // 🎬 執行進場動畫
        animatePageEntrance(view)
    }
    
    /**
     * 🎬 頁面進場動畫 - 卡片交錯滑入效果
     */
    private fun animatePageEntrance(view: View) {
        // 找到 ScrollView 內的 LinearLayout 容器
        val scrollView = view as? ScrollView
        val container = scrollView?.getChildAt(0) as? LinearLayout
        
        if (container != null) {
            // 標題區塊淡入
            container.getChildAt(0)?.fadeIn(duration = 350, startDelay = 50)
            
            // 卡片依序從底部滑入
            val cardCareer = view.findViewById<CardView>(R.id.cardCareer)
            val cardInterview = view.findViewById<CardView>(R.id.cardInterview)
            val cardUniversity = view.findViewById<CardView>(R.id.cardUniversity)
            val cardCareerPlanning = view.findViewById<CardView>(R.id.cardCareerPlanning)
            
            cardCareer?.slideInFromBottom(duration = 400, startDelay = 100)
            cardInterview?.slideInFromBottom(duration = 400, startDelay = 150)
            cardUniversity?.slideInFromBottom(duration = 400, startDelay = 200)
            cardCareerPlanning?.slideInFromBottom(duration = 400, startDelay = 250)
        }
    }
    
    private fun setupAIAssistant(view: View) {
        val cardCareer = view.findViewById<CardView>(R.id.cardCareer)
        val cardInterview = view.findViewById<CardView>(R.id.cardInterview)
        val cardUniversity = view.findViewById<CardView>(R.id.cardUniversity)
        val cardCareerPlanning = view.findViewById<CardView>(R.id.cardCareerPlanning)
        
        // 🎬 為所有卡片添加按壓縮放動畫
        cardCareer?.applyCardBounceAnimation()
        cardInterview?.applyCardBounceAnimation()
        cardUniversity?.applyCardBounceAnimation()
        cardCareerPlanning?.applyCardBounceAnimation()
        
        // 心理輔導
        cardCareer?.setOnClickListener {
            startAiChat("career")
        }
        
        // 面試準備
        cardInterview?.setOnClickListener {
            startAiChat("interview")
        }
        
        // 大學選擇
        cardUniversity?.setOnClickListener {
            startAiChat("university")
        }
        
        // 職涯規劃
        cardCareerPlanning?.setOnClickListener {
            startAiChat("career_planning")
        }
    }
    
    private fun startAiChat(chatType: String) {
        // 使用Compose版本的AI聊天界面
        val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
            putExtra("chat_type", chatType)
        }
        startActivity(intent)
    }
}
