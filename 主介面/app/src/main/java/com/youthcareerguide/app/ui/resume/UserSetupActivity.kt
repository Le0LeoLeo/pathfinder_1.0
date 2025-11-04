package com.youthcareerguide.app.ui.resume

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.databinding.ActivityUserSetupBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class UserSetupActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityUserSetupBinding
    private val viewModel: UserSetupViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupClickListeners()
        loadExistingData()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "基本資料設置"
        }
    }
    
    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            saveUserProfile()
        }
        
        binding.btnSkip.setOnClickListener {
            finish()
        }
    }
    
    private fun loadExistingData() {
        lifecycleScope.launch {
            viewModel.getUserProfile()?.let { profile ->
                binding.apply {
                    etName.setText(profile.name)
                    etEmail.setText(profile.email)
                    etPhone.setText(profile.phone)
                    etCity.setText(profile.city)
                    etPostalCode.setText(profile.postalCode)
                }
            }
        }
    }
    
    private fun saveUserProfile() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val postalCode = binding.etPostalCode.text.toString().trim()
        
        // 驗證必填欄位
        if (name.isEmpty()) {
            binding.etName.error = "請輸入姓名"
            return
        }
        
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "請輸入有效的電子郵件"
            return
        }
        
        if (phone.isEmpty()) {
            binding.etPhone.error = "請輸入電話號碼"
            return
        }
        
        if (city.isEmpty()) {
            binding.etCity.error = "請輸入城市"
            return
        }
        
        if (postalCode.isEmpty()) {
            binding.etPostalCode.error = "請輸入郵政編號"
            return
        }
        
        lifecycleScope.launch {
            try {
                viewModel.saveUserProfile(name, email, phone, city, postalCode)
                Toast.makeText(this@UserSetupActivity, "資料保存成功", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@UserSetupActivity, "保存失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
