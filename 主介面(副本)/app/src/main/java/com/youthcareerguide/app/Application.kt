package com.youthcareerguide.app

import android.app.Application
import com.youthcareerguide.app.utils.AppLifecycleManager
import com.youthcareerguide.app.utils.ToastManager
import com.youthcareerguide.core.data.session.UserSession
import dagger.hilt.android.HiltAndroidApp

/**
 * 應用程式類別
 * 初始化 Hilt 依賴注入
 */
@HiltAndroidApp
class YouthCareerGuideApplication : Application() {
    
    companion object {
        lateinit var instance: YouthCareerGuideApplication
            private set
    }
    
    private lateinit var lifecycleManager: AppLifecycleManager
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // 初始化用戶會話管理器
        UserSession.initialize(this)
        
        // 初始化生命週期管理器
        lifecycleManager = AppLifecycleManager()
        registerActivityLifecycleCallbacks(lifecycleManager)
        
        // 在這裡可以進行應用程式的初始化工作
        // 例如：初始化分析工具、設定全域配置等
    }
    
    /**
     * 獲取生命週期管理器
     */
    fun getLifecycleManager(): AppLifecycleManager {
        return lifecycleManager
    }
    
    /**
     * 顯示 Toast 的便捷方法
     */
    fun showToast(message: String, duration: Int = android.widget.Toast.LENGTH_SHORT) {
        ToastManager.showToast(this, message, duration)
    }
}
