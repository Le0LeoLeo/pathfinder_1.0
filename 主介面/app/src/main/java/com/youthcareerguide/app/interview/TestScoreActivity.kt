package com.youthcareerguide.app.interview

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.data.InterviewScore

/**
 * 测试评分界面的Activity
 */
class TestScoreActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_test_score)
        
        val btnTestScore = findViewById<Button>(R.id.btnTestScore)
        btnTestScore.setOnClickListener {
            testScoreInterface()
        }
    }
    
    private fun testScoreInterface() {
        try {
            // 创建测试评分数据
            val testScore = InterviewScore(
                overallScore = 85,
                communicationScore = 88,
                technicalScore = 82,
                problemSolvingScore = 80,
                confidenceScore = 85,
                professionalismScore = 90,
                detailedFeedback = "您在面试中展现了良好的专业素养和沟通能力。回答问题时逻辑清晰，表达流畅。建议在技术深度方面继续提升，增强对复杂问题的分析能力。",
                strengths = listOf(
                    "回答逻辑清晰，表达流畅",
                    "展现了良好的学习能力",
                    "态度积极，准备充分"
                ),
                improvements = listOf(
                    "提升技术深度，多关注行业前沿",
                    "增强对复杂问题的分析能力",
                    "多练习项目经验的总结和表达"
                ),
                recommendation = "整体表现良好，建议继续提升专业技能，多参与实际项目，增强实战经验。同时可以多练习面试技巧，提升自信心。",
                scoringReason = "测试评分数据",
                interviewDuration = 15 * 60 * 1000, // 15分钟
                questionsAnswered = 8,
                averageResponseTime = 45 * 1000, // 45秒
                emotionAnalysis = mapOf(
                    "自信" to 3,
                    "平静" to 4,
                    "紧张" to 1
                )
            )
            
            android.util.Log.d("TestScoreActivity", "创建测试评分数据成功")
            
            // 跳转到评分界面
            val intent = Intent(this, InterviewScoreActivity::class.java)
            intent.putExtra("interview_score", testScore)
            android.util.Log.d("TestScoreActivity", "准备启动评分界面")
            startActivity(intent)
            android.util.Log.d("TestScoreActivity", "评分界面启动成功")
            
        } catch (e: Exception) {
            android.util.Log.e("TestScoreActivity", "测试评分界面失败: ${e.message}")
            e.printStackTrace()
        }
    }
}
