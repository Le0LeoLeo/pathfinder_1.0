package com.youthcareerguide.app.service

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.youthcareerguide.app.BuildConfig
import com.youthcareerguide.app.data.model.OcrResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 百度OCR文字識別服務
 * 
 * 🔥 修復：從 BuildConfig 讀取 API Key，確保配置統一管理
 */
class BaiduOcrService {
    
    companion object {
        private const val TAG = "BaiduOcrService"
        
        // 🔥 修復：從 BuildConfig 讀取 API Key
        private val API_KEY: String
            get() = if (BuildConfig.BAIDU_OCR_API_KEY.isNotBlank()) {
                BuildConfig.BAIDU_OCR_API_KEY
            } else {
                Log.w(TAG, "⚠️ BuildConfig.BAIDU_OCR_API_KEY 為空，請檢查 local.properties 配置")
                ""
            }
        
        private val SECRET_KEY: String
            get() = if (BuildConfig.BAIDU_OCR_SECRET_KEY.isNotBlank()) {
                BuildConfig.BAIDU_OCR_SECRET_KEY
            } else {
                Log.w(TAG, "⚠️ BuildConfig.BAIDU_OCR_SECRET_KEY 為空，請檢查 local.properties 配置")
                ""
            }
        
        private const val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
        private const val OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic"
    }
    
    private var accessToken: String? = null
    private var tokenExpireTime: Long = 0
    
    /**
     * 獲取Access Token
     * 
     * 🔥 修復：增強錯誤日誌，幫助診斷 API Key 配置問題
     */
    private suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        try {
            // 檢查 API Key 是否已配置
            if (API_KEY.isBlank() || SECRET_KEY.isBlank()) {
                Log.e(TAG, "❌ OCR API Key 未配置！請在 local.properties 中設置 BAIDU_OCR_API_KEY 和 BAIDU_OCR_SECRET_KEY")
                return@withContext null
            }
            
            // 檢查token是否過期
            if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
                Log.d(TAG, "✅ 使用緩存的 Access Token")
                return@withContext accessToken
            }
            
            Log.d(TAG, "🔄 正在獲取新的 Access Token...")
            val url = URL("$TOKEN_URL?grant_type=client_credentials&client_id=$API_KEY&client_secret=$SECRET_KEY")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                val jsonObject = JSONObject(response)
                
                // 檢查是否有錯誤
                if (jsonObject.has("error")) {
                    val error = jsonObject.getString("error")
                    val errorDescription = jsonObject.optString("error_description", "未知錯誤")
                    Log.e(TAG, "❌ 獲取 Access Token 失敗: $error - $errorDescription")
                    return@withContext null
                }
                
                accessToken = jsonObject.getString("access_token")
                val expiresIn = jsonObject.getInt("expires_in")
                tokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000 // 提前5分鐘過期
                
