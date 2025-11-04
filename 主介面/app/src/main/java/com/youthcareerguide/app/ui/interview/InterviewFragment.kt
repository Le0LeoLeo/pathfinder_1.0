package com.youthcareerguide.app.ui.interview

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.InterviewActivity
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.DatabaseInitializer
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 面試 Fragment
 */
class InterviewFragment : Fragment() {
    
    private lateinit var userRepository: UserRepository
    private var currentUser: User? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_interview, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化用戶資料庫
        initializeUserRepository()
        
        // 載入用戶資料
        loadUserData()
        
        // 設置面試功能按鈕點擊事件
        setupInterviewButtons(view)
    }
    
    /**
     * 初始化用戶資料庫
     */
    private fun initializeUserRepository() {
        try {
            val database = AppDatabase.getDatabase(requireContext())
            userRepository = UserRepositoryImpl(database.userDao())
        } catch (e: Exception) {
            android.util.Log.e("InterviewFragment", "初始化用戶資料庫失敗: ${e.message}")
        }
    }
    
    /**
     * 載入用戶資料
     */
    private fun loadUserData() {
        lifecycleScope.launch {
            try {
                // 首先嘗試從UserProfileManager獲取資料
                val userProfileManager = UserProfileManager(requireContext())
                val userProfile = userProfileManager.getUserProfile()
                
                if (userProfile != null) {
                    // 從UserProfile創建User對象
                    currentUser = User(
                        id = userProfile.userId,
                        name = userProfile.name,
                        age = 20, // 默認年齡
                        grade = 12, // 默認年級
                        interests = userProfile.interests.ifBlank { userProfile.city },
                        dreamUniversity = userProfile.dreamUniversity.ifBlank { userProfile.dreamMajor }
                    )
                    android.util.Log.d("InterviewFragment", "從UserProfileManager載入用戶資料成功: ${currentUser?.name}")
                } else {
                    // 如果UserProfileManager沒有資料，嘗試從數據庫獲取
                    val result = withContext(Dispatchers.IO) {
                        userRepository.getAllUsers()
                    }
                    
                    result.collect { userResult ->
                        when (userResult) {
                            is com.youthcareerguide.core.common.Result.Success -> {
                                val users = userResult.data
                                if (users.isNotEmpty()) {
                                    currentUser = users.first()
                                    android.util.Log.d("InterviewFragment", "從數據庫載入用戶資料成功: ${currentUser?.name}")
                                } else {
                                    android.util.Log.w("InterviewFragment", "未找到用戶資料")
                                }
                            }
                            is com.youthcareerguide.core.common.Result.Error -> {
                                android.util.Log.e("InterviewFragment", "載入用戶資料失敗: ${userResult.exception.message}")
                            }
                            is com.youthcareerguide.core.common.Result.Loading -> {
                                // 處理載入狀態
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("InterviewFragment", "載入用戶資料異常: ${e.message}")
            }
        }
    }
    
    private fun setupInterviewButtons(view: View) {
        // 開始面試按鈕 - 直接啟動面試頁面
        view.findViewById<View>(R.id.btn_start_interview).setOnClickListener {
            startInterview()
        }
        
        // 面試紀錄按鈕 - 導航到面試記錄頁面
        view.findViewById<View>(R.id.btn_interview_history).setOnClickListener {
            findNavController().navigate(R.id.action_interview_to_interview_history)
        }
        
        // 面試設定按鈕 - 導航到面試設定頁面
        view.findViewById<View>(R.id.btn_interview_settings).setOnClickListener {
            findNavController().navigate(R.id.action_interview_to_interview_settings)
        }
    }
    
    private fun showToast(message: String) {
        // 簡單的提示訊息，可以後續改為更美觀的Snackbar
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }
    
    /**
     * 檢查用戶是否完成必要資料填寫
     */
    private fun checkUserProfileComplete(): Boolean {
        return currentUser?.let { user ->
            user.interests.isNotBlank() && user.dreamUniversity.isNotBlank()
        } ?: false
    }
    
    /**
     * 直接啟動面試頁面
     */
    private fun startInterview() {
        // 檢查用戶是否完成必要資料填寫
        if (!checkUserProfileComplete()) {
            showToast("請先在個人資料中填寫興趣和理想大學，才能使用面試功能")
            // 導航到首頁，然後用戶可以從首頁進入設定頁面
            findNavController().navigate(R.id.action_interview_to_home)
            return
        }
        
        try {
            val intent = Intent(requireContext(), InterviewActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            android.util.Log.e("InterviewFragment", "啟動面試失敗: ${e.message}")
            showToast("啟動面試功能失敗，請稍後再試")
        }
    }
}
