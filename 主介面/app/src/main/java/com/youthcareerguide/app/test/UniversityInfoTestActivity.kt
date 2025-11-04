package com.youthcareerguide.app.test

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.DatabaseInitializer
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.network.UniversityInfoGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 測試大學詳細信息功能的簡單Activity
 */
class UniversityInfoTestActivity : AppCompatActivity() {
    
    private lateinit var universityInfoGenerator: UniversityInfoGenerator
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_university_info_test)
        
        // UniversityDao 已遷移至 Firebase，此測試需要更新
        // val database = AppDatabase.getDatabase(this)
        // val universityDao = database.universityDao()
        // universityInfoGenerator = UniversityInfoGenerator(
        //     apiKey = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce",
        //     universityDao = universityDao
        // )
        // 
        // // 初始化資料庫
        // CoroutineScope(Dispatchers.IO).launch {
        //     val databaseInitializer = DatabaseInitializer(universityDao)
        //     databaseInitializer.initializeUniversities()
        // }
        
        // 設置測試按鈕
        findViewById<Button>(R.id.btn_test_generate).setOnClickListener {
            testGenerateUniversityInfo()
        }
        
        findViewById<Button>(R.id.btn_test_saved).setOnClickListener {
            testGetSavedInfo()
        }
    }
    
    private fun testGenerateUniversityInfo() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val testUniversity = University(
                    name = "國立台灣大學",
                    city = "台北市",
                    ranking = 1,
                    tuition = 50000
                )
                
                val info = universityInfoGenerator.generateUniversityInfo(testUniversity, saveToDatabase = true)
                
                runOnUiThread {
                    Toast.makeText(this@UniversityInfoTestActivity, "生成成功: $info", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@UniversityInfoTestActivity, "生成失敗: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    private fun testGetSavedInfo() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val testUniversity = University(
                    name = "國立台灣大學",
                    city = "台北市",
                    ranking = 1,
                    tuition = 50000
                )
                
                val savedInfo = universityInfoGenerator.getSavedUniversityInfo(testUniversity)
                
                runOnUiThread {
                    if (savedInfo != null) {
                        Toast.makeText(this@UniversityInfoTestActivity, "已保存的資訊: $savedInfo", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@UniversityInfoTestActivity, "沒有找到已保存的資訊", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@UniversityInfoTestActivity, "讀取失敗: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
