package com.youthcareerguide.app.ui.resume

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.model.DocumentType

class ManualInputActivity : AppCompatActivity() {
    
    private lateinit var documentType: DocumentType
    private var useAi: Boolean = false
    
    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etDate: EditText
    private lateinit var btnSave: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_input)
        
        // 獲取傳遞的參數
        val documentTypeName = intent.getStringExtra("document_type")
        documentType = DocumentType.valueOf(documentTypeName ?: DocumentType.ACADEMIC_ACHIEVEMENT.name)
        useAi = intent.getBooleanExtra("use_ai", false)
        
        initViews()
        setupUI()
    }
    
    private fun initViews() {
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etDate = findViewById(R.id.etDate)
        btnSave = findViewById(R.id.btnSave)
    }
    
    private fun setupUI() {
        // 根據文件類型設置提示文字
        when (documentType) {
            DocumentType.ACADEMIC_ACHIEVEMENT -> {
                etTitle.hint = "學術成就標題"
                etDescription.hint = "詳細描述您的學術成就..."
            }
            DocumentType.EXTRACURRICULAR_ACTIVITY -> {
                etTitle.hint = "活動名稱"
                etDescription.hint = "描述您參與的課外活動..."
            }
            DocumentType.VOLUNTEER_SERVICE -> {
                etTitle.hint = "志工服務項目"
                etDescription.hint = "描述您的志工服務經驗..."
            }
            DocumentType.SKILL_CERTIFICATE -> {
                etTitle.hint = "證照名稱"
                etDescription.hint = "證照詳細資訊..."
            }
            DocumentType.PERSONAL_PROJECT -> {
                etTitle.hint = "專案名稱"
                etDescription.hint = "描述您的個人專案..."
            }
            DocumentType.CERTIFICATE -> {
                etTitle.hint = "證書名稱"
                etDescription.hint = "描述您的證書..."
            }
            DocumentType.AWARD -> {
                etTitle.hint = "獎項名稱"
                etDescription.hint = "描述您的獲獎情況..."
            }
            DocumentType.GRADE_REPORT -> {
                etTitle.hint = "成績單"
                etDescription.hint = "描述您的學業成績..."
            }
            DocumentType.OTHER -> {
                etTitle.hint = "其他文件"
                etDescription.hint = "描述其他相關資料..."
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
        
        // TODO: 實現保存邏輯
        Toast.makeText(this, "資料已保存", Toast.LENGTH_SHORT).show()
        finish()
    }
}
