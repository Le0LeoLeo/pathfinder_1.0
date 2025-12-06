package com.interviewapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.interviewapp.data.UserSurvey
import com.youthcareerguide.app.BaseActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityUserSurveyBinding
import kotlinx.coroutines.launch
import com.interviewapp.data.InterviewLanguage

class UserSurveyActivity : BaseActivity() {
    
    private lateinit var binding: ActivityUserSurveyBinding
    private var currentSurvey = UserSurvey()
    private var interviewLanguage: InterviewLanguage = InterviewLanguage.MANDARIN
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserSurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        interviewLanguage = intent.getStringExtra("interview_language")?.let {
            runCatching { InterviewLanguage.valueOf(it) }.getOrNull()
        } ?: InterviewLanguage.MANDARIN
        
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
            .setTitle(R.string.survey_skip_title)
            .setMessage(R.string.survey_skip_message)
            .setPositiveButton(R.string.survey_confirm) { _, _ ->
                startInterviewWithDefaultSurvey()
            }
            .setNegativeButton(R.string.survey_cancel, null)
            .show()
    }
    
    private fun startInterview() {
        if (!currentSurvey.isComplete()) {
            Toast.makeText(this, R.string.survey_incomplete, Toast.LENGTH_SHORT).show()
            return
        }
        
        // 显示确认对话框
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.survey_start_title)
            .setMessage(R.string.survey_start_message)
            .setPositiveButton(R.string.survey_start_confirm) { _, _ ->
                startInterviewWithSurvey()
            }
            .setNegativeButton(R.string.survey_cancel, null)
            .show()
    }
    
    private fun startInterviewWithSurvey() {
        lifecycleScope.launch {
            try {
                // 创建Intent并传递调查数据
                val intent = Intent(this@UserSurveyActivity, InterviewActivity::class.java).apply {
                    putExtra("user_survey", currentSurvey)
                    putExtra("interview_language", interviewLanguage.name)
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@UserSurveyActivity, getString(R.string.interview_start_failed, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun startInterviewWithDefaultSurvey() {
        lifecycleScope.launch {
            try {
                // 使用默认调查数据
                val defaultSurvey = UserSurvey(
                    name = getString(R.string.survey_default_name),
                    profession = getString(R.string.survey_default_profession),
                    experience = getString(R.string.survey_default_experience),
                    targetPosition = getString(R.string.survey_default_position)
                )
                
                val intent = Intent(this@UserSurveyActivity, InterviewActivity::class.java).apply {
                    putExtra("user_survey", defaultSurvey)
                    putExtra("interview_language", interviewLanguage.name)
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@UserSurveyActivity, getString(R.string.interview_start_failed, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onBackPressed() {
        // 显示确认对话框
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.survey_exit_title)
            .setMessage(R.string.survey_exit_message)
            .setPositiveButton(R.string.survey_exit_confirm) { _, _ ->
                super.onBackPressed()
            }
            .setNegativeButton(R.string.survey_cancel, null)
            .show()
    }
}

