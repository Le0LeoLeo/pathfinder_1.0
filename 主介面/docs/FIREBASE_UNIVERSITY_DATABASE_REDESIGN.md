# Firebase 大學資料庫重構方案

## 1. 執行摘要

本文檔提供使用 Firebase 重構大學資料庫系統的完整技術方案，旨在構建一個高效、可擴展且安全的系統，支援多種類型的大學相關資料。

### 主要目標
- ✅ 支援多種資料類型（學科、入學要求、學費、設施等）
- ✅ 提供快速查詢和篩選功能（< 1秒響應時間）
- ✅ 可擴展架構，易於新增未來資料類型
- ✅ 基於角色的訪問控制（RBAC）
- ✅ 支援 10,000+ 筆資料記錄
- ✅ 符合 GDPR 資料保護標準

---

## 2. 技術選型：Firestore vs Realtime Database

### 推薦方案：**Cloud Firestore** ✅

#### Firestore 的優勢

| 特性 | Firestore | Realtime Database |
|------|-----------|-------------------|
| **資料結構** | 文檔/集合模型，支援複雜嵌套 | JSON 樹狀結構 |
| **查詢能力** | 支援複合查詢、索引、排序 | 查詢功能受限 |
| **擴展性** | 自動擴展，支援大量並發 | 需手動分片 |
| **離線支援** | 完整的離線持久化 | 基礎離線支援 |
| **效能** | 按查詢收費，優化成本 | 按資料傳輸收費 |
| **即時更新** | 支援即時監聽 | 支援即時監聽 |

#### 選擇 Firestore 的關鍵原因

1. **複雜查詢需求**：支援按學科、地區、入學要求等多條件篩選
2. **資料結構彈性**：文檔模型適合不同類型的大學資料
3. **自動索引優化**：自動建立索引以提升查詢效能
4. **未來擴展性**：易於新增新資料類型（校友資料、交換計畫等）
5. **成本效益**：按查詢收費，適合讀多寫少的場景

---

## 3. 資料模型設計

### 3.1 集合架構概覽

```
Firestore Root
├── universities (集合)
│   ├── {universityId} (文檔)
│   │   ├── basicInfo (子集合)
│   │   ├── departments (子集合)
│   │   ├── admissions (子集合)
│   │   ├── facilities (子集合)
│   │   └── news (子集合)
├── departments (集合) - 全局學科資料
├── users (集合)
├── favorites (集合)
└── analytics (集合) - 分析數據
```

### 3.2 核心資料模型

#### 3.2.1 大學基本資訊 (universities/{universityId})

```json
{
  "id": "uni_001",
  "name": "國立臺灣大學",
  "nameEn": "National Taiwan University",
  "city": "台北市",
  "district": "大安區",
  "address": "台北市大安區羅斯福路四段1號",
  "type": "PUBLIC",
  "founded": 1928,
  "website": "https://www.ntu.edu.tw",
  
  "ranking": {
    "domestic": 1,
    "qs": 68,
    "timesHigherEd": 113,
    "lastUpdated": "2024-10-01T00:00:00Z"
  },
  
  "contact": {
    "phone": "+886-2-3366-3366",
    "email": "info@ntu.edu.tw",
    "fax": "+886-2-2362-7651"
  },
  
  "statistics": {
    "totalStudents": 33000,
    "undergraduateStudents": 17000,
    "graduateStudents": 16000,
    "internationalStudents": 3000,
    "facultyCount": 2100
  },
  
  "tuition": {
    "undergraduate": {
      "perSemester": 28000,
      "perYear": 56000,
      "currency": "TWD"
    },
    "graduate": {
      "perSemester": 32000,
      "perYear": 64000,
      "currency": "TWD"
    }
  },
  
  "images": {
    "logo": "https://storage.googleapis.com/...",
    "campus": ["url1", "url2", "url3"],
    "thumbnail": "https://storage.googleapis.com/..."
  },
  
  "metadata": {
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-10-25T00:00:00Z",
    "version": 2,
    "verifiedBy": "admin_001"
  }
}
```

