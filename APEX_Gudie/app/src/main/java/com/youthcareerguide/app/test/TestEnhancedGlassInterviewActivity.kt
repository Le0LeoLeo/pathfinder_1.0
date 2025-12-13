package com.youthcareerguide.app.test

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R

/**
 * 測試增強半透明面試介面的活動
 */
class TestEnhancedGlassInterviewActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.test_enhanced_glass_interview)
        
        // 設置標題
        title = "Enhanced Glass Interview Interface"
        
        // 設置返回按鈕
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
