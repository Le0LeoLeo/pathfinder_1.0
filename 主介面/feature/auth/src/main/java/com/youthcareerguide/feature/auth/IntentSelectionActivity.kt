package com.youthcareerguide.feature.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.core.common.LocaleHelper
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.session.UserModeManager
import com.youthcareerguide.core.data.session.UserModeManagerObject
import com.youthcareerguide.core.data.session.UserSession
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import kotlinx.coroutines.launch

/**
 * 用戶意向選擇 Activity
 * 
 * 在註冊後或首次登入時顯示，讓用戶選擇使用模式
 * 選擇後自動跳轉至 MainActivity
 */
class IntentSelectionActivity : ComponentActivity() {
    
    /**
     * 重寫 attachBaseContext 以套用語言設定
     */
    override fun attachBaseContext(newBase: Context) {
        val localizedContext = LocaleHelper.onAttach(newBase)
        super.attachBaseContext(localizedContext)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 獲取用戶名稱
        val userName = intent.getStringExtra(EXTRA_USER_NAME) ?: 
                      UserSession.currentUser.value?.name ?: "同學"
        
        setContent {
            YouthCareerGuideTheme {
                IntentSelectionScreen(
                    userName = userName,
                    onModeSelected = { mode ->
                        handleModeSelection(mode)
                    }
                )
            }
        }
    }
    
    /**
     * 處理模式選擇
     */
    private fun handleModeSelection(mode: UserMode) {
        lifecycleScope.launch {
            try {
                // 保存用戶模式
                UserModeManagerObject.setMode(mode, this@IntentSelectionActivity)
                
                android.util.Log.d(
                    "IntentSelectionActivity",
                    "✅ 用戶模式已保存: ${mode.displayName}"
                )
                
                // 跳轉至主頁面
                navigateToMainActivity()
                
            } catch (e: Exception) {
                android.util.Log.e(
                    "IntentSelectionActivity",
                    "❌ 保存用戶模式失敗",
                    e
                )
                // 即使失敗也跳轉，因為默認模式是 EXPLORE
                navigateToMainActivity()
            }
        }
    }
    
    /**
     * 跳轉至主頁面
     * 使用包名方式跳轉，避免直接依賴 app 模組
     */
    private fun navigateToMainActivity() {
        val intent = Intent().apply {
            setClassName(
                "com.youthcareerguide.app",
                "com.youthcareerguide.app.MainActivity"
            )
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
    
    companion object {
        /**
         * Intent 額外參數：用戶名稱
         */
        const val EXTRA_USER_NAME = "extra_user_name"
        
        /**
         * 啟動 IntentSelectionActivity
         */
        fun start(activity: android.app.Activity, userName: String? = null) {
            val intent = Intent(activity, IntentSelectionActivity::class.java).apply {
                userName?.let { putExtra(EXTRA_USER_NAME, it) }
            }
            activity.startActivity(intent)
        }
    }
}

