package com.youthcareerguide.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.auth.RegisterScreen
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import java.util.Date
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 註冊活動
 * 使用 Compose 顯示註冊頁面
 */
class RegisterActivity : ComponentActivity() {
    
    private lateinit var userRepository: UserRepository
    private var existingUser: User? = null
    private var isEditMode = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 強制設置為直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        // 初始化數據庫和Repository
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 檢查是否有現有用戶資料（編輯模式）
        CoroutineScope(Dispatchers.IO).launch {
            try {
                userRepository.getAllUsers().collect { userResult ->
                    when (userResult) {
                        is com.youthcareerguide.core.common.Result.Success -> {
                            val users = userResult.data
                            if (users.isNotEmpty()) {
                                existingUser = users.first()
                                isEditMode = true
                                Log.d("RegisterActivity", "編輯模式：找到現有用戶 ${existingUser?.name}")
                            } else {
                                isEditMode = false
                                Log.d("RegisterActivity", "註冊模式：沒有現有用戶")
                            }
                        }
                        else -> {
                            isEditMode = false
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("RegisterActivity", "檢查現有用戶時發生錯誤", e)
                isEditMode = false
            }
        }
        
        enableEdgeToEdge()
        setContent {
            var mbtiCompleted by remember { mutableStateOf(false) }
            
            YouthCareerGuideTheme {
                RegisterScreen(
                    existingUser = existingUser,
                    isEditMode = isEditMode,
                    onStartMBTIAssessment = {
                        // 啟動 MBTI 測評 Activity
                        val intent = Intent(this@RegisterActivity, MBTIActivity::class.java)
                        startActivity(intent)
                    },
                    onRegisterSuccess = { user ->
                        // 保存或更新用戶數據到數據庫和UserProfileManager
                        try {
                            Log.d("RegisterActivity", "開始保存用戶數據: ${user.name}")
                            CoroutineScope(Dispatchers.IO).launch {
                                // 1. 保存到數據庫
                                if (isEditMode) {
                                    userRepository.updateUser(user)
                                    Log.d("RegisterActivity", "用戶數據更新成功")
                                } else {
                                    userRepository.createUser(user)
                                    Log.d("RegisterActivity", "用戶數據創建成功")
                                }
                                
                                // 2. 保存到UserProfileManager（完整資料）
                                val userProfileManager = UserProfileManager(this@RegisterActivity)
                                val userProfile = UserProfile(
                                    userId = user.id,
                                    name = user.name,
                                    email = user.email,
                                    phone = user.phone,
                                    city = user.city,
                                    postalCode = user.postalCode,
                                    dreamUniversity = user.dreamUniversity,
                                    dreamMajor = user.dreamMajor,
                                    interests = user.interests,
                                    isProfileComplete = true, // 標記為已完成
                                    updatedAt = Date()
                                )
                                userProfileManager.saveUserProfile(userProfile)
                                Log.d("RegisterActivity", "完整用戶資料已保存到UserProfileManager")
                                
                                withContext(Dispatchers.Main) {
                                    // 返回主應用
                                    val intent = android.content.Intent(this@RegisterActivity, MainActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                }
                            }
                        } catch (e: Exception) {
                            // 處理保存錯誤
                            Log.e("RegisterActivity", "保存用戶數據時發生錯誤", e)
                            e.printStackTrace()
                        }
                    },
                    onNavigateToLogin = {
                        // 目前沒有登入功能，直接返回主應用
                        val intent = android.content.Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}
