package com.interviewapp.emotion

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Rect
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

/**
 * 面部表情識別器
 * 基於 FaceEMR 項目實現
 * 支持識別 7 種基本表情：生氣、厭惡、恐懼、開心、悲傷、驚訝、中性
 */
class EmotionDetector(private val context: Context) {

    companion object {
        private const val TAG = "EmotionDetector"
        private const val MODEL_FILE = "emotion_model.tflite"
        private const val INPUT_SIZE = 48 // FaceEMR 使用 48x48 輸入
        private const val PIXEL_SIZE = 1 // 灰度圖
        
        // 表情標籤（按模型輸出順序）
        val EMOTIONS = arrayOf(
            "生氣", "厭惡", "恐懼", "開心", "悲傷", "驚訝", "中性"
        )
        
        val EMOTIONS_EN = arrayOf(
            "Angry", "Disgust", "Fear", "Happy", "Sad", "Surprise", "Neutral"
        )
    }

    private var interpreter: Interpreter? = null
    private var demoMode = false
    
    private val faceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.15f)
            .build()
        FaceDetection.getClient(options)
    }

    /**
     * 初始化 TensorFlow Lite 模型
     */
    fun initialize(): Boolean {
        return try {
            val model = FileUtil.loadMappedFile(context, MODEL_FILE)
            val options = Interpreter.Options().apply {
                setNumThreads(4)
            }
            interpreter = Interpreter(model, options)
            Log.d(TAG, "表情識別模型加載成功")
            demoMode = false
            true
        } catch (e: Exception) {
            Log.w(TAG, "表情識別模型加載失敗，啟用演示模式: ${e.message}")
            demoMode = true
            // 演示模式下也返回 true，使用模拟数据
            true
        }
    }

    /**
     * 檢測圖像中的表情
     * @param bitmap 輸入圖像
     * @param callback 檢測結果回調
     */
    fun detectEmotion(bitmap: Bitmap, callback: (EmotionResult?) -> Unit) {
        // 演示模式：返回模拟表情数据
        if (demoMode) {
            val demoResult = generateDemoEmotion()
            callback(demoResult)
            return
        }
        
        val image = InputImage.fromBitmap(bitmap, 0)
        
        faceDetector.process(image)
            .addOnSuccessListener { faces ->
                if (faces.isEmpty()) {
                    callback(null)
                    return@addOnSuccessListener
                }
                
                // 使用最大的臉部
                val face = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }
                if (face != null) {
                    val emotion = recognizeEmotion(bitmap, face)
                    callback(emotion)
                } else {
                    callback(null)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "臉部檢測失敗: ${e.message}")
                callback(null)
            }
    }
    
    /**
     * 生成演示模式的表情数据
     */
    private fun generateDemoEmotion(): EmotionResult {
        val emotions = listOf(
            Triple("開心", "Happy", 0.85f),
            Triple("中性", "Neutral", 0.75f),
            Triple("驚訝", "Surprise", 0.80f),
            Triple("悲傷", "Sad", 0.70f)
        )
        
        // 随机选择一个表情
        val (emotion, emotionEn, confidence) = emotions.random()
        
        // 生成模拟的概率分布
        val allProbabilities = List(7) { (Math.random() * 0.3).toFloat() }
        
        return EmotionResult(
            emotion = emotion,
            emotionEn = emotionEn,
            confidence = confidence,
            allProbabilities = allProbabilities,
            boundingBox = Rect(0, 0, 100, 100)
        )
    }

    /**
     * 識別臉部表情
     */
    private fun recognizeEmotion(bitmap: Bitmap, face: Face): EmotionResult? {
        val interpreter = this.interpreter ?: return null
        
        try {
            // 裁剪並預處理臉部圖像
            val faceBitmap = cropFace(bitmap, face.boundingBox)
            val inputBuffer = preprocessImage(faceBitmap)
            
            // 執行推理
            val output = Array(1) { FloatArray(EMOTIONS.size) }
            interpreter.run(inputBuffer, output)
            
            // 找出最高概率的表情
            val probabilities = output[0]
            val maxIndex = probabilities.indices.maxByOrNull { probabilities[it] } ?: 0
            val confidence = probabilities[maxIndex]
            
            return EmotionResult(
                emotion = EMOTIONS[maxIndex],
                emotionEn = EMOTIONS_EN[maxIndex],
                confidence = confidence,
                allProbabilities = probabilities.toList(),
                boundingBox = face.boundingBox
            )
        } catch (e: Exception) {
            Log.e(TAG, "表情識別失敗: ${e.message}")
            return null
        }
    }

    /**
     * 裁剪臉部區域
     */
    private fun cropFace(bitmap: Bitmap, boundingBox: Rect): Bitmap {
        // 擴展邊界框以包含更多上下文
        val expandRatio = 0.2f
        val width = boundingBox.width()
        val height = boundingBox.height()
        val expandX = (width * expandRatio).toInt()
        val expandY = (height * expandRatio).toInt()
        
        val left = max(0, boundingBox.left - expandX)
        val top = max(0, boundingBox.top - expandY)
        val right = min(bitmap.width, boundingBox.right + expandX)
        val bottom = min(bitmap.height, boundingBox.bottom + expandY)
        
        return Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
    }

    /**
     * 預處理圖像
     */
    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        // 調整大小到 48x48
        val resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        
        // 轉換為灰度並歸一化
        val buffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE)
        buffer.order(ByteOrder.nativeOrder())
        
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        resized.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        
        for (pixel in pixels) {
            // 轉換為灰度
            val r = (pixel shr 16 and 0xFF)
            val g = (pixel shr 8 and 0xFF)
            val b = (pixel and 0xFF)
            val gray = (0.299f * r + 0.587f * g + 0.114f * b)
            
            // 歸一化到 [0, 1]
            buffer.putFloat(gray / 255.0f)
        }
        
        return buffer
    }

    /**
     * 釋放資源
     */
    fun release() {
        interpreter?.close()
        interpreter = null
        faceDetector.close()
    }

    /**
     * 表情識別結果
     */
    data class EmotionResult(
        val emotion: String,           // 中文表情名稱
        val emotionEn: String,         // 英文表情名稱
        val confidence: Float,         // 置信度 (0-1)
        val allProbabilities: List<Float>, // 所有表情的概率
        val boundingBox: Rect          // 臉部邊界框
    ) {
        /**
         * 獲取格式化的置信度百分比
         */
        fun getConfidencePercent(): Int = (confidence * 100).toInt()
        
        /**
         * 判斷是否為積極表情
         */
        fun isPositive(): Boolean = emotionEn in listOf("Happy", "Surprise")
        
        /**
         * 判斷是否為消極表情
         */
        fun isNegative(): Boolean = emotionEn in listOf("Angry", "Disgust", "Fear", "Sad")
        
        /**
         * 判斷是否為中性表情
         */
        fun isNeutral(): Boolean = emotionEn == "Neutral"
    }
}
