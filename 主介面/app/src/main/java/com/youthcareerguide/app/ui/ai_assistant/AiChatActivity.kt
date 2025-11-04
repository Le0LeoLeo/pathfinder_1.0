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
 */
class AiChatActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAiChatBinding
    private val viewModel: AiChatViewModel by viewModels()
    private lateinit var chatAdapter: ChatMessageAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupInputField()
        observeViewModel()
        
        // 🆕 加載大學名稱映射（用於可點擊鏈接）
        loadUniversityMap()
        
        // 發送歡迎消息
        sendWelcomeMessage()
    }
    
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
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
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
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
     */
    private fun handleUniversityClick(universityId: String, universityName: String) {
        android.util.Log.d("AiChatActivity", "🎯 用戶點擊大學: $universityName (ID: $universityId)")
        
        // 顯示提示
        // TODO: 實現大學詳情頁面
        Toast.makeText(this, "大學詳情功能開發中：$universityName", Toast.LENGTH_SHORT).show()
        
        // 啟動大學詳情頁面（待實現）
        // val intent = Intent(this, UniversityDetailActivity::class.java).apply {
        //     putExtra("universityId", universityId)
        //     putExtra("universityName", universityName)
        // }
        // startActivity(intent)
    }
}

