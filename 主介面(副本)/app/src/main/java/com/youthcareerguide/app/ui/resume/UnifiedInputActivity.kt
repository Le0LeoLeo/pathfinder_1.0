package com.youthcareerguide.app.ui.resume

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.model.DocumentType

class UnifiedInputActivity : AppCompatActivity() {
    
    private lateinit var documentType: DocumentType
    
    // 通用欄位
    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etDate: EditText
    
    // 證照專用欄位
    private lateinit var layoutCertificate: LinearLayout
    private lateinit var etIssuer: EditText
    private lateinit var etExpiryDate: EditText
    private lateinit var etCertificateNumber: EditText
    
    private lateinit var btnSave: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unified_input)
        
        // 獲取傳遞的文件類型
        val documentTypeName = intent.getStringExtra("document_type")
        documentType = DocumentType.valueOf(documentTypeName ?: DocumentType.ACADEMIC_ACHIEVEMENT.name)
        
        initViews()
        setupUI()
    }
    
    private fun initViews() {
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etDate = findViewById(R.id.etDate)
        
        layoutCertificate = findViewById(R.id.layoutCertificate)
        etIssuer = findViewById(R.id.etIssuer)
        etExpiryDate = findViewById(R.id.etExpiryDate)
        etCertificateNumber = findViewById(R.id.etCertificateNumber)
        
        btnSave = findViewById(R.id.btnSave)
    }
    
    private fun setupUI() {
        // 根據文件類型顯示不同的欄位
        when (documentType) {
            DocumentType.SKILL_CERTIFICATE -> {
                layoutCertificate.visibility = View.VISIBLE
                etTitle.hint = "證照名稱"
                etDescription.hint = "證照詳細資訊..."
                etDate.hint = "發證日期"
            }
            DocumentType.ACADEMIC_ACHIEVEMENT -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "學術成就標題"
                etDescription.hint = "詳細描述您的學術成就..."
                etDate.hint = "獲得日期"
            }
            DocumentType.EXTRACURRICULAR_ACTIVITY -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "活動名稱"
                etDescription.hint = "描述您參與的課外活動..."
                etDate.hint = "活動日期"
            }
            DocumentType.VOLUNTEER_SERVICE -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "志工服務項目"
                etDescription.hint = "描述您的志工服務經驗..."
                etDate.hint = "服務日期"
            }
            DocumentType.PERSONAL_PROJECT -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "專案名稱"
                etDescription.hint = "描述您的個人專案..."
                etDate.hint = "完成日期"
            }
            DocumentType.CERTIFICATE -> {
                layoutCertificate.visibility = View.VISIBLE
                etTitle.hint = "證書名稱"
                etDescription.hint = "證書詳細資訊..."
                etDate.hint = "發證日期"
            }
            DocumentType.AWARD -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "獎項名稱"
                etDescription.hint = "獲獎詳細資訊..."
                etDate.hint = "獲獎日期"
            }
            DocumentType.GRADE_REPORT -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "成績單"
                etDescription.hint = "學業成績詳細資訊..."
                etDate.hint = "學期/學年"
            }
            DocumentType.OTHER -> {
                layoutCertificate.visibility = View.GONE
                etTitle.hint = "文件標題"
                etDescription.hint = "文件詳細資訊..."
                etDate.hint = "日期"
            }
        }
        
        btnSave.setOnClickListener {
            saveData()
        }
    }
    
    private fun saveData() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val date = etDate.text.toString().trim()
        
        if (title.isEmpty()) {
            Toast.makeText(this, "請輸入標題", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (description.isEmpty()) {
            Toast.makeText(this, "請輸入描述", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 如果是證照類型，檢查額外欄位
        if (documentType == DocumentType.SKILL_CERTIFICATE) {
            val issuer = etIssuer.text.toString().trim()
            if (issuer.isEmpty()) {
                Toast.makeText(this, "請輸入發證機構", Toast.LENGTH_SHORT).show()
                return
            }
        }
        
        // TODO: 實現保存邏輯
        Toast.makeText(this, "資料已保存", Toast.LENGTH_SHORT).show()
        finish()
    }
}
