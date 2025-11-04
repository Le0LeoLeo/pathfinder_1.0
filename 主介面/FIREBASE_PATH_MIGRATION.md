# Firebase 路徑遷移記錄

## 📅 遷移日期
2025-10-26

## 🎯 遷移目標
將大學資料庫的集合路徑從 `uni` 更改為 `universities`

## 📊 舊路徑結構
```
/uni/uni/{大學名稱}/{大學名稱}
```

## ✨ 新路徑結構
```
/universities/{大學名稱}
```

## 📝 修改內容

### 1. FirebaseUniversityRepository.kt
**路徑**: `core/data/src/main/java/com/youthcareerguide/core/data/firebase/FirebaseUniversityRepository.kt`

**修改項目**:
- ✅ 將 `COLLECTION_UNIVERSITIES` 從 `"uni"` 改為 `"universities"`
- ✅ 移除了 `DOCUMENT_UNIVERSITIES` 常量（不再需要）
- ✅ 更新了 `getUniversityDocument()` 方法，簡化路徑結構
- ✅ 更新了 `getAllUniversityNames()` 方法，直接查詢 universities 集合
- ✅ 更新了所有註釋中的路徑說明

**主要變更**:
```kotlin
// 舊代碼
private const val COLLECTION_UNIVERSITIES = "uni"
private const val DOCUMENT_UNIVERSITIES = "uni"

private fun getUniversityDocument(universityName: String): DocumentReference {
    return firestore.collection(COLLECTION_UNIVERSITIES)
        .document(DOCUMENT_UNIVERSITIES)
        .collection(universityName)
        .document(universityName)
}

// 新代碼
private const val COLLECTION_UNIVERSITIES = "universities"

private fun getUniversityDocument(universityName: String): DocumentReference {
    return firestore.collection(COLLECTION_UNIVERSITIES)
        .document(universityName)
}
```

### 2. FirebaseDataImporter.kt
**路徑**: `app/src/main/java/com/youthcareerguide/app/firebase/FirebaseDataImporter.kt`

**修改項目**:
- ✅ 將 `COLLECTION_UNIVERSITIES` 從 `"uni"` 改為 `"universities"`
- ✅ 移除了 `DOCUMENT_UNIVERSITIES` 常量
- ✅ 更新了 `hasData()` 方法中的路徑檢查邏輯
- ✅ 更新了所有路徑相關的日誌輸出

**主要變更**:
```kotlin
// 舊代碼
private const val COLLECTION_UNIVERSITIES = "uni"
private const val DOCUMENT_UNIVERSITIES = "uni"

val snapshot = firestore.collection(COLLECTION_UNIVERSITIES)
    .document(DOCUMENT_UNIVERSITIES)
    .collection(firstUniversity)
    .document(firstUniversity)
    .get(com.google.firebase.firestore.Source.SERVER)
    .await()

// 新代碼
private const val COLLECTION_UNIVERSITIES = "universities"

val snapshot = firestore.collection(COLLECTION_UNIVERSITIES)
    .document(firstUniversity)
    .get(com.google.firebase.firestore.Source.SERVER)
    .await()
```

### 3. BulkUniversityImporter.kt
**路徑**: `app/src/main/java/com/youthcareerguide/app/firebase/BulkUniversityImporter.kt`

**修改項目**:
- ✅ 將 `COLLECTION_UNIVERSITIES` 從 `"uni"` 改為 `"universities"`
- ✅ 移除了 `DOCUMENT_UNIVERSITIES` 和 `SUBCOLLECTION_UNI` 常量
- ✅ 更新了 `universitiesCollection` 屬性，簡化集合引用
- ✅ 更新了所有註釋中的路徑說明

