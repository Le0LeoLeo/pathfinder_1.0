package com.youthcareerguide.app.ui.resume.utils

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder

/**
 * 百度OCR API服務
 * 用於文字識別功能
 */
class BaiduOcrService {

    companion object {
        private const val API_KEY = "MzakylxwMs22DzBMokLqZvAN"
        private const val SECRET_KEY = "FvFP2IZMErVOMyXqgQEXKDUdA9RFbG75"
        private const val ACCESS_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
        private const val OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic"
    }

    private val client = OkHttpClient()
    private var accessToken: String? = null

    /**
     * 獲取Access Token
     */
    private suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        try {
            val requestBody = FormBody.Builder()
                .add("grant_type", "client_credentials")
                .add("client_id", API_KEY)
                .add("client_secret", SECRET_KEY)
                .build()

            val request = Request.Builder()
                .url(ACCESS_TOKEN_URL)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                accessToken = json.optString("access_token")
                accessToken
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 執行OCR文字識別
     */
    suspend fun recognizeText(imageBase64: String): OcrResult = withContext(Dispatchers.IO) {
        try {
            // 確保有有效的access token
            if (accessToken == null) {
                getAccessToken()
            }

            if (accessToken == null) {
                return@withContext OcrResult.Error("無法獲取Access Token")
            }

            // 準備請求參數
            val requestBody = FormBody.Builder()
                .add("image", imageBase64)
                .add("language_type", "CHN_ENG")
                .add("detect_direction", "true")
                .add("paragraph", "true")
                .build()

            val request = Request.Builder()
                .url("$OCR_URL?access_token=$accessToken")
                .post(requestBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                
                if (json.has("words_result")) {
                    val wordsResult = json.getJSONArray("words_result")
                    val words = mutableListOf<String>()
                    
                    for (i in 0 until wordsResult.length()) {
                        val word = wordsResult.getJSONObject(i)
                        words.add(word.getString("words"))
                    }
                    
                    OcrResult.Success(words.joinToString("\n"))
                } else {
                    OcrResult.Error("OCR識別失敗: ${json.optString("error_msg", "未知錯誤")}")
                }
            } else {
                OcrResult.Error("OCR請求失敗: ${response.code}")
            }
        } catch (e: Exception) {
            OcrResult.Error("OCR識別異常: ${e.message}")
        }
    }

    /**
     * 從Bitmap識別文字 - AddDataActivity需要的方法
     */
    suspend fun recognizeTextFromBitmap(bitmap: android.graphics.Bitmap): OcrResultData {
        return try {
            // 將Bitmap轉換為ByteArray
            val stream = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
            val imageBytes = stream.toByteArray()
            
            // 轉換為Base64
            val imageBase64 = imageToBase64(imageBytes)
            
            // 調用OCR識別
            val result = recognizeText(imageBase64)
            
            when (result) {
                is OcrResult.Success -> OcrResultData(
                    success = true,
                    extractedText = result.text,
                    error = null
                )
                is OcrResult.Error -> OcrResultData(
                    success = false,
                    extractedText = "",
                    error = result.message
                )
            }
        } catch (e: Exception) {
            OcrResultData(
                success = false,
                extractedText = "",
                error = "處理圖片失敗: ${e.message}"
            )
        }
    }

    /**
     * 將圖片文件轉換為Base64
     */
    fun imageToBase64(imageBytes: ByteArray): String {
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP)
    }

    /**
     * OCR結果數據類 - 用於AddDataActivity
     */
    data class OcrResultData(
        val success: Boolean,
        val extractedText: String,
        val error: String?
    )

    /**
     * OCR結果
     */
    sealed class OcrResult {
        data class Success(val text: String) : OcrResult()
        data class Error(val message: String) : OcrResult()
    }
}
