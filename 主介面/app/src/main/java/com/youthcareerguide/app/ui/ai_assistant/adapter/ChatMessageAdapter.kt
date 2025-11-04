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
                binding.cardUserMessage.visibility = View.VISIBLE
                binding.cardAiMessage.visibility = View.GONE
                
                binding.tvUserMessage.text = message.text
                binding.tvUserTime.text = timeFormat.format(message.timestamp)
            } else {
                // AI 消息（左側）
                binding.cardUserMessage.visibility = View.GONE
                binding.cardAiMessage.visibility = View.VISIBLE
                
                // 🆕 將大學名稱轉換為可點擊的鏈接
                val messageText = if (UniversityLinkHelper.containsUniversityNames(message.text)) {
                    android.util.Log.d("ChatMessageAdapter", "✅ 發現大學名稱，轉換為可點擊鏈接")
                    UniversityLinkHelper.makeUniversityNamesClickable(message.text, onUniversityClick)
                } else {
                    message.text
                }
                
                binding.tvAiMessage.text = messageText
                // 🆕 啟用點擊功能
                binding.tvAiMessage.movementMethod = LinkMovementMethod.getInstance()
                binding.tvAiTime.text = timeFormat.format(message.timestamp)
                
                // 錯誤消息特殊樣式
                if (message.isError) {
                    binding.cardAiMessage.setCardBackgroundColor(
                        binding.root.context.getColor(R.color.error_light)
                    )
                    binding.tvAiMessage.setTextColor(
                        binding.root.context.getColor(R.color.error)
                    )
                } else {
                    binding.cardAiMessage.setCardBackgroundColor(
                        binding.root.context.getColor(R.color.ai_message_background)
                    )
                    binding.tvAiMessage.setTextColor(
                        binding.root.context.getColor(R.color.text_primary)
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

