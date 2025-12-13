# DeepSeek AI 測評分析整合指南

## 📊 概述

本文檔說明如何使用 `AssessmentAnalysisService` 整合 DeepSeek AI 進行測評結果分析。

---

## 🎯 李克特量表評分系統

### 評分規則

MBTI 測評使用 **4 選項李克特量表**：

```
問題：在聚會中，你通常：
選項 A：主動與多人交談，享受熱鬧的氛圍
選項 B：更喜歡與少數人深入交流

用戶選擇：
1. 非常傾向A → 給 E 類型 +3 分
2. 較傾向A   → 給 E 類型 +1 分
3. 較傾向B   → 給 I 類型 +1 分
4. 非常傾向B → 給 I 類型 +3 分
```

### 計分系統

- **共 40 題**，每個維度（E/I, S/N, T/F, J/P）10 題
- **每題最高 3 分**，每個維度最高 30 分
- **轉換為百分比**：原始分數 ÷ 30 × 100 = 0-100%
- **更細緻的測量**：相比傳統二選一，李克特量表能捕捉更微妙的性格特徵

---

## 🚀 使用方式

### 1. 基本使用（僅 MBTI）

```kotlin
import com.youthcareerguide.feature.assessment.service.AssessmentAnalysisService
import com.youthcareerguide.feature.assessment.data.MBTIResult
import com.youthcareerguide.feature.assessment.data.AssessmentResult

// 創建服務實例
val analysisService = AssessmentAnalysisService()

// 假設已經完成 MBTI 測評
val mbtiResult = MBTIResult(
    type = "INTJ",
    eScore = 35,  // 外向 35%
    iScore = 65,  // 內向 65%
    sScore = 42,  // 實感 42%
    nScore = 58,  // 直覺 58%
    tScore = 72,  // 思考 72%
    fScore = 28,  // 情感 28%
    jScore = 78,  // 判斷 78%
    pScore = 22   // 知覺 22%
)

val assessmentResult = AssessmentResult(
    userId = "user123",
    mbtiType = mbtiResult.type,
    mbtiCompleted = true
)

// 構建 AI 分析提示詞
val prompt = analysisService.buildMBTIAnalysisPrompt(
    mbtiResult = mbtiResult,
    assessmentResult = assessmentResult
)

// 發送給 DeepSeek AI（需要整合 DeepSeek API）
// val aiResponse = deepSeekApi.chat(prompt)

// 解析 AI 返回結果
// val analysisResult = analysisService.parseAnalysisResult(aiResponse)
```

---

### 2. 整合 DeepSeek API

```kotlin
import okhttp3.*
import org.json.JSONObject
import org.json.JSONArray

class DeepSeekApiClient(private val apiKey: String) {
    
    private val client = OkHttpClient()
    private val apiUrl = "https://api.deepseek.com/v1/chat/completions"
    
    suspend fun analyzeAssessment(prompt: String): String {
        val requestBody = JSONObject().apply {
            put("model", "deepseek-chat")
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", "你是一個專業的職涯顧問和心理測評專家。")
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.7)
            put("max_tokens", 4000)
        }
        
        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: ""
        
        // 解析 DeepSeek 響應
        val json = JSONObject(responseBody)
        return json.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
    }
}
```

---

### 3. 完整流程示例

```kotlin
class AssessmentViewModel : ViewModel() {
    
    private val analysisService = AssessmentAnalysisService()
    private val deepSeekApi = DeepSeekApiClient("your-api-key")
    
    suspend fun generateMBTIAnalysis(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ): AnalysisResult? {
        return withContext(Dispatchers.IO) {
            try {
                // 1. 構建提示詞
                val prompt = analysisService.buildMBTIAnalysisPrompt(
                    mbtiResult = mbtiResult,
                    assessmentResult = assessmentResult
                )
                
                Log.d("AssessmentViewModel", "📝 AI 提示詞長度: ${prompt.length}")
                
                // 2. 調用 DeepSeek API
                val aiResponse = deepSeekApi.analyzeAssessment(prompt)
                
                Log.d("AssessmentViewModel", "✅ AI 分析完成，響應長度: ${aiResponse.length}")
                
                // 3. 解析結果
                val analysisResult = analysisService.parseAnalysisResult(aiResponse)
                
                if (analysisResult != null) {
                    Log.d("AssessmentViewModel", "🎯 推薦專業數量: ${analysisResult.recommendedMajors.size}")
                }
                
                analysisResult
                
            } catch (e: Exception) {
                Log.e("AssessmentViewModel", "❌ 生成分析失敗", e)
                null
            }
        }
    }
}
```

