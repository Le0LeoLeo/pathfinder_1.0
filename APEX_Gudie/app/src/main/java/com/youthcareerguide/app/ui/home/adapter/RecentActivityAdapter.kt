package com.youthcareerguide.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.databinding.ItemRecentActivityBinding
import com.youthcareerguide.app.ui.home.data.RecentActivity

/**
 * 最新動態適配器
 * 基于 XML 设计规范
 */
class RecentActivityAdapter : ListAdapter<RecentActivity, RecentActivityAdapter.RecentActivityViewHolder>(RecentActivityDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentActivityViewHolder {
        val binding = ItemRecentActivityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecentActivityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecentActivityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecentActivityViewHolder(
        private val binding: ItemRecentActivityBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(activity: RecentActivity) {
            binding.apply {
                val context = root.context
                
                // 设置主文本
                textViewMainText.text = activity.mainText
                
                // 设置副文本
                textViewSubText.text = activity.subText
                
                // 设置 Emoji 图标
                textViewEmoji.text = activity.iconEmoji
                
                // 设置天数 - 使用字符串资源
                val daysText = when (activity.lastActivityDaysAgo) {
                    0 -> context.getString(com.youthcareerguide.app.R.string.time_today)
                    1 -> context.getString(com.youthcareerguide.app.R.string.time_1_day_ago)
                    else -> context.getString(com.youthcareerguide.app.R.string.time_days_ago, activity.lastActivityDaysAgo)
                }
                textViewDaysAgo.text = daysText
            }
        }
    }

    class RecentActivityDiffCallback : DiffUtil.ItemCallback<RecentActivity>() {
        override fun areItemsTheSame(oldItem: RecentActivity, newItem: RecentActivity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: RecentActivity, newItem: RecentActivity): Boolean {
            return oldItem == newItem
        }
    }
}