#### 3.2.2 學科資訊 (universities/{universityId}/departments/{deptId})

```json
{
  "id": "dept_cs_001",
  "universityId": "uni_001",
  "name": "資訊工程學系",
  "nameEn": "Department of Computer Science and Information Engineering",
  "college": "電資學院",
  "category": "ENGINEERING",
  
  "description": "本系致力於培養具有國際觀的資訊科技人才...",
  "features": [
    "AI 與機器學習專業課程",
    "完整的系統與網路課程",
    "豐富的產學合作機會"
  ],
  
  "degree": {
    "bachelor": {
      "available": true,
      "duration": 4,
      "credits": 128
    },
    "master": {
      "available": true,
      "duration": 2,
      "credits": 24
    },
    "phd": {
      "available": true,
      "duration": 4,
      "credits": 18
    }
  },
  
  "courses": {
    "required": [
      "計算機程式設計",
      "資料結構",
      "演算法",
      "作業系統",
      "計算機組織"
    ],
    "elective": [
      "人工智慧",
      "機器學習",
      "資料庫系統",
      "雲端計算"
    ],
    "totalRequired": 60,
    "totalElective": 68
  },
  
  "career": {
    "prospects": [
      "軟體工程師",
      "資料科學家",
      "系統架構師",
      "AI 工程師"
    ],
    "employmentRate": 98.5,
    "averageSalary": {
      "starting": 55000,
      "threeYears": 75000,
      "fiveYears": 95000,
      "currency": "TWD"
    }
  },
  
  "faculty": {
    "professors": 15,
    "associateProfessors": 20,
    "assistantProfessors": 10,
    "total": 45
  },
  
  "metadata": {
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-10-20T00:00:00Z"
  }
}
```

#### 3.2.3 入學要求 (universities/{universityId}/admissions/{admissionId})

```json
{
  "id": "adm_2025_undergraduate",
  "universityId": "uni_001",
  "year": 2025,
  "level": "UNDERGRADUATE",
  "department": "dept_cs_001",
  
  "generalAdmission": {
    "method": "GSAT",
    "minimumScore": 56,
    "subjectWeights": {
      "chinese": 1.0,
      "english": 2.0,
      "math": 2.0,
      "science": 1.5,
      "social": 1.0
    },
    "requiredSubjects": ["chinese", "english", "math"],
    "secondStage": {
      "required": true,
      "components": ["interview", "portfolio"],
      "weight": 0.5
    }
  },
  
  "languageRequirements": {
    "english": {
      "toefl": {
        "minimum": 79,
        "recommended": 90
      },
      "ielts": {
        "minimum": 6.0,
        "recommended": 7.0
      },
      "gept": {
        "minimum": "HIGH_INTERMEDIATE"
      }
    }
  },
  
  "internationalStudents": {
    "available": true,
    "requirements": [
      "高中畢業證書",
      "英文能力證明",
      "推薦信兩封",
      "自傳與讀書計畫"
    ],
    "applicationDeadline": "2025-03-15T23:59:59Z"
  },
  
  "applicationPeriod": {
    "start": "2024-12-01T00:00:00Z",
    "end": "2025-02-28T23:59:59Z"
  },
  
  "quota": {
    "total": 100,
    "general": 80,
    "special": 20
  },
  
  "metadata": {
    "createdAt": "2024-11-01T00:00:00Z",
    "updatedAt": "2024-11-15T00:00:00Z",
    "publishedBy": "admin_001"
  }
}
```

#### 3.2.4 校園設施 (universities/{universityId}/facilities/{facilityId})

