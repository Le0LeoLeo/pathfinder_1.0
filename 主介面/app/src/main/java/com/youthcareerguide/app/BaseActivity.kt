package com.youthcareerguide.app

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.core.common.LocaleHelper

/**
 * 🌐 BaseActivity - 基礎 Activity
 * 
 * 所有 Activity 的基類，負責：
 * 1. 在 Activity 啟動時套用語言設定
 * 2. 提供統一的語言切換功能
 * 
 * 使用方式：
 * - 讓所有 Activity 繼承此類
 * - 語言設定會自動套用
 */
open class BaseActivity : AppCompatActivity() {
    
    /**
     * 重寫 attachBaseContext 以套用語言設定
     * 這確保每個 Activity 啟動時都使用正確的語言
     */
    override fun attachBaseContext(newBase: Context) {
        val localizedContext = LocaleHelper.onAttach(newBase)
        super.attachBaseContext(localizedContext)
    }
    
    /**
     * 切換語言並重啟 Activity
     * 
     * @param languageCode 語言代碼 (zh-TW, zh-CN, system)
     * @param useRecreate 是否使用 recreate() 方法（較快但可能有動畫問題）
     */
    protected fun changeLanguage(languageCode: String, useRecreate: Boolean = true) {
        LocaleHelper.setLocale(this, languageCode)
        LocaleHelper.restartActivity(
            activity = this,
            mainActivityClass = MainActivity::class.java,
            useRecreate = useRecreate
        )
    }
    
    /**
     * 取得目前語言顯示名稱
     */
    protected fun getCurrentLanguageDisplayName(): String {
        return LocaleHelper.getCurrentLanguageDisplayName(this)
    }
    
    /**
     * 取得目前語言代碼
     */
    protected fun getCurrentLanguageCode(): String {
        return LocaleHelper.getSavedLanguage(this)
    }
}


