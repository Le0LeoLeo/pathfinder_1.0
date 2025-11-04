# 🔒 API 密鑰安全改進方案

> **優先級**: 🔴 **高 - 立即處理**  
> **預計時間**: 1-2 天  
> **風險**: API 密鑰可能被竊取濫用

---

## 🎯 目標

將所有 API 密鑰從不安全的存儲方式遷移到安全方案，防止密鑰洩露。

---

## 📊 當前問題

### ❌ 不安全的做法

```xml
<!-- app/src/main/res/values/strings.xml -->
<!-- ❌ 這個文件會被編譯到 APK，容易被提取 -->
<string name="baidu_api_key">YOUR_API_KEY</string>
<string name="deepseek_api_key">YOUR_KEY</string>
<string name="qianfan_api_key">YOUR_KEY</string>
```

```kotlin
// ❌ 從資源文件讀取
apiKey = resources.getString(R.string.baidu_api_key)
```

### 風險分析

| 存儲方式 | 安全等級 | 提取難度 | 問題 |
|---------|---------|---------|------|
| strings.xml | ❌ 低 | 極易 | 直接存在 APK 的 resources.arsc |
| BuildConfig | ⚠️ 中 | 容易 | 存在 .dex 文件，可反編譯 |
| Android KeyStore | ✅ 高 | 困難 | 硬體加密，需要設備解鎖 |
| 後端代理 | ✅ 最高 | 極難 | 密鑰不存在客戶端 |

---

## 🔧 解決方案（分階段）

### 階段 1：立即改進（1 天）⚡

**目標**: 移除 strings.xml 中的密鑰，統一使用 BuildConfig

#### 步驟 1.1：更新 strings.xml

```xml
<!-- app/src/main/res/values/strings.xml -->
<!-- ✅ 修改後 - 只保留佔位符 -->
<string name="baidu_app_id">請在 local.properties 配置</string>
<string name="baidu_api_key">請在 local.properties 配置</string>
<string name="deepseek_api_key">請在 local.properties 配置</string>
<string name="qianfan_api_key">請在 local.properties 配置</string>
```

#### 步驟 1.2：更新 app/build.gradle

```groovy
android {
    defaultConfig {
        // 從 local.properties 讀取
        Properties properties = new Properties()
        if (rootProject.file("local.properties").exists()) {
            properties.load(rootProject.file("local.properties").newDataInputStream())
        }
        
        // 百度 OCR
        buildConfigField "String", "BAIDU_OCR_API_KEY",
            "\"${properties.getProperty('BAIDU_OCR_API_KEY', '')}\""
        buildConfigField "String", "BAIDU_OCR_SECRET_KEY",
            "\"${properties.getProperty('BAIDU_OCR_SECRET_KEY', '')}\""
        
        // 千帆 AI
        buildConfigField "String", "BAIDU_QIANFAN_API_KEY",
            "\"${properties.getProperty('BAIDU_QIANFAN_API_KEY', '')}\""
        buildConfigField "String", "BAIDU_QIANFAN_SECRET_KEY",
            "\"${properties.getProperty('BAIDU_QIANFAN_SECRET_KEY', '')}\""
        
        // DeepSeek AI
        buildConfigField "String", "DEEPSEEK_API_KEY",
            "\"${properties.getProperty('DEEPSEEK_API_KEY', '')}\""
        
        // 百度語音（面試功能）
        buildConfigField "String", "BAIDU_APP_ID",
            "\"${properties.getProperty('BAIDU_APP_ID', '')}\""
        buildConfigField "String", "BAIDU_API_KEY",
            "\"${properties.getProperty('BAIDU_API_KEY', '')}\""
        buildConfigField "String", "BAIDU_SECRET_KEY",
            "\"${properties.getProperty('BAIDU_SECRET_KEY', '')}\""
    }
}
```

#### 步驟 1.3：修改 BaiduAIService.kt

