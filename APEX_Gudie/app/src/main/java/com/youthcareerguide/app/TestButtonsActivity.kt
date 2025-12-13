package com.youthcareerguide.app

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.ui.GlassButton

class TestButtonsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.test_buttons)
        
        Log.d("GlassButton", "TestButtonsActivity onCreate - 開始設置按鈕背景")
        
        // 設置半透明按鈕背景
        try {
            findViewById<GlassButton>(R.id.test_btn_primary).setGlassBackground(R.drawable.simple_glass_button_primary)
            Log.d("GlassButton", "Primary按鈕背景設置成功")
        } catch (e: Exception) {
            Log.e("GlassButton", "Primary按鈕背景設置失敗: ${e.message}")
        }
        
        try {
            findViewById<GlassButton>(R.id.test_btn_secondary).setGlassBackground(R.drawable.simple_glass_button_secondary)
            Log.d("GlassButton", "Secondary按鈕背景設置成功")
        } catch (e: Exception) {
            Log.e("GlassButton", "Secondary按鈕背景設置失敗: ${e.message}")
        }
        
        try {
            findViewById<GlassButton>(R.id.test_btn_outlined).setGlassBackground(R.drawable.simple_glass_button_outlined)
            Log.d("GlassButton", "Outlined按鈕背景設置成功")
        } catch (e: Exception) {
            Log.e("GlassButton", "Outlined按鈕背景設置失敗: ${e.message}")
        }
        
        try {
            findViewById<GlassButton>(R.id.test_btn_success).setGlassBackground(R.drawable.simple_glass_button_success)
            Log.d("GlassButton", "Success按鈕背景設置成功")
        } catch (e: Exception) {
            Log.e("GlassButton", "Success按鈕背景設置失敗: ${e.message}")
        }
        
        Log.d("GlassButton", "所有按鈕背景設置完成")
    }
}
