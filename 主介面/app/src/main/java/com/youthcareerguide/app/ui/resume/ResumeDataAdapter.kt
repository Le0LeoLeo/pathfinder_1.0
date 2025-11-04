package com.youthcareerguide.app.ui.resume

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.databinding.ItemResumeDataBinding
import java.text.SimpleDateFormat
import java.util.*

class ResumeDataAdapter(
    private val onItemClick: (ResumeDataItem) -> Unit,
    private val onEditClick: (ResumeDataItem) -> Unit,
    private val onDeleteClick: (ResumeDataItem) -> Unit
) : ListAdapter<ResumeDataItem, ResumeDataAdapter.ViewHolder>(DiffCallback()) {
    
    private val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemResumeDataBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ViewHolder(
        private val binding: ItemResumeDataBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: ResumeDataItem) {
            // 使用數據綁定設置數據
            binding.resumeData = item
            binding.executePendingBindings()
            
            // 設置點擊監聽器
            binding.root.setOnClickListener {
                onItemClick(item)
            }
            
            // 設置編輯按鈕
            binding.btnEdit.setOnClickListener {
                onEditClick(item)
            }
            
            // 設置刪除按鈕
            binding.btnDelete.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<ResumeDataItem>() {
        override fun areItemsTheSame(oldItem: ResumeDataItem, newItem: ResumeDataItem): Boolean {
            return oldItem.id == newItem.id && oldItem.type == newItem.type
        }
        
        override fun areContentsTheSame(oldItem: ResumeDataItem, newItem: ResumeDataItem): Boolean {
            return oldItem == newItem
        }
    }
}
