# 測評結果畫面使用指南

## 📱 功能概述

這個結果畫面展示：
1. **MBTI 類型** - 大型視覺化顯示，帶有性格維度進度條
2. **AI 分析狀態** - Loading 動畫、成功顯示、錯誤處理
3. **性格分析** - DeepSeek AI 生成的深度性格解析
4. **推薦專業** - 5-8 個專業，帶有排名和匹配度分數
5. **互動功能** - 分享結果、重試分析、返回首頁

---

## 🚀 快速開始

### 1. 在導航中添加結果畫面

```kotlin
// feature/assessment/src/main/java/com/youthcareerguide/feature/assessment/navigation/AssessmentNavigation.kt

sealed class AssessmentRoute(val route: String) {
    object Onboarding : AssessmentRoute("assessment_onboarding")
    object MBTITest : AssessmentRoute("assessment_mbti")
    object Result : AssessmentRoute("assessment_result")
}

@Composable
fun AssessmentNavHost(
    navController: NavHostController,
    startDestination: String = AssessmentRoute.Onboarding.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Onboarding
        composable(AssessmentRoute.Onboarding.route) {
            AssessmentOnboarding(
                onStartAssessment = {
                    navController.navigate(AssessmentRoute.MBTITest.route)
                }
            )
        }
        
        // MBTI 測試
        composable(AssessmentRoute.MBTITest.route) {
            val viewModel: MBTIAssessmentViewModel = viewModel()
            
            MBTIAssessmentScreen(
                viewModel = viewModel,
                onComplete = { mbtiResult ->
                    // 導航到結果畫面，傳遞結果
                    navController.navigate(AssessmentRoute.Result.route)
                }
            )
        }
        
        // 結果畫面 ✨
        composable(AssessmentRoute.Result.route) {
            val viewModel: AssessmentResultViewModel = viewModel()
            
            AssessmentResultScreenContainer(
                viewModel = viewModel,
                onBackToHome = {
                    navController.popBackStack()
                }
            )
        }
    }
}
```

---

### 2. 創建結果畫面容器

```kotlin
// feature/assessment/src/main/java/com/youthcareerguide/feature/assessment/ui/AssessmentResultScreenContainer.kt

@Composable
fun AssessmentResultScreenContainer(
    viewModel: AssessmentResultViewModel = viewModel(),
    onBackToHome: () -> Unit
) {
    // 觀察 UI 狀態
    val uiState by viewModel.uiState.collectAsState()
    
    // 模擬測評結果（實際應用中從導航參數或數據庫獲取）
    val mbtiResult = remember {
        MBTIResult(
            type = "INTJ",
            eScore = 35,
            iScore = 65,
            sScore = 42,
            nScore = 58,
            tScore = 72,
            fScore = 28,
            jScore = 78,
            pScore = 22
        )
    }
    
    val assessmentResult = remember {
        AssessmentResult(
            userId = "user123",
            mbtiType = mbtiResult.type,
            mbtiCompleted = true
        )
    }
    
    // 初次進入時自動開始 AI 分析
    LaunchedEffect(Unit) {
        viewModel.generateMBTIAnalysis(mbtiResult, assessmentResult)
    }
    
    // 根據狀態渲染不同的 UI
    when (val state = uiState) {
        is ResultUiState.Loading -> {
            LoadingScreen()
        }
        
        is ResultUiState.Analyzing -> {
            AssessmentResultScreen(
                mbtiResult = mbtiResult,
                analysisResult = null,
                isAnalyzing = true,
                onBackToHome = onBackToHome
            )
        }
        
        is ResultUiState.Success -> {
            AssessmentResultScreen(
                mbtiResult = state.mbtiResult,
                analysisResult = state.analysisResult,
                isAnalyzing = false,
                onShareResult = { shareResult(state.analysisResult) },
                onBackToHome = onBackToHome
            )
        }
        
        is ResultUiState.Error -> {
            AssessmentResultScreen(
                mbtiResult = mbtiResult,
                analysisResult = null,
                isAnalyzing = false,
                onRetryAnalysis = {
                    viewModel.retryAnalysis(mbtiResult, assessmentResult)
                },
                onBackToHome = onBackToHome
            )
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

fun shareResult(analysisResult: AnalysisResult) {
    // TODO: 實現分享功能
    Log.d("Share", "分享測評結果")
}
```

---

### 3. 從 MBTI 測試畫面導航到結果

```kotlin
// 在 MBTIAssessmentScreen 完成測試後

MBTIAssessmentScreen(
    viewModel = viewModel,
    onComplete = { mbtiResult ->
        // 保存結果到數據庫
        saveAssessmentResult(mbtiResult)
        
        // 導航到結果畫面
        navController.navigate(AssessmentRoute.Result.route) {
            // 可選：移除 MBTI 測試畫面從回退堆疊
            popUpTo(AssessmentRoute.Onboarding.route)
        }
    }
)
```

