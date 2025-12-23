# 表情評分系統使用指南

## 概述

表情評分系統用於評估面試者的表情專業度。在專業面試中，應試者應該保持**穩定、自信、積極**的表情，避免過多的消極表情（生氣、恐懼、悲傷）。

## 評分標準

### 評分維度（總分 100 分）

1. **表情積極度 (40%)**
   - 積極表情（開心、中性）佔比高 → 高分
   - 消極表情（生氣、恐懼、悲傷）佔比高 → 低分

2. **表情穩定性 (30%)**
   - 表情變化少，保持穩定 → 高分
   - 表情頻繁變化，顯示緊張 → 低分

3. **專業表情佔比 (30%)**
   - 中性和微笑表情多 → 高分
   - 其他表情過多 → 低分

### 表情權重

| 表情 | 權重 | 說明 |
|------|------|------|
| 中性 (Neutral) | +0.9 | 最專業，最理想 |
| 開心 (Happy) | +1.0 | 積極，適合面試 |
| 驚訝 (Surprise) | +0.6 | 適度可以，過多不好 |
| 悲傷 (Sad) | -0.8 | 消極，不適合 |
| 恐懼 (Fear) | -1.0 | 非常消極，顯示緊張 |
| 厭惡 (Disgust) | -0.9 | 消極，不專業 |
| 生氣 (Angry) | -1.2 | 最不適合面試 |

### 評分等級

| 分數範圍 | 等級 | 說明 |
|----------|------|------|
| 85-100 | 優秀 | 表情專業、穩定、積極 |
| 70-84 | 良好 | 表情控制得當 |
| 50-69 | 一般 | 需要改進表情管理 |
| 0-49 | 需改進 | 表情不夠專業 |

## 使用方法

### 1. 面試結束後獲取評分

```kotlin
class InterviewActivity : AppCompatActivity() {
    
    private lateinit var emotionAnalyzer: EmotionAnalyzer
    
    private fun endInterview() {
        // 獲取表情評分
        val emotionScore = emotionAnalyzer.getEmotionScore()
        
        // 顯示評分結果
        showEmotionScore(emotionScore)
        
        // 保存到數據庫
        saveEmotionScoreToDatabase(emotionScore)
    }
    
    private fun showEmotionScore(score: EmotionScorer.EmotionScore) {
        val message = """
            表情評分: ${score.totalScore}/100
            等級: ${score.grade}
            
            詳細分數:
            • 積極度: ${score.positivityScore}/100
            • 穩定性: ${score.stabilityScore}/100
            • 專業度: ${score.professionalismScore}/100
            
            主要表情: ${score.dominantEmotion}
            消極表情次數: ${score.negativeEmotionCount}
            表情變化次數: ${score.emotionChangeCount}
            
            ${score.feedback}
        """.trimIndent()
        
        AlertDialog.Builder(this)
            .setTitle("表情分析報告")
            .setMessage(message)
            .setPositiveButton("確定", null)
            .show()
    }
}
```

### 2. 實時顯示表情評分

```kotlin
// 每隔 10 秒更新一次實時評分
private fun startRealtimeScoring() {
    lifecycleScope.launch {
        while (isActive) {
            delay(10000) // 10 秒
            
            val realtimeScore = emotionAnalyzer.getRealtimeScore(recentCount = 20)
            
            runOnUiThread {
                tvRealtimeScore.text = "當前表情評分: ${realtimeScore.totalScore}/100"
                tvRealtimeGrade.text = realtimeScore.grade
                
                // 根據分數改變顏色
                tvRealtimeScore.setTextColor(Color.parseColor(realtimeScore.getScoreColor()))
            }
        }
    }
}
```

### 3. 整合到面試結果

```kotlin
data class InterviewResult(
    val id: String,
    val userId: String,
    val score: Int,                    // 原有的面試分數
    val emotionScore: Int,             // 新增：表情分數
    val emotionGrade: String,          // 新增：表情等級
    val emotionFeedback: String,       // 新增：表情反饋
    // ... 其他字段
)

private fun calculateFinalScore(
    contentScore: Int,      // 內容分數
    emotionScore: Int       // 表情分數
): Int {
    // 內容佔 70%，表情佔 30%
    return (contentScore * 0.7 + emotionScore * 0.3).toInt()
}
```

### 4. 在 UI 中顯示表情分佈

```kotlin
private fun showEmotionDistribution(score: EmotionScorer.EmotionScore) {
    val percentages = score.getEmotionPercentages()
    
    val chartData = percentages.map { (emotion, percentage) ->
        PieEntry(percentage.toFloat(), emotion)
    }
    
    // 使用 MPAndroidChart 或其他圖表庫顯示
    pieChart.data = PieData(PieDataSet(chartData, "表情分佈"))
}
```

## 評分示例

### 示例 1: 優秀表現 (90分)

```
表情記錄:
- 中性: 45次 (60%)
- 開心: 25次 (33%)
- 驚訝: 5次 (7%)

評分結果:
• 總分: 90/100
• 積極度: 95/100 (幾乎全是積極表情)
• 穩定性: 88/100 (表情變化少)
• 專業度: 93/100 (中性和開心佔93%)
• 等級: 優秀

反饋:
表現優秀！您在面試中保持了專業、自信的表情。
繼續保持這種積極、專業的狀態！
```

