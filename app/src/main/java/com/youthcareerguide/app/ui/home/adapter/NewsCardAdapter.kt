package com.youthcareerguide.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.models.NewsItem

/**
 * 新聞卡片適配器（橫向滾動）
 * 使用 RecyclerView 高效顯示所有新聞
 */
class NewsCardAdapter(
    private val onItemClick: (NewsItem) -> Unit
) : ListAdapter<NewsItem, NewsCardAdapter.NewsCardViewHolder>(NewsCardDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsCardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_news_card, parent, false)
        return NewsCardViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: NewsCardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class NewsCardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val newsImage: ImageView = itemView.findViewById(R.id.newsImage)
        private val newsTag: TextView = itemView.findViewById(R.id.newsTag)
        private val newsTitle: TextView = itemView.findViewById(R.id.newsTitle)
        private val newsSubtitle: TextView = itemView.findViewById(R.id.newsSubtitle)
        
        fun bind(news: NewsItem) {
            // 設置分類標籤
            newsTag.text = news.category
            
            // 設置標題
            newsTitle.text = news.title
            
            // 設置日期（副標題）
            newsSubtitle.text = news.date
            
            // 加載圖片
            if (!news.imageUrl.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(news.imageUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.color.gray_200)
                    .error(R.color.gray_200)
                    .centerCrop()
                    .into(newsImage)
            } else {
                newsImage.setImageResource(R.color.gray_200)
            }
            
            // 設置點擊事件
            itemView.setOnClickListener {
                onItemClick(news)
            }
        }
    }
    
    private class NewsCardDiffCallback : DiffUtil.ItemCallback<NewsItem>() {
        override fun areItemsTheSame(oldItem: NewsItem, newItem: NewsItem): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: NewsItem, newItem: NewsItem): Boolean {
            return oldItem == newItem
        }
    }
}

