package com.youthcareerguide.core.common

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import android.util.Log
import java.util.Locale

/**
 * 🌐 LocaleHelper - 語言管理器
 * 
 * 負責管理應用程式的語言設定，支援：
 * - 繁體中文 (zh-TW)
 * - 簡體中文 (zh-CN)  
 * - 跟隨系統 (system)
 * 
 * 使用方式：
 * 1. 在 BaseActivity.attachBaseContext() 中呼叫 LocaleHelper.onAttach(context)
 * 2. 使用 LocaleHelper.setLocale(context, languageCode) 切換語言
 * 3. 切換後呼叫 activity.recreate() 或重啟 MainActivity 刷新介面
 */
object LocaleHelper {
    
    private const val TAG = "LocaleHelper"
    private const val PREFS_NAME = "apex_language_settings"
    private const val KEY_LANGUAGE = "selected_language"
    
    // 語言代碼常量
    const val LANGUAGE_TRADITIONAL_CHINESE = "zh-TW"  // 繁體中文
    const val LANGUAGE_SIMPLIFIED_CHINESE = "zh-CN"   // 簡體中文
    const val LANGUAGE_SYSTEM = "system"              // 跟隨系統
    
    /**
     * 語言選項資料類
     */
    data class LanguageOption(
        val code: String,
        val displayName: String,
        val nativeName: String
    )
    
    /**
     * 可用的語言選項列表
     */
    val availableLanguages = listOf(
        LanguageOption(LANGUAGE_SYSTEM, "跟隨系統", "System Default"),
        LanguageOption(LANGUAGE_TRADITIONAL_CHINESE, "繁體中文", "繁體中文"),
        LanguageOption(LANGUAGE_SIMPLIFIED_CHINESE, "简体中文", "简体中文")
    )
    
    /**
     * 在 Activity 啟動時呼叫，包裝 Context 以套用語言設定
     * 應在 BaseActivity.attachBaseContext() 中呼叫
     * 
     * @param context 原始 Context
     * @return 包裝後的 Context（已套用語言設定）
     */
    fun onAttach(context: Context): Context {
        // 使用應用程式級別的 Context 來讀取設定，避免循環依賴
        val appContext = context.applicationContext ?: context
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedLanguage = prefs.getString(KEY_LANGUAGE, LANGUAGE_SYSTEM) ?: LANGUAGE_SYSTEM
        Log.d(TAG, "🌐 onAttach: 讀取到語言設定 = $savedLanguage")
        return setLocaleInternal(context, savedLanguage)
    }
    
    /**
     * 設定並儲存語言偏好
     * 
     * @param context Context
     * @param languageCode 語言代碼 (zh-TW, zh-CN, system)
     */
    fun setLocale(context: Context, languageCode: String) {
        Log.d(TAG, "🌐 setLocale: 設定語言為 $languageCode")
        saveLanguage(context, languageCode)
        
        // 🔧 關鍵修復：同時更新 Application 的資源配置
        val locale = getLocaleFromCode(languageCode, context)
        updateApplicationResources(context, locale)
    }
    
    /**
     * 取得目前儲存的語言設定
     * 
     * @param context Context
     * @return 語言代碼
     */
    fun getSavedLanguage(context: Context): String {
        val prefs = getPreferences(context)
        return prefs.getString(KEY_LANGUAGE, LANGUAGE_SYSTEM) ?: LANGUAGE_SYSTEM
    }
    
    /**
     * 取得目前語言的顯示名稱
     * 
     * @param context Context
     * @return 語言顯示名稱
     */
    fun getCurrentLanguageDisplayName(context: Context): String {
        val savedLanguage = getSavedLanguage(context)
        return availableLanguages.find { it.code == savedLanguage }?.displayName ?: "跟隨系統"
    }
    
    /**
     * 取得目前使用的 Locale
     * 
     * @param context Context
     * @return Locale 物件
     */
    fun getCurrentLocale(context: Context): Locale {
        val savedLanguage = getSavedLanguage(context)
        return getLocaleFromCode(savedLanguage, context)
    }
    
    /**
     * 內部方法：設定 Locale 並返回新的 Context
     */
    private fun setLocaleInternal(context: Context, languageCode: String): Context {
        val locale = getLocaleFromCode(languageCode, context)
        Log.d(TAG, "🌐 setLocaleInternal: 設定 Locale = ${locale.language}_${locale.country}")
        
        Locale.setDefault(locale)
        
        val config = Configuration(context.resources.configuration)
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // Android 7.0+ 使用 LocaleList
            val localeList = LocaleList(locale)
            LocaleList.setDefault(localeList)
            config.setLocales(localeList)
            config.setLocale(locale)
            context.createConfigurationContext(config)
        } else {
            // Android 7.0 以下
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
            context
        }
    }
    
    /**
     * 🔧 更新 Application 級別的資源配置
     * 這是確保語言切換生效的關鍵
     */
    @Suppress("DEPRECATION")
    private fun updateApplicationResources(context: Context, locale: Locale) {
        try {
            val appContext = context.applicationContext ?: return
            val resources = appContext.resources
            val config = Configuration(resources.configuration)
            
            Locale.setDefault(locale)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val localeList = LocaleList(locale)
                LocaleList.setDefault(localeList)
                config.setLocales(localeList)
                config.setLocale(locale)
            } else {
                config.locale = locale
            }
            
            // 🔧 關鍵：更新 Application 的資源配置
            resources.updateConfiguration(config, resources.displayMetrics)
            
            Log.d(TAG, "✅ Application 資源已更新為 ${locale.language}_${locale.country}")
        } catch (e: Exception) {
            Log.e(TAG, "❌ 更新 Application 資源失敗", e)
        }
    }
    
    /**
     * 根據語言代碼取得 Locale 物件
     * 
     * 注意：Android 資源資料夾命名規則：
     * - 繁體中文: values-zh-rTW (對應 Locale("zh", "TW"))
     * - 簡體中文: values-zh-rCN (對應 Locale.SIMPLIFIED_CHINESE 或 Locale("zh", "CN"))
     */
    private fun getLocaleFromCode(languageCode: String, context: Context): Locale {
        return when (languageCode) {
            LANGUAGE_TRADITIONAL_CHINESE -> Locale.TRADITIONAL_CHINESE  // zh_TW
            LANGUAGE_SIMPLIFIED_CHINESE -> Locale.SIMPLIFIED_CHINESE    // zh_CN
            LANGUAGE_SYSTEM -> getSystemLocale(context)
            else -> Locale.TRADITIONAL_CHINESE // 預設繁體中文
        }
    }
    
    /**
     * 取得系統語言設定
     */
    private fun getSystemLocale(context: Context): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
    }
    
    /**
     * 儲存語言設定到 SharedPreferences
     */
    private fun saveLanguage(context: Context, languageCode: String) {
        val prefs = getPreferences(context)
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
    }
    
    /**
     * 取得 SharedPreferences
     */
    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * 重啟 Activity 以套用新語言
     * 
     * @param activity 當前 Activity
     * @param mainActivityClass MainActivity 的 Class（用於完全重啟）
     * @param useRecreate 是否使用 recreate()（較快但可能有動畫問題）
     */
    fun restartActivity(
        activity: Activity,
        mainActivityClass: Class<*>? = null,
        useRecreate: Boolean = true
    ) {
        if (useRecreate) {
            activity.recreate()
        } else if (mainActivityClass != null) {
            // 完全重啟到 MainActivity
            val intent = Intent(activity, mainActivityClass)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            activity.startActivity(intent)
            activity.finish()
        }
    }
}

