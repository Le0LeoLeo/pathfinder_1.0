package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.youthcareerguide.app.databinding.ActivityUserProfileBinding
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager

/**
 * 用戶基本資料填寫頁面
 * 首次使用時需要填寫基本資料
 */
class UserProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserProfileBinding
    private lateinit var viewModel: UserProfileViewModel
    private lateinit var userProfileManager: UserProfileManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileManager = UserProfileManager(this)
        viewModel = ViewModelProvider(this)[UserProfileViewModel::class.java]

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // 設置標題
        supportActionBar?.title = "填寫基本資料"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 設置提示文字
        binding.tvDescription.text = "請填寫您的基本資料，這些資訊將用於履歷生成"
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            saveUserProfile()
        }

        binding.btnSkip.setOnClickListener {
            skipProfileSetup()
        }
    }

    private fun observeViewModel() {
        viewModel.saveResult.observe(this) { result ->
            when (result) {
                is UserProfileViewModel.SaveResult.Success -> {
                    Toast.makeText(this, "資料保存成功", Toast.LENGTH_SHORT).show()
                    navigateToResume()
                }
                is UserProfileViewModel.SaveResult.Error -> {
                    Toast.makeText(this, "保存失敗: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                is UserProfileViewModel.SaveResult.Loading -> {
                    binding.btnSave.isEnabled = false
                    binding.btnSave.text = "保存中..."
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

        // 驗證輸入
        if (name.isEmpty()) {
            binding.etName.error = "請輸入姓名"
            return
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "請輸入有效的電子郵件地址"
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

        val userProfile = UserProfile(
            userId = "user_${System.currentTimeMillis()}",
            name = name,
            email = email,
            phone = phone,
            city = city,
            postalCode = postalCode,
            isProfileComplete = true,
            updatedAt = java.util.Date()
        )

        viewModel.saveUserProfile(userProfile)
    }

    private fun skipProfileSetup() {
        // 跳過資料填寫，使用默認值
        val defaultProfile = UserProfile(
            userId = "user_${System.currentTimeMillis()}",
            name = "用戶",
            email = "",
            phone = "",
            city = "",
            postalCode = ""
        )

        viewModel.saveUserProfile(defaultProfile)
    }

    private fun navigateToResume() {
        val intent = Intent(this, ResumeActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
