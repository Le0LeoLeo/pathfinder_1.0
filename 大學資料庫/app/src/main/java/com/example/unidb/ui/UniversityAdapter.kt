package com.example.unidb.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.unidb.R
import com.example.unidb.data.University
import com.example.unidb.databinding.ItemUniversityBinding

class UniversityAdapter :
    ListAdapter<University, UniversityAdapter.UniversityViewHolder>(Diff) {

    object Diff : DiffUtil.ItemCallback<University>() {
        override fun areItemsTheSame(oldItem: University, newItem: University): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: University, newItem: University): Boolean =
            oldItem == newItem
    }

    inner class UniversityViewHolder(
        private val binding: ItemUniversityBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: University) {
            binding.txtName.text = item.name
            binding.txtCity.text = "城市：${item.city}"
            // 優先顯示外部排名，如果沒有則顯示內部排名
            val displayRank = item.externalRank ?: item.ranking
            
            // 添加調試日誌
            println("UI 顯示: ${item.name}, 內部排名: ${item.ranking}, 外部排名: ${item.externalRank}, 顯示排名: $displayRank")
            
            binding.txtInfo.text = "排名：${displayRank}    學費：${this@UniversityAdapter.formatTuition(item.tuition)}"
            
            // 載入大學圖片
            loadUniversityImage(item)
            
            // 顯示圖片描述
            if (!item.imageDescription.isNullOrEmpty()) {
                binding.txtImageDescription.text = item.imageDescription
                binding.txtImageDescription.visibility = View.VISIBLE
            } else {
                binding.txtImageDescription.visibility = View.GONE
            }
        }
        
        private fun loadUniversityImage(university: University) {
            // 獲取大學專屬圖標
            val fallbackIcon = getUniversityIcon(university.name)
            
            // 檢查是否有有效的圖片URL
            val hasValidImageUrl = !university.imageUrl.isNullOrEmpty() && 
                                 university.imageUrl.startsWith("http") && 
                                 (university.imageUrl.endsWith(".jpg", true) || 
                                  university.imageUrl.endsWith(".png", true) || 
                                  university.imageUrl.endsWith(".jpeg", true) || 
                                  university.imageUrl.endsWith(".webp", true))
            
            if (hasValidImageUrl) {
                // 載入AI搜索到的圖片
                android.util.Log.d("ImageLoad", "嘗試載入圖片: ${university.name} -> ${university.imageUrl}")
                
                Glide.with(binding.imgUniversity.context)
                    .load(university.imageUrl)
                    .placeholder(R.drawable.ic_university_placeholder)
                    .error(fallbackIcon) // 使用專屬圖標作為錯誤顯示
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .centerCrop()
                    .timeout(10000) // 10秒超時
                    .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                        override fun onLoadFailed(
                            e: com.bumptech.glide.load.engine.GlideException?, 
                            model: Any?, 
                            target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>, 
                            isFirstResource: Boolean
                        ): Boolean {
                            android.util.Log.e("ImageLoad", "圖片載入失敗: ${university.name} -> ${university.imageUrl}")
                            e?.logRootCauses("ImageLoad")
                            return false // 讓Glide處理錯誤顯示
                        }
                        
                        override fun onResourceReady(
                            resource: android.graphics.drawable.Drawable, 
                            model: Any, 
                            target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>, 
                            dataSource: com.bumptech.glide.load.DataSource, 
                            isFirstResource: Boolean
                        ): Boolean {
                            android.util.Log.d("ImageLoad", "✅ 圖片載入成功: ${university.name} (來源: $dataSource)")
                            return false // 讓Glide處理正常顯示
                        }
                    })
                    .into(binding.imgUniversity)
            } else {
                // 沒有有效圖片URL時直接顯示專屬圖標
                android.util.Log.d("ImageLoad", "沒有有效圖片URL，顯示專屬圖標: ${university.name}")
                Glide.with(binding.imgUniversity.context)
                    .load(fallbackIcon)
                    .into(binding.imgUniversity)
            }
        }
        
        private fun getUniversityIcon(universityName: String): Int {
            return when {
                universityName.contains("清華") -> R.drawable.ic_university_tsinghua
                universityName.contains("北京大學") || universityName.contains("北大") -> R.drawable.ic_university_peking
                universityName.contains("香港") -> R.drawable.ic_university_default
                universityName.contains("台灣") || universityName.contains("臺灣") -> R.drawable.ic_university_default
                else -> R.drawable.ic_university_default
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UniversityViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemUniversityBinding.inflate(inflater, parent, false)
        return UniversityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UniversityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    private fun formatTuition(tuition: Int): String {
        return when {
            tuition >= 100000 -> {
                // 香港大學學費（通常 12-20 萬人民幣/年）
                "${String.format("%,d", tuition)} 元/年"
            }
            tuition >= 50000 -> {
                // 台灣大學學費（通常 5-8 萬人民幣/年）
                "${String.format("%,d", tuition)} 元/年"
            }
            tuition >= 8000 -> {
                // 大陸大學學費（通常 8000-15000 人民幣/年）
                "${String.format("%,d", tuition)} 元/年"
            }
            else -> {
                "${String.format("%,d", tuition)} 元/年"
            }
        }
    }
}


