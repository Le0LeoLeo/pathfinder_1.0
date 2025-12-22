package com.youthcareerguide.app.ui.ai_assistant.adapter

import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ItemChatMessageBinding
import com.youthcareerguide.app.ui.ai_assistant.data.ChatMessage
import com.youthcareerguide.app.ui.ai_assistant.utils.UniversityLinkHelper
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 聊天消息 Adapter
 * 支持大學名稱可點擊跳轉
 */
class ChatMessageAdapter(
    private val onUniversityClick: (String, String) -> Unit = { _, _ -> }  // (universityId, universityName) -> Unit
) : ListAdapter<ChatMessage, ChatMessageAdapter.ChatMessageViewHolder>(ChatMessageDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatMessageViewHolder {
        val binding = ItemChatMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatMessageViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ChatMessageViewHolder, position: Int) {
        holder.bind(getItem(position), onUniversityClick)
    }
    
    class ChatMessageViewHolder(
        private val binding: ItemChatMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        
        fun bind(
            message: ChatMessage,
            onUniversityClick: (String, String) -> Unit
        ) {
            if (message.isFromUser) {
                // 用戶消息（右側）
                binding.userMessageContainer.visibility = View.VISIBLE
                binding.aiMessageContainer.visibility = View.GONE
                
                // 確保背景透明
                binding.userMessageContainer.setBackgroundColor(
                    android.graphics.Color.TRANSPARENT
                )
                binding.userBubbleContent.setBackgroundColor(
                    android.graphics.Color.TRANSPARENT
                )
                
                binding.tvUserMessage.text = message.text
                binding.tvUserTime.text = timeFormat.format(message.timestamp)
            } else {
                // AI 消息（左側）
                binding.userMessageContainer.visibility = View.GONE
                binding.aiMessageContainer.visibility = View.VISIBLE
                
                // 🆕 將大學名稱轉換為可點擊的鏈接
                val containsUniversity = UniversityLinkHelper.containsUniversityNames(message.text)
                android.util.Log.d("ChatMessageAdapter", "📝 消息: ${message.text.take(50)}... 包含大學: $containsUniversity")
                
                val messageText = if (containsUniversity) {
                    android.util.Log.d("ChatMessageAdapter", "✅ 發現大學名稱，轉換為可點擊鏈接")
                    val spannable = UniversityLinkHelper.makeUniversityNamesClickable(message.text, onUniversityClick)
                    android.util.Log.d("ChatMessageAdapter", "✅ Spannable 創建完成，spans數量: ${spannable.getSpans(0, spannable.length, Any::class.java).size}")
                    spannable
                } else {
                    message.text
                }
                
                binding.tvAiMessage.text = messageText
                // 🆕 啟用點擊功能 - 必須在設置 text 之後設置
                binding.tvAiMessage.movementMethod = LinkMovementMethod.getInstance()
                // 確保 TextView 可以獲取焦點並接收點擊事件
                binding.tvAiMessage.isClickable = true
                binding.tvAiMessage.isFocusable = true
                binding.tvAiTime.text = timeFormat.format(message.timestamp)
                
                // 錯誤消息特殊樣式
                if (message.isError) {
                    binding.aiMessageContainer.setBackgroundColor(
                        binding.root.context.getColor(R.color.error_light)
                    )
                    binding.aiBubbleContent.setBackgroundColor(
                        binding.root.context.getColor(R.color.error_light)
                    )
                    binding.tvAiMessage.setTextColor(
                        binding.root.context.getColor(R.color.error)
                    )
                } else {
                    // 清除背景色（透明背景）
                    binding.aiMessageContainer.setBackgroundColor(
                        android.graphics.Color.TRANSPARENT
                    )
                    binding.aiBubbleContent.setBackgroundColor(
                        android.graphics.Color.TRANSPARENT
                    )
                    binding.tvAiMessage.setTextColor(
                        binding.root.context.getColor(R.color.white)
                    )
                }
            }
        }
    }
    
    class ChatMessageDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem == newItem
        }
    }
}

