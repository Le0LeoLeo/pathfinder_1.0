package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.databinding.ActivityAiProcessingBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * AI智能處理頁面
 * 使用DeepSeek AI處理識別的文字內容並保存到數據庫
 */
@AndroidEntryPoint // 啟用Hilt依賴注入
class AiProcessingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiProcessingBinding
    private val viewModel: AiProcessingViewModel by viewModels() // 使用Hilt注入ViewModel

    private var fileType: String? = null
    private var recognizedText: String? = null
    private var fileUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiProcessingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 獲取傳入的參數
        fileType = intent.getStringExtra("file_type")
        recognizedText = intent.getStringExtra("recognized_text")
        fileUri = intent.getStringExtra("file_uri")

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // 設置標題
        supportActionBar?.title = "AI智能處理"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 顯示識別的文字
        recognizedText?.let { text ->
            binding.tvRecognizedText.text = text
        }

        // 顯示文件類型
        fileType?.let { type ->
            binding.tvFileType.text = "文件類型: $type"
        }
    }

    private fun setupClickListeners() {
        // 開始AI處理按鈕
        binding.btnStartAiProcessing.setOnClickListener {
            startAiProcessing()
        }

        // 保存到履歷按鈕 - 🆕 新增功能
        binding.btnSaveToResume.setOnClickListener {
            saveToResume()
        }

        // 查看提取結果按鈕
        binding.btnViewResults.setOnClickListener {
            viewExtractedResults()
        }

        // 重新處理按鈕
        binding.btnReprocess.setOnClickListener {
            startAiProcessing()
        }
    }

    private fun observeViewModel() {
        // 監聽AI處理結果
        viewModel.processingResult.observe(this) { result ->
            when (result) {
                is AiProcessingViewModel.ProcessingResult.Loading -> {
                    showLoading(true)
                }
                is AiProcessingViewModel.ProcessingResult.Success -> {
                    showLoading(false)
                    showProcessingResult(result.extractedData)
                }
                is AiProcessingViewModel.ProcessingResult.Error -> {
                    showLoading(false)
                    Toast.makeText(this, "AI處理失敗: ${result.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
        
        // 監聽保存結果 - 🆕 新增監聽器
        viewModel.saveResult.observe(this) { result ->
            when (result) {
                is AiProcessingViewModel.SaveResult.Loading -> {
                    showSaveLoading(true)
                }
                is AiProcessingViewModel.SaveResult.Success -> {
                    showSaveLoading(false)
                    Toast.makeText(this, "✅ ${result.message}", Toast.LENGTH_LONG).show()
                    // 保存成功後返回上一頁
                    finish()
                }
                is AiProcessingViewModel.SaveResult.Error -> {
                    showSaveLoading(false)
                    Toast.makeText(this, "❌ ${result.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun startAiProcessing() {
        val text = recognizedText ?: ""
        val type = fileType ?: ""
        
        if (text.isBlank()) {
            Toast.makeText(this, "沒有可處理的文字內容", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.processWithAi(text, type)
    }

    private fun showProcessingResult(extractedData: Map<String, Any>) {
        // 顯示提取的數據，使用更友好的格式
        val resultText = buildString {
            append("📋 提取的數據：\n\n")
            extractedData.forEach { (key, value) ->
                // 將key轉換為更友好的中文顯示
                val friendlyKey = when(key) {
                    "certificate_name", "certificateName" -> "證書名稱"
                    "issuing_organization", "issuingOrganization" -> "發證機構"
                    "issue_date", "issueDate" -> "發證日期"
                    "grade" -> "成績/等級"
                    "title", "awardName" -> "獎項名稱"
                    "organization" -> "頒發機構"
                    "date", "awardDate" -> "獲獎日期"
                    "award_level", "level" -> "獎項等級"
                    "description" -> "描述"
                    "gradeLevel", "grade_level" -> "年級"
                    "semester" -> "學期"
                    "academicYear", "academic_year" -> "學年"
                    "subjects" -> "科目成績"
                    "overallGpa", "gpa" -> "平均成績"
                    "ranking", "rank" -> "排名"
                    else -> key
                }
                append("• $friendlyKey: $value\n")
            }
        }
        
        binding.tvExtractedData.text = resultText
        binding.layoutResults.visibility = android.view.View.VISIBLE
        
        // 啟用操作按鈕
        binding.btnViewResults.isEnabled = true
        binding.btnSaveToResume.isEnabled = true // 🆕 啟用保存按鈕
    }
    
    /**
     * 🆕 保存數據到履歷數據庫
     */
    private fun saveToResume() {
        viewModel.saveToDatabase()
    }
    
    /**
     * 🆕 顯示/隱藏保存加載狀態
     */
    private fun showSaveLoading(show: Boolean) {
        binding.btnSaveToResume.isEnabled = !show
        binding.btnSaveToResume.text = if (show) "💾 保存中..." else "💾 保存到履歷"
    }

    private fun viewExtractedResults() {
        // 跳轉到資料管理頁面
        val intent = Intent(this, DataManagementActivity::class.java).apply {
            putExtra("file_type", fileType)
            putExtra("extracted_data", HashMap(viewModel.getExtractedData().mapValues { it.value.toString() }))
        }
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnStartAiProcessing.isEnabled = !show
        binding.btnStartAiProcessing.text = if (show) "AI處理中..." else "開始AI處理"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
