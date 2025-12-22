package com.youthcareerguide.app.ui.home.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.databinding.ItemQuickActionBinding
import com.youthcareerguide.app.ui.home.data.QuickAction

/**
 * 快速功能適配器
 * 基于 XML 设计规范
 */
class QuickActionAdapter(
    private val onItemClick: (QuickAction) -> Unit
) : ListAdapter<QuickAction, QuickActionAdapter.QuickActionViewHolder>(QuickActionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickActionViewHolder {
        val binding = ItemQuickActionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuickActionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickActionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class QuickActionViewHolder(
        private val binding: ItemQuickActionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(quickAction: QuickAction) {
            binding.apply {
                // 设置标题
                textViewTitle.text = quickAction.name
                
                // 设置 Emoji 图标
                textViewEmoji.text = quickAction.iconEmoji
                
                // 设置图标背景颜色（圆形）
                val drawable = GradientDrawable()
                drawable.shape = GradientDrawable.OVAL
                drawable.setColor(Color.parseColor(quickAction.iconColor))
                iconBackground.background = drawable
                
                // 设置点击事件
                root.setOnClickListener {
                    onItemClick(quickAction)
                }
            }
        }
    }

    class QuickActionDiffCallback : DiffUtil.ItemCallback<QuickAction>() {
        override fun areItemsTheSame(oldItem: QuickAction, newItem: QuickAction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: QuickAction, newItem: QuickAction): Boolean {
            return oldItem == newItem
        }
    }
}
