# 澳門升學AI諮詢系統 - 完整導入指南

> **來源**: D:\android\  
> **目標**: D:\APP_CPA\主介面\  
> **系統**: 基於DeepSeek API的智能升學諮詢系統（包含MBTI測評、Holland RIASEC職業興趣測試）

---

## 📦 系統概覽

### 核心功能
1. **智能問答系統** (`IntelligentQAService`)  
   - 基於DeepSeek API的澳門升學諮詢
   - 提供個性化升學建議
   - 自動探索性問題生成

2. **專業選擇服務** (`MajorSelectionService`)  
   - Holland RIASEC 60題測試
   - 專業匹配推薦
   - 就業前景分析

3. **人格測試服務** (`PersonalityQuizService`)  
   - MBTI 16型人格測試
   - 學習風格分析
   - 專業適配度評估

4. **本地問答管理** (`LocalQAManager`)  
   - 本地QA數據庫
   - 多種匹配模式（精確、關鍵詞、模糊、正則）

### 技術棧
- **前端**: Kotlin + Jetpack Compose + Room Database
- **後端**: Python 3.8+ + Flask + DeepSeek API
- **數據**: JSON + Room SQLite
- **AI**: DeepSeek Chat API

---

## 📁 文件結構

```
D:\android\
├── app\src\main\java\com\macau\university\chatbot\
│   ├── service\                         # 核心服務層
│   │   ├── IntelligentQAService.kt     # ✅ 智能問答服務
│   │   ├── MajorSelectionService.kt    # ✅ 專業選擇服務
│   │   ├── PersonalityQuizService.kt   # ✅ 人格測試服務
│   │   ├── LocalQAManager.kt           # ✅ 本地QA管理
│   │   ├── PriorityResponseService.kt  # ✅ 優先級響應服務
│   │   └── QATemplateInitializer.kt    # ✅ QA模板初始化
│   │
│   ├── data\                            # 數據層
│   │   ├── AppDatabase.kt              # ✅ Room數據庫
│   │   ├── ChatMessage.kt              # ✅ 聊天消息實體
│   │   ├── LocalQADatabase.kt          # ✅ 本地QA實體
│   │   ├── Major.kt                     # ✅ 專業數據實體
│   │   ├── UserProfile.kt               # ✅ 用戶檔案實體
│   │   ├── MajorSelection.kt            # ✅ 專業選擇實體
│   │   └── model\
│   │       ├── DeepSeekModels.kt       # ✅ DeepSeek API模型
│   │       └── ChatRecord.kt           # ✅ 聊天記錄模型
│   │
│   ├── network\                         # 網絡層
│   │   └── DeepSeekApiService.kt       # ✅ DeepSeek API接口
│   │
│   ├── utils\                           # 工具層
│   │   ├── TextCleaner.kt              # ✅ 文本清理工具
│   │   ├── TextFormatter.kt             # ✅ 文本格式化工具
│   │   ├── InitializationHelper.kt     # 初始化助手
│   │   └── MacauEducationQATemplatesSimplified.kt  # QA模板
│   │
│   ├── ui\                              # UI層
│   │   ├── screens\
│   │   │   ├── ChatScreen.kt           # 聊天界面
│   │   │   ├── MajorSelectionScreen.kt # 專業選擇界面
│   │   │   └── QATestScreen.kt         # QA測試界面
│   │   ├── components\
│   │   │   ├── ChatInput.kt            # 聊天輸入組件
│   │   │   ├── ChatMessage.kt          # 聊天消息組件
│   │   │   └── QuickActions.kt         # 快捷操作組件
│   │   └── theme\
│   │       ├── Color.kt                 # 顏色主題
│   │       ├── Theme.kt                 # 主題配置
│   │       └── Type.kt                  # 字體配置
│   │
│   ├── viewmodel\                       # ViewModel層
│   │   ├── ChatViewModel.kt            # 聊天ViewModel
│   │   ├── MajorSelectionViewModel.kt   # 專業選擇ViewModel
│   │   └── ChatViewModelFactory.kt     # ViewModel工廠
│   │
│   └── di\                              # 依賴注入
│       └── AppModule.kt                 # Hilt/DI模塊
│
├── backend\                             # Python後端系統
│   ├── holland_personality_quiz_system.py      # ✅ Holland測試系統
│   ├── macau_education_qa_system.py            # ✅ 澳門升學QA系統
│   ├── personality_quiz_system.py              # ✅ 人格測試系統
│   ├── text_cleaner.py                         # ✅ 文本清理器
│   ├── config.json                             # ✅ 配置文件
│   ├── requirements.txt                        # ✅ Python依賴
│   ├── holland_riasec_majors_database.json     # ✅ Holland專業數據庫
│   └── templates\                              # Flask模板
│       ├── index.html
│       └── quiz.html
│
└── assets\                              # 資源文件
    ├── major_selection_data.json        # ✅ 專業選擇數據
    ├── holland_riasec_quiz.json         # ✅ Holland測試題目
    └── holland_riasec_majors.json       # ✅ Holland專業對照表
```

