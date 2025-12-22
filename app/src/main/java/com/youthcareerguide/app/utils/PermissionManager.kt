package com.youthcareerguide.app.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * 權限管理工具類
 * 處理應用程式所需的所有權限請求
 */
object PermissionManager {
    
    // 基本權限列表
    private val BASIC_PERMISSIONS = arrayOf(
        Manifest.permission.INTERNET,
        Manifest.permission.ACCESS_NETWORK_STATE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.VIBRATE,
        Manifest.permission.WAKE_LOCK
    )
    
    // 通知權限
    private val NOTIFICATION_PERMISSIONS = arrayOf(
        Manifest.permission.POST_NOTIFICATIONS
    )
    
    // 媒體權限
    private val MEDIA_PERMISSIONS = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.CAMERA,
        Manifest.permission.MODIFY_AUDIO_SETTINGS
    )
    
    // 藍牙權限
    private val BLUETOOTH_PERMISSIONS = arrayOf(
        Manifest.permission.BLUETOOTH_CONNECT
    )
    
    /**
     * 檢查並請求基本權限
     */
    fun requestBasicPermissions(activity: Activity, requestCode: Int = 1001) {
        val permissionsToRequest = BASIC_PERMISSIONS.filter { permission ->
            ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(activity, permissionsToRequest.toTypedArray(), requestCode)
        }
    }
    
    /**
     * 檢查並請求通知權限
     */
    fun requestNotificationPermissions(activity: Activity, requestCode: Int = 1002) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionsToRequest = NOTIFICATION_PERMISSIONS.filter { permission ->
                ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED
            }
            
            if (permissionsToRequest.isNotEmpty()) {
                ActivityCompat.requestPermissions(activity, permissionsToRequest.toTypedArray(), requestCode)
            }
        }
    }
    
    /**
     * 檢查並請求媒體權限
     */
    fun requestMediaPermissions(activity: Activity, requestCode: Int = 1003) {
        val permissionsToRequest = MEDIA_PERMISSIONS.filter { permission ->
            ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED
        }
        
        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(activity, permissionsToRequest.toTypedArray(), requestCode)
        }
    }
    
    /**
     * 檢查並請求藍牙權限
     */
    fun requestBluetoothPermissions(activity: Activity, requestCode: Int = 1004) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val permissionsToRequest = BLUETOOTH_PERMISSIONS.filter { permission ->
                ContextCompat.checkSelfPermission(activity, permission) != PackageManager.PERMISSION_GRANTED
            }
            
            if (permissionsToRequest.isNotEmpty()) {
                ActivityCompat.requestPermissions(activity, permissionsToRequest.toTypedArray(), requestCode)
            }
        }
    }
    
    /**
     * 請求忽略電池優化權限
     */
    fun requestIgnoreBatteryOptimizations(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = activity.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!powerManager.isIgnoringBatteryOptimizations(activity.packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${activity.packageName}")
                }
                activity.startActivity(intent)
            }
        }
    }
    
    /**
     * 請求懸浮窗權限
     */
    fun requestSystemAlertWindowPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(activity)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                    data = Uri.parse("package:${activity.packageName}")
                }
                activity.startActivity(intent)
            }
        }
    }
    
    /**
     * 檢查所有權限是否已授予
     */
    fun areAllPermissionsGranted(context: Context): Boolean {
        val allPermissions = BASIC_PERMISSIONS + NOTIFICATION_PERMISSIONS + MEDIA_PERMISSIONS + BLUETOOTH_PERMISSIONS
        
        return allPermissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * 獲取未授予的權限列表
     */
    fun getDeniedPermissions(context: Context): List<String> {
        val allPermissions = BASIC_PERMISSIONS + NOTIFICATION_PERMISSIONS + MEDIA_PERMISSIONS + BLUETOOTH_PERMISSIONS
        
        return allPermissions.filter { permission ->
            ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
        }
    }
}
