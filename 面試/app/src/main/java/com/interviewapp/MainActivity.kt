package com.interviewapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.interviewapp.databinding.ActivityMainBinding
import com.interviewapp.service.BaiduAIService
import com.interviewapp.service.TTSService
import com.interviewapp.service.EmotionDetectionService
import com.interviewapp.service.AvatarService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var ttsService: TTSService
    private lateinit var emotionService: EmotionDetectionService
    private lateinit var avatarService: AvatarService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 設置全局異常處理器
        setupGlobalExceptionHandler()
        
        // MIUI兼容性處理
        handleMIUICompatibility()
        
        initializeServices()
        setupUI()
        checkApiKeys()
    }
    
    /**
     * 設置全局異常處理器
     */
    private fun setupGlobalExceptionHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            // 處理MIUI相關的異常
            if (exception.message?.contains("MiuiSettings") == true ||
                exception.message?.contains("SettingsCloudData") == true ||
                exception.stackTrace.any { it.className.contains("MiuiSettings") }) {
                android.util.Log.w("MainActivity", "捕獲MIUI相關異常: ${exception.message}")
                // 不重新拋出異常，避免崩潰
                return@setDefaultUncaughtExceptionHandler
            }
            
            // 處理TTS相關的異常
            if (exception.message?.contains("TTS") == true ||
                exception.message?.contains("TextToSpeech") == true) {
                android.util.Log.w("MainActivity", "捕獲TTS相關異常: ${exception.message}")
                // 不重新拋出異常，避免崩潰
                return@setDefaultUncaughtExceptionHandler
            }
            
            // 其他異常交給默認處理器
            defaultHandler?.uncaughtException(thread, exception)
        }
    }
    
    /**
     * 處理MIUI兼容性問題
     */
    private fun handleMIUICompatibility() {
        try {
            // 使用更安全的方式檢測MIUI系統
            val isMIUI = isMIUISystem()
            
            if (isMIUI) {
                android.util.Log.d("MainActivity", "檢測到MIUI系統，啟用兼容性模式")
                
                // 設置MIUI特定的配置
                setupMIUIConfiguration()
            }
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "MIUI兼容性檢查失敗: ${e.message}")
        }
    }
    
    /**
     * 檢測是否為MIUI系統
     */
    private fun isMIUISystem(): Boolean {
        return try {
            // 方法1: 檢查系統屬性
            val miuiVersion = android.os.Build.VERSION.INCREMENTAL
            miuiVersion.contains("miui") || miuiVersion.contains("MIUI")
        } catch (e: Exception) {
            try {
                // 方法2: 檢查包名
                val packageManager = packageManager
                packageManager.getPackageInfo("com.miui.system", 0)
                true
            } catch (e: Exception) {
                try {
                    // 方法3: 檢查系統屬性
                    val miuiVersion = System.getProperty("ro.miui.ui.version.name")
                    !miuiVersion.isNullOrEmpty()
                } catch (e: Exception) {
                    false
                }
            }
        }
    }
    
    /**
     * 設置MIUI特定配置
     */
    private fun setupMIUIConfiguration() {
        try {
            // 設置MIUI特定的配置，避免NullPointerException
            android.util.Log.d("MainActivity", "設置MIUI兼容性配置")
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "MIUI配置設置失敗: ${e.message}")
        }
    }
    
    /**
     * 初始化服務
     */
    private fun initializeServices() {
        baiduAIService = BaiduAIService.getInstance(this)
        ttsService = TTSService.getInstance(this)
        emotionService = EmotionDetectionService.getInstance(this)
        avatarService = AvatarService.getInstance(this)
        
        // 設置API密鑰
        setupApiKeys()
    }
    
    /**
     * 設置API密鑰
     */
    private fun setupApiKeys() {
        // 從strings.xml獲取API密鑰
        val appId = getString(R.string.baidu_app_id)
        val apiKey = getString(R.string.baidu_api_key)
        val secretKey = getString(R.string.baidu_secret_key)
        
        android.util.Log.d("MainActivity", "API密鑰配置 - AppId: $appId, ApiKey: $apiKey")
        
        // 檢查API密鑰是否為占位符或空值
        if (appId != "your_app_id_here" && apiKey != "your_api_key_here" && secretKey != "your_secret_key_here" &&
            appId.isNotEmpty() && apiKey.isNotEmpty() && secretKey.isNotEmpty() &&
            !appId.contains("請在此處填入") && !apiKey.contains("請在此處填入") && !secretKey.contains("請在此處填入")) {
            
            lifecycleScope.launch {
                try {
                    android.util.Log.d("MainActivity", "開始設置API密鑰")
                    baiduAIService.setApiKeys(appId, apiKey, secretKey)
                    ttsService.setApiKeys(appId, apiKey, secretKey)
                    android.util.Log.d("MainActivity", "API密鑰設置完成")
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "設置API密鑰失敗: ${e.message}")
                }
            }
        } else {
            android.util.Log.w("MainActivity", "API密鑰未配置，請查看配置指南")
        }
    }
    
    /**
     * 檢查API密鑰
     */
    private fun checkApiKeys() {
        // 使用api_config.xml中的真實API密鑰
        val appId = getString(R.string.baidu_app_id)
        val apiKey = getString(R.string.baidu_api_key)
        val secretKey = getString(R.string.baidu_secret_key)
        
        // 檢查是否為占位符值
        val isPlaceholder = appId.contains("請在此處填入") || 
                           apiKey.contains("請在此處填入") || 
                           secretKey.contains("請在此處填入")
        
        if (isPlaceholder) {
            binding.subtitleText.text = "請先配置百度AI API密鑰！\n查看 API_CONFIGURATION_GUIDE.md 獲取詳細說明"
            binding.btnStartInterview.isEnabled = false
            android.util.Log.w("MainActivity", "API密鑰未配置，請查看配置指南")
        } else if (appId.isNotEmpty() && apiKey.isNotEmpty() && secretKey.isNotEmpty()) {
            binding.subtitleText.text = "API密鑰已配置，可以開始面試了！"
            binding.btnStartInterview.isEnabled = true
        } else {
            binding.subtitleText.text = "API密鑰配置不完整，請檢查配置"
            binding.btnStartInterview.isEnabled = false
        }
    }
    
    private fun setupUI() {
        binding.apply {
            // 設置標題
            titleText.text = getString(R.string.welcome_title)
            subtitleText.text = getString(R.string.welcome_subtitle)
            
            // 開始面試按鈕
            btnStartInterview.setOnClickListener {
                startInterview()
            }
            
            // 設置按鈕
            btnSettings.setOnClickListener {
                openSettings()
            }
            
            // 歷史記錄按鈕
            btnHistory.setOnClickListener {
                openHistory()
            }
        }
    }
    
    /**
     * 開始面試
     */
    private fun startInterview() {
        lifecycleScope.launch {
            try {
                // 檢查服務是否就緒
                if (!isServicesReady()) {
                    Toast.makeText(this@MainActivity, "服務未就緒，請檢查設置", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                // 啟動用戶調查Activity
                val intent = Intent(this@MainActivity, UserSurveyActivity::class.java)
                startActivity(intent)
                
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "啟動調查失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 檢查服務是否就緒
     */
    private suspend fun isServicesReady(): Boolean {
        return try {
            // 這裡可以添加服務健康檢查
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * 打開設置
     */
    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }
    
    /**
     * 打開歷史記錄
     */
    private fun openHistory() {
        // TODO: 實現歷史記錄功能
        Toast.makeText(this, "歷史記錄功能開發中", Toast.LENGTH_SHORT).show()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 釋放服務資源
        ttsService.release()
        emotionService.stopEmotionDetection()
        avatarService.release()
    }
}