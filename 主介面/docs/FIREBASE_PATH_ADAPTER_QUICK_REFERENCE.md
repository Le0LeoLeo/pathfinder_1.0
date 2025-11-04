# Firebase PathAdapter 快速參考

> **快速查找常用操作**

---

## 🚀 快速開始（3 步驟）

### 1. 創建配置

```kotlin
val config = PathMappingConfig.custom(
    PathMapping("universities", "uni", "大學資料")
)
```

### 2. 初始化 PathAdapter

```kotlin
val pathAdapter = FirebasePathAdapter(firestore, config)
```

### 3. 使用

```kotlin
val result = pathAdapter.queryCollection(
    "universities",
    FirebaseUniversity::class.java
)
```

---

## 📚 常用操作速查

### 查詢操作

```kotlin
// 獲取集合
pathAdapter.queryCollection(
    "universities",
    FirebaseUniversity::class.java
)

// 帶條件查詢
pathAdapter.queryCollection(
    "universities",
    FirebaseUniversity::class.java
) { query ->
    query.whereEqualTo("city", "台北市")
        .orderBy("ranking.domestic")
        .limit(10)
}

// 獲取單個文檔
pathAdapter.getDocument(
    "universities/uni_001",
    FirebaseUniversity::class.java
)
```

### 寫入操作

```kotlin
// 保存文檔
pathAdapter.saveDocument(
    "universities/uni_001",
    university,
    merge = true
)

// 批次寫入
pathAdapter.batchWrite(listOf(
    BatchOperation("universities/uni_001", BatchOperationType.SET, data1),
    BatchOperation("universities/uni_002", BatchOperationType.SET, data2)
))

// 刪除文檔
pathAdapter.deleteDocument("universities/uni_001")
```

### 實時監聽

```kotlin
// 監聽集合
val listener = pathAdapter.observeCollection(
    "universities",
    FirebaseUniversity::class.java
) { data ->
    // 處理更新
}

// 監聽文檔
val listener = pathAdapter.observeDocument(
    "universities/uni_001",
    FirebaseUniversity::class.java
) { data ->
    // 處理更新
}

// 取消監聽
listener.remove()
```

### 診斷工具

```kotlin
// 診斷路徑映射
val diagnostic = pathAdapter.diagnosePathMapping("universities")
Log.i(TAG, diagnostic.printDiagnostic())

// 測試路徑
val testResult = pathAdapter.testPath("universities")
Log.i(TAG, testResult.printResult())
```

---

## ⚙️ 配置方式

### 方式 1：程式碼配置

```kotlin
val config = PathMappingConfig.custom(
    PathMapping("universities", "uni"),
    PathMapping("app/users", "users/data")
)
```

### 方式 2：JSON 配置文件

**firebase_path_mapping.json**：
```json
{
  "mappings": [
    {
      "appPath": "universities",
      "firebasePath": "uni",
      "enabled": true
    }
  ]
}
```

**載入配置**：
```kotlin
val configLoader = PathMappingConfigLoader(context)
val config = configLoader.loadFromAssets()
val pathAdapter = FirebasePathAdapter(firestore, config)
```

### 方式 3：環境配置

```kotlin
val configLoader = PathMappingConfigLoader(context)
val config = configLoader.loadFromEnvironment("production")
```

---

## 🎯 常見場景

### 場景 1：路徑名稱不同

```kotlin
// Firebase: /uni/{id}
// 應用:   /universities/{id}

PathMapping("universities", "uni")
```

### 場景 2：多層級路徑

```kotlin
// Firebase: /users/data/{id}
// 應用:   /app/users/{id}

PathMapping("app/users", "users/data")
```

### 場景 3：多環境

```kotlin
// 開發：/dev_uni/{id}
// 生產：/uni/{id}

val config = when (env) {
    "dev" -> PathMapping("universities", "dev_uni")
    "prod" -> PathMapping("universities", "uni")
}
```

---

## 🔧 整合到 Repository

```kotlin
class UniversityRepository(
    private val pathAdapter: FirebasePathAdapter
) {
    suspend fun getAll() = pathAdapter.queryCollection(
        "universities",
        FirebaseUniversity::class.java
    )
    
    suspend fun getById(id: String) = pathAdapter.getDocument(
        "universities/$id",
        FirebaseUniversity::class.java
    )
}
```

---

## 📝 配置文件結構

```json
{
  "version": "1.0",
  "mappings": [
    {
      "appPath": "應用路徑",
      "firebasePath": "Firebase路徑",
      "description": "描述",
      "enabled": true
    }
  ]
}
```

---

## ⚡ 效能提示

1. **單例模式**：應用中使用單個 PathAdapter 實例
2. **快取配置**：配置文件只載入一次
3. **批次操作**：大量寫入使用 `batchWrite`
4. **適當索引**：確保 Firebase 有正確索引

---

## 🐛 故障排查

### 問題：路徑映射不生效

```kotlin
// 檢查映射規則
val diagnostic = pathAdapter.diagnosePathMapping("your/path")
Log.i(TAG, diagnostic.printDiagnostic())
```

### 問題：找不到數據

```kotlin
// 測試路徑是否存在
val testResult = pathAdapter.testPath("your/path")
Log.i(TAG, testResult.printResult())
```

### 問題：配置文件載入失敗

```kotlin
// 檢查文件是否存在於 assets 目錄
// 檢查 JSON 格式是否正確
// 查看 Logcat 錯誤訊息
```

---

## 📚 完整文檔

詳細說明請參閱：[Firebase PathAdapter 完整指南](./FIREBASE_PATH_ADAPTER_GUIDE.md)

完整範例請參閱：`app/src/main/java/com/youthcareerguide/app/examples/PathAdapterExamples.kt`

---

**需要幫助？** 查看完整文檔或提交 Issue

