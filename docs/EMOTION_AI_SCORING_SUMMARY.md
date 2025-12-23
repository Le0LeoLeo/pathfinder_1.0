# 表情 AI 評分系統 - 完整總結

## 🎯 核心理念

**在專業面試中，應試者應該保持穩定、自信、積極的表情，避免過多的消極表情。**

表情 AI 評分系統通過分析面試者的面部表情，評估其專業表現，為面試評分提供客觀依據。

## 📊 評分邏輯

### 三大評分維度

```
總分 (100分) = 積極度(40%) + 穩定性(30%) + 專業度(30%)
```

#### 1. 積極度 (40分)
- **定義**: 積極表情 vs 消極表情的比例
- **計算**: 基於表情權重的加權平均
- **理想狀態**: 多開心、中性，少消極

#### 2. 穩定性 (30分)
- **定義**: 表情變化的頻率
- **計算**: 1 - (表情變化次數 / 總檢測次數)
- **理想狀態**: 表情穩定，變化少

#### 3. 專業度 (30分)
- **定義**: 專業表情（中性、開心）的佔比
- **計算**: 專業表情次數 / 總檢測次數
- **理想狀態**: 中性和微笑佔 80%+

### 表情權重表

| 表情 | 英文 | 權重 | 評價 |
|------|------|------|------|
| 中性 | Neutral | +0.9 | ⭐⭐⭐⭐⭐ 最專業 |
| 開心 | Happy | +1.0 | ⭐⭐⭐⭐⭐ 積極友好 |
| 驚訝 | Surprise | +0.6 | ⭐⭐⭐ 適度即可 |
| 悲傷 | Sad | -0.8 | ❌ 消極 |
| 恐懼 | Fear | -1.0 | ❌❌ 緊張 |
| 厭惡 | Disgust | -0.9 | ❌ 不專業 |
| 生氣 | Angry | -1.2 | ❌❌❌ 最差 |

### 評分等級

| 分數 | 等級 | 說明 | 顏色 |
|------|------|------|------|
| 85-100 | 優秀 | 表情專業、穩定、積極 | 🟢 綠色 |
| 70-84 | 良好 | 表情控制得當 | 🟡 淺綠 |
| 50-69 | 一般 | 需要改進表情管理 | 🟠 黃色 |
| 0-49 | 需改進 | 表情不夠專業 | 🔴 紅色 |

## 🏗️ 系統架構

```
┌─────────────────────────────────────────────────────────┐
│                    InterviewActivity                     │
│  (面試主界面 - 整合所有功能)                              │
└────────────────┬────────────────────────────────────────┘
                 │
                 ├─► CameraX (攝像頭預覽)
                 │   └─► ImageAnalysis (圖像分析)
                 │
                 ├─► EmotionAnalyzer (表情分析管理器)
                 │   ├─► EmotionDetector (表情識別)
                 │   │   ├─► ML Kit Face Detection (臉部檢測)
                 │   │   └─► TensorFlow Lite (表情分類)
                 │   │
                 │   ├─► EmotionScorer (表情評分)
                 │   │   └─► 計算積極度、穩定性、專業度
                 │   │
                 │   └─► Database (數據記錄)
                 │       └─► InterviewEmotion (表情記錄表)
                 │
                 └─► UI (實時顯示)
                     ├─► 當前表情
                     ├─► 實時評分
                     └─► 最終報告
```

## 📦 核心組件

### 1. EmotionDetector (表情識別器)
```kotlin
// 功能：檢測圖像中的表情
emotionDetector.detectEmotion(bitmap) { result ->
    // result: EmotionResult(emotion="開心", confidence=0.85)
}
```

### 2. EmotionAnalyzer (表情分析管理器)
```kotlin
// 功能：管理分析流程、記錄數據
emotionAnalyzer.initialize()
emotionAnalyzer.startAnalysis(logId)
emotionAnalyzer.analyzeFrame(bitmap) { result -> }
val score = emotionAnalyzer.getEmotionScore()
```

### 3. EmotionScorer (表情評分器)
```kotlin
// 功能：計算表情評分
val scorer = EmotionScorer()
val score = scorer.calculateEmotionScore(emotions)
// score: EmotionScore(totalScore=85, grade="優秀")
```

### 4. InterviewEmotion (數據模型)
```kotlin
// 功能：存儲表情記錄
data class InterviewEmotion(
    val id: String,
    val logId: String,
    val emotion: String,
    val confidence: Float,
    val timestamp: Long
)
```

## 🔧 使用流程

### 步驟 1: 初始化
```kotlin
val emotionAnalyzer = EmotionAnalyzer(context)
lifecycleScope.launch {
    emotionAnalyzer.initialize()
}
```

### 步驟 2: 開始分析
```kotlin
emotionAnalyzer.startAnalysis(sessionLogId)
emotionAnalyzer.updateStage("PART1_INTRO")
emotionAnalyzer.updateQuestion("請自我介紹")
```

### 步驟 3: 實時分析
```kotlin
// 在 CameraX ImageAnalysis 中
imageAnalysis.setAnalyzer(executor) { imageProxy ->
    val bitmap = imageProxy.toBitmap()
    
    emotionAnalyzer.analyzeFrame(bitmap) { result ->
        // 顯示當前表情
        tvEmotion.text = result?.emotion
    }
    
    imageProxy.close()
}
```

