# DeepSeek API 使用示例

## 📝 快速開始

### 1. 獲取 DeepSeek API Key

```kotlin
// 在 Application 類或配置文件中設置
object ApiConfig {
    const val DEEPSEEK_API_KEY = "your-deepseek-api-key-here"
    
    // 建議從環境變數或加密存儲中讀取
    fun getDeepSeekApiKey(): String {
        // 從 BuildConfig 讀取
        return BuildConfig.DEEPSEEK_API_KEY
    }
}
```

### 2. 基本調用示例

```kotlin
import com.youthcareerguide.core.network.DeepSeekApi
import com.youthcareerguide.core.network.DeepSeekMessage
import com.youthcareerguide.core.network.DeepSeekRequest

suspend fun analyzeUniversity(universityName: String): String? {
    try {
        // 創建 API 實例
        val deepSeek = DeepSeekApi.create(ApiConfig.DEEPSEEK_API_KEY)
        
        // 構建請求
        val response = deepSeek.chat(
            DeepSeekRequest(
                model = "deepseek-chat",
                messages = listOf(
                    DeepSeekMessage(
                        role = "system",
                        content = "你是一個專業的大學升學顧問。"
                    ),
                    DeepSeekMessage(
                        role = "user",
                        content = "請分析 $universityName 的優勢和特色。"
                    )
                ),
                temperature = 0.7,
                maxTokens = 1000
            )
        )
        
        // 檢查錯誤
        if (response.hasError()) {
            Log.e("DeepSeek", "API 錯誤: ${response.getErrorMessage()}")
            return null
        }
        
        // 獲取回答
        return response.getContent()
        
    } catch (e: Exception) {
        Log.e("DeepSeek", "調用失敗", e)
        return null
    }
}
```

### 3. 在 ViewModel 中使用

```kotlin
class UniversityViewModel(
    private val newsRepository: UniversityNewsRepository
) : ViewModel() {
    
    private val _universitySummary = MutableStateFlow<UiState<String>>(UiState.Idle)
    val universitySummary: StateFlow<UiState<String>> = _universitySummary.asStateFlow()
    
    fun loadUniversitySummary(universityName: String) {
        viewModelScope.launch {
            _universitySummary.value = UiState.Loading
            
            val result = newsRepository.getUniversitySummary(
                universityName = universityName,
                deepSeekApiKey = ApiConfig.getDeepSeekApiKey()
            )
            
            _universitySummary.value = when (result) {
                is Result.Success -> {
                    result.data?.let { UiState.Success(it) }
                        ?: UiState.Error("無法獲取大學資訊")
                }
                is Result.Error -> {
                    UiState.Error(result.exception.message ?: "未知錯誤")
                }
                else -> UiState.Idle
            }
        }
    }
}

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
```

### 4. 在 UI 中顯示

```kotlin
@Composable
fun UniversityDetailScreen(
    universityName: String,
    viewModel: UniversityViewModel = viewModel()
) {
    val summaryState by viewModel.universitySummary.collectAsState()
    
    LaunchedEffect(universityName) {
        viewModel.loadUniversitySummary(universityName)
    }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = universityName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        when (val state = summaryState) {
            is UiState.Loading -> {
                CircularProgressIndicator()
            }
            is UiState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "AI 分析",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.data,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            is UiState.Error -> {
                Text(
                    text = "錯誤: ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
            else -> { /* Idle state */ }
        }
    }
}
```

## 🔥 高級用法

### 1. 批量處理大學比較

```kotlin
class UniversityComparisonViewModel(
    private val newsRepository: UniversityNewsRepository
) : ViewModel() {
    
    fun compareUniversities(universities: List<String>) {
        viewModelScope.launch {
            _comparisonState.value = UiState.Loading
            
            val result = newsRepository.compareUniversities(
                universities = universities,
                deepSeekApiKey = ApiConfig.getDeepSeekApiKey()
            )
            
            _comparisonState.value = when (result) {
                is Result.Success -> {
                    result.data?.let { UiState.Success(it) }
                        ?: UiState.Error("比較失敗")
                }
                is Result.Error -> {
                    UiState.Error(result.exception.message ?: "未知錯誤")
                }
                else -> UiState.Idle
            }
        }
    }
}
```

### 2. 定期刷新大學資訊

```kotlin
class NewsRefreshWorker(
    context: Context,
    params: WorkerParameters,
    private val newsRepository: UniversityNewsRepository
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val apiKey = ApiConfig.getDeepSeekApiKey()
            
            when (val result = newsRepository.refreshNews(apiKey)) {
                is com.youthcareerguide.core.common.Result.Success -> {
                    Log.d("NewsWorker", "成功刷新 ${result.data} 條新聞")
                    Result.success()
                }
                is com.youthcareerguide.core.common.Result.Error -> {
                    Log.e("NewsWorker", "刷新失敗", result.exception)
                    Result.retry()
                }
                else -> Result.failure()
            }
        } catch (e: Exception) {
            Log.e("NewsWorker", "Worker 執行失敗", e)
            Result.failure()
        }
    }
    
    companion object {
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()
            
            val workRequest = PeriodicWorkRequestBuilder<NewsRefreshWorker>(
                repeatInterval = 1,
                repeatIntervalTimeUnit = TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()
            
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    "news_refresh",
                    ExistingPeriodicWorkPolicy.KEEP,
                    workRequest
                )
        }
    }
}
```

