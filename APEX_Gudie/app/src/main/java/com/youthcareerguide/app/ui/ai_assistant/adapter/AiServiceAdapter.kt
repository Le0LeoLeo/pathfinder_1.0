package com.youthcareerguide.app.ui.ai_assistant.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.databinding.ItemAiServiceBinding
import com.youthcareerguide.app.ui.ai_assistant.data.AiService

/**
 * AI 服務適配器
 */
class AiServiceAdapter(
    private val onItemClick: (AiService) -> Unit
) : ListAdapter<AiService, AiServiceAdapter.AiServiceViewHolder>(AiServiceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AiServiceViewHolder {
        val binding = ItemAiServiceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AiServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AiServiceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AiServiceViewHolder(
        private val binding: ItemAiServiceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(aiService: AiService) {
            binding.apply {
                textViewTitle.text = aiService.title
                textViewDescription.text = aiService.description
                imageViewIcon.setImageResource(aiService.iconRes)
                
                // 設置顏色
                val color = ContextCompat.getColor(root.context, aiService.color)
                imageViewIcon.setColorFilter(color)
                
                root.setOnClickListener {
                    onItemClick(aiService)
                }
            }
        }
    }

    class AiServiceDiffCallback : DiffUtil.ItemCallback<AiService>() {
        override fun areItemsTheSame(oldItem: AiService, newItem: AiService): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AiService, newItem: AiService): Boolean {
            return oldItem == newItem
        }
    }
}
