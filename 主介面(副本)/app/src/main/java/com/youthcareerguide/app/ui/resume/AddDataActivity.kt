package com.youthcareerguide.app.ui.resume

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.model.Award
import com.youthcareerguide.app.data.model.Certificate
import com.youthcareerguide.app.data.model.DocumentType
import com.youthcareerguide.app.data.model.GradeReport
import com.youthcareerguide.app.data.repository.DocumentRepository
import com.youthcareerguide.app.service.BaiduOcrService
import com.youthcareerguide.app.service.DeepSeekAiService
import com.youthcareerguide.core.data.session.UserSession
import com.youthcareerguide.app.utils.ImageUtils
import kotlinx.coroutines.launch
import java.util.Date
import java.io.IOException

/**
 * 統一的資料新增頁面
 * 支援上傳文件OCR識別和手動輸入/編輯功能
 */
class AddDataActivity : AppCompatActivity() {
    
    private lateinit var documentType: String
    private lateinit var documentRepository: DocumentRepository
    private lateinit var baiduOcrService: BaiduOcrService
    private lateinit var deepSeekAiService: DeepSeekAiService
    
    // UI 元件
    private lateinit var uploadButton: Button
    private lateinit var saveButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var formContainer: ScrollView
    private lateinit var uploadHintText: TextView
    
    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    }
    
    // Activity result launchers
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as? Bitmap
            imageBitmap?.let { processImage(it) }
        }
    }
    
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { processImageFromUri(it) }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 獲取文件類型，支援兩種參數格式
        documentType = intent.getStringExtra("document_type") 
            ?: intent.getStringExtra("selected_document_type")?.lowercase()
            ?: "certificate"
        
        documentRepository = DocumentRepository(this)
        baiduOcrService = BaiduOcrService()
        deepSeekAiService = DeepSeekAiService()
        
        // 根據文件類型設置對應的布局
        when (documentType) {
            "certificate" -> setContentView(R.layout.activity_add_certificate)
            "award" -> setContentView(R.layout.activity_add_award)
            "grade_report" -> setContentView(R.layout.activity_add_grade_report)
            else -> setContentView(R.layout.activity_add_certificate)
        }
        
        initViews()
        setupClickListeners()
        setupUI()
    }
    
    private fun initViews() {
        uploadButton = findViewById(R.id.uploadButton)
        saveButton = findViewById(R.id.saveButton)
        progressBar = findViewById(R.id.progressBar)
        statusText = findViewById(R.id.statusText)
        formContainer = findViewById(R.id.formContainer)
        uploadHintText = findViewById(R.id.uploadHintText)
        
        val backButton = findViewById<ImageView>(R.id.backButton)
        backButton.setOnClickListener { finish() }
    }
    
    private fun setupClickListeners() {
        uploadButton.setOnClickListener {
            showImageSourceDialog()
        }
        
        saveButton.setOnClickListener {
            saveData()
        }
    }
    
    private fun setupUI() {
        val titleText = findViewById<TextView>(R.id.titleText)
        val typeDisplayName = when (documentType) {
            "certificate" -> "證書"
            "award" -> "獎狀"
            "grade_report" -> "成績表"
            else -> "文件"
        }
        titleText.text = "新增${typeDisplayName}資料"
        
        // 設置上傳提示文字
        uploadHintText.text = "您可以上傳${typeDisplayName}照片進行自動識別，或直接手動填寫下方表單"
    }
    
    private fun showImageSourceDialog() {
        val options = arrayOf("拍照", "從相簿選擇")
        AlertDialog.Builder(this)
            .setTitle("選擇圖片來源")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndTakePhoto()
                    1 -> openGallery()
                }
            }
            .show()
    }
    
    private fun checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                arrayOf(Manifest.permission.CAMERA), 
                CAMERA_PERMISSION_REQUEST_CODE)
        } else {
            takePhoto()
        }
    }
    
    private fun takePhoto() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(takePictureIntent)
    }
    
    private fun openGallery() {
        galleryLauncher.launch("image/*")
    }
    
    private fun processImageFromUri(uri: Uri) {
        try {
            // 使用ImageUtils安全加载图片，自动压缩避免OOM
            val bitmap = ImageUtils.loadBitmapFromUri(this, uri)
            if (bitmap != null) {
                android.util.Log.d("AddDataActivity", "图片加载成功，大小: ${ImageUtils.calculateBitmapSizeMB(bitmap)}MB")
                processImage(bitmap)
            } else {
                showError("無法讀取圖片")
            }
        } catch (e: Exception) {
            android.util.Log.e("AddDataActivity", "图片处理失败", e)
            showError("無法讀取圖片：${e.message}")
        }
    }
    
    private fun processImage(bitmap: Bitmap) {
        showProgress("正在識別文字內容...")
        
        lifecycleScope.launch {
            try {
                // 使用百度OCR服務識別文字
                val ocrResult = baiduOcrService.recognizeTextFromBitmap(bitmap)
                
                if (ocrResult.success) {
                    // 使用DeepSeek AI處理識別的文字
                    val documentTypeEnum = when (documentType) {
                        "certificate" -> DocumentType.CERTIFICATE
                        "award" -> DocumentType.AWARD
                        "grade_report" -> DocumentType.GRADE_REPORT
                        "academic_achievement" -> DocumentType.ACADEMIC_ACHIEVEMENT
                        "extracurricular_activity" -> DocumentType.EXTRACURRICULAR_ACTIVITY
                        "volunteer_service" -> DocumentType.VOLUNTEER_SERVICE
                        "skill_certificate" -> DocumentType.SKILL_CERTIFICATE
                        "personal_project" -> DocumentType.PERSONAL_PROJECT
                        else -> DocumentType.OTHER
                    }
                    
                    val aiResult = deepSeekAiService.processDocumentText(ocrResult.extractedText, documentTypeEnum)
                    
                    if (aiResult.success) {
                        hideProgress()
                        populateFormWithOCRData(aiResult.extractedData)
                        showOCRCompletedMessage()
                    } else {
                        hideProgress()
                        showError("AI處理失敗：${aiResult.error}")
                    }
                } else {
                    hideProgress()
                    showError("文字識別失敗：${ocrResult.error}")
                }
                
            } catch (e: Exception) {
                hideProgress()
                showError("處理失敗：${e.message}")
            }
        }
    }
    
    private fun showOCRCompletedMessage() {
        AlertDialog.Builder(this)
            .setTitle("識別完成")
            .setMessage("文字識別已完成！請檢查下方表單內容，如有錯誤請直接修正。")
            .setPositiveButton("確定") { dialog, _ ->
                dialog.dismiss()
                // 滾動到表單區域
                formContainer.smoothScrollTo(0, 0)
            }
            .show()
    }
    
    private fun populateFormWithOCRData(data: Map<String, String>) {
        when (documentType) {
            "certificate" -> populateCertificateForm(data)
            "award" -> populateAwardForm(data)
            "grade_report" -> populateGradeReportForm(data)
        }
    }
    
    private fun populateCertificateForm(data: Map<String, String>) {
        findViewById<EditText>(R.id.certificateNameInput)?.setText(data["certificateName"] ?: "")
        findViewById<EditText>(R.id.issuingOrganizationInput)?.setText(data["issuingOrganization"] ?: "")
        findViewById<EditText>(R.id.dateObtainedInput)?.setText(data["dateObtained"] ?: "")
        findViewById<EditText>(R.id.gradeOrDetailsInput)?.setText(data["gradeOrDetails"] ?: "")
    }
    
    private fun populateAwardForm(data: Map<String, String>) {
        findViewById<EditText>(R.id.awardNameInput)?.setText(data["awardName"] ?: "")
        findViewById<EditText>(R.id.awardingOrganizationInput)?.setText(data["awardingOrganization"] ?: "")
        findViewById<EditText>(R.id.dateReceivedInput)?.setText(data["dateReceived"] ?: "")
        findViewById<EditText>(R.id.awardLevelInput)?.setText(data["awardLevel"] ?: "")
        findViewById<EditText>(R.id.descriptionInput)?.setText(data["description"] ?: "")
    }
    
    private fun populateGradeReportForm(data: Map<String, String>) {
        findViewById<EditText>(R.id.gradeInput)?.setText(data["grade"] ?: "")
        findViewById<EditText>(R.id.semesterInput)?.setText(data["semester"] ?: "")
        findViewById<EditText>(R.id.academicYearInput)?.setText(data["academicYear"] ?: "")
        findViewById<EditText>(R.id.subjectGradesInput)?.setText(data["subjectGrades"] ?: "")
        findViewById<EditText>(R.id.overallAverageInput)?.setText(data["overallAverage"] ?: "")
        findViewById<EditText>(R.id.rankingInput)?.setText(data["ranking"] ?: "")
    }
    
    private fun saveData() {
        when (documentType) {
            "certificate" -> saveCertificate()
            "award" -> saveAward()
            "grade_report" -> saveGradeReport()
        }
    }
    
    private fun saveCertificate() {
        val certificateName = findViewById<EditText>(R.id.certificateNameInput).text.toString().trim()
        val issuingOrganization = findViewById<EditText>(R.id.issuingOrganizationInput).text.toString().trim()
        val dateObtained = findViewById<EditText>(R.id.dateObtainedInput).text.toString().trim()
        val gradeOrDetails = findViewById<EditText>(R.id.gradeOrDetailsInput).text.toString().trim()
        
        if (certificateName.isBlank()) {
            showError("請填寫證書名稱")
            findViewById<EditText>(R.id.certificateNameInput).requestFocus()
            return
        }
        
        if (issuingOrganization.isBlank()) {
            showError("請填寫發證單位")
            findViewById<EditText>(R.id.issuingOrganizationInput).requestFocus()
            return
        }
        
        val certificate = Certificate(
            id = "cert_${System.currentTimeMillis()}",
            userId = UserSession.getCurrentUserId() ?: "default_user",
            certificateName = certificateName,
            issuingOrganization = issuingOrganization,
            issueDate = parseDate(dateObtained),
            grade = gradeOrDetails,
            filePath = "",
            extractedText = "",
            createdAt = Date(),
            updatedAt = Date()
        )
        
        showProgress("正在保存證書資料...")
        lifecycleScope.launch {
            try {
                documentRepository.insertCertificate(certificate)
                hideProgress()
                showSuccess("證書資料已成功保存！")
                finish()
            } catch (e: Exception) {
                hideProgress()
                showError("保存失敗：${e.message}")
            }
        }
    }
    
    private fun saveAward() {
        val awardName = findViewById<EditText>(R.id.awardNameInput).text.toString().trim()
        val issuingOrganization = findViewById<EditText>(R.id.awardingOrganizationInput).text.toString().trim()
        val awardDate = findViewById<EditText>(R.id.dateReceivedInput).text.toString().trim()
        val level = findViewById<EditText>(R.id.awardLevelInput).text.toString().trim()
        val description = findViewById<EditText>(R.id.descriptionInput).text.toString().trim()
        
        if (awardName.isBlank()) {
            showError("請填寫獎項名稱")
            findViewById<EditText>(R.id.awardNameInput).requestFocus()
            return
        }
        
        if (issuingOrganization.isBlank()) {
            showError("請填寫頒獎機構")
            findViewById<EditText>(R.id.awardingOrganizationInput).requestFocus()
            return
        }
        
        val award = Award(
            id = "award_${System.currentTimeMillis()}",
            userId = UserSession.getCurrentUserId() ?: "default_user",
            awardName = awardName,
            issuingOrganization = issuingOrganization,
            awardDate = parseDate(awardDate),
            level = level,
            description = description,
            filePath = "",
            extractedText = "",
            createdAt = Date(),
            updatedAt = Date()
        )
        
        showProgress("正在保存獎狀資料...")
        lifecycleScope.launch {
            try {
                documentRepository.insertAward(award)
                hideProgress()
                showSuccess("獎狀資料已成功保存！")
                finish()
            } catch (e: Exception) {
                hideProgress()
                showError("保存失敗：${e.message}")
            }
        }
    }
    
    private fun saveGradeReport() {
        val gradeLevel = findViewById<EditText>(R.id.gradeInput).text.toString().trim()
        val semester = findViewById<EditText>(R.id.semesterInput).text.toString().trim()
        val academicYear = findViewById<EditText>(R.id.academicYearInput).text.toString().trim()
        val subjects = findViewById<EditText>(R.id.subjectGradesInput).text.toString().trim()
        val overallGpa = findViewById<EditText>(R.id.overallAverageInput).text.toString().trim()
        val ranking = findViewById<EditText>(R.id.rankingInput).text.toString().trim()
        
        if (gradeLevel.isBlank()) {
            showError("請填寫年級")
            findViewById<EditText>(R.id.gradeInput).requestFocus()
            return
        }
        
        if (semester.isBlank()) {
            showError("請填寫學期")
            findViewById<EditText>(R.id.semesterInput).requestFocus()
            return
        }
        
        if (academicYear.isBlank()) {
            showError("請填寫學年度")
            findViewById<EditText>(R.id.academicYearInput).requestFocus()
            return
        }
        
        val gradeReport = GradeReport(
            id = "grade_${System.currentTimeMillis()}",
            userId = UserSession.getCurrentUserId() ?: "default_user",
            gradeLevel = gradeLevel,
            semester = semester,
            academicYear = academicYear,
            subjects = subjects,
            overallGpa = overallGpa.toFloatOrNull() ?: 0.0f,
            ranking = ranking,
            filePath = "",
            extractedText = "",
            createdAt = Date(),
            updatedAt = Date()
        )
        
        showProgress("正在保存成績表資料...")
        lifecycleScope.launch {
            try {
                documentRepository.insertGradeReport(gradeReport)
                hideProgress()
                showSuccess("成績表資料已成功保存！")
                finish()
            } catch (e: Exception) {
                hideProgress()
                showError("保存失敗：${e.message}")
            }
        }
    }
    
    private fun parseDate(dateString: String): java.util.Date {
        return try {
            val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            format.parse(dateString) ?: java.util.Date()
        } catch (e: Exception) {
            java.util.Date()
        }
    }
    
    private fun showProgress(message: String) {
        progressBar.visibility = View.VISIBLE
        statusText.text = message
        statusText.visibility = View.VISIBLE
        uploadButton.isEnabled = false
        saveButton.isEnabled = false
    }
    
    private fun hideProgress() {
        progressBar.visibility = View.GONE
        statusText.visibility = View.GONE
        uploadButton.isEnabled = true
        saveButton.isEnabled = true
    }
    
    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                takePhoto()
            } else {
                showError("需要相機權限才能拍照")
            }
        }
    }
}