package com.youthcareerguide.app.ui.ai_assistant

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.R
import com.youthcareerguide.app.ai.chatbot.data.model.AssistantType
import com.youthcareerguide.app.databinding.ActivityAiChatBinding
import com.youthcareerguide.app.ui.ai_assistant.adapter.ChatMessageAdapter
import com.youthcareerguide.app.ui.ai_assistant.data.ChatMessage
import com.youthcareerguide.app.ui.ai_assistant.utils.UniversityLinkHelper
import com.youthcareerguide.app.ui.ai_assistant.viewmodel.AiChatViewModel
// import com.youthcareerguide.feature.university.UniversityDetailActivity // TODO: 待實現
import kotlinx.coroutines.launch

/**
 * AI 聊天對話 Activity
 * 連接到導入的 AI 服務（IntelligentQAService, PriorityResponseService）
 * 
 * 🎭 支持四種人設：
 * - university → EDUCATION (升學諮詢)
 * - interview → INTERVIEW (模擬面試)
 * - career_planning → CAREER (職涯規劃)
 * - career → PSYCHOLOGY (心理輔導)
 */
class AiChatActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAiChatBinding
    private val viewModel: AiChatViewModel by viewModels()
    private lateinit var chatAdapter: ChatMessageAdapter
    
    /** 🎭 當前助手類型 */
    private lateinit var assistantType: AssistantType
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 🎭 解析助手類型
        val chatType = intent.getStringExtra("chat_type")
        assistantType = AssistantType.fromChatType(chatType)
        android.util.Log.d("AiChatActivity", "🎭 助手類型: ${assistantType.name} (chat_type: $chatType)")
        
        // 🎭 設置 ViewModel 的助手類型
        viewModel.setAssistantType(assistantType)
        
        setupToolbar()
        setupRecyclerView()
        setupInputField()
        setupQuickScenarios()  // 🆕 設置場景快捷按鈕
        observeViewModel()
        
        // 🆕 加載大學名稱映射（用於可點擊鏈接）
        loadUniversityMap()
        
        // 發送歡迎消息
        sendWelcomeMessage()
    }
    
    private fun setupToolbar() {
        // 🎯 使用 APEX 統一 Header
        binding.commonHeader.apply {
            // 顯示返回按鈕
            findViewById<android.widget.ImageButton>(R.id.btnHeaderBack)?.apply {
                visibility = android.view.View.VISIBLE
                setOnClickListener { finish() }
            }
            // 🎭 根據助手類型設置標題
            val title = "${assistantType.iconEmoji} ${assistantType.displayNameZhTw}"
            findViewById<android.widget.TextView>(R.id.tvHeaderTitle)?.text = title
        }
    }
    
    private fun setupRecyclerView() {
        chatAdapter = ChatMessageAdapter(
            onUniversityClick = { universityId, universityName ->
                handleUniversityClick(universityId, universityName)
            }
        )
        binding.recyclerViewChat.apply {
            layoutManager = LinearLayoutManager(this@AiChatActivity).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }
    }
    
    private fun setupInputField() {
        // 發送按鈕點擊
        binding.btnSend.setOnClickListener {
            sendMessage()
        }
        
        // 鍵盤發送
        binding.etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
        
        // 監聽輸入變化，控制發送按鈕
        binding.etMessage.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.btnSend.isEnabled = !s.isNullOrBlank()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }
    
    /**
     * 🆕 設置快速場景選擇按鈕
     * 根據助手類型顯示不同的場景選項
     */
    private fun setupQuickScenarios() {
        when (assistantType) {
            AssistantType.PSYCHOLOGY -> {
                // 職業建議：顯示 6 個職場場景
                showCareerScenarios()
            }
            AssistantType.CAREER -> {
                // 職涯規劃：顯示引導問題
                showCareerPlanningQuestions()
            }
            else -> {
                // 其他類型：隱藏快速建議
                binding.quickSuggestionsContainer.visibility = View.GONE
            }
        }
    }
    
    /**
     * 顯示職業建議的 6 個場景選項
     */
    private fun showCareerScenarios() {
        val scenarios = listOf(
            "💰 薪資談判",
            "🤝 職場人際",
            "🔄 轉行焦慮",
            "😰 工作壓力",
            "📈 職業發展",
            "🚪 離職決策"
        )
        
        binding.quickSuggestionsContainer.visibility = View.VISIBLE
        val container = binding.quickSuggestionsContainer.getChildAt(1) as android.widget.LinearLayout
        container.removeAllViews()
        
        scenarios.forEach { scenario ->
            val chip = com.google.android.material.chip.Chip(this).apply {
                text = scenario
                setChipBackgroundColorResource(R.color.apex_input_background)
                chipStrokeWidth = 0f
                setTextColor(getColor(R.color.apex_text_primary))
                setOnClickListener {
                    // 點擊場景後發送消息
                    val message = "我想諮詢關於${scenario.substring(2)}的問題"
                    binding.etMessage.setText(message)
                    sendMessage()
                    // 發送後隱藏場景選項
                    binding.quickSuggestionsContainer.visibility = View.GONE
                }
            }
            container.addView(chip)
            
            // 添加間距
            if (scenario != scenarios.last()) {
                val space = android.widget.Space(this).apply {
                    layoutParams = android.widget.LinearLayout.LayoutParams(
                        resources.getDimensionPixelSize(R.dimen.spacing_sm),
                        1
                    )
                }
                container.addView(space)
            }
        }
    }
    
    /**
     * 顯示職涯規劃的引導問題
     */
    private fun showCareerPlanningQuestions() {
        val questions = listOf(
            "💰 收入目標",
            "⚖️ 工作平衡",
            "💪 個人優勢"
        )
        
        binding.quickSuggestionsContainer.visibility = View.VISIBLE
        val container = binding.quickSuggestionsContainer.getChildAt(1) as android.widget.LinearLayout
        container.removeAllViews()
        
        questions.forEach { question ->
            val chip = com.google.android.material.chip.Chip(this).apply {
                text = question
                setChipBackgroundColorResource(R.color.apex_input_background)
                chipStrokeWidth = 0f
                setTextColor(getColor(R.color.apex_text_primary))
                setOnClickListener {
                    // 點擊問題後提示用戶回答
                    val prompt = when (question) {
                        "💰 收入目標" -> "我希望5年後達到的收入水平是："
                        "⚖️ 工作平衡" -> "關於工作與生活平衡，我的想法是："
                        "💪 個人優勢" -> "我認為自己最大的優勢是："
                        else -> ""
                    }
                    binding.etMessage.setText(prompt)
                    binding.etMessage.setSelection(prompt.length)
                    binding.etMessage.requestFocus()
                }
            }
            container.addView(chip)
            
            // 添加間距
            if (question != questions.last()) {
                val space = android.widget.Space(this).apply {
                    layoutParams = android.widget.LinearLayout.LayoutParams(
                        resources.getDimensionPixelSize(R.dimen.spacing_sm),
                        1
                    )
                }
                container.addView(space)
            }
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.chatMessages.collect { messages ->
                chatAdapter.submitList(messages)
                if (messages.isNotEmpty()) {
                    binding.recyclerViewChat.smoothScrollToPosition(messages.size - 1)
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.lottieAiThinking.visibility = if (isLoading) View.VISIBLE else View.GONE
                binding.etMessage.isEnabled = !isLoading
                binding.btnSend.isEnabled = !isLoading && !binding.etMessage.text.isNullOrBlank()
            }
        }
        
        lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    showToast("錯誤: $it")
                }
            }
        }
    }
    
    private fun sendWelcomeMessage() {
        viewModel.sendWelcomeMessage()
    }
    
    private fun sendMessage() {
        val message = binding.etMessage.text.toString().trim()
        if (message.isNotBlank()) {
            viewModel.sendMessage(message)
            binding.etMessage.text.clear()
            
            // 隱藏鍵盤
            val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(binding.etMessage.windowToken, 0)
        }
    }
    
    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }
    
    /**
     * 🆕 加載大學名稱映射
     */
    private fun loadUniversityMap() {
        lifecycleScope.launch {
            try {
                val firestore = FirebaseFirestore.getInstance()
                UniversityLinkHelper.loadUniversityMap(firestore)
                android.util.Log.d("AiChatActivity", "✅ 大學名稱映射加載完成，AI 回復中的大學名稱可點擊")
            } catch (e: Exception) {
                android.util.Log.e("AiChatActivity", "❌ 加載大學名稱映射失敗", e)
            }
        }
    }
    
    /**
     * 🆕 處理大學點擊事件
     * 導航到大學詳情頁面
     */
    private fun handleUniversityClick(universityId: String, universityName: String) {
        android.util.Log.d("AiChatActivity", "🎯 用戶點擊大學: $universityName (ID: $universityId)")
        
        // 啟動大學詳情頁面
        val intent = Intent(this, com.youthcareerguide.app.ui.university.UniversityDetailActivity::class.java).apply {
            putExtra("universityId", universityId)
            putExtra("universityName", universityName)
        }
        startActivity(intent)
    }
}

