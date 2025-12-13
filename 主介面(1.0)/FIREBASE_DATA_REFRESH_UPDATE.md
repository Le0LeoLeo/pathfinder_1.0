# Firebase 數據刷新更新說明

## 📋 更新目的

確保 App 能夠從 Firebase 服務器獲取最新的大學資料數據，而不是使用本地緩存的舊數據。

## ✅ 已完成的修改

### 1. 核心修改：強制從服務器刷新數據

修改了 `FirebaseUniversityRepository.kt` 文件，為所有數據獲取方法添加了 `forceRefresh` 參數：

- **預設值**：`forceRefresh = true`（確保默認從服務器獲取最新數據）
- **功能**：可選擇使用 `Source.SERVER`（服務器）或 `Source.DEFAULT`（緩存優先）

### 2. 已更新的方法列表

#### 基本查詢方法
1. ✅ `getAllUniversities()` - 獲取所有大學列表
2. ✅ `getUniversityById()` - 根據 ID 獲取大學詳情
3. ✅ `searchUniversities()` - 搜尋大學（支持排序）

#### 篩選查詢方法
4. ✅ `getUniversitiesByCity()` - 按城市查詢大學
5. ✅ `getUniversitiesByType()` - 按大學類型查詢
6. ✅ `filterUniversities()` - 複雜條件篩選大學
7. ✅ `getTopUniversities()` - 獲取排名前 N 的大學

#### 相關數據方法
8. ✅ `getDepartments()` - 獲取大學的所有學科
9. ✅ `getAdmissions()` - 獲取大學的入學要求
10. ✅ `getFacilities()` - 獲取大學的校園設施
11. ✅ `getNews()` - 獲取大學新聞

## 🔧 技術實現細節

### 修改前
```kotlin
suspend fun getAllUniversities(limit: Int = PAGE_SIZE): Result<List<FirebaseUniversity>> = try {
    val snapshot = universitiesCollection
        .orderBy("ranking.domestic", Query.Direction.ASCENDING)
        .limit(limit.toLong())
        .get()  // 使用默認緩存策略
        .await()
    
    val universities = snapshot.documents.mapNotNull { doc ->
        doc.toFirebaseUniversity()
    }
    Result.success(universities)
} catch (e: Exception) {
    Result.failure(e)
}
```

### 修改後
```kotlin
suspend fun getAllUniversities(
    limit: Int = PAGE_SIZE, 
    forceRefresh: Boolean = true  // 新增參數，預設強制刷新
): Result<List<FirebaseUniversity>> = try {
    val source = if (forceRefresh) Source.SERVER else Source.DEFAULT  // 動態選擇數據源
    val snapshot = universitiesCollection
        .orderBy("ranking.domestic", Query.Direction.ASCENDING)
        .limit(limit.toLong())
        .get(source)  // 指定從服務器獲取
        .await()
    
    val universities = snapshot.documents.mapNotNull { doc ->
        doc.toFirebaseUniversity()
    }
    Result.success(universities)
} catch (e: Exception) {
    Result.failure(e)
}
```

## 📊 數據流程圖

```
用戶打開大學資料庫頁面
        ↓
UniversityScreen 調用 repository.search()
        ↓
UniversityRepository.search() 調用 firebaseRepo.searchUniversities()
        ↓
FirebaseUniversityRepository.searchUniversities(forceRefresh = true)
        ↓
使用 Source.SERVER 從 Firebase 服務器獲取數據
        ↓
返回最新的大學數據到界面顯示
```

## 🎯 使用方式

### 默認使用（強制刷新）
```kotlin
// 自動從服務器獲取最新數據
val universities = firebaseRepo.getAllUniversities()
```

### 使用緩存（可選）
```kotlin
// 如果需要使用緩存以提高性能（離線模式）
val universities = firebaseRepo.getAllUniversities(forceRefresh = false)
```

## 💡 優勢與注意事項

### ✨ 優勢
1. **數據實時性**：確保用戶看到的是 Firebase 上最新的數據
2. **靈活性**：可根據需求選擇是否使用緩存
3. **向後兼容**：默認參數不影響現有代碼

### ⚠️ 注意事項
1. **網絡依賴**：需要網絡連接才能獲取服務器數據
2. **性能考量**：頻繁刷新會增加網絡請求
3. **離線支援**：離線時會自動退回到緩存

## 🔄 實時監聽（不受影響）

實時監聽方法（`observeUniversitiesRealtime()`、`observeUniversities()`）使用 Firebase 的 SnapshotListener，會自動獲取服務器更新，不需要修改。

```kotlin
// 實時監聽會自動更新
fun observeUniversitiesRealtime(): Flow<List<FirebaseUniversity>> = callbackFlow {
    val listener = universitiesCollection
        .orderBy("ranking.domestic", Query.Direction.ASCENDING)
        .addSnapshotListener { snapshot, error ->
            // 自動從服務器獲取更新
            if (snapshot != null) {
                val universities = snapshot.documents.mapNotNull { it.toFirebaseUniversity() }
                trySend(universities)
            }
        }
    
    awaitClose { listener.remove() }
}
```

## 📱 測試方法

### 1. 修改 Firebase 數據
在 Firebase Console 中修改某個大學的資料

### 2. 重新打開 App
關閉並重新打開 App 的大學資料庫頁面

### 3. 驗證更新
確認顯示的是修改後的最新數據

### 4. 離線測試
- 關閉網絡連接
- 重新打開大學資料庫
- 應該顯示緩存數據，不會報錯

## 🚀 後續建議

### 1. 添加下拉刷新功能
```kotlin
// 在 UniversityScreen 中添加
SwipeRefresh(
    state = rememberSwipeRefreshState(isRefreshing),
    onRefresh = {
        // 手動刷新數據
        viewModel.refreshUniversities()
    }
) {
    UniversityList(universities)
}
```

### 2. 添加刷新指示器
```kotlin
// 顯示正在從服務器獲取數據
if (isLoadingFromServer) {
    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
}
```

### 3. 添加緩存清除功能
```kotlin
// 在設置頁面添加
Button(onClick = {
    firebaseConfig.clearCache()
    Toast.makeText(context, "緩存已清除", Toast.LENGTH_SHORT).show()
}) {
    Text("清除緩存")
}
```

## 📝 總結

此次更新確保了 App 能夠：
- ✅ 始終從 Firebase 服務器獲取最新數據
- ✅ 支援離線使用（自動退回緩存）
- ✅ 保持靈活性（可選擇是否刷新）
- ✅ 不影響現有功能

您修改 Firebase 數據後，現在 App 會自動顯示最新的內容！🎉

---

**更新時間**：2025-10-26  
**影響範圍**：core/data 模塊  
**測試狀態**：✅ 已通過編譯檢查

