package com.youthcareerguide.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.models.RecommendationItem

/**
 * AI推薦卡片適配器（橫向滾動）
 * 使用 RecyclerView 高效顯示所有推薦項目
 */
class RecommendationCardAdapter(
    private val onItemClick: (RecommendationItem) -> Unit
) : ListAdapter<RecommendationItem, RecommendationCardAdapter.RecommendationCardViewHolder>(
    RecommendationCardDiffCallback()
) {
    
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecommendationCardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recommendation_card, parent, false)
        return RecommendationCardViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: RecommendationCardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class RecommendationCardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconContainer: FrameLayout = itemView.findViewById(R.id.recommendationIconContainer)
        private val icon: TextView = itemView.findViewById(R.id.recommendationIcon)
        private val category: TextView = itemView.findViewById(R.id.recommendationCategory)
        private val title: TextView = itemView.findViewById(R.id.recommendationTitle)
        private val subtitle: TextView = itemView.findViewById(R.id.recommendationSubtitle)
        private val description: TextView = itemView.findViewById(R.id.recommendationDescription)
        private val matchScore: TextView = itemView.findViewById(R.id.recommendationMatchScore)
        
        fun bind(recommendation: RecommendationItem) {
            // 設置圖標
            icon.text = recommendation.icon
            
            // 根據推薦類型設置圖標背景
            val backgroundRes = when (recommendation.type) {
                RecommendationItem.RecommendationType.UNIVERSITY -> R.drawable.gradient_blue_purple
                RecommendationItem.RecommendationType.MAJOR -> R.drawable.gradient_pink_rose
                RecommendationItem.RecommendationType.COURSE -> R.drawable.gradient_orange_amber
                RecommendationItem.RecommendationType.ACTIVITY -> R.drawable.gradient_green_emerald
                RecommendationItem.RecommendationType.ARTICLE -> R.drawable.gradient_blue_purple
                RecommendationItem.RecommendationType.CAREER -> R.drawable.gradient_orange_amber
            }
            iconContainer.setBackgroundResource(backgroundRes)
            
            // 設置分類
            category.text = recommendation.category.ifEmpty { 
                when (recommendation.type) {
                    RecommendationItem.RecommendationType.UNIVERSITY -> "大學推薦"
                    RecommendationItem.RecommendationType.MAJOR -> "專業推薦"
                    RecommendationItem.RecommendationType.COURSE -> "課程推薦"
                    RecommendationItem.RecommendationType.ACTIVITY -> "活動推薦"
                    RecommendationItem.RecommendationType.ARTICLE -> "文章推薦"
                    RecommendationItem.RecommendationType.CAREER -> "職涯推薦"
                }
            }
            
            // 設置標題
            title.text = recommendation.title
            
            // 設置副標題
            subtitle.text = recommendation.subtitle
            subtitle.visibility = if (recommendation.subtitle.isNotEmpty()) View.VISIBLE else View.GONE
            
            // 設置描述
            description.text = recommendation.description
            
            // 設置匹配度（支持小數分數）
            if (recommendation.matchScore > 0) {
                val scoreText = if (recommendation.matchScore % 1.0 == 0.0) {
                    "${recommendation.matchScore.toInt()}%"
                } else {
                    String.format("%.1f%%", recommendation.matchScore)
                }
                matchScore.text = scoreText
                matchScore.visibility = View.VISIBLE
            } else {
                matchScore.visibility = View.GONE
            }
            
            // 設置點擊事件
            itemView.setOnClickListener {
                onItemClick(recommendation)
            }
        }
    }
    
    private class RecommendationCardDiffCallback : DiffUtil.ItemCallback<RecommendationItem>() {
        override fun areItemsTheSame(
            oldItem: RecommendationItem,
            newItem: RecommendationItem
        ): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(
            oldItem: RecommendationItem,
            newItem: RecommendationItem
        ): Boolean {
            return oldItem == newItem
        }
    }
}

