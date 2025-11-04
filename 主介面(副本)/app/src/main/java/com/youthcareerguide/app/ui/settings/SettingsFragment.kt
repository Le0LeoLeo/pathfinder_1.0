package com.youthcareerguide.app.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 設定 Fragment
 */
class SettingsFragment : Fragment() {
    
    private lateinit var userRepository: UserRepositoryImpl
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化資料庫
        val database = AppDatabase.getDatabase(requireContext())
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 設置設定項目點擊事件
        setupSettingsButtons(view)
        
        // 載入用戶資料並更新顯示
        loadUserData(view)
    }
    
    private fun setupSettingsButtons(view: View) {
        // 編輯個人資料按鈕
        view.findViewById<View>(R.id.btn_edit_profile).setOnClickListener {
            // 啟動RegisterActivity而不是導航到編輯個人資料頁面
            val intent = android.content.Intent(requireContext(), com.youthcareerguide.app.RegisterActivity::class.java)
            startActivity(intent)
        }
        
        // 通知設定按鈕
        view.findViewById<View>(R.id.btn_notification_settings).setOnClickListener {
            showToast("通知設定功能開發中...")
        }
        
        // 隱私設定按鈕
        view.findViewById<View>(R.id.btn_privacy_settings).setOnClickListener {
            showToast("隱私設定功能開發中...")
        }
        
        // 幫助中心按鈕
        view.findViewById<View>(R.id.btn_help_center).setOnClickListener {
            showToast("幫助中心功能開發中...")
        }
        
        // 意見回饋按鈕
        view.findViewById<View>(R.id.btn_feedback).setOnClickListener {
            sendFeedbackEmail()
        }
    }
    
    private fun loadUserData(view: View) {
        lifecycleScope.launch {
            try {
                // 首先嘗試從UserProfileManager獲取資料
                val userProfileManager = UserProfileManager(requireContext())
                val userProfile = userProfileManager.getUserProfile()
                
                if (userProfile != null) {
                    // 更新編輯個人資料按鈕的描述
                    val descriptionText = if (userProfile.name.isNotEmpty()) {
                        "修改 ${userProfile.name} 的個人資料"
                    } else {
                        "修改您的姓名、年齡、興趣等資料"
                    }
                    view.findViewById<android.widget.TextView>(R.id.tv_edit_profile_desc).text = descriptionText
                } else {
                    // 如果UserProfileManager沒有資料，嘗試從數據庫獲取
                    val userId = "user_1"
                    val result = withContext(Dispatchers.IO) {
                        userRepository.getUserById(userId)
                    }
                    
                    when (result) {
                        is Result.Success -> {
                            val user = result.data
                            // 更新編輯個人資料按鈕的描述
                            val descriptionText = if (user.name.isNotEmpty()) {
                                "修改 ${user.name} 的個人資料"
                            } else {
                                "修改您的姓名、年齡、興趣等資料"
                            }
                            view.findViewById<android.widget.TextView>(R.id.tv_edit_profile_desc).text = descriptionText
                        }
                        is Result.Error -> {
                            // 用戶不存在時保持默認描述
                        }
                        is Result.Loading -> {
                            // 處理載入狀態
                        }
                    }
                }
            } catch (e: Exception) {
                // 發生錯誤時保持默認描述
            }
        }
    }
    
    private fun showToast(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }
    
    private fun sendFeedbackEmail() {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("f210004@fct.edu.mo"))
                putExtra(android.content.Intent.EXTRA_SUBJECT, "青年職涯指南 - 意見回饋")
                putExtra(android.content.Intent.EXTRA_TEXT, "請在此處輸入您的意見和建議...")
            }
            
            // 檢查是否有可用的email應用程式
            if (intent.resolveActivity(requireContext().packageManager) != null) {
                startActivity(android.content.Intent.createChooser(intent, "選擇郵件應用程式"))
            } else {
                showToast("未找到郵件應用程式，請安裝郵件應用程式後再試")
            }
        } catch (e: Exception) {
            showToast("無法開啟郵件應用程式：${e.message}")
        }
    }
}
