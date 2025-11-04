# Firebase 數據自動導入指南

## 概述

應用程式現在會在啟動時**自動檢查並導入** Firebase Firestore 測試數據。

## ✨ 新增功能

### 1. **自動數據導入**
- 應用程式啟動時自動檢查 Firestore 是否有大學數據
- 如果沒有數據，自動導入 10 所台灣頂尖大學的測試數據
- 過程完全自動，無需手動操作

### 2. **已導入的大學數據**

包含以下 10 所大學：

1. **國立台灣大學** (NTU) - 台北市
2. **國立清華大學** (NTHU) - 新竹市  
3. **國立陽明交通大學** (NYCU) - 新竹市
4. **國立成功大學** (NCKU) - 台南市
5. **國立政治大學** (NCCU) - 台北市
6. **國立中央大學** (NCU) - 桃園市
7. **國立中山大學** (NSYSU) - 高雄市
8. **國立台灣師範大學** (NTNU) - 台北市
9. **國立台灣科技大學** (NTUST) - 台北市
10. **國立中興大學** (NCHU) - 台中市

### 3. **數據內容**

每所大學包含：
- ✅ 基本資訊（名稱、城市、地址、網站）
- ✅ 排名資訊（國內排名、QS 排名、Times 排名）
- ✅ 聯絡資訊（電話、電子郵件）
- ✅ 學費資訊（大學部、研究所、每學期/每年）
- ✅ 創立年份

## 🚀 使用方式

### 方式 1：自動導入（推薦）

1. **確保 Firebase 已正確配置**
   - `google-services.json` 已放置在 `app/` 目錄
   - Firebase Console 中的安全規則已更新為測試模式

2. **重新安裝應用程式**
   ```bash
   .\gradlew.bat installDebug
   ```

3. **啟動應用程式**
   - 應用程式會自動檢查並導入數據
   - 過程約需 10-15 秒

4. **查看日誌（可選）**
   ```bash
   adb logcat -s YouthCareerGuideApp:D FirebaseDataImporter:D
   ```
   
   成功導入會看到：
   ```
   YouthCareerGuideApp: 🔍 檢查 Firestore 數據...
   YouthCareerGuideApp: 📦 Firestore 無數據，開始導入測試數據...
   FirebaseDataImporter: ✅ 成功導入: 國立台灣大學
   FirebaseDataImporter: ✅ 成功導入: 國立清華大學
   ...
   YouthCareerGuideApp: ✅ 成功導入 10 所大學數據
   ```

### 方式 2：使用測試畫面（開發用）

已創建 `FirebaseTestScreen` Composable 組件，可用於：
- 檢查 Firestore 數據狀態
- 手動觸發數據導入
- 載入並顯示大學列表

**集成方式**：在您的導航系統中添加此畫面

## 📂 新增的檔案

### 1. `app/src/main/java/com/youthcareerguide/app/firebase/FirebaseDataImporter.kt`
**功能**：
- 檢查 Firestore 是否有數據
- 導入測試大學數據
- 包含 10 所大學的完整資料

**主要方法**：
```kotlin
// 檢查是否有數據
suspend fun hasData(): Boolean

// 導入測試數據
suspend fun importSampleData(): Result<Int>
```

### 2. `app/src/main/java/com/youthcareerguide/app/di/RepositoryProvider.kt`
**功能**：
- 替代 Hilt 的手動依賴注入
- 提供 Repository 單例實例

**使用方式**：
```kotlin
// 獲取 UniversityRepository
val repository = RepositoryProvider.getUniversityRepository()

// 載入大學資料
val result = repository.getAll(limit = 20)
```

### 3. `app/src/main/java/com/youthcareerguide/app/ui/FirebaseTestScreen.kt`
**功能**：
- Compose UI 測試畫面
- 手動測試 Firebase 連接
- 顯示導入狀態和大學列表

## 🔧 Application 類修改

更新了 `YouthCareerGuideApplication`:

