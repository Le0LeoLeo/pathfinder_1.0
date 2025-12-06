package com.interviewapp.utils

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.youthcareerguide.app.R

/**
 * 统一错误处理工具类
 * 提供用户友好的错误消息和日志记录
 */
object ErrorHandler {
    
    private const val TAG = "ErrorHandler"
    
    /**
     * 处理API错误并显示用户友好的消息
     */
    fun handleAPIError(context: Context, error: Throwable, showToast: Boolean = true) {
        val userMessage = when {
            error.message?.contains("No permission to access data") == true -> {
                Log.e(TAG, "API权限错误: ${error.message}")
                "API服务暂时不可用，请检查网络连接或稍后重试"
            }
            error.message?.contains("API密鑰未正確配置") == true -> {
                Log.e(TAG, "API密钥配置错误: ${error.message}")
                "服务配置问题，请联系技术支持"
            }
            error.message?.contains("网络") == true || error.message?.contains("network") == true -> {
                Log.e(TAG, "网络错误: ${error.message}")
                "网络连接异常，请检查网络设置"
            }
            error.message?.contains("TTS") == true -> {
                Log.e(TAG, "TTS错误: ${error.message}")
                "语音服务暂时不可用，将使用文字显示"
            }
            error.message?.contains("语音识别") == true -> {
                Log.e(TAG, "语音识别错误: ${error.message}")
                "语音识别失败，请重新录音或使用文字输入"
            }
            else -> {
                Log.e(TAG, "未知错误: ${error.message}")
                "服务暂时不可用，请稍后重试"
            }
        }
        
        if (showToast) {
            Toast.makeText(context, userMessage, Toast.LENGTH_LONG).show()
        }
    }
    
    /**
     * 处理TTS初始化失败
     */
    fun handleTTSError(context: Context, error: String, showToast: Boolean = true) {
        Log.w(TAG, "TTS错误: $error")
        
        val userMessage = when {
            error.contains("不支持TTS服務") -> "设备不支持语音播放，将使用文字显示"
            error.contains("初始化失敗") -> "语音服务初始化失败，将使用文字显示"
            else -> "语音服务暂时不可用，将使用文字显示"
        }
        
        if (showToast) {
            Toast.makeText(context, userMessage, Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 处理语音识别错误
     */
    fun handleSpeechRecognitionError(context: Context, error: String, showToast: Boolean = true) {
        Log.w(TAG, "语音识别错误: $error")
        
        val userMessage = when {
            error.contains("空字符串") -> "没有识别到语音，请重新录音"
            error.contains("没有识别到语音") -> "语音识别失败，请重新录音"
            error.contains("网络") -> "网络连接异常，请检查网络后重试"
            error.contains("错误码") -> "语音识别服务异常，请重新录音"
            error.contains("API响应格式错误") -> "语音识别服务异常，请重新录音"
            else -> "语音识别失败，请重新录音或使用文字输入"
        }
        
        if (showToast) {
            Toast.makeText(context, userMessage, Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 记录详细错误信息（仅用于调试）
     */
    fun logDetailedError(tag: String, error: Throwable, context: String = "") {
        Log.e(tag, "错误上下文: $context")
        Log.e(tag, "错误类型: ${error.javaClass.simpleName}")
        Log.e(tag, "错误消息: ${error.message}")
        Log.e(tag, "错误堆栈: ", error)
    }
    
    /**
     * 检查是否为网络相关错误
     */
    fun isNetworkError(error: Throwable): Boolean {
        return error.message?.let { message ->
            message.contains("网络") || 
            message.contains("network") || 
            message.contains("connection") ||
            message.contains("timeout") ||
            message.contains("unreachable")
        } ?: false
    }
    
    /**
     * 检查是否为API权限错误
     */
    fun isAPIPermissionError(error: Throwable): Boolean {
        return error.message?.let { message ->
            message.contains("No permission") ||
            message.contains("权限") ||
            message.contains("unauthorized") ||
            message.contains("forbidden")
        } ?: false
    }
}

