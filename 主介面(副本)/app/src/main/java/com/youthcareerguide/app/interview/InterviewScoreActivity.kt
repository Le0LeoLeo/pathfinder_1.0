package com.youthcareerguide.app.interview

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.data.InterviewScore
import kotlinx.coroutines.launch

/**
 * 面试评分结果界面
 */
class InterviewScoreActivity : AppCompatActivity() {
    
    private lateinit var overallScoreText: TextView
    private lateinit var scoreLevelText: TextView
    private lateinit var scoreLevelDescriptionText: TextView
    private lateinit var scoreCircularProgress: com.google.android.material.progressindicator.CircularProgressIndicator
    
    // 详细评分
    private lateinit var communicationProgress: com.google.android.material.progressindicator.LinearProgressIndicator
    private lateinit var communicationScoreText: TextView
    private lateinit var technicalProgress: com.google.android.material.progressindicator.LinearProgressIndicator
    private lateinit var technicalScoreText: TextView
    private lateinit var problemSolvingProgress: com.google.android.material.progressindicator.LinearProgressIndicator
    private lateinit var problemSolvingScoreText: TextView
    private lateinit var confidenceProgress: com.google.android.material.progressindicator.LinearProgressIndicator
    private lateinit var confidenceScoreText: TextView
    private lateinit var professionalismProgress: com.google.android.material.progressindicator.LinearProgressIndicator
    private lateinit var professionalismScoreText: TextView
    
    // 评价内容
    private lateinit var scoringReasonText: TextView
    private lateinit var detailedFeedbackText: TextView
    private lateinit var strengthsContainer: android.widget.LinearLayout
    private lateinit var improvementsContainer: android.widget.LinearLayout
    private lateinit var recommendationText: TextView
    
    // 统计信息
    private lateinit var durationText: TextView
    private lateinit var questionsCountText: TextView
    private lateinit var avgResponseTimeText: TextView
    
    // 按钮
    private lateinit var btnRetryInterview: MaterialButton
    private lateinit var btnFinish: MaterialButton
    
    private var interviewScore: InterviewScore? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("InterviewScoreActivity", "onCreate开始")
        
        setContentView(R.layout.activity_interview_score)
        android.util.Log.d("InterviewScoreActivity", "布局设置完成")
        
        // 设置ActionBar返回按钮
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        initViews()
        android.util.Log.d("InterviewScoreActivity", "视图初始化完成")
        setupUI()
        android.util.Log.d("InterviewScoreActivity", "UI设置完成")
        
        // 获取评分数据
        interviewScore = intent.getParcelableExtra("interview_score")
        android.util.Log.d("InterviewScoreActivity", "获取评分数据: ${interviewScore != null}")
        
        interviewScore?.let { score ->
            android.util.Log.d("InterviewScoreActivity", "开始显示评分: ${score.overallScore}")
            displayScore(score)
        } ?: run {
            android.util.Log.e("InterviewScoreActivity", "评分数据为空")
        }
        