```json
{
  "id": "fac_lib_001",
  "universityId": "uni_001",
  "name": "總圖書館",
  "nameEn": "Main Library",
  "type": "LIBRARY",
  
  "description": "藏書豐富的現代化圖書館，提供優質的學習空間",
  
  "specifications": {
    "area": 23000,
    "floors": 6,
    "capacity": 3000,
    "books": 500000,
    "journals": 15000,
    "electronicResources": true
  },
  
  "services": [
    "自習室",
    "討論室預約",
    "電子資源檢索",
    "影印服務",
    "3D 列印服務"
  ],
  
  "openingHours": {
    "weekday": {
      "open": "08:00",
      "close": "22:00"
    },
    "weekend": {
      "open": "09:00",
      "close": "17:00"
    },
    "holiday": "CLOSED"
  },
  
  "location": {
    "building": "總圖書館",
    "address": "台北市大安區羅斯福路四段1號",
    "coordinates": {
      "latitude": 25.0173,
      "longitude": 121.5397
    }
  },
  
  "images": [
    "https://storage.googleapis.com/.../lib1.jpg",
    "https://storage.googleapis.com/.../lib2.jpg"
  ],
  
  "metadata": {
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-09-01T00:00:00Z"
  }
}
```

#### 3.2.5 大學新聞 (universities/{universityId}/news/{newsId})

```json
{
  "id": "news_001",
  "universityId": "uni_001",
  "title": "台大與國際頂尖大學簽署合作協議",
  "summary": "本校與美國史丹佛大學簽署學術合作協議...",
  "content": "完整新聞內容...",
  "category": "INTERNATIONAL_COOPERATION",
  
  "publishedAt": "2024-10-20T10:00:00Z",
  "author": "秘書室",
  
  "tags": ["國際合作", "學術交流", "史丹佛大學"],
  
  "images": [
    {
      "url": "https://storage.googleapis.com/.../news1.jpg",
      "caption": "簽約儀式現場"
    }
  ],
  
  "relatedLinks": [
    {
      "title": "合作協議全文",
      "url": "https://..."
    }
  ],
  
  "metadata": {
    "views": 1250,
    "likes": 85,
    "createdAt": "2024-10-20T09:00:00Z",
    "updatedAt": "2024-10-20T10:00:00Z"
  }
}
```

#### 3.2.6 使用者收藏 (users/{userId}/favorites/{favoriteId})

```json
{
  "id": "fav_001",
  "userId": "user_12345",
  "universityId": "uni_001",
  "type": "UNIVERSITY",
  
  "notes": "我的第一志願大學",
  "tags": ["資工系", "台北"],
  
  "createdAt": "2024-10-15T14:30:00Z",
  "updatedAt": "2024-10-20T09:15:00Z"
}
```

### 3.3 索引設計

為了確保查詢效能（< 1秒），需要建立以下複合索引：

```javascript
// 大學查詢索引
{
  collection: "universities",
  fields: [
    { fieldPath: "city", order: "ASCENDING" },
    { fieldPath: "ranking.domestic", order: "ASCENDING" }
  ]
}

// 學科查詢索引
{
  collection: "universities/{universityId}/departments",
  fields: [
    { fieldPath: "category", order: "ASCENDING" },
    { fieldPath: "career.employmentRate", order: "DESCENDING" }
  ]
}

// 入學要求查詢索引
{
  collection: "universities/{universityId}/admissions",
  fields: [
    { fieldPath: "year", order: "DESCENDING" },
    { fieldPath: "level", order: "ASCENDING" }
  ]
}
```

---

## 4. 安全規則設計

### 4.1 角色定義

```javascript
// 角色類型
const ROLES = {
  ADMIN: 'admin',           // 系統管理員
  EDITOR: 'editor',         // 內容編輯者
  STUDENT: 'student',       // 學生用戶
  GUEST: 'guest'            // 訪客
}
```

