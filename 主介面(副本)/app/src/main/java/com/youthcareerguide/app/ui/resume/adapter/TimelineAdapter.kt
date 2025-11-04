package com.youthcareerguide.app.ui.resume.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appcpa.data.dao.TimelineItem
import com.youthcareerguide.app.R
import java.text.SimpleDateFormat
import java.util.*

/**
 * 時間軸適配器
 * 顯示學生成長軌跡的時間軸視圖
 */
class TimelineAdapter(
    private val onItemClick: (TimelineItem) -> Unit
) : ListAdapter<TimelineItem, TimelineAdapter.TimelineViewHolder>(TimelineDiffCallback()) {

    private val dateFormat = SimpleDateFormat("yyyy年MM月", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_timeline, parent, false)
        return TimelineViewHolder(view)
    }

    override fun onBindViewHolder(holder: TimelineViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class TimelineViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTimelineTitle)
        private val tvDate: TextView = itemView.findViewById(R.id.tvTimelineDate)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvTimelineCategory)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvTimelineDescription)
        private val ivIcon: View = itemView.findViewById(R.id.ivTimelineIcon)

        fun bind(item: TimelineItem) {
            tvTitle.text = item.name
            tvDate.text = dateFormat.format(Date(item.date))
            tvCategory.text = item.category
            tvDescription.text = item.description

            // 根據類型設置不同的圖標和顏色
            when (item.type) {
                "achievement" -> {
                    ivIcon.setBackgroundResource(R.drawable.ic_achievement)
                    itemView.setBackgroundResource(R.drawable.bg_timeline_achievement)
                }
                "activity" -> {
                    ivIcon.setBackgroundResource(R.drawable.ic_activity)
                    itemView.setBackgroundResource(R.drawable.bg_timeline_activity)
                }
                "volunteer" -> {
                    ivIcon.setBackgroundResource(R.drawable.ic_volunteer)
                    itemView.setBackgroundResource(R.drawable.bg_timeline_volunteer)
                }
                "certificate" -> {
                    ivIcon.setBackgroundResource(R.drawable.ic_certificate)
                    itemView.setBackgroundResource(R.drawable.bg_timeline_certificate)
                }
                "project" -> {
                    ivIcon.setBackgroundResource(R.drawable.ic_project)
                    itemView.setBackgroundResource(R.drawable.bg_timeline_project)
                }
            }

            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    class TimelineDiffCallback : DiffUtil.ItemCallback<TimelineItem>() {
        override fun areItemsTheSame(oldItem: TimelineItem, newItem: TimelineItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TimelineItem, newItem: TimelineItem): Boolean {
            return oldItem == newItem
        }
    }
}
