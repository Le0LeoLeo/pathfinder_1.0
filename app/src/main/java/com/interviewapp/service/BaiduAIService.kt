package com.interviewapp.service

import android.content.Context
import com.interviewapp.data.EmotionType
import com.interviewapp.data.AIResponse
import com.interviewapp.data.UserSurvey
import com.interviewapp.data.InterviewMode
import com.interviewapp.data.InterviewLanguage
import com.interviewapp.data.LanguageMode
import com.interviewapp.utils.InterviewPromptProvider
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
    private var qianfanModel: String = ""
    
    // 百度API端點
    private val SPEECH_TO_TEXT_URL = "https://vop.baidu.com/server_api"
    private val TTS_URL = "https://tsn.baidu.com/text2audio"
    private val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
    
    // 百度千帆API端点 - 根据成功案例配置
    private val QIANFAN_BASE_URL = "https://qianfan.baidubce.com/"
    private val QIANFAN_CHAT_URL = "${QIANFAN_BASE_URL}v2/chat/completions"
    
    // 文心快速(ERNIE Speed) 型號名（僅用於即時建議）
    private val ERNIE_SPEED_MODEL = "ernie-speed-128k"
    
    // 面試語言
    private var currentLanguage: InterviewLanguage = InterviewLanguage.MANDARIN
    
    // 語言模式 (粵語/普通話)
    private var currentLanguageMode: LanguageMode = LanguageMode.MANDARIN
    
    // DeepSeek API 配置
    private var deepSeekApiKey: String = ""
    private val DEEPSEEK_BASE_URL = "https://api.deepseek.com/v1"
    private val DEEPSEEK_CHAT_URL = "$DEEPSEEK_BASE_URL/chat/completions"
    
    init {
        android.util.Log.d("BaiduAIService", "百度AI服務初始化")
        // 从资源文件加载 DeepSeek API 密钥
        loadApiKeysFromResources()
    }

    /**
     * 設置目前面試語言
     */
    fun setInterviewLanguage(language: InterviewLanguage) {
        currentLanguage = language
        android.util.Log.d("BaiduAIService", "設定面試語言: ${language.name}")
    }
    
    /**
     * 設定語言模式（影響 TTS/STT/LLM）
     */
    fun setLanguageMode(mode: LanguageMode) {
        currentLanguageMode = mode
        android.util.Log.d("BaiduAIService", "語言模式已切換至：${mode.displayName}")
    }

    private fun isEnglish(): Boolean = currentLanguage == InterviewLanguage.ENGLISH
    
    /**
     * 面試結束總結與評分（使用文心 4.5 Turbo）
     * 將整段對話與用戶背景交給模型，生成總分與總建議
     */
    suspend fun generateFinalAssessment(
        conversationEntries: List<String>,
        userSurvey: UserSurvey?,
        mode: InterviewMode = InterviewMode.TEST
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 對話內容不足時，直接返回提示，避免出現任意預設分數
            val transcript = conversationEntries.joinToString("\n").trim()
            if (transcript.isEmpty()) {
                return@withContext Result.success(
                    InterviewPromptProvider.getNoTranscriptMessage(context)
                )
            }
            
            if (qianfanApiKey.isEmpty()) {
                throw Exception("千帆API密钥未配置")
            }
            
            val background = userSurvey?.generateAIPrompt(currentLanguage) 
                ?: InterviewPromptProvider.getNoBackgroundMessage(context, isEnglish())
            
            // 嚴格JSON輸出要求，便於後續解析與展示；真實模式評分更嚴格
            val strictness = InterviewPromptProvider.getStrictnessPrompt(
                context, isEnglish(), mode == InterviewMode.REAL
            )
            
            val prompt = InterviewPromptProvider.getFinalAssessmentPrompt(
                context, isEnglish(), background, transcript, strictness
            )
            
            val systemContent = InterviewPromptProvider.getFinalAssessmentSystemMessage(context, isEnglish())
            
            val requestData = JSONObject().apply {
                // 明確鎖定文心 4.5 Turbo 型號
                put("model", "ernie-4.5-turbo-128k")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemContent)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("temperature", 0.2)
                put("max_tokens", 600)
                put("stream", false)
            }
            
            val url = URL(QIANFAN_CHAT_URL)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $qianfanApiKey")
            conn.setRequestProperty("User-Agent", "InterviewApp/1.0")
            conn.doOutput = true
            conn.connectTimeout = 60000
            conn.readTimeout = 120000
            
            conn.outputStream.use { os ->
                OutputStreamWriter(os, "UTF-8").use { it.write(requestData.toString()) }
            }
            
            val code = conn.responseCode
            val respText = if (code == 200) {
                BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).use { it.readText() }
            } else {
                BufferedReader(InputStreamReader(conn.errorStream ?: conn.inputStream, "UTF-8")).use { it.readText() }
                    .also { throw Exception("千帆 總結請求失敗 (HTTP $code): $it") }
            }
            
            val json = JSONObject(respText)
            if (json.has("error_code")) {
                throw Exception("千帆 錯誤 (${json.getInt("error_code")}): ${json.optString("error_msg")}")
            }
            val content = json
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
            // 直接返回模型原始JSON文本，交由UI解析顯示（可包含 part_scores）
            Result.success(content)
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "生成總結評分失敗: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 生成（Part2）學術能力與學習動機題目（使用用戶資料）
     */
    suspend fun generateAcademicMotivationQuestion(userSurvey: UserSurvey, lastAnswer: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            val follow = if (!lastAnswer.isNullOrBlank()) {
                if (isEnglish()) {
                    "\nPlease stay coherent with the key points from the candidate's previous answer:\n$lastAnswer\n"
                } else {
                    "\n承接上一題的重點（候選人剛才的回答摘要，請自然銜接）：\n$lastAnswer\n"
                }
            } else {
                ""
            }
            val prompt = InterviewPromptProvider.getAcademicMotivationPrompt(
                context, isEnglish(), userSurvey.generateAIPrompt(currentLanguage), follow
            )
            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成（Part3）課外活動與領導力題目（使用用戶資料）
     */
    suspend fun generateActivityLeadershipQuestion(userSurvey: UserSurvey, lastAnswer: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            val follow = if (!lastAnswer.isNullOrBlank()) {
                if (isEnglish()) {
                    "\nKeep continuity with the candidate's previous answer summary:\n$lastAnswer\n"
                } else {
                    "\n承接上一題的重點（候選人剛才的回答摘要，請自然銜接）：\n$lastAnswer\n"
                }
            } else {
                ""
            }
            val prompt = InterviewPromptProvider.getActivityLeadershipPrompt(
                context, isEnglish(), userSurvey.generateAIPrompt(currentLanguage), follow
            )
            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成（Part4）時事與社會議題題目（會使用Web Search，關聯用戶領域）
     */
    suspend fun generateCurrentAffairsQuestion(userSurvey: UserSurvey, lastAnswer: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            val profession = userSurvey.profession.ifEmpty { 
                if (InterviewPromptProvider.isSimplifiedChinese(context)) "大学申请相关" else "大學申請相關"
            }
            val follow = if (!lastAnswer.isNullOrBlank()) {
                if (isEnglish()) {
                    "\nStay aligned with the key points from the candidate's last answer:\n$lastAnswer\n"
                } else {
                    "\n承接上一題的重點（候選人剛才的回答摘要，請自然銜接）：\n$lastAnswer\n"
                }
            } else {
                ""
            }
            val prompt = InterviewPromptProvider.getCurrentAffairsPrompt(context, isEnglish(), profession, follow)
            // 啟用 Web Search 獲取最新時事資訊
            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL, enableWebSearch = true)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成（Part5）個人特質與壓力應對題目（使用用戶資料）
     */
    suspend fun generatePersonalityStressQuestion(userSurvey: UserSurvey, lastAnswer: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            val follow = if (!lastAnswer.isNullOrBlank()) {
                if (isEnglish()) {
                    "\nMaintain continuity with the candidate's previous answer summary:\n$lastAnswer\n"
                } else {
                    "\n承接上一題的重點（候選人剛才的回答摘要，請自然銜接）：\n$lastAnswer\n"
                }
            } else {
                ""
            }
            val prompt = InterviewPromptProvider.getPersonalityStressPrompt(
                context, isEnglish(), userSurvey.generateAIPrompt(currentLanguage), follow
            )
            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成（Part6）未來規劃與價值觀題目（使用用戶資料）
     */
    suspend fun generateFutureValuesQuestion(userSurvey: UserSurvey, lastAnswer: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            val follow = if (!lastAnswer.isNullOrBlank()) {
                if (isEnglish()) {
                    "\nReference the key ideas from the candidate's previous answer:\n$lastAnswer\n"
                } else {
                    "\n承接上一題的重點（候選人剛才的回答摘要，請自然銜接）：\n$lastAnswer\n"
                }
            } else {
                ""
            }
            val prompt = InterviewPromptProvider.getFutureValuesPrompt(
                context, isEnglish(), userSurvey.generateAIPrompt(currentLanguage), follow
            )
            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成（Part7）結合熱門新聞的開放式/情境題目（啟用Web Search，聚焦用戶專業相關）
     */
    suspend fun generateTopicalNewsQuestion(userSurvey: UserSurvey, lastAnswer: String? = null): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 使用千帆模型并啟用 web_search（在 callQianfanAPI 中默認啟用）
            val profession = userSurvey.profession.ifEmpty { 
                if (InterviewPromptProvider.isSimplifiedChinese(context)) "大学申请相关" else "大學申請相關"
            }
            val follow = if (!lastAnswer.isNullOrBlank()) {
                if (isEnglish()) {
                    "\nStay aligned with the candidate's previous answer summary:\n$lastAnswer\n"
                } else {
                    "\n承接上一題的重點（候選人剛才的回答摘要，請自然銜接）：\n$lastAnswer\n"
                }
            } else {
                ""
            }
            val prompt = InterviewPromptProvider.getTopicalNewsPrompt(context, isEnglish(), profession, follow)
            // 啟用 Web Search 獲取最新趨勢資訊
            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL, enableWebSearch = true)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 生成備用題目（無論有無問卷都能生成，確保不重複）
     */
    suspend fun generateFallbackQuestion(
        userSurvey: UserSurvey?,
        askedQuestions: List<String>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val background = userSurvey
                ?.generateAIPrompt(currentLanguage)
                ?.takeIf { it.isNotBlank() }
                ?: InterviewPromptProvider.getNoBackgroundHint(context, isEnglish())

            val domainCandidates = listOfNotNull(
                userSurvey?.profession,
                userSurvey?.focusAreas,
                userSurvey?.targetPosition
            ).map { it.trim() }
                .filter { it.isNotEmpty() }

            val domainSummary = domainCandidates.joinToString(" / ")
            val hasMedicalKeyword = domainCandidates.any { candidate ->
                val lower = candidate.lowercase(Locale.getDefault())
                lower.contains("medic") ||
                    lower.contains("clinic") ||
                    lower.contains("hospital") ||
                    lower.contains("nurs") ||
                    lower.contains("doctor") ||
                    candidate.contains("醫") ||
                    candidate.contains("護士") ||
                    candidate.contains("醫師") ||
                    candidate.contains("醫療") ||
                    candidate.contains("外科") ||
                    candidate.contains("內科")
            }

            val hasExplicitTechKeyword = domainCandidates.any { candidate ->
                val lower = candidate.lowercase(Locale.getDefault())
                lower.contains("software") ||
                    lower.contains("engineer") ||
                    lower.contains("it") ||
                    lower.contains("資訊") ||
                    lower.contains("程式") ||
                    lower.contains("開發")
            }

            val recentHistory = askedQuestions
                .filter { it.isNotBlank() }
                .takeLast(6)

            val historyBlock = if (recentHistory.isNotEmpty()) {
                val joined = recentHistory.joinToString("\n") { "- $it" }
                InterviewPromptProvider.getAvoidRepeatHint(context, isEnglish(), joined)
            } else {
                ""
            }

            val domainHint = if (domainSummary.isNotBlank()) {
                val medicalClause = if (hasMedicalKeyword) {
                    if (isEnglish()) {
                        "The candidate's track is medical/healthcare related. Anchor the question in clinical scenarios, patient communication, public health, or medical ethics—never drift into software/IT topics unless explicitly mentioned."
                    } else {
                        "此候選人的主軸為醫療/健康領域，問題務必圍繞臨床情境、病患溝通、公共衛生或醫療倫理，不得跳到軟體或資訊領域。"
                    }
                } else {
                    ""
                }

                val techGuard = if (!hasExplicitTechKeyword) {
                    if (isEnglish()) {
                        "Do NOT default to generic IT or coding questions unless the domain keywords explicitly call for it."
                    } else {
                        "除非關鍵字明確提到資訊/程式領域，否則禁止出現IT或工程類提問。"
                    }
                } else {
                    ""
                }

                if (isEnglish()) {
                    """
                    Candidate domain keywords: $domainSummary
                    Always tie the interview question to these keywords, and ground it in real-world context (use web search if helpful, but only output the final question).
                    $medicalClause
                    $techGuard
                    """.trimIndent()
                } else {
                    """
                    候選人領域關鍵字：$domainSummary
                    面試問題必須緊扣上述關鍵字，可結合真實情境或最新新聞（可啟用Web Search），但最終只輸出問題本身。
                    $medicalClause
                    $techGuard
                    """.trimIndent()
                }
            } else {
                if (isEnglish()) {
                    "Use a neutral university/early-career interview angle if no domain is available."
                } else {
                    "若沒有特定背景，就以一般大學或求職面試角度出題。"
                }
            }

            val prompt = InterviewPromptProvider.getFallbackQuestionPrompt(
                context, isEnglish(), background, historyBlock, domainHint
            )

            val resp = callQianfanAPI(prompt, com.interviewapp.data.EmotionType.NEUTRAL)
            Result.success(resp.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    companion object {
        @Volatile
        private var INSTANCE: BaiduAIService? = null
        
        /**
         * QPS 限制錯誤碼 (百度 STT: request qps too much)
         */
        const val ERR_QPS_LIMIT = 3304
        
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
            
            // 加载百度 API 密钥 - 使用安全的资源ID获取方式
            val baiduAppIdResId = resources.getIdentifier("baidu_app_id", "string", packageName)
            val baiduApiKeyResId = resources.getIdentifier("baidu_api_key", "string", packageName)
            val baiduSecretKeyResId = resources.getIdentifier("baidu_secret_key", "string", packageName)
            
            if (baiduAppIdResId != 0) {
                appId = resources.getString(baiduAppIdResId)
            }
            if (baiduApiKeyResId != 0) {
                apiKey = resources.getString(baiduApiKeyResId)
            }
            if (baiduSecretKeyResId != 0) {
                secretKey = resources.getString(baiduSecretKeyResId)
            }
            
            // 加载千帆 API 密钥 - 根据成功案例配置
            val qianfanApiKeyResId = resources.getIdentifier("qianfan_api_key", "string", packageName)
            val qianfanSecretKeyResId = resources.getIdentifier("qianfan_secret_key", "string", packageName)
            val qianfanModelResId = resources.getIdentifier("qianfan_model", "string", packageName)
            
            if (qianfanApiKeyResId != 0) {
                qianfanApiKey = resources.getString(qianfanApiKeyResId)
            }
            if (qianfanSecretKeyResId != 0) {
                qianfanSecretKey = resources.getString(qianfanSecretKeyResId)
            }
            if (qianfanModelResId != 0) {
                qianfanModel = resources.getString(qianfanModelResId)
            }
            
            // 加载 DeepSeek API 密钥
            val deepSeekApiKeyResId = resources.getIdentifier("deepseek_api_key", "string", packageName)
            if (deepSeekApiKeyResId != 0) {
                deepSeekApiKey = resources.getString(deepSeekApiKeyResId)
            }
            
            android.util.Log.d("BaiduAIService", "从资源文件加载API密钥完成")
            if (appId.isNotEmpty()) {
                android.util.Log.d("BaiduAIService", "百度 App ID: $appId")
            }
            if (apiKey.isNotEmpty()) {
                android.util.Log.d("BaiduAIService", "百度 API Key已加载: ${apiKey.take(10)}...")
            }
            if (qianfanApiKey.isNotEmpty() && !qianfanApiKey.contains("your_")) {
                android.util.Log.d("BaiduAIService", "千帆 API Key已加载: ${qianfanApiKey.take(10)}...")
            }
            if (qianfanModel.isNotEmpty()) {
                android.util.Log.d("BaiduAIService", "千帆模型: $qianfanModel")
            }
            if (deepSeekApiKey.isNotEmpty() && !deepSeekApiKey.contains("your_")) {
                android.util.Log.d("BaiduAIService", "DeepSeek API密钥已加载: ${deepSeekApiKey.take(10)}...")
            }
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "从资源文件加载API密钥失败: ${e.message}", e)
        }
    }
    
    /**
     * 設置API密鑰
     */
    suspend fun setApiKeys(appId: String, apiKey: String, secretKey: String) = withContext(Dispatchers.IO) {
        // 清除舊的訪問令牌，因為API密鑰已更改
        accessToken = ""
        
        this@BaiduAIService.appId = appId
        this@BaiduAIService.apiKey = apiKey
        this@BaiduAIService.secretKey = secretKey
        
        android.util.Log.d("BaiduAIService", "設置API密鑰: appId=$appId")
        android.util.Log.d("BaiduAIService", "API Key前10字符: ${apiKey.take(10)}...")
        android.util.Log.d("BaiduAIService", "Secret Key前10字符: ${secretKey.take(10)}...")
        
        // 嘗試獲取訪問令牌（如果失敗，不會阻塞，讓後續調用時再重試）
        try {
            getAccessToken()
            android.util.Log.d("BaiduAIService", "API密鑰設置完成，訪問令牌已獲取")
        } catch (e: Exception) {
            android.util.Log.w("BaiduAIService", "設置API密鑰時獲取訪問令牌失敗，將在首次使用時重試: ${e.message}")
            // 不拋出異常，允許後續調用時重試
        }
    }
    
    /**
     * 自定義異常：QPS 限制超出（可重試）
     * 百度語音識別免費版限制：最多 50 QPS（每秒 50 次請求）
     */
    class QPSLimitException(message: String) : Exception(message)
    
    /**
     * 語音識別（帶自動重試機制）
     * 
     * 當遇到 3304 (QPS 限制，免費版最多 50 QPS) 錯誤時，自動使用指數退避策略重試：
     * - 第 1 次重試：等待 500ms
     * - 第 2 次重試：等待 1000ms
     * - 最多重試 2 次，若仍失敗則拋出 QPSLimitException
     */
    suspend fun speechToText(audioData: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        val maxRetries = 2
        var lastException: Exception? = null
        
        for (attempt in 0..maxRetries) {
            if (attempt > 0) {
                // 指數退避：第 1 次 500ms，第 2 次 1000ms
                val delayMs = 500L * attempt
                android.util.Log.d("BaiduAIService", "STT QPS 限制，等待 ${delayMs}ms 後重試 (第 $attempt 次)")
                kotlinx.coroutines.delay(delayMs)
            }
            
            try {
                val result = performSpeechToText(audioData)
                return@withContext result
            } catch (e: QPSLimitException) {
                android.util.Log.w("BaiduAIService", "STT 遇到 QPS 限制 (嘗試 ${attempt + 1}/${maxRetries + 1}): ${e.message}")
                lastException = e
                // 繼續重試
            } catch (e: Exception) {
                // 非 QPS 錯誤，直接返回失敗
                android.util.Log.e("BaiduAIService", "STT 失敗（非 QPS 錯誤）: ${e.message}")
                return@withContext Result.failure(e)
            }
        }
        
        // 重試次數用盡，返回友善的錯誤訊息
        android.util.Log.e("BaiduAIService", "STT QPS 限制重試次數已用盡")
        Result.failure(QPSLimitException(
            if (isEnglish()) "Server is busy. Please wait a moment and try again."
            else if (currentLanguageMode == LanguageMode.CANTONESE) "伺服器繁忙，請稍後再試。"
            else "伺服器繁忙，請稍後再試。"
        ))
    }
    
    /**
     * 實際執行語音識別的內部方法
     * @throws QPSLimitException 當遇到 3304 錯誤時
     * @throws Exception 其他錯誤
     */
    private suspend fun performSpeechToText(audioData: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        android.util.Log.d("BaiduAIService", "開始語音識別，音頻數據大小: ${audioData.size} bytes")
        
        // 根據語言模式選擇識別模型
        val devPid = when {
            isEnglish() -> 1737  // 英文模型
            currentLanguageMode == LanguageMode.CANTONESE -> currentLanguageMode.sttDevPid  // 粵語模型 (1637)
            else -> currentLanguageMode.sttDevPid  // 普通話模型 (1537)
        }
        
        val retryMessage = when {
            isEnglish() -> "Please repeat that, I didn't catch it."
            currentLanguageMode == LanguageMode.CANTONESE -> "請再講多次，我聽唔清楚。"
            else -> "請再說一遍，我沒有聽清楚。"
        }
        
        val noSpeechMessage = when {
            isEnglish() -> "Sorry, I didn't capture any speech. Please record again."
            currentLanguageMode == LanguageMode.CANTONESE -> "唔好意思，冇識別到語音，請重新錄音。"
            else -> "抱歉，沒有辨識到語音，請重新錄音。"
        }
        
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
            put("dev_pid", devPid) // 語言模型
            put("speech_url", "") // 空字符串，使用speech字段
        }
        
        android.util.Log.d("BaiduAIService", "發送語音識別請求到百度API")
        android.util.Log.d("BaiduAIService", "音頻格式: AMR, 採樣率: 8kHz, 聲道: 1, 數據大小: ${audioData.size} bytes")
        android.util.Log.d("BaiduAIService", "請求參數: format=amr, rate=8000, channel=1, dev_pid=$devPid (${currentLanguageMode.displayName})")
        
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
            val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
            val responseText = reader.readText()
            reader.close()
            responseText
        } else {
            val errorStream = connection.errorStream
            val errorText = if (errorStream != null) {
                BufferedReader(InputStreamReader(errorStream, "UTF-8")).use { it.readText() }
            } else {
                "无错误信息 (HTTP $responseCode)"
            }
            android.util.Log.e("BaiduAIService", "語音識別HTTP錯誤: $responseCode, 錯誤: $errorText")
            throw Exception("語音識別失敗 (HTTP $responseCode): $errorText")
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
                
                // 特殊處理 3304 QPS 限制錯誤 - 拋出可重試異常
                if (errNo == ERR_QPS_LIMIT) {
                    throw QPSLimitException("QPS限制超出 (err_no: $errNo): $errMsg")
                }
                
                // 针对其他特定错误码提供更详细的错误信息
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
                Result.success(retryMessage)
            }
        } else {
            android.util.Log.w("BaiduAIService", "語音識別沒有返回結果")
            Result.success(noSpeechMessage)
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
        askFollowUpQuestion: Boolean = true,
        mode: InterviewMode = InterviewMode.TEST
    ): Result<AIResponse> = withContext(Dispatchers.IO) {
        try {
            // 構建提示詞
            val prompt = buildInterviewPrompt(userInput, emotion, sessionHistory, askFollowUpQuestion, mode)
            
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
     * 流式生成面試AI回應（SSE）
     * onDelta: 部分文本增量回調
     * onComplete: 完整文本回調
     */
    suspend fun generateInterviewResponseStream(
        userInput: String,
        emotion: EmotionType,
        sessionHistory: List<String> = emptyList(),
        onDelta: (String) -> Unit,
        onComplete: (String) -> Unit,
        askFollowUpQuestion: Boolean = true,
        mode: InterviewMode = InterviewMode.TEST
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildInterviewPrompt(userInput, emotion, sessionHistory, askFollowUpQuestion, mode)
            
            // 優先嘗試千帆SSE
            try {
                streamQianfanAPI(prompt, onDelta, onComplete)
                Result.success(Unit)
            } catch (e: Exception) {
                android.util.Log.w("BaiduAIService", "千帆流式失敗，退回非流式: ${e.message}")
                // 後備：非流式一次性請求
                val fallback = callQianfanAPI(prompt, emotion)
                onDelta(fallback.message)
                onComplete(fallback.message)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "流式生成面試回應失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 調用千帆 chat/completions 的 SSE 流
     */
    private fun streamQianfanAPI(
        prompt: String,
        onDelta: (String) -> Unit,
        onComplete: (String) -> Unit
    ) {
        if (qianfanApiKey.isEmpty()) throw Exception("千帆API密钥未配置")
        
        val streamSystemMessage = InterviewPromptProvider.getStreamSystemMessage(
            context, currentLanguageMode == LanguageMode.CANTONESE
        )
        
        val requestData = org.json.JSONObject().apply {
            put("model", if (qianfanModel.isNotEmpty()) qianfanModel else "ernie-4.5-turbo-128k")
            put("messages", org.json.JSONArray().apply {
                put(org.json.JSONObject().apply {
                    put("role", "system")
                    put("content", streamSystemMessage)
                })
                put(org.json.JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.1)
            put("max_tokens", 200)
            put("stream", true)
        }
        
        val url = java.net.URL(QIANFAN_CHAT_URL)
        val connection = (url.openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $qianfanApiKey")
            setRequestProperty("Accept", "text/event-stream")
            setRequestProperty("Cache-Control", "no-cache")
            doOutput = true
            connectTimeout = 60000
            readTimeout = 120000
        }
        
        connection.outputStream.use { os ->
            java.io.OutputStreamWriter(os, "UTF-8").use { writer ->
                writer.write(requestData.toString())
                writer.flush()
            }
        }
        
        val responseCode = connection.responseCode
        if (responseCode != 200) {
            val err = connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: "无错误信息"
            throw Exception("千帆SSE請求失敗 (HTTP $responseCode): $err")
        }
        
        val sb = StringBuilder()
        connection.inputStream.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.forEach { line ->
                if (line.isBlank()) return@forEach
                if (!line.startsWith("data:")) return@forEach
                val payload = line.removePrefix("data:").trim()
                if (payload == "[DONE]") {
                    val full = sb.toString()
                    onComplete(full)
                    return@useLines
                }
                try {
                    val json = org.json.JSONObject(payload)
                    // Qianfan: choices[0].delta.content
                    val choices = json.optJSONArray("choices")
                    if (choices != null && choices.length() > 0) {
                        val delta = choices.getJSONObject(0).optJSONObject("delta")
                        val content = delta?.optString("content").orEmpty()
                        if (content.isNotEmpty()) {
                            sb.append(content)
                            onDelta(content)
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("BaiduAIService", "解析SSE片段失敗: ${e.message}")
                }
            }
        }
    }
    
    /**
     * 調用百度千帆 API - 根据成功案例配置
     * @param enableWebSearch 是否啟用網絡搜索（僅用於時事議題和熱門新聞相關問題）
     */
    private suspend fun callQianfanAPI(prompt: String, emotion: EmotionType, enableWebSearch: Boolean = false): AIResponse = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BaiduAIService", "開始調用百度千帆 API")
            
            // 检查千帆API密钥
            if (qianfanApiKey.isEmpty()) {
                throw Exception("千帆API密钥未配置")
            }
            
            // 構建請求參數 - 符合千帆 API規范
            // System Message 加入語言指令
            val systemMessage = InterviewPromptProvider.getInterviewerSystemMessage(
                context, isEnglish(), currentLanguageMode == LanguageMode.CANTONESE
            )
            
            val requestData = JSONObject().apply {
                put("model", if (qianfanModel.isNotEmpty()) qianfanModel else "ernie-4.5-turbo-128k")
                put("messages", JSONArray().apply {
                    // 添加系統消息（統一專業、簡潔，不強制友善語氣；具體語氣由prompt控制）
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemMessage)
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
                // 僅在需要時啟用網絡搜索功能（時事議題、熱門新聞）
                if (enableWebSearch) {
                    put("web_search", JSONObject().apply {
                        put("enable", true)
                    })
                }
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
                nextQuestion = InterviewPromptProvider.getNextQuestionDefault(context, isEnglish()),
                feedback = InterviewPromptProvider.getFeedbackDefault(context, isEnglish()),
                isEnding = false
            )
            
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "千帆 API調用失敗: ${e.message}")
            throw e
        }
    }
    
    /**
     * 使用文心快速（ERNIE Speed）生成即時建議（為底部建議框準備，短小、可操作）
     */
    suspend fun generateRealtimeSuggestions(
        userInput: String,
        emotion: EmotionType
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 構建更短、更偏行動導向的提示詞
            val prompt = InterviewPromptProvider.getRealtimeSuggestionPrompt(context, isEnglish(), userInput)
            
            val suggestions = callQianfanForSuggestions(prompt)
            Result.success(suggestions)
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "即時建議生成失敗: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 針對面試官提出的問題，先給候選人在作答前的指引（簡單模式用）
     */
    suspend fun generateQuestionCoaching(questionText: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = InterviewPromptProvider.getQuestionCoachingPrompt(context, isEnglish(), questionText)

            val suggestions = callQianfanForSuggestions(prompt)
            Result.success(suggestions)
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "題目作答指引生成失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 調用千帆API（ERNIE Speed 型號）生成建議文本
     */
    private suspend fun callQianfanForSuggestions(prompt: String): String = withContext(Dispatchers.IO) {
        // 密鑰檢查
        if (qianfanApiKey.isEmpty()) {
            throw Exception("千帆API密钥未配置")
        }
        
        // 構建請求（使用快速型號，較小輸出）
        val systemMessage = InterviewPromptProvider.getSuggestionSystemMessage(context, isEnglish())
        
        val requestData = JSONObject().apply {
            put("model", ERNIE_SPEED_MODEL)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemMessage)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.3)
            put("max_tokens", 180)
            put("stream", false)
        }
        
        android.util.Log.d("BaiduAIService", "發送ERNIE Speed建議請求: $requestData")
        
        val url = URL(QIANFAN_CHAT_URL)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Authorization", "Bearer $qianfanApiKey")
        connection.setRequestProperty("User-Agent", "InterviewApp/1.0")
        connection.doOutput = true
        connection.connectTimeout = 30000
        connection.readTimeout = 30000
        
        connection.outputStream.use { os ->
            OutputStreamWriter(os, "UTF-8").use { it.write(requestData.toString()) }
        }
        
        val responseCode = connection.responseCode
        val responseText = if (responseCode == 200) {
            BufferedReader(InputStreamReader(connection.inputStream, "UTF-8")).use { it.readText() }
        } else {
            BufferedReader(InputStreamReader(connection.errorStream ?: connection.inputStream, "UTF-8")).use { it.readText() }
                .also { throw Exception("ERNIE Speed 請求失敗 (HTTP $responseCode): $it") }
        }
        
        android.util.Log.d("BaiduAIService", "ERNIE Speed 建議響應: $responseText")
        
        val json = JSONObject(responseText)
        if (json.has("error_code")) {
            val code = json.getInt("error_code")
            val msg = json.optString("error_msg", "未知錯誤")
            throw Exception("ERNIE Speed 錯誤 ($code): $msg")
        }
        
        val choices = json.getJSONArray("choices")
        if (choices.length() == 0) throw Exception("ERNIE Speed 未返回內容")
        val content = choices.getJSONObject(0).getJSONObject("message").getString("content").trim()
        if (content.isEmpty()) throw Exception("ERNIE Speed 返回空內容")
        
        formatSuggestionsOutput(content)
    }
    
    /**
     * 將模型回應整理為純條列點：
     * - 移除任何開場或說明句（非條列點）
     * - 僅保留以 - / • / － 開頭的行
     * - 最多保留3條，並做長度裁剪至40字
     */
    private fun formatSuggestionsOutput(raw: String): String {
        val lines = raw.split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        val bulletPrefixes = listOf("-", "•", "－")
        val bullets = lines.filter { line ->
            bulletPrefixes.any { prefix -> line.startsWith(prefix) }
        }.map { line ->
            // 去掉原前綴並裁剪長度
            val withoutPrefix = line.removePrefix("-").removePrefix("•").removePrefix("－").trim()
            val clipped = if (withoutPrefix.length > 40) withoutPrefix.substring(0, 40) else withoutPrefix
            "- $clipped"
        }.take(3)
        
        // 如果模型沒有嚴格遵循條列格式，嘗試從全文中提取句子作為條列
        val ensured = if (bullets.isNotEmpty()) bullets else {
            lines.map { it.replace(Regex("^[\\p{Punct}\\p{Zs}]+"), "") }
                .filter { it.isNotEmpty() }
                .map { s -> "- " + (if (s.length > 40) s.substring(0, 40) else s) }
                .take(3)
        }
        
        return ensured.joinToString("\n")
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
            val systemMessage = InterviewPromptProvider.getDeepSeekSystemMessage(context, isEnglish())
            
            val requestData = JSONObject().apply {
                put("model", "deepseek-chat")
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemMessage)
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
                nextQuestion = InterviewPromptProvider.getNextQuestionDefault(context, isEnglish()),
                feedback = InterviewPromptProvider.getFeedbackDefault(context, isEnglish()),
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
    suspend fun generateInitialQuestion(userSurvey: UserSurvey, mode: InterviewMode = InterviewMode.TEST): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildInitialQuestionPrompt(userSurvey, mode)
            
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
     * 構建初始問題提示詞
     */
    private fun buildInitialQuestionPrompt(userSurvey: UserSurvey, mode: InterviewMode): String {
        val tone = InterviewPromptProvider.getTonePrompt(context, isEnglish(), mode == InterviewMode.REAL)
        return InterviewPromptProvider.getInitialQuestionPrompt(
            context, isEnglish(), userSurvey.generateAIPrompt(currentLanguage), tone
        )
    }
    
    /**
     * 構建面試提示詞
     */
    private fun buildInterviewPrompt(
        userInput: String,
        emotion: EmotionType,
        sessionHistory: List<String>,
        askFollowUpQuestion: Boolean,
        mode: InterviewMode
    ): String {
        val isCantonese = currentLanguageMode == LanguageMode.CANTONESE
        val isRealMode = mode == InterviewMode.REAL
        
        val emotionContext = InterviewPromptProvider.getEmotionContext(
            context, isEnglish(), isCantonese, emotion.name
        )
        val questioningRule = InterviewPromptProvider.getQuestioningRule(
            context, isEnglish(), askFollowUpQuestion, isRealMode
        )
        val toneRule = InterviewPromptProvider.getToneRule(context, isEnglish(), isCantonese, isRealMode)
        val feedbackRule = InterviewPromptProvider.getFeedbackRule(context, isEnglish(), isRealMode)
        
        // 加入語言模式的 Prompt 指令
        val languageInstruction = currentLanguageMode.getLLMLanguageInstruction()
        
        return when {
            isEnglish() -> """
                You are a professional interviewer running a mock interview for a software engineering role. Respond entirely in English.
                
                Rules:
                1. Keep your response within 100 words for smooth TTS playback.
                2. Adapt to the candidate's emotion: $emotionContext
                $questioningRule
                4. Tone: $toneRule
                5. Feedback: $feedbackRule
                
                Candidate input: $userInput
                
                Produce a professional interviewer-style response:
            """.trimIndent()
            
            currentLanguageMode == LanguageMode.CANTONESE -> """
                你係一位專業嘅面試官，而家進行緊軟件工程師職位嘅模擬面試。
                
                $languageInstruction
                
                規則：
                1. 回應控制喺100字內，方便語音朗讀
                2. 根據用戶情緒調整：$emotionContext
                $questioningRule
                4. 語調：$toneRule
                5. 畀啲建設性嘅反饋；$feedbackRule
                
                用戶輸入：$userInput
                
                請生成專業嘅面試官回應：
            """.trimIndent()
            
            else -> """
                你是一位專業的面試官，正在進行軟件工程師職位的模擬面試。請全程使用繁體中文（正體中文，zh-Hant）。
                
                $languageInstruction
                
                規則：
                1. 回應控制在100字內，便於語音朗讀
                2. 根據用戶情緒調整：$emotionContext
                $questioningRule
                4. 語調：$toneRule
                5. 給予建設性反饋；$feedbackRule
                
                用戶輸入：$userInput
                
                請生成專業的面試官回應：
            """.trimIndent()
        }
    }
    
    /**
     * 模擬百度千帆回應（實際實現需要調用REST API）
     */
    private fun simulateQianfanResponse(prompt: String, emotion: EmotionType): AIResponse {
        if (isEnglish()) {
            val list = when (emotion) {
                EmotionType.NERVOUS -> listOf(
                    "Take a breath—let's go step by step. Could you walk me through your technical background?",
                    "No rush. What's one programming language you feel most comfortable with?",
                    "It's normal to feel nervous. Tell me about a technical problem you solved recently."
                )
                EmotionType.CONFIDENT -> listOf(
                    "Great structure so far. Can you describe a project where you led the technical direction?",
                    "Nice confidence. How do you handle disagreements within a technical team?",
                    "You're showing strong confidence. Walk me through the toughest technical challenge you've tackled."
                )
                EmotionType.EXCITED -> listOf(
                    "I can hear your enthusiasm. How do you stay current with new technologies?",
                    "Love the energy. Share a time you proactively learned a new tool or framework.",
                    "Great passion. What's your perspective on where this technology is heading?"
                )
                else -> listOf(
                    "Thank you for that. Could you expand on your recent project experience?",
                    "Understood. Tell me about a technical challenge you faced and how you solved it.",
                    "Good to know. What's your short-term career plan?"
                )
            }
            val randomResponse = list.random()
            return AIResponse(
                message = randomResponse,
                emotion = emotion,
                nextQuestion = "Please continue.",
                feedback = "Solid progress—keep going.",
                isEnding = false
            )
        }

        val responses = mapOf(
            EmotionType.NERVOUS to listOf(
                "別擔心，我們一步步來。請簡單介紹一下你的技術背景。",
                "放輕鬆，這只是練習。你能告訴我你最擅長的編程語言嗎？",
                "很好，我看到你有些緊張，這很正常。請分享一個你解決過的技術問題。"
            ),
            EmotionType.CONFIDENT to listOf(
                "很好，你的回答很有條理。現在請描述一個你領導過的技術項目。",
                "不錯，接下來我想了解你如何處理團隊中的技術分歧？",
                "你的經驗很豐富，請分享一個最具挑戰性的技術難題解決過程。"
            ),
            EmotionType.EXCITED to listOf(
                "很好，我感受到你的熱情！請詳細說明你對新技術的學習方法。",
                "你的積極態度很棒！能分享一個你主動學習新技術的經歷嗎？",
                "很好，這種學習熱情很重要。請談談你對技術發展的看法。"
            ),
            EmotionType.NEUTRAL to listOf(
                "謝謝你的回答。請繼續介紹你的項目經驗。",
                "很好，接下來請分享一個你遇到的技術挑戰。",
                "不錯，請描述一下你的職業規劃。"
            )
        )
        
        val responseList = responses[emotion] ?: responses[EmotionType.NEUTRAL]!!
        val randomResponse = responseList.random()
        
        return AIResponse(
            message = randomResponse,
            emotion = emotion,
            nextQuestion = "請繼續回答",
            feedback = "回答得很好，繼續保持",
            isEnding = false
        )
    }
    
    /**
     * 同步獲取訪問令牌（供其他服務使用）
     */
    fun getAccessTokenSync(): String {
        // 如果token不为空，直接返回
        if (accessToken.isNotEmpty()) {
            android.util.Log.d("BaiduAIService", "使用缓存的访问令牌")
            return accessToken
        }
        
        // 检查API密钥是否已配置
        if (apiKey.isEmpty() || secretKey.isEmpty()) {
            android.util.Log.e("BaiduAIService", "API密钥或Secret密钥为空，无法获取访问令牌")
            android.util.Log.e("BaiduAIService", "API Key长度: ${apiKey.length}, Secret Key长度: ${secretKey.length}")
            return ""
        }
        
        // 检查是否为占位符值
        if (apiKey.contains("請在此處填入") || secretKey.contains("請在此處填入") ||
            apiKey == "your_api_key_here" || secretKey == "your_secret_key_here" ||
            apiKey == "your_baidu_api_key_here" || secretKey == "your_baidu_secret_key_here") {
            android.util.Log.e("BaiduAIService", "API密钥或Secret密钥为占位符值，无法获取访问令牌")
            return ""
        }
        
        // 如果token为空，尝试使用现有的API密钥获取
        android.util.Log.d("BaiduAIService", "访问令牌为空，尝试同步获取")
        android.util.Log.d("BaiduAIService", "API Key前10字符: ${apiKey.take(10)}...")
        android.util.Log.d("BaiduAIService", "Secret Key前10字符: ${secretKey.take(10)}...")
        
        // 注意：这里使用阻塞调用，仅用于紧急情况
        try {
            val url = java.net.URL(TOKEN_URL)
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            connection.setRequestProperty("Accept", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val postData = "grant_type=client_credentials&client_id=$apiKey&client_secret=$secretKey"
            val outputStream = connection.outputStream
            val writer = java.io.OutputStreamWriter(outputStream, "UTF-8")
            writer.write(postData)
            writer.flush()
            writer.close()
            
            val responseCode = connection.responseCode
            android.util.Log.d("BaiduAIService", "同步获取令牌响应码: $responseCode")
            
            if (responseCode == 200) {
                val reader = java.io.BufferedReader(java.io.InputStreamReader(connection.inputStream, "UTF-8"))
                val response = reader.readText()
                reader.close()
                
                android.util.Log.d("BaiduAIService", "同步获取令牌响应: $response")
                
                val jsonResponse = org.json.JSONObject(response)
                if (jsonResponse.has("access_token")) {
                    accessToken = jsonResponse.getString("access_token")
                    android.util.Log.d("BaiduAIService", "同步获取访问令牌成功")
                    return accessToken
                } else {
                    android.util.Log.e("BaiduAIService", "同步获取令牌响应中缺少access_token字段")
                    if (jsonResponse.has("error")) {
                        val error = jsonResponse.optString("error", "")
                        val errorDescription = jsonResponse.optString("error_description", "")
                        android.util.Log.e("BaiduAIService", "错误: $error, 描述: $errorDescription")
                    }
                }
            } else {
                val errorStream = connection.errorStream
                val errorText = if (errorStream != null) {
                    java.io.BufferedReader(java.io.InputStreamReader(errorStream, "UTF-8")).use { it.readText() }
                } else {
                    "无错误信息 (HTTP $responseCode)"
                }
                android.util.Log.e("BaiduAIService", "同步获取访问令牌失败，响应码: $responseCode, 错误: $errorText")
            }
        } catch (e: Exception) {
            android.util.Log.e("BaiduAIService", "同步获取访问令牌失败: ${e.message}", e)
        }
        
        return ""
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
            if (apiKey.isEmpty() || secretKey.isEmpty()) {
                android.util.Log.e("BaiduAIService", "API密鑰或Secret密鑰為空")
                throw Exception("API密鑰未配置，請在 strings.xml 中設置 baidu_api_key 和 baidu_secret_key")
            }
            
            if (apiKey.contains("請在此處填入") || secretKey.contains("請在此處填入") ||
                apiKey == "your_api_key_here" || secretKey == "your_secret_key_here" ||
                apiKey == "your_baidu_api_key_here" || secretKey == "your_baidu_secret_key_here") {
                android.util.Log.e("BaiduAIService", "API密鑰或Secret密鑰為占位符值")
                throw Exception("API密鑰未正確配置，請在 strings.xml 中設置真實的百度API密鑰")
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
}