---

## 🚀 快速導入步驟

### 步驟 1: 創建目標目錄結構

在目標app中創建AI系統包結構：

```
D:\APP_CPA\主介面\app\src\main\java\com\youthcareerguide\app\ai\chatbot\
├── service\
├── data\
│   └── model\
├── network\
├── utils\
├── ui\
│   ├── screens\
│   ├── components\
│   └── theme\
├── viewmodel\
└── di\
```

### 步驟 2: 批量復制Kotlin文件

**方式A: 使用提供的PowerShell腳本**（推薦）

```powershell
# 運行批量導入腳本
.\AI系統批量導入腳本.ps1
```

**方式B: 手動復制**

將以下文件從源目錄復制到目標目錄，並修改包名：
- 原包名: `com.macau.university.chatbot`
- 新包名: `com.youthcareerguide.app.ai.chatbot`

### 步驟 3: 復制後端Python系統

```bash
# 創建後端目錄
mkdir D:\APP_CPA\主介面\backend

# 復制所有Python文件和配置
cp -r D:\android\backend\* D:\APP_CPA\主介面\backend\
```

### 步驟 4: 復制數據文件到 assets

```bash
# 復制到 Android assets 目錄
cp D:\android\backend\holland_riasec_majors_database.json D:\APP_CPA\主介面\app\src\main\assets\
cp D:\android\backend\major_selection_data.json D:\APP_CPA\主介面\app\src\main\assets\
```

### 步驟 5: 更新 build.gradle 依賴

在 `app/build.gradle` 中添加：

```gradle
dependencies {
    // Room 數據庫
    implementation "androidx.room:room-runtime:2.6.0"
    implementation "androidx.room:room-ktx:2.6.0"
    kapt "androidx.room:room-compiler:2.6.0"
    
    // Retrofit + OkHttp (DeepSeek API)
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.11.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.11.0'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3'
    
    // Compose (如果使用UI組件)
    implementation "androidx.compose.ui:ui:1.5.4"
    implementation "androidx.compose.material3:material3:1.1.2"
    implementation "androidx.compose.ui:ui-tooling-preview:1.5.4"
    
    // Lifecycle
    implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2"
    implementation "androidx.lifecycle:lifecycle-runtime-ktx:2.6.2"
    
    // JSON 處理
    implementation 'com.google.code.gson:gson:2.10.1'
    
    // Hilt 依賴注入 (可選)
    implementation "com.google.dagger:hilt-android:2.48"
    kapt "com.google.dagger:hilt-compiler:2.48"
}
```

### 步驟 6: 配置 DeepSeek API Key

有兩種方式配置API Key：

**方式A: 直接在代碼中配置**（測試用）

編輯 `network/DeepSeekApiService.kt`:
```kotlin
@Headers(
    "Content-Type: application/json",
    "Authorization: Bearer YOUR_DEEPSEEK_API_KEY_HERE"
)
```

**方式B: 使用 BuildConfig**（推薦）

在 `app/build.gradle`:
```gradle
android {
    defaultConfig {
        buildConfigField "String", "DEEPSEEK_API_KEY", "\"sk-your-api-key-here\""
    }
}
```

