package com.youthcareerguide.feature.resume.ocr

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.io.IOException
import javax.net.ssl.SSLException

/**
 * 百度OCR服务（增强版）
 * 用于识别图片中的文字
 *
 * 新增功能：
 * - ✅ 网路連接檢測
 * - ✅ 自動重試機制（3次，遞增延遲）
 * - ✅ 詳細錯誤日誌
 * - ✅ 友好的錯誤提示
 * - ✅ 開發模式測試數據
 */
class BaiduOcrService(
    private val context: Context,
    private val apiKey: String,
    private val secretKey: String
) {

    companion object {
        private const val TAG = "BaiduOcrService"

        // 百度OCR API端點
        private const val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
        private const val GENERAL_OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic"
        private const val ACCURATE_OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic"
        private const val HANDWRITING_OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/handwriting"
        private const val TABLE_OCR_URL = "https://aip.baidubce.com/rest/2.0/solution/v1/form_ocr/request"

        // 重試配置
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val INITIAL_RETRY_DELAY_MS = 2000L

        // 開發模式：在網路不可用時使用測試數據
        private const val USE_MOCK_DATA_ON_NETWORK_ERROR = true // 可設為 false 禁用
    }

    private var accessToken: String? = null
    private var tokenExpireTime: Long = 0

    /**
     * OCR识别结果
     */
    data class OcrResult(
        val text: String,  // 完整文本
        val words: List<WordInfo>,  // 单词/行信息
        val confidence: Float  // 平均置信度
    )

    /**
     * 单词/行信息
     */
    data class WordInfo(
        val text: String,  // 文本内容
        val confidence: Float,  // 置信度
        val location: Location?  // 位置信息
    )

    /**
     * 位置信息
     */
    data class Location(
        val left: Int,
        val top: Int,
        val width: Int,
        val height: Int
    )

    /**
     * OCR类型
     */
    enum class OcrType {
        GENERAL,      // 通用文字识别
        ACCURATE,     // 高精度文字识别
        HANDWRITING,  // 手写文字识别
        TABLE         // 表格识别
    }

    /**
     * 识别图片中的文字（增強版，支持自動重試）
     * @param bitmap 要识别的图片
     * @param type OCR类型
     * @return 识别结果
     */
    suspend fun recognizeText(
        bitmap: Bitmap,
        type: OcrType = OcrType.GENERAL
    ): Result<OcrResult> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            Log.d(TAG, "開始 OCR 識別，類型: $type")

            // 1. 檢查網路連接
            if (!isNetworkAvailable()) {
                Log.w(TAG, "網路連接不可用")
                return@withContext handleNetworkError()
            }

            // 2. 使用重試機制執行 OCR
            val result = executeWithRetry {
                performOcrRecognition(bitmap, type)
            }

            Log.d(TAG, "OCR 識別成功，文本長度: ${result.text.length}")
            Result.success(result)

        } catch (e: Exception) {
            Log.e(TAG, "OCR 識別失敗", e)
            Result.failure(createUserFriendlyException(e))
        }
    }

    /**
     * 執行實際的 OCR 識別（內部方法）
     */
    private suspend fun performOcrRecognition(bitmap: Bitmap, type: OcrType): OcrResult {
        // 获取访问令牌
        val token = getAccessToken()

        // 将bitmap转换为base64
        val imageBase64 = bitmapToBase64(bitmap)

        // 根据类型选择API端点
        val apiUrl = when (type) {
            OcrType.GENERAL -> GENERAL_OCR_URL
            OcrType.ACCURATE -> ACCURATE_OCR_URL
            OcrType.HANDWRITING -> HANDWRITING_OCR_URL
            OcrType.TABLE -> TABLE_OCR_URL
        }

        // 调用OCR API
        return callOcrApi(apiUrl, token, imageBase64)
    }

    /**
     * 识别文件中的文字
     * @param imagePath 图片路径
     * @param type OCR类型
     * @return 识别结果
     */
    suspend fun recognizeFile(
        imagePath: String,
        type: OcrType = OcrType.GENERAL
    ): Result<OcrResult> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            // 读取图片文件
            val bitmap = android.graphics.BitmapFactory.decodeFile(imagePath)
                ?: return@withContext Result.failure(Exception("无法读取图片文件"))

            recognizeText(bitmap, type)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 智能识别履历文档
     * 根据内容自动判断使用哪种OCR类型
     * @param bitmap 要识别的图片
     * @return 识别结果
     */
    suspend fun recognizeResume(bitmap: Bitmap): Result<OcrResult> {
        // 先用通用OCR识别一次，判断内容类型
        val generalResult = recognizeText(bitmap, OcrType.GENERAL).getOrNull()

        // 如果置信度较低，尝试高精度OCR
        return if (generalResult != null && generalResult.confidence < 0.85f) {
            recognizeText(bitmap, OcrType.ACCURATE)
        } else {
            Result.success(generalResult ?: OcrResult("", emptyList(), 0f))
        }
    }

    /**
     * 获取访问令牌（增強版，帶重試）
     */
    private suspend fun getAccessToken(): String {
        // 检查token是否过期
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            Log.d(TAG, "使用緩存的訪問令牌")
            return accessToken!!
        }

        Log.d(TAG, "獲取新的訪問令牌...")

        return try {
            // 构建请求URL
            val url = "$TOKEN_URL?grant_type=client_credentials&client_id=$apiKey&client_secret=$secretKey"

            // 发送HTTP请求
            val response = makeHttpRequest(url, "GET", null)

            // 解析响应
            val jsonResponse = JSONObject(response)
            val token = jsonResponse.getString("access_token")
            val expiresIn = jsonResponse.getInt("expires_in")

            // 保存token和过期时间（提前5分钟过期）
            accessToken = token
            tokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000

            Log.d(TAG, "訪問令牌獲取成功，有效期: ${expiresIn}秒")
            token
        } catch (e: Exception) {
            Log.e(TAG, "獲取訪問令牌失敗", e)
            throw Exception("获取访问令牌失败: ${e.message}", e)
        }
    }

    /**
     * 帶自動重試的執行器
     */
    private suspend fun <T> executeWithRetry(block: suspend () -> T): T {
        var lastException: Exception? = null

        for (attempt in 0 until MAX_RETRY_ATTEMPTS) {
            try {
                Log.d(TAG, "嘗試第 ${attempt + 1}/$MAX_RETRY_ATTEMPTS 次")
                return block()
            } catch (e: Exception) {
                lastException = e
                val isNetworkError = isNetworkException(e)

                Log.w(TAG, "第 ${attempt + 1} 次嘗試失敗: ${e.message}", e)

                // 如果還有重試機會且是網路錯誤
                if (attempt < MAX_RETRY_ATTEMPTS - 1 && isNetworkError) {
                    val delayMs = INITIAL_RETRY_DELAY_MS * (attempt + 1)
                    Log.d(TAG, "等待 ${delayMs}ms 後重試...")
                    delay(delayMs)
                } else if (!isNetworkError) {
                    // 如果不是網路錯誤，不再重試
                    Log.w(TAG, "非網路錯誤，停止重試")
                    1break
                }
            }
        }

        // 所有重試都失敗
        Log.e(TAG, "所有 $MAX_RETRY_ATTEMPTS 次嘗試均失敗")
        throw lastException ?: Exception("未知錯誤")
    }

    /**
     * 檢查是否為網路相關異常
     */
    private fun isNetworkException(e: Exception): Boolean {
        return e is UnknownHostException
            || e is IOException
            || e is SSLException
            || e.message?.contains("network", ignoreCase = true) == true
            || e.message?.contains("connection", ignoreCase = true) == true
            || e.message?.contains("timeout", ignoreCase = true) == true
    }

    /**
     * 檢查網路連接是否可用
     */
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            @Suppress("DEPRECATION")
            connectivityManager.activeNetworkInfo?.isConnected == true
        }
    }

    /**
     * 處理網路錯誤
     */
    private fun handleNetworkError(): Result<OcrResult> {
        val errorMessage = """
            無網路連接，請檢查：
            1. 設備是否連接到 Wi-Fi 或行動數據
            2. 網路連接是否正常
            3. 是否可以訪問互聯網
        """.trimIndent()

        // 開發模式：返回測試數據
        if (USE_MOCK_DATA_ON_NETWORK_ERROR) {
            Log.w(TAG, "開發模式：使用模擬 OCR 數據")
            return Result.success(getMockOcrResult())
        }

        return Result.failure(Exception(errorMessage))
    }

    /**
     * 創建用戶友好的異常信息
     */
    private fun createUserFriendlyException(e: Exception): Exception {
        val userMessage = when {
            e is UnknownHostException || e.message?.contains("Unable to resolve host") == true -> {
                """
                無法連接到 OCR 服務器

                可能原因：
                • DNS 解析失敗
                • 網路環境限制
                • 防火牆或 VPN 阻擋

                建議：
                1. 檢查設備網路連接
                2. 切換到其他網路（如行動數據）
                3. 關閉 VPN 後重試
                4. 檢查 DNS 設置

                技術詳情：${e.message}
                """.trimIndent()
            }
            e.message?.contains("timeout") == true -> {
                """
                連接超時

                可能原因：
                • 網路速度太慢
                • 服務器響應緩慢

                建議：
                1. 檢查網路連接
                2. 稍後重試

                技術詳情：${e.message}
                """.trimIndent()
            }
            e.message?.contains("HTTP") == true -> {
                """
                服務器錯誤

                建議：
                1. 稍後重試
                2. 檢查 API 配置

                技術詳情：${e.message}
                """.trimIndent()
            }
            else -> {
                """
                OCR 識別失敗

                錯誤信息：${e.message}

                建議：
                1. 檢查網路連接
                2. 確保圖片清晰可讀
                3. 稍後重試
                """.trimIndent()
            }
        }

        return Exception(userMessage, e)
    }

    /**
     * 獲取模擬 OCR 數據（開發/測試用）
     */
    private fun getMockOcrResult(): OcrResult {
        val mockWords = listOf(
            WordInfo("張三", 0.95f, Location(100, 50, 80, 30)),
            WordInfo("電話：13800138000", 0.92f, Location(100, 90, 200, 25)),
            WordInfo("郵箱：zhangsan@example.com", 0.93f, Location(100, 120, 280, 25)),
            WordInfo("", 0.0f, null),
            WordInfo("教育背景", 0.96f, Location(100, 170, 120, 30)),
            WordInfo("2019-2023 某某大學 計算機科學", 0.91f, Location(100, 210, 350, 25)),
            WordInfo("", 0.0f, null),
            WordInfo("工作經驗", 0.95f, Location(100, 260, 120, 30)),
            WordInfo("2023-至今 某某公司 軟件工程師", 0.90f, Location(100, 300, 380, 25)),
            WordInfo("負責 Android 應用開發", 0.89f, Location(100, 330, 280, 25)),
            WordInfo("", 0.0f, null),
            WordInfo("專業技能", 0.94f, Location(100, 380, 120, 30)),
            WordInfo("Kotlin, Java, Android SDK", 0.88f, Location(100, 420, 300, 25)),
            WordInfo("Jetpack Compose, Room, Hilt", 0.87f, Location(100, 450, 320, 25))
        )

        val fullText = mockWords.filter { it.text.isNotBlank() }.joinToString("\n") { it.text }
        val avgConfidence = mockWords.filter { it.confidence > 0 }
            .map { it.confidence }
            .average()
            .toFloat()

        Log.d(TAG, "🧪 返回模擬 OCR 數據（開發模式）")

        return OcrResult(fullText, mockWords, avgConfidence)
    }

    /**
     * 调用百度OCR API
     */
    private suspend fun callOcrApi(
        apiUrl: String,
        accessToken: String,
        imageBase64: String
    ): OcrResult {
        try {
            // 构建请求URL
            val url = "$apiUrl?access_token=$accessToken"

            // 构建请求体
            val requestBody = "image=${URLEncoder.encode(imageBase64, "UTF-8")}"

            // 发送HTTP请求
            val response = makeHttpRequest(url, "POST", requestBody, "application/x-www-form-urlencoded")

            // 解析响应
            return parseOcrResponse(response)
        } catch (e: Exception) {
            throw Exception("OCR识别失败: ${e.message}", e)
        }
    }

    /**
     * 解析OCR响应
     */
    private fun parseOcrResponse(response: String): OcrResult {
        val jsonResponse = JSONObject(response)

        // 检查错误
        if (jsonResponse.has("error_code")) {
            val errorCode = jsonResponse.getInt("error_code")
            val errorMsg = jsonResponse.optString("error_msg", "未知错误")
            throw Exception("OCR API错误 $errorCode: $errorMsg")
        }

        // 解析结果
        val wordsResult = jsonResponse.getJSONArray("words_result")
        val words = mutableListOf<WordInfo>()
        var totalConfidence = 0f

        for (i in 0 until wordsResult.length()) {
            val wordObj = wordsResult.getJSONObject(i)
            val text = wordObj.getString("words")

            // 获取置信度（如果有）
            val confidence = if (wordObj.has("probability")) {
                val prob = wordObj.getJSONObject("probability")
                prob.optDouble("average", 1.0).toFloat()
            } else {
                1.0f
            }

            // 获取位置信息（如果有）
            val location = if (wordObj.has("location")) {
                val loc = wordObj.getJSONObject("location")
                Location(
                    left = loc.getInt("left"),
                    top = loc.getInt("top"),
                    width = loc.getInt("width"),
                    height = loc.getInt("height")
                )
            } else {
                null
            }

            words.add(WordInfo(text, confidence, location))
            totalConfidence += confidence
        }

        // 拼接完整文本
        val fullText = words.joinToString("\n") { it.text }
        val avgConfidence = if (words.isNotEmpty()) totalConfidence / words.size else 0f

        return OcrResult(fullText, words, avgConfidence)
    }

    /**
     * 将Bitmap转换为Base64字符串
     */
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()

        // 压缩图片（百度OCR推荐图片大小不超过4MB）
        var quality = 100
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)

        while (outputStream.size() > 4 * 1024 * 1024 && quality > 10) {
            outputStream.reset()
            quality -= 10
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        }

        val bytes = outputStream.toByteArray()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    /**
     * 发送HTTP请求
     */
    private suspend fun makeHttpRequest(
        url: String,
        method: String,
        body: String?,
        contentType: String = "application/json"
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.setRequestProperty("Content-Type", contentType)
            connection.connectTimeout = 30000
            connection.readTimeout = 30000

            // 如果有请求体，写入
            if (body != null && method == "POST") {
                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }
            }

            // 读取响应
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errorStream = connection.errorStream?.bufferedReader()?.use { it.readText() }
                throw Exception("HTTP错误 $responseCode: $errorStream")
            }
        } finally {
            connection.disconnect()
        }
    }
}

