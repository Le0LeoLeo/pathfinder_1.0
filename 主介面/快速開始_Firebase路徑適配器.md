# 🚀 Firebase 路徑適配器 - 快速開始卡片

> **3 分鐘解決 Firebase 路徑不匹配問題**

---

## ❓ 您的問題

```
❌ Firebase 資料庫路徑：/uni/{id}
❌ 應用程式預期路徑：/universities/{id}
❌ 不想修改 Firebase 資料庫
```

## ✅ 解決方案

**使用 FirebasePathAdapter - 透明路徑適配！**

---

## 📦 快速安裝（3 步驟）

### 步驟 1：複製核心文件

將這些文件複製到您的專案：

```
core/data/src/main/java/.../firebase/
├── FirebasePathAdapter.kt
└── PathMappingConfigLoader.kt
```

### 步驟 2：創建配置文件

創建 `app/src/main/assets/firebase_path_mapping.json`：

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

### 步驟 3：初始化並使用

```kotlin
// 初始化（在 Application 或 Repository 中）
val configLoader = PathMappingConfigLoader(context)
val config = configLoader.loadFromAssets()
val pathAdapter = FirebasePathAdapter(firestore, config)

// 使用（應用使用 "universities"，自動映射到 "uni"）
val result = pathAdapter.queryCollection(
    appCollectionPath = "universities",
    resultClass = FirebaseUniversity::class.java
)
```

**完成！** 🎉

---

## 💡 核心概念

```
應用程式請求：/universities/uni_001
       ↓
  [PathAdapter]
       ↓
Firebase 查詢：/uni/uni_001
       ↓
   返回結果
```

---

## 📖 常用操作

### 查詢集合

```kotlin
pathAdapter.queryCollection(
    "universities",
    FirebaseUniversity::class.java
)
```

### 獲取文檔

```kotlin
pathAdapter.getDocument(
    "universities/uni_001",
    FirebaseUniversity::class.java
)
```

### 保存文檔

```kotlin
pathAdapter.saveDocument(
    "universities/uni_001",
    university,
    merge = true
)
```

### 實時監聽

```kotlin
val listener = pathAdapter.observeCollection(
    "universities",
    FirebaseUniversity::class.java
) { universities ->
    // 自動更新
}
```

---

## 🎯 您的場景（大學資料）

### 配置

```kotlin
val config = PathMappingConfig.custom(
    PathMapping("universities", "uni", "大學資料集合")
)
val pathAdapter = FirebasePathAdapter(firestore, config)
```

### Repository 中使用

```kotlin
class UniversityRepository(
    private val pathAdapter: FirebasePathAdapter
) {
    suspend fun getAllUniversities() = pathAdapter.queryCollection(
        "universities",  // 應用路徑
        FirebaseUniversity::class.java
    )
    // 自動映射到 Firebase 的 "uni" 路徑
}
```

---

## ✨ 優勢

- ✅ **無需修改 Firebase** - 資料庫結構不變
- ✅ **透明轉換** - 應用程式無感知
- ✅ **高效能** - 路徑映射 < 1ms
- ✅ **易於配置** - JSON 或程式碼配置
- ✅ **完整支援** - 所有 Firebase 操作

---

## 📚 完整文檔

| 文檔 | 內容 |
|------|------|
| **README_FIREBASE_PATH_ADAPTER.md** | 專案概述、快速開始 |
| **docs/FIREBASE_PATH_ADAPTER_GUIDE.md** | 完整使用指南 |
| **docs/FIREBASE_PATH_ADAPTER_QUICK_REFERENCE.md** | 快速參考 |
| **app/.../examples/PathAdapterExamples.kt** | 8 個完整範例 |

---

## 🔧 故障排查

### 問題：路徑映射不生效

```kotlin
// 使用診斷工具
val diagnostic = pathAdapter.diagnosePathMapping("universities")
Log.i(TAG, diagnostic.printDiagnostic())
```

### 問題：找不到數據

```kotlin
// 測試路徑
val testResult = pathAdapter.testPath("universities")
Log.i(TAG, testResult.printResult())
```

---

## 🎓 學習路徑

1. **立即開始**（3 分鐘） ← 您在這裡
2. **閱讀完整指南**（30 分鐘）→ `docs/FIREBASE_PATH_ADAPTER_GUIDE.md`
3. **運行範例**（10 分鐘）→ `PathAdapterExamples.kt`
4. **整合到專案**（1 小時）

---

## 💬 常見問題

**Q: 會影響效能嗎？**  
A: 路徑映射 < 1ms，可忽略

**Q: 支援實時監聽嗎？**  
A: 完全支援！

**Q: 可以多個路徑映射嗎？**  
A: 可以！配置多個 PathMapping

---

## 🎉 開始使用

```kotlin
// 1. 創建配置
val config = PathMappingConfig.custom(
    PathMapping("universities", "uni")
)

// 2. 初始化
val pathAdapter = FirebasePathAdapter(firestore, config)

// 3. 使用
val result = pathAdapter.queryCollection(
    "universities",
    FirebaseUniversity::class.java
)

// 完成！🎉
```

---

**需要幫助？** 查看完整文檔或提交 Issue

**祝您開發順利！** 🚀

---

**Youth Career Guide Team | 2024-10-26**

