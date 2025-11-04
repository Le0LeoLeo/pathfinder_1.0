package com.youthcareerguide.app.ui.resume

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R

class ManualInputCertificateActivity : AppCompatActivity() {
    
    private lateinit var etCertificateName: EditText
    private lateinit var etIssuer: EditText
    private lateinit var etIssueDate: EditText
    private lateinit var etExpiryDate: EditText
    private lateinit var etCertificateNumber: EditText
    private lateinit var btnSave: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_input_certificate)
        
        initViews()
        setupUI()
    }
    
    private fun initViews() {
        etCertificateName = findViewById(R.id.etCertificateName)
        etIssuer = findViewById(R.id.etIssuer)
        etIssueDate = findViewById(R.id.etIssueDate)
        etExpiryDate = findViewById(R.id.etExpiryDate)
        etCertificateNumber = findViewById(R.id.etCertificateNumber)
        btnSave = findViewById(R.id.btnSave)
    }
    
    private fun setupUI() {
        btnSave.setOnClickListener {
            saveData()
        }
    }
    
    private fun saveData() {
        val certificateName = etCertificateName.text.toString().trim()
        val issuer = etIssuer.text.toString().trim()
        val issueDate = etIssueDate.text.toString().trim()
        val expiryDate = etExpiryDate.text.toString().trim()
        val certificateNumber = etCertificateNumber.text.toString().trim()
        
        if (certificateName.isEmpty()) {
            Toast.makeText(this, "請輸入證照名稱", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (issuer.isEmpty()) {
            Toast.makeText(this, "請輸入發證機構", Toast.LENGTH_SHORT).show()
            return
        }
        
        // TODO: 實現保存邏輯
        Toast.makeText(this, "證照資料已保存", Toast.LENGTH_SHORT).show()
        finish()
    }
}
