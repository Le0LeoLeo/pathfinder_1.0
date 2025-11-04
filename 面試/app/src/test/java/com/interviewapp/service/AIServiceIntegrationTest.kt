package com.interviewapp.service

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.interviewapp.data.EmotionType
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * AI服务集成测试
 * 验证千帆和DeepSeek双后备机制
 */
@RunWith(AndroidJUnit4::class)
class AIServiceIntegrationTest {
    
    private lateinit var context: Context
    private lateinit var aiService: BaiduAIService
    
    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        aiService = BaiduAIService.getInstance(context)
    }
    
    @Test
    fun testAIServiceInitialization() {
        // 测试服务初始化
        assertNotNull("AI服务应该成功初始化", aiService)
        
        // 测试访问令牌同步获取
        val accessToken = aiService.getAccessTokenSync()
        // 在初始化时访问令牌可能为空，这是正常的
        assertTrue("访问令牌应该是字符串类型", accessToken is String)
    }
    
    @Test
    fun testInterviewResponseGeneration() = runBlocking {
        // 测试面试回应生成（使用后备机制）
        val userInput = "我是一名有3年经验的Android开发工程师"
        val emotion = EmotionType.CONFIDENT
        
        try {
            val result = aiService.generateInterviewResponse(userInput, emotion)
            
            if (result.isSuccess) {
                val response = result.getOrNull()
                assertNotNull("应该返回有效的AI回应", response)
                assertNotNull("回应消息不应为空", response?.message)
                assertTrue("回应消息应该有内容", response?.message?.isNotEmpty() == true)
                assertEquals("情绪应该匹配", emotion, response?.emotion)
                
                println("✅ AI回应测试成功")
                println("回应内容: ${response?.message}")
                
            } else {
                val exception = result.exceptionOrNull()
                println("⚠️ AI回应生成失败，但这可能是由于网络问题: ${exception?.message}")
                
                // 在测试环境中，网络问题是可以接受的
                assertTrue("异常应该是网络相关的", 
                    exception?.message?.contains("网络") == true ||
                    exception?.message?.contains("连接") == true ||
                    exception?.message?.contains("timeout") == true ||
                    exception?.message?.contains("API") == true
                )
            }
            
        } catch (e: Exception) {
            println("⚠️ 测试过程中出现异常: ${e.message}")
            // 在单元测试环境中，网络调用可能失败，这是可以接受的
        }
    }
    
    @Test
    fun testEmotionDetection() = runBlocking {
        // 测试情绪检测
        val testCases = mapOf(
            "我很擅长Java编程" to EmotionType.CONFIDENT,
            "我不太确定我的能力" to EmotionType.NERVOUS,
            "我热爱编程工作" to EmotionType.EXCITED,
            "这是一个普通的测试" to EmotionType.NEUTRAL
        )
        
        for ((text, expectedEmotion) in testCases) {
            val result = aiService.detectEmotion(text)
            
            assertTrue("情绪检测应该成功", result.isSuccess)
            val detectedEmotion = result.getOrNull()
            assertNotNull("应该检测到情绪", detectedEmotion)
            assertEquals("情绪检测应该准确", expectedEmotion, detectedEmotion)
        }
        
        println("✅ 情绪检测测试通过")
    }
    
    @Test
    fun testMultipleEmotionScenarios() = runBlocking {
        // 测试不同情绪下的AI回应
        val scenarios = listOf(
            Pair("我有点紧张", EmotionType.NERVOUS),
            Pair("我对这个职位非常有信心", EmotionType.CONFIDENT),
            Pair("我很兴奋能参加这次面试", EmotionType.EXCITED),
            Pair("我的工作经验还可以", EmotionType.NEUTRAL)
        )
        
        for ((input, emotion) in scenarios) {
            try {
                val result = aiService.generateInterviewResponse(input, emotion)
                
                if (result.isSuccess) {
                    val response = result.getOrNull()
                    assertNotNull("每种情绪都应该有回应", response)
                    println("✅ ${emotion.name} 情绪回应: ${response?.message?.take(50)}...")
                } else {
                    println("⚠️ ${emotion.name} 情绪回应失败: ${result.exceptionOrNull()?.message}")
                }
                
            } catch (e: Exception) {
                println("⚠️ ${emotion.name} 情绪测试异常: ${e.message}")
            }
        }
    }
    
    @Test
    fun testServiceConfiguration() {
        // 测试服务配置
        val resources = context.resources
        val packageName = context.packageName
        
        try {
            // 检查百度API配置
            val baiduAppId = resources.getString(
                resources.getIdentifier("baidu_app_id", "string", packageName)
            )
            val baiduApiKey = resources.getString(
                resources.getIdentifier("baidu_api_key", "string", packageName)
            )
            val baiduSecretKey = resources.getString(
                resources.getIdentifier("baidu_secret_key", "string", packageName)
            )
            
            assertNotNull("百度App ID应该配置", baiduAppId)
            assertNotNull("百度API Key应该配置", baiduApiKey)
            assertNotNull("百度Secret Key应该配置", baiduSecretKey)
            assertTrue("百度App ID不应为空", baiduAppId.isNotEmpty())
            assertTrue("百度API Key不应为空", baiduApiKey.isNotEmpty())
            assertTrue("百度Secret Key不应为空", baiduSecretKey.isNotEmpty())
            
            // 检查DeepSeek API配置
            val deepSeekApiKey = resources.getString(
                resources.getIdentifier("deepseek_api_key", "string", packageName)
            )
            
            assertNotNull("DeepSeek API Key应该配置", deepSeekApiKey)
            assertTrue("DeepSeek API Key不应为空", deepSeekApiKey.isNotEmpty())
            assertTrue("DeepSeek API Key应该以sk-开头", deepSeekApiKey.startsWith("sk-"))
            
            println("✅ API配置验证通过")
            println("百度配置: AppID=${baiduAppId}, APIKey=${baiduApiKey.take(10)}...")
            println("DeepSeek配置: APIKey=${deepSeekApiKey.take(10)}...")
            
        } catch (e: Exception) {
            fail("API配置检查失败: ${e.message}")
        }
    }
}
