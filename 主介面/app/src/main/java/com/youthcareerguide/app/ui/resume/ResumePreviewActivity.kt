package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityResumePreviewBinding
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.ui.resume.utils.ResumeExporter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 履歷預覽頁面
 */
class ResumePreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResumePreviewBinding
    private lateinit var userProfileManager: UserProfileManager
    private var userProfile: UserProfile? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResumePreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userProfileManager = UserProfileManager(this)
        setupToolbar()
        loadUserProfile()
        setupUI()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "履歷預覽"
    }

    private fun loadUserProfile() {
        userProfile = userProfileManager.getUserProfile()
    }

    private fun setupUI() {
        userProfile?.let { profile ->
            // 基本資料
            binding.tvName.text = profile.name
            binding.tvEmail.text = profile.email
            binding.tvPhone.text = profile.phone
            binding.tvCity.text = profile.city
            binding.tvPostalCode.text = profile.postalCode
            binding.tvDreamUniversity.text = profile.dreamUniversity
            binding.tvDreamMajor.text = profile.dreamMajor

            // 履歷內容
            binding.tvExperience.text = getResumeContent("experience")
            binding.tvEducation.text = getResumeContent("education")
            binding.tvSkills.text = getResumeContent("skills")

            // 生成時間
            val dateFormat = SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.getDefault())
            binding.tvGeneratedTime.text = "生成時間: ${dateFormat.format(Date())}"
        } ?: run {
            Toast.makeText(this, "未找到用戶資料", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun getResumeContent(type: String): String {
        // 這裡可以從SharedPreferences或其他地方獲取履歷內容
        // 目前使用默認內容
        return when (type) {
            "experience" -> "• 參與學校社團活動\n• 完成個人專案\n• 志願服務經驗"
            "education" -> "• 高中學歷\n• 相關課程學習\n• 證照取得"
            "skills" -> "• 溝通能力\n• 團隊合作\n• 問題解決"
            else -> "暫無資料"
        }
    }

    private fun exportResume() {
        lifecycleScope.launch {
            try {
                userProfile?.let { profile ->
                    // 生成履歷文本
                    val resumeText = generateResumeText(profile)
                    
                    // 使用ResumeExporter導出
                    val summary = null // 可以從數據庫獲取統計數據
                    val timelineItems = emptyList<com.example.appcpa.data.dao.TimelineItem>()
                    
                    val exportedText = ResumeExporter.exportToText(summary, timelineItems)
                    
                    // 分享履歷
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, exportedText)
                        putExtra(Intent.EXTRA_SUBJECT, "${profile.name}的履歷")
                    }
                    
                    startActivity(Intent.createChooser(shareIntent, "分享履歷"))
                }
            } catch (e: Exception) {
                Toast.makeText(this@ResumePreviewActivity, "導出失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateResumeText(profile: UserProfile): String {
        val sb = StringBuilder()
        sb.appendLine("=== ${profile.name} 的履歷 ===")
        sb.appendLine("生成時間: ${SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()).format(Date())}")
        sb.appendLine()
        
        sb.appendLine("=== 基本資料 ===")
        sb.appendLine("姓名: ${profile.name}")
        sb.appendLine("電子郵件: ${profile.email}")
        sb.appendLine("電話: ${profile.phone}")
        sb.appendLine("城市: ${profile.city}")
        sb.appendLine("郵政編號: ${profile.postalCode}")
        sb.appendLine("理想大學: ${profile.dreamUniversity}")
        sb.appendLine("理想學科: ${profile.dreamMajor}")
        sb.appendLine()
        
        sb.appendLine("=== 履歷內容 ===")
        sb.appendLine("經驗: ${getResumeContent("experience")}")
        sb.appendLine("教育: ${getResumeContent("education")}")
        sb.appendLine("技能: ${getResumeContent("skills")}")
        
        return sb.toString()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_resume_preview, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.action_export -> {
                exportResume()
                true
            }
            R.id.action_edit -> {
                // 返回編輯頁面
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