然後在代碼中使用:
```kotlin
"Authorization: Bearer ${BuildConfig.DEEPSEEK_API_KEY}"
```

---

## 📝 關鍵文件說明

### 1. DeepSeek API 配置

**文件**: `backend/config.json`

```json
{
  "deepseek_api_key": "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce",
  "deepseek_base_url": "https://api.deepseek.com",
  "model": "deepseek-chat"
}
```

**重要**: 請將API Key替換為您自己的密鑰！

### 2. Room 數據庫初始化

**文件**: `data/AppDatabase.kt`

包含以下表：
- `chat_messages` - 聊天記錄
- `majors` - 專業數據
- `user_profiles` - 用戶檔案
- `local_qa` - 本地問答
- `major_selection` - 專業選擇數據
- `major_preference_profile` - 用戶偏好檔案

### 3. AI服務初始化

在 Application 類中初始化：

```kotlin
class YourApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // 初始化數據庫
        val database = AppDatabase.getDatabase(this)
        
        // 初始化DeepSeek API服務
        val apiService = RetrofitClient.getDeepSeekApiService()
        
        // 初始化本地QA管理器
        val localQAManager = LocalQAManager(database.localQADao())
        
        // 初始化智能QA服務
        val intelligentQAService = IntelligentQAService(
            apiService = apiService,
            localQAManager = localQAManager
        )
        
        // 初始化專業選擇服務
        val majorSelectionService = MajorSelectionService(
            database = database,
            deepSeekApiService = apiService,
            context = this
        )
    }
}
```

---

## 🔧 集成到現有App

### 方式 1: 作為獨立模塊

創建新的Activity/Fragment使用AI功能：

```kotlin
class AIConsultationActivity : ComponentActivity() {
    private lateinit var intelligentQAService: IntelligentQAService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化服務
        val database = AppDatabase.getDatabase(this)
        val apiService = RetrofitClient.getDeepSeekApiService()
        val localQAManager = LocalQAManager(database.localQADao())
        intelligentQAService = IntelligentQAService(apiService, localQAManager)
        
        // 使用Compose UI
        setContent {
            ChatScreen(intelligentQAService)
        }
    }
}
```

### 方式 2: 嵌入到現有界面

在現有Fragment/Activity中調用：

```kotlin
// 獲取AI回應
lifecycleScope.launch {
    val response = intelligentQAService.generateIntelligentResponse("我想了解澳門升學")
    // 顯示回應
    textView.text = response
}
```

---

## 🎯 使用示例

### 示例 1: 智能問答

```kotlin
// 初始化服務
val intelligentQAService = IntelligentQAService(apiService, localQAManager)

// 發送問題
lifecycleScope.launch {
    val response = intelligentQAService.generateIntelligentResponse(
        "我TME英文很好，想讀商科，有什麼推薦？"
    )
    println(response)
}
```

**預期輸出**:
```
TME英文強很適合商科！我為您推薦幾個方向：

1. UM金融學
   • 2025聯招商業行政法律錄取1人
   • 直接對接澳門金融業
   • 英文優勢明顯

2. 人大經濟類（保送）
   • 2024年錄取20人
   • 內地頂尖商科
   • 回澳就業優勢

我想進一步了解：
• 你對金融還是管理更感興趣？
• 有考慮內地保送嗎？
```

### 示例 2: Holland RIASEC 測試

```kotlin
// 初始化專業選擇服務
val majorSelectionService = MajorSelectionService(database, apiService, context)

// 開始測試
lifecycleScope.launch {
    // 獲取第一批題目
    val batch1 = majorSelectionService.startRIASECTest()
    println(batch1)
    
    // 提交第一批答案（假設用戶回答了）
    val batch2 = majorSelectionService.processBatchAnswer("4 5 3 2 1 4 5 3 4 2")
    println(batch2)
    
    // ... 繼續6批測試
    
    // 最終會自動生成報告
}
```

### 示例 3: MBTI人格測試