```kotlin
// app/src/main/java/com/youthcareerguide/app/interview/service/BaiduAIService.kt

class BaiduAIService private constructor(private val context: Context) {
    
    // ✅ 從 BuildConfig 讀取，不再從 strings.xml
    private var appId: String = BuildConfig.BAIDU_APP_ID
    private var apiKey: String = BuildConfig.BAIDU_API_KEY
    private var secretKey: String = BuildConfig.BAIDU_SECRET_KEY
    
    private var qianfanApiKey: String = BuildConfig.BAIDU_QIANFAN_API_KEY
    private var qianfanSecretKey: String = BuildConfig.BAIDU_QIANFAN_SECRET_KEY
    
    private var deepSeekApiKey: String = BuildConfig.DEEPSEEK_API_KEY
    
    init {
        // ✅ 刪除 loadApiKeysFromResources() 方法
        Log.d(TAG, "百度AI服務初始化")
        validateApiKeys()
    }
    
    /**
     * 驗證 API 密鑰是否已配置
     */
    private fun validateApiKeys() {
        if (apiKey.isBlank() || appId.isBlank()) {
            Log.w(TAG, "⚠️ API 密鑰未配置，請檢查 local.properties")
        }
    }
}
```

#### 步驟 1.4：更新 local.properties.template

```properties
# local.properties.template
# 請複製為 local.properties 並填入您的密鑰

# SDK 路徑
sdk.dir=C\:\\Users\\YOUR_USERNAME\\AppData\\Local\\Android\\Sdk

# ═══════════════════════════════════════════════════════════════
# API 配置
# ═══════════════════════════════════════════════════════════════

# 百度 OCR API (履歷 - 文字識別)
BAIDU_OCR_API_KEY=your_ocr_api_key_here
BAIDU_OCR_SECRET_KEY=your_ocr_secret_key_here

# 百度千帆 API (AI 對話)
BAIDU_QIANFAN_API_KEY=your_qianfan_api_key_here
BAIDU_QIANFAN_SECRET_KEY=your_qianfan_secret_key_here

# DeepSeek API (AI 分析)
DEEPSEEK_API_KEY=your_deepseek_api_key_here

# 百度語音 API (面試功能)
BAIDU_APP_ID=your_app_id_here
BAIDU_API_KEY=your_baidu_api_key_here
BAIDU_SECRET_KEY=your_baidu_secret_key_here

# ═══════════════════════════════════════════════════════════════
# 申請指南
# ═══════════════════════════════════════════════════════════════
# 百度 OCR: https://console.bce.baidu.com/ai/#/ai/ocr/overview/index
# 百度千帆: https://console.bce.baidu.com/qianfan/ais/console/applicationConsole/application
# DeepSeek: https://platform.deepseek.com/api_keys
# 百度語音: https://console.bce.baidu.com/ai/#/ai/speech/overview/index
```

#### 階段 1 完成檢查清單

- [ ] 更新 `strings.xml` 移除真實密鑰
- [ ] 更新 `app/build.gradle` 添加 BuildConfig 字段
- [ ] 修改 `BaiduAIService.kt` 從 BuildConfig 讀取
- [ ] 更新 `local.properties.template`
- [ ] 測試編譯是否成功
- [ ] 測試 API 調用是否正常

---

### 階段 2：中期改進（3-5 天）🔒

**目標**: 使用 Android KeyStore 加密存儲密鑰

#### 為什麼需要 KeyStore？

```
BuildConfig 的問題:
APK → 反編譯 → .dex 文件 → 找到 BuildConfig.class → 讀取常量
      ↓
   5-10 分鐘即可獲取所有密鑰！

KeyStore 的優勢:
密鑰 → 加密存儲 → 硬體 TEE/SE → 需要設備解鎖 → 極難提取
```

#### 實現方案

##### 創建 SecureApiKeyManager

