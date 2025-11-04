package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityResumeEditorBinding
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import java.util.Date

/**
 * 履歷編輯器頁面
 */
class ResumeEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResumeEditorBinding
    private lateinit var viewModel: ResumeEditorViewModel
    private lateinit var userProfileManager: UserProfileManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResumeEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileManager = UserProfileManager(this)
        setupToolbar()
        setupViewModel()
        setupUI()
        loadUserProfileData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "履歷編輯器"
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[ResumeEditorViewModel::class.java]
    }

    private fun setupUI() {
        // 設置基本資料輸入
        binding.btnSave.setOnClickListener {
            saveResume()
        }

        binding.btnPreview.setOnClickListener {
            previewResume()
        }

        binding.btnExport.setOnClickListener {
            exportResume()
        }
    }

    private fun loadUserProfileData() {
        // 載入現有的用戶基本資料
        userProfileManager.getUserProfile()?.let { profile ->
            binding.etName.setText(profile.name)
            binding.etEmail.setText(profile.email)
            binding.etPhone.setText(profile.phone)
            binding.etCity.setText(profile.city)
            binding.etPostalCode.setText(profile.postalCode)
            binding.etDreamUniversity.setText(profile.dreamUniversity)
            binding.etDreamMajor.setText(profile.dreamMajor)
        }
    }

    private fun saveResume() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val city = binding.etCity.text.toString().trim()
        val postalCode = binding.etPostalCode.text.toString().trim()
        val dreamUniversity = binding.etDreamUniversity.text.toString().trim()
        val dreamMajor = binding.etDreamMajor.text.toString().trim()
        val experience = binding.etExperience.text.toString().trim()
        val education = binding.etEducation.text.toString().trim()
        val skills = binding.etSkills.text.toString().trim()

        // 驗證基本資料
        if (name.isBlank() || email.isBlank()) {
            Toast.makeText(this, "請填寫姓名和電子郵件", Toast.LENGTH_SHORT).show()
            return
        }

        // 同時保存到用戶資料和履歷
        saveUserProfileAndResume(name, email, phone, city, postalCode, dreamUniversity, dreamMajor, experience, education, skills)
    }

    private fun saveUserProfileAndResume(
        name: String, 
        email: String, 
        phone: String, 
        city: String, 
        postalCode: String,
        dreamUniversity: String,
        dreamMajor: String,
        experience: String, 
        education: String, 
        skills: String
    ) {
        // 1. 更新用戶基本資料
        val userProfile = UserProfile(
            userId = userProfileManager.getCurrentUserId(),
            name = name,
            email = email,
            phone = phone,
            city = city,
            postalCode = postalCode,
            dreamUniversity = dreamUniversity,
            dreamMajor = dreamMajor,
            interests = dreamMajor, // 使用理想學科作為興趣領域
            isProfileComplete = true,
            updatedAt = Date()
        )
        userProfileManager.saveUserProfile(userProfile)

        // 2. 保存履歷資料
        viewModel.saveResume(
            name = name,
            email = email,
            phone = phone,
            city = city,
            postalCode = postalCode,
            experience = experience,
            education = education,
            skills = skills
        )

        Toast.makeText(this, "履歷和基本資料已保存", Toast.LENGTH_SHORT).show()
    }

    private fun previewResume() {
        // 先保存當前資料
        saveResume()
        
        // 啟動預覽頁面
        val intent = Intent(this, ResumePreviewActivity::class.java)
        startActivity(intent)
    }

    private fun exportResume() {
        // 先保存當前資料
        saveResume()
        
        // 啟動預覽頁面（預覽頁面有導出功能）
        val intent = Intent(this, ResumePreviewActivity::class.java)
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_resume_editor, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.action_save -> {
                saveResume()
                true
            }
            R.id.action_preview -> {
                previewResume()
                true
            }
            R.id.action_export -> {
                exportResume()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
