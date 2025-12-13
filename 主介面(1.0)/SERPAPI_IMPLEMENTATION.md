# SerpAPI Google News 集成實施文檔

## 📋 概述

本次實施完全移除了網頁爬蟲功能，使用 **SerpAPI Google News API** 作為唯一的新聞數據源，並添加了本地緩存機制以提高性能和減少 API 調用次數。

---

## 🎯 主要改動

### 1. **新增 SerpAPI 服務類**

**文件**: `app/src/main/java/com/youthcareerguide/app/service/SerpApiNewsService.kt`

**功能**:
- ✅ 調用 SerpAPI Google News API
- ✅ 支持台灣地區和繁體中文
- ✅ 提供多種新聞查詢方法
- ✅ 自動解析 JSON 響應
- ✅ 錯誤處理和日誌記錄

**API 配置**:
```kotlin
private const val API_KEY = "fa968c8f39f31e01ac155537ccb12f32701b8783500f840f2a40a064cd08cf03"
private const val BASE_URL = "https://serpapi.com/search.json"
```

**請求示例**:
```
https://serpapi.com/search.json?engine=google_news&q=台灣+大學+教育&gl=tw&hl=zh-TW&api_key=YOUR_KEY
```

**提供的方法**:
- `fetchEducationNews(query)` - 獲取教育新聞
- `searchUniversityNews(universityName)` - 搜索特定大學新聞
- `fetchAdmissionNews()` - 獲取大學申請新聞
- `fetchEducationPolicyNews()` - 獲取教育政策新聞
- `generateMockNews()` - 生成測試數據

---

### 2. **新增 Room 數據庫緩存層**

#### 2.1 緩存實體
**文件**: `app/src/main/java/com/youthcareerguide/app/data/entity/CachedNews.kt`

```kotlin
@Entity(tableName = "cached_news")
data class CachedNews(
    @PrimaryKey val url: String,
    val title: String,
    val summary: String,
    val publishTime: String,
    val source: String,
    val imageUrl: String?,
    val cachedAt: Long,      // 緩存時間戳
    val expiresAt: Long,     // 過期時間戳（緩存後1小時）
    val category: String     // 新聞分類
)
```

**緩存策略**:
- 有效期: **1小時**
- 主鍵: 新聞 URL（避免重複）
- 自動過期檢查

#### 2.2 DAO 接口
**文件**: `app/src/main/java/com/youthcareerguide/app/data/dao/CachedNewsDao.kt`

**提供的操作**:
- `insertNews()` / `insertAllNews()` - 插入緩存
- `getAllValidNews()` - 獲取所有未過期新聞
- `getNewsByCategory()` - 按分類獲取新聞
- `deleteExpiredNews()` - 清理過期緩存
- `getNewsCount()` / `getValidNewsCount()` - 統計信息

#### 2.3 數據庫更新
**文件**: `app/src/main/java/com/youthcareerguide/app/data/database/DocumentDatabase.kt`

**變更**:
```kotlin
@Database(
    entities = [
        // ... 其他實體 ...
        CachedNews::class  // ✅ 新增
    ],
    version = 4,  // ✅ 版本升級 3 → 4
    exportSchema = false
)
abstract class DocumentDatabase : RoomDatabase() {
    // ... 其他 DAO ...
    abstract fun cachedNewsDao(): CachedNewsDao  // ✅ 新增
}
```

---

### 3. **重構 UniversityNewsService**

**文件**: `app/src/main/java/com/youthcareerguide/app/service/UniversityNewsService.kt`

**架構變更**:
```
舊架構（爬蟲）:
UniversityNewsService → JSoup → 聯合新聞網/中時新聞網

新架構（SerpAPI + 緩存）:
UniversityNewsService
    ├─ 檢查本地緩存（Room）
    │   └─ 有效 → 返回緩存數據 ✅
    ├─ 緩存失效
    │   └─ 調用 SerpApiNewsService
    │       └─ 成功 → 保存緩存 → 返回數據 ✅
    └─ API 失敗 → 返回模擬數據（測試用）
```

**核心方法**:

1. **fetchUniversityNews()** - 主要接口
   - ✅ 優先使用緩存
   - ✅ 緩存失效時調用 SerpAPI
   - ✅ 自動保存新數據到緩存
   - ✅ 自動清理過期緩存

2. **refreshNews()** - 強制刷新
   - ✅ 跳過緩存
   - ✅ 直接調用 SerpAPI
   - ✅ 更新緩存

3. **searchUniversityNews(keyword)** - 搜索功能
   - ✅ 直接調用 SerpAPI（查詢參數不同）
   - ✅ 後備方案：從緩存中過濾

4. **getCacheStats()** - 緩存統計
   - 總數量、有效數量、過期數量