---

## 📋 AI 響應格式

DeepSeek AI 應返回以下 JSON 格式：

```json
{
    "personalityAnalysis": "你展現出典型的 INTJ 特質，內向得分 65%，說明你傾向從獨處中獲得能量...",
    
    "recommendedMajors": [
        {
            "name": "資訊工程",
            "reason": "你的高思考分數（72%）和直覺特質（58%）非常適合需要邏輯思維和創新的資訊工程領域...",
            "universities": "台大資工、清大資工、交大資工",
            "career": "軟體工程師、系統架構師，起薪 50-70k，5年後可達 100-150k",
            "matchScore": 92
        },
        {
            "name": "電機工程",
            "reason": "你的判斷型特質（78%）和思考傾向適合需要系統化方法的電機工程...",
            "universities": "台大電機、清大電機、成大電機",
            "career": "硬體工程師、IC設計師，起薪 55-75k",
            "matchScore": 88
        }
    ],
    
    "careerPath": {
        "shortTerm": "在大學期間專注於程式設計基礎，參加 ACM 競賽，學習演算法...",
        "midTerm": "畢業後進入科技公司擔任軟體工程師，累積 3-5 年實務經驗...",
        "longTerm": "晉升為技術主管或架構師，或創業成立科技公司..."
    },
    
    "personalAdvice": {
        "skills": ["Python/Java 程式設計", "資料結構與演算法", "系統設計", "團隊溝通"],
        "activities": ["程式設計社團", "黑客松競賽", "開源專案貢獻"],
        "strengths": "利用你的戰略思維和邏輯能力，在技術領域建立專業優勢..."
    }
}
```

---

## 🎨 UI 顯示示例

### 使用 Compose 顯示分析結果

```kotlin
@Composable
fun AssessmentResultScreen(
    mbtiResult: MBTIResult,
    analysisResult: AnalysisResult
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 1. MBTI 類型卡片
        MBTITypeCard(mbtiResult)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 2. 性格分析
        AnalysisCard(
            title = "🧠 性格特點分析",
            content = analysisResult.personalityAnalysis
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 3. 推薦專業
        Text(
            text = "🎓 推薦專業",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        analysisResult.recommendedMajors.forEach { major ->
            RecommendedMajorCard(major)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun MBTITypeCard(result: MBTIResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEC4899).copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "你的 MBTI 類型：${result.type}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 顯示各維度百分比
            DimensionBar("外向 (E)", result.eScore, "內向 (I)", result.iScore)
            DimensionBar("實感 (S)", result.sScore, "直覺 (N)", result.nScore)
            DimensionBar("思考 (T)", result.tScore, "情感 (F)", result.fScore)
            DimensionBar("判斷 (J)", result.jScore, "知覺 (P)", result.pScore)
        }
    }
}

@Composable
fun DimensionBar(
    labelA: String,
    scoreA: Int,
    labelB: String,
    scoreB: Int
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("$labelA $scoreA%", fontSize = 14.sp)
            Text("$labelB $scoreB%", fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        LinearProgressIndicator(
            progress = scoreA / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun RecommendedMajorCard(major: RecommendedMajor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = major.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                // 匹配度分數
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        major.matchScore >= 90 -> Color(0xFF10B981)
                        major.matchScore >= 80 -> Color(0xFF3B82F6)
                        major.matchScore >= 70 -> Color(0xFFF59E0B)
                        else -> Color(0xFF6B7280)
                    }
                ) {
                    Text(
                        text = "${major.matchScore}%",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "推薦理由",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
            Text(text = major.reason)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "適合大學",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
            Text(text = major.universities)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "就業前景",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
            Text(text = major.career)
        }
    }
}
```

