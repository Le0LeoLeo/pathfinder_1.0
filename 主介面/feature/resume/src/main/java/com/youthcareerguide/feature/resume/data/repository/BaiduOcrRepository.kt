package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.youthcareerguide.feature.resume.data.api.baidu.BaiduOcrApiService
import com.youthcareerguide.feature.resume.data.api.baidu.BaiduOcrRequest
import com.youthcareerguide.feature.resume.data.api.baidu.BaiduOcrResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * 百度 OCR 服務倉庫
 */
class BaiduOcrRepository(private val context: Context) {
    
    private val apiService: BaiduOcrApiService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
        
        Retrofit.Builder()
            .baseUrl("https://aip.baidubce.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BaiduOcrApiService::class.java)
    }
    
    private var accessToken: String? = null
    private var tokenExpireTime: Long = 0
    
    /**
     * 獲取訪問令牌
     */
    private suspend fun getAccessToken(): String {
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken!!
        }
        
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAccessToken(
                    clientId = "bce-v3/ALTAK-ujQFLeNrekvVqtoSjmoTC/339cc1ef4a0ee8ad295c3b2e31d66712aee57980", // 實際的百度 API Key
                    clientSecret = "c249677ed66c4276b29e798ba0cd45b4" // 實際的百度 Secret Key
                )
                
                if (response.isSuccessful) {
                    val tokenResponse = response.body()
                    if (tokenResponse != null && tokenResponse.error == null) {
                        accessToken = tokenResponse.accessToken
                        tokenExpireTime = System.currentTimeMillis() + (tokenResponse.expiresIn * 1000L)
                        tokenResponse.accessToken
                    } else {
                        throw Exception("獲取訪問令牌失敗: ${tokenResponse?.errorDescription}")
                    }
                } else {
                    throw Exception("獲取訪問令牌失敗: HTTP ${response.code()}")
                }
            } catch (e: Exception) {
                throw Exception("獲取訪問令牌失敗: ${e.message}")
            }
        }
    }
    
    /**
     * 從文件提取文字
     */
    suspend fun extractTextFromFile(uri: android.net.Uri): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val accessToken = getAccessToken()
                
                // 這裡需要根據實際情況處理不同類型的文件
                // 簡化版本，假設是圖片文件
                val imageBase64 = encodeImageToBase64(uri)
                
                val response = apiService.recognizeTextAccurate(
                    accessToken = accessToken,
                    image = imageBase64,
                    languageType = "CHN_ENG",
                    detectDirection = true,
                    paragraph = false,
                    probability = false,
                    multidirectionalRecognize = false
                )
                
                if (response.isSuccessful) {
                    val ocrResponse = response.body()
                    if (ocrResponse != null) {
                        val extractedText = ocrResponse.wordsResult.joinToString("\n") { it.words }
                        Result.success(extractedText)
                    } else {
                        Result.failure(Exception("OCR 響應為空"))
                    }
                } else {
                    Result.failure(Exception("OCR 請求失敗: HTTP ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 將圖片編碼為 Base64
     */
    private fun encodeImageToBase64(uri: android.net.Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val bytes = inputStream.readBytes()
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } ?: throw IOException("無法打開圖片文件")
        } catch (e: Exception) {
            throw Exception("圖片編碼失敗: ${e.message}")
        }
    }
}
