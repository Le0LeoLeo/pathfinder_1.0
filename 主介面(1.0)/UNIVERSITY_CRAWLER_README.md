# 大學資訊爬蟲系統使用說明

## 📌 功能概述

本系統整合了**網頁爬蟲**和 **DeepSeek AI** 技術，從權威網站爬取最新的大學相關資訊，並使用 AI 進行智能分析和總結。

## 🎯 主要功能

### 1. 資訊來源
系統從以下權威網站爬取資訊：

- **QS World University Rankings** - 全球大學排名
- **Times Higher Education** - 泰晤士高等教育排名
- **大學招生委員會聯合會** - 台灣大學招生資訊
- **教育部** - 官方教育新聞

### 2. AI 智能分析
使用 DeepSeek API 提供：

- ✅ **最新排名分析** - 自動獲取和分析 QS、THE 等最新排名
- ✅ **招生資訊總結** - 總結各大學的招生政策和重要日期
- ✅ **大學資訊總結** - 為每所大學生成詳細的資訊摘要
- ✅ **大學比較分析** - 對多所大學進行全面比較

### 3. 數據管理
- 本地數據庫存儲，支持離線訪問
- 自動清理過期資訊
- 支持資訊搜索和分類

## 🔧 技術架構

### 核心組件

#### 1. **DeepSeekApi** (`core/network`)
```kotlin
// 創建 DeepSeek API 實例
val deepSeek = DeepSeekApi.create(apiKey)

// 調用 AI 分析
val response = deepSeek.chat(
    DeepSeekRequest(
        messages = listOf(
            DeepSeekMessage("system", systemPrompt),
            DeepSeekMessage("user", userPrompt)
        ),
        temperature = 0.3,
        maxTokens = 4000
    )
)
```

#### 2. **UniversityCrawlerService** (`core/data/network`)
```kotlin
// 創建爬蟲服務
val crawler = UniversityCrawlerService(deepSeekApiKey)

// 爬取所有來源
val newsList = crawler.crawlAllSources()

// 總結大學資訊
val summary = crawler.summarizeUniversityInfo("國立台灣大學")

// 比較多所大學
val comparison = crawler.compareUniversities(
    listOf("國立台灣大學", "國立清華大學", "國立交通大學")
)
```

#### 3. **UniversityNewsRepository** (`core/data/repository`)
```kotlin
// 獲取最新新聞
repository.getLatestNews(10).collect { result ->
    when (result) {
        is Result.Success -> {
            // 顯示新聞列表
        }
        is Result.Error -> {
            // 處理錯誤
        }
    }
}

// 刷新新聞
repository.refreshNews(deepSeekApiKey)
```

### 數據模型

#### UniversityNews
```kotlin
data class UniversityNews(
    val id: Long,
    val title: String,              // 新聞標題
    val summary: String,            // 新聞摘要
    val source: String,             // 新聞來源
    val url: String,                // 新聞URL
    val universityName: String?,    // 相關大學
    val publishDate: Long,          // 發布日期
    val category: String,           // 類別（排名、招生、活動等）
    val imageUrl: String?,          // 圖片URL
    val aiAnalysis: String?,        // AI深度分析
    val crawledAt: Long,            // 爬取時間
    val isRead: Boolean            // 是否已讀
)
```

## 🚀 使用方法

### 1. 設置 API Key

#### 方式一：環境變數
```bash
export DEEPSEEK_API_KEY="your-api-key-here"
```

#### 方式二：代碼中設置
```kotlin
val deepSeekApiKey = "your-api-key-here"
val crawler = UniversityCrawlerService(deepSeekApiKey)
```

### 2. 在應用中使用

#### 獲取最新大學資訊
```kotlin
class HomeViewModel(
    private val newsRepository: UniversityNewsRepository
) : ViewModel() {
    
    val latestNews = newsRepository.getLatestNews(10)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading
        )
    
    fun refreshNews() {
        viewModelScope.launch {
            val apiKey = getDeepSeekApiKey() // 從配置獲取
            newsRepository.refreshNews(apiKey)
        }
    }
}
```

#### 在 UI 中顯示
```kotlin
@Composable
fun UniversityNewsScreen(viewModel: HomeViewModel) {
    val news by viewModel.latestNews.collectAsState()
    
    when (val result = news) {
        is Result.Success -> {
            LazyColumn {
                items(result.data) { newsItem ->
                    NewsCard(newsItem)
                }
            }
        }
        is Result.Loading -> {
            CircularProgressIndicator()
        }
        is Result.Error -> {
            ErrorMessage(result.exception.message)
        }
    }
}
```

### 3. 自動刷新配置

