package com.youthcareerguide.app.utils

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log

/**
 * 應用程式生命週期管理器
 * 監控應用程式狀態，確保穩定性
 */
class AppLifecycleManager : Application.ActivityLifecycleCallbacks {
    
    private var activityCount = 0
    private var isAppInForeground = false
    
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        Log.d("AppLifecycleManager", "Activity created: ${activity.javaClass.simpleName}")
    }
    
    override fun onActivityStarted(activity: Activity) {
        activityCount++
        if (!isAppInForeground) {
            isAppInForeground = true
            Log.d("AppLifecycleManager", "App entered foreground")
            onAppEnteredForeground()
        }
    }
    
    override fun onActivityResumed(activity: Activity) {
        Log.d("AppLifecycleManager", "Activity resumed: ${activity.javaClass.simpleName}")
    }
    
    override fun onActivityPaused(activity: Activity) {
        Log.d("AppLifecycleManager", "Activity paused: ${activity.javaClass.simpleName}")
    }
    
    override fun onActivityStopped(activity: Activity) {
        activityCount--
        if (activityCount == 0) {
            isAppInForeground = false
            Log.d("AppLifecycleManager", "App entered background")
            onAppEnteredBackground()
        }
    }
    
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
        Log.d("AppLifecycleManager", "Activity saving state: ${activity.javaClass.simpleName}")
    }
    
    override fun onActivityDestroyed(activity: Activity) {
        Log.d("AppLifecycleManager", "Activity destroyed: ${activity.javaClass.simpleName}")
    }
    
    /**
     * 應用程式進入前台時的處理
     */
    private fun onAppEnteredForeground() {
        // 可以在這裡添加應用程式進入前台時的處理邏輯
        // 例如：重新連接服務、更新數據等
    }
    
    /**
     * 應用程式進入後台時的處理
     */
    private fun onAppEnteredBackground() {
        // 可以在這裡添加應用程式進入後台時的處理邏輯
        // 例如：保存數據、暫停服務等
    }
    
    /**
     * 檢查應用程式是否在前台
     */
    fun isAppInForeground(): Boolean {
        return isAppInForeground
    }
    
    /**
     * 獲取當前活動的 Activity 數量
     */
    fun getActivityCount(): Int {
        return activityCount
    }
}
