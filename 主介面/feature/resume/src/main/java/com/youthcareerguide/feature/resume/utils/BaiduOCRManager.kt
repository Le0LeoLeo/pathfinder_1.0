package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Base64
import android.util.Log
import com.youthcareerguide.feature.resume.data.api.baidu.BaiduAccessTokenResponse
import com.youthcareerguide.feature.resume.data.api.baidu.BaiduOcrApiService
import com.youthcareerguide.feature.resume.data.api.baidu.BaiduOcrResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * 百度 OCR 管理器
 * 封裝百度 OCR SDK 的調用，支援圖片和 PDF 文字識別
 */
class BaiduOCRManager(private val context: Context) {
    
    companion object {
        private const val TAG = "BaiduOCRManager"
        private const val BASE_URL = "https://aip.baidubce.com/"
        
        // 從現有的百度 OCR 服務配置讀取
        private const val API_KEY = "MzakylxwMs22DzBMokLqZvAN"
        private const val SECRET_KEY = "FvFP2IZMErVOMyXqgQEXKDUdA9RFbG75"
        
        private const val MAX_IMAGE_SIZE = 4 * 1024 * 1024 // 4MB
        private const val MAX_IMAGE_DIMENSION = 4096 // 最大寬高
        private const val COMPRESS_QUALITY = 85
        
        // Token 過期時間（30天 - 1小時）
        private const val TOKEN_EXPIRY_BUFFER = 29 * 24 * 60 * 60 * 1000L
    }
    
    private var accessToken: String? = null
    private var tokenExpiry: Long = 0
    
