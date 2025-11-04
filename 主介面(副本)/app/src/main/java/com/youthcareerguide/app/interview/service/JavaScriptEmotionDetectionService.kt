package com.youthcareerguide.app.interview.service

import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import com.youthcareerguide.app.interview.data.EmotionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * 基於JavaScript模型的情緒檢測服務
 * 使用TensorFlow.js模型進行語音情緒識別
 */
class JavaScriptEmotionDetectionService private constructor(context: Context) {
    
    private val context: Context
    private var webView: WebView? = null
    private var isInitialized = false
    
    init {
        this.context = context.applicationContext
    }
    
    companion object {
        @Volatile
        private var INSTANCE: JavaScriptEmotionDetectionService? = null
        
        fun getInstance(context: Context): JavaScriptEmotionDetectionService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: JavaScriptEmotionDetectionService(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * 初始化WebView和JavaScript環境
     */
    suspend fun initialize(): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            if (isInitialized) {
                return@withContext Result.success(Unit)
            }
            
            webView = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        // 頁面加載完成後初始化TensorFlow.js
                        loadJavaScriptEmotionDetection()
                    }
                }
            }
            
            // 加載HTML頁面來初始化JavaScript環境
            val htmlContent = createEmotionDetectionHTML()
            webView?.loadDataWithBaseURL("file:///android_asset/", htmlContent, "text/html", "UTF-8", null)
            
            isInitialized = true
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("JavaScriptEmotionDetectionService", "初始化失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 創建包含情緒檢測JavaScript代碼的HTML
     */
    private fun createEmotionDetectionHTML(): String {
        return """
        <!DOCTYPE html>
        <html>
        <head>
            <script src="https://cdn.jsdelivr.net/npm/@tensorflow/tfjs@4.10.0/dist/tf.min.js"></script>
            <script src="https://cdn.jsdelivr.net/npm/@tensorflow/tfjs-converter@4.10.0/dist/tf-converter.min.js"></script>
        </head>
        <body>
            <script>
                let emotionModel = null;
                let isModelLoaded = false;
                
                // 情緒標籤映射
                const emotionLabels = ["Talk nonsense", "impatient", "meditation", "nervous", "背景噪音"];
                
                // 加載模型
                async function loadEmotionModel() {
                    try {
                        const modelUrl = 'file:///android_asset/emotion_model/model.json';
                        emotionModel = await tf.loadLayersModel(modelUrl);
                        isModelLoaded = true;
                        console.log('情緒檢測模型加載成功');
                        return true;
                    } catch (error) {
                        console.error('模型加載失敗:', error);
                        return false;
                    }
                }
                
                // 預處理音頻數據
                function preprocessAudio(audioData) {
                    // 將音頻數據轉換為模型所需的格式
                    // 假設輸入是43x232的頻譜圖
                    const inputShape = [1, 43, 232, 1];
                    const tensor = tf.tensor4d(audioData, inputShape);
                    return tensor;
                }
                
                // 檢測情緒
                async function detectEmotion(audioData) {
                    if (!isModelLoaded) {
                        throw new Error('模型未加載');
                    }
                    
                    try {
                        const input = preprocessAudio(audioData);
                        const prediction = emotionModel.predict(input);
                        const probabilities = await prediction.data();
                        
                        // 找到最高概率的情緒
                        let maxIndex = 0;
                        let maxProb = probabilities[0];
                        
                        for (let i = 1; i < probabilities.length; i++) {
                            if (probabilities[i] > maxProb) {
                                maxProb = probabilities[i];
                                maxIndex = i;
                            }
                        }
                        
                        const emotion = emotionLabels[maxIndex];
                        const confidence = maxProb;
                        
                        // 清理tensor
                        input.dispose();
                        prediction.dispose();
                        
                        return {
                            emotion: emotion,
                            confidence: confidence,
                            probabilities: Array.from(probabilities)
                        };
                    } catch (error) {
                        console.error('情緒檢測失敗:', error);
                        throw error;
                    }
                }
                
                // 初始化函數
                async function initialize() {
                    const success = await loadEmotionModel();
                    if (success) {
                        console.log('JavaScript情緒檢測服務初始化成功');
                    } else {
                        console.error('JavaScript情緒檢測服務初始化失敗');
                    }
                }
                
                // 開始初始化
                initialize();
            </script>
        </body>
        </html>
        """.trimIndent()
    }
    
    /**
     * 加載JavaScript情緒檢測代碼
     */
    private fun loadJavaScriptEmotionDetection() {
        webView?.evaluateJavascript("""
            // 確保模型已加載
            if (typeof loadEmotionModel === 'function') {
                loadEmotionModel().then(success => {
                    console.log('模型加載結果:', success);
                });
            }
        """, null)
    }
    
    /**
     * 檢測音頻情緒
     */
    suspend fun detectEmotionFromAudio(audioData: ByteArray): Result<EmotionType> = withContext(Dispatchers.Main) {
        try {
            if (!isInitialized) {
                return@withContext Result.failure(Exception("服務未初始化"))
            }
            
            // 將音頻數據轉換為JavaScript可用的格式
            val audioArray = audioData.map { it.toInt() }.toTypedArray()
            
            val result = suspendCancellableCoroutine<EmotionType> { continuation ->
                webView?.evaluateJavascript("""
                    detectEmotion($audioArray).then(result => {
                        console.log('情緒檢測結果:', result);
                        return result.emotion;
                    }).catch(error => {
                        console.error('情緒檢測錯誤:', error);
                        return 'nervous';
                    });
                """.trimIndent()) { result ->
                    val emotionString = result.replace("\"", "").replace("'", "")
                    val emotionType = mapJavaScriptEmotionToEmotionType(emotionString)
                    continuation.resume(emotionType)
                }
            }
            
            Result.success(result)
        } catch (e: Exception) {
            android.util.Log.e("JavaScriptEmotionDetectionService", "音頻情緒檢測失敗: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 將JavaScript模型的情緒標籤映射到EmotionType
     */
    private fun mapJavaScriptEmotionToEmotionType(emotion: String): EmotionType {
        return when (emotion.lowercase()) {
            "nervous" -> EmotionType.NERVOUS
            "impatient" -> EmotionType.NERVOUS
            "meditation" -> EmotionType.NEUTRAL
            "talk nonsense" -> EmotionType.NEUTRAL
            "背景噪音" -> EmotionType.NEUTRAL
            else -> EmotionType.NEUTRAL
        }
    }
    
    /**
     * 檢測文本情緒（保持原有功能）
     */
    suspend fun detectTextEmotion(text: String): Result<EmotionType> = withContext(Dispatchers.IO) {
        try {
            val emotion = analyzeTextEmotion(text)
            Result.success(emotion)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 分析文本情緒
     */
    private fun analyzeTextEmotion(text: String): EmotionType {
        val confidentKeywords = listOf("我擅長", "我熟悉", "我精通", "我了解", "我確定", "我肯定")
        val nervousKeywords = listOf("我不太", "我不確定", "我可能", "我不太會", "我擔心", "我害怕")
        val excitedKeywords = listOf("我很喜歡", "我熱愛", "我感興趣", "我興奮", "我激動", "我期待")
        
        val lowerText = text.lowercase()
        
        when {
            confidentKeywords.any { lowerText.contains(it) } -> return EmotionType.CONFIDENT
            nervousKeywords.any { lowerText.contains(it) } -> return EmotionType.NERVOUS
            excitedKeywords.any { lowerText.contains(it) } -> return EmotionType.EXCITED
            else -> return EmotionType.NEUTRAL
        }
    }
    
    /**
     * 綜合情緒檢測
     */
    suspend fun detectCombinedEmotion(
        text: String,
        audioData: ByteArray? = null
    ): Result<EmotionType> = withContext(Dispatchers.IO) {
        try {
            // 文本情緒檢測
            val textEmotion = analyzeTextEmotion(text)
            
            // 如果有音頻數據，使用JavaScript模型檢測
            if (audioData != null && isInitialized) {
                val audioEmotionResult = detectEmotionFromAudio(audioData)
                if (audioEmotionResult.isSuccess) {
                    val audioEmotion = audioEmotionResult.getOrNull() ?: textEmotion
                    // 結合文本和音頻情緒，優先考慮音頻結果
                    Result.success(audioEmotion)
                } else {
                    Result.success(textEmotion)
                }
            } else {
                Result.success(textEmotion)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 清理資源
     */
    fun cleanup() {
        webView?.destroy()
        webView = null
        isInitialized = false
    }
}
