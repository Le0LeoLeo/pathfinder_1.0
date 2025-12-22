package com.youthcareerguide.app.ui.ai_assistant.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.ui.ai_assistant.data.QuickQuestion

/**
 * 快速問題列表 Adapter
 */
class QuickQuestionAdapter(
    private val onItemClick: (QuickQuestion) -> Unit
) : RecyclerView.Adapter<QuickQuestionAdapter.QuickQuestionViewHolder>() {
    
    private var questionList: List<QuickQuestion> = emptyList()
    
    fun submitList(list: List<QuickQuestion>) {
        questionList = list
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickQuestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quick_question, parent, false)
        return QuickQuestionViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: QuickQuestionViewHolder, position: Int) {
        holder.bind(questionList[position])
    }
    
    override fun getItemCount(): Int = questionList.size
    
    inner class QuickQuestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val questionText: TextView = itemView.findViewById(R.id.questionText)
        
        fun bind(question: QuickQuestion) {
            questionText.text = question.question
            
            itemView.setOnClickListener {
                onItemClick(question)
            }
        }
    }
}

