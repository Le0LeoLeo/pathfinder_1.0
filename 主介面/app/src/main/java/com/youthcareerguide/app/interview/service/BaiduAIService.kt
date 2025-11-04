package com.youthcareerguide.app.interview.service

import android.content.Context
import com.youthcareerguide.app.interview.data.EmotionType
import com.youthcareerguide.app.interview.data.AIResponse
import com.youthcareerguide.core.data.model.User
import org.json.JSONObject
import org.json.JSONArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import android.content.res.Resources

/**
 * 百度AI服務類
 * 整合語音識別、情緒檢測和自然語言處理
 */
class BaiduAIService private constructor(private val context: Context) {
    
    private var appId: String = ""
    private var apiKey: String = ""
    private var secretKey: String = ""
    private var accessToken: String = ""
    
    // 千帆API密钥 - 根据成功案例配置
    private var qianfanApiKey: String = ""
    private var qianfanSecretKey: String = ""
    
    // 百度API端點
    private val SPEECH_TO_TEXT_URL = "https://vop.baidu.com/server_api"
    private val TTS_URL = "https://tsn.baidu.com/text2audio"
    private val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
    
    // 百度千帆API端点 - 根据成功案例配置
    private val QIANFAN_BASE_URL = "https://qianfan.baidubce.com/"
    private val QIANFAN_CHAT_URL = "${QIANFAN_BASE_URL}v2/chat/completions"
    
    
    // DeepSeek API 配置
    private var deepSeekApiKey: String = ""
    private val DEEPSEEK_BASE_URL = "https://api.deepseek.com/v1"
    private val DEEPSEEK_CHAT_URL = "$DEEPSEEK_BASE_URL/chat/completions"
    
    init {
        android.util.Log.d("BaiduAIService", "百度AI服務初始化")
        // 从资源文件加载 DeepSeek API 密钥
        loadApiKeysFromResources()
    }
    
