package com.youthcareerguide.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.ui.home.HomeFragment
import com.youthcareerguide.app.ui.ai.AIAssistantFragment
import com.youthcareerguide.app.ui.interview.InterviewFragment
import com.youthcareerguide.app.ui.university.UniversityFragment
import com.youthcareerguide.app.ui.settings.SettingsFragment
import android.widget.ImageView
import android.widget.TextView
import android.widget.LinearLayout
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 新UI主活動 - 使用XML佈局
 * 這是基於新UI設計的XML實現
 * 🌐 繼承 BaseActivity 以支援語言切換
 */
@AndroidEntryPoint
class NewUIMainActivity : BaseActivity() {

    private var currentFragmentId = R.id.tabHome
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化數據庫和Repository
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 🔧 修復：立即設置 ContentView，避免空白屏幕
        // 無論是否需要跳轉到註冊頁面，都先顯示主界面佈局
        initializeMainActivity()
        
        // 檢查是否從註冊頁面跳轉過來（用戶已註冊）
        val userRegistered = intent.getBooleanExtra("user_registered", false)
        if (!userRegistered) {
            // 背景檢查是否為首次使用（不阻塞 UI）
            checkFirstTimeUserAsync()
        } else {
            Log.d("NewUIMainActivity", "✅ 用戶已註冊，直接啟動主界面")
        }
    }
    
    /**
     * 🔧 異步檢查是否為首次使用（不阻塞 UI）
     * 如果沒有用戶資料，則跳轉到註冊頁面
     */
    private fun checkFirstTimeUserAsync() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                Log.d("NewUIMainActivity", "🔍 背景檢查用戶數據...")
                
                // 檢查數據庫中是否有用戶資料（只獲取第一個結果）
                val userResult = userRepository.getAllUsers().first { result ->
                    // 跳過 Loading 狀態，等待 Success 或 Error
                    result !is com.youthcareerguide.core.common.Result.Loading
                }
                
                when (userResult) {
                    is com.youthcareerguide.core.common.Result.Success -> {
                        val users = userResult.data
                        Log.d("NewUIMainActivity", "✅ 找到 ${users.size} 個用戶")
                        
                        if (users.isEmpty()) {
                            // 沒有用戶，跳轉到註冊頁面
                            Log.d("NewUIMainActivity", "📝 沒有找到用戶，跳轉到註冊頁面")
                            withContext(Dispatchers.Main) {
                                navigateToRegister()
                            }
                        } else {
                            // 有用戶，保持在主界面
                            Log.d("NewUIMainActivity", "✅ 用戶已註冊: ${users.first().name}")
                        }
                    }
                    is com.youthcareerguide.core.common.Result.Error -> {
                        // 發生錯誤，跳轉到註冊頁面
                        Log.e("NewUIMainActivity", "❌ 載入用戶數據時發生錯誤: ${userResult.exception}")
                        withContext(Dispatchers.Main) {
                            navigateToRegister()
                        }
                    }
                    is com.youthcareerguide.core.common.Result.Loading -> {
                        // 不應該到達這裡，因為我們已經過濾了 Loading 狀態
                        Log.w("NewUIMainActivity", "⚠️ 意外收到 Loading 狀態")
                    }
                }
            } catch (e: Exception) {
                // 發生異常，跳轉到註冊頁面
                Log.e("NewUIMainActivity", "❌ 檢查用戶數據時發生異常", e)
                withContext(Dispatchers.Main) {
                    navigateToRegister()
                }
            }
        }
    }
    
    /**
     * 跳轉到註冊頁面
     */
    private fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
        finish() // 關閉當前Activity，防止用戶按返回鍵回到空白頁面
    }
    
    /**
     * 初始化主活動（正常啟動）
     */
    private fun initializeMainActivity() {
        setContentView(R.layout.activity_main)

        // 初始化底部導航
        setupBottomNavigation()

        // 預設顯示首頁
        loadFragment(HomeFragment())
    }

    private fun setupBottomNavigation() {
        val tabAI = findViewById<LinearLayout>(R.id.tabAI)
        val tabInterview = findViewById<LinearLayout>(R.id.tabInterview)
        val tabHome = findViewById<LinearLayout>(R.id.tabHome)
        val tabUniversity = findViewById<LinearLayout>(R.id.tabUniversity)
        val tabSettings = findViewById<LinearLayout>(R.id.tabSettings)

        tabAI.setOnClickListener {
            selectTab(R.id.tabAI)
            loadFragment(AIAssistantFragment())
        }

        tabInterview.setOnClickListener {
            selectTab(R.id.tabInterview)
            loadFragment(InterviewFragment())
        }

        tabHome.setOnClickListener {
            selectTab(R.id.tabHome)
            loadFragment(HomeFragment())
        }

        tabUniversity.setOnClickListener {
            selectTab(R.id.tabUniversity)
            loadFragment(UniversityFragment())
        }

        tabSettings.setOnClickListener {
            selectTab(R.id.tabSettings)
            loadFragment(SettingsFragment())
        }

        // 設置初始選中狀態
        selectTab(R.id.tabHome)
    }

    private fun selectTab(tabId: Int) {
        // 重置所有標籤
        resetAllTabs()

        // 設置選中的標籤
        currentFragmentId = tabId
        when (tabId) {
            R.id.tabAI -> {
                findViewById<ImageView>(R.id.iconAI).setColorFilter(getColor(R.color.gray_900))
                findViewById<TextView>(R.id.labelAI).setTextColor(getColor(R.color.gray_900))
            }
            R.id.tabInterview -> {
                findViewById<ImageView>(R.id.iconInterview).setColorFilter(getColor(R.color.gray_900))
                findViewById<TextView>(R.id.labelInterview).setTextColor(getColor(R.color.gray_900))
            }
            R.id.tabHome -> {
                // 主頁按鈕已經有特殊樣式，不需要改變
            }
            R.id.tabUniversity -> {
                findViewById<ImageView>(R.id.iconUniversity).setColorFilter(getColor(R.color.gray_900))
                findViewById<TextView>(R.id.labelUniversity).setTextColor(getColor(R.color.gray_900))
            }
            R.id.tabSettings -> {
                findViewById<ImageView>(R.id.iconSettings).setColorFilter(getColor(R.color.gray_900))
                findViewById<TextView>(R.id.labelSettings).setTextColor(getColor(R.color.gray_900))
            }
        }
    }

    private fun resetAllTabs() {
        val grayColor = getColor(R.color.gray_400)
        
        findViewById<ImageView>(R.id.iconAI).setColorFilter(grayColor)
        findViewById<TextView>(R.id.labelAI).setTextColor(grayColor)
        
        findViewById<ImageView>(R.id.iconInterview).setColorFilter(grayColor)
        findViewById<TextView>(R.id.labelInterview).setTextColor(grayColor)
        
        findViewById<ImageView>(R.id.iconUniversity).setColorFilter(grayColor)
        findViewById<TextView>(R.id.labelUniversity).setTextColor(grayColor)
        
        findViewById<ImageView>(R.id.iconSettings).setColorFilter(grayColor)
        findViewById<TextView>(R.id.labelSettings).setTextColor(grayColor)
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out
            )
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
    
    /**
     * 公開方法：讓其他Fragment可以切換標籤
     * @param tabIndex 標籤索引 (0=AI, 1=面試, 2=主頁, 3=大學, 4=設定)
     */
    fun switchToTab(tabIndex: Int) {
        val tabId = when (tabIndex) {
            0 -> R.id.tabAI
            1 -> R.id.tabInterview
            2 -> R.id.tabHome
            3 -> R.id.tabUniversity
            4 -> R.id.tabSettings
            else -> R.id.tabHome
        }
        
        val fragment = when (tabIndex) {
            0 -> AIAssistantFragment()
            1 -> InterviewFragment()
            2 -> HomeFragment()
            3 -> UniversityFragment()
            4 -> SettingsFragment()
            else -> HomeFragment()
        }
        
        selectTab(tabId)
        loadFragment(fragment)
    }
}