---

## 🎨 UI 狀態詳解

### 1. Loading（初始載入）

```
┌─────────────────────────┐
│                         │
│    ⟳  載入中...         │
│                         │
└─────────────────────────┘
```

### 2. Analyzing（AI 分析中）

```
┌─────────────────────────────────┐
│  ┌───────────────────────┐      │
│  │   你的 MBTI: INTJ     │      │
│  │   [維度進度條 × 4]    │      │
│  └───────────────────────┘      │
│                                  │
│  ┌───────────────────────┐      │
│  │  🤖 AI 深度分析中...  │      │
│  │  ⟳ 分析性格維度特徵   │      │
│  │  ⟳ 匹配專業領域       │      │
│  │  ⟳ 生成職涯建議       │      │
│  └───────────────────────┘      │
└─────────────────────────────────┘
```

### 3. Success（分析成功）

```
┌─────────────────────────────────┐
│  ┌───────────────────────┐      │
│  │   你的 MBTI: INTJ     │      │
│  │   E: 35% ━━━ I: 65%   │      │
│  │   S: 42% ━━━ N: 58%   │      │
│  │   T: 72% ━━━ F: 28%   │      │
│  │   J: 78% ━━━ P: 22%   │      │
│  └───────────────────────┘      │
│                                  │
│  🧠 AI 深度分析報告              │
│                                  │
│  ┌───────────────────────┐      │
│  │ 🧠 性格特點分析       │      │
│  │ 你展現出典型的 INTJ...│      │
│  └───────────────────────┘      │
│                                  │
│  🎓 推薦專業領域                 │
│                                  │
│  ┌───────────────────────┐      │
│  │ Top 1    ⭐ 92%       │      │
│  │ 資訊工程              │      │
│  │ 推薦理由：...         │      │
│  │ 適合大學：台大、清大...│      │
│  │ 就業前景：...         │      │
│  └───────────────────────┘      │
│                                  │
│  [更多推薦專業...]              │
└─────────────────────────────────┘
```

### 4. Error（分析失敗）

```
┌─────────────────────────────────┐
│  ┌───────────────────────┐      │
│  │   你的 MBTI: INTJ     │      │
│  │   [維度進度條 × 4]    │      │
│  └───────────────────────┘      │
│                                  │
│  ┌───────────────────────┐      │
│  │   ⚠️ AI 分析失敗      │      │
│  │  無法連接到服務       │      │
│  │  [🔄 重試分析]        │      │
│  └───────────────────────┘      │
└─────────────────────────────────┘
```

---

## 📊 完整流程示例

### 場景：用戶完成 MBTI 測試後查看結果

```kotlin
// 1. 用戶在 MBTIAssessmentScreen 完成所有 40 題
class MBTIAssessmentViewModel : ViewModel() {
    fun submitAnswer(questionIndex: Int, selectedOption: Int) {
        // ... 記錄答案
        
        if (questionIndex == 39) {
            // 最後一題，計算結果
            val mbtiResult = MBTIResult.calculate(answers)
            
            // 觸發完成回調
            _completionEvent.emit(mbtiResult)
        }
    }
}

// 2. 導航到結果畫面
navController.navigate(AssessmentRoute.Result.route)

// 3. AssessmentResultViewModel 自動開始 AI 分析
LaunchedEffect(Unit) {
    viewModel.generateMBTIAnalysis(mbtiResult, assessmentResult)
}

// 4. ViewModel 調用 DeepSeek API
viewModelScope.launch {
    _uiState.value = ResultUiState.Analyzing  // ← UI 顯示 Loading
    
    val prompt = analysisService.buildMBTIAnalysisPrompt(...)
    val aiResponse = callDeepSeekAPI(prompt)  // ← 實際 API 調用（3-10秒）
    val analysisResult = analysisService.parseAnalysisResult(aiResponse)
    
    _uiState.value = ResultUiState.Success(mbtiResult, analysisResult)  // ← 顯示結果
}

// 5. UI 自動更新，顯示 AI 分析結果
AssessmentResultScreen(
    mbtiResult = ...,
    analysisResult = ...,  // ← 包含性格分析 + 推薦專業
    isAnalyzing = false
)
```

---

## 🔧 自定義配置

### 修改 AI 分析提示詞

```kotlin
// 在 AssessmentAnalysisService.kt 中修改

fun buildMBTIAnalysisPrompt(...): String {
    return """
你是一個專業的職涯顧問...

【自定義部分】
- 增加特定領域的分析（例如：創業適性）
- 調整推薦專業數量（預設 5-8 個）
- 加入台灣本地化內容（大學、薪資）

請用繁體中文...
    """.trimIndent()
}
```