```kotlin
// core/security/src/main/java/com/youthcareerguide/core/security/SecureApiKeyManager.kt

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.util.Base64

/**
 * 安全的 API 密鑰管理器
 * 使用 Android KeyStore 加密存儲密鑰
 */
class SecureApiKeyManager(private val context: Context) {
    
    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "api_keys_encryption_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
        
        private const val PREFS_NAME = "secure_api_keys"
    }
    
    private val keyStore: KeyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
        load(null)
    }
    
    private val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    /**
     * 獲取或創建加密密鑰
     */
    private fun getOrCreateSecretKey(): SecretKey {
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER
            )
            
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(false)  // 不需要生物識別
                .setRandomizedEncryptionRequired(true)
                .build()
            
            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey()
        }
        
        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }
    
    /**
     * 加密並存儲 API 密鑰
     */
    fun storeApiKey(keyName: String, apiKey: String) {
        try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            
            val encryptedBytes = cipher.doFinal(apiKey.toByteArray(Charsets.UTF_8))
            val iv = cipher.iv
            
            // 存儲加密後的密鑰和 IV
            val encryptedData = EncryptedData(
                Base64.encodeToString(encryptedBytes, Base64.DEFAULT),
                Base64.encodeToString(iv, Base64.DEFAULT)
            )
            
            sharedPreferences.edit()
                .putString("${keyName}_encrypted", encryptedData.encryptedKey)
                .putString("${keyName}_iv", encryptedData.iv)
                .apply()
            
            Log.d("SecureApiKeyManager", "API 密鑰 '$keyName' 已安全存儲")
        } catch (e: Exception) {
            Log.e("SecureApiKeyManager", "存儲密鑰失敗", e)
            throw e
        }
    }
    
    /**
     * 讀取並解密 API 密鑰
     */
    fun getApiKey(keyName: String): String? {
        return try {
            val encryptedKey = sharedPreferences.getString("${keyName}_encrypted", null)
            val ivString = sharedPreferences.getString("${keyName}_iv", null)
            
            if (encryptedKey == null || ivString == null) {
                return null
            }
            
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val iv = Base64.decode(ivString, Base64.DEFAULT)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            
            val encryptedBytes = Base64.decode(encryptedKey, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            Log.e("SecureApiKeyManager", "讀取密鑰失敗", e)
            null
        }
    }
    
    /**
     * 刪除密鑰
     */
    fun deleteApiKey(keyName: String) {
        sharedPreferences.edit()
            .remove("${keyName}_encrypted")
            .remove("${keyName}_iv")
            .apply()
    }
    
    /**
     * 加密數據模型
     */
    private data class EncryptedData(
        val encryptedKey: String,
        val iv: String
    )
}
```

##### 使用 SecureApiKeyManager

```kotlin
// app/src/main/java/com/youthcareerguide/app/interview/service/BaiduAIService.kt

class BaiduAIService private constructor(private val context: Context) {
    
    private val secureKeyManager = SecureApiKeyManager(context)
    
    // ✅ 從安全存儲讀取
    private val apiKey: String by lazy {
        secureKeyManager.getApiKey("baidu_api_key") ?: ""
    }
    
    private val qianfanApiKey: String by lazy {
        secureKeyManager.getApiKey("qianfan_api_key") ?: ""
    }
    
    init {
        // 首次啟動時，從 BuildConfig 遷移到 KeyStore
        migrateApiKeysToSecureStorage()
    }
    
    /**
     * 首次啟動時遷移密鑰
     */
    private fun migrateApiKeysToSecureStorage() {
        // 檢查是否已遷移
        val prefs = context.getSharedPreferences("api_migration", Context.MODE_PRIVATE)
        if (prefs.getBoolean("migrated", false)) {
            return
        }
        
        // 從 BuildConfig 讀取並存儲到 KeyStore
        if (BuildConfig.BAIDU_API_KEY.isNotBlank()) {
            secureKeyManager.storeApiKey("baidu_api_key", BuildConfig.BAIDU_API_KEY)
        }
        if (BuildConfig.BAIDU_QIANFAN_API_KEY.isNotBlank()) {
            secureKeyManager.storeApiKey("qianfan_api_key", BuildConfig.BAIDU_QIANFAN_API_KEY)
        }
        
        // 標記已遷移
        prefs.edit().putBoolean("migrated", true).apply()
        Log.d(TAG, "✅ API 密鑰已遷移到安全存儲")
    }
}
```

#### 階段 2 完成檢查清單

- [ ] 創建 `SecureApiKeyManager` 類
- [ ] 實現加密/解密邏輯
- [ ] 測試 KeyStore 功能
- [ ] 更新所有服務使用 KeyStore
- [ ] 驗證安全性提升

---

### 階段 3：長期最佳實踐（1-2 週）🚀

**目標**: 使用後端代理，密鑰不存在客戶端

#### 架構設計

```
Android App → 後端服務器 → 第三方 API
             (API Key)
```

優勢:
- ✅ 密鑰永遠不會暴露
- ✅ 可以實時撤銷訪問
- ✅ 可以監控和限流
- ✅ 可以統計使用量

#### 後端 API 設計

