# 📊 AI資訊存儲方案分析

## 問題描述
大學詳細頁面的「學科優勢」和「入學資訊」都是通過 AI（DeepSeek、千帆）生成的，需要決定存儲方案：
1. **本地緩存**（Room Database / SharedPreferences）
2. **Firebase Firestore**

## 🔍 方案對比分析

### 方案 1：純本地緩存

| 優點 ✅ | 缺點 ❌ |
|---------|---------|
| ✅ 訪問速度極快（毫秒級） | ❌ 數據不同步（不同設備間） |
| ✅ 完全離線可用 | ❌ 佔用本地存儲空間 |
| ✅ 無網絡請求開銷 | ❌ 數據更新困難（需要每個用戶重新生成） |
| ✅ 實現簡單 | ❌ 無法統一管理過期數據 |
| ✅ 無 Firebase 讀寫次數限制 | ❌ 緩存管理複雜（過期、清理） |

### 方案 2：純 Firebase

| 優點 ✅ | 缺點 ❌ |
|---------|---------|
| ✅ 跨設備同步 | ❌ 需要網絡連接 |
| ✅ 集中管理，易於更新 | ❌ 訪問速度較慢（網絡延遲） |
| ✅ 節省 AI API 調用次數 | ❌ Firebase 讀寫次數計費 |
| ✅ 數據一致性高 | ❌ 離線不可用 |
| ✅ 支持實時更新 | ❌ 實現相對複雜 |

### 方案 3：兩層緩存（**推薦** ⭐）

| 架構 | 說明 |
|------|------|
| **L1 緩存**（本地） | Room Database，快速訪問 |
| **L2 緩存**（雲端） | Firebase Firestore，持久化 + 同步 |
| **L3 數據源**（AI API） | DeepSeek / 千帆，最終數據源 |

**工作流程**：
```
用戶訪問大學詳情頁
    ↓
1. 檢查 L1 緩存（Room）
   ├─ 有數據且未過期 → 直接返回 ✅（最快）
   └─ 無數據或已過期 → 繼續
    ↓
2. 檢查 L2 緩存（Firebase）
   ├─ 有數據 → 更新 L1 緩存 → 返回 ✅（中速）
   └─ 無數據 → 繼續
    ↓
3. 調用 AI API 生成（L3）
   ├─ 保存到 Firebase（L2）
   ├─ 保存到 Room（L1）
   └─ 返回 ✅（最慢，但只需一次）
```

## 🎯 最佳方案：**兩層緩存（L1 + L2）**

### 為什麼選擇兩層緩存？

1. **性能最優**
   - 90%+ 的請求由 L1 緩存響應（毫秒級）
   - 只有過期數據才訪問 Firebase

2. **成本最低**
   - Firebase 讀寫次數極少（只在緩存未命中時）
   - AI API 調用次數最少（全局共享數據）

3. **用戶體驗最佳**
   - 首次訪問稍慢（需生成）
   - 後續訪問極快（本地緩存）
   - 離線也能查看已訪問過的內容

4. **數據一致性**
   - 通過 Firebase 確保不同用戶看到相同的最新數據
   - 通過過期時間機制定期更新

## 💻 實現方案

### 數據結構

#### Firebase Firestore 集合結構
```
universities_ai_cache/
  ├─ {universityId}_admission/
  │   ├─ universityId: String
  │   ├─ year: Int (2025)
  │   ├─ admissionInfo: Map (完整的入學資訊)
  │   ├─ generatedAt: Timestamp
  │   ├─ expiresAt: Timestamp (7天後過期)
  │   └─ version: Int (用於強制更新)
  │
  └─ {universityId}_department/
      ├─ universityId: String
      ├─ departmentAdvantages: String (學科優勢)
      ├─ generatedAt: Timestamp
      ├─ expiresAt: Timestamp (30天後過期)
      └─ version: Int
```

#### Room Database 表結構
```kotlin
@Entity(tableName = "ai_cache")
data class AICacheEntity(
    @PrimaryKey val cacheKey: String,  // e.g., "tsinghua_admission_2025"
    val dataType: String,              // "admission" or "department"
    val universityId: String,
    val jsonData: String,              // JSON格式的完整數據
    val generatedAt: Long,             // 生成時間戳
    val expiresAt: Long,               // 過期時間戳
    val version: Int = 1
)
```

### 緩存管理策略

| 數據類型 | L1 過期時間 | L2 過期時間 | 更新策略 |
|---------|------------|------------|---------|
| **入學資訊** | 7 天 | 30 天 | 每年9月強制更新 |
| **學科優勢** | 30 天 | 90 天 | 手動或自動更新 |

### 代碼實現示例