```kotlin
class YouthCareerGuideApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // 初始化 Firebase
        FirebaseApp.initializeApp(this)
        
        // 其他初始化...
        
        // 🆕 自動檢查並導入數據
        checkAndImportFirebaseData()
    }
    
    private fun checkAndImportFirebaseData() {
        // 後台執行，不阻塞主線程
        applicationScope.launch(Dispatchers.IO) {
            val importer = FirebaseDataImporter()
            if (!importer.hasData()) {
                importer.importSampleData()
            }
        }
    }
}
```

## 📊 數據載入示例

### 在 ViewModel 中使用

```kotlin
class UniversityViewModel : ViewModel() {
    private val repository = RepositoryProvider.getUniversityRepository()
    
    fun loadUniversities() {
        viewModelScope.launch {
            val result = repository.getAll(limit = 20)
            
            result.fold(
                onSuccess = { universities ->
                    // 成功載入
                    Log.d("ViewModel", "載入 ${universities.size} 所大學")
                },
                onFailure = { error ->
                    // 處理錯誤
                    Log.e("ViewModel", "載入失敗", error)
                }
            )
        }
    }
}
```

### 在 Compose UI 中使用

```kotlin
@Composable
fun UniversityListScreen() {
    val repository = remember { RepositoryProvider.getUniversityRepository() }
    var universities by remember { mutableStateOf<List<University>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        repository.getAll().fold(
            onSuccess = { universities = it },
            onFailure = { /* 處理錯誤 */ }
        )
    }
    
    LazyColumn {
        items(universities) { university ->
            Text(text = university.name)
        }
    }
}
```

## ⚠️ 重要提示

### 1. **Firebase 安全規則**
確保您的 Firestore 安全規則允許讀寫（測試模式）：

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

### 2. **網路連接**
- 數據導入需要網路連接
- 如果導入失敗，應用程式會記錄錯誤但不會崩潰
- 下次啟動時會再次嘗試

### 3. **首次啟動**
- 首次啟動時數據導入約需 10-15 秒
- 導入過程在後台執行，不會影響 UI
- 之後啟動會跳過導入（檢測到已有數據）

## 🐛 故障排除

### 問題 1：數據未導入
**檢查**：
1. 查看 logcat 輸出：
   ```bash
   adb logcat | findstr "Firebase"
   ```
2. 確認網路連接正常
3. 確認 Firebase Console 中的安全規則已更新

### 問題 2：權限錯誤
**解決方案**：
1. 在 Firebase Console 更新安全規則為測試模式
2. 等待 1-2 分鐘讓規則生效
3. 重新啟動應用程式

### 問題 3：載入不到數據
**檢查**：
1. 數據是否已成功導入（查看 Firestore Console）
2. Repository 是否正確初始化
3. 查看詳細錯誤訊息

## 📝 日誌訊息說明

| 訊息 | 意義 |
|------|------|
| `🔍 檢查 Firestore 數據...` | 開始檢查數據 |
| `📦 Firestore 無數據，開始導入...` | 檢測到無數據，開始導入 |
| `✅ Firestore 已有數據，跳過導入` | 已有數據，不需要導入 |
| `✅ 成功導入: [大學名稱]` | 單個大學導入成功 |
| `❌ 導入失敗: [大學名稱]` | 單個大學導入失敗 |
| `🎉 數據導入完成: X/10 所大學` | 導入過程完成 |

## 🎯 下一步

1. **驗證數據導入**
   - 啟動應用程式
   - 查看 logcat 確認導入成功

2. **在 UI 中顯示大學列表**
   - 使用 `RepositoryProvider.getUniversityRepository()`
   - 調用 `getAll()` 或 `search()` 方法

3. **添加更多數據（可選）**
   - 修改 `FirebaseDataImporter.getSampleUniversities()`
   - 添加更多大學或詳細資訊

4. **生產環境準備**
   - 更新 Firestore 安全規則為生產模式
   - 使用 Firebase Admin SDK 批量導入完整數據

---

**最後更新**: 2024-10-25  
**版本**: v1.0.0

## 相關文檔

- [FIREBASE_SETUP_INSTRUCTIONS.md](FIREBASE_SETUP_INSTRUCTIONS.md) - Firebase 設置指南
- [README_FIREBASE.md](README_FIREBASE.md) - Firebase 整合文檔