### 3. 錯誤處理和重試

```kotlin
suspend fun <T> retryWithBackoff(
    maxRetries: Int = 3,
    initialDelay: Long = 1000,
    maxDelay: Long = 10000,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    repeat(maxRetries - 1) { attempt ->
        try {
            return block()
        } catch (e: Exception) {
            Log.w("Retry", "嘗試 ${attempt + 1} 失敗: ${e.message}")
        }
        delay(currentDelay)
        currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
    }
    return block() // 最後一次嘗試，不捕獲異常
}

// 使用示例
val summary = retryWithBackoff {
    newsRepository.getUniversitySummary(
        universityName = "國立台灣大學",
        deepSeekApiKey = apiKey
    )
}
```

### 4. 緩存策略

```kotlin
class CachedUniversityRepository(
    private val newsRepository: UniversityNewsRepository,
    private val cacheDao: CacheDao
) {
    
    suspend fun getUniversitySummaryWithCache(
        universityName: String,
        forceRefresh: Boolean = false
    ): Result<String?> {
        // 檢查緩存
        if (!forceRefresh) {
            val cached = cacheDao.getSummary(universityName)
            if (cached != null && !cached.isExpired()) {
                return Result.Success(cached.content)
            }
        }
        
        // 從 API 獲取
        val result = newsRepository.getUniversitySummary(
            universityName = universityName,
            deepSeekApiKey = ApiConfig.getDeepSeekApiKey()
        )
        
        // 更新緩存
        if (result is Result.Success && result.data != null) {
            cacheDao.saveSummary(
                CachedSummary(
                    universityName = universityName,
                    content = result.data,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        
        return result
    }
}

@Entity(tableName = "cached_summaries")
data class CachedSummary(
    @PrimaryKey val universityName: String,
    val content: String,
    val timestamp: Long
) {
    fun isExpired(maxAge: Long = 24 * 60 * 60 * 1000): Boolean {
        return System.currentTimeMillis() - timestamp > maxAge
    }
}
```

## 🎯 實用場景

### 場景 1: 大學詳情頁

```kotlin
@Composable
fun UniversityDetailPage(universityName: String) {
    var summary by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    
    LaunchedEffect(universityName) {
        isLoading = true
        val crawler = UniversityCrawlerService(ApiConfig.getDeepSeekApiKey())
        summary = crawler.summarizeUniversityInfo(universityName)
        isLoading = false
    }
    
    Column(modifier = Modifier.padding(16.dp)) {
        // 大學基本資訊
        UniversityHeader(universityName)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // AI 分析
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            summary?.let { text ->
                AIAnalysisCard(text)
            }
        }
    }
}
```

### 場景 2: 大學比較頁

```kotlin
@Composable
fun UniversityComparison(universities: List<String>) {
    var comparison by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(universities) {
        val crawler = UniversityCrawlerService(ApiConfig.getDeepSeekApiKey())
        comparison = crawler.compareUniversities(universities)
    }
    
    comparison?.let { text ->
        ComparisonResultCard(text)
    }
}
```

### 場景 3: 智能推薦

```kotlin
suspend fun getRecommendedUniversities(
    userProfile: UserProfile
): List<String> {
    val deepSeek = DeepSeekApi.create(ApiConfig.getDeepSeekApiKey())
    
    val prompt = """
        根據以下學生檔案，推薦最適合的5所台灣大學：
        - 學科興趣: ${userProfile.interests}
        - 成績水平: ${userProfile.gradeLevel}
        - 地區偏好: ${userProfile.regionPreference}
        - 預算: ${userProfile.budget}
        
        請直接返回大學名稱列表，用逗號分隔。
    """.trimIndent()
    
    val response = deepSeek.chat(
        DeepSeekRequest(
            messages = listOf(
                DeepSeekMessage("user", prompt)
            ),
            temperature = 0.3
        )
    )
    
    return response.getContent()
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}
```

## 📊 監控和日誌

```kotlin
object DeepSeekLogger {
    fun logApiCall(
        endpoint: String,
        requestTokens: Int?,
        responseTokens: Int?,
        duration: Long
    ) {
        Log.d("DeepSeek", """
            API 調用統計:
            - 端點: $endpoint
            - 請求 Tokens: $requestTokens
            - 響應 Tokens: $responseTokens
            - 耗時: ${duration}ms
        """.trimIndent())
    }
    
    fun logError(error: String, exception: Exception? = null) {
        Log.e("DeepSeek", "錯誤: $error", exception)
    }
}
```

## 💡 最佳實踐

1. **API Key 安全**
   - 不要將 API Key 硬編碼在代碼中
   - 使用 BuildConfig 或環境變數
   - 考慮使用 Android Keystore

2. **網絡優化**
   - 實現請求緩存
   - 使用合理的超時設置
   - 實現重試機制

3. **用戶體驗**
   - 顯示載入狀態
   - 提供錯誤提示
   - 支持離線模式

4. **成本控制**
   - 設置調用頻率限制
   - 緩存常用結果
   - 監控 API 使用量

## 🔗 相關資源

- [DeepSeek API 文檔](https://www.deepseek.com/docs)
- [完整 README](../UNIVERSITY_CRAWLER_README.md)
- [項目架構文檔](./ARCHITECTURE.md)