### 調整 UI 樣式

```kotlin
// 修改主題色
DimensionProgressBar(
    labelA = "外向 (E)",
    scoreA = result.eScore,
    labelB = "內向 (I)",
    scoreB = result.iScore,
    colorA = Color(0xFF3B82F6),  // ← 修改顏色
    colorB = Color(0xFF8B5CF6)
)

// 調整卡片圓角
Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp)  // ← 修改圓角
)
```

### 添加分享功能

```kotlin
fun shareResult(context: Context, analysisResult: AnalysisResult) {
    val shareText = buildString {
        appendLine("我的 MBTI 測評結果 🎯")
        appendLine()
        appendLine("性格類型：${analysisResult.mbtiResult.type}")
        appendLine()
        appendLine("推薦專業：")
        analysisResult.recommendedMajors.take(3).forEach { major ->
            appendLine("• ${major.name}（匹配度 ${major.matchScore}%）")
        }
        appendLine()
        appendLine("來測測你的性格吧！")
    }
    
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    
    context.startActivity(Intent.createChooser(intent, "分享測評結果"))
}
```

---

## 🔌 整合真實 DeepSeek API

### 1. 添加依賴

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
}
```

### 2. 創建 API 客戶端

```kotlin
// feature/assessment/src/main/java/com/youthcareerguide/feature/assessment/api/DeepSeekApiClient.kt

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class DeepSeekApiClient(private val apiKey: String) {
    
    private val client = OkHttpClient()
    private val apiUrl = "https://api.deepseek.com/v1/chat/completions"
    
    suspend fun chat(prompt: String): String = withContext(Dispatchers.IO) {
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
        
        if (!response.isSuccessful) {
            throw Exception("API 調用失敗: ${response.code}")
        }
        
        val responseBody = response.body?.string() 
            ?: throw Exception("響應為空")
        
        val json = JSONObject(responseBody)
        json.getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
    }
}
```

### 3. 在 ViewModel 中使用

```kotlin
class AssessmentResultViewModel(
    private val apiKey: String  // 從安全存儲中獲取
) : ViewModel() {
    
    private val deepSeekClient = DeepSeekApiClient(apiKey)
    
    private suspend fun callDeepSeekAPI(prompt: String): String {
        return deepSeekClient.chat(prompt)
    }
}
```

---

## 📝 注意事項

### 1. API Key 安全性

```kotlin
// ❌ 不要這樣做
const val API_KEY = "sk-xxxxx"  // 硬編碼在代碼中

// ✅ 應該這樣做
// 1. 存儲在本地加密的 SharedPreferences
// 2. 或從後端服務器獲取
// 3. 使用 Android Keystore 加密
```

### 2. 錯誤處理

```kotlin
viewModelScope.launch {
    try {
        val aiResponse = callDeepSeekAPI(prompt)
        // ...
    } catch (e: IOException) {
        _uiState.value = ResultUiState.Error("網路連線失敗")
    } catch (e: Exception) {
        _uiState.value = ResultUiState.Error("AI 分析失敗：${e.message}")
    }
}
```

### 3. 成本控制

```kotlin
// 緩存 AI 分析結果，避免重複調用
val cachedAnalysis = database.getAnalysis(userId, mbtiType)
if (cachedAnalysis != null && !cachedAnalysis.isExpired()) {
    _uiState.value = ResultUiState.Success(mbtiResult, cachedAnalysis)
    return
}

// 否則才調用 API
val aiResponse = callDeepSeekAPI(prompt)
database.saveAnalysis(userId, mbtiType, aiResponse)
```

---

## 🎯 最佳實踐

1. **漸進式載入**：先顯示 MBTI 結果，再顯示 AI 分析
2. **錯誤重試**：提供明確的重試按鈕和錯誤訊息
3. **離線支持**：緩存歷史分析結果
4. **性能優化**：使用 LazyColumn 處理長列表
5. **無障礙**：添加適當的 contentDescription

---

## 📚 相關文檔

- [AssessmentAnalysisService.kt](../service/AssessmentAnalysisService.kt) - AI 分析服務
- [AssessmentResultScreen.kt](../ui/AssessmentResultScreen.kt) - UI 組件
- [AssessmentResultViewModel.kt](../viewmodel/AssessmentResultViewModel.kt) - 狀態管理
- [DeepSeek_AI_Integration.md](./DeepSeek_AI_Integration.md) - AI 整合詳細文檔

---

**版本**: 1.0  
**最後更新**: 2025-10-24


