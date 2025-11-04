package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.youthcareerguide.app.databinding.ActivityDataManagementBinding

/**
 * 資料管理頁面
 * 用於查看、編輯和管理提取的資料
 */
class DataManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDataManagementBinding
    private lateinit var viewModel: DataManagementViewModel

    private var fileType: String? = null
    private var extractedData: Map<String, Any>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDataManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[DataManagementViewModel::class.java]

        // 獲取傳入的參數
        fileType = intent.getStringExtra("file_type")
        extractedData = intent.getSerializableExtra("extracted_data") as? Map<String, Any>

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // 設置標題
        supportActionBar?.title = "資料管理"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 顯示文件類型
        fileType?.let { type ->
            binding.tvFileType.text = "文件類型: $type"
        }

        // 顯示提取的資料
        displayExtractedData()
    }

    private fun setupClickListeners() {
        // 保存資料按鈕
        binding.btnSaveData.setOnClickListener {
            saveData()
        }

        // 編輯資料按鈕
        binding.btnEditData.setOnClickListener {
            editData()
        }

        // 查看所有資料按鈕
        binding.btnViewAllData.setOnClickListener {
            viewAllData()
        }

        // 生成履歷按鈕
        binding.btnGenerateResume.setOnClickListener {
            generateResume()
        }
    }

    private fun observeViewModel() {
        viewModel.saveResult.observe(this) { result ->
            when (result) {
                is DataManagementViewModel.SaveResult.Loading -> {
                    showLoading(true)
                }
                is DataManagementViewModel.SaveResult.Success -> {
                    showLoading(false)
                    Toast.makeText(this, "資料保存成功", Toast.LENGTH_SHORT).show()
                }
                is DataManagementViewModel.SaveResult.Error -> {
                    showLoading(false)
                    Toast.makeText(this, "保存失敗: ${result.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun displayExtractedData() {
        extractedData?.let { data ->
            val displayText = buildString {
                data.forEach { (key, value) ->
                    append("$key: $value\n")
                }
            }
            binding.tvExtractedData.text = displayText
        }
    }

    private fun saveData() {
        extractedData?.let { data ->
            fileType?.let { type ->
                viewModel.saveData(data, type)
            }
        }
    }

    private fun editData() {
        // 跳轉到編輯頁面
        val intent = Intent(this, UserProfileActivity::class.java).apply {
            putExtra("file_type", fileType)
            putExtra("extracted_data", extractedData as? java.io.Serializable)
        }
        startActivity(intent)
    }

    private fun viewAllData() {
        // 跳轉到資料列表頁面
        val intent = Intent(this, DataManagementActivity::class.java).apply {
            putExtra("file_type", fileType)
        }
        startActivity(intent)
    }

    private fun generateResume() {
        // 跳轉到履歷生成頁面
        val intent = Intent(this, ResumeEditorActivity::class.java)
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnSaveData.isEnabled = !show
        binding.btnSaveData.text = if (show) "保存中..." else "保存資料"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
