package com.interviewapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.interviewapp.data.UserSurvey
import com.interviewapp.databinding.ActivityUserSurveyBinding
import kotlinx.coroutines.launch

class UserSurveyActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityUserSurveyBinding
    private var currentSurvey = UserSurvey()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserSurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupTextWatchers()
        updateProgress()
    }
    
    private fun setupUI() {
        binding.apply {
            // 设置标题
            titleText.text = getString(R.string.survey_title)
            subtitleText.text = getString(R.string.survey_subtitle)
            
            // 跳过按钮
            btnSkip.setOnClickListener {
                skipSurvey()
            }
            
            // 开始面试按钮
            btnStartInterview.setOnClickListener {
                startInterview()
            }
        }
    }
    
    private fun setupTextWatchers() {
        // 为所有输入框添加文本监听器
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateSurveyData()
                updateProgress()
            }
        }
        
        binding.apply {
            editName.addTextChangedListener(textWatcher)
            editProfession.addTextChangedListener(textWatcher)
            editExperience.addTextChangedListener(textWatcher)
            editEducation.addTextChangedListener(textWatcher)
            editSkills.addTextChangedListener(textWatcher)
            editTargetPosition.addTextChangedListener(textWatcher)
            editCompanyType.addTextChangedListener(textWatcher)
            editInterviewType.addTextChangedListener(textWatcher)
            editDifficulty.addTextChangedListener(textWatcher)
            editFocusAreas.addTextChangedListener(textWatcher)
        }
    }
    
    private fun updateSurveyData() {
        binding.apply {
            currentSurvey = currentSurvey.copy(
                name = editName.text.toString().trim(),
                profession = editProfession.text.toString().trim(),
                experience = editExperience.text.toString().trim(),
                education = editEducation.text.toString().trim(),
                skills = editSkills.text.toString().trim(),
                targetPosition = editTargetPosition.text.toString().trim(),
                companyType = editCompanyType.text.toString().trim(),
                interviewType = editInterviewType.text.toString().trim(),
                difficulty = editDifficulty.text.toString().trim(),
                focusAreas = editFocusAreas.text.toString().trim()
            )
        }
    }
    
    private fun updateProgress() {
        val completionPercentage = currentSurvey.getCompletionPercentage()
        
        binding.apply {
            progressBar.progress = completionPercentage
            progressText.text = "$completionPercentage%"
            
            // 根据完成度启用/禁用开始面试按钮
            btnStartInterview.isEnabled = completionPercentage >= 40 // 至少40%完成度
        }
    }
    
    private fun skipSurvey() {
        // 显示确认对话框
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("跳过调查")
            .setMessage("跳过调查将使用默认设置开始面试，您确定要跳过吗？")
            .setPositiveButton("确定") { _, _ ->
                startInterviewWithDefaultSurvey()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun startInterview() {
        if (!currentSurvey.isComplete()) {
            Toast.makeText(this, "请至少填写姓名、专业、经验和目标职位", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 显示确认对话框
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("开始面试")
            .setMessage("将根据您的背景信息生成个性化面试问题，确定开始吗？")
            .setPositiveButton("开始") { _, _ ->
                startInterviewWithSurvey()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun startInterviewWithSurvey() {
        lifecycleScope.launch {
            try {
                // 创建Intent并传递调查数据
                val intent = Intent(this@UserSurveyActivity, InterviewActivity::class.java).apply {
                    putExtra("user_survey", currentSurvey)
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@UserSurveyActivity, "启动面试失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun startInterviewWithDefaultSurvey() {
        lifecycleScope.launch {
            try {
                // 使用默认调查数据
                val defaultSurvey = UserSurvey(
                    name = "用户",
                    profession = "通用",
                    experience = "不限",
                    targetPosition = "通用职位"
                )
                
                val intent = Intent(this@UserSurveyActivity, InterviewActivity::class.java).apply {
                    putExtra("user_survey", defaultSurvey)
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@UserSurveyActivity, "启动面试失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onBackPressed() {
        // 显示确认对话框
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("退出调查")
            .setMessage("确定要退出调查吗？未保存的信息将丢失。")
            .setPositiveButton("退出") { _, _ ->
                super.onBackPressed()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
