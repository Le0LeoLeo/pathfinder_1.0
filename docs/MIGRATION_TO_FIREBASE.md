# 🔄 大學資料遷移指南：從 Room 到 Firebase

> **日期**：2024-10-25  
> **作者**：Youth Career Guide Team  
> **目標**：將大學資料從本地 Room 資料庫遷移到 Firebase Firestore

---

## 📋 遷移概覽

### 為什麼要遷移？

| 功能 | Room (舊方案) | Firebase (新方案) |
|------|-------------|------------------|
| **資料同步** | ❌ 僅本地 | ✅ 雲端即時同步 |
| **多設備支援** | ❌ 不支援 | ✅ 完全支援 |
| **資料更新** | ❌ 需要應用更新 | ✅ 即時更新 |
| **離線支援** | ✅ 完全離線 | ✅ 自動快取 |
| **成本** | 免費 | **免費**（50k 讀/天） |
| **維護成本** | 高（需要數據庫遷移） | 低（雲端管理） |

### 遷移範圍

**移除（不再使用）：**
- ❌ `University` Room Entity
- ❌ `UniversityDao`
- ❌ `UniversityFavorite` Room Entity
- ❌ `UniversityFavoriteDao`
- ❌ `UniversityNews` Room Entity
- ❌ `UniversityNewsDao`
- ❌ `DatabaseInitializer` (大學資料部分)
- ❌ `ChineseUniversitiesData` (靜態資料)

**保留（其他功能）：**
- ✅ `User` Entity
- ✅ `InterviewQuestion` / `InterviewResult` Entity
- ✅ `Resume` Entity
- ✅ 其他非大學相關的本地資料

**新增（Firebase）：**
- ✅ `FirebaseUniversityRepository`
- ✅ `FirebaseUniversity` Model
- ✅ `FirebaseDepartment` Model
- ✅ Firebase 查詢和篩選功能

---

## 🗺️ 資料結構對比

### Room 舊結構

```kotlin
@Entity(tableName = "universities")
data class University(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val city: String,
    val ranking: Int,
    val tuition: Int,
    // ...
)
```

### Firebase 新結構

```kotlin
data class FirebaseUniversity(
    @DocumentId val id: String = "",
    @PropertyName("name") val name: String = "",
    @PropertyName("city") val city: String = "",
    @PropertyName("ranking") val ranking: Ranking? = null,
    @PropertyName("tuition") val tuition: Tuition? = null,
    // ...
)
```

**主要差異：**
- ✅ ID 從 `Int` 改為 `String`（Firestore 文檔 ID）
- ✅ `ranking` 從單個 `Int` 改為 `Ranking` 對象（支持多個排名來源）
- ✅ `tuition` 從單個 `Int` 改為 `Tuition` 對象（支持學期/年費）
- ✅ 新增 `departments` 子集合（學系資料）

---

## 🚀 遷移步驟

### Step 1：更新 `AppDatabase`（移除 University）

**檔案：** `core/data/src/main/java/com/youthcareerguide/core/data/database/AppDatabase.kt`

```kotlin
@Database(
    entities = [
        User::class,
        InterviewQuestion::class,
        InterviewResult::class,
        // ❌ University::class,  // 已移除
        // ❌ UniversityFavorite::class,  // 已移除
        // ❌ UniversityNews::class,  // 已移除
        Resume::class
    ],
    version = 7,  // 版本號增加
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun interviewDao(): InterviewDao
    // ❌ abstract fun universityDao(): UniversityDao  // 已移除
    // ❌ abstract fun universityFavoriteDao(): UniversityFavoriteDao  // 已移除
    // ❌ abstract fun universityNewsDao(): UniversityNewsDao  // 已移除
    abstract fun resumeDao(): ResumeDao
}
```

---

### Step 2：更新 `UniversityRepository`（使用 Firebase）

**檔案：** `core/data/src/main/java/com/youthcareerguide/core/data/repository/UniversityRepository.kt`

**舊代碼（Room）：**
```kotlin
class UniversityRepository(private val dao: UniversityDao) {
    fun search(query: String, sort: SortOption): Flow<List<University>> {
        // Room 查詢...
    }
}
```

**新代碼（Firebase）：**
```kotlin
class UniversityRepository @Inject constructor(
    private val firebaseRepo: FirebaseUniversityRepository
) {
    suspend fun search(query: String, sort: SortOption): Result<List<FirebaseUniversity>> {
        return firebaseRepo.searchUniversities(query, sort)
    }
    
    suspend fun getAll(): Result<List<FirebaseUniversity>> {
        return firebaseRepo.getAllUniversities()
    }
    
    fun observeUniversities(): Flow<List<FirebaseUniversity>> {
        return firebaseRepo.observeUniversities()
    }
}
```

