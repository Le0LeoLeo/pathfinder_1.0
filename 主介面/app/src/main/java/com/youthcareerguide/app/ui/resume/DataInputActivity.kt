package com.youthcareerguide.app.ui.resume

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.databinding.ActivityDataInputBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DataInputActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDataInputBinding
    private val viewModel: DataInputViewModel by viewModels()
    
    private var dataType: String = ""
    private var selectedFileUri: Uri? = null
    
    // 文件選擇器
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedFileUri = uri
                processSelectedFile(uri)
            }
        }
    }
    
    // 相機拍照
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.extras?.get("data")?.let { bitmap ->
                // 處理拍照結果
                viewModel.processCameraImage(bitmap as android.graphics.Bitmap)
            }
        }
    }
    
    // 權限請求
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "需要相機權限才能拍照", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDataInputBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        dataType = intent.getStringExtra("DATA_TYPE") ?: ""
        
        setupToolbar()
        setupUI()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = when (dataType) {
                "certificate" -> "新增證書"
                "award" -> "新增獎項"
                "volunteer" -> "新增義工記錄"
                "grade_report" -> "新增成績表"
                else -> "新增資料"
            }
        }
    }
    
    private fun setupUI() {
        // 根據資料類型設置UI
        when (dataType) {
            "certificate" -> {
                binding.apply {
                    tilField1.hint = "證書名稱"
                    tilField2.hint = "發證單位"
                    tilField3.hint = "取得時間"
                    tilField4.hint = "成績/等級/相關細節"
                    tilField4.visibility = View.VISIBLE
                }
            }
            "award" -> {
                binding.apply {
                    tilField1.hint = "獎項名稱"
                    tilField2.hint = "頒獎單位"
                    tilField3.hint = "獲獎時間"
                    tilField4.hint = "成績/等級/相關細節"
                    tilField4.visibility = View.VISIBLE
                }
            }
            "volunteer" -> {
                binding.apply {
                    tilField1.hint = "機構名稱"
                    tilField2.hint = "活動名稱"
                    tilField3.hint = "服務時間"
                    tilField4.hint = "服務時數"
                    tilField4.visibility = View.VISIBLE
                    tilField5.hint = "服務內容描述"
                    tilField5.visibility = View.VISIBLE
                }
            }
            "grade_report" -> {
                binding.apply {
                    tilField1.hint = "年級 (高一/高二/高三)"
                    tilField2.hint = "學期"
                    tilField3.hint = "總平均"
                    tilField4.hint = "排名"
                    tilField4.visibility = View.VISIBLE
                }
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnDocumentRecognition.setOnClickListener {
            showFileSelectionDialog()
        }
        
        binding.btnSave.setOnClickListener {
            saveData()
        }
    }
    
    private fun showFileSelectionDialog() {
        val options = arrayOf("選擇文件", "拍照")
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("選擇文件來源")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openFilePicker()
                    1 -> checkCameraPermissionAndOpen()
                }
            }
            .show()
    }
    
    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "image/*",
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            ))
        }
        filePickerLauncher.launch(Intent.createChooser(intent, "選擇文件"))
    }
    
    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(intent)
    }
    
    private fun processSelectedFile(uri: Uri) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnDocumentRecognition.isEnabled = false
        
        lifecycleScope.launch {
            try {
                viewModel.processDocument(uri, dataType)
            } catch (e: Exception) {
                Toast.makeText(this@DataInputActivity, "處理文件失敗: ${e.message}", Toast.LENGTH_LONG).show()
                binding.progressBar.visibility = View.GONE
                binding.btnDocumentRecognition.isEnabled = true
            }
        }
    }
    
    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnDocumentRecognition.isEnabled = !isLoading
        }
        
        viewModel.extractedData.observe(this) { data ->
            data?.let {
                fillFormWithExtractedData(it)
            }
        }
        
        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun fillFormWithExtractedData(data: Map<String, String>) {
        when (dataType) {
            "certificate" -> {
                binding.etField1.setText(data["name"] ?: "")
                binding.etField2.setText(data["organization"] ?: "")
                binding.etField3.setText(data["date"] ?: "")
                binding.etField4.setText(data["details"] ?: "")
            }
            "award" -> {
                binding.etField1.setText(data["name"] ?: "")
                binding.etField2.setText(data["organization"] ?: "")
                binding.etField3.setText(data["date"] ?: "")
                binding.etField4.setText(data["details"] ?: "")
            }
            "volunteer" -> {
                binding.etField1.setText(data["organization"] ?: "")
                binding.etField2.setText(data["activity"] ?: "")
                binding.etField3.setText(data["date"] ?: "")
                binding.etField4.setText(data["hours"] ?: "")
                binding.etField5.setText(data["description"] ?: "")
            }
            "grade_report" -> {
                binding.etField1.setText(data["grade_level"] ?: "")
                binding.etField2.setText(data["semester"] ?: "")
                binding.etField3.setText(data["gpa"] ?: "")
                binding.etField4.setText(data["rank"] ?: "")
            }
        }
    }
    
    private fun saveData() {
        val field1 = binding.etField1.text.toString().trim()
        val field2 = binding.etField2.text.toString().trim()
        val field3 = binding.etField3.text.toString().trim()
        val field4 = binding.etField4.text.toString().trim()
        val field5 = binding.etField5.text.toString().trim()
        
        if (field1.isEmpty() || field2.isEmpty() || field3.isEmpty()) {
            Toast.makeText(this, "請填寫必要欄位", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            try {
                viewModel.saveData(dataType, field1, field2, field3, field4, field5, selectedFileUri)
                Toast.makeText(this@DataInputActivity, "資料保存成功", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@DataInputActivity, "保存失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
