package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.databinding.ActivityDataTypeSelectionBinding

class DataTypeSelectionActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDataTypeSelectionBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDataTypeSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupClickListeners()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "選擇資料類型"
        }
    }
    
    private fun setupClickListeners() {
        binding.btnCertificate.setOnClickListener {
            startDataInputActivity("certificate")
        }
        
        binding.btnAward.setOnClickListener {
            startDataInputActivity("award")
        }
        
        binding.btnVolunteer.setOnClickListener {
            startDataInputActivity("volunteer")
        }
        
        binding.btnGradeReport.setOnClickListener {
            startDataInputActivity("grade_report")
        }
    }
    
    private fun startDataInputActivity(dataType: String) {
        val intent = Intent(this, DataInputActivity::class.java)
        intent.putExtra("DATA_TYPE", dataType)
        startActivity(intent)
        finish()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
