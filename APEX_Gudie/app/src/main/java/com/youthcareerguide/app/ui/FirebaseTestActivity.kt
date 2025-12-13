package com.youthcareerguide.app.ui

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.di.DataModule
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import kotlinx.coroutines.launch

/**
 * Firebase 連接測試 Activity
 * 用於測試 Firebase Firestore 是否正常工作
 */
class FirebaseTestActivity : AppCompatActivity() {
    
    private val TAG = "FirebaseTest"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_firebase_test)
        
        // 延遲一秒後開始測試
        lifecycleScope.launch {
            kotlinx.coroutines.delay(1000)
            testFirebaseConnection()
        }
    }
    
    private fun testFirebaseConnection() {
        Log.d(TAG, "========================================")
        Log.d(TAG, "🚀 開始測試 Firebase 連接...")
        Log.d(TAG, "========================================")
        
        lifecycleScope.launch {
            try {
                // 1. 初始化 Firebase Firestore
                Log.d(TAG, "📦 步驟 1: 初始化 Firebase Firestore")
                val firestore = FirebaseFirestore.getInstance()
                Log.d(TAG, "✅ Firebase Firestore 初始化成功")
                
                // 2. 創建 Repository
                Log.d(TAG, "\n📦 步驟 2: 創建 FirebaseUniversityRepository")
                val firebaseRepo = FirebaseUniversityRepository(firestore, applicationContext)
                val database = DataModule.provideAppDatabase(applicationContext)
                val userDao = database.userDao()
                val userRepository = UserRepositoryImpl(userDao)
                val repository = UniversityRepository(firebaseRepo, applicationContext, userRepository)
                Log.d(TAG, "✅ Repository 創建成功")
                
                // 3. 獲取大學列表
                Log.d(TAG, "\n📦 步驟 3: 嘗試從 Firebase 載入大學資料...")
                showToast("🔄 正在連接 Firebase...")
                
                val result = repository.getAll()
                when (result) {
                    is com.youthcareerguide.core.common.Result.Success -> {
                        val universities = result.data
                        Log.d(TAG, "========================================")
                        Log.d(TAG, "✅ ✅ ✅ 成功！✅ ✅ ✅")
                        Log.d(TAG, "========================================")
                        Log.d(TAG, "📊 載入了 ${universities.size} 所大學")
                        Log.d(TAG, "")
                        
                        if (universities.isEmpty()) {
                            Log.w(TAG, "⚠️ 資料庫是空的！")
                            Log.w(TAG, "請在 Firebase Console 添加測試資料")
                            showToast("⚠️ Firebase 連接成功，但沒有資料！\n請在 Firebase Console 添加大學資料")
                        } else {
                            Log.d(TAG, "📋 大學清單：")
                            universities.forEachIndexed { index, uni ->
                                Log.d(TAG, "${index + 1}. ${uni.name}")
                                Log.d(TAG, "   - 城市: ${uni.city}")
                                Log.d(TAG, "   - 類型: Public/Private")
                                Log.d(TAG, "   - 排名: ${uni.ranking}")
                                Log.d(TAG, "")
                            }
                            showToast("🎉 成功！載入了 ${universities.size} 所大學\n" +
                                    "第一所: ${universities.firstOrNull()?.name ?: "N/A"}")
                        }
                        
                        Log.d(TAG, "========================================")
                        Log.d(TAG, "✅ Firebase 整合測試完成！")
                        Log.d(TAG, "========================================")
                    }
                    is com.youthcareerguide.core.common.Result.Error -> {
                        val error = result.exception
                        Log.e(TAG, "========================================")
                        Log.e(TAG, "❌ ❌ ❌ 失敗！❌ ❌ ❌")
                        Log.e(TAG, "========================================")
                        Log.e(TAG, "錯誤訊息: ${error.message}")
                        Log.e(TAG, "錯誤類型: ${error.javaClass.simpleName}")
                        error.printStackTrace()
                        
                        val errorMsg = when {
                            error.message?.contains("PERMISSION_DENIED") == true -> {
                                "🔒 權限被拒絕！\n" +
                                "請在 Firebase Console 檢查：\n" +
                                "1. Firestore 是否已啟用\n" +
                                "2. 安全規則是否設為 test mode"
                            }
                            error.message?.contains("network") == true -> {
                                "🌐 網路連接失敗！\n請檢查網路連接"
                            }
                            error.message?.contains("not found") == true -> {
                                "📦 Firestore 未啟用！\n" +
                                "請在 Firebase Console 啟用 Firestore Database"
                            }
                            else -> {
                                "❌ 未知錯誤：${error.message}"
                            }
                        }
                        
                        showToast(errorMsg)
                        Log.e(TAG, "========================================")
                    }
                    is com.youthcareerguide.core.common.Result.Loading -> {
                        Log.d(TAG, "⏳ 正在載入資料...")
                        showToast("⏳ 正在載入資料...")
                    }
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "========================================")
                Log.e(TAG, "❌ 初始化失敗！")
                Log.e(TAG, "========================================")
                Log.e(TAG, "錯誤: ${e.message}", e)
                showToast("❌ 初始化失敗：${e.message}")
            }
        }
    }
    
    private fun showToast(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }
}