**依賴注入**:
```kotlin
@Singleton
class UniversityNewsService @Inject constructor(
    private val serpApiNewsService: SerpApiNewsService,
    private val context: Context
)
```

---

### 4. **更新依賴注入配置**

**文件**: `app/src/main/java/com/youthcareerguide/app/di/NetworkModule.kt`

**新增 Providers**:
```kotlin
@Provides
@Singleton
fun provideSerpApiNewsService(okHttpClient: OkHttpClient): SerpApiNewsService {
    return SerpApiNewsService(okHttpClient)
}

@Provides
@Singleton
fun provideUniversityNewsService(
    serpApiNewsService: SerpApiNewsService,
    @ApplicationContext context: Context
): UniversityNewsService {
    return UniversityNewsService(serpApiNewsService, context)
}
```

---

### 5. **更新 HomeViewModel**

**文件**: `feature/home/src/main/java/com/youthcareerguide/feature/home/HomeViewModel.kt`

**變更**:
- ✅ `loadUniversityNews()` - 更新為使用新的緩存機制
- ✅ `refreshNews()` - 改為強制刷新（跳過緩存）
- ✅ 添加更詳細的日誌輸出

---

### 6. **更新 UniversityNewsLoader**

**文件**: `feature/home/src/main/java/com/youthcareerguide/feature/home/UniversityNewsLoader.kt`

**架構變更**:
```
舊方式: 反射調用 → 難以維護，無法依賴注入
新方式: Hilt EntryPoint → 類型安全，支持依賴注入
```

**新實現**:
```kotlin
@EntryPoint
@InstallIn(SingletonComponent::class)
interface UniversityNewsServiceEntryPoint {
    fun universityNewsService(): UniversityNewsService
}

object UniversityNewsLoader {
    suspend fun loadNews(context: Context): List<UniversityNewsData> {
        val hiltEntryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            UniversityNewsServiceEntryPoint::class.java
        )
        val newsService = hiltEntryPoint.universityNewsService()
        return newsService.fetchUniversityNews().map { /* 轉換 */ }
    }
}
```

---

## 🔄 數據流程圖

### 用戶打開首頁
```
用戶打開應用
    ↓
HomeFragment 初始化
    ↓
HomeViewModel.loadUniversityNews()
    ↓
UniversityNewsLoader.loadNews(context)
    ↓
UniversityNewsService.fetchUniversityNews()
    ↓
┌─────────────────────────────────┐
│ 1️⃣ 檢查本地緩存（Room）          │
│    - 查詢 cached_news 表          │
│    - 過濾未過期的新聞            │
└─────────────────────────────────┘
    │
    ├─ 有緩存且未過期 ✅
    │   └─ 直接返回緩存數據（極快，<100ms）
    │
    └─ 無緩存或已過期 ❌
        ↓
┌─────────────────────────────────┐
│ 2️⃣ 調用 SerpAPI                  │
│    GET /search.json?              │
│        engine=google_news         │
│        &q=台灣+大學+教育           │
│        &gl=tw&hl=zh-TW            │
│        &api_key=YOUR_KEY          │
└─────────────────────────────────┘
    │
    ├─ API 成功 ✅
    │   ├─ 解析 JSON 響應
    │   ├─ 保存到緩存（設置1小時後過期）
    │   └─ 返回新聞數據
    │
    └─ API 失敗 ❌
        └─ 返回空列表或模擬數據
```

### 用戶點擊刷新
```
用戶點擊刷新按鈕
    ↓
HomeViewModel.refreshNews()
    ↓
UniversityNewsLoader.refreshNews(context)
    ↓
UniversityNewsService.refreshNews()
    ↓
┌─────────────────────────────────┐
│ 跳過緩存檢查                      │
│ 直接調用 SerpAPI                  │
└─────────────────────────────────┘
    ↓
清除舊緩存 → 獲取新數據 → 保存新緩存 → 返回
```

---

## 📊 性能優化

### 緩存命中率
- **首次加載**: 調用 SerpAPI（~1-3秒）
- **1小時內再次訪問**: 使用緩存（<100ms）⚡
- **節省 API 調用**: 假設用戶每天訪問5次，緩存可節省 80% 的 API 調用

### API 配額使用
- SerpAPI 免費額度: **100次/月**
- 緩存有效期: **1小時**
- 預估使用量:
  - 假設100個活躍用戶
  - 每用戶每天訪問3次
  - 有效緩存節省 70% 調用
  - 每月使用: 100 × 30 × 3 × 30% = **270次**（需付費方案）
  
**建議**: 
- 開發/測試階段使用免費額度
- 正式上線考慮付費方案（$50/月 = 5,000次）

---

