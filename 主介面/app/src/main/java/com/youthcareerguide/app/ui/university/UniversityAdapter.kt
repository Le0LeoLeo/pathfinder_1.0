package com.youthcareerguide.app.ui.university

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
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.youthcareerguide.app.BuildConfig
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.model.University

/**
 * 大學列表適配器
 * 整合自大學資料庫的完整功能
 * 
 * 優化：
 * - 使用 ListAdapter 和 DiffUtil 實現增量更新，提升性能
 * - 優化圖片加載策略，添加緩存和尺寸限制
 * - 使用 BuildConfig.DEBUG 控制日誌輸出
 */
class UniversityAdapter(
    private val onItemClick: (University) -> Unit
) : ListAdapter<University, UniversityAdapter.UniversityViewHolder>(UniversityDiffCallback()) {
    
    companion object {
        private const val TAG = "UniversityAdapter"
        
        /**
         * DiffUtil.ItemCallback 用於智能比較列表項
         * 只更新變化的項目，而不是刷新整個列表
         */
        private class UniversityDiffCallback : DiffUtil.ItemCallback<University>() {
            override fun areItemsTheSame(oldItem: University, newItem: University): Boolean {
                // 使用 id 判斷是否為同一項目
                return oldItem.id == newItem.id || 
                       (oldItem.firebaseId != null && oldItem.firebaseId == newItem.firebaseId)
            }
            
            override fun areContentsTheSame(oldItem: University, newItem: University): Boolean {
                // data class 自動實現 equals，比較所有屬性
                return oldItem == newItem
            }
        }
        
        /**
         * 安全的日誌輸出，只在 Debug 模式下輸出
         */
        private fun log(message: String) {
            if (BuildConfig.DEBUG) {
                android.util.Log.d(TAG, message)
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UniversityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_university, parent, false)
        return UniversityViewHolder(view, onItemClick)
    }
    
    override fun onBindViewHolder(holder: UniversityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class UniversityViewHolder(
        itemView: View,
        private val onItemClick: (University) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val rankText: TextView = itemView.findViewById(R.id.rankText)
        private val featuredStar: ImageView = itemView.findViewById(R.id.featuredStar)
        private val universityName: TextView = itemView.findViewById(R.id.universityName)
        private val cityBadge: TextView = itemView.findViewById(R.id.cityBadge)
        private val qsRankBadge: TextView = itemView.findViewById(R.id.qsRankBadge)
        private val tuitionText: TextView = itemView.findViewById(R.id.tuitionText)
        private val universityImage: ImageView = itemView.findViewById(R.id.universityImage)
        
        fun bind(university: University) {
            log("🎨 bind() 位置 $adapterPosition: ${university.name}")
            
            // 設置基本資訊
            universityName.text = university.name
            rankText.text = "#${university.ranking}"
            cityBadge.text = university.city
            
            // 顯示學費
            val tuitionFormatted = "HK$${String.format("%,d", university.tuition)}"
            tuitionText.text = tuitionFormatted
            
            // 顯示外部排名（QS排名）
            if (university.externalRank != null) {
                qsRankBadge.text = "QS #${university.externalRank}"
                qsRankBadge.visibility = View.VISIBLE
            } else {
                qsRankBadge.visibility = View.GONE
            }
            
            // 特色星標（可根據需要設置）
            featuredStar.visibility = if (university.ranking <= 3) View.VISIBLE else View.GONE
            
            // 優化圖片加載策略
            loadUniversityImage(university)
            
            // 設置點擊事件
            itemView.setOnClickListener {
                onItemClick(university)
            }
        }
        
        /**
         * 優化的圖片加載方法
         * - 使用縮略圖預加載提升體驗
         * - 限制圖片尺寸避免內存溢出
         * - 使用緩存策略減少網絡請求
         * - 添加平滑過渡動畫
         */
        private fun loadUniversityImage(university: University) {
            val imageUrl = university.thumbnailUrl ?: university.logoUrl ?: university.imageUrl
            
            if (!imageUrl.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(imageUrl)
                    .thumbnail(0.1f) // 先加載10%大小的縮略圖，提升加載速度
                    .override(400, 300) // 限制圖片尺寸為400x300，減少內存使用
                    .placeholder(R.drawable.ic_building) // 載入中的佔位圖
                    .error(R.drawable.ic_building) // 載入失敗的錯誤圖
                    .diskCacheStrategy(DiskCacheStrategy.ALL) // 緩存所有圖片（原始和轉換後的）
                    .centerCrop() // 居中裁剪
                    .transition(DrawableTransitionOptions.withCrossFade(300)) // 300ms淡入淡出動畫
                    .into(universityImage)
            } else {
                // 如果沒有圖片URL，顯示預設圖標
                universityImage.setImageResource(R.drawable.ic_building)
            }
        }
    }
}