---

### Step 3：更新 ViewModel

**檔案：** `app/src/main/java/com/youthcareerguide/app/ui/university/UniversityFragment.kt`

**舊代碼：**
```kotlin
private fun initializeDatabase() {
    val database = AppDatabase.getDatabase(requireContext())
    universityDao = database.universityDao()
    universityRepository = UniversityRepository(universityDao!!)
}
```

**新代碼：**
```kotlin
private fun initializeRepository() {
    val firestore = FirebaseFirestore.getInstance()
    val firebaseRepo = FirebaseUniversityRepository(firestore)
    universityRepository = UniversityRepository(firebaseRepo)
}
```

---

### Step 4：更新數據加載邏輯

**舊代碼（Flow）：**
```kotlin
lifecycleScope.launch {
    universityRepository.all().collect { universities ->
        universityAdapter?.submitList(universities)
    }
}
```

**新代碼（Suspend Function）：**
```kotlin
lifecycleScope.launch {
    universityRepository.getAll().fold(
        onSuccess = { universities ->
            universityAdapter?.submitList(universities)
        },
        onFailure = { error ->
            Log.e("University", "Failed to load", error)
        }
    )
}
```

**新代碼（Flow - 即時監聽）：**
```kotlin
lifecycleScope.launch {
    universityRepository.observeUniversities().collect { universities ->
        universityAdapter?.submitList(universities)
    }
}
```

---

### Step 5：更新搜尋和排序

**舊代碼：**
```kotlin
fun search(query: String, sort: SortOption): Flow<List<University>> {
    val like = "%${query.trim()}%"
    return when (sort) {
        SortOption.RANKING_ASC -> dao.searchByRankingAsc(like)
        // ...
    }
}
```

**新代碼：**
```kotlin
suspend fun search(query: String, sort: SortOption): Result<List<FirebaseUniversity>> {
    return firebaseRepo.searchUniversities(
        query = query,
        sortBy = sort.toFirebaseSort()
    )
}

// 轉換排序選項
private fun SortOption.toFirebaseSort(): String {
    return when (this) {
        SortOption.RANKING_ASC -> "ranking.domestic"
        SortOption.NAME_ASC -> "name"
        SortOption.TUITION_ASC -> "tuition.undergraduate.perYear"
        // ...
    }
}
```

---

## 📊 Firestore 資料結構

### 集合結構

```
universities (collection)
├── uni_001 (document)
│   ├── name: "國立臺灣大學"
│   ├── city: "台北市"
│   ├── ranking: {domestic: 1, qs: 68}
│   ├── tuition: {undergraduate: {perYear: 56000}}
│   └── departments (subcollection)
│       ├── dept_cs_001
│       ├── dept_ee_001
│       └── ...
├── uni_002 (document)
└── ...
```

