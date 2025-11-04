package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.databinding.ActivityResumeBinding
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import dagger.hilt.android.AndroidEntryPoint

/**
 * 履歷功能主頁面
 * 包含新增資料、檢視資料、生成履歷等功能
 */
@AndroidEntryPoint
class ResumeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResumeBinding
    private val viewModel: ResumeViewModel by viewModels()
    private lateinit var userProfileManager: UserProfileManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResumeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileManager = UserProfileManager(this)
        
        // 移除強制用戶資料檢查，讓用戶直接進入履歷功能
        setupUI()
        setupClickListeners()
        observeViewModel()
    }


    private fun setupUI() {
        // 設置標題
        supportActionBar?.title = "履歷編寫"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 設置統計數據顯示
        binding.tvCertificateCount.text = "0"
        binding.tvVolunteerHours.text = "0小時"
        binding.tvAwardCount.text = "0"
        binding.tvGrade1Status.text = "未加入"
        binding.tvGrade2Status.text = "未加入"
        binding.tvGrade3Status.text = "未加入"
    }

    private fun setupClickListeners() {
        // 新增資料按鈕
        binding.btnAddData.setOnClickListener {
            startActivity(Intent(this, FileUploadActivity::class.java))
        }

        // 目前資料檢視按鈕
        binding.btnViewData.setOnClickListener {
            startActivity(Intent(this, DataManagementActivity::class.java))
        }

        // 生成履歷按鈕
        binding.btnGenerateResume.setOnClickListener {
            startActivity(Intent(this, ResumeEditorActivity::class.java))
        }
    }

    private fun observeViewModel() {
        // 觀察證書數量
        viewModel.certificateCount.observe(this) { count ->
            binding.tvCertificateCount.text = count.toString()
        }
        
        // 觀察獎項數量
        viewModel.awardCount.observe(this) { count ->
            binding.tvAwardCount.text = count.toString()
        }
        
        // 觀察義工時數
        viewModel.volunteerHours.observe(this) { hours ->
            binding.tvVolunteerHours.text = "${hours}小時"
        }
        
        // 觀察成績表狀態
        viewModel.gradeReports.observe(this) { gradeReports ->
            updateGradeStatusUI(gradeReports)
        }
    }


    private fun updateGradeStatusUI(gradeReports: List<com.youthcareerguide.app.data.model.GradeReport>) {
        val hasGrade1 = gradeReports.any { it.gradeLevel.contains("一") }
        val hasGrade2 = gradeReports.any { it.gradeLevel.contains("二") }
        val hasGrade3 = gradeReports.any { it.gradeLevel.contains("三") }
        
        binding.tvGrade1Status.text = if (hasGrade1) "已加入" else "未加入"
        binding.tvGrade2Status.text = if (hasGrade2) "已加入" else "未加入"
        binding.tvGrade3Status.text = if (hasGrade3) "已加入" else "未加入"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
