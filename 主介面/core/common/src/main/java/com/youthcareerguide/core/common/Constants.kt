package com.youthcareerguide.core.common

/**
 * 應用程式常數定義
 */
object Constants {
    
    // 應用程式資訊
    const val APP_NAME = "青少年職涯指南"
    const val APP_VERSION = "1.0.0"
    
    // 資料庫相關
    const val DATABASE_NAME = "youth_career_guide.db"
    const val DATABASE_VERSION = 1
    
    // 網路請求相關
    const val BASE_URL = "https://api.youthcareerguide.com/"
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
    
    // 分頁相關
    const val DEFAULT_PAGE_SIZE = 20
    const val MAX_PAGE_SIZE = 100
    
    // 快取相關
    const val CACHE_SIZE = 10 * 1024 * 1024L // 10MB
    const val CACHE_MAX_AGE = 24 * 60 * 60 * 1000L // 24小時
    
    // UI 相關
    const val ANIMATION_DURATION = 300L
    const val SPLASH_DELAY = 2000L
    
    // 功能模組路由
    object Routes {
        const val HOME = "home"
        const val INTERVIEW = "interview"
        const val RESUME = "resume"
        const val AI_ASSISTANT = "ai_assistant"
        const val UNIVERSITY = "university"
        const val SETTINGS = "settings"
    }
    
    // 底部導航標籤
    object BottomNav {
        const val HOME_TAB = "home_tab"
        const val INTERVIEW_TAB = "interview_tab"
        const val AI_TAB = "ai_tab"
        const val UNIVERSITY_TAB = "university_tab"
        const val SETTINGS_TAB = "settings_tab"
    }
}
