package com.youthcareerguide.app.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.ui.home.data.News

/**
 * 新聞列表 Adapter
 */
class NewsAdapter(
    private val onItemClick: (News) -> Unit
) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {
    
    private var newsList: List<News> = emptyList()
    
    fun submitList(list: List<News>) {
        newsList = list
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_news, parent, false)
        return NewsViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        holder.bind(newsList[position])
    }
    
    override fun getItemCount(): Int = newsList.size
    
    inner class NewsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iconEmoji: TextView = itemView.findViewById(R.id.news_icon)
        private val title: TextView = itemView.findViewById(R.id.news_title)
        private val description: TextView = itemView.findViewById(R.id.news_description)
        private val category: TextView = itemView.findViewById(R.id.news_category)
        private val date: TextView = itemView.findViewById(R.id.news_date)
        
        fun bind(news: News) {
            iconEmoji.text = news.iconEmoji
            title.text = news.title
            description.text = news.description
            category.text = news.category
            date.text = news.date
            
            itemView.setOnClickListener {
                onItemClick(news)
            }
        }
    }
}


