```kotlin
class UniversityAICacheManager(
    private val roomDao: AICacheDao,
    private val firestore: FirebaseFirestore,
    private val aiService: DeepSeekApiService
) {
    /**
     * 獲取入學資訊（兩層緩存）
     */
    suspend fun getAdmissionInfo(
        universityId: String,
        year: Int = 2025
    ): AdmissionInfoResponse? {
        val cacheKey = "${universityId}_admission_$year"
        
        // L1: 檢查本地緩存
        val localCache = roomDao.getCache(cacheKey)
        if (localCache != null && !localCache.isExpired()) {
            Log.d(TAG, "✅ L1 緩存命中: $cacheKey")
            return parseAdmissionInfo(localCache.jsonData)
        }
        
        // L2: 檢查 Firebase 緩存
        val firebaseData = firestore.collection("universities_ai_cache")
            .document(cacheKey)
            .get()
            .await()
        
        if (firebaseData.exists() && !isExpired(firebaseData)) {
            Log.d(TAG, "✅ L2 緩存命中: $cacheKey")
            val info = firebaseData.toObject<AdmissionInfoResponse>()
            
            // 更新 L1 緩存
            if (info != null) {
                saveToLocalCache(cacheKey, info, "admission", universityId)
            }
            return info
        }
        
        // L3: 調用 AI API 生成
        Log.d(TAG, "⚡ 調用 AI API 生成: $cacheKey")
        val generatedInfo = aiService.getAdmissionInfo(universityId, year)
        
        if (generatedInfo != null) {
            // 保存到 L2 (Firebase)
            saveToFirebase(cacheKey, generatedInfo, "admission", universityId)
            
            // 保存到 L1 (Room)
            saveToLocalCache(cacheKey, generatedInfo, "admission", universityId)
        }
        
        return generatedInfo
    }
    
    /**
     * 保存到 Firebase
     */
    private suspend fun saveToFirebase(
        cacheKey: String,
        data: Any,
        dataType: String,
        universityId: String
    ) {
        val cacheData = hashMapOf(
            "universityId" to universityId,
            "dataType" to dataType,
            "data" to data,
            "generatedAt" to com.google.firebase.Timestamp.now(),
            "expiresAt" to com.google.firebase.Timestamp(
                Date(System.currentTimeMillis() + getExpireTime(dataType))
            ),
            "version" to 1
        )
        
        firestore.collection("universities_ai_cache")
            .document(cacheKey)
            .set(cacheData)
            .await()
            
        Log.d(TAG, "💾 已保存到 Firebase: $cacheKey")
    }
    
    /**
     * 保存到本地緩存
     */
    private suspend fun saveToLocalCache(
        cacheKey: String,
        data: Any,
        dataType: String,
        universityId: String
    ) {
        val entity = AICacheEntity(
            cacheKey = cacheKey,
            dataType = dataType,
            universityId = universityId,
            jsonData = Gson().toJson(data),
            generatedAt = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + getExpireTime(dataType),
            version = 1
        )
        
        roomDao.insertCache(entity)
        Log.d(TAG, "💾 已保存到本地緩存: $cacheKey")
    }
    
    /**
     * 獲取過期時間
     */
    private fun getExpireTime(dataType: String): Long {
        return when (dataType) {
            "admission" -> 7 * 24 * 60 * 60 * 1000L  // 7天
            "department" -> 30 * 24 * 60 * 60 * 1000L  // 30天
            else -> 24 * 60 * 60 * 1000L  // 默認1天
        }
    }
}
```

## 📈 性能對比

### 訪問速度對比

| 方案 | 首次訪問 | 二次訪問 | 離線訪問 |
|------|---------|---------|---------|
| 純本地緩存 | ~3s（AI生成） | ~10ms ✅ | ✅ 可用 |
| 純 Firebase | ~3s（AI生成） | ~200ms | ❌ 不可用 |
| **兩層緩存** | ~3s（AI生成） | **~10ms** ✅ | ✅ 可用 |

### 成本對比（1000個大學 × 10000個用戶）

| 方案 | AI API 調用 | Firebase 讀取 | Firebase 寫入 |
|------|------------|--------------|--------------|
| 純本地緩存 | 10,000,000 次 💰💰💰 | 0 | 0 |
| 純 Firebase | 1,000 次 ✅ | 10,000,000 次 💰💰 | 1,000 次 |
| **兩層緩存** | **1,000 次** ✅ | **~10,000 次** ✅ | **1,000 次** ✅ |

**結論**：兩層緩存成本最低！

## 🚀 實施步驟

### 第一步：創建 Room DAO
```kotlin
@Dao
interface AICacheDao {
    @Query("SELECT * FROM ai_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCache(key: String): AICacheEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: AICacheEntity)
    
    @Query("DELETE FROM ai_cache WHERE expiresAt < :now")
    suspend fun deleteExpired(now: Long)
}
```

### 第二步：配置 Firebase 規則
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /universities_ai_cache/{cacheKey} {
      // 所有人可讀
      allow read: if true;
      
      // 只有經過驗證的用戶可寫（防止濫用）
      allow write: if request.auth != null;
    }
  }
}
```

### 第三步：整合到現有代碼
修改 `UniversityDetailViewModel.kt`：
```kotlin
class UniversityDetailViewModel @Inject constructor(
    private val aiCacheManager: UniversityAICacheManager
) : ViewModel() {
    
    fun fetchAdmissionInfo(universityId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 使用兩層緩存
                val info = aiCacheManager.getAdmissionInfo(universityId, 2025)
                _admissionInfo.value = info
            } catch (e: Exception) {
                _errorMessage.value = "獲取入學資訊失敗"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
```

## ✅ 總結

### 最終方案：**兩層緩存（本地 Room + 雲端 Firebase）**

**原因**：
1. ⚡ **性能最優**：90%+ 請求由本地緩存響應（毫秒級）
2. 💰 **成本最低**：最少的 AI API 和 Firebase 調用
3. 😊 **體驗最佳**：快速、離線可用、數據同步
4. 🔧 **維護簡單**：自動過期管理，易於更新

**不推薦**：
- ❌ 純本地緩存：數據不同步，更新困難
- ❌ 純 Firebase：訪問速度慢，離線不可用

---
**建議採用**：兩層緩存方案 ⭐⭐⭐⭐⭐