### 4.2 Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // 輔助函數
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isAdmin() {
      return isAuthenticated() && 
             get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }
    
    function isEditor() {
      return isAuthenticated() && 
             get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role in ['admin', 'editor'];
    }
    
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }
    
    // 大學資料 - 所有人可讀，僅編輯者可寫
    match /universities/{universityId} {
      allow read: if true;  // 公開讀取
      allow create, update: if isEditor();
      allow delete: if isAdmin();
      
      // 學科資訊
      match /departments/{departmentId} {
        allow read: if true;
        allow write: if isEditor();
      }
      
      // 入學要求
      match /admissions/{admissionId} {
        allow read: if true;
        allow write: if isEditor();
      }
      
      // 校園設施
      match /facilities/{facilityId} {
        allow read: if true;
        allow write: if isEditor();
      }
      
      // 大學新聞
      match /news/{newsId} {
        allow read: if true;
        allow write: if isEditor();
      }
    }
    
    // 使用者資料
    match /users/{userId} {
      allow read: if isOwner(userId) || isAdmin();
      allow create: if isAuthenticated();
      allow update: if isOwner(userId);
      allow delete: if isOwner(userId) || isAdmin();
      
      // 使用者收藏
      match /favorites/{favoriteId} {
        allow read, write: if isOwner(userId);
      }
    }
    
    // 分析數據 - 僅管理員
    match /analytics/{document=**} {
      allow read, write: if isAdmin();
    }
  }
}
```

### 4.3 Firebase Authentication 設定

```kotlin
// 用戶角色管理
data class UserRole(
    val uid: String,
    val email: String,
    val role: String = "student",  // admin, editor, student, guest
    val permissions: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastLogin: Long = System.currentTimeMillis()
)
```

---

## 5. 實現步驟

### Phase 1: 環境設置（第 1-2 週）

#### 5.1 Firebase 專案初始化

1. **建立 Firebase 專案**
   ```bash
   # 在 Firebase Console 建立新專案
   # 專案名稱: youthcareerguide-university-db
   ```

2. **新增 Android 應用程式**
   - 套件名稱: `com.youthcareerguide.app`
   - 下載 `google-services.json`

3. **啟用服務**
   - Cloud Firestore
   - Firebase Authentication
   - Firebase Storage（圖片儲存）
   - Firebase Analytics（可選）

#### 5.2 依賴配置

```gradle
// build.gradle (Project level)
buildscript {
    dependencies {
        classpath 'com.google.gms:google-services:4.4.0'
    }
}

// build.gradle (app level)
plugins {
    id 'com.google.gms.google-services'
}

