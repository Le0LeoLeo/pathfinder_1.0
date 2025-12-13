package com.youthcareerguide.app.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast

/**
 * Toast 管理工具類
 * 解決 Toast 被系統殺死的問題
 */
object ToastManager {
    
    private val toastQueue = mutableListOf<ToastInfo>()
    private var isShowing = false
    private val handler = Handler(Looper.getMainLooper())
    
    data class ToastInfo(
        val context: Context,
        val message: String,
        val duration: Int = Toast.LENGTH_SHORT
    )
    
    /**
     * 顯示 Toast，確保不會被系統殺死
     */
    fun showToast(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
        val toastInfo = ToastInfo(context, message, duration)
        toastQueue.add(toastInfo)
        
        if (!isShowing) {
            showNextToast()
        }
    }
    
    /**
     * 顯示下一個 Toast
     */
    private fun showNextToast() {
        if (toastQueue.isEmpty()) {
            isShowing = false
            return
        }
        
        isShowing = true
        val toastInfo = toastQueue.removeAt(0)
        
        try {
            val toast = Toast.makeText(toastInfo.context, toastInfo.message, toastInfo.duration)
            toast.show()
            
            // 根據持續時間設置延遲
            val delay = when (toastInfo.duration) {
                Toast.LENGTH_LONG -> 3500L
                else -> 2000L
            }
            
            handler.postDelayed({
                showNextToast()
            }, delay)
            
        } catch (e: Exception) {
            // 如果 Toast 顯示失敗，繼續下一個
            handler.postDelayed({
                showNextToast()
            }, 100)
        }
    }
    
    /**
     * 清除所有待顯示的 Toast
     */
    fun clearAll() {
        toastQueue.clear()
        handler.removeCallbacksAndMessages(null)
        isShowing = false
    }
    
    /**
     * 顯示短時間 Toast
     */
    fun showShort(context: Context, message: String) {
        showToast(context, message, Toast.LENGTH_SHORT)
    }
    
    /**
     * 顯示長時間 Toast
     */
    fun showLong(context: Context, message: String) {
        showToast(context, message, Toast.LENGTH_LONG)
    }
}