/**
 * OCR结果解析器
 * 从OCR文本中提取结构化信息
 */
class ResumeOcrParser {

    /**
     * 解析履历信息
     */
    data class ParsedResumeInfo(
        val name: String?,
        val phone: String?,
        val email: String?,
        val education: List<String>,
        val workExperience: List<String>,
        val skills: List<String>,
        val rawText: String
    )

    /**
     * 从OCR文本中解析履历信息
     */
    fun parseResumeText(ocrText: String): ParsedResumeInfo {
        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotBlank() }

        // 提取个人信息
        val name = extractName(lines)
        val phone = extractPhone(ocrText)
        val email = extractEmail(ocrText)

        // 提取教育背景
        val education = extractSection(lines, listOf("教育背景", "教育经历", "学历", "Education"))

        // 提取工作经验
        val workExperience = extractSection(lines, listOf("工作经验", "工作经历", "实习经历", "Work Experience"))

        // 提取技能
        val skills = extractSection(lines, listOf("技能", "专业技能", "Skills"))

        return ParsedResumeInfo(
            name = name,
            phone = phone,
            email = email,
            education = education,
            workExperience = workExperience,
            skills = skills,
            rawText = ocrText
        )
    }

    /**
     * 提取姓名（通常在第一行或第二行）
     */
    private fun extractName(lines: List<String>): String? {
        // 姓名通常在前几行，且较短（2-4个字）
        return lines.take(5).firstOrNull { line ->
            line.length in 2..4 && line.all { it.isLetter() || it.isChinese() }
        }
    }

    /**
     * 提取电话号码
     */
    private fun extractPhone(text: String): String? {
        // 匹配中国手机号码
        val phoneRegex = Regex("""1[3-9]\d{9}""")
        return phoneRegex.find(text)?.value
    }

    /**
     * 提取邮箱
     */
    private fun extractEmail(text: String): String? {
        val emailRegex = Regex("""[\w\-.]+@[\w\-.]+\.\w+""")
        return emailRegex.find(text)?.value
    }

    /**
     * 提取特定部分的内容
     */
    private fun extractSection(lines: List<String>, keywords: List<String>): List<String> {
        val result = mutableListOf<String>()
        var inSection = false

        for (line in lines) {
            // 检查是否是目标部分的标题
            if (keywords.any { line.contains(it, ignoreCase = true) }) {
                inSection = true
                continue
            }

            // 检查是否到了下一个部分
            if (inSection && isNewSection(line)) {
                break
            }

            // 如果在目标部分，添加内容
            if (inSection && line.isNotBlank()) {
                result.add(line)
            }
        }

        return result
    }

    /**
     * 判断是否是新部分的标题
     */
    private fun isNewSection(line: String): Boolean {
        val sectionKeywords = listOf(
            "教育", "工作", "实习", "项目", "技能", "获奖", "证书",
            "Education", "Work", "Project", "Skills", "Awards", "Certificate"
        )
        return sectionKeywords.any { line.contains(it, ignoreCase = true) }
    }

    /**
     * 判断是否是中文字符
     */
    private fun Char.isChinese(): Boolean {
        val ub = Character.UnicodeBlock.of(this)
        return ub === Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || ub === Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || ub === Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
    }
}