dependencies {
    // Firebase BOM
    implementation platform('com.google.firebase:firebase-bom:32.5.0')
    
    // Firebase 核心服務
    implementation 'com.google.firebase:firebase-analytics-ktx'
    implementation 'com.google.firebase:firebase-firestore-ktx'
    implementation 'com.google.firebase:firebase-auth-ktx'
    implementation 'com.google.firebase:firebase-storage-ktx'
    
    // Kotlin 協程支援
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3'
}
```

### Phase 2: 資料遷移（第 3-4 週）

#### 5.3 資料導出腳本

```kotlin
// Room -> Firestore 資料遷移
class DataMigrationService(
    private val roomDb: AppDatabase,
    private val firestore: FirebaseFirestore
) {
    suspend fun migrateUniversities() {
        val universities = roomDb.universityDao().getAllUniversities()
        
        universities.forEach { university ->
            val firestoreData = convertToFirestoreFormat(university)
            firestore.collection("universities")
                .document(university.id.toString())
                .set(firestoreData)
                .await()
        }
    }
    
    private fun convertToFirestoreFormat(university: University): Map<String, Any> {
        return hashMapOf(
            "id" to university.id.toString(),
            "name" to university.name,
            "city" to university.city,
            "ranking" to hashMapOf(
                "domestic" to university.ranking
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "perYear" to university.tuition,
                    "currency" to "TWD"
                )
            ),
            "metadata" to hashMapOf(
                "createdAt" to FieldValue.serverTimestamp(),
                "version" to 1
            )
        )
    }
}
```

### Phase 3: Repository 層重構（第 5-6 週）

#### 5.4 Firebase Repository 實現

```kotlin
class FirebaseUniversityRepository(
    private val firestore: FirebaseFirestore
) {
    private val universitiesCollection = firestore.collection("universities")
    
    // 查詢所有大學
    suspend fun getAllUniversities(): Result<List<University>> = try {
        val snapshot = universitiesCollection
            .orderBy("ranking.domestic", Query.Direction.ASCENDING)
            .get()
            .await()
        
        val universities = snapshot.documents.mapNotNull { doc ->
            doc.toUniversity()
        }
        Result.success(universities)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // 按城市查詢
    suspend fun getUniversitiesByCity(city: String): Result<List<University>> = try {
        val snapshot = universitiesCollection
            .whereEqualTo("city", city)
            .orderBy("ranking.domestic")
            .get()
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toUniversity() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // 搜尋大學（支援模糊搜尋）
    suspend fun searchUniversities(query: String): Result<List<University>> = try {
        // Firestore 不支援 LIKE 查詢，需要使用前綴匹配
        val snapshot = universitiesCollection
            .orderBy("name")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .get()
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toUniversity() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // 即時監聽
    fun observeUniversities(): Flow<List<University>> = callbackFlow {
        val listener = universitiesCollection
            .orderBy("ranking.domestic")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val universities = snapshot?.documents?.mapNotNull { it.toUniversity() }
                    ?: emptyList()
                trySend(universities)
            }
        
        awaitClose { listener.remove() }
    }
    
    // 複雜查詢：按多條件篩選
    suspend fun filterUniversities(
        city: String? = null,
        maxTuition: Int? = null,
        minRanking: Int? = null
    ): Result<List<University>> = try {
        var query: Query = universitiesCollection
        
        city?.let {
            query = query.whereEqualTo("city", it)
        }
        
        maxTuition?.let {
            query = query.whereLessThanOrEqualTo("tuition.undergraduate.perYear", it)
        }
        
        minRanking?.let {
            query = query.whereLessThanOrEqualTo("ranking.domestic", it)
        }
        
        val snapshot = query.get().await()
        Result.success(snapshot.documents.mapNotNull { it.toUniversity() })
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### Phase 4: 學科與入學要求（第 7-8 週）

```kotlin
class FirebaseDepartmentRepository(
    private val firestore: FirebaseFirestore
) {
    // 獲取大學的所有學科
    suspend fun getDepartmentsByUniversity(universityId: String): Result<List<Department>> = try {
        val snapshot = firestore
            .collection("universities")
            .document(universityId)
            .collection("departments")
            .orderBy("name")
            .get()
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toDepartment() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // 按類別查詢學科
    suspend fun getDepartmentsByCategory(category: String): Result<List<Department>> = try {
        val snapshot = firestore.collectionGroup("departments")
            .whereEqualTo("category", category)
            .get()
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toDepartment() })
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### Phase 5: 離線支援與快取（第 9-10 週）

```kotlin
class FirestoreCacheManager {
    fun enablePersistence() {
        val settings = firestoreSettings {
            isPersistenceEnabled = true
            cacheSizeBytes = FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED
        }
        firestore.firestoreSettings = settings
    }
    
    suspend fun prefetchUniversityData() {
        // 預先載入常用資料
        firestore.collection("universities")
            .limit(100)
            .get(Source.CACHE)
            .await()
    }
}
```

---

## 6. 效能優化策略

### 6.1 查詢優化

```kotlin
// ❌ 錯誤：多次單獨查詢
suspend fun getBadUniversityDetails(ids: List<String>): List<University> {
    return ids.map { id ->
        firestore.collection("universities").document(id).get().await()
    }.mapNotNull { it.toUniversity() }
}

// ✅ 正確：批次查詢
suspend fun getGoodUniversityDetails(ids: List<String>): List<University> {
    return firestore.collection("universities")
        .whereIn(FieldPath.documentId(), ids.take(10))  // Firestore 限制 10 個
        .get()
        .await()
        .documents
        .mapNotNull { it.toUniversity() }
}
```

### 6.2 分頁查詢

```kotlin
class PaginatedUniversityRepository(
    private val firestore: FirebaseFirestore
) {
    private var lastDocument: DocumentSnapshot? = null
    
    suspend fun getNextPage(pageSize: Int = 20): Result<List<University>> = try {
        val query = firestore.collection("universities")
            .orderBy("ranking.domestic")
            .limit(pageSize.toLong())
        
        val snapshot = if (lastDocument != null) {
            query.startAfter(lastDocument!!).get().await()
        } else {
            query.get().await()
        }
        
        lastDocument = snapshot.documents.lastOrNull()
        Result.success(snapshot.documents.mapNotNull { it.toUniversity() })
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

### 6.3 資料快取策略

```kotlin
// 三層快取架構
class UniversityDataManager(
    private val firebaseRepo: FirebaseUniversityRepository,
    private val localCache: UniversityCache,
    private val memoryCache: LruCache<String, University>
) {
    suspend fun getUniversity(id: String): University? {
        // 1. 檢查記憶體快取
        memoryCache.get(id)?.let { return it }
        
        // 2. 檢查本地快取
        localCache.get(id)?.let { 
            memoryCache.put(id, it)
            return it
        }
        
        // 3. 從 Firebase 載入
        return firebaseRepo.getUniversityById(id).getOrNull()?.also {
            memoryCache.put(id, it)
            localCache.put(id, it)
        }
    }
}
```

---

## 7. 安全性與合規性

### 7.1 GDPR 合規

```kotlin
// 使用者資料管理
class UserDataManager(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    // 匯出使用者資料
    suspend fun exportUserData(userId: String): UserDataExport {
        val user = firestore.collection("users").document(userId).get().await()
        val favorites = firestore.collection("users/$userId/favorites").get().await()
        
        return UserDataExport(
            personalInfo = user.data,
            favorites = favorites.documents.map { it.data },
            exportedAt = System.currentTimeMillis()
        )
    }
    
    // 刪除使用者資料
    suspend fun deleteUserData(userId: String) {
        // 刪除子集合
        firestore.collection("users/$userId/favorites").get().await()
            .documents.forEach { it.reference.delete().await() }
        
        // 刪除使用者文檔
        firestore.collection("users").document(userId).delete().await()
        
        // 刪除認證帳號
        auth.currentUser?.delete()?.await()
    }
}
```

### 7.2 資料加密

```kotlin
// 敏感資料加密儲存
class EncryptedFieldHelper {
    fun encryptField(value: String): String {
        // 使用 Android Keystore 進行加密
        val cipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES)
        // ... 加密邏輯
        return encryptedValue
    }
    
    fun decryptField(encryptedValue: String): String {
        // 解密邏輯
        return decryptedValue
    }
}
```

---

## 8. 監控與分析

### 8.1 效能監控

```kotlin
// Firebase Performance Monitoring
class PerformanceTracker {
    private val performance = FirebasePerformance.getInstance()
    
    fun trackQuery(queryName: String, block: suspend () -> Unit) {
        val trace = performance.newTrace("firestore_query_$queryName")
        trace.start()
        
        try {
            runBlocking { block() }
        } finally {
            trace.stop()
        }
    }
}
```

### 8.2 使用分析

```kotlin
// 記錄使用者行為
class AnalyticsLogger(
    private val analytics: FirebaseAnalytics
) {
    fun logUniversityView(universityId: String, universityName: String) {
        analytics.logEvent("university_viewed") {
            param("university_id", universityId)
            param("university_name", universityName)
        }
    }
    
    fun logSearch(query: String, resultCount: Int) {
        analytics.logEvent("university_search") {
            param("search_query", query)
            param("result_count", resultCount.toLong())
        }
    }
}
```

---

## 9. 成本估算

### 9.1 Firestore 定價（2024）

| 操作類型 | 免費配額 | 付費價格 |
|---------|---------|---------|
| 文檔讀取 | 50,000 / 日 | $0.06 / 100,000 |
| 文檔寫入 | 20,000 / 日 | $0.18 / 100,000 |
| 文檔刪除 | 20,000 / 日 | $0.02 / 100,000 |
| 儲存空間 | 1 GB | $0.18 / GB / 月 |

### 9.2 預估成本（月）

假設：
- 10,000 筆大學資料
- 每日 1,000 個活躍用戶
- 每用戶平均 10 次查詢

```
每日讀取：1,000 用戶 × 10 查詢 = 10,000 讀取
每月讀取：10,000 × 30 = 300,000 讀取
費用：300,000 / 100,000 × $0.06 = $0.18 / 月

儲存空間：約 500 MB
費用：$0.18 / 2 = $0.09 / 月

總計：約 $0.30 / 月（在免費配額內）
```

---

## 10. 測試策略

### 10.1 單元測試

```kotlin
@RunWith(JUnit4::class)
class FirebaseUniversityRepositoryTest {
    
    private lateinit var firestore: FirebaseFirestore
    private lateinit var repository: FirebaseUniversityRepository
    
    @Before
    fun setup() {
        // 使用 Firebase Emulator
        firestore = Firebase.firestore
        firestore.useEmulator("localhost", 8080)
        repository = FirebaseUniversityRepository(firestore)
    }
    
    @Test
    fun testGetAllUniversities() = runTest {
        // 插入測試資料
        val testUniversity = createTestUniversity()
        firestore.collection("universities")
            .document("test_001")
            .set(testUniversity)
            .await()
        
        // 執行查詢
        val result = repository.getAllUniversities()
        
        // 驗證結果
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()!!.isNotEmpty())
    }
}
```

### 10.2 整合測試

```kotlin
@RunWith(AndroidJUnit4::class)
class FirestoreIntegrationTest {
    
    @Test
    fun testCompleteUserFlow() = runTest {
        // 1. 用戶註冊
        val auth = Firebase.auth
        auth.createUserWithEmailAndPassword("test@example.com", "password").await()
        
        // 2. 查詢大學
        val universities = repository.getAllUniversities().getOrThrow()
        assertTrue(universities.isNotEmpty())
        
        // 3. 新增收藏
        val favorite = createFavorite(universities.first())
        repository.addFavorite(favorite).getOrThrow()
        
        // 4. 驗證收藏
        val favorites = repository.getFavorites().getOrThrow()
        assertEquals(1, favorites.size)
    }
}
```

---

## 11. 部署與上線

### 11.1 部署檢查清單

- [ ] Firebase 專案已建立並配置
- [ ] `google-services.json` 已添加到專案
- [ ] 所有依賴已更新到最新版本
- [ ] Security Rules 已部署並測試
- [ ] 索引已建立並生效
- [ ] 資料遷移腳本已測試
- [ ] 離線功能已啟用
- [ ] 效能監控已啟用
- [ ] 分析追蹤已配置
- [ ] 成本警報已設置

### 11.2 漸進式部署

```kotlin
// Feature Flag 控制
class FeatureFlags {
    companion object {
        const val USE_FIREBASE = "use_firebase_db"
        const val FIREBASE_ROLLOUT_PERCENTAGE = "firebase_rollout"
    }
}

class UniversityRepositoryFactory(
    private val roomRepo: RoomUniversityRepository,
    private val firebaseRepo: FirebaseUniversityRepository,
    private val remoteConfig: FirebaseRemoteConfig
) {
    fun create(): UniversityRepository {
        val useFirebase = remoteConfig.getBoolean(FeatureFlags.USE_FIREBASE)
        val rolloutPercentage = remoteConfig.getLong(FeatureFlags.FIREBASE_ROLLOUT_PERCENTAGE)
        
        return if (useFirebase && Random.nextInt(100) < rolloutPercentage) {
            firebaseRepo
        } else {
            roomRepo
        }
    }
}
```

---

## 12. 維護與擴展

### 12.1 資料版本管理

```kotlin
data class SchemaVersion(
    val version: Int,
    val description: String,
    val migrationScript: String?,
    val appliedAt: Long
)

class SchemaManager(private val firestore: FirebaseFirestore) {
    suspend fun getCurrentVersion(): Int {
        val doc = firestore.collection("_metadata")
            .document("schema_version")
            .get()
            .await()
        return doc.getLong("version")?.toInt() ?: 1
    }
    
    suspend fun applyMigration(migration: SchemaVersion) {
        // 執行遷移邏輯
        // ...
        
        // 更新版本號
        firestore.collection("_metadata")
            .document("schema_version")
            .set(migration)
            .await()
    }
}
```

### 12.2 未來擴展規劃

#### 階段 1（已實現）
- ✅ 基本大學資料
- ✅ 學科資訊
- ✅ 入學要求
- ✅ 校園設施

#### 階段 2（6個月後）
- 📋 校友資料庫
- 📋 國際交換計畫
- 📋 獎學金資訊
- 📋 住宿資訊

#### 階段 3（12個月後）
- 📋 即時聊天系統
- 📋 虛擬校園導覽
- 📋 AI 選校助手
- 📋 職涯規劃整合

---

## 13. 常見問題 (FAQ)

### Q1: 為什麼選擇 Firestore 而非 Room？
A: Firestore 提供即時同步、自動擴展和雲端備份，適合需要多設備同步和即時更新的場景。Room 適合本地資料，兩者可以結合使用。

### Q2: 資料遷移會影響現有用戶嗎？
A: 使用漸進式部署策略，可以讓新舊系統並行運作，確保平滑過渡。

### Q3: 成本會不會太高？
A: 對於中小型應用，Firestore 的免費配額通常足夠。可以通過快取策略和查詢優化降低成本。

### Q4: 如何處理離線情況？
A: Firestore 內建離線持久化，自動同步資料變更。

### Q5: 如何確保資料安全？
A: 使用 Security Rules、Authentication 和加密傳輸（HTTPS）三重保護。

---

## 14. 參考資源

### 官方文件
- [Firestore 官方文件](https://firebase.google.com/docs/firestore)
- [Firebase Android SDK](https://firebase.google.com/docs/android/setup)
- [Security Rules 指南](https://firebase.google.com/docs/firestore/security/get-started)

### 最佳實踐
- [Firestore 資料模型設計](https://firebase.google.com/docs/firestore/data-model)
- [效能優化技巧](https://firebase.google.com/docs/firestore/best-practices)
- [成本優化策略](https://firebase.google.com/docs/firestore/pricing)

### 社群資源
- [Firebase Blog](https://firebase.blog/)
- [Stack Overflow - Firebase](https://stackoverflow.com/questions/tagged/firebase)
- [Firebase GitHub](https://github.com/firebase)

---

## 15. 總結

本重構方案提供了完整的 Firebase 大學資料庫實現路線圖，包括：

✅ **技術選型**：推薦使用 Firestore，並說明理由  
✅ **資料模型**：詳細的 JSON 結構範例  
✅ **安全設計**：RBAC 和 Security Rules  
✅ **實現步驟**：10 週完整開發計畫  
✅ **效能優化**：查詢、快取和分頁策略  
✅ **成本控制**：預估和優化方案  
✅ **可擴展性**：支援未來需求擴展  

遵循本文檔，可以構建一個高效、安全、可擴展的大學資料庫系統，滿足當前和未來的業務需求。

---

**文檔版本**: 1.0  
**最後更新**: 2024-10-25  
**作者**: Youth Career Guide 開發團隊  
**審核**: 系統架構師

