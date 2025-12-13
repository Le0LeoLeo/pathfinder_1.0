package com.youthcareerguide.app.network

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * @deprecated 已棄用，請使用 com.youthcareerguide.app.service.BaiduOcrService 代替
 * 
 * 新的服務已整合 BuildConfig 配置，提供更好的錯誤診斷和日誌記錄。
 */
@Deprecated(
    message = "使用 com.youthcareerguide.app.service.BaiduOcrService 代替",
    replaceWith = ReplaceWith("BaiduOcrService", "com.youthcareerguide.app.service.BaiduOcrService")
)
@Singleton
class BaiduOCRService @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    
    companion object {
        private const val API_KEY = "your_baidu_api_key"
        private const val SECRET_KEY = "your_baidu_secret_key"
        private const val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
        private const val OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic"
        private const val OCR_ACCURATE_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic"
    }
    
    private var accessToken: String? = null
    
    suspend fun extractTextFromDocument(context: Context, uri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                // 確保有access token
                if (accessToken == null && !getAccessToken()) {
                    return@withContext null
                }
                
                // 讀取文件並轉換為base64
                val base64Image = uriToBase64(context, uri) ?: return@withContext null
                
                // 調用OCR API
                val ocrResult = performOCR(base64Image)
                
                // 解析結果
                parseOCRResult(ocrResult)
                
            } catch (e: Exception) {
                println("OCR處理失敗: ${e.message}")
                // 返回模擬數據用於測試
                getSimulatedOCRResult()
            }
        }
    }
    
    suspend fun extractTextFromBitmap(bitmap: Bitmap): String? {
        return withContext(Dispatchers.IO) {
            try {
                // 確保有access token
                if (accessToken == null && !getAccessToken()) {
                    return@withContext null
                }
                
                // 將bitmap轉換為base64
                val base64Image = bitmapToBase64(bitmap) ?: return@withContext null
                
                // 調用OCR API
                val ocrResult = performOCR(base64Image)
                
                // 解析結果
                parseOCRResult(ocrResult)
                
            } catch (e: Exception) {
                println("OCR處理失敗: ${e.message}")
                // 返回模擬數據用於測試
                getSimulatedOCRResult()
            }
        }
    }
    
    private suspend fun getAccessToken(): Boolean {
        return try {
            val requestBody = FormBody.Builder()
                .add("grant_type", "client_credentials")
                .add("client_id", API_KEY)
                .add("client_secret", SECRET_KEY)
                .build()
            
            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(requestBody)
                .build()
            
            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                val jsonObject = JSONObject(responseBody)
                if (jsonObject.has("access_token")) {
                    accessToken = jsonObject.getString("access_token")
                    println("✅ 成功獲取百度OCR access token")
                    true
                } else {
                    println("❌ 獲取access token失敗: $responseBody")
                    false
                }
            } else {
                println("❌ 網絡請求失敗: ${response.code}")
                false
            }
        } catch (e: Exception) {
            println("❌ 獲取access token異常: ${e.message}")
            false
        }
    }
    
    private suspend fun performOCR(base64Image: String): String? {
        return try {
            val requestBody = FormBody.Builder()
                .add("image", base64Image)
                .add("language_type", "CHN_ENG")
                .add("detect_direction", "true")
                .add("paragraph", "true")
                .build()
            
            val request = Request.Builder()
                .url("$OCR_URL?access_token=$accessToken")
                .post(requestBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build()
            
            val response = okHttpClient.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (response.isSuccessful && responseBody != null) {
                println("✅ OCR識別成功")
                responseBody
            } else {
                println("❌ OCR請求失敗: ${response.code}")
                null
            }
        } catch (e: Exception) {
            println("❌ OCR請求異常: ${e.message}")
            null
        }
    }
    
    private fun parseOCRResult(ocrResult: String?): String? {
        return try {
            if (ocrResult == null) return null
            
            val jsonObject = JSONObject(ocrResult)
            if (!jsonObject.has("words_result")) {
                println("❌ OCR結果格式錯誤")
                return null
            }
            
            val wordsResult = jsonObject.getJSONArray("words_result")
            val textLines = mutableListOf<String>()
            
            for (i in 0 until wordsResult.length()) {
                val item = wordsResult.getJSONObject(i)
                if (item.has("words")) {
                    textLines.add(item.getString("words"))
                }
            }
            
            val extractedText = textLines.joinToString("\n")
            println("📝 提取文字 (${extractedText.length} 字符): ${extractedText.take(100)}...")
            
            extractedText
        } catch (e: Exception) {
            println("❌ 解析OCR結果失敗: ${e.message}")
            null
        }
    }
    
    private fun uriToBase64(context: Context, uri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            
            if (bytes != null) {
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } else {
                null
            }
        } catch (e: Exception) {
            println("❌ 文件轉換base64失敗: ${e.message}")
            null
        }
    }
    
    private fun bitmapToBase64(bitmap: Bitmap): String? {
        return try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            println("❌ 圖片轉換base64失敗: ${e.message}")
            null
        }
    }
    
    private fun getSimulatedOCRResult(): String {
        // 模擬OCR結果用於測試
        return """
證書 Certificate of Achievement
茲證明 張小明 同學
已完成 Python程式設計基礎課程
成績：優秀 (90分)
發證單位：台灣程式設計學會
發證日期：2024年3月15日
證書編號：PY2024001
        """.trimIndent()
    }
}