        android.util.Log.d("InterviewScoreActivity", "onCreate完成")
    }
    
    private fun initViews() {
        // 总分相关
        overallScoreText = findViewById(R.id.overallScoreText)
        scoreLevelText = findViewById(R.id.scoreLevelText)
        scoreLevelDescriptionText = findViewById(R.id.scoreLevelDescriptionText)
        scoreCircularProgress = findViewById(R.id.scoreCircularProgress)
        
        // 详细评分
        communicationProgress = findViewById(R.id.communicationProgress)
        communicationScoreText = findViewById(R.id.communicationScoreText)
        technicalProgress = findViewById(R.id.technicalProgress)
        technicalScoreText = findViewById(R.id.technicalScoreText)
        problemSolvingProgress = findViewById(R.id.problemSolvingProgress)
        problemSolvingScoreText = findViewById(R.id.problemSolvingScoreText)
        confidenceProgress = findViewById(R.id.confidenceProgress)
        confidenceScoreText = findViewById(R.id.confidenceScoreText)
        professionalismProgress = findViewById(R.id.professionalismProgress)
        professionalismScoreText = findViewById(R.id.professionalismScoreText)
        
        // 评价内容
        scoringReasonText = findViewById(R.id.scoringReasonText)
        detailedFeedbackText = findViewById(R.id.detailedFeedbackText)
        strengthsContainer = findViewById(R.id.strengthsContainer)
        improvementsContainer = findViewById(R.id.improvementsContainer)
        recommendationText = findViewById(R.id.recommendationText)
        
        // 统计信息
        durationText = findViewById(R.id.durationText)
        questionsCountText = findViewById(R.id.questionsCountText)
        avgResponseTimeText = findViewById(R.id.avgResponseTimeText)
        
        // 按钮
        btnRetryInterview = findViewById(R.id.btnRetryInterview)
        btnFinish = findViewById(R.id.btnFinish)
    }
    
    private fun setupUI() {
        btnRetryInterview.setOnClickListener {
            retryInterview()
        }
        
        btnFinish.setOnClickListener {
            finish()
        }
    }
    
    private fun displayScore(score: InterviewScore) {
        android.util.Log.d("InterviewScoreActivity", "开始显示评分: 总分=${score.overallScore}")
        
        // 显示总分
        overallScoreText.text = score.overallScore.toString()
        scoreLevelText.text = score.getScoreLevel()
        scoreLevelDescriptionText.text = score.getScoreLevelDescription()
        
        // 设置总分颜色
        val scoreColor = Color.parseColor(score.getScoreColor())
        overallScoreText.setTextColor(scoreColor)
        scoreLevelText.setTextColor(scoreColor)
        
        // 设置圆形进度条
        scoreCircularProgress.progress = score.overallScore
        scoreCircularProgress.setIndicatorColor(scoreColor)
        
        // 显示详细评分
        displayDetailedScores(score)
        
        // 显示评分理由
        scoringReasonText.text = score.scoringReason
        
        // 显示评价内容
        displayFeedback(score)
        
        // 显示统计信息
        displayStatistics(score)
        
        android.util.Log.d("InterviewScoreActivity", "评分显示完成")
    }
    
    private fun displayDetailedScores(score: InterviewScore) {
        // 沟通表达能力
        communicationProgress.progress = score.communicationScore
        communicationScoreText.text = score.communicationScore.toString()
        setProgressIndicatorColor(communicationProgress, score.communicationScore)
        
        // 技术专业能力
        technicalProgress.progress = score.technicalScore
        technicalScoreText.text = score.technicalScore.toString()
        setProgressIndicatorColor(technicalProgress, score.technicalScore)
        
        // 问题解决能力
        problemSolvingProgress.progress = score.problemSolvingScore
        problemSolvingScoreText.text = score.problemSolvingScore.toString()
        setProgressIndicatorColor(problemSolvingProgress, score.problemSolvingScore)
        
        // 自信度与临场表现
        confidenceProgress.progress = score.confidenceScore
        confidenceScoreText.text = score.confidenceScore.toString()
        setProgressIndicatorColor(confidenceProgress, score.confidenceScore)
        
        // 职业素养与专业度
        professionalismProgress.progress = score.professionalismScore
        professionalismScoreText.text = score.professionalismScore.toString()
        setProgressIndicatorColor(professionalismProgress, score.professionalismScore)
    }
    
    /**
     * 设置进度指示器颜色
     */
    private fun setProgressIndicatorColor(progressIndicator: com.google.android.material.progressindicator.LinearProgressIndicator, score: Int) {
        val color = when {
            score >= 80 -> Color.parseColor("#4CAF50") // 绿色
            score >= 70 -> Color.parseColor("#8BC34A") // 浅绿色
            score >= 60 -> Color.parseColor("#FFC107") // 黄色
            score >= 40 -> Color.parseColor("#FF9800") // 橙色
            else -> Color.parseColor("#F44336") // 红色
        }
        progressIndicator.setIndicatorColor(color)
    }
    
    
    private fun displayFeedback(score: InterviewScore) {
        // 详细评价
        detailedFeedbackText.text = score.detailedFeedback
        
        // 优点
        strengthsContainer.removeAllViews()
        score.strengths.forEach { strength ->
            val textView = TextView(this).apply {
                text = "• $strength"
                textSize = 12f
                setTextColor(resources.getColor(R.color.on_surface_variant, null))
                setPadding(0, 0, 0, resources.getDimensionPixelSize(R.dimen.spacing_small))
            }
            strengthsContainer.addView(textView)
        }
        
        // 改进建议
        improvementsContainer.removeAllViews()
        score.improvements.forEach { improvement ->
            val textView = TextView(this).apply {
                text = "• $improvement"
                textSize = 12f
                setTextColor(resources.getColor(R.color.on_surface_variant, null))
                setPadding(0, 0, 0, resources.getDimensionPixelSize(R.dimen.spacing_small))
            }
            improvementsContainer.addView(textView)
        }
        
        // 总体建议
        recommendationText.text = score.recommendation
    }
    
    private fun displayStatistics(score: InterviewScore) {
        // 面试时长
        val durationMinutes = score.interviewDuration / (1000 * 60)
        durationText.text = "${durationMinutes}分钟"
        
        // 回答问题数量
        questionsCountText.text = "${score.questionsAnswered}个"
        
        // 平均回答时间
        val avgResponseSeconds = score.averageResponseTime / 1000
        avgResponseTimeText.text = "${avgResponseSeconds}秒"
    }
    
    private fun retryInterview() {
        // 返回面试界面重新开始
        val intent = Intent(this, InterviewActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
