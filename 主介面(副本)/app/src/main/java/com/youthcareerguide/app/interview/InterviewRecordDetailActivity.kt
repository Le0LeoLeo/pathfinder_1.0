package com.youthcareerguide.app.interview

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.data.InterviewRecord
import com.youthcareerguide.app.interview.service.InterviewRecordService
import kotlinx.coroutines.launch

/**
 * 面試記錄詳情Activity
 * 顯示完整的面試對話記錄和DeepSeek評分
 */
class InterviewRecordDetailActivity : AppCompatActivity() {
    
    private lateinit var recordService: InterviewRecordService
    private var recordId: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interview_record_detail)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = "面試記錄詳情"
        
        recordId = intent.getStringExtra("record_id")
        recordService = InterviewRecordService(this)
        
        if (recordId != null) {
            loadRecordDetail()
        } else {
            finish()
        }
    }
    
    private fun loadRecordDetail() {
        lifecycleScope.launch {
            try {
                val record = recordService.getRecordById(recordId!!)
                if (record != null) {
                    displayRecordDetail(record)
                } else {
                    android.util.Log.e("InterviewRecordDetailActivity", "未找到面試記錄: $recordId")
                    finish()
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewRecordDetailActivity", "載入面試記錄失敗: ${e.message}")
                finish()
            }
        }
    }
    
    private fun displayRecordDetail(record: InterviewRecord) {
        val container = findViewById<LinearLayout>(R.id.container)
        
        // 基本信息
        addSection(container, "📊 基本信息", buildString {
            appendLine("📅 面試日期：${record.getFormattedDate()}")
            appendLine("⏱️ 面試時長：${record.getFormattedDuration()}")
            appendLine("❓ 回答問題數：${record.questionsAnswered}個")
            appendLine("👤 面試者：${record.user?.name ?: "未知"}")
        })
        
        // 評分詳情
        addSection(container, "🎯 評分詳情", buildString {
            appendLine("📈 總分：${record.overallScore}分 (${record.getScoreLevel()})")
            appendLine("💬 溝通表達：${record.communicationScore}分")
            appendLine("🔧 技術專業：${record.technicalScore}分")
            appendLine("🧠 問題解決：${record.problemSolvingScore}分")
            appendLine("💪 自信表現：${record.confidenceScore}分")
            appendLine("👔 職業素養：${record.professionalismScore}分")
        })
        
        // 詳細評價
        addSection(container, "📝 詳細評價", record.detailedFeedback)
        
        // 優點
        if (record.strengths.isNotEmpty()) {
            addSection(container, "✅ 優點", record.strengths.joinToString("\n• ", "• "))
        }
        
        // 改進建議
        if (record.improvements.isNotEmpty()) {
            addSection(container, "🔧 改進建議", record.improvements.joinToString("\n• ", "• "))
        }
        
        // 總體建議
        addSection(container, "💡 總體建議", record.recommendation)
        
        // DeepSeek評分詳情
        record.deepSeekScore?.let { deepSeekScore ->
            addSection(container, "🤖 DeepSeek評分詳情", buildString {
                appendLine("📊 評分時間：${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(deepSeekScore.evaluationTimestamp))}")
                appendLine("📝 評分理由：${deepSeekScore.scoringReason}")
                appendLine("")
                appendLine("🔍 原始評分回應：")
                appendLine(deepSeekScore.rawResponse)
            })
        }
        
        // 情緒分析
        if (record.emotionAnalysis.isNotEmpty()) {
            addSection(container, "😊 情緒分析", buildString {
                record.emotionAnalysis.forEach { (emotion, count) ->
                    appendLine("$emotion: ${count}次")
                }
            })
        }
        
        // 詳細對話記錄
        if (record.detailedConversation.isNotEmpty()) {
            addSection(container, "💬 完整對話記錄", buildString {
                record.detailedConversation.forEachIndexed { index, conversation ->
                    appendLine("【問題 ${index + 1}】")
                    appendLine("🎤 面試官：${conversation.question}")
                    appendLine("")
                    appendLine("👤 求職者：${conversation.answer}")
                    appendLine("")
                    
                    conversation.aiResponse?.let { aiResponse ->
                        appendLine("🤖 AI回應：$aiResponse")
                        appendLine("")
                    }
                    
                    conversation.emotion?.let { emotion ->
                        appendLine("😊 情緒：$emotion")
                    }
                    
                    if (conversation.responseTime > 0) {
                        appendLine("⏱️ 回答時間：${conversation.responseTime / 1000}秒")
                    }
                    
                    if (index < record.detailedConversation.size - 1) {
                        appendLine("")
                        appendLine("─".repeat(50))
                        appendLine("")
                    }
                }
            })
        }
        
        // 面試歷史（備用）
        if (record.interviewHistory.isNotEmpty()) {
            addSection(container, "📚 面試歷史記錄", record.interviewHistory.joinToString("\n"))
        }
    }
    
    private fun addSection(container: LinearLayout, title: String, content: String) {
        val sectionLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 16, 32, 16)
        }
        
        val titleView = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(resources.getColor(R.color.primary_color, null))
            setPadding(0, 0, 0, 16)
        }
        
        val contentView = TextView(this).apply {
            text = content
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.black, null))
            setPadding(16, 0, 0, 0)
        }
        
        sectionLayout.addView(titleView)
        sectionLayout.addView(contentView)
        container.addView(sectionLayout)
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