```kotlin
val personalityQuizService = PersonalityQuizService()

// 開始測試
personalityQuizService.startQuiz()

// 監聽進度
personalityQuizService.progress.collect { progress ->
    println("進度: ${progress.current}/${progress.total}")
}

// 回答問題
personalityQuizService.answerQuestion("background", "high2")

// 獲取結果
personalityQuizService.quizState.collect { state ->
    when (state) {
        is QuizState.Completed -> {
            val result = state.result
            println("人格類型: ${result.personality.code}")
            println("推薦專業: ${result.matchedMajors}")
        }
    }
}
```

---

## ⚙️ Python後端部署（可選）

如果需要使用Python後端系統：

### 1. 安裝Python依賴

```bash
cd D:\APP_CPA\主介面\backend
pip install -r requirements.txt
```

### 2. 配置API Key

編輯 `backend/config.json`:
```json
{
  "deepseek_api_key": "你的API密鑰"
}
```

### 3. 啟動服務

```bash
python macau_education_qa_system.py
```

服務將運行在: `http://localhost:5000`

### 4. Android端調用

```kotlin
// 配置Retrofit指向Python後端
val retrofit = Retrofit.Builder()
    .baseUrl("http://localhost:5000/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()
```

---

## 🧪 測試清單

導入完成後，請按以下清單測試：

- [ ] 編譯通過（無Gradle錯誤）
- [ ] Room數據庫正常創建
- [ ] DeepSeek API連接成功
- [ ] 智能問答功能正常
- [ ] Holland測試60題完整顯示
- [ ] MBTI測試10題完整顯示
- [ ] 專業推薦結果正確
- [ ] 本地QA數據庫查詢正常
- [ ] UI界面正常顯示

---

## 🐛 常見問題

### Q1: 編譯錯誤 "Unresolved reference"
**A**: 確保所有依賴已添加到 `build.gradle`，並執行 `Sync Now`

### Q2: Room數據庫遷移錯誤
**A**: 清除app數據或使用 `.fallbackToDestructiveMigration()`

### Q3: DeepSeek API調用失敗 403
**A**: 檢查API Key是否正確，確認DeepSeek賬戶餘額

### Q4: Holland測試題目加載失敗
**A**: 確認 `holland_riasec_quiz.json` 已復制到 `assets` 目錄

### Q5: Python後端無法啟動
**A**: 檢查Python版本（需要3.8+），確認所有依賴已安裝

---

## 📞 技術支持

### 相關文檔
- **架構說明**: `🎯API優先+數據庫整合架構.md` (源目錄)
- **測試指南**: `🚀快速測試指南.md` (源目錄)
- **Holland測試**: `霍蘭德測試_README.md` (源目錄)

### API文檔
- **DeepSeek API**: https://platform.deepseek.com/docs
- **Room Database**: https://developer.android.com/training/data-storage/room

---

## ✅ 導入完成檢查

導入完成後，您應該具備以下功能：

✅ **智能升學諮詢**  
   - 基於DeepSeek API的個性化建議
   - 澳門2024-2025年最新數據支持
   - 探索性問題生成

✅ **Holland RIASEC測試**  
   - 60題職業興趣測驗
   - 6種職業類型評估（R/I/A/S/E/C）
   - 專業匹配推薦

✅ **MBTI人格測試**  
   - 10題快速測評
   - 16型人格分析
   - 學習風格建議

✅ **專業選擇系統**  
   - 基於興趣和能力匹配
   - 就業前景分析
   - 錄取數據參考

✅ **本地QA數據庫**  
   - 離線問答支持
   - 多種匹配模式
   - 自動學習優化

---

## 🎉 開始使用

恭喜！AI系統已成功導入。

**快速開始**:
1. 運行app並打開AI諮詢界面
2. 輸入"歡迎"查看系統介紹
3. 嘗試提問："我想了解澳門升學"
4. 開始Holland測試：輸入"開始霍蘭德測試"

**下一步建議**:
- 自定義UI主題顏色
- 添加更多本地QA模板
- 集成用戶登錄系統
- 收集用戶反饋優化

---

**版本**: v1.0.0  
**最後更新**: 2025-10-29  
**狀態**: ✅ 可部署


