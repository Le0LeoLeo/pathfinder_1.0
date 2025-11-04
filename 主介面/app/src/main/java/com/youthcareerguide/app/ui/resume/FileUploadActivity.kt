package com.youthcareerguide.app.ui.resume

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.youthcareerguide.app.databinding.ActivityFileUploadBinding
import com.youthcareerguide.app.ui.resume.utils.BaiduOcrService
import com.youthcareerguide.app.ui.resume.utils.FileTypeDetector
import java.io.InputStream

/**
 * 文件上傳和OCR識別頁面
 */
class FileUploadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFileUploadBinding
    private lateinit var viewModel: FileUploadViewModel
    private lateinit var ocrService: BaiduOcrService
    private lateinit var fileTypeDetector: FileTypeDetector

    private var selectedFileUri: Uri? = null
    private var selectedFileType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFileUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ocrService = BaiduOcrService()
        fileTypeDetector = FileTypeDetector()
        viewModel = ViewModelProvider(this)[FileUploadViewModel::class.java]

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // 設置標題
        supportActionBar?.title = "文件識別"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 設置提示文字
        binding.tvDescription.text = "請先選擇文件內容類型，然後上傳文件"
        
        // 初始時只顯示類型選擇
        binding.cardTypeSelection.visibility = android.view.View.VISIBLE
        binding.cardFileSelection.visibility = android.view.View.GONE
        binding.btnStartRecognition.isEnabled = false
    }

    private fun setupClickListeners() {
        // 類型選擇按鈕 - 獎狀
        binding.btnTypeAward.setOnClickListener {
            selectFileType("獎狀")
        }
        
        // 類型選擇按鈕 - 證書
        binding.btnTypeCertificate.setOnClickListener {
            selectFileType("證書")
        }
        
        // 類型選擇按鈕 - 成績表
        binding.btnTypeGrade.setOnClickListener {
            selectFileType("成績表")
        }
        
        // 選擇文件按鈕
        binding.btnSelectFile.setOnClickListener {
            openFilePicker()
        }

        // 開始識別按鈕
        binding.btnStartRecognition.setOnClickListener {
            startRecognition()
        }

        // 重新選擇按鈕
        binding.btnReselect.setOnClickListener {
            openFilePicker()
        }
    }
    
    /**
     * 選擇文件類型
     * 選擇後顯示文件上傳區域
     */
    private fun selectFileType(type: String) {
        selectedFileType = type
        
        // 隱藏類型選擇區域
        binding.cardTypeSelection.visibility = android.view.View.GONE
        
        // 顯示文件上傳區域
        binding.cardFileSelection.visibility = android.view.View.VISIBLE
        binding.tvFileType.text = "已選擇類型：$type"
        binding.tvDescription.text = "請上傳 $type 文件（支持 PNG、JPG、PDF 等格式）"
        
        // 提示用戶
        Toast.makeText(this, "✅ 已選擇 $type，請上傳文件", Toast.LENGTH_SHORT).show()
    }

    private fun observeViewModel() {
        viewModel.recognitionResult.observe(this) { result ->
            when (result) {
                is FileUploadViewModel.RecognitionResult.Loading -> {
                    showLoading(true)
                }
                is FileUploadViewModel.RecognitionResult.Success -> {
                    showLoading(false)
                    showRecognitionResult(result.text)
                }
                is FileUploadViewModel.RecognitionResult.Error -> {
                    showLoading(false)
                    Toast.makeText(this, "識別失敗: ${result.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        
        try {
            startActivityForResult(
                Intent.createChooser(intent, "選擇文件"),
                REQUEST_CODE_FILE_PICKER
            )
        } catch (e: Exception) {
            Toast.makeText(this, "無法打開文件選擇器", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == REQUEST_CODE_FILE_PICKER && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                handleSelectedFile(uri)
            }
        }
    }

    private fun handleSelectedFile(uri: Uri) {
        try {
            // 获取文件信息
            val fileName = getFileName(uri)
            val fileFormat = fileTypeDetector.detectFileType(fileName)
            
            // 保存文件URI
            selectedFileUri = uri
            
            // 顯示文件信息
            binding.tvSelectedFile.text = "✅ 已選擇: $fileName ($fileFormat)"
            binding.tvSelectedFile.visibility = android.view.View.VISIBLE
            binding.btnSelectFile.text = "重新選擇文件"
            
            // 啟用開始識別按鈕
            binding.btnStartRecognition.isEnabled = true
            
            Toast.makeText(this, "✅ 文件已選擇，點擊「開始識別」", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Toast.makeText(this, "文件處理失敗: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startRecognition() {
        selectedFileUri?.let { uri ->
            try {
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                val fileBytes = inputStream?.readBytes()
                
                if (fileBytes != null) {
                    // 檢查是否為可直接提取文字的格式
                    if (fileTypeDetector.canExtractTextDirectly(selectedFileType ?: "")) {
                        // 直接提取文字
                        val text = fileTypeDetector.extractTextDirectly(fileBytes, selectedFileType ?: "")
                        if (text.isNotEmpty()) {
                            showRecognitionResult(text)
                        } else {
                            // 如果直接提取失敗，使用OCR
                            performOcrRecognition(fileBytes)
                        }
                    } else {
                        // 使用OCR識別
                        performOcrRecognition(fileBytes)
                    }
                } else {
                    Toast.makeText(this, "無法讀取文件", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "文件處理失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performOcrRecognition(fileBytes: ByteArray) {
        val base64Image = ocrService.imageToBase64(fileBytes)
        viewModel.performOcrRecognition(base64Image)
    }

    private fun showRecognitionResult(text: String) {
        binding.tvRecognitionResult.text = text
        binding.layoutResult.visibility = android.view.View.VISIBLE
        
        // ✅ 優化：顯示明確的"下一步"按鈕並自動跳轉
        binding.btnAiProcess.apply {
            setText("✅ 下一步：AI智能提取")
            isEnabled = true
            
            // 設置成功按鈕顏色（綠色）
            setBackgroundColor(resources.getColor(android.R.color.holo_green_light, null))
            setTextColor(resources.getColor(android.R.color.white, null))
            
            setOnClickListener {
                // 跳轉到AI處理頁面
                val intent = Intent(this@FileUploadActivity, AiProcessingActivity::class.java).apply {
                    putExtra("file_type", selectedFileType)
                    putExtra("recognized_text", text)
                    putExtra("file_uri", selectedFileUri.toString())
                }
                startActivity(intent)
            }
        }
        
        // ✅ 顯示提示Toast
        Toast.makeText(
            this,
            "✅ 識別成功！3秒後自動跳轉到數據提取...",
            Toast.LENGTH_SHORT
        ).show()
        
        // ✅ 3秒後自動跳轉（給用戶查看原始文字的時間）
        binding.btnAiProcess.postDelayed({
            if (!isFinishing && !isDestroyed) {
                binding.btnAiProcess.performClick()
            }
        }, 3000)
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnStartRecognition.isEnabled = !show
        binding.btnStartRecognition.text = if (show) "識別中..." else "開始識別"
    }

    private fun getFileName(uri: Uri): String {
        var fileName = "未知文件"
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = it.getString(nameIndex)
                }
            }
        }
        return fileName
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    companion object {
        private const val REQUEST_CODE_FILE_PICKER = 1001
    }
}
