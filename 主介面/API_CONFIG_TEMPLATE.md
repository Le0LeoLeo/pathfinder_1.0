# API 配置模板

## 🔑 DeepSeek API 配置

### 獲取 API Key

1. 訪問 DeepSeek 官網：https://www.deepseek.com/
2. 註冊並登入帳號
3. 進入 API 設置頁面
4. 生成新的 API Key
5. 複製並保存（請勿分享給他人）

### 配置方法

#### 方法 1：使用 BuildConfig（推薦）

1. 在項目根目錄創建 `local.properties` 文件（如果不存在）
2. 添加以下內容：

```properties
# local.properties
DEEPSEEK_API_KEY=sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

3. 在 `app/build.gradle` 中添加：

```gradle
android {
    defaultConfig {
        // ...
        
        // 從 local.properties 讀取 API Key
        Properties properties = new Properties()
        properties.load(project.rootProject.file('local.properties').newDataInputStream())
        
        buildConfigField "String", "DEEPSEEK_API_KEY", 
            "\"${properties.getProperty('DEEPSEEK_API_KEY', '')}\""
    }
}
```

4. 在代碼中使用：

```kotlin
val apiKey = BuildConfig.DEEPSEEK_API_KEY
```

#### 方法 2：使用環境變數

**Linux/Mac：**
```bash
export DEEPSEEK_API_KEY="sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"
```

**Windows（PowerShell）：**
```powershell
$env:DEEPSEEK_API_KEY="sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"
```

**在代碼中讀取：**
```kotlin
val apiKey = System.getenv("DEEPSEEK_API_KEY") ?: ""
```

#### 方法 3：使用配置文件（僅開發環境）

1. 創建配置對象：

```kotlin
// core/common/src/main/java/.../ApiConfig.kt
object ApiConfig {
    // ⚠️ 警告：不要將真實的 API Key 提交到版本控制
    // 這裡僅用於開發測試
    const val DEEPSEEK_API_KEY = "your-development-key"
    
    // 生產環境應該從加密存儲中讀取
    fun getDeepSeekApiKey(context: Context): String {
        return if (BuildConfig.DEBUG) {
            DEEPSEEK_API_KEY
        } else {
            // 從加密存儲讀取
            EncryptedSharedPreferences.create(/* ... */)
                .getString("deepseek_api_key", "") ?: ""
        }
    }
}
```

2. 使用：

```kotlin
val apiKey = ApiConfig.getDeepSeekApiKey(context)
```

## 🛡️ 安全最佳實踐

### ✅ 應該做的

1. **使用 local.properties**
   - 不會被提交到版本控制
   - 在 `.gitignore` 中已自動排除

2. **使用加密存儲**
   ```kotlin
   val masterKey = MasterKey.Builder(context)
       .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
       .build()
   
   val sharedPreferences = EncryptedSharedPreferences.create(
       context,
       "secret_shared_prefs",
       masterKey,
       EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
       EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
   )
   
   // 存儲
   sharedPreferences.edit()
       .putString("api_key", apiKey)
       .apply()
   
   // 讀取
   val apiKey = sharedPreferences.getString("api_key", null)
   ```

3. **使用 ProGuard 混淆**
   ```proguard
   # proguard-rules.pro
   -keepclassmembers class com.yourapp.ApiConfig {
       public static java.lang.String DEEPSEEK_API_KEY;
   }
   ```

### ❌ 不應該做的

1. ❌ 將 API Key 硬編碼在代碼中
2. ❌ 將包含 API Key 的文件提交到版本控制
3. ❌ 在日誌中打印 API Key
4. ❌ 在客戶端代碼中直接使用生產環境的 API Key

## 📋 .gitignore 配置

確保以下文件不會被提交：

```gitignore
# API Keys
local.properties
*.properties
!gradle-wrapper.properties

# 環境變數文件
.env
.env.local