### 步驟 4: 實時評分
```kotlin
lifecycleScope.launch {
    while (isActive) {
        delay(10000) // 每 10 秒
        val score = emotionAnalyzer.getRealtimeScore()
        tvScore.text = "${score.totalScore}/100"
    }
}
```

### 步驟 5: 獲取最終評分
```kotlin
// 面試結束
val finalScore = emotionAnalyzer.getEmotionScore()

// 顯示報告
showEmotionReport(finalScore)

// 整合到總分
val totalScore = contentScore * 0.7 + finalScore.totalScore * 0.3
```

### 步驟 6: 釋放資源
```kotlin
override fun onDestroy() {
    super.onDestroy()
    emotionAnalyzer.release()
}
```

## 📈 評分示例

### 優秀示例 (90分)
```
表情分佈:
├─ 中性: 60% (45次)
├─ 開心: 33% (25次)
└─ 驚訝: 7% (5次)

評分:
├─ 積極度: 95/100 ⭐⭐⭐⭐⭐
├─ 穩定性: 88/100 ⭐⭐⭐⭐
├─ 專業度: 93/100 ⭐⭐⭐⭐⭐
└─ 總分: 90/100 🟢 優秀

反饋: 表現優秀！保持專業、自信的表情。
```

### 一般示例 (55分)
```
表情分佈:
├─ 中性: 33% (20次)
├─ 悲傷: 25% (15次)
├─ 開心: 17% (10次)
├─ 恐懼: 17% (10次)
└─ 驚訝: 8% (5次)

評分:
├─ 積極度: 45/100 ⭐⭐
├─ 穩定性: 62/100 ⭐⭐⭐
├─ 專業度: 50/100 ⭐⭐
└─ 總分: 55/100 🟠 一般

反饋: 建議減少消極表情，保持微笑和自信。
```

## 💡 實際應用

### 1. 實時提示
```kotlin
emotionAnalyzer.analyzeFrame(bitmap) { result ->
    when {
        result?.isNegative() == true -> {
            showHint("⚠ 請保持積極表情")
        }
        result?.isPositive() == true -> {
            showHint("✓ 表情很好！")
        }
    }
}
```

### 2. 綜合評分
```kotlin
// 內容分數 70% + 表情分數 30%
val contentScore = 80
val emotionScore = emotionAnalyzer.getEmotionScore().totalScore
val finalScore = (contentScore * 0.7 + emotionScore * 0.3).toInt()
```

### 3. 詳細報告
```kotlin
val score = emotionAnalyzer.getEmotionScore()

val report = """
    📊 面試評分報告
    
    總分: $finalScore/100
    ├─ 內容分數: $contentScore/100 (70%)
    └─ 表情分數: ${score.totalScore}/100 (30%)
    
    表情詳情:
    ├─ 等級: ${score.grade}
    ├─ 積極度: ${score.positivityScore}/100
    ├─ 穩定性: ${score.stabilityScore}/100
    └─ 專業度: ${score.professionalismScore}/100
    
    ${score.feedback}
""".trimIndent()
```

## 📋 待辦事項

### 必需步驟
- [ ] 下載並放置 `emotion_model.tflite` 到 `app/src/main/assets/`
- [ ] 在 `InterviewActivity` 中整合 `EmotionAnalyzer`
- [ ] 添加 UI 元素顯示實時表情和評分
- [ ] 測試不同光線條件下的識別效果

### 可選優化
- [ ] 添加表情訓練模式
- [ ] 支持自定義評分權重
- [ ] 生成 PDF 格式的詳細報告
- [ ] 添加表情趨勢圖表
- [ ] 支持多人對比分析

## 🎓 面試建議

### ✅ 推薦做法
1. **保持微笑** - 展現自信和友好
2. **穩定表情** - 避免過度反應
3. **眼神交流** - 自信地看著面試官
4. **放鬆心態** - 深呼吸減少緊張

### ❌ 避免做法
1. **頻繁皺眉** - 顯示不滿或困惑
2. **表情僵硬** - 過於緊張
3. **眼神飄忽** - 缺乏自信
4. **過度驚訝** - 顯得不專業

## 📚 相關文檔

- [表情識別整合指南](./EMOTION_RECOGNITION_INTEGRATION.md)
- [表情評分使用指南](./EMOTION_SCORING_GUIDE.md)
- [FaceEMR GitHub](https://github.com/robi56/FaceEMR)

## 🔍 技術細節

### 模型要求
- **格式**: TensorFlow Lite (.tflite)
- **輸入**: 48x48 灰度圖像
- **輸出**: 7 個類別的概率分布
- **大小**: 建議 < 10MB

### 性能優化
- **檢測頻率**: 每 2 秒一次
- **最小置信度**: 40%
- **GPU 加速**: 可選啟用
- **圖像預處理**: 降低分辨率

### 隱私保護
- 表情數據僅存儲在本地
- 不上傳到服務器
- 用戶可刪除歷史記錄

## ✨ 總結

表情 AI 評分系統為面試評估提供了**客觀、量化**的表情分析，幫助應試者了解自己的表情管理能力，並提供具體的改進建議。

**核心優勢**:
- ✅ 客觀評分，減少主觀偏見
- ✅ 實時反饋，及時調整
- ✅ 詳細報告，針對性改進
- ✅ 數據記錄，追蹤進步

**適用場景**:
- 模擬面試練習
- 真實面試評估
- 表情訓練輔助
- 面試表現分析









