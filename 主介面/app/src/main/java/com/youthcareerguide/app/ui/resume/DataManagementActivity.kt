package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityDataManagementBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 資料管理頁面
 * 用於查看、編輯和管理提取的資料
 * 支持兩種模式：
 * 1. 查看所有已保存的數據（默認）
 * 2. 查看/編輯單個文件的提取數據（需要傳遞 file_type 和 extracted_data）
 */
@AndroidEntryPoint
class DataManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDataManagementBinding
    private lateinit var viewModel: DataManagementViewModel
    private val resumeViewModel: ResumeViewModel by viewModels()
    private lateinit var dataAdapter: ResumeDataAdapter

    private var fileType: String? = null
    private var extractedData: Map<String, Any>? = null
    private var isViewAllMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDataManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[DataManagementViewModel::class.java]

        // 獲取傳入的參數
        fileType = intent.getStringExtra("file_type")
        extractedData = intent.getSerializableExtra("extracted_data") as? Map<String, Any>
        
        // 判斷模式：如果沒有傳遞參數，則為查看所有數據模式
        isViewAllMode = (fileType == null && extractedData == null)

        setupUI()
        setupClickListeners()
        observeViewModel()
        
        // 如果是查看所有數據模式，加載所有數據
        if (isViewAllMode) {
            loadAllData()
        }
    }

    private fun setupUI() {
        // 設置標題
        supportActionBar?.title = if (isViewAllMode) "所有履歷資料" else "資料管理"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // ✅ 優化：統一使用 RecyclerView 顯示，移除模式切換的複雜邏輯
        binding.tvFileType.text = if (isViewAllMode) {
            "📊 所有已保存的履歷數據"
        } else {
            "文件類型: $fileType"
        }
        
        // 統一顯示 RecyclerView，隱藏舊的 TextView 模式
        binding.recyclerViewData.visibility = View.VISIBLE
        binding.scrollViewData.visibility = View.GONE
        
        // 設置 RecyclerView（支持分類顯示）
        dataAdapter = ResumeDataAdapter(
            onItemClick = { item -> onItemClicked(item) },
            onEditClick = { item -> showEditDialog(item) },
            onDeleteClick = { item -> showDeleteConfirmation(item) }
        )
        binding.recyclerViewData.apply {
            layoutManager = LinearLayoutManager(this@DataManagementActivity)
            adapter = dataAdapter
            
            // ✅ 添加分類分隔線
            addItemDecoration(androidx.recyclerview.widget.DividerItemDecoration(
                this@DataManagementActivity,
                androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
            ))
        }
        
        // ✅ 調整按鈕顯示
        if (isViewAllMode) {
            // 查看所有數據模式：隱藏保存/編輯按鈕
            binding.btnSaveData.visibility = View.GONE
            binding.btnEditData.visibility = View.GONE
            binding.btnViewAllData.visibility = View.GONE
            
            // 顯示生成履歷按鈕
            binding.btnGenerateResume.visibility = View.VISIBLE
        } else {
            // 單個文件模式：保留保存和編輯按鈕
            binding.btnSaveData.visibility = View.VISIBLE
            binding.btnEditData.visibility = View.VISIBLE
            binding.btnViewAllData.visibility = View.VISIBLE
            binding.btnGenerateResume.visibility = View.GONE
        }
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

    /**
     * 加載所有已保存的數據
     */
    private fun loadAllData() {
        resumeViewModel.allResumeData.observe(this) { dataList ->
            if (dataList.isEmpty()) {
                binding.tvExtractedData.text = """
                    📭 暫無數據
                    
                    您還沒有添加任何履歷數據。
                    
                    建議：
                    • 點擊「新增資料」添加數據
                    • 使用「添加示例數據」快速開始
                """.trimIndent()
            } else {
                displayAllData(dataList)
            }
        }
    }
    
    /**
     * 顯示所有數據的列表（優化：統一使用RecyclerView）
     */
    private fun displayAllData(dataList: List<ResumeDataItem>) {
        // ✅ 統一使用 RecyclerView 顯示，移除 TextView 兼容代碼
        dataAdapter.submitList(dataList)
        
        // ✅ 如果數據為空，顯示空狀態提示
        if (dataList.isEmpty()) {
            binding.tvExtractedData.visibility = View.VISIBLE
            binding.tvExtractedData.text = """
                📭 暫無數據
                
                您還沒有添加任何履歷數據。
                
                建議：
                • 點擊「新增資料」添加數據
                • 使用「添加示例數據」快速開始
            """.trimIndent()
            binding.recyclerViewData.visibility = View.GONE
        } else {
            binding.tvExtractedData.visibility = View.GONE
            binding.recyclerViewData.visibility = View.VISIBLE
            
            // ✅ 顯示數據統計
            updateDataStatistics(dataList)
        }
    }
    
    /**
     * 更新數據統計顯示
     */
    private fun updateDataStatistics(dataList: List<ResumeDataItem>) {
        val certificates = dataList.filter { it.type == "證書" }
        val awards = dataList.filter { it.type == "獎狀" }
        val volunteers = dataList.filter { it.type == "義工" }
        val grades = dataList.filter { it.type == "成績" }
        
        // 更新標題，顯示統計信息
        val statsText = "證書: ${certificates.size} | 獎狀: ${awards.size} | 義工: ${volunteers.size} | 成績: ${grades.size}"
        binding.tvFileType.text = "📊 $statsText"
    }
    
    /**
     * 項目點擊事件
     */
    private fun onItemClicked(item: ResumeDataItem) {
        Toast.makeText(this, "點擊了: ${item.title}", Toast.LENGTH_SHORT).show()
    }
    
    /**
     * 顯示編輯對話框
     */
    private fun showEditDialog(item: ResumeDataItem) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_resume_data, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        
        // 獲取視圖元素
        val tvDialogTitle = dialogView.findViewById<android.widget.TextView>(R.id.tvDialogTitle)
        val tvType = dialogView.findViewById<android.widget.TextView>(R.id.tvType)
        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
        
        val layoutCertificate = dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutCertificate)
        val layoutAward = dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutAward)
        val layoutVolunteer = dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutVolunteer)
        val layoutGrade = dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutGrade)
        
        // 設置標題和類型
        tvDialogTitle.text = "編輯${item.type}"
        tvType.text = item.type
        
        // 根據類型顯示不同的編輯字段
        when (item.type) {
            "證書" -> setupCertificateEdit(dialogView, item, dialog)
            "獎狀" -> setupAwardEdit(dialogView, item, dialog)
            "義工" -> setupVolunteerEdit(dialogView, item, dialog)
            "成績" -> setupGradeEdit(dialogView, item, dialog)
        }
        
        // 取消按鈕
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    /**
     * 設置證書編輯
     */
    private fun setupCertificateEdit(
        dialogView: android.view.View,
        item: ResumeDataItem,
        dialog: AlertDialog
    ) {
        dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutCertificate).visibility = View.VISIBLE
        
        val etName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCertificateName)
        val etOrganization = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCertificateOrganization)
        val etGrade = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCertificateGrade)
        val btnSave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
        
        // 加載當前數據
        resumeViewModel.getCertificateById(item.id) { certificate ->
            certificate?.let { cert ->
                etName.setText(cert.certificateName)
                etOrganization.setText(cert.issuingOrganization)
                etGrade.setText(cert.grade)
            }
        }
        
        // 保存按鈕
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val organization = etOrganization.text.toString().trim()
            val grade = etGrade.text.toString().trim()
            
            if (name.isBlank()) {
                Toast.makeText(this, "請輸入證書名稱", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            resumeViewModel.updateCertificate(item.id, name, organization, grade)
            Toast.makeText(this, "證書已更新", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
    }
    
    /**
     * 設置獎狀編輯
     */
    private fun setupAwardEdit(
        dialogView: android.view.View,
        item: ResumeDataItem,
        dialog: AlertDialog
    ) {
        dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutAward).visibility = View.VISIBLE
        
        val etName = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAwardName)
        val etOrganization = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAwardOrganization)
        val etLevel = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAwardLevel)
        val etDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAwardDescription)
        val btnSave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
        
        // 加載當前數據
        resumeViewModel.getAwardById(item.id) { award ->
            award?.let { awd ->
                etName.setText(awd.awardName)
                etOrganization.setText(awd.issuingOrganization)
                etLevel.setText(awd.level)
                etDescription.setText(awd.description)
            }
        }
        
        // 保存按鈕
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val organization = etOrganization.text.toString().trim()
            val level = etLevel.text.toString().trim()
            val description = etDescription.text.toString().trim()
            
            if (name.isBlank()) {
                Toast.makeText(this, "請輸入獎項名稱", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            resumeViewModel.updateAward(item.id, name, organization, level, description)
            Toast.makeText(this, "獎項已更新", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
    }
    
    /**
     * 設置義工編輯
     */
    private fun setupVolunteerEdit(
        dialogView: android.view.View,
        item: ResumeDataItem,
        dialog: AlertDialog
    ) {
        dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutVolunteer).visibility = View.VISIBLE
        
        val etActivity = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etVolunteerActivity)
        val etOrganization = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etVolunteerOrganization)
        val etHours = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etVolunteerHours)
        val etDescription = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etVolunteerDescription)
        val btnSave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
        
        // 加載當前數據
        resumeViewModel.getVolunteerRecordById(item.id) { volunteer ->
            volunteer?.let { vol ->
                etActivity.setText(vol.activityName)
                etOrganization.setText(vol.organizationName)
                etHours.setText(vol.hours.toString())
                etDescription.setText(vol.description)
            }
        }
        
        // 保存按鈕
        btnSave.setOnClickListener {
            val activity = etActivity.text.toString().trim()
            val organization = etOrganization.text.toString().trim()
            val hoursStr = etHours.text.toString().trim()
            val description = etDescription.text.toString().trim()
            
            if (activity.isBlank()) {
                Toast.makeText(this, "請輸入活動名稱", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val hours = hoursStr.toIntOrNull() ?: 0
            resumeViewModel.updateVolunteerRecord(item.id, activity, organization, hours, description)
            Toast.makeText(this, "義工記錄已更新", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
    }
    
    /**
     * 設置成績編輯
     */
    private fun setupGradeEdit(
        dialogView: android.view.View,
        item: ResumeDataItem,
        dialog: AlertDialog
    ) {
        dialogView.findViewById<android.widget.LinearLayout>(R.id.layoutGrade).visibility = View.VISIBLE
        
        val etLevel = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etGradeLevel)
        val etSemester = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etGradeSemester)
        val etGPA = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etGradeGPA)
        val etRanking = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etGradeRanking)
        val btnSave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
        
        // 加載當前數據
        resumeViewModel.getGradeReportById(item.id) { gradeReport ->
            gradeReport?.let { grade ->
                etLevel.setText(grade.gradeLevel)
                etSemester.setText(grade.semester)
                etGPA.setText(grade.overallGpa.toString())
                etRanking.setText(grade.ranking)
            }
        }
        
        // 保存按鈕
        btnSave.setOnClickListener {
            val level = etLevel.text.toString().trim()
            val semester = etSemester.text.toString().trim()
            val gpaStr = etGPA.text.toString().trim()
            val ranking = etRanking.text.toString().trim()
            
            if (level.isBlank()) {
                Toast.makeText(this, "請輸入年級", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val gpa = gpaStr.toFloatOrNull() ?: 0f
            resumeViewModel.updateGradeReport(item.id, level, semester, gpa, ranking)
            Toast.makeText(this, "成績表已更新", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
    }
    
    /**
     * 顯示刪除確認對話框
     */
    private fun showDeleteConfirmation(item: ResumeDataItem) {
        AlertDialog.Builder(this)
            .setTitle("確認刪除")
            .setMessage("確定要刪除「${item.title}」嗎？\n此操作無法撤銷。")
            .setPositiveButton("刪除") { _, _ ->
                deleteItem(item)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    /**
     * 刪除數據項
     */
    private fun deleteItem(item: ResumeDataItem) {
        when (item.type) {
            "證書" -> resumeViewModel.deleteCertificate(item.id)
            "獎狀" -> resumeViewModel.deleteAward(item.id)
            "義工" -> resumeViewModel.deleteVolunteerRecord(item.id)
            "成績" -> resumeViewModel.deleteGradeReport(item.id)
            else -> {
                Toast.makeText(this, "未知的數據類型", Toast.LENGTH_SHORT).show()
                return
            }
        }
        Toast.makeText(this, "已刪除: ${item.title}", Toast.LENGTH_SHORT).show()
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
        // btnSaveData 現在是 LinearLayout，找到其中的 TextView 並更新文字
        binding.btnSaveData.findViewById<android.widget.TextView>(R.id.tvSaveDataText)?.text = 
            if (show) "💾 保存中..." else "💾 儲存資料"
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
