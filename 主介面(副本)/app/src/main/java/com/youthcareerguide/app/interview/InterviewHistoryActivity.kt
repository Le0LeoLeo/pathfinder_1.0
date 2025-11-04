package com.youthcareerguide.app.interview

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.adapter.InterviewRecordAdapter
import com.youthcareerguide.app.interview.data.InterviewRecord
import com.youthcareerguide.app.interview.service.InterviewRecordService
import kotlinx.coroutines.launch

/**
 * 面试记录Activity
 */
class InterviewHistoryActivity : AppCompatActivity() {
    
    private lateinit var recyclerViewRecords: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var totalInterviewsText: TextView
    private lateinit var averageScoreText: TextView
    private lateinit var bestScoreText: TextView
    private lateinit var btnClearAll: MaterialButton
    
    private lateinit var recordService: InterviewRecordService
    private lateinit var recordAdapter: InterviewRecordAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interview_history)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = "面试记录"
        
        initViews()
        initServices()
        setupRecyclerView()
        loadInterviewRecords()
        setupClickListeners()
    }
    
    private fun initViews() {
        recyclerViewRecords = findViewById(R.id.recyclerViewRecords)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        totalInterviewsText = findViewById(R.id.totalInterviewsText)
        averageScoreText = findViewById(R.id.averageScoreText)
        bestScoreText = findViewById(R.id.bestScoreText)
        btnClearAll = findViewById(R.id.btnClearAll)
    }
    
    private fun initServices() {
        recordService = InterviewRecordService(this)
    }
    
    private fun setupRecyclerView() {
        recordAdapter = InterviewRecordAdapter(
            records = emptyList(),
            onItemClick = { record ->
                // 点击查看详情
                showRecordDetail(record)
            },
            onDeleteClick = { record ->
                // 长按删除
                showDeleteConfirmDialog(record)
            }
        )
        
        recyclerViewRecords.layoutManager = LinearLayoutManager(this)
        recyclerViewRecords.adapter = recordAdapter
    }
    
    private fun loadInterviewRecords() {
        lifecycleScope.launch {
            try {
                val records = recordService.getAllRecords()
                val statistics = recordService.getInterviewStatistics()
                
                // 更新统计信息
                updateStatistics(statistics)
                
                // 更新记录列表
                recordAdapter.updateRecords(records)
                
                // 显示/隐藏空状态
                if (records.isEmpty()) {
                    recyclerViewRecords.visibility = android.view.View.GONE
                    emptyStateLayout.visibility = android.view.View.VISIBLE
                } else {
                    recyclerViewRecords.visibility = android.view.View.VISIBLE
                    emptyStateLayout.visibility = android.view.View.GONE
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewHistoryActivity", "加载面试记录失败: ${e.message}")
            }
        }
    }
    
    private fun updateStatistics(statistics: com.youthcareerguide.app.interview.service.InterviewStatistics) {
        totalInterviewsText.text = statistics.totalInterviews.toString()
        averageScoreText.text = statistics.averageScore.toString()
        bestScoreText.text = statistics.bestScore.toString()
    }
    
    private fun setupClickListeners() {
        btnClearAll.setOnClickListener {
            showClearAllConfirmDialog()
        }
    }
    
    private fun showRecordDetail(record: InterviewRecord) {
        val intent = Intent(this, InterviewScoreActivity::class.java)
        // 将InterviewRecord转换为InterviewScore
        val score = com.youthcareerguide.app.interview.data.InterviewScore(
            overallScore = record.overallScore,
            communicationScore = record.communicationScore,
            technicalScore = record.technicalScore,
            problemSolvingScore = record.problemSolvingScore,
            confidenceScore = record.confidenceScore,
            professionalismScore = record.professionalismScore,
            detailedFeedback = record.detailedFeedback,
            strengths = record.strengths,
            improvements = record.improvements,
            recommendation = record.recommendation,
            scoringReason = "历史记录评分",
            interviewDuration = record.duration,
            questionsAnswered = record.questionsAnswered,
            averageResponseTime = 0, // 历史记录中没有这个数据
            emotionAnalysis = record.emotionAnalysis
        )
        intent.putExtra("interview_score", score)
        startActivity(intent)
    }
    
    private fun showDeleteConfirmDialog(record: InterviewRecord) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("删除记录")
            .setMessage("确定要删除这条面试记录吗？")
            .setPositiveButton("删除") { _, _ ->
                deleteRecord(record)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun showClearAllConfirmDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("清空记录")
            .setMessage("确定要清空所有面试记录吗？此操作不可恢复。")
            .setPositiveButton("清空") { _, _ ->
                clearAllRecords()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun deleteRecord(record: InterviewRecord) {
        lifecycleScope.launch {
            try {
                val result = recordService.deleteRecord(record.id)
                result.onSuccess {
                    loadInterviewRecords() // 重新加载记录
                }.onFailure { error ->
                    android.util.Log.e("InterviewHistoryActivity", "删除记录失败: ${error.message}")
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewHistoryActivity", "删除记录异常: ${e.message}")
            }
        }
    }
    
    private fun clearAllRecords() {
        lifecycleScope.launch {
            try {
                val result = recordService.clearAllRecords()
                result.onSuccess {
                    loadInterviewRecords() // 重新加载记录
                }.onFailure { error ->
                    android.util.Log.e("InterviewHistoryActivity", "清空记录失败: ${error.message}")
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewHistoryActivity", "清空记录异常: ${e.message}")
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    
    override fun onResume() {
        super.onResume()
        // 每次回到这个页面时重新加载记录
        loadInterviewRecords()
    }
}