    companion object {
        @Volatile
        private var INSTANCE: BaiduAIService? = null
        
        fun getInstance(context: Context): BaiduAIService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BaiduAIService(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * 从资源文件加载API密钥
     */
    private fun loadApiKeysFromResources() {
        try {
            val resources = context.resources
            val packageName = context.packageName
            
            // 加载百度 API 密钥
            appId = resources.getString(resources.getIdentifier("baidu_app_id", "string", packageName))
            apiKey = resources.getString(resources.getIdentifier("baidu_api_key", "string", packageName))
            secretKey = resources.getString(resources.getIdentifier("baidu_secret_key", "string", packageName))
            
            // 加载千帆 API 密钥 - 根据成功案例配置
            qianfanApiKey = resources.getString(resources.getIdentifier("qianfan_api_key", "string", packageName))
            qianfanSecretKey = resources.getString(resources.getIdentifier("qianfan_secret_key", "string", packageName))
            
            // 加载 DeepSeek API 密钥
            deepSeekApiKey = resources.getString(resources.getIdentifier("deepseek_api_key", "string", packageName))
            
            android.util.Log.d("BaiduAIService", "成功从资源文件加载API密钥")
            android.util.Log.d("BaiduAIService", "百度 App ID: $appId")
            android.util.Log.d("BaiduAIService", "百度 API Key已加载: ${apiKey.take(10)}...")
            android.util.Log.d("BaiduAIService", "千帆 API Key已加载: ${qianfanApiKey.take(10)}...")
            android.util.Log.d("BaiduAIService", "DeepSeek API密钥已加载: ${deepSeekApiKey.take(10)}...")
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "从资源文件加载API密钥失败: ${e.message}")
        }
    }
    
    /**
     * 設置API密鑰
     */
    suspend fun setApiKeys(appId: String, apiKey: String, secretKey: String) = withContext(Dispatchers.IO) {
        this@BaiduAIService.appId = appId
        this@BaiduAIService.apiKey = apiKey
        this@BaiduAIService.secretKey = secretKey
        
        android.util.Log.d("BaiduAIService", "設置API密鑰: appId=$appId, apiKey=$apiKey")
        
        // 獲取訪問令牌
        getAccessToken()
    }
    
    /**
     * 語音識別
     */
    suspend fun speechToText(audioData: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BaiduAIService", "開始語音識別，音頻數據大小: ${audioData.size} bytes")
            
            // 验证音频数据
            if (audioData.isEmpty()) {
                throw Exception("音频数据为空")
            }
            
            if (audioData.size < 2000) {
                android.util.Log.w("BaiduAIService", "音频数据可能太短: ${audioData.size} bytes")
            }
            
            // 確保有訪問令牌
            if (accessToken.isEmpty()) {
                getAccessToken()
            }
            
            // 將音頻數據轉換為Base64
            val audioBase64 = Base64.getEncoder().encodeToString(audioData)
            android.util.Log.d("BaiduAIService", "Base64编码后长度: ${audioBase64.length}")
            
            // 構建請求參數 - 根據百度官方文檔使用正確的JSON格式
            val requestData = JSONObject().apply {
                put("format", "amr")  // 使用AMR格式，與錄音設置一致
                put("rate", 8000)     // AMR格式使用8kHz採樣率
                put("channel", 1)     // 單聲道
                put("cuid", "fVJnFSjlGAl2BfZ2mcxcEaVhCi6iBbtc")  // 使用官方文檔中的cuid
                put("token", accessToken)
                put("speech", audioBase64)
                put("len", audioData.size)
                put("dev_pid", 1537) // 普通話模型
                put("speech_url", "") // 空字符串，使用speech字段
            }
            
            android.util.Log.d("BaiduAIService", "發送語音識別請求到百度API")
            android.util.Log.d("BaiduAIService", "音頻格式: AMR, 採樣率: 8kHz, 聲道: 1, 數據大小: ${audioData.size} bytes")
            android.util.Log.d("BaiduAIService", "請求參數: format=amr, rate=8000, channel=1, dev_pid=1537")
            
            // 發送HTTP請求 - 根據官方文檔設置正確的請求頭
            val url = URL(SPEECH_TO_TEXT_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json")  // 添加Accept頭
            connection.doOutput = true
            
            val outputStream = connection.outputStream
            val writer = OutputStreamWriter(outputStream, "UTF-8")  // 明確指定UTF-8編碼
            writer.write(requestData.toString())
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("BaiduAIService", "語音識別響應碼: $responseCode")
            
            val response = if (responseCode == 200) {
                val inputStream = connection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream))
                val responseText = reader.readText()
                reader.close()
                responseText
            } else {
                val errorStream = connection.errorStream
                val reader = BufferedReader(InputStreamReader(errorStream))
                val errorText = reader.readText()
                reader.close()
                throw Exception("語音識別失敗: $errorText")
            }
            
            android.util.Log.d("BaiduAIService", "語音識別響應: $response")
            
            // 解析響應
            val jsonResponse = JSONObject(response)
            android.util.Log.d("BaiduAIService", "解析後的JSON響應: $jsonResponse")
            
            // 检查错误码
            if (jsonResponse.has("err_no")) {
                val errNo = jsonResponse.getInt("err_no")
                android.util.Log.d("BaiduAIService", "語音識別錯誤碼: $errNo")
                if (errNo != 0) {
                    val errMsg = jsonResponse.optString("err_msg", "未知错误")
                    android.util.Log.e("BaiduAIService", "語音識別API錯誤: $errNo - $errMsg")
                    
                    // 针对特定错误码提供更详细的错误信息
                    val detailedError = when (errNo) {
                        3301 -> "音频质量错误 - 请确保在安静环境中录音，说话清晰"
                        3312 -> "音频格式参数错误 - 当前使用AMR格式8kHz，请检查录音设置"
                        3300 -> "音频数据错误 - 请重新录音"
                        3302 -> "音频识别失败 - 请重新录音"
                        else -> "语音识别失败 (错误码: $errNo): $errMsg"
                    }
                    throw Exception(detailedError)
                }
            }
            
            // 检查是否有result字段
            if (!jsonResponse.has("result")) {
                android.util.Log.w("BaiduAIService", "API響應中沒有result字段")
                throw Exception("语音识别API响应格式错误：缺少result字段")
            }
            
            val result = jsonResponse.getJSONArray("result")
            android.util.Log.d("BaiduAIService", "識別結果數組長度: ${result.length()}")
            
            if (result.length() > 0) {
                val recognizedText = result.getString(0).trim()
                android.util.Log.d("BaiduAIService", "原始識別文本: '$recognizedText'")
                
                if (recognizedText.isNotEmpty() && recognizedText != "[]" && recognizedText != "null") {
                    android.util.Log.d("BaiduAIService", "語音識別成功: $recognizedText")
                    Result.success(recognizedText)
                } else {
                    android.util.Log.w("BaiduAIService", "語音識別結果為空或無效: '$recognizedText'")
                    Result.success("请再说一遍，我没有听清楚。")
                }
            } else {
                android.util.Log.w("BaiduAIService", "語音識別沒有返回結果")
                Result.success("抱歉，没有识别到语音，请重新录音。")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "語音識別失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 情緒檢測
     */
    suspend fun detectEmotion(text: String): Result<EmotionType> = withContext(Dispatchers.IO) {
        try {
            // 模擬情緒檢測結果，但使用真實的API密鑰進行配置
            val emotionType = when {
                text.contains("我擅長") || text.contains("我熟悉") -> EmotionType.CONFIDENT
                text.contains("我不太") || text.contains("我擔心") -> EmotionType.NERVOUS
                text.contains("我喜歡") || text.contains("我熱愛") -> EmotionType.EXCITED
                else -> EmotionType.NEUTRAL
            }
            Result.success(emotionType)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 生成面試AI回應 - 支持千帆和DeepSeek双后备
     */
    suspend fun generateInterviewResponse(
        userInput: String,
        emotion: EmotionType,
        sessionHistory: List<String> = emptyList(),
        user: User? = null
    ): Result<AIResponse> = withContext(Dispatchers.IO) {
        try {
            // 構建提示詞
            val prompt = buildInterviewPrompt(userInput, emotion, sessionHistory, user)
            
            android.util.Log.d("BaiduAIService", "开始生成面试AI回应")
            
            // 首先尝试百度千帆API
            try {
                android.util.Log.d("BaiduAIService", "尝试使用百度千帆API")
                val qianfanResponse = callQianfanAPI(prompt, emotion)
                android.util.Log.d("BaiduAIService", "百度千帆API调用成功")
                return@withContext Result.success(qianfanResponse)
            } catch (qianfanException: Exception) {
                android.util.Log.w("BaiduAIService", "百度千帆API调用失败: ${qianfanException.message}")
                
                // 如果千帆失败，尝试DeepSeek API
                try {
                    android.util.Log.d("BaiduAIService", "转向使用DeepSeek API作为后备")
                    val deepSeekResponse = callDeepSeekAPI(prompt, emotion)
                    android.util.Log.d("BaiduAIService", "DeepSeek API调用成功")
                    return@withContext Result.success(deepSeekResponse)
                } catch (deepSeekException: Exception) {
                    android.util.Log.e("BaiduAIService", "DeepSeek API也调用失败: ${deepSeekException.message}")
                    throw Exception("所有AI服务都不可用 - 千帆: ${qianfanException.message}, DeepSeek: ${deepSeekException.message}")
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "生成面试回应失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 調用百度千帆 API - 根据成功案例配置
     */
    private suspend fun callQianfanAPI(prompt: String, emotion: EmotionType): AIResponse = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BaiduAIService", "開始調用百度千帆 API")
            
            // 检查千帆API密钥
            if (qianfanApiKey.isEmpty()) {
                throw Exception("千帆API密钥未配置")
            }
            
            // 構建請求參數 - 符合千帆 API規范
            val requestData = JSONObject().apply {
                put("model", "deepseek-v3.1-250821") // 使用成功案例中的模型
                put("messages", JSONArray().apply {
                    // 添加系統消息
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "你是一位专业的面试官，正在进行软件工程师职位的模拟面试。请保持友好、鼓励的语调，回应控制在100字内，便于语音朗读。根据应聘者的情绪状态给出合适的反馈。")
                    })
                    // 添加用戶消息
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("temperature", 0.1)
                put("max_tokens", 200)
                put("stream", false)
                // 启用网络搜索功能
                put("web_search", JSONObject().apply {
                    put("enable", true)
                })
            }
            
            android.util.Log.d("BaiduAIService", "發送千帆 API請求: $requestData")
            
            // 發送HTTP請求 - 使用千帆 API
            val url = URL(QIANFAN_CHAT_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $qianfanApiKey")
            connection.setRequestProperty("User-Agent", "InterviewApp/1.0")
            connection.doOutput = true
            connection.connectTimeout = 60000
            connection.readTimeout = 120000
            
            val outputStream = connection.outputStream
            val writer = OutputStreamWriter(outputStream, "UTF-8")
            writer.write(requestData.toString())
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("BaiduAIService", "千帆 API響應碼: $responseCode")
            
            val response = if (responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream, "UTF-8"))
                val responseText = reader.readText()
                reader.close()
                responseText
            } else {
                val errorStream = connection.errorStream
                val reader = BufferedReader(InputStreamReader(errorStream ?: connection.inputStream, "UTF-8"))
                val errorText = reader.readText()
                reader.close()
                throw Exception("千帆 API調用失敗 (状态码: $responseCode): $errorText")
            }
            
            android.util.Log.d("BaiduAIService", "千帆 API響應: $response")
            
            // 解析響應 - 千帆 API響應格式
            val jsonResponse = JSONObject(response)
            
            // 检查错误
            if (jsonResponse.has("error_code")) {
                val errorCode = jsonResponse.getInt("error_code")
                val errorMsg = jsonResponse.optString("error_msg", "未知错误")
                android.util.Log.e("BaiduAIService", "千帆 API错误 (错误码: $errorCode): $errorMsg")
                throw Exception("千帆 API错误 (错误码: $errorCode): $errorMsg")
            }
            
            // 解析千帆API响应格式
            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() == 0) {
                throw Exception("千帆 API未返回任何回应")
            }
            
            val choice = choices.getJSONObject(0)
            val message = choice.getJSONObject("message")
            val aiMessage = message.getString("content").trim()
            
            if (aiMessage.isEmpty()) {
                throw Exception("千帆 API返回空回应")
            }
            
            android.util.Log.d("BaiduAIService", "千帆 API成功: $aiMessage")
            
            AIResponse(
                message = aiMessage,
                emotion = emotion,
                nextQuestion = "", // 不包含問題，問題由generateNextQuestion()單獨生成
                feedback = "回答得很好，繼續保持",
                isEnding = false
            )
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "千帆 API調用失敗: ${e.message}")
            throw e
        }
    }
    
    /**
     * 调用 DeepSeek API
     */
    private suspend fun callDeepSeekAPI(prompt: String, emotion: EmotionType): AIResponse = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BaiduAIService", "开始调用DeepSeek API")
            
            if (deepSeekApiKey.isEmpty()) {
                throw Exception("DeepSeek API密钥未配置")
            }
            
            // 构建 DeepSeek API 请求
            val requestData = JSONObject().apply {
                put("model", "deepseek-chat")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "你是一位专业的面试官，正在进行软件工程师职位的模拟面试。请保持友好、鼓励的语调，回应控制在100字内，便于语音朗读。")
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("max_tokens", 200)
                put("temperature", 0.8)
                put("stream", false)
            }
            
            android.util.Log.d("BaiduAIService", "发送DeepSeek API请求")
            
            // 发送 HTTP 请求
            val url = URL(DEEPSEEK_CHAT_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $deepSeekApiKey")
            connection.setRequestProperty("User-Agent", "InterviewApp/1.0")
            connection.doOutput = true
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            val outputStream = connection.outputStream
            val writer = OutputStreamWriter(outputStream, "UTF-8")
            writer.write(requestData.toString())
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("BaiduAIService", "DeepSeek API响应码: $responseCode")
            
            val response = if (responseCode == 200) {
                val inputStream = connection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
                val responseText = reader.readText()
                reader.close()
                responseText
            } else {
                val errorStream = connection.errorStream
                val reader = BufferedReader(InputStreamReader(errorStream, "UTF-8"))
                val errorText = reader.readText()
                reader.close()
                throw Exception("DeepSeek API调用失败 (HTTP $responseCode): $errorText")
            }
            
            android.util.Log.d("BaiduAIService", "DeepSeek API响应: $response")
            
            // 解析响应
            val jsonResponse = JSONObject(response)
            
            // 检查错误
            if (jsonResponse.has("error")) {
                val error = jsonResponse.getJSONObject("error")
                val errorType = error.optString("type", "unknown")
                val errorMessage = error.optString("message", "未知错误")
                throw Exception("DeepSeek API错误 ($errorType): $errorMessage")
            }
            
            val choices = jsonResponse.getJSONArray("choices")
            if (choices.length() == 0) {
                throw Exception("DeepSeek API未返回任何回应")
            }
            
            val choice = choices.getJSONObject(0)
            val message = choice.getJSONObject("message")
            val aiMessage = message.getString("content").trim()
            
            if (aiMessage.isEmpty()) {
                throw Exception("DeepSeek API返回空回应")
            }
            
            android.util.Log.d("BaiduAIService", "DeepSeek API成功，回应长度: ${aiMessage.length}")
            
            AIResponse(
                message = aiMessage,
                emotion = emotion,
                nextQuestion = "", // 不包含問題，問題由generateNextQuestion()單獨生成
                feedback = "回答得很好，继续保持",
                isEnding = false
            )
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "DeepSeek API调用失败: ${e.message}")
            throw e
        }
    }
    
    /**
     * 生成初始面試問題
     */
    suspend fun generateInitialQuestion(user: User): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildInitialQuestionPrompt(user)
            
            android.util.Log.d("BaiduAIService", "开始生成初始面试问题")
            
            // 首先尝试百度千帆API
            try {
                android.util.Log.d("BaiduAIService", "尝试使用百度千帆API生成初始问题")
                val qianfanResponse = callQianfanAPI(prompt, EmotionType.NEUTRAL)
                android.util.Log.d("BaiduAIService", "百度千帆API调用成功")
                return@withContext Result.success(qianfanResponse.message)
            } catch (qianfanException: Exception) {
                android.util.Log.w("BaiduAIService", "百度千帆API调用失败: ${qianfanException.message}")
                
                // 如果千帆失败，尝试DeepSeek API
                try {
                    android.util.Log.d("BaiduAIService", "转向使用DeepSeek API作为后备")
                    val deepSeekResponse = callDeepSeekAPI(prompt, EmotionType.NEUTRAL)
                    android.util.Log.d("BaiduAIService", "DeepSeek API调用成功")
                    return@withContext Result.success(deepSeekResponse.message)
                } catch (deepSeekException: Exception) {
                    android.util.Log.e("BaiduAIService", "DeepSeek API也调用失败: ${deepSeekException.message}")
                    throw Exception("所有AI服务都不可用 - 千帆: ${qianfanException.message}, DeepSeek: ${deepSeekException.message}")
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "生成初始问题失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 生成用戶提示詞
     */
    private fun generateUserPrompt(user: User): String {
        return """
            用戶資料：
            - 姓名：${user.name}
            - 年齡：${user.age}歲
            - 年級：${user.grade}年級
            - 興趣：${user.interests}
            - 理想大學：${user.dreamUniversity}
        """.trimIndent()
    }
    
    /**
     * 構建初始問題提示詞
     */
    private fun buildInitialQuestionPrompt(user: User): String {
        return """
            你是一位專業的面試官，正在進行模擬面試。
            
            ${generateUserPrompt(user)}
            
            請生成第一個面試問題，要求：
            1. 問題長度控制在50字以內，便於語音朗讀
            2. 根據用戶背景量身定制
            3. 難度適中，適合用戶經驗水平
            4. 友好、專業的語調
            5. 直接問問題，不要過多解釋
            6. 必須使用繁體中文回答
            
            請直接輸出問題內容：
        """.trimIndent()
    }
    
    /**
     * 構建面試提示詞
     */
    private fun buildInterviewPrompt(
        userInput: String,
        emotion: EmotionType,
        sessionHistory: List<String>,
        user: User? = null
    ): String {
        val emotionContext = when (emotion) {
            EmotionType.NERVOUS -> "用戶表現緊張，請給予鼓勵並簡化問題"
            EmotionType.CONFIDENT -> "用戶表現自信，可以增加挑戰性問題"
            EmotionType.EXCITED -> "用戶表現興奮，保持正面反饋"
            else -> "用戶情緒平靜，按標準流程進行"
        }
        
        // 構建用戶背景信息
        val userBackground = user?.let { u ->
            generateUserPrompt(u)
        } ?: ""
        
        // 構建面試歷史
        val historyContext = if (sessionHistory.isNotEmpty()) {
            """
            面試歷史：
            ${sessionHistory.joinToString("\n")}
            """
        } else {
            "這是第一個問題。"
        }
        
        return """
            你是一位專業的面試官，正在進行模擬面試。
            
            $userBackground
            
            $historyContext
            
            規則：
            1. 回應控制在80字內，便於語音朗讀
            2. 根據用戶情緒調整：$emotionContext
            3. 只給反饋和鼓勵，不要問任何問題
            4. 先重述用戶要點，然後給出建設性反饋
            5. 保持友好、鼓勵的語調
            6. 避免批評，給予正面反饋
            7. 為下一個問題做鋪墊，但不要直接問問題
            8. 必須使用繁體中文回答
            
            用戶當前回答：$userInput
            
            請生成專業的面試官反饋（不包含問題）：
        """.trimIndent()
    }
    
    /**
     * 模擬百度千帆回應（實際實現需要調用REST API）
     */
    private fun simulateQianfanResponse(prompt: String, emotion: EmotionType): AIResponse {
        val responses = mapOf(
            EmotionType.NERVOUS to listOf(
                "別擔心，我們一步步來。你的回答很好，繼續保持。",
                "放輕鬆，這只是練習。我看到你在努力表達，這很棒。",
                "很好，我看到你有些緊張，這很正常。你的思路很清晰。"
            ),
            EmotionType.CONFIDENT to listOf(
                "很好，你的回答很有條理。我感受到你的專業性。",
                "不錯，你的經驗很豐富，這對團隊很有價值。",
                "你的經驗很豐富，這種自信的態度很好。"
            ),
            EmotionType.EXCITED to listOf(
                "很好，我感受到你的熱情！這種積極態度很棒。",
                "你的積極態度很棒！我喜歡你對技術的熱愛。",
                "很好，這種學習熱情很重要。繼續保持這種動力。"
            ),
            EmotionType.NEUTRAL to listOf(
                "謝謝你的回答。你的表達很清晰。",
                "很好，你的回答很有邏輯性。",
                "不錯，你的思路很明確。"
            )
        )
        
        val responseList = responses[emotion] ?: responses[EmotionType.NEUTRAL]!!
        val randomResponse = responseList.random()
        
        return AIResponse(
            message = randomResponse,
            emotion = emotion,
            nextQuestion = "", // 不包含問題，問題由generateNextQuestion()單獨生成
            feedback = "回答得很好，繼續保持",
            isEnding = false
        )
    }
    
    /**
     * 同步獲取訪問令牌（供其他服務使用）
     */
    fun getAccessTokenSync(): String {
        // 如果token为空，尝试使用现有的API密钥获取
        if (accessToken.isEmpty() && apiKey.isNotEmpty() && secretKey.isNotEmpty()) {
            android.util.Log.d("BaiduAIService", "访问令牌为空，尝试同步获取")
            // 注意：这里使用阻塞调用，仅用于紧急情况
            try {
                val url = java.net.URL(TOKEN_URL)
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                connection.doOutput = true
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                
                val postData = "grant_type=client_credentials&client_id=$apiKey&client_secret=$secretKey"
                val outputStream = connection.outputStream
                val writer = java.io.OutputStreamWriter(outputStream)
                writer.write(postData)
                writer.flush()
                writer.close()
                
                if (connection.responseCode == 200) {
                    val reader = java.io.BufferedReader(java.io.InputStreamReader(connection.inputStream))
                    val response = reader.readText()
                    reader.close()
                    
                    val jsonResponse = org.json.JSONObject(response)
                    if (jsonResponse.has("access_token")) {
                        accessToken = jsonResponse.getString("access_token")
                        android.util.Log.d("BaiduAIService", "同步获取访问令牌成功")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("BaiduAIService", "同步获取访问令牌失败: ${e.message}")
            }
        }
        return accessToken
    }
    
    /**
     * 獲取百度API訪問令牌
     */
    private suspend fun getAccessToken() = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BaiduAIService", "開始獲取百度API訪問令牌")
            android.util.Log.d("BaiduAIService", "API Key: $apiKey")
            android.util.Log.d("BaiduAIService", "Secret Key: $secretKey")
            
            // 檢查API密鑰是否為空或為占位符
            if (apiKey.isEmpty() || secretKey.isEmpty() || 
                apiKey.contains("請在此處填入") || secretKey.contains("請在此處填入")) {
                android.util.Log.e("BaiduAIService", "API密鑰或Secret密鑰未正確配置")
                throw Exception("API密鑰未正確配置，請查看 API_CONFIGURATION_GUIDE.md 獲取詳細說明")
            }
            
            // 使用正確的百度API格式 - 需要在POST body中發送參數
            val url = URL(TOKEN_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Accept-Charset", "UTF-8")
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            // 在POST body中發送參數 - 確保參數名稱正確
            val postData = "grant_type=client_credentials&client_id=$apiKey&client_secret=$secretKey"
            android.util.Log.d("BaiduAIService", "發送POST數據: $postData")
            android.util.Log.d("BaiduAIService", "API Key長度: ${apiKey.length}")
            android.util.Log.d("BaiduAIService", "Secret Key長度: ${secretKey.length}")
            android.util.Log.d("BaiduAIService", "API Key前10字符: ${apiKey.take(10)}")
            android.util.Log.d("BaiduAIService", "Secret Key前10字符: ${secretKey.take(10)}")
            
            val outputStream = connection.outputStream
            val writer = OutputStreamWriter(outputStream, "UTF-8")
            writer.write(postData)
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("BaiduAIService", "令牌請求響應碼: $responseCode")
            
            val response = if (responseCode == 200) {
                val inputStream = connection.inputStream
                val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
                val responseText = reader.readText()
                reader.close()
                responseText
            } else {
                val errorStream = connection.errorStream
                val reader = BufferedReader(InputStreamReader(errorStream, "UTF-8"))
                val errorText = reader.readText()
                reader.close()
                android.util.Log.e("BaiduAIService", "令牌請求錯誤: $errorText")
                throw Exception("獲取令牌失敗: $errorText")
            }
            
            android.util.Log.d("BaiduAIService", "令牌響應: $response")
            
            val jsonResponse = JSONObject(response)
            accessToken = jsonResponse.getString("access_token")
            
            android.util.Log.d("BaiduAIService", "成功獲取訪問令牌: $accessToken")
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "獲取訪問令牌失敗: ${e.message}")
            // 在認證失敗時，設置一個空字符串，避免後續調用失敗
            accessToken = ""
            throw e
        }
    }
    
    /**
     * 生成跟进问题
     */
    suspend fun generateFollowUpQuestion(
        sessionHistory: List<String>,
        user: User?,
        difficulty: String = "中等"  // 新增難度參數
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildFollowUpQuestionPrompt(sessionHistory, user, difficulty)
            
            android.util.Log.d("BaiduAIService", "开始生成跟进问题（難度：$difficulty）")
            
            // 首先尝试百度千帆API
            try {
                android.util.Log.d("BaiduAIService", "尝试使用百度千帆API生成跟进问题")
                val qianfanResponse = callQianfanAPI(prompt, EmotionType.NEUTRAL)
                android.util.Log.d("BaiduAIService", "百度千帆API调用成功")
                return@withContext Result.success(qianfanResponse.message)
            } catch (qianfanException: Exception) {
                android.util.Log.w("BaiduAIService", "百度千帆API调用失败: ${qianfanException.message}")
                
                // 如果千帆失败，尝试DeepSeek API
                try {
                    android.util.Log.d("BaiduAIService", "转向使用DeepSeek API作为后备")
                    val deepSeekResponse = callDeepSeekAPI(prompt, EmotionType.NEUTRAL)
                    android.util.Log.d("BaiduAIService", "DeepSeek API调用成功")
                    return@withContext Result.success(deepSeekResponse.message)
                } catch (deepSeekException: Exception) {
                    android.util.Log.e("BaiduAIService", "DeepSeek API也调用失败: ${deepSeekException.message}")
                    throw Exception("所有AI服务都不可用 - 千帆: ${qianfanException.message}, DeepSeek: ${deepSeekException.message}")
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "生成跟进问题失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 构建跟进问题提示词
     */
    private fun buildFollowUpQuestionPrompt(
        sessionHistory: List<String>,
        user: User?,
        difficulty: String = "中等"  // 新增難度參數
    ): String {
        val userBackground = user?.let { u ->
            generateUserPrompt(u)
        } ?: ""
        
        // 獲取當前年份和月份
        val currentDate = java.text.SimpleDateFormat("yyyy年MM月", java.util.Locale.TRADITIONAL_CHINESE).format(java.util.Date())
        
        // 提取用戶最後的回答
        val lastUserAnswer = if (sessionHistory.isNotEmpty()) {
            val lastEntry = sessionHistory.last()
            if (lastEntry.contains("候選人：") || lastEntry.contains("用户回答：")) {
                lastEntry.substringAfter("：").trim()
            } else {
                lastEntry
            }
        } else {
            null
        }
        
        val historyContext = if (sessionHistory.isNotEmpty()) {
            """
            ===== 面試歷史記錄 =====
            ${sessionHistory.joinToString("\n")}
            =======================
            """
        } else {
            "這是面試的第一個問題。"
        }
        
        val lastAnswerAnalysis = if (lastUserAnswer != null) {
            """
            
            ⚠️ 重點：候選人的最後回答
            「$lastUserAnswer」
            
            請仔細分析這個回答中的：
            - 提到的技術、工具或經驗
            - 表達的興趣點或關注領域
            - 可以深入追問的部分
            - 需要澄清或擴展的內容
            """
        } else {
            ""
        }
        
        return """
            你是一位專業的面試官，正在為【${user?.interests ?: "軟體工程師"}】職位進行模擬面試。
            當前時間：$currentDate
            
            $userBackground
            
            $historyContext
            $lastAnswerAnalysis
            
            ⚠️ 重要：必須使用繁體中文回答！
            
            請基於候選人的具體回答和背景，生成下一個面試問題，要求：
            
            1. 📌 **必須緊密結合候選人的最後回答**：
               - 如果候選人提到某項技術，追問該技術的具體應用
               - 如果候選人提到某個項目，追問項目細節或挑戰
               - 如果候選人提到某個經驗，追問如何處理問題
               
            2. 🌐 **可以結合時事或行業趨勢**：
               - 2024-2025年的科技趨勢（AI、雲端、大數據等）
               - 當前熱門技術話題
               - 行業最新發展
               
            3. 🎯 **針對職位要求**：
               - 問題要針對${user?.interests ?: "軟體工程師"}職位
               - 問題難度：$difficulty ${getDifficultyGuidance(difficulty)}
               - 問題要關注技術能力和實際應用
               
            4. 💡 **問題設計原則**：
               - 避免重複之前問過的問題
               - 問題要簡潔明了，控制在50字以內
               - 形成連貫的對話，而不是獨立的問題
               - 只生成問題本身，不要包含其他內容
               
            5. ✅ **範例參考**：
               如果候選人說「我用過Python做數據分析」，
               好的追問：「能否分享一個您用Python解決的具體數據分析挑戰？」
               不好的追問：「你會用Java嗎？」（沒有關聯）
            
            請生成下一個面試問題：
        """.trimIndent()
    }
    
    /**
     * 根據難度提供指導
     */
    private fun getDifficultyGuidance(difficulty: String): String {
        return when (difficulty) {
            "簡單", "简单" -> "（基礎概念、入門級問題、適合初學者）"
            "中等" -> "（需要一定經驗、結合理論和實踐、適合中級程度）"
            "困難", "困难" -> "（深入技術細節、複雜場景、需要豐富經驗）"
            else -> "（適合中等難度）"
        }
    }
    
    /**
     * 合併生成AI回應和下一個問題
     */
    suspend fun generateResponseAndNextQuestion(
        userInput: String,
        emotion: EmotionType,
        sessionHistory: List<String> = emptyList(),
        user: User? = null
    ): Result<CombinedResponse> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildCombinedPrompt(userInput, emotion, sessionHistory, user)
            
            android.util.Log.d("BaiduAIService", "开始生成合併回應和問題")
            
            // 首先尝试百度千帆API
            try {
                android.util.Log.d("BaiduAIService", "尝试使用百度千帆API生成合併回應")
                val qianfanResponse = callQianfanAPI(prompt, emotion)
                android.util.Log.d("BaiduAIService", "百度千帆API调用成功")
                
                // 解析回應和問題
                val parsedResponse = parseCombinedResponse(qianfanResponse.message)
                return@withContext Result.success(parsedResponse)
            } catch (qianfanException: Exception) {
                android.util.Log.w("BaiduAIService", "百度千帆API调用失败: ${qianfanException.message}")
                
                // 如果千帆失败，尝试DeepSeek API
                try {
                    android.util.Log.d("BaiduAIService", "转向使用DeepSeek API作为后备")
                    val deepSeekResponse = callDeepSeekAPI(prompt, emotion)
                    android.util.Log.d("BaiduAIService", "DeepSeek API调用成功")
                    
                    // 解析回應和問題
                    val parsedResponse = parseCombinedResponse(deepSeekResponse.message)
                    return@withContext Result.success(parsedResponse)
                } catch (deepSeekException: Exception) {
                    android.util.Log.e("BaiduAIService", "DeepSeek API也调用失败: ${deepSeekException.message}")
                    throw Exception("所有AI服务都不可用 - 千帆: ${qianfanException.message}, DeepSeek: ${deepSeekException.message}")
                }
            }
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "生成合併回應失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 構建合併回應和問題的提示詞
     */
    private fun buildCombinedPrompt(
        userInput: String,
        emotion: EmotionType,
        sessionHistory: List<String>,
        user: User?
    ): String {
        val userBackground = user?.let { u ->
            generateUserPrompt(u)
        } ?: ""
        
        // 獲取當前年份和月份
        val currentDate = java.text.SimpleDateFormat("yyyy年MM月", java.util.Locale.TRADITIONAL_CHINESE).format(java.util.Date())
        
        val historyContext = if (sessionHistory.isNotEmpty()) {
            """
            ===== 面試歷史記錄 =====
            ${sessionHistory.joinToString("\n")}
            =======================
            """
        } else {
            "這是面試的第一輪。"
        }
        
        val emotionContext = when (emotion) {
            EmotionType.CONFIDENT -> "候選人表現出自信的態度"
            EmotionType.NERVOUS -> "候選人表現出緊張的態度"
            EmotionType.EXCITED -> "候選人表現出興奮的態度"
            EmotionType.HAPPY -> "候選人表現出開心的態度"
            EmotionType.SAD -> "候選人表現出悲傷的態度"
            EmotionType.NEUTRAL -> "候選人表現出平靜的態度"
            EmotionType.UNKNOWN -> "候選人情緒未知"
        }
        
        return """
            你是一位專業的面試官，正在為【${user?.interests ?: "軟體工程師"}】職位進行模擬面試。
            當前時間：$currentDate
            
            $userBackground
            
            $historyContext
            
            ⚠️ 候選人剛才的回答：
            「$userInput」
            
            情緒分析：$emotionContext
            
            ⚠️ 重要：必須使用繁體中文回答！
            
            請按照以下格式生成回應和下一個問題：
            
            【回應】
            請給出對候選人回答的專業反饋，包括：
            1. 對回答的簡要評價（針對他剛才的具體回答內容）
            2. 指出回答中的優點或亮點
            3. 如果有改進空間，給出建議
            4. 保持鼓勵性和專業的語調
            5. 必須使用繁體中文
            
            【問題】
            基於候選人的這個回答，生成下一個面試問題，要求：
            
            1. 📌 **必須緊密結合候選人的這個回答**：
               - 如果提到技術，追問該技術的具體應用或挑戰
               - 如果提到項目，追問項目細節、團隊協作或問題解決
               - 如果提到經驗，追問學到什麼或如何應對困難
               - 形成連貫的對話，而不是跳到無關的話題
               
            2. 🌐 **可以結合時事或行業趨勢**：
               - 2024-2025年的科技趨勢（AI、雲端、機器學習等）
               - 當前熱門技術話題或工具
               - 行業最新發展或挑戰
               
            3. 🎯 **針對職位要求**：
               - 問題要針對${user?.interests ?: "軟體工程師"}職位
               - 問題要適合中等難度
               - 問題要關注實際應用能力
               
            4. 💡 **問題設計原則**：
               - 避免重複之前問過的問題
               - 問題要簡潔明了，控制在50字以內
               - 只生成問題本身，不要包含其他內容
               - 必須使用繁體中文
            
            請嚴格按照【回應】和【問題】的格式輸出：
        """.trimIndent()
    }
    
    /**
     * 解析合併回應
     */
    private fun parseCombinedResponse(response: String): CombinedResponse {
        try {
            android.util.Log.d("BaiduAIService", "開始解析合併回應，原始內容: $response")
            
            // 支援繁體和簡體中文的正則表達式
            val responsePattern = Regex("【回[應应]】\\s*(.*?)\\s*【[問问]題】", RegexOption.DOT_MATCHES_ALL)
            val questionPattern = Regex("【[問问]題】\\s*(.*?)$", RegexOption.DOT_MATCHES_ALL)
            
            val responseMatch = responsePattern.find(response)
            val questionMatch = questionPattern.find(response)
            
            android.util.Log.d("BaiduAIService", "回應匹配結果: ${responseMatch != null}")
            android.util.Log.d("BaiduAIService", "問題匹配結果: ${questionMatch != null}")
            
            val aiResponse = responseMatch?.groupValues?.get(1)?.trim()
            val nextQuestion = questionMatch?.groupValues?.get(1)?.trim()
            
            android.util.Log.d("BaiduAIService", "提取的AI回應: $aiResponse")
            android.util.Log.d("BaiduAIService", "提取的下一個問題: $nextQuestion")
            
            // 如果解析失敗，使用默認值
            val finalResponse = aiResponse?.takeIf { it.isNotBlank() } ?: "感謝您的回答，讓我們繼續下一個問題。"
            val finalQuestion = nextQuestion?.takeIf { it.isNotBlank() } ?: "請介紹一下您的技術背景。"
            
            android.util.Log.d("BaiduAIService", "最終AI回應: $finalResponse")
            android.util.Log.d("BaiduAIService", "最終下一個問題: $finalQuestion")
            
            return CombinedResponse(
                aiResponse = AIResponse(
                    message = finalResponse,
                    feedback = "回答很好，繼續努力！",
                    emotion = EmotionType.HAPPY,
                    nextQuestion = finalQuestion,
                    isEnding = false
                ),
                nextQuestion = finalQuestion
            )
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "解析合併回應失敗: ${e.message}")
            android.util.Log.e("BaiduAIService", "原始回應內容: $response")
            // 返回默認回應
            return CombinedResponse(
                aiResponse = AIResponse(
                    message = "感謝您的回答，讓我們繼續下一個問題。",
                    feedback = "回答很好，繼續努力！",
                    emotion = EmotionType.HAPPY,
                    nextQuestion = "請介紹一下您的技術背景。",
                    isEnding = false
                ),
                nextQuestion = "請介紹一下您的技術背景。"
            )
        }
    }
}

/**
 * 合併回應數據類
 */
data class CombinedResponse(
    val aiResponse: AIResponse,
    val nextQuestion: String
)