# 配置文件
config/api_keys.xml
config/secrets.xml
```

## 🔄 API Key 輪換策略

### 定期更新
建議每 3-6 個月更新一次 API Key

### 輪換步驟
1. 在 DeepSeek 控制台生成新的 API Key
2. 更新 `local.properties` 中的值
3. 測試新 API Key 是否正常工作
4. 撤銷舊的 API Key

### 緊急撤銷
如果 API Key 洩漏：
1. 立即在 DeepSeek 控制台撤銷該 Key
2. 生成新的 API Key
3. 更新所有使用該 Key 的地方
4. 檢查是否有未授權使用

## 📊 API 使用監控

### 設置使用限制

```kotlin
object ApiRateLimiter {
    private const val MAX_CALLS_PER_HOUR = 100
    private val callTimestamps = mutableListOf<Long>()
    
    fun canMakeCall(): Boolean {
        val now = System.currentTimeMillis()
        val oneHourAgo = now - (60 * 60 * 1000)
        
        // 移除一小時前的記錄
        callTimestamps.removeAll { it < oneHourAgo }
        
        return callTimestamps.size < MAX_CALLS_PER_HOUR
    }
    
    fun recordCall() {
        callTimestamps.add(System.currentTimeMillis())
    }
}
```

### 使用示例

```kotlin
suspend fun callDeepSeekAPI(request: DeepSeekRequest): DeepSeekResponse? {
    if (!ApiRateLimiter.canMakeCall()) {
        Log.w("API", "API 調用頻率限制")
        return null
    }
    
    ApiRateLimiter.recordCall()
    
    val deepSeek = DeepSeekApi.create(apiKey)
    return deepSeek.chat(request)
}
```

## 🧪 測試配置

### 單元測試

```kotlin
// test/java/.../ApiConfigTest.kt
class ApiConfigTest {
    @Test
    fun `test API key is not empty`() {
        val apiKey = BuildConfig.DEEPSEEK_API_KEY
        assertTrue(apiKey.isNotEmpty())
        assertTrue(apiKey.startsWith("sk-"))
    }
    
    @Test
    fun `test API key format`() {
        val apiKey = BuildConfig.DEEPSEEK_API_KEY
        assertTrue(apiKey.matches(Regex("sk-[a-zA-Z0-9]{32,}")))
    }
}
```

### Mock 測試

```kotlin
// androidTest/java/.../DeepSeekApiTest.kt
class DeepSeekApiTest {
    @Test
    fun testApiCallWithMockKey() {
        val mockKey = "sk-test-mock-key-for-testing-only"
        // 使用 Mock API Key 進行測試
    }
}
```

## 📝 配置檢查清單

在部署前確保：

- [ ] ✅ API Key 已從版本控制中移除
- [ ] ✅ 使用了安全的存儲方法
- [ ] ✅ 設置了 API 調用頻率限制
- [ ] ✅ 添加了錯誤處理和重試邏輯
- [ ] ✅ 實現了 API Key 輪換機制
- [ ] ✅ 配置了監控和日誌
- [ ] ✅ 測試了緊急情況下的撤銷流程

## 🆘 故障排除

### API Key 無效
```
錯誤：Authentication failed
解決：檢查 API Key 是否正確，是否已過期
```

### 調用頻率超限
```
錯誤：Rate limit exceeded
解決：實現請求隊列和頻率限制
```

### 網絡連接失敗
```
錯誤：Network error
解決：檢查網絡連接，實現重試機制
```

## 📞 支持

如需幫助：
- 查看 [DeepSeek API 文檔](https://www.deepseek.com/docs)
- 查看 [使用示例](docs/DEEPSEEK_USAGE_EXAMPLE.md)
- 聯繫開發團隊

---

**⚠️ 重要提醒**：
- 永遠不要將 API Key 提交到版本控制系統
- 定期更新和輪換 API Key
- 監控 API 使用情況，防止濫用
- 使用加密方式存儲敏感信息

