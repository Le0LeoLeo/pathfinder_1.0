package com.youthcareerguide.app.ui.ai_assistant.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.model.AssistantTypeDb
import com.youthcareerguide.core.data.model.ChatSessionEntity
import java.text.SimpleDateFormat
import java.util.*

/**
 * 💬 聊天會話列表適配器
 * 
 * 用於側邊欄顯示歷史會話列表
 */
class ChatSessionAdapter(
    private val onSessionClick: (ChatSessionEntity) -> Unit,
    private val onSessionLongClick: (ChatSessionEntity) -> Unit = {}
) : ListAdapter<ChatSessionEntity, ChatSessionAdapter.SessionViewHolder>(SessionDiffCallback()) {
    
    // 當前選中的會話 ID
    private var selectedSessionId: String? = null
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_session, parent, false)
        return SessionViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = getItem(position)
        holder.bind(session, session.id == selectedSessionId)
    }
    
    /**
     * 設置選中的會話
     */
    fun setSelectedSession(sessionId: String?) {
        val oldSelectedId = selectedSessionId
        selectedSessionId = sessionId
        
        // 更新舊選中項
        if (oldSelectedId != null) {
            val oldIndex = currentList.indexOfFirst { it.id == oldSelectedId }
            if (oldIndex >= 0) notifyItemChanged(oldIndex)
        }
        
        // 更新新選中項
        if (sessionId != null) {
            val newIndex = currentList.indexOfFirst { it.id == sessionId }
            if (newIndex >= 0) notifyItemChanged(newIndex)
        }
    }
    
    inner class SessionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardSession: MaterialCardView = itemView.findViewById(R.id.cardSession)
        private val tvTypeIcon: TextView = itemView.findViewById(R.id.tvTypeIcon)
        private val tvSessionTitle: TextView = itemView.findViewById(R.id.tvSessionTitle)
        private val tvPreview: TextView = itemView.findViewById(R.id.tvPreview)
        private val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        private val tvMessageCount: TextView = itemView.findViewById(R.id.tvMessageCount)
        
        fun bind(session: ChatSessionEntity, isSelected: Boolean) {
            // 設置類型圖標
            tvTypeIcon.text = AssistantTypeDb.getIconEmoji(session.assistantType)
            
            // 設置標題
            tvSessionTitle.text = session.title
            
            // 設置預覽
            tvPreview.text = session.lastMessagePreview.ifEmpty { 
                "開始新對話..." 
            }
            
            // 設置時間
            tvTime.text = formatTime(session.updatedAt)
            
            // 設置訊息數量
            if (session.messageCount > 0) {
                tvMessageCount.visibility = View.VISIBLE
                tvMessageCount.text = "${session.messageCount} 條"
            } else {
                tvMessageCount.visibility = View.GONE
            }
            
            // 設置選中狀態
            val context = itemView.context
            if (isSelected) {
                cardSession.setCardBackgroundColor(
                    context.getColor(R.color.apex_primary_light)
                )
            } else {
                cardSession.setCardBackgroundColor(
                    context.getColor(R.color.apex_background)
                )
            }
            
            // 點擊事件
            itemView.setOnClickListener {
                onSessionClick(session)
            }
            
            // 長按事件（用於刪除等操作）
            itemView.setOnLongClickListener {
                onSessionLongClick(session)
                true
            }
        }
        
        /**
         * 格式化時間顯示
         */
        private fun formatTime(timestamp: Long): String {
            val now = System.currentTimeMillis()
            val diff = now - timestamp
            
            return when {
                // 1 分鐘內
                diff < 60_000 -> "剛剛"
                // 1 小時內
                diff < 3600_000 -> "${diff / 60_000} 分鐘前"
                // 今天
                isToday(timestamp) -> {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
                }
                // 昨天
                isYesterday(timestamp) -> "昨天"
                // 本週
                diff < 7 * 24 * 3600_000 -> {
                    val dayNames = arrayOf("日", "一", "二", "三", "四", "五", "六")
                    val calendar = Calendar.getInstance().apply { timeInMillis = timestamp }
                    "週${dayNames[calendar.get(Calendar.DAY_OF_WEEK) - 1]}"
                }
                // 今年
                isThisYear(timestamp) -> {
                    SimpleDateFormat("M月d日", Locale.getDefault()).format(Date(timestamp))
                }
                // 更早
                else -> {
                    SimpleDateFormat("yyyy/M/d", Locale.getDefault()).format(Date(timestamp))
                }
            }
        }
        
        private fun isToday(timestamp: Long): Boolean {
            val now = Calendar.getInstance()
            val time = Calendar.getInstance().apply { timeInMillis = timestamp }
            return now.get(Calendar.YEAR) == time.get(Calendar.YEAR) &&
                   now.get(Calendar.DAY_OF_YEAR) == time.get(Calendar.DAY_OF_YEAR)
        }
        
        private fun isYesterday(timestamp: Long): Boolean {
            val now = Calendar.getInstance()
            val time = Calendar.getInstance().apply { timeInMillis = timestamp }
            now.add(Calendar.DAY_OF_YEAR, -1)
            return now.get(Calendar.YEAR) == time.get(Calendar.YEAR) &&
                   now.get(Calendar.DAY_OF_YEAR) == time.get(Calendar.DAY_OF_YEAR)
        }
        
        private fun isThisYear(timestamp: Long): Boolean {
            val now = Calendar.getInstance()
            val time = Calendar.getInstance().apply { timeInMillis = timestamp }
            return now.get(Calendar.YEAR) == time.get(Calendar.YEAR)
        }
    }
    
    /**
     * DiffUtil 回調
     */
    class SessionDiffCallback : DiffUtil.ItemCallback<ChatSessionEntity>() {
        override fun areItemsTheSame(oldItem: ChatSessionEntity, newItem: ChatSessionEntity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: ChatSessionEntity, newItem: ChatSessionEntity): Boolean {
            return oldItem == newItem
        }
    }
}