### 安全規則

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // 大學資料：所有人可讀，僅管理員可寫
    match /universities/{universityId} {
      allow read: if true;  // 公開讀取
      allow write: if request.auth != null 
        && request.auth.token.admin == true;  // 僅管理員
      
      // 學系資料
      match /departments/{deptId} {
        allow read: if true;
        allow write: if request.auth != null 
          && request.auth.token.admin == true;
      }
    }
    
    // 用戶收藏：只能訪問自己的收藏
    match /favorites/{userId} {
      allow read, write: if request.auth != null 
        && request.auth.uid == userId;
    }
  }
}
```

---

## 🧪 測試遷移

### 1. 測試 Firebase 連接

```kotlin
lifecycleScope.launch {
    val firestore = FirebaseFirestore.getInstance()
    val repo = FirebaseUniversityRepository(firestore)
    
    repo.getAllUniversities().fold(
        onSuccess = { universities ->
            Log.d("Migration", "✅ Loaded ${universities.size} universities")
        },
        onFailure = { error ->
            Log.e("Migration", "❌ Failed to load", error)
        }
    )
}
```

### 2. 測試搜尋功能

```kotlin
lifecycleScope.launch {
    repo.searchUniversities(
        query = "台大",
        sortBy = "ranking.domestic"
    ).fold(
        onSuccess = { results ->
            Log.d("Migration", "✅ Found ${results.size} universities")
        },
        onFailure = { error ->
            Log.e("Migration", "❌ Search failed", error)
        }
    )
}
```

---

## 📦 資料導入 Firebase

### 方法 1：使用 Firebase Console

1. 打開 [Firebase Console](https://console.firebase.google.com/)
2. 選擇項目 → Firestore Database
3. 點擊「Import data」
4. 上傳 JSON 或 CSV 文件

### 方法 2：使用腳本導入

創建一個臨時的導入腳本：

```kotlin
// 臨時使用，僅在首次遷移時運行
suspend fun migrateUniversitiesToFirebase() {
    val firestore = FirebaseFirestore.getInstance()
    val roomDao = AppDatabase.getDatabase(context).universityDao()
    
    // 從 Room 讀取所有大學
    val universities = roomDao.getAll().first()
    
    // 轉換並上傳到 Firebase
    universities.forEach { uni ->
        val firebaseUni = FirebaseUniversity(
            id = "uni_${uni.id}",
            name = uni.name,
            city = uni.city,
            ranking = Ranking(domestic = uni.ranking),
            tuition = Tuition(
                undergraduate = TuitionDetail(
                    perYear = uni.tuition,
                    currency = "TWD"
                )
            )
        )
        
        firestore.collection("universities")
            .document(firebaseUni.id)
            .set(firebaseUni)
            .await()
        
        Log.d("Migration", "Migrated: ${uni.name}")
    }
    
    Log.d("Migration", "✅ Migration complete!")
}
```

### 方法 3：手動輸入（推薦用於測試）

```kotlin
suspend fun addSampleUniversities() {
    val firestore = FirebaseFirestore.getInstance()
    
    val ntu = FirebaseUniversity(
        id = "uni_ntu",
        name = "國立臺灣大學",
        nameEn = "National Taiwan University",
        city = "台北市",
        type = "PUBLIC",
        founded = 1928,
        ranking = Ranking(domestic = 1, qs = 68),
        tuition = Tuition(
            undergraduate = TuitionDetail(perYear = 56000, currency = "TWD")
        )
    )
    
    firestore.collection("universities")
        .document(ntu.id)
        .set(ntu)
        .await()
    
    Log.d("Migration", "✅ Added NTU")
}
```

---

## ⚠️ 注意事項

### 1. 版本相容性

在遷移期間，您可能需要支持兩種資料來源：

```kotlin
class HybridUniversityRepository @Inject constructor(
    private val firebaseRepo: FirebaseUniversityRepository,
    private val roomDao: UniversityDao?  // 可選，用於回退
) {
    suspend fun getAll(): Result<List<FirebaseUniversity>> {
        // 優先使用 Firebase
        return firebaseRepo.getAllUniversities().recoverCatching {
            // 如果 Firebase 失敗，回退到 Room
            roomDao?.getAll()?.first()?.map { it.toFirebase() } ?: emptyList()
        }
    }
}
```

### 2. 離線支援

Firebase 自動提供離線快取：

```kotlin
val settings = FirebaseFirestoreSettings.Builder()
    .setPersistenceEnabled(true)  // 啟用離線快取
    .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
    .build()

firestore.firestoreSettings = settings
```

### 3. 數據驗證

在完全移除 Room 之前，確保：
- ✅ Firebase 已有所有大學資料
- ✅ 搜尋功能正常
- ✅ 排序功能正常
- ✅ 離線模式正常

---

## 🔄 回滾計劃

如果遷移出現問題，可以快速回滾：

1. **保留舊代碼**：使用 Git 分支
2. **雙寫策略**：同時寫入 Room 和 Firebase
3. **功能開關**：使用 feature flag 控制

```kotlin
object FeatureFlags {
    const val USE_FIREBASE_UNIVERSITIES = true  // 改為 false 回滾
}

class UniversityRepository {
    suspend fun getAll(): List<University> {
        return if (FeatureFlags.USE_FIREBASE_UNIVERSITIES) {
            firebaseRepo.getAllUniversities().getOrElse { emptyList() }
        } else {
            roomDao.getAll().first()
        }
    }
}
```

---

## ✅ 檢查清單

**遷移前：**
- [ ] 備份現有資料庫
- [ ] 在 Firebase Console 啟用 Firestore
- [ ] 配置安全規則
- [ ] 準備測試數據

**遷移中：**
- [ ] 將大學資料導入 Firebase
- [ ] 更新 `AppDatabase`（移除 University）
- [ ] 更新 `UniversityRepository`
- [ ] 更新所有 ViewModel
- [ ] 更新所有 UI 代碼

**遷移後：**
- [ ] 測試所有大學相關功能
- [ ] 測試搜尋和排序
- [ ] 測試離線模式
- [ ] 監控 Firebase 使用量
- [ ] 刪除舊的 Room 相關代碼

---

## 📞 需要幫助？

如果遇到問題：
1. 檢查 Logcat：搜索 `FirebaseUniversityRepository`
2. 檢查 Firebase Console：查看資料是否正確
3. 檢查安全規則：確保有讀取權限

---

**版本：** 1.0  
**最後更新：** 2024-10-25