### 示例 2: 一般表現 (55分)

```
表情記錄:
- 中性: 20次 (33%)
- 開心: 10次 (17%)
- 悲傷: 15次 (25%)
- 恐懼: 10次 (17%)
- 驚訝: 5次 (8%)

評分結果:
• 總分: 55/100
• 積極度: 45/100 (消極表情過多)
• 穩定性: 62/100 (表情變化較頻繁)
• 專業度: 50/100 (專業表情僅佔50%)
• 等級: 一般

反饋:
表現一般。建議在面試中保持更穩定、積極的表情。

具體建議:
• 減少消極表情（如生氣、恐懼、悲傷），保持微笑和自信
• 消極表情過多（25次），這可能影響面試官的印象
• 增加中性和微笑表情的比例，展現專業形象
```

### 示例 3: 需改進 (35分)

```
表情記錄:
- 恐懼: 25次 (42%)
- 悲傷: 15次 (25%)
- 中性: 10次 (17%)
- 生氣: 8次 (13%)
- 開心: 2次 (3%)

評分結果:
• 總分: 35/100
• 積極度: 20/100 (消極表情佔主導)
• 穩定性: 45/100 (表情變化頻繁)
• 專業度: 20/100 (專業表情僅佔20%)
• 等級: 需改進

反饋:
需要改進。面試中應保持專業、自信的表情。

具體建議:
• 減少消極表情（如生氣、恐懼、悲傷），保持微笑和自信
• 表情變化過於頻繁，建議保持穩定的表情狀態
• 增加中性和微笑表情的比例，展現專業形象
• 消極表情過多（48次），這可能影響面試官的印象
```

## 面試表情建議

### ✅ 推薦表情

1. **中性表情 (Neutral)**
   - 最專業、最穩定
   - 適合聆聽問題和思考時
   - 應佔 50-60%

2. **微笑 (Happy)**
   - 展現自信和友好
   - 適合回答問題和互動時
   - 應佔 30-40%

3. **適度驚訝 (Surprise)**
   - 顯示興趣和好奇
   - 偶爾出現即可
   - 應佔 < 10%

### ❌ 避免表情

1. **恐懼 (Fear)**
   - 顯示緊張和不自信
   - 嚴重影響評分

2. **生氣 (Angry)**
   - 最不專業的表情
   - 絕對要避免

3. **悲傷 (Sad)**
   - 顯示消極態度
   - 影響面試印象

4. **厭惡 (Disgust)**
   - 不專業、不禮貌
   - 應避免

## 提高表情分數的技巧

### 面試前準備

1. **練習微笑**
   - 對著鏡子練習自然的微笑
   - 保持眼神自信

2. **放鬆訓練**
   - 深呼吸減少緊張
   - 積極心理暗示

3. **模擬面試**
   - 錄影觀察自己的表情
   - 改正不良習慣

### 面試中技巧

1. **保持微笑**
   - 進場時微笑問好
   - 回答問題時保持微笑

2. **穩定表情**
   - 避免過度反應
   - 保持專業形象

3. **眼神交流**
   - 自信地看著面試官
   - 避免眼神飄忽

4. **控制緊張**
   - 深呼吸調整狀態
   - 保持積極心態

## API 參考

### EmotionScorer.EmotionScore

```kotlin
data class EmotionScore(
    val totalScore: Int,              // 總分 (0-100)
    val positivityScore: Int,         // 積極度分數
    val stabilityScore: Int,          // 穩定性分數
    val professionalismScore: Int,    // 專業度分數
    val grade: String,                // 等級（中文）
    val gradeEn: String,              // 等級（英文）
    val feedback: String,             // 反饋（中文）
    val feedbackEn: String,           // 反饋（英文）
    val emotionDistribution: Map<String, Int>, // 表情分佈
    val dominantEmotion: String,      // 主要表情
    val negativeEmotionCount: Int,    // 消極表情次數
    val emotionChangeCount: Int       // 表情變化次數
) {
    fun getScoreColor(): String       // 獲取分數顏色
    fun isPassed(): Boolean           // 是否通過（>=60分）
    fun getEmotionPercentages(): Map<String, Double> // 表情百分比
}
```

### 方法

```kotlin
// 獲取最終評分（面試結束後）
val score = emotionAnalyzer.getEmotionScore()

// 獲取實時評分（基於最近 N 個表情）
val realtimeScore = emotionAnalyzer.getRealtimeScore(recentCount = 20)

// 判斷是否通過
if (score.isPassed()) {
    // 表情分數合格
}

// 獲取表情百分比
val percentages = score.getEmotionPercentages()
// 結果: {"中性": 60.0, "開心": 30.0, "驚訝": 10.0}
```

## 注意事項

1. **文化差異**
   - 不同文化對表情的期待可能不同
   - 可根據需要調整權重

2. **個人差異**
   - 有些人天生表情較少
   - 評分應作為參考，不是唯一標準

3. **技術限制**
   - 光線不足可能影響識別
   - 側臉或遮擋可能導致誤判

4. **綜合評估**
   - 表情只是評分的一部分
   - 應結合內容、語言等綜合評估

## 未來改進

- [ ] 支持自定義權重配置
- [ ] 添加表情趨勢分析
- [ ] 提供表情訓練模式
- [ ] 支持多人對比分析
- [ ] 生成詳細的表情報告









