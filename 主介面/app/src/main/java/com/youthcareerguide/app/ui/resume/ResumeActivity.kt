package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.databinding.ActivityResumeBinding
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.ui.resume.utils.ResumeDataValidator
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
        
        // ✅ 檢查是否首次使用，顯示引導
        checkFirstTimeUse()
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
            showAddDataOptions()
        }

        // 目前資料檢視按鈕
        binding.btnViewData.setOnClickListener {
            showResumeDataPreview()
        }

        // 生成履歷按鈕
        binding.btnGenerateResume.setOnClickListener {
            showResumeGenerator()
        }
    }
    
    /**
     * 顯示新增資料選項
     */
    private fun showAddDataOptions() {
        val options = arrayOf(
            "📤 上傳文件識別（PNG/JPG/PDF）",
            "✍️ 手動輸入資料",
            "🎲 添加示例數據（用於測試）"
        )
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("選擇新增方式")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> startActivity(Intent(this, FileUploadActivity::class.java))
                    1 -> showManualInputOptions()
                    2 -> addSampleData()
                }
            }
            .show()
    }
    
    /**
     * 顯示手動輸入選項
     */
    private fun showManualInputOptions() {
        val types = arrayOf(
            "🏆 獎狀/證書",
            "📊 成績表",
            "🤝 義工記錄",
            "👤 個人資料"
        )
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("選擇資料類型")
            .setItems(types) { _, which ->
                when (which) {
                    0 -> startActivity(Intent(this, ManualInputCertificateActivity::class.java))
                    1 -> {
                        val intent = Intent(this, UnifiedInputActivity::class.java)
                        intent.putExtra("input_type", "grade")
                        startActivity(intent)
                    }
                    2 -> {
                        val intent = Intent(this, UnifiedInputActivity::class.java)
                        intent.putExtra("input_type", "volunteer")
                        startActivity(intent)
                    }
                    3 -> startActivity(Intent(this, UserProfileActivity::class.java))
                }
            }
            .show()
    }
    
    /**
     * 添加示例數據（用於測試）
     */
    private fun addSampleData() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("添加示例數據")
            .setMessage("將添加以下示例數據：\n\n✅ 3張證書\n✅ 2個獎項\n✅ 50小時義工\n✅ 高一、高二成績表\n\n這將幫助您快速體驗履歷功能！")
            .setPositiveButton("添加") { _, _ ->
                // 調用ViewModel添加示例數據
                viewModel.addSampleData()
                
                // 顯示成功提示
                android.widget.Toast.makeText(
                    this, 
                    "🎉 示例數據已添加！\n請稍候查看統計更新...", 
                    android.widget.Toast.LENGTH_LONG
                ).show()
                
                // 刷新數據
                viewModel.refreshData()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    /**
     * 顯示履歷數據預覽
     */
    private fun showResumeDataPreview() {
        val intent = Intent(this, DataManagementActivity::class.java)
        startActivity(intent)
    }
    
    /**
     * 顯示履歷生成器
     */
    /**
     * 生成履歷選項（優化：允許數據不完整時也能生成預覽）
     */
    private fun showResumeGenerator() {
        // ✅ 獲取當前數據統計
        val userProfile = try {
            userProfileManager.getUserProfile()
        } catch (e: Exception) {
            null
        }
        
        val certificateCount = viewModel.certificateCount.value ?: 0
        val awardCount = viewModel.awardCount.value ?: 0
        val volunteerHours = viewModel.volunteerHours.value ?: 0
        val gradeReportCount = viewModel.gradeReports.value?.size ?: 0
        
        // ✅ 驗證數據完整性
        val validationResult = ResumeDataValidator.validateResumeData(
            context = this,
            userProfile = userProfile,
            certificateCount = certificateCount,
            awardCount = awardCount,
            volunteerHours = volunteerHours,
            gradeReportCount = gradeReportCount
        )
        
        when {
            // 情況1：數據不完整，顯示警告但允許繼續（修復：不再強制拦截）
            !validationResult.isValid -> {
                showDataWarningDialog(validationResult, canProceed = true)
            }
            
            // 情況2：數據基本完整，但有警告
            validationResult.canProceedWithWarning -> {
                showDataWarningDialog(validationResult, canProceed = true)
            }
            
            // 情況3：數據完整，直接生成
            else -> {
                showTemplateSelection()
            }
        }
    }
    
    /**
     * 顯示數據警告對話框（優化：始終允許用戶繼續生成）
     */
    private fun showDataWarningDialog(
        result: ResumeDataValidator.ValidationResult,
        canProceed: Boolean = true
    ) {
        val message = if (!result.isValid) {
            "${result.message}\n\n💡 提示：您仍可以生成履歷預覽，不完整的部分將會標注提示。"
        } else {
            result.message
        }
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(result.title)
            .setMessage(message)
            .setPositiveButton("繼續生成") { _, _ ->
                showTemplateSelection()
            }
            .setNegativeButton("返回補充") { _, _ ->
                showAddDataOptions()
            }
            .setNeutralButton("查看指引") { _, _ ->
                showFillingGuide()
            }
            .setCancelable(true)  // 允許用戶取消
            .show()
    }
    
    /**
     * 顯示填寫指引
     */
    private fun showFillingGuide() {
        val guide = ResumeDataValidator.getFillingGuide()
        
        val scrollView = android.widget.ScrollView(this)
        val textView = android.widget.TextView(this).apply {
            text = guide
            setPadding(40, 40, 40, 40)
            textSize = 14f
            setTextColor(android.graphics.Color.BLACK)
        }
        scrollView.addView(textView)
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("📝 履歷資料填寫指引")
            .setView(scrollView)
            .setPositiveButton("開始填寫") { _, _ ->
                showAddDataOptions()
            }
            .setNegativeButton("我知道了", null)
            .show()
    }
    
    /**
     * 顯示模板選擇
     */
    private fun showTemplateSelection() {
        val templates = arrayOf(
            "📄 經典黑白模板（簡潔專業）",
            "🎨 現代彩色模板（活潑創新）",
            "💼 商務模板（正式莊重）",
            "🌟 創意模板（獨特風格）"
        )
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("選擇履歷模板")
            .setItems(templates) { _, which ->
                generateResumeWithTemplate(which)
            }
            .show()
    }
    
    /**
     * 使用選定的模板生成履歷
     */
    private fun generateResumeWithTemplate(templateId: Int) {
        // 直接跳轉到預覽頁面
        val intent = Intent(this, SimpleResumePreviewActivity::class.java)
        intent.putExtra("template_id", templateId)
        startActivity(intent)
        
        // 提示用戶
        Toast.makeText(
            this,
            "已選擇模板 ${templateId + 1}，顯示履歷預覽",
            Toast.LENGTH_SHORT
        ).show()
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

    /**
     * 檢查是否首次使用履歷功能
     * 首次使用時自動提示添加示例數據
     */
    private fun checkFirstTimeUse() {
        val prefs = getSharedPreferences("resume_prefs", MODE_PRIVATE)
        val isFirstTime = prefs.getBoolean("is_first_time", true)
        
        if (isFirstTime) {
            // 延遲500ms顯示，避免界面還沒加載完
            binding.root.postDelayed({
                showFirstTimeGuide()
                prefs.edit().putBoolean("is_first_time", false).apply()
            }, 500)
        }
    }
    
    /**
     * 顯示首次使用引導對話框
     */
    private fun showFirstTimeGuide() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("🎉 歡迎使用履歷編寫功能")
            .setMessage("""
                我們為您提供了示例數據，讓您快速了解功能！
                
                示例包含：
                ✅ 3張證書（英語、數學、急救）
                ✅ 2個獎項（優秀學生、創新科技）
                ✅ 50小時義工（環保、老人院）
                ✅ 高一、高二成績表
                
                您可以：
                • 查看示例履歷效果
                • 編輯和修改示例數據
                • 生成專業PDF履歷
                
                準備好體驗了嗎？
            """.trimIndent())
            .setPositiveButton("立即體驗") { _, _ ->
                // ✅ 自動添加示例數據
                viewModel.addSampleData()
                
                Toast.makeText(
                    this,
                    "🎉 示例數據已添加！正在準備預覽...",
                    Toast.LENGTH_LONG
                ).show()
                
                // ✅ 2秒後自動跳轉到預覽
                binding.root.postDelayed({
                    val intent = Intent(this, SimpleResumePreviewActivity::class.java)
                    startActivity(intent)
                }, 2000)
            }
            .setNegativeButton("稍後體驗") { _, _ ->
                Toast.makeText(
                    this,
                    "您可以隨時點擊「新增資料」→「添加示例數據」來體驗",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setCancelable(true)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
