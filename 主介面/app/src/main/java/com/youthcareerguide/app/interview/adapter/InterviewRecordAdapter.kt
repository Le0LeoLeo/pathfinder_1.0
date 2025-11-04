package com.youthcareerguide.app.interview.adapter

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.InterviewRecordDetailActivity
import com.youthcareerguide.app.interview.data.InterviewRecord

/**
 * 面试记录适配器
 */
class InterviewRecordAdapter(
    private var records: List<InterviewRecord>,
    private val onItemClick: (InterviewRecord) -> Unit,
    private val onDeleteClick: (InterviewRecord) -> Unit
) : RecyclerView.Adapter<InterviewRecordAdapter.RecordViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_interview_record, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(records[position])
    }

    override fun getItemCount(): Int = records.size

    fun updateRecords(newRecords: List<InterviewRecord>) {
        records = newRecords
        notifyDataSetChanged()
    }

    inner class RecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dateText: TextView = itemView.findViewById(R.id.dateText)
        private val durationText: TextView = itemView.findViewById(R.id.durationText)
        private val overallScoreText: TextView = itemView.findViewById(R.id.overallScoreText)
        private val scoreLevelText: TextView = itemView.findViewById(R.id.scoreLevelText)
        private val communicationScoreText: TextView = itemView.findViewById(R.id.communicationScoreText)
        private val technicalScoreText: TextView = itemView.findViewById(R.id.technicalScoreText)
        private val problemSolvingScoreText: TextView = itemView.findViewById(R.id.problemSolvingScoreText)
        private val confidenceScoreText: TextView = itemView.findViewById(R.id.confidenceScoreText)
        private val professionalismScoreText: TextView = itemView.findViewById(R.id.professionalismScoreText)
        private val questionsCountText: TextView = itemView.findViewById(R.id.questionsCountText)
        private val briefFeedbackText: TextView = itemView.findViewById(R.id.briefFeedbackText)

        fun bind(record: InterviewRecord) {
            // 设置基本信息
            dateText.text = record.getFormattedDate()
            durationText.text = record.getFormattedDuration()
            
            // 设置总分和等级
            overallScoreText.text = record.overallScore.toString()
            scoreLevelText.text = record.getScoreLevel()
            
            // 设置评分背景颜色
            val scoreColor = Color.parseColor(record.getScoreColor())
            overallScoreText.setBackgroundColor(scoreColor)
            scoreLevelText.setBackgroundColor(scoreColor)
            
            // 设置各维度分数
            communicationScoreText.text = record.communicationScore.toString()
            technicalScoreText.text = record.technicalScore.toString()
            problemSolvingScoreText.text = record.problemSolvingScore.toString()
            confidenceScoreText.text = record.confidenceScore.toString()
            professionalismScoreText.text = record.professionalismScore.toString()
            
            // 设置问题数量
            questionsCountText.text = "回答了${record.questionsAnswered}个问题"
            
            // 设置简要评价（完整顯示，依靠layout的maxLines和ellipsize控制）
            briefFeedbackText.text = record.detailedFeedback
            
            // 设置点击事件
            itemView.setOnClickListener {
                // 跳转到详细记录页面
                val intent = Intent(itemView.context, InterviewRecordDetailActivity::class.java)
                intent.putExtra("record_id", record.id)
                itemView.context.startActivity(intent)
            }
            
            // 设置长按删除事件
            itemView.setOnLongClickListener {
                onDeleteClick(record)
                true
            }
        }
    }
}