```kotlin
// 後端 (Spring Boot/Ktor)
@PostMapping("/api/ocr/recognize")
fun recognizeText(
    @RequestHeader("Authorization") userToken: String,
    @RequestBody request: OcrRequest
): OcrResponse {
    // 1. 驗證用戶 token
    val user = userService.validateToken(userToken)
    
    // 2. 檢查配額
    if (!quotaService.checkQuota(user.id, "ocr")) {
        throw QuotaExceededException()
    }
    
    // 3. 調用百度 OCR (密鑰存在後端)
    val result = baiduOcrClient.recognize(
        apiKey = env.BAIDU_OCR_API_KEY,  // 後端環境變量
        image = request.image
    )
    
    // 4. 記錄使用量
    usageService.recordUsage(user.id, "ocr")
    
    return result
}
```

```kotlin
// Android 客戶端
class OcrRepository @Inject constructor(
    private val apiService: AppApiService
) {
    suspend fun recognizeText(imageBase64: String): Result<OcrResult> {
        return try {
            val response = apiService.recognizeText(
                OcrRequest(image = imageBase64)
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### 階段 3 完成檢查清單

- [ ] 設計後端 API 接口
- [ ] 實現用戶認證
- [ ] 實現配額管理
- [ ] 實現 OCR 代理端點
- [ ] 實現 AI 對話代理端點
- [ ] 客戶端遷移到新 API
- [ ] 監控和日誌

---

## 🧪 測試計劃

### 1. 階段 1 測試

```kotlin
@Test
fun testBuildConfigApiKeys() {
    // 驗證 BuildConfig 能讀取密鑰
    assertNotNull(BuildConfig.BAIDU_OCR_API_KEY)
    assertNotEquals("", BuildConfig.BAIDU_OCR_API_KEY)
    
    // 驗證 strings.xml 不包含真實密鑰
    val apiKey = context.getString(R.string.baidu_api_key)
    assertTrue(apiKey.contains("local.properties"))
}
```

### 2. 階段 2 測試

```kotlin
@Test
fun testSecureApiKeyManager() {
    val manager = SecureApiKeyManager(context)
    
    // 存儲密鑰
    manager.storeApiKey("test_key", "secret_value")
    
    // 讀取密鑰
    val retrieved = manager.getApiKey("test_key")
    assertEquals("secret_value", retrieved)
    
    // 刪除密鑰
    manager.deleteApiKey("test_key")
    assertNull(manager.getApiKey("test_key"))
}
```

### 3. 安全性測試

```bash
# 反編譯 APK 檢查密鑰
./apktool d app-debug.apk -o decompiled

# 搜索密鑰特徵
grep -r "api_key" decompiled/
grep -r "secret" decompiled/

# 階段 1：應該在 BuildConfig.smali 中找到（Base64 編碼）
# 階段 2：應該找不到明文密鑰
```

---

## 📊 安全性對比

| 方案 | 提取難度 | 工具需求 | 時間成本 | 安全等級 |
|------|---------|---------|---------|---------|
| strings.xml | ⭐ | APKTool | 1 分鐘 | ❌ 極低 |
| BuildConfig | ⭐⭐ | jadx/JEB | 5 分鐘 | ⚠️ 低 |
| KeyStore | ⭐⭐⭐⭐ | Root + Frida | 數小時 | ✅ 高 |
| 後端代理 | ⭐⭐⭐⭐⭐ | 黑客 + 伺服器 | 幾乎不可能 | ✅ 極高 |

---

## 🚀 實施時間表

```
第 1-2 天: 階段 1 - BuildConfig 遷移 ⚡
  ├─ Day 1 上午: 更新 build.gradle 和 strings.xml
  ├─ Day 1 下午: 修改所有服務類
  ├─ Day 2 上午: 測試和調試
  └─ Day 2 下午: 文檔更新

第 3-7 天: 階段 2 - KeyStore 實現 🔒 (可選)
  ├─ Day 3-4: 開發 SecureApiKeyManager
  ├─ Day 5-6: 整合到現有服務
  └─ Day 7: 測試和驗證

第 2-3 週: 階段 3 - 後端代理 🚀 (長期)
  ├─ Week 2: 後端 API 開發
  └─ Week 3: 客戶端遷移和測試
```

---

## 📚 參考資源

- [Android KeyStore System](https://developer.android.com/training/articles/keystore)
- [Storing Secret Keys in Android](https://developer.android.com/privacy-and-security/cryptography)
- [OWASP Mobile Security](https://owasp.org/www-project-mobile-security/)

---

**立即開始**: 執行階段 1 (1-2 天即可大幅提升安全性)