                Log.d(TAG, "✅ Access Token 獲取成功，有效期: ${expiresIn}秒")
                return@withContext accessToken
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.readText() ?: "未知錯誤"
                Log.e(TAG, "❌ 獲取 Access Token 失敗，HTTP $responseCode: $errorResponse")
                return@withContext null
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取 Access Token 異常", e)
            return@withContext null
        }
    }
    
    /**
     * 將文件轉換為Base64編碼
     */
    private suspend fun fileToBase64(file: File): String? = withContext(Dispatchers.IO) {
        try {
            val fileInputStream = FileInputStream(file)
            val bytes = fileInputStream.readBytes()
            fileInputStream.close()
            return@withContext Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e(TAG, "Error converting file to base64", e)
            return@withContext null
        }
    }
    
    /**
     * 將Uri轉換為Base64編碼
     */
    private suspend fun uriToBase64(uri: Uri, context: Context): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            return@withContext if (bytes != null) {
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error converting Uri to base64", e)
            return@withContext null
        }
    }
    
    /**
     * 將Bitmap轉換為Base64編碼
     */
    private suspend fun bitmapToBase64(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
            val bytes = byteArrayOutputStream.toByteArray()
            byteArrayOutputStream.close()
            return@withContext Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e(TAG, "Error converting Bitmap to base64", e)
            return@withContext null
        }
    }
    
    /**
     * 執行OCR文字識別 (支援Uri)
     */
    suspend fun recognizeText(uri: Uri, context: Context): OcrResult = withContext(Dispatchers.IO) {
        try {
            // 獲取access token
            val token = getAccessToken()
            if (token == null) {
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "無法獲取訪問令牌"
                )
            }
            
            // 將Uri轉換為base64
            val base64Image = uriToBase64(uri, context)
            if (base64Image == null) {
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "文件轉換失敗"
                )
            }
            
            // 構建請求參數
            val params = StringBuilder()
            params.append("image=").append(URLEncoder.encode(base64Image, "UTF-8"))
            params.append("&language_type=CHN_ENG")
            params.append("&detect_direction=true")
            params.append("&probability=true")
            
            // 發送OCR請求
            val url = URL("$OCR_URL?access_token=$token")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            // 寫入請求數據
            connection.outputStream.use { outputStream ->
                outputStream.write(params.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                return@withContext parseOcrResponse(response)
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.readText() ?: "未知錯誤"
                Log.e(TAG, "OCR request failed, response code: $responseCode, error: $errorResponse")
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "OCR識別失敗: $errorResponse"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during OCR recognition", e)
            return@withContext OcrResult(
                success = false,
                extractedText = "",
                error = "OCR識別異常: ${e.message}"
            )
        }
    }
    
    /**
     * 執行OCR文字識別 (支援Bitmap)
     */
    suspend fun recognizeTextFromBitmap(bitmap: Bitmap): OcrResult = withContext(Dispatchers.IO) {
        try {
            // 獲取access token
            val token = getAccessToken()
            if (token == null) {
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "無法獲取訪問令牌"
                )
            }
            
            // 將Bitmap轉換為base64
            val base64Image = bitmapToBase64(bitmap)
            if (base64Image == null) {
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "圖片轉換失敗"
                )
            }
            
            // 構建請求參數
            val params = StringBuilder()
            params.append("image=").append(URLEncoder.encode(base64Image, "UTF-8"))
            params.append("&language_type=CHN_ENG")
            params.append("&detect_direction=true")
            params.append("&probability=true")
            
            // 發送OCR請求
            val url = URL("$OCR_URL?access_token=$token")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            // 寫入請求數據
            connection.outputStream.use { outputStream ->
                outputStream.write(params.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                return@withContext parseOcrResponse(response)
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.readText() ?: "未知錯誤"
                Log.e(TAG, "OCR request failed, response code: $responseCode, error: $errorResponse")
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "OCR識別失敗: $errorResponse"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during OCR recognition", e)
            return@withContext OcrResult(
                success = false,
                extractedText = "",
                error = "OCR識別異常: ${e.message}"
            )
        }
    }
    
    /**
     * 執行OCR文字識別 (支援File)
     */
    suspend fun recognizeText(file: File): OcrResult = withContext(Dispatchers.IO) {
        try {
            // 獲取access token
            val token = getAccessToken()
            if (token == null) {
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "無法獲取訪問令牌"
                )
            }
            
            // 將文件轉換為base64
            val base64Image = fileToBase64(file)
            if (base64Image == null) {
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "文件轉換失敗"
                )
            }
            
            // 構建請求參數
            val params = StringBuilder()
            params.append("image=").append(URLEncoder.encode(base64Image, "UTF-8"))
            params.append("&language_type=CHN_ENG")
            params.append("&detect_direction=true")
            params.append("&probability=true")
            
            // 發送OCR請求
            val url = URL("$OCR_URL?access_token=$token")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            // 寫入請求數據
            connection.outputStream.use { outputStream ->
                outputStream.write(params.toString().toByteArray())
            }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().readText()
                return@withContext parseOcrResponse(response)
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.readText() ?: "未知錯誤"
                Log.e(TAG, "OCR request failed, response code: $responseCode, error: $errorResponse")
                return@withContext OcrResult(
                    success = false,
                    extractedText = "",
                    error = "OCR識別失敗: $errorResponse"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during OCR recognition", e)
            return@withContext OcrResult(
                success = false,
                extractedText = "",
                error = "OCR識別異常: ${e.message}"
            )
        }
    }
    
    /**
     * 解析OCR響應
     */
    private fun parseOcrResponse(response: String): OcrResult {
        try {
            val jsonObject = JSONObject(response)
            
            // 檢查是否有錯誤
            if (jsonObject.has("error_code")) {
                val errorCode = jsonObject.getInt("error_code")
                val errorMsg = jsonObject.getString("error_msg")
                return OcrResult(
                    success = false,
                    extractedText = "",
                    error = "OCR錯誤 ($errorCode): $errorMsg"
                )
            }
            
            // 提取識別結果
            val wordsResultArray = jsonObject.getJSONArray("words_result")
            val extractedText = StringBuilder()
            var totalConfidence = 0.0f
            var lineCount = 0
            
            for (i in 0 until wordsResultArray.length()) {
                val wordResult = wordsResultArray.getJSONObject(i)
                val words = wordResult.getString("words")
                extractedText.append(words).append("\n")
                
                // 計算平均置信度
                if (wordResult.has("probability")) {
                    val probability = wordResult.getJSONObject("probability")
                    totalConfidence += probability.getDouble("average").toFloat()
                    lineCount++
                }
            }
            
            val averageConfidence = if (lineCount > 0) totalConfidence / lineCount else 0.0f
            
            return OcrResult(
                success = true,
                extractedText = extractedText.toString().trim(),
                confidence = averageConfidence
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing OCR response", e)
            return OcrResult(
                success = false,
                extractedText = "",
                error = "解析OCR結果失敗: ${e.message}"
            )
        }
    }
}
