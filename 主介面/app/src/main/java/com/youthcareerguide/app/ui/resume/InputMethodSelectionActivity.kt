package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.data.model.DocumentType

class InputMethodSelectionActivity : AppCompatActivity() {
    
    private lateinit var documentType: DocumentType
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input_method_selection)
        
        // 獲取傳遞的文件類型
        val documentTypeName = intent.getStringExtra("document_type")
        documentType = DocumentType.valueOf(documentTypeName ?: DocumentType.ACADEMIC_ACHIEVEMENT.name)
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // 更新標題顯示選擇的文件類型
        val tvSubtitle = findViewById<TextView>(R.id.tvSubtitle)
        tvSubtitle.text = "您選擇了「${documentType.displayName}」，請選擇輸入方式"
    }
    
    private fun setupClickListeners() {
        val layoutFileUpload = findViewById<LinearLayout>(R.id.layoutFileUpload)
        val layoutManualInput = findViewById<LinearLayout>(R.id.layoutManualInput)
        
        // 智能文件識別（OCR + AI）
        layoutFileUpload.setOnClickListener {
            val intent = Intent(this, FileUploadActivity::class.java)
            intent.putExtra("document_type", documentType.name)
            startActivity(intent)
        }
        
        // 手動輸入
        layoutManualInput.setOnClickListener {
            val intent = Intent(this, ManualInputActivity::class.java)
            intent.putExtra("document_type", documentType.name)
            startActivity(intent)
        }
    }
}