## 🧪 測試指南

### 1. 使用測試 Activity

**啟動測試**:
```kotlin
// 在 MainActivity 或其他地方添加測試入口
val intent = Intent(this, SerpApiTestActivity::class.java)
startActivity(intent)
```

**測試功能**:
1. ✅ 測試獲取新聞（使用緩存）
2. ✅ 強制刷新新聞（跳過緩存）
3. ✅ 搜索台大新聞
4. ✅ 查看緩存統計

### 2. 查看日誌

**Logcat 過濾器**:
```
Tag: UniversityNewsService|SerpApiNewsService|UniversityNewsLoader
```

**關鍵日誌**:
- 🚀 開始執行
- ✅ 成功獲取
- ❌ 錯誤信息
- 📦 緩存操作
- 📡 API 調用

### 3. 驗證緩存

**使用 Database Inspector** (Android Studio):
1. 運行應用
2. Tools → Database Inspector
3. 選擇 `document_database`
4. 查看 `cached_news` 表
5. 驗證數據和過期時間

---

## 🔒 API Key 管理

**當前配置**: API Key 硬編碼在 `SerpApiNewsService.kt`

**生產環境建議**:
1. 移到 `local.properties`:
   ```properties
   SERPAPI_KEY=fa968c8f39f31e01ac155537ccb12f32701b8783500f840f2a40a064cd08cf03
   ```

2. 在 `build.gradle` 中讀取:
   ```gradle
   buildConfigField 'String', 'SERPAPI_KEY', '"' + localProps.getProperty('SERPAPI_KEY', "") + '"'
   ```

3. 在代碼中使用:
   ```kotlin
   private const val API_KEY = BuildConfig.SERPAPI_KEY
   ```

---

## 📝 API 使用限制

### SerpAPI 限制
- **免費方案**: 100次搜索/月
- **延遲**: 無速率限制
- **付費方案**:
  - $50/月 = 5,000次
  - $125/月 = 15,000次
  - 更多詳情: https://serpapi.com/pricing

### Google News 內容
- ✅ 新聞標題
- ✅ 新聞摘要
- ✅ 發布時間
- ✅ 來源網站
- ✅ 縮略圖
- ✅ 原始鏈接

---

## 🐛 故障排除

### 問題 1: 無法獲取新聞
**症狀**: 返回空列表
**排查**:
1. 檢查 API Key 是否正確
2. 檢查網絡連接
3. 查看 Logcat 錯誤信息
4. 驗證 SerpAPI 配額

### 問題 2: 緩存不生效
**症狀**: 每次都調用 API
**排查**:
1. 檢查數據庫是否正常創建
2. 查看 `expiresAt` 時間戳是否正確
3. 驗證 Room 查詢語句

### 問題 3: 數據庫遷移失敗
**症狀**: 應用崩潰，Room 錯誤
**解決**:
```kotlin
// 使用破壞性遷移（開發階段）
.fallbackToDestructiveMigration()
```

---

## ✅ 完成狀態

### 已完成 ✅
1. ✅ 創建 SerpAPI 服務類
2. ✅ 創建 Room 緩存層
3. ✅ 重構 UniversityNewsService
4. ✅ 更新 Hilt 依賴注入
5. ✅ 更新 UniversityNewsLoader
6. ✅ 更新 HomeViewModel
7. ✅ 創建測試 Activity
8. ✅ 編寫文檔

### 移除的功能 🗑️
1. ❌ JSoup 爬蟲代碼（已完全移除）
2. ❌ 聯合新聞網爬蟲
3. ❌ 中時新聞網爬蟲
4. ❌ fetchFromUDN() 方法
5. ❌ fetchFromChinaTimes() 方法

### 保留的功能 ✅
1. ✅ DeepSeek AI 分析（用於新聞內容深度分析）
2. ✅ 新聞詳情查看
3. ✅ 新聞分享功能
4. ✅ UI 組件和樣式

---

## 🚀 下一步建議

### 短期優化
1. 添加下拉刷新手勢
2. 優化緩存過期策略（可配置）
3. 添加離線模式提示

### 長期規劃
1. 實現 WorkManager 後台定時刷新
2. 添加新聞收藏功能
3. 實現新聞推薦算法
4. 多語言支持（英文/簡體中文）

---

## 📞 支持資源

- **SerpAPI 文檔**: https://serpapi.com/google-news-api
- **SerpAPI Playground**: https://serpapi.com/playground
- **Room 文檔**: https://developer.android.com/training/data-storage/room
- **Hilt 文檔**: https://developer.android.com/training/dependency-injection/hilt-android

---

**實施日期**: 2024年10月24日  
**版本**: 1.0.0  
**狀態**: ✅ 完成並可測試

