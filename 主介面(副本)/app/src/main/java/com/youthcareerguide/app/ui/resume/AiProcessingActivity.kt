package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.youthcareerguide.app.databinding.ActivityAiProcessingBinding

/**
 * AI智能處理頁面
 * 使用DeepSeek AI處理識別的文字內容
 */
class AiProcessingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAiProcessingBinding
    private lateinit var viewModel: AiProcessingViewModel

    private var fileType: String? = null
    private var recognizedText: String? = null
    private var fileUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiProcessingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AiProcessingViewModel::class.java]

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
                    Toast.makeText(this, "AI處理失敗: ${result.message}", Toast.LENGTH_SHORT).show()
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
        // 顯示提取的數據
        val resultText = buildString {
            extractedData.forEach { (key, value) ->
                append("$key: $value\n")
            }
        }
        
        binding.tvExtractedData.text = resultText
        binding.layoutResults.visibility = android.view.View.VISIBLE
        
        // 啟用查看結果按鈕
        binding.btnViewResults.isEnabled = true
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