---

## ⚙️ 配置建議

### DeepSeek API 參數

```kotlin
{
    "model": "deepseek-chat",
    "temperature": 0.7,      // 創造性（0.0-1.0），建議 0.7
    "max_tokens": 4000,      // 最大輸出長度
    "top_p": 0.95,           // 多樣性控制
    "frequency_penalty": 0.0 // 重複懲罰
}
```

### 錯誤處理

```kotlin
try {
    val analysisResult = generateMBTIAnalysis(mbtiResult, assessmentResult)
    
    if (analysisResult == null) {
        // 顯示錯誤訊息
        showError("AI 分析失敗，請稍後再試")
        
        // 使用本地預設分析
        useFallbackAnalysis(mbtiResult)
    }
    
} catch (e: NetworkException) {
    showError("網路連線失敗")
} catch (e: JsonParseException) {
    showError("AI 響應格式錯誤")
} catch (e: Exception) {
    showError("發生未知錯誤")
}
```

---

## 📊 李克特量表的優勢

相比傳統的二選一 MBTI 測評：

| 特性 | 二選一 | 李克特量表（4選項）|
|------|--------|-------------------|
| **細緻度** | ❌ 非黑即白 | ✅ 可表達傾向程度 |
| **準確性** | ⚠️ 強迫選擇 | ✅ 更接近真實性格 |
| **信度** | 較低 | 較高 |
| **AI 分析** | 資訊有限 | 資訊豐富 |
| **用戶體驗** | 困難選擇 | 更符合直覺 |

### 示例對比

**二選一測評：**
```
問題：你更喜歡...
A. 參加大型聚會
B. 待在家裡

→ 結果：E: 60%, I: 40%（強迫二分）
```

**李克特量表：**
```
問題：你更喜歡...
A. 參加大型聚會
□ 非常傾向A
□ 較傾向A
☑ 較傾向B  ← 用戶選擇
□ 非常傾向B
B. 待在家裡

→ 結果：E: 43%, I: 57%（更細緻的測量）
```

---

## 🔧 進階功能

### 綜合測評分析

當完成多個測評後，可以使用 `buildComprehensiveAnalysisPrompt()` 進行整合分析：

```kotlin
val comprehensivePrompt = analysisService.buildComprehensiveAnalysisPrompt(
    mbtiResult = mbtiResult,
    assessmentResult = assessmentResult.copy(
        hollandCompleted = true,
        hollandType = "RIA",
        intelligenceCompleted = true,
        gamingCompleted = true
    )
)

// 這將生成更豐富的分析，結合：
// - MBTI 性格
// - Holland 興趣碼
// - 多元智能
// - 遊戲技能
```

---

## 📝 注意事項

1. **API Key 安全**：不要將 DeepSeek API Key 硬編碼在代碼中
2. **速率限制**：注意 DeepSeek API 的調用頻率限制
3. **錯誤處理**：務必實現完整的錯誤處理和重試機制
4. **成本控制**：監控 API 使用量，避免超出預算
5. **本地緩存**：將分析結果保存到數據庫，避免重複調用
6. **用戶體驗**：顯示加載進度，讓用戶知道 AI 正在分析中

---

## 🚀 下一步

1. 整合 DeepSeek API
2. 實現結果緩存機制
3. 添加更多測評維度（Holland、多元智能）
4. 優化 UI 顯示
5. 添加分享功能
6. 實現測評歷史追蹤

---

**文檔版本**: 1.0  
**最後更新**: 2025-10-24  
**李克特量表評分系統**: ✅ 已整合


