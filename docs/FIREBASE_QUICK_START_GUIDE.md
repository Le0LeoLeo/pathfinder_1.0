# Firebase 大學資料庫 - 快速開始指南

## 📋 目錄

1. [環境準備](#環境準備)
2. [Firebase 專案設定](#firebase-專案設定)
3. [Android 專案整合](#android-專案整合)
4. [基本使用](#基本使用)
5. [資料遷移](#資料遷移)
6. [測試驗證](#測試驗證)
7. [常見問題](#常見問題)

---

## 🚀 環境準備

### 必要條件

- Android Studio Arctic Fox 或更新版本
- Kotlin 1.8+
- Gradle 8.0+
- Google 帳號（用於 Firebase Console）
- 最低 Android SDK 26（Android 8.0）

### 檢查清單

- [ ] 已安裝 Android Studio
- [ ] 已安裝 Google Play Services
- [ ] 有穩定的網路連線
- [ ] 已準備 Google 帳號

---

## 🔥 Firebase 專案設定

### 步驟 1：建立 Firebase 專案

1. 前往 [Firebase Console](https://console.firebase.google.com/)
2. 點擊「新增專案」
3. 輸入專案名稱：`YouthCareerGuide-University-DB`
4. 選擇是否啟用 Google Analytics（建議啟用）
5. 選擇 Analytics 位置：台灣
6. 點擊「建立專案」

### 步驟 2：啟用 Firebase 服務

#### 2.1 啟用 Cloud Firestore

```
1. 在 Firebase Console 左側選單選擇「Firestore Database」
2. 點擊「建立資料庫」
3. 選擇「以測試模式啟動」（稍後會部署安全規則）
4. 選擇位置：asia-east1（台灣）
5. 點擊「啟用」
```

#### 2.2 啟用 Authentication

```
1. 在左側選單選擇「Authentication」
2. 點擊「開始使用」
3. 啟用「電子郵件/密碼」登入方式
4. （可選）啟用 Google 登入
```

#### 2.3 ~~啟用 Storage~~（零成本方案不需要）

```
❌ 不啟用 Storage
✅ 圖片使用外部 URL（大學官網、免費圖床等）
💰 節省成本：完全免費
```

### 步驟 3：新增 Android 應用程式

```
1. 在 Firebase Console 點擊「新增應用程式」圖示（Android 圖示）
2. 輸入套件名稱：com.youthcareerguide.app
3. 輸入應用程式暱稱：Youth Career Guide（可選）
4. 輸入 SHA-1 簽章（可選，但建議設定）
5. 點擊「註冊應用程式」
6. 下載 google-services.json 檔案
```

#### 取得 SHA-1 簽章（Windows）

```powershell
# Debug 簽章
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android

# Release 簽章（如果有的話）
keytool -list -v -keystore "path\to\your\release.keystore" -alias your_alias
```

---

## 📱 Android 專案整合

### 步驟 1：放置 google-services.json

```
將下載的 google-services.json 檔案放到：
D:\APP_CPA\主介面\app\google-services.json
```

### 步驟 2：更新 Gradle 配置

#### 2.1 專案級 build.gradle

```gradle
// build.gradle (Project level)
buildscript {
    dependencies {
        // 新增 Google Services plugin
        classpath 'com.google.gms:google-services:4.4.0'
    }
}
```

#### 2.2 應用程式級 build.gradle

```gradle
// app/build.gradle
plugins {
    id 'com.android.application'
    id 'org.jetbrains.kotlin.android'
    id 'com.google.gms.google-services'  // ✅ 新增此行
    // ... 其他 plugins
}

dependencies {
    // Firebase BOM (Bill of Materials)
    implementation platform('com.google.firebase:firebase-bom:32.5.0')
    
    // Firebase 服務
    implementation 'com.google.firebase:firebase-analytics-ktx'
    implementation 'com.google.firebase:firebase-firestore-ktx'
    implementation 'com.google.firebase:firebase-auth-ktx'
    implementation 'com.google.firebase:firebase-storage-ktx'
    
    // Kotlin 協程支援
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3'
}
```

#### 2.3 core:data 模組 build.gradle

```gradle
// core/data/build.gradle
dependencies {
    // Firebase
    implementation platform('com.google.firebase:firebase-bom:32.5.0')
    implementation 'com.google.firebase:firebase-firestore-ktx'
    implementation 'com.google.firebase:firebase-auth-ktx'
    
    // 其他現有依賴...
}
```

### 步驟 3：同步專案

```
1. 點擊 Android Studio 工具列的「Sync Project with Gradle Files」
2. 等待同步完成
3. 確認沒有錯誤訊息
```

---

## 💻 基本使用

### 1. 初始化 Firebase

#### Application 類別初始化

```kotlin
// app/src/main/java/com/youthcareerguide/app/YouthCareerGuideApp.kt

import android.app.Application
import com.youthcareerguide.core.data.firebase.FirebaseConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class YouthCareerGuideApp : Application() {
    
    private lateinit var firebaseConfig: FirebaseConfig
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化 Firebase
        firebaseConfig = FirebaseConfig(this)
        firebaseConfig.initialize()
    }
}
```

### 2. 查詢大學資料

```kotlin
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import kotlinx.coroutines.launch

class UniversityViewModel(
    private val repository: FirebaseUniversityRepository
) : ViewModel() {
    
    private val _universities = MutableStateFlow<List<FirebaseUniversity>>(emptyList())
    val universities: StateFlow<List<FirebaseUniversity>> = _universities
    
    // 獲取所有大學
    fun loadUniversities() {
        viewModelScope.launch {
            repository.getAllUniversities().onSuccess { universities ->
                _universities.value = universities
            }.onFailure { e ->
                Log.e("ViewModel", "載入失敗", e)
            }
        }
    }
    
    // 搜尋大學
    fun searchUniversities(query: String) {
        viewModelScope.launch {
            repository.searchUniversities(query).onSuccess { results ->
                _universities.value = results
            }
        }
    }
    
    // 按城市篩選
    fun filterByCity(city: String) {
        viewModelScope.launch {
            repository.getUniversitiesByCity(city).onSuccess { results ->
                _universities.value = results
            }
        }
    }
    
    // 複雜篩選
    fun filterUniversities(city: String?, maxTuition: Int?) {
        viewModelScope.launch {
            val filters = UniversityFilters(
                city = city,
                maxTuition = maxTuition,
                sortBy = SortField.RANKING_ASC
            )
            repository.filterUniversities(filters).onSuccess { results ->
                _universities.value = results
            }
        }
    }
}
```

### 3. 即時監聽資料變更

```kotlin
// 監聽大學資料變更
fun observeUniversities() {
    viewModelScope.launch {
        repository.observeUniversities()
            .catch { e ->
                Log.e("ViewModel", "監聽失敗", e)
            }
            .collect { universities ->
                _universities.value = universities
            }
    }
}
```

### 4. 使用者認證

```kotlin
import com.youthcareerguide.core.data.firebase.FirebaseUserManager

class AuthViewModel(
    private val userManager: FirebaseUserManager
) : ViewModel() {
    
    // 註冊
    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            userManager.signUp(email, password, displayName).onSuccess { user ->
                Log.i("Auth", "註冊成功: ${user.email}")
            }.onFailure { e ->
                Log.e("Auth", "註冊失敗", e)
            }
        }
    }
    
    // 登入
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            userManager.signIn(email, password).onSuccess { user ->
                Log.i("Auth", "登入成功: ${user.email}")
            }.onFailure { e ->
                Log.e("Auth", "登入失敗", e)
            }
        }
    }
    
    // 登出
    fun signOut() {
        userManager.signOut()
    }
}
```

### 5. 收藏管理

```kotlin
// 新增收藏
fun addFavorite(universityId: String) {
    viewModelScope.launch {
        userManager.addFavorite(
            universityId = universityId,
            notes = "我的第一志願",
            tags = listOf("資工系", "台北")
        ).onSuccess { favoriteId ->
            Log.i("Favorite", "收藏成功: $favoriteId")
        }
    }
}

// 獲取收藏列表
fun loadFavorites() {
    viewModelScope.launch {
        userManager.getFavorites().onSuccess { favorites ->
            // 處理收藏列表
        }
    }
}

// 檢查是否已收藏
fun checkFavorite(universityId: String) {
    viewModelScope.launch {
        userManager.isFavorite(universityId).onSuccess { isFav ->
            // 更新 UI
        }
    }
}
```

---

## 🔄 資料遷移

### 步驟 1：準備遷移

```kotlin
import com.youthcareerguide.core.data.firebase.FirebaseMigrationService

class MigrationActivity : AppCompatActivity() {
    
    private lateinit var migrationService: FirebaseMigrationService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化遷移服務
        migrationService = FirebaseMigrationService(
            roomDatabase = AppDatabase.getInstance(this),
            firestore = FirebaseFirestore.getInstance()
        )
    }
}
```

### 步驟 2：執行遷移

```kotlin
// 方法 1：簡單遷移
fun startMigration() {
    lifecycleScope.launch {
        val result = migrationService.migrateAllData()
        
        if (result.success) {
            Toast.makeText(this@MigrationActivity, 
                "遷移成功！", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this@MigrationActivity, 
                "遷移失敗: ${result.errors.firstOrNull()}", 
                Toast.LENGTH_LONG).show()
        }
    }
}

// 方法 2：帶進度監聽的遷移
fun startMigrationWithProgress() {
    lifecycleScope.launch {
        val listener = object : FirebaseMigrationService.MigrationProgressListener {
            override fun onProgress(current: Int, total: Int, message: String) {
                runOnUiThread {
                    progressBar.progress = current
                    statusText.text = message
                }
            }
            
            override fun onComplete(result: FirebaseMigrationService.MigrationResult) {
                runOnUiThread {
                    val report = MigrationUtils.generateReport(result)
                    Log.i("Migration", report)
                    Toast.makeText(this@MigrationActivity, 
                        "遷移完成！", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onError(error: String) {
                runOnUiThread {
                    Toast.makeText(this@MigrationActivity, 
                        "錯誤: $error", Toast.LENGTH_LONG).show()
                }
            }
        }
        
        migrationService.migrateAllData(listener)
    }
}
```

### 步驟 3：驗證遷移

```kotlin
// 驗證資料完整性
fun validateMigration() {
    lifecycleScope.launch {
        val validation = migrationService.validateMigration()
        
        if (validation.isValid) {
            Log.i("Migration", "✅ 驗證通過")
            Log.i("Migration", "Room 資料: ${validation.roomCount}")
            Log.i("Migration", "Firestore 資料: ${validation.firestoreCount}")
        } else {
            Log.e("Migration", "❌ 驗證失敗")
            Log.e("Migration", validation.message)
        }
    }
}
```

---

## 🧪 測試驗證

### 1. 連線測試

```kotlin
fun testFirebaseConnection() {
    lifecycleScope.launch {
        val isConnected = migrationService.testConnection()
        
        if (isConnected) {
            Log.i("Test", "✅ Firebase 連線正常")
        } else {
            Log.e("Test", "❌ Firebase 連線失敗")
        }
    }
}
```

### 2. 查詢測試

```kotlin
fun testQuery() {
    lifecycleScope.launch {
        // 測試獲取所有大學
        repository.getAllUniversities().onSuccess { universities ->
            Log.i("Test", "✅ 成功載入 ${universities.size} 所大學")
        }.onFailure { e ->
            Log.e("Test", "❌ 查詢失敗", e)
        }
        
        // 測試搜尋
        repository.searchUniversities("台灣").onSuccess { results ->
            Log.i("Test", "✅ 搜尋結果: ${results.size} 筆")
        }
    }
}
```

### 3. 認證測試

```kotlin
fun testAuthentication() {
    lifecycleScope.launch {
        // 測試註冊
        userManager.signUp(
            email = "test@example.com",
            password = "Test123456",
            displayName = "測試用戶"
        ).onSuccess {
            Log.i("Test", "✅ 註冊成功")
            
            // 測試登出
            userManager.signOut()
            
            // 測試登入
            userManager.signIn("test@example.com", "Test123456").onSuccess {
                Log.i("Test", "✅ 登入成功")
            }
        }
    }
}
```

---

## 🔧 部署 Security Rules

### 步驟 1：安裝 Firebase CLI

```powershell
# Windows（使用 npm）
npm install -g firebase-tools

# 登入
firebase login
```

### 步驟 2：初始化 Firebase 專案

```powershell
# 在專案根目錄執行
cd D:\APP_CPA\主介面

# 初始化
firebase init firestore
```

選擇：
- 使用現有專案
- 選擇您的 Firebase 專案
- Firestore rules 檔案：`docs/firestore.rules`
- Firestore indexes 檔案：`docs/firestore.indexes.json`

### 步驟 3：部署規則

```powershell
# 部署 Security Rules
firebase deploy --only firestore:rules

# 部署索引
firebase deploy --only firestore:indexes

# 同時部署規則和索引
firebase deploy --only firestore
```

---

## ❓ 常見問題

### Q1: google-services.json 找不到

**A:** 確保檔案放在正確位置：
```
D:\APP_CPA\主介面\app\google-services.json
```

如果仍然有問題，檢查 .gitignore 是否誤將其排除。

### Q2: Firestore 連線超時

**A:** 檢查以下項目：
1. 網路連線是否正常
2. Firebase 專案是否正確配置
3. 是否啟用了 Firestore
4. 防火牆是否阻擋連線

### Q3: 安全規則拒絕存取

**A:** 
1. 確認已部署最新的 security rules
2. 檢查使用者是否已登入
3. 驗證使用者角色是否正確

```kotlin
// 檢查使用者狀態
val isSignedIn = userManager.isSignedIn
val userRole = userManager.getUserRole().getOrNull()
Log.i("Debug", "已登入: $isSignedIn, 角色: ${userRole?.role}")
```

### Q4: 資料遷移失敗

**A:** 
1. 檢查 Room 資料庫是否有資料
2. 確認 Firebase 連線正常
3. 查看錯誤日誌：

```kotlin
val result = migrationService.migrateAllData()
if (!result.success) {
    result.errors.forEach { error ->
        Log.e("Migration", error)
    }
}
```

### Q5: 查詢效能緩慢

**A:**
1. 確認已建立必要的索引
2. 使用 Firebase Console 檢查建議的索引
3. 啟用離線持久化：

```kotlin
val settings = firestoreSettings {
    isPersistenceEnabled = true
    cacheSizeBytes = FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED
}
firestore.firestoreSettings = settings
```

---

## 📚 下一步

恭喜！您已經完成 Firebase 大學資料庫的基本設定。

接下來可以：

1. 📖 閱讀 [完整技術文檔](./FIREBASE_UNIVERSITY_DATABASE_REDESIGN.md)
2. 🔒 設定更嚴格的 [安全規則](./firestore.rules)
3. 📊 整合 [Firebase Analytics](https://firebase.google.com/docs/analytics)
4. 🚀 部署到生產環境

---

## 🆘 需要幫助？

- 📧 Email: support@youthcareerguide.com
- 📝 提交 Issue: [GitHub Issues](https://github.com/your-repo/issues)
- 💬 討論區: [GitHub Discussions](https://github.com/your-repo/discussions)

---

**文檔版本**: 1.0  
**最後更新**: 2024-10-25  
**作者**: Youth Career Guide 開發團隊