    private val apiService: BaiduOcrApiService by lazy {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request()
                Log.d(TAG, "OCR Request: ${request.url}")
                chain.proceed(request)
            }
            .build()
        
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BaiduOcrApiService::class.java)
    }
    
    /**
     * OCR 識別結果
     */
    data class OCRResult(
        val fullText: String,
        val confidence: Double,
        val language: String,
        val orientation: Int,
        val wordsCount: Int,
        val linesCount: Int,
        val rawResponse: BaiduOcrResponse? = null
    )
    
    /**
     * 獲取訪問令牌
     */
    private suspend fun getAccessToken(): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 檢查是否有有效的 token
            if (accessToken != null && System.currentTimeMillis() < tokenExpiry) {
                return@withContext Result.success(accessToken!!)
            }
            
            val response = apiService.getAccessToken(
                clientId = API_KEY,
                clientSecret = SECRET_KEY
            )
            
            if (response.isSuccessful) {
                val tokenResponse = response.body()
                if (tokenResponse?.error != null) {
                    return@withContext Result.failure(
                        OCRException("Token error: ${tokenResponse.errorDescription}")
                    )
                }
                
                accessToken = tokenResponse?.accessToken
                tokenExpiry = System.currentTimeMillis() + TOKEN_EXPIRY_BUFFER
                
                Result.success(accessToken!!)
            } else {
                Result.failure(
                    OCRException("Failed to get access token: ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(OCRException("Network error: ${e.message}", e))
        }
    }
    
    /**
     * 識別圖片文件
     * @param imageFile 圖片文件
     * @param languageType 語言類型：CHN_ENG, ENG, CHN, etc.
     * @return OCRResult
     */
    suspend fun recognizeImage(
        imageFile: File,
        languageType: String = "CHN_ENG"
    ): Result<OCRResult> = withContext(Dispatchers.IO) {
        try {
            if (!imageFile.exists()) {
                return@withContext Result.failure(
                    OCRException("Image file does not exist")
                )
            }
            
            // 獲取訪問令牌
            val token = getAccessToken().getOrElse {
                return@withContext Result.failure(it)
            }
            
            // 預處理圖片（旋轉、壓縮）
            val processedImage = preprocessImage(imageFile)
            val base64Image = encodeImageToBase64(processedImage)
            
            // 調用 OCR API
            val response = apiService.recognizeTextAccurate(
                accessToken = token,
                image = base64Image,
                languageType = languageType,
                detectDirection = true,
                probability = true
            )
            
            if (response.isSuccessful) {
                val ocrResponse = response.body()
                if (ocrResponse != null) {
                    val result = parseOCRResponse(ocrResponse)
                    Result.success(result)
                } else {
                    Result.failure(OCRException("Empty OCR response"))
                }
            } else {
                Result.failure(
                    OCRException("OCR API error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(OCRException("OCR recognition failed: ${e.message}", e))
        }
    }
    
    /**
     * 識別 PDF 文件
     * @param pdfFile PDF 文件
     * @param languageType 語言類型
     * @return OCRResult
     */
    suspend fun recognizePDF(
        pdfFile: File,
        languageType: String = "CHN_ENG"
    ): Result<OCRResult> = withContext(Dispatchers.IO) {
        try {
            if (!pdfFile.exists()) {
                return@withContext Result.failure(
                    OCRException("PDF file does not exist")
                )
            }
            
            // 獲取訪問令牌
            val token = getAccessToken().getOrElse {
                return@withContext Result.failure(it)
            }
            
            // 將 PDF 轉為 Base64
            val base64Pdf = encodePDFToBase64(pdfFile)
            
            // 調用 OCR API
            val response = apiService.recognizeTextAccurate(
                accessToken = token,
                pdfFile = base64Pdf,
                languageType = languageType,
                detectDirection = true,
                probability = true
            )
            
            if (response.isSuccessful) {
                val ocrResponse = response.body()
                if (ocrResponse != null) {
                    val result = parseOCRResponse(ocrResponse)
                    Result.success(result)
                } else {
                    Result.failure(OCRException("Empty OCR response"))
                }
            } else {
                Result.failure(
                    OCRException("OCR API error: ${response.code()} - ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(OCRException("PDF OCR failed: ${e.message}", e))
        }
    }
    
    /**
     * 預處理圖片
     * - 自動旋轉（根據 EXIF）
     * - 縮放（如果尺寸過大）
     * - 壓縮（如果文件過大）
     */
    private fun preprocessImage(imageFile: File): Bitmap {
        var bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
        
        // 處理圖片旋轉
        val exif = ExifInterface(imageFile.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        
        bitmap = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(bitmap, 270f)
            else -> bitmap
        }
        
        // 縮放圖片（如果尺寸過大）
        if (bitmap.width > MAX_IMAGE_DIMENSION || bitmap.height > MAX_IMAGE_DIMENSION) {
            val scale = Math.min(
                MAX_IMAGE_DIMENSION.toFloat() / bitmap.width,
                MAX_IMAGE_DIMENSION.toFloat() / bitmap.height
            )
            val scaledWidth = (bitmap.width * scale).toInt()
            val scaledHeight = (bitmap.height * scale).toInt()
            bitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
        }
        
        return bitmap
    }
    
    /**
     * 旋轉 Bitmap
     */
    private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degrees)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
    
    /**
     * 將圖片編碼為 Base64
     */
    private fun encodeImageToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        var quality = COMPRESS_QUALITY
        
        // 壓縮圖片直到小於 4MB
        do {
            outputStream.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            quality -= 5
        } while (outputStream.size() > MAX_IMAGE_SIZE && quality > 10)
        
        val bytes = outputStream.toByteArray()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
    
    /**
     * 將 PDF 編碼為 Base64
     */
    private fun encodePDFToBase64(pdfFile: File): String {
        val bytes = pdfFile.readBytes()
        if (bytes.size > MAX_IMAGE_SIZE) {
            throw OCRException("PDF file too large (max 4MB)")
        }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
    
    /**
     * 解析 OCR 響應
     */
    private fun parseOCRResponse(response: BaiduOcrResponse): OCRResult {
        val textLines = response.wordsResult.map { it.words }
        val fullText = textLines.joinToString("\n")
        
        // 計算平均信心度
        val confidences = response.wordsResult.mapNotNull { it.probability?.average }
        val avgConfidence = if (confidences.isNotEmpty()) {
            confidences.average()
        } else {
            0.0
        }
        
        // 語言類型映射
        val languageMap = mapOf(
            0 to "未知",
            1 to "中文",
            2 to "英文",
            3 to "中英混合"
        )
        val language = languageMap[response.language] ?: "未知"
        
        return OCRResult(
            fullText = fullText,
            confidence = avgConfidence,
            language = language,
            orientation = response.direction ?: 0,
            wordsCount = response.wordsResultNum,
            linesCount = response.wordsResult.size,
            rawResponse = response
        )
    }
    
    /**
     * 批量識別圖片
     */
    suspend fun recognizeImages(
        imageFiles: List<File>,
        languageType: String = "CHN_ENG",
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<Result<OCRResult>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result<OCRResult>>()
        
        imageFiles.forEachIndexed { index, file ->
            val result = recognizeImage(file, languageType)
            results.add(result)
            onProgress?.invoke(index + 1, imageFiles.size)
        }
        
        results
    }
    
    /**
     * 檢查是否支持的文件類型
     */
    fun isSupportedFileType(file: File): Boolean {
        val extension = file.extension.lowercase()
        return extension in listOf("jpg", "jpeg", "png", "bmp", "pdf")
    }
    
    /**
     * 檢查文件大小是否合理
     */
    fun isFileSizeReasonable(file: File): Boolean {
        return file.length() <= MAX_IMAGE_SIZE
    }
}

/**
 * OCR 異常類
 */
class OCRException(message: String, cause: Throwable? = null) : Exception(message, cause)

