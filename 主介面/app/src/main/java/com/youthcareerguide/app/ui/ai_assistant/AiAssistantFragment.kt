package com.youthcareerguide.app.ui.ai_assistant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.FragmentAiAssistantBinding
import com.youthcareerguide.app.ui.ai_assistant.adapter.AiServiceAdapter
import com.youthcareerguide.app.ui.ai_assistant.data.AiService
import com.youthcareerguide.app.ui.ai_assistant.viewmodel.AiAssistantViewModel
import kotlinx.coroutines.launch

/**
 * AI 助手 Fragment - 整合功能模組
 */
class AiAssistantFragment : Fragment() {
    
    private var _binding: FragmentAiAssistantBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var aiAssistantViewModel: AiAssistantViewModel
    private lateinit var aiServiceAdapter: AiServiceAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiAssistantBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 強制設置背景漸層
        view.setBackgroundResource(R.drawable.background_gradient)
        
        setupViewModel()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        loadAiServices()
    }
    
    private fun setupViewModel() {
        aiAssistantViewModel = ViewModelProvider(this)[AiAssistantViewModel::class.java]
    }
    
    private fun setupRecyclerView() {
        aiServiceAdapter = AiServiceAdapter { aiService ->
            when (aiService.id) {
                "career_advice" -> showCareerAdvice()
                "interview_prep" -> showInterviewPrep()
            }
        }
        
        binding.recyclerViewAiServices.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = aiServiceAdapter
        }
    }
    
    private fun setupClickListeners() {
        // 保持原有的按鈕點擊事件作為備用
        binding.btnCareerAdvice.setOnClickListener {
            showCareerAdvice()
        }
        
        binding.btnInterviewPrep.setOnClickListener {
            showInterviewPrep()
        }
        
        
        // 刷新按鈕
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadAiServices()
        }
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            aiAssistantViewModel.uiState.collect { uiState ->
                binding.swipeRefreshLayout.isRefreshing = uiState.isLoading
                
                uiState.error?.let { error ->
                    showToast("錯誤: $error")
                }
            }
        }
    }
    
    private fun loadAiServices() {
        aiAssistantViewModel.refresh()
        
        val aiServices = listOf(
            AiService(
                id = "career_advice",
                title = "職業建議",
                description = "獲取個性化的職業發展建議",
                iconRes = R.drawable.ic_lightbulb,
                color = R.color.ai_color
            ),
            AiService(
                id = "interview_prep",
                title = "面試準備",
                description = "AI 面試問題練習和建議",
                iconRes = R.drawable.ic_message_circle,
                color = R.color.interview_color
            )
        )
        aiServiceAdapter.submitList(aiServices)
    }
    
    private fun showCareerAdvice() {
        // 啟動 AI 聊天界面
        startActivity(android.content.Intent(requireContext(), AiChatActivity::class.java))
    }
    
    private fun showInterviewPrep() {
        // 啟動 AI 聊天界面（面試模式）
        startActivity(android.content.Intent(requireContext(), AiChatActivity::class.java).apply {
            putExtra("mode", "interview")
        })
    }
    
    
    private fun showToast(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
