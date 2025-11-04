package com.youthcareerguide.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase
import com.youthcareerguide.app.ai.chatbot.network.DeepSeekApiService
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager
import com.youthcareerguide.app.ai.chatbot.service.PersonalityQuizService
import kotlinx.coroutines.launch

/**
 * AI系統測試 Activity
 * 
 * 用途：快速測試DeepSeek AI系統是否正常運行
 * 
 * 測試內容：
 * 1. DeepSeek API連接
 * 2. 智能問答功能
 * 3. MBTI人格測試
 * 4. 數據庫連接
 */
class TestAISystemActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 測試AI系統
        testDeepSeekAI()
    }
    
    /**
     * 測試DeepSeek AI系統
     */
    private fun testDeepSeekAI() {
        lifecycleScope.launch {
            try {
                println("========================================")
                println("🚀 開始測試AI系統...")
                println("========================================")
                
                // 1. 初始化數據庫
                println("\n📦 步驟1: 初始化數據庫...")
                val database = AppDatabase.getDatabase(this@TestAISystemActivity)
                println("✅ 數據庫初始化成功")
                
                // 2. 創建API服務（使用BuildConfig中的API Key）
                println("\n🔑 步驟2: 創建DeepSeek API服務...")
                println("API Key: ${BuildConfig.DEEPSEEK_API_KEY.take(10)}...") // 只顯示前10個字符
                val apiService = DeepSeekApiService.create()
                println("✅ API服務創建成功")
                
                // 3. 初始化本地QA管理器
                println("\n📚 步驟3: 初始化本地QA管理器...")
                val localQAManager = LocalQAManager(database.localQADao())
                println("✅ 本地QA管理器初始化成功")
                
                // 4. 創建智能QA服務
                println("\n🤖 步驟4: 創建智能QA服務...")
                val intelligentQAService = IntelligentQAService(apiService, localQAManager)
                println("✅ 智能QA服務創建成功")
                
                // 5. 發送測試消息
                println("\n💬 步驟5: 發送測試消息...")
                val testQuestion = "你好，我想了解澳門升學"
                println("問題: $testQuestion")
                
                val response = intelligentQAService.generateIntelligentResponse(testQuestion)
                
                println("\n✅ 收到AI回應:")
                println("----------------------------------------")
                println(response)
                println("----------------------------------------")
                
                // 6. 測試MBTI系統
                println("\n🧠 步驟6: 測試MBTI人格測試系統...")
                val personalityQuizService = PersonalityQuizService()
                personalityQuizService.startQuiz()
                println("✅ MBTI測試系統初始化成功")
                
                // 顯示成功消息
                println("\n========================================")
                println("🎉 AI系統測試完成！所有功能正常！")
                println("========================================")
                
                runOnUiThread {
                    Toast.makeText(
                        this@TestAISystemActivity,
                        "✅ AI系統運行正常！\n請查看Logcat查看詳細測試結果",
                        Toast.LENGTH_LONG
                    ).show()
                }
                
            } catch (e: Exception) {
                println("\n========================================")
                println("❌ AI系統測試失敗")
                println("========================================")
                println("錯誤信息: ${e.message}")
                println("錯誤堆棧:")
                e.printStackTrace()
                
                runOnUiThread {
                    Toast.makeText(
                        this@TestAISystemActivity,
                        "❌ AI系統測試失敗: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}

/**
 * 快速測試代碼片段
 * 可以在任意Activity中使用
 */
object AISystemQuickTest {
    
    /**
     * 在任意Activity中調用此方法快速測試AI系統
     */
    fun testInActivity(activity: AppCompatActivity) {
        activity.lifecycleScope.launch {
            try {
                // 初始化服務
                val database = AppDatabase.getDatabase(activity)
                val apiService = DeepSeekApiService.create()
                val localQAManager = LocalQAManager(database.localQADao())
                val intelligentQAService = IntelligentQAService(apiService, localQAManager)
                
                // 發送測試消息
                val response = intelligentQAService.generateIntelligentResponse("歡迎")
                
                // 顯示結果
                println("AI回應: $response")
                Toast.makeText(activity, "AI系統正常！", Toast.LENGTH_SHORT).show()
                
            } catch (e: Exception) {
                println("測試失敗: ${e.message}")
                Toast.makeText(activity, "測試失敗: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