**主要變更**:
```kotlin
// 舊代碼
private const val COLLECTION_UNIVERSITIES = "uni"
private const val DOCUMENT_UNIVERSITIES = "uni"
private const val SUBCOLLECTION_UNI = "uni"

private val universitiesCollection
    get() = firestore.collection(COLLECTION_UNIVERSITIES)
        .document(DOCUMENT_UNIVERSITIES)
        .collection(SUBCOLLECTION_UNI)

// 新代碼
private const val COLLECTION_UNIVERSITIES = "universities"

private val universitiesCollection
    get() = firestore.collection(COLLECTION_UNIVERSITIES)
```

### 4. BulkUniversityData.kt
**路徑**: `app/src/main/java/com/youthcareerguide/app/firebase/BulkUniversityData.kt`

**修改項目**:
- ✅ 將 `COLLECTION_UNIVERSITIES` 從 `"uni"` 改為 `"universities"`
- ✅ 移除了 `DOCUMENT_UNIVERSITIES` 和 `SUBCOLLECTION_UNI` 常量
- ✅ 更新了 `getUniversitiesCollection()` 方法
- ✅ 更新了日誌輸出中的路徑顯示

### 5. FirebasePathDiagnosticActivity.kt
**路徑**: `app/src/main/java/com/youthcareerguide/app/debug/FirebasePathDiagnosticActivity.kt`

**修改項目**:
- ✅ 更新了測試路徑列表，將 `universities` 路徑設為首選
- ✅ 將舊的 `uni` 路徑標記為「舊路徑」

## ✅ 驗證結果

### Lint 檢查
- ✅ FirebaseUniversityRepository.kt - 無錯誤
- ✅ FirebaseDataImporter.kt - 無錯誤
- ✅ BulkUniversityImporter.kt - 無錯誤
- ✅ BulkUniversityData.kt - 無錯誤

### 路徑一致性檢查
所有文件已成功更新至新的路徑結構 `/universities/{大學名稱}`

## 📋 後續步驟

### 1. Firebase 數據遷移
⚠️ **重要**: 您需要在 Firebase Console 中執行以下操作：

#### 選項 A: 手動遷移（推薦用於少量數據）
1. 登入 Firebase Console
2. 進入 Firestore Database
3. 將 `/uni/uni/` 路徑下的所有大學文檔複製到 `/universities/` 集合
4. 驗證新路徑下的數據完整性
5. 刪除舊路徑下的數據（可選）

#### 選項 B: 使用腳本遷移（推薦用於大量數據）
可以使用 Firebase Admin SDK 編寫遷移腳本：

```javascript
// 範例 Node.js 遷移腳本（需要 Firebase Admin SDK）
const admin = require('firebase-admin');
admin.initializeApp();
const db = admin.firestore();

async function migrateData() {
  const uniDoc = db.collection('uni').doc('uni');
  const subcollections = await uniDoc.listCollections();
  
  for (const subcollection of subcollections) {
    const universityName = subcollection.id;
    const universityDoc = await subcollection.doc(universityName).get();
    
    if (universityDoc.exists) {
      // 複製到新路徑
      await db.collection('universities').doc(universityName).set(universityDoc.data());
      console.log(`遷移完成: ${universityName}`);
    }
  }
}

migrateData();
```

### 2. 應用程式測試
- [ ] 測試大學列表載入功能
- [ ] 測試大學詳情顯示功能
- [ ] 測試搜尋功能
- [ ] 測試篩選功能
- [ ] 測試數據導入功能

### 3. 清理舊數據（選用）
在確認新路徑工作正常後，可以考慮刪除舊路徑下的數據：
- `/uni/uni/` 路徑下的所有數據

## 🔧 Firebase 規則更新

記得更新 Firestore Security Rules：

```javascript
// 舊規則
match /uni/uni/{universityName}/{universityDoc} {
  allow read: if true;
  allow write: if request.auth != null;
}

// 新規則
match /universities/{universityName} {
  allow read: if true;
  allow write: if request.auth != null;
}
```

## 📞 支援

如有任何問題，請聯繫開發團隊。

---

**遷移狀態**: ✅ 代碼更新完成 | ⏳ 數據遷移待執行
**最後更新**: 2025-10-26
**更新者**: AI Assistant