#### 使用 WorkManager 定期更新
```kotlin
class NewsRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val repository = // 獲取 repository
        val apiKey = // 獲取 API key
        
        return when (val result = repository.refreshNews(apiKey)) {
            is Result.Success -> Result.success()
            is Result.Error -> Result.failure()
        }
    }
}

// 設置定期任務（每天更新一次）
val workRequest = PeriodicWorkRequestBuilder<NewsRefreshWorker>(
    1, TimeUnit.DAYS
).build()

WorkManager.getInstance(context).enqueue(workRequest)
```

## 📊 主頁顯示

### 新增的資訊卡片

主頁現在包含以下新功能模塊：

1. **📊 學習進度** - 顯示履歷、面試、大學研究的完成度
2. **🎯 今日目標** - 可交互的每日任務清單
3. **🏆 成就徽章** - 遊戲化的成就系統
4. **💡 為你推薦** - 基於用戶狀態的個性化推薦
5. **🏫 熱門大學** - 橫向滾動的大學卡片
6. **📰 最新大學資訊** - 即時更新的大學新聞（新增）
7. **🗓️ 職涯規劃時間軸** - 可視化的學習路徑

## 🔐 API Key 獲取

### DeepSeek API
1. 訪問 [DeepSeek 官網](https://www.deepseek.com/)
2. 註冊帳號並登入
3. 前往 API 設置頁面
4. 生成新的 API Key
5. 複製並保存 API Key（請妥善保管）

### 免費額度
- DeepSeek 提供免費的 API 調用額度
- 建議設置合理的調用頻率限制
- 可以使用緩存機制減少 API 調用

## ⚙️ 配置選項

### 爬蟲設置
```kotlin
// 設置爬蟲來源
val sources = listOf(
    CrawlerSource(
        name = "QS Rankings",
        url = "https://www.topuniversities.com/",
        category = "RANKING",
        enabled = true
    ),
    // 添加更多來源...
)
```

### AI 參數調整
```kotlin
DeepSeekRequest(
    messages = messages,
    temperature = 0.3,    // 降低可提高準確性
    maxTokens = 4000,     // 控制輸出長度
    stream = false        // 是否使用流式輸出
)
```

## 🛡️ 錯誤處理

### 網絡錯誤
```kotlin
try {
    val news = crawler.crawlAllSources()
} catch (e: Exception) {
    when (e) {
        is UnknownHostException -> {
            // 網絡不可用
        }
        is SocketTimeoutException -> {
            // 請求超時
        }
        else -> {
            // 其他錯誤
        }
    }
}
```

### API 錯誤
```kotlin
val response = deepSeek.chat(request)

if (response.hasError()) {
    val errorMsg = response.getErrorMessage()
    // 處理 API 錯誤
}
```

## 📝 數據庫維護

### 清理舊數據
```kotlin
// 刪除 30 天前的新聞
repository.deleteOldNews(daysToKeep = 30)
```

### 數據庫遷移
- 數據庫版本已從 5 升級到 6
- 新增 `university_news` 表
- 使用 `fallbackToDestructiveMigration()` 處理遷移

## 🎨 UI 組件

### 大學資訊卡片
```kotlin
UniversityNewsCard(
    title = "2025 QS排名出爐",
    summary = "台大躍升至全球第68名",
    category = "排名",
    time = "2小時前",
    categoryColor = Color(0xFFFF9800),
    onClick = { /* 處理點擊 */ }
)
```

## 📦 依賴項

### 新增的依賴
```gradle
// JSoup - HTML 解析
implementation 'org.jsoup:jsoup:1.17.2'

// Retrofit 和 OkHttp（已有）
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.okhttp3:logging-interceptor:4.11.0'
```

## ⚡ 性能優化

### 緩存策略
1. 本地數據庫緩存爬取結果
2. 設置合理的刷新間隔（建議每天一次）
3. 使用 Flow 進行響應式更新

### 網絡優化
1. 使用協程進行異步操作
2. 設置合理的超時時間
3. 實現重試機制

## 🔮 未來計劃

- [ ] 支持更多權威資訊來源
- [ ] 添加用戶訂閱功能（訂閱特定大學）
- [ ] 推送通知（重要資訊提醒）
- [ ] 資訊分享功能
- [ ] 離線閱讀模式
- [ ] 多語言支持

## 📞 技術支持

如有問題或建議，請聯繫開發團隊。

---

**注意事項：**
- 請遵守各網站的 robots.txt 規則
- 合理控制爬蟲頻率，避免對目標網站造成壓力
- API Key 請妥善保管，不要提交到版本控制系統
- 定期更新依賴項以獲得最新功能和安全修復

