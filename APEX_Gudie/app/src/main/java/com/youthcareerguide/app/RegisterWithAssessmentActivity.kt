package com.youthcareerguide.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.session.UserSession
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.auth.RegisterScreen
import com.youthcareerguide.feature.auth.IntentSelectionScreen
import com.youthcareerguide.feature.assessment.ui.AssessmentOnboarding
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.session.UserModeManagerObject
// import com.youthcareerguide.app.data.model.UserProfile
// import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 完整的註冊流程 Activity
 * 包含：
 * 1. 用戶註冊表單
 * 2. 測評系統引導頁
 * 3. 測評流程（MBTI, Holland, 多元智能, 遊戲技能）
 * 🌐 繼承 BaseComponentActivity 以支援語言切換
 */
class RegisterWithAssessmentActivity : BaseComponentActivity() {
    
    private lateinit var userRepository: UserRepository
    private var currentUser: User? = null
    
    // 頁面狀態
    private enum class RegistrationStep {
        REGISTER_FORM,          // 註冊表單
        ASSESSMENT_ONBOARDING,  // 測評引導
        INTENT_SELECTION,       // 🆕 意向選擇頁
        MBTI_ASSESSMENT,        // MBTI 測評
        HOLLAND_ASSESSMENT,     // Holland 測評
        INTELLIGENCE_ASSESSMENT,// 多元智能測評
        GAMING_ASSESSMENT,      // 遊戲技能測評
        COMPLETED               // 完成
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 強制直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        // 初始化數據庫
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 初始化用戶模式管理器
        UserModeManagerObject.initialize(this)
        
        enableEdgeToEdge()
        setContent {
            YouthCareerGuideTheme {
                RegistrationFlow()
            }
        }
    }
    
    @Composable
    private fun RegistrationFlow() {
        var currentStep by remember { mutableStateOf(RegistrationStep.REGISTER_FORM) }
        var registeredUser by remember { mutableStateOf<User?>(null) }
        
        when (currentStep) {
            RegistrationStep.REGISTER_FORM -> {
                RegisterScreen(
                    existingUser = null,
                    isEditMode = false,
                    onRegisterSuccess = { user ->
                        // 保存用戶到數據庫
                        saveUserToDatabase(user) {
                            // 保存成功後進入測評引導頁
                            currentStep = RegistrationStep.ASSESSMENT_ONBOARDING
                        }
                    },
                    onNavigateToLogin = {
                        // 返回登入頁
                        finish()
                    },
                    onShowAssessmentOnboarding = { user ->
                        // 保存用戶到數據庫
                        saveUserToDatabase(user) {
                            registeredUser = user
                            currentStep = RegistrationStep.ASSESSMENT_ONBOARDING
                        }
                    }
                )
            }
            
            RegistrationStep.ASSESSMENT_ONBOARDING -> {
                AssessmentOnboarding(
                    userName = registeredUser?.name ?: "用戶",
                    onStartAssessment = {
                        // 開始 MBTI 測評
                        currentStep = RegistrationStep.MBTI_ASSESSMENT
                    },
                    onSkip = {
                        // 跳過測評，進入意向選擇頁
                        currentStep = RegistrationStep.INTENT_SELECTION
                    }
                )
            }
            
            RegistrationStep.INTENT_SELECTION -> {
                IntentSelectionScreen(
                    userName = registeredUser?.name ?: "同學",
                    onModeSelected = { mode ->
                        // 保存用戶模式
                        registeredUser?.let { user ->
                            UserModeManagerObject.setMode(mode, this@RegisterWithAssessmentActivity)
                        }
                        
                        // 進入主頁面
                        navigateToMainActivity()
                    }
                )
            }
            
            RegistrationStep.MBTI_ASSESSMENT -> {
                // TODO: MBTI 測評頁面
                // MBTIAssessmentScreen(...)
                
                // 暫時模擬完成
                LaunchedEffect(Unit) {
                    // 這裡將來會放 MBTI 測評組件
                    // 完成後進入下一個測評
                }
            }
            
            RegistrationStep.HOLLAND_ASSESSMENT -> {
                // TODO: Holland 測評頁面
                // HollandAssessmentScreen(...)
            }
            
            RegistrationStep.INTELLIGENCE_ASSESSMENT -> {
                // TODO: 多元智能測評頁面
                // IntelligenceAssessmentScreen(...)
            }
            
            RegistrationStep.GAMING_ASSESSMENT -> {
                // TODO: 遊戲技能測評頁面
                // GamingAssessmentScreen(...)
            }
            
            RegistrationStep.COMPLETED -> {
                // 測評完成，進入主頁面
                LaunchedEffect(Unit) {
                    navigateToMainActivity()
                }
            }
        }
    }
    
    /**
     * 保存用戶到數據庫
     */
    private fun saveUserToDatabase(user: User, onSuccess: () -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("RegisterWithAssessment", "開始保存用戶數據: ${user.name}")
                
                // 保存到數據庫並等待結果
                val result = userRepository.createUser(user)
                
                when (result) {
                    is com.youthcareerguide.core.common.Result.Success -> {
                        Log.d("RegisterWithAssessment", "用戶數據創建成功")
                        
                        // 保存用戶會話狀態
                        UserSession.login(user)
                        Log.d("RegisterWithAssessment", "用戶會話已保存")
                        
                        // 設置當前用戶
                        currentUser = user
                        
                        withContext(Dispatchers.Main) {
                            onSuccess()
                        }
                    }
                    is com.youthcareerguide.core.common.Result.Error -> {
                        Log.e("RegisterWithAssessment", "保存用戶數據失敗: ${result.exception?.message}")
                        result.exception?.printStackTrace()
                    }
                    is com.youthcareerguide.core.common.Result.Loading -> {
                        Log.w("RegisterWithAssessment", "收到 Loading 狀態，這不應該發生")
                    }
                }
            } catch (e: Exception) {
                Log.e("RegisterWithAssessment", "保存用戶數據時發生錯誤", e)
                e.printStackTrace()
            }
        }
    }
    
    /**
     * 導航到主頁面
     */
    private fun navigateToMainActivity() {
        val intent = Intent(this, NewUIMainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        intent.putExtra("user_registered", true) // 傳遞標誌表示用戶已註冊
        startActivity(intent)
        finish()
    }
}

