# 表情識別整合指南

## 概述

本項目已整合 FaceEMR 表情識別功能，可在面試過程中實時分析用戶的面部表情。

## 功能特性

✅ **實時表情檢測**
- 支持 7 種基本表情：生氣、厭惡、恐懼、開心、悲傷、驚訝、中性
- 每 2 秒自動檢測一次
- 最小置信度閾值：40%

✅ **表情數據記錄**
- 自動保存到本地數據庫
- 記錄時間戳、面試階段、當前問題
- 支持歷史數據查詢和統計

✅ **表情分析**
- 主要表情識別
- 積極/消極表情百分比
- 表情穩定性評分

## 使用方法

### 1. 準備模型文件

將訓練好的 TFLite 模型文件放置在：
```
app/src/main/assets/emotion_model.tflite
```

**模型要求：**
- 輸入：48x48 灰度圖像
- 輸出：7 個類別的概率分布
- 格式：TensorFlow Lite (.tflite)

### 2. 在 Activity 中初始化

```kotlin
class InterviewActivity : AppCompatActivity() {
    
    private lateinit var emotionAnalyzer: EmotionAnalyzer
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化表情分析器
        emotionAnalyzer = EmotionAnalyzer(this)
        
        lifecycleScope.launch {
            val success = emotionAnalyzer.initialize()
            if (success) {
                // 開始分析
                emotionAnalyzer.startAnalysis(sessionLogId)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        emotionAnalyzer.release()
    }
}
```

### 3. 分析攝像頭幀

```kotlin
// 從 CameraX 獲取圖像
cameraProvider.bindToLifecycle(
    this,
    cameraSelector,
    preview,
    imageAnalysis // 添加圖像分析用例
)

// 在 ImageAnalysis.Analyzer 中
override fun analyze(image: ImageProxy) {
    val bitmap = image.toBitmap()
    
    emotionAnalyzer.analyzeFrame(bitmap) { result ->
        result?.let {
            // 更新 UI 顯示表情
            runOnUiThread {
                tvEmotion.text = "${it.emotion} (${it.getConfidencePercent()}%)"
            }
        }
    }
    
    image.close()
}
```

### 4. 更新面試狀態

```kotlin
// 更新當前階段
emotionAnalyzer.updateStage("PART1_INTRO")

// 更新當前問題
emotionAnalyzer.updateQuestion("請先自我介紹")
```

### 5. 獲取統計數據

```kotlin
// 獲取表情統計
val stats = emotionAnalyzer.getEmotionStatistics()
// 結果: {"開心": 15, "中性": 10, "驚訝": 5}

// 獲取主要表情
val dominant = emotionAnalyzer.getDominantEmotion()
// 結果: "開心"

// 獲取積極表情百分比
val positive = emotionAnalyzer.getPositiveEmotionPercentage()
// 結果: 66.7

// 獲取表情穩定性評分
val stability = emotionAnalyzer.getEmotionStabilityScore()
// 結果: 85 (0-100)
```

### 6. 查詢歷史數據

```kotlin
lifecycleScope.launch {
    val db = AppDatabase.getDatabase(this@InterviewActivity)
    
    // 獲取所有表情記錄
    db.interviewEmotionDao()
        .getEmotionsByLogId(logId)
        .collect { emotions ->
            // 處理表情數據
        }
    
    // 獲取表情統計
    val statistics = db.interviewEmotionDao()
        .getEmotionStatistics(logId)
    
    // 獲取最近的表情
    val recent = db.interviewEmotionDao()
        .getRecentEmotions(logId, limit = 10)
}
```

## 數據模型

### InterviewEmotion

```kotlin
data class InterviewEmotion(
    val id: String,              // 唯一 ID
    val logId: String,           // 面試記錄 ID
    val emotion: String,         // 表情（中文）
    val emotionEn: String,       // 表情（英文）
    val confidence: Float,       // 置信度 (0-1)
    val timestamp: Long,         // 時間戳
    val stage: String?,          // 面試階段
    val currentQuestion: String? // 當前問題
)
```

### EmotionResult

```kotlin
data class EmotionResult(
    val emotion: String,              // 中文表情名稱
    val emotionEn: String,            // 英文表情名稱
    val confidence: Float,            // 置信度 (0-1)
    val allProbabilities: List<Float>, // 所有表情的概率
    val boundingBox: Rect             // 臉部邊界框
) {
    fun getConfidencePercent(): Int   // 獲取百分比
    fun isPositive(): Boolean         // 是否為積極表情
    fun isNegative(): Boolean         // 是否為消極表情
    fun isNeutral(): Boolean          // 是否為中性表情
}
```

## 性能優化

### 1. 檢測頻率控制

```kotlin
// 降低檢測頻率以節省資源
private var lastDetectionTime = 0L
private val DETECTION_INTERVAL = 2000L // 2 秒

if (System.currentTimeMillis() - lastDetectionTime > DETECTION_INTERVAL) {
    emotionAnalyzer.analyzeFrame(bitmap) { result ->
        // 處理結果
    }
    lastDetectionTime = System.currentTimeMillis()
}
```

### 2. 使用 GPU 加速

```kotlin
// 在 EmotionDetector 中啟用 GPU
val options = Interpreter.Options().apply {
    setNumThreads(4)
    // 如果設備支持，啟用 GPU
    if (CompatibilityList().isDelegateSupportedOnThisDevice) {
        addDelegate(GpuDelegate())
    }
}
```

### 3. 圖像預處理優化

```kotlin
// 降低圖像分辨率
val scaledBitmap = Bitmap.createScaledBitmap(
    original, 
    640, 480, // 降低分辨率
    false
)
```

## 隱私和權限

### 必需權限

```xml
<uses-permission android:name="android.permission.CAMERA" />
```

### 數據隱私

- 表情數據僅存儲在本地數據庫
- 不會上傳到服務器
- 用戶可以刪除歷史記錄

## 故障排除

### 模型加載失敗

**問題**: `表情識別模型加載失敗`

**解決方案**:
1. 確認 `emotion_model.tflite` 文件存在於 `assets` 目錄
2. 檢查文件大小是否正常（通常 1-10MB）
3. 驗證模型格式是否為 TFLite

### 檢測不到臉部

**問題**: 始終返回 `null` 結果

**解決方案**:
1. 確保光線充足
2. 臉部正對攝像頭
3. 調整 `setMinFaceSize()` 參數
4. 檢查攝像頭權限

### 性能問題

**問題**: 應用卡頓或延遲

**解決方案**:
1. 降低檢測頻率（增加 `DETECTION_INTERVAL`）
2. 降低圖像分辨率
3. 啟用 GPU 加速
4. 在後台線程執行分析

## 參考資源

- [FaceEMR GitHub](https://github.com/robi56/FaceEMR)
- [TensorFlow Lite](https://www.tensorflow.org/lite)
- [ML Kit Face Detection](https://developers.google.com/ml-kit/vision/face-detection)
- [FER2013 Dataset](https://www.kaggle.com/datasets/msambare/fer2013)

## 未來改進

- [ ] 支持更多表情類別
- [ ] 實時表情趨勢圖表
- [ ] 表情建議和反饋
- [ ] 多人臉檢測
- [ ] 表情強度分析









