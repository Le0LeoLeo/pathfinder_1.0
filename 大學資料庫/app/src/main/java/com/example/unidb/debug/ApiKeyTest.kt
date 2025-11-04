package com.example.unidb.debug

import com.example.unidb.BuildConfig
import android.util.Log
import com.example.unidb.network.BaiduQianfanApi
import com.example.unidb.network.QianfanMessage
import com.example.unidb.network.QianfanRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object ApiKeyTest {
    fun logApiKey() {
        val apiKey = BuildConfig.BAIDU_QIANFAN_API_KEY
        val secretKey = BuildConfig.BAIDU_QIANFAN_SECRET_KEY
        Log.d("ApiKeyTest", "BAIDU_QIANFAN_API_KEY: $apiKey")
        Log.d("ApiKeyTest", "BAIDU_QIANFAN_SECRET_KEY: $secretKey")
        Log.d("ApiKeyTest", "API Key 長度: ${apiKey.length}")
        Log.d("ApiKeyTest", "Secret Key 長度: ${secretKey.length}")
        Log.d("ApiKeyTest", "API Key 是否為空: ${apiKey.isEmpty()}")
        Log.d("ApiKeyTest", "Secret Key 是否為空: ${secretKey.isEmpty()}")
    }
    
    fun testApiKeyValidity() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = BaiduQianfanApi.create()
                val request = QianfanRequest(
                    model = "ERNIE-4.0-Turbo-8K",
                    messages = listOf(
                        QianfanMessage("user", "你好")
                    )
                )
                
                Log.d("ApiKeyTest", "開始測試 API Key 有效性...")
                val response = api.chat(request)
                
                if (response.hasError()) {
                    Log.e("ApiKeyTest", "API 調用失敗: ${response.getErrorMessage()}")
                } else {
                    Log.d("ApiKeyTest", "API 調用成功: ${response.getContent()}")
                }
            } catch (e: Exception) {
                Log.e("ApiKeyTest", "API 測試異常: ${e.message}")
            }
        }
    }
}
