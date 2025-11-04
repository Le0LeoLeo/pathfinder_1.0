package com.youthcareerguide.app

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.youthcareerguide.app.R
import com.youthcareerguide.app.ui.GlassButton

class SimpleGlassTestActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.test_simple_glass)
        
        Log.d("GlassButton", "SimpleGlassTestActivity onCreate")
        
        // MaterialButton測試
        findViewById<MaterialButton>(R.id.material_btn_test).setOnClickListener {
            Toast.makeText(this, "MaterialButton點擊", Toast.LENGTH_SHORT).show()
            Log.d("GlassButton", "MaterialButton被點擊")
        }
        
        // GlassButton測試（無XML背景）
        findViewById<GlassButton>(R.id.glass_btn_test).setOnClickListener {
            Toast.makeText(this, "GlassButton點擊", Toast.LENGTH_SHORT).show()
            Log.d("GlassButton", "GlassButton被點擊")
        }
        
        // GlassButton + XML背景測試
        findViewById<GlassButton>(R.id.glass_btn_xml_test).setOnClickListener {
            Toast.makeText(this, "GlassButton + XML背景點擊", Toast.LENGTH_SHORT).show()
            Log.d("GlassButton", "GlassButton + XML背景被點擊")
        }
    }
}
