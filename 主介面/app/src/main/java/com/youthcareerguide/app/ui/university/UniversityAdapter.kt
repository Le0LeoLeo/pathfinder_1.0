package com.youthcareerguide.app.ui.university

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.model.University

/**
 * 大學列表適配器
 * 整合自大學資料庫的完整功能
 */
class UniversityAdapter(
    private val onItemClick: (University) -> Unit
) : RecyclerView.Adapter<UniversityAdapter.UniversityViewHolder>() {
    
    private var universities: List<University> = emptyList()
    
    fun updateData(newUniversities: List<University>) {
        android.util.Log.d("UniversityAdapter", "📊 updateData() 被呼叫")
        android.util.Log.d("UniversityAdapter", "   舊資料數量: ${universities.size}")
        android.util.Log.d("UniversityAdapter", "   新資料數量: ${newUniversities.size}")
        
        universities = newUniversities
        notifyDataSetChanged()
        
        android.util.Log.d("UniversityAdapter", "   ✓ notifyDataSetChanged() 已呼叫")
        android.util.Log.d("UniversityAdapter", "   當前 itemCount: $itemCount")
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UniversityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_university, parent, false)
        return UniversityViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: UniversityViewHolder, position: Int) {
        holder.bind(universities[position])
    }
    
    override fun getItemCount(): Int = universities.size
    
    inner class UniversityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val universityIcon: ImageView = itemView.findViewById(R.id.university_icon)
        private val universityName: TextView = itemView.findViewById(R.id.university_name)
        private val universityRank: TextView = itemView.findViewById(R.id.university_rank)
        private val universityCity: TextView = itemView.findViewById(R.id.university_city)
        private val universityTuition: TextView = itemView.findViewById(R.id.university_tuition)
        private val externalRank: TextView = itemView.findViewById(R.id.external_rank)
        private val chevronIcon: ImageView = itemView.findViewById(R.id.chevron_icon)
        
        fun bind(university: University) {
            android.util.Log.d("UniversityAdapter", "   🎨 bind() 位置 $adapterPosition: ${university.name}")
            
            universityName.text = university.name
            universityRank.text = "排名: #${university.ranking}"
            universityCity.text = university.city
            
            // 顯示學費
            val tuitionText = "學費: HK$${String.format("%,d", university.tuition)}"
            universityTuition.text = tuitionText
            
            // 顯示外部排名
            if (university.externalRank != null) {
                externalRank.text = "國際排名: #${university.externalRank}"
                externalRank.visibility = View.VISIBLE
            } else {
                externalRank.visibility = View.GONE
            }
            
            // 設置點擊事件
            itemView.setOnClickListener {
                onItemClick(university)
            }
            
            // 設置圖標
            val universityIcon: ImageView = itemView.findViewById(R.id.university_icon)
            universityIcon.setImageResource(R.drawable.ic_school)
            chevronIcon.setImageResource(R.drawable.ic_chevron_right)
        }
    }
}
