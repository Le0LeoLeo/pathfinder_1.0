# 📚 Firebase 整合指南：如何將 AssessmentResult 存入 Firebase

> **作者**：Youth Career Guide Team  
> **日期**：2024-10-25  
> **目標**：零成本方案，使用 Firebase Authentication + Firestore

---

## 🎯 目標

將用戶的職涯測評結果（`AssessmentResult`）存儲到 Firebase Firestore，實現：
- ✅ **雲端同步**：多設備訪問
- ✅ **歷史記錄**：保留所有測評結果
- ✅ **零成本**：每天免費 50,000 次讀取

---

## 📦 已完成的配置

### ✅ Step 1：Firebase SDK 已集成

**app/build.gradle**
```gradle
dependencies {
    // Firebase - 零成本方案
    implementation platform('com.google.firebase:firebase-bom:33.5.1')
    implementation('com.google.firebase:firebase-auth-ktx')
    implementation('com.google.firebase:firebase-firestore-ktx')
}
```

**core/data/build.gradle**（核心數據模組）
```gradle
dependencies {
    // Firebase
    implementation platform('com.google.firebase:firebase-bom:33.5.1')
    implementation('com.google.firebase:firebase-auth-ktx')
    implementation('com.google.firebase:firebase-firestore-ktx')
}
```

### ✅ Step 2：google-services.json 已放置

```
D:\APP_CPA\主介面\
├── app/
│   ├── google-services.json  ✅
│   └── build.gradle
```

### ✅ Step 3：Firebase 已初始化

`core/data/src/main/java/com/youthcareerguide/core/data/firebase/FirebaseConfig.kt` 已配置好。

---

## 🚀 如何將 AssessmentResult 存入 Firebase

### 方法 1️⃣：創建 Repository（推薦）

#### Step 1：創建 Firestore 數據模型

在 `feature/assessment/src/main/java/com/youthcareerguide/feature/assessment/data/` 創建 `FirebaseAssessmentRepository.kt`：

```kotlin
package com.youthcareerguide.feature.assessment.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase Assessment Repository
 * 將 AssessmentResult 存儲到 Firestore
 */
@Singleton
class FirebaseAssessmentRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    companion object {
        private const val TAG = "FirebaseAssessmentRepo"
        private const val COLLECTION_ASSESSMENTS = "assessments"
    }

    /**
     * 保存測評結果到 Firebase
     * 
     * @param result AssessmentResult 對象
     * @return Result<String> 成功返回文檔 ID，失敗返回錯誤
     */
    suspend fun saveAssessmentResult(result: AssessmentResult): Result<String> = try {
        // 檢查用戶是否登錄
        val userId = auth.currentUser?.uid
            ?: return Result.failure(Exception("用戶未登錄"))

        // 準備 Firestore 數據
        val data = hashMapOf(
            "userId" to userId,
            "hollandCode" to result.hollandCode,
            "topThreeTypes" to result.topThreeTypes.map { mapOf(
                "type" to it.type,
                "score" to it.score,
                "percentage" to it.percentage,
                "description" to it.description
            ) },
            "allScores" to result.allScores.map { mapOf(
                "type" to it.type,
                "score" to it.score,
                "percentage" to it.percentage,
                "description" to it.description
            ) },
            "personality" to result.personality,
            "strengths" to result.strengths,
            "weaknesses" to result.weaknesses,
            "careerDirections" to result.careerDirections,
            "studyMethods" to result.studyMethods,
            "developmentSuggestions" to result.developmentSuggestions,
            "timestamp" to Date(),  // 存儲時間戳
            "createdAt" to System.currentTimeMillis()
        )

        // 存入 Firestore
        val docRef = firestore.collection(COLLECTION_ASSESSMENTS)
            .add(data)
            .await()

        Log.d(TAG, "測評結果已保存：${docRef.id}")
        Result.success(docRef.id)
    } catch (e: Exception) {
        Log.e(TAG, "保存測評結果失敗", e)
        Result.failure(e)
    }

    /**
     * 獲取用戶的所有測評結果（最新在前）
     */
    suspend fun getUserAssessments(): Result<List<AssessmentResult>> = try {
        val userId = auth.currentUser?.uid
            ?: return Result.failure(Exception("用戶未登錄"))

        val snapshot = firestore.collection(COLLECTION_ASSESSMENTS)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val results = snapshot.documents.mapNotNull { doc ->
            try {
                // 將 Firestore 數據轉換為 AssessmentResult
                val hollandCode = doc.getString("hollandCode") ?: ""
                val topThreeTypes = (doc.get("topThreeTypes") as? List<*>)?.mapNotNull { 
                    // 轉換邏輯...
                    null  // 簡化版
                } ?: emptyList()
                
                // 完整的 AssessmentResult 構建...
                null  // 需要實現完整轉換
            } catch (e: Exception) {
                Log.e(TAG, "解析測評結果失敗", e)
                null
            }
        }

        Result.success(results)
    } catch (e: Exception) {
        Log.e(TAG, "獲取測評結果失敗", e)
        Result.failure(e)
    }

    /**
     * 刪除測評結果
     */
    suspend fun deleteAssessment(documentId: String): Result<Unit> = try {
        firestore.collection(COLLECTION_ASSESSMENTS)
            .document(documentId)
            .delete()
            .await()

        Log.d(TAG, "測評結果已刪除：$documentId")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "刪除測評結果失敗", e)
        Result.failure(e)
    }
}
```

---

#### Step 2：在 ViewModel 中使用

在您的 `AssessmentResultViewModel` 或類似的 ViewModel 中：

```kotlin
package com.youthcareerguide.feature.assessment.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.assessment.data.AssessmentResult
import com.youthcareerguide.feature.assessment.data.FirebaseAssessmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class AssessmentResultViewModel @Inject constructor(
    private val firebaseRepo: FirebaseAssessmentRepository
) : ViewModel() {

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState

    sealed class SaveState {
        object Idle : SaveState()
        object Loading : SaveState()
        data class Success(val documentId: String) : SaveState()
        data class Error(val message: String) : SaveState()
    }

    /**
     * 保存測評結果到 Firebase
     */
    fun saveResultToFirebase(result: AssessmentResult) {
        viewModelScope.launch {
            _saveState.value = SaveState.Loading

            firebaseRepo.saveAssessmentResult(result).fold(
                onSuccess = { documentId ->
                    _saveState.value = SaveState.Success(documentId)
                },
                onFailure = { error ->
                    _saveState.value = SaveState.Error(
                        error.message ?: "保存失敗"
                    )
                }
            )
        }
    }
}
```

---

#### Step 3：在 UI 中調用

在您的測評結果頁面（例如 `AssessmentResultScreen.kt`）：

```kotlin
@Composable
fun AssessmentResultScreen(
    result: AssessmentResult,
    viewModel: AssessmentResultViewModel = viewModel()
) {
    val saveState by viewModel.saveState.collectAsState()

    Column {
        // 顯示測評結果...
        
        // 保存按鈕
        Button(
            onClick = { viewModel.saveResultToFirebase(result) },
            enabled = saveState !is SaveState.Loading
        ) {
            when (saveState) {
                is SaveState.Loading -> Text("正在保存...")
                is SaveState.Success -> Text("✓ 已保存")
                is SaveState.Error -> Text("保存失敗，重試")
                else -> Text("保存到雲端")
            }
        }

        // 顯示保存狀態
        when (val state = saveState) {
            is SaveState.Success -> {
                Text(
                    "已保存到雲端！ID: ${state.documentId}",
                    color = Color.Green
                )
            }
            is SaveState.Error -> {
                Text(
                    "保存失敗：${state.message}",
                    color = Color.Red
                )
            }
            else -> {}
        }
    }
}
```

---

### 方法 2️⃣：直接在 Activity/Fragment 中使用

如果您沒有使用 ViewModel，可以直接在 Activity 或 Fragment 中操作：

```kotlin
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AssessmentResultActivity : AppCompatActivity() {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private fun saveResultToFirebase(result: AssessmentResult) {
        lifecycleScope.launch {
            try {
                // 檢查用戶登錄
                val userId = auth.currentUser?.uid
                if (userId == null) {
                    Toast.makeText(this@AssessmentResultActivity, 
                        "請先登錄", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // 準備數據
                val data = hashMapOf(
                    "userId" to userId,
                    "hollandCode" to result.hollandCode,
                    "personality" to result.personality,
                    "timestamp" to Date(),
                    // 添加其他字段...
                )

                // 保存到 Firestore
                val docRef = firestore.collection("assessments")
                    .add(data)
                    .await()

                Toast.makeText(this@AssessmentResultActivity,
                    "保存成功！ID: ${docRef.id}", Toast.LENGTH_SHORT).show()
                    
            } catch (e: Exception) {
                Log.e("Assessment", "保存失敗", e)
                Toast.makeText(this@AssessmentResultActivity,
                    "保存失敗：${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
```

---

## 📊 Firestore 數據結構

保存後的數據在 Firebase Console 中看起來像這樣：

```
assessments (collection)
  └── documentId (auto-generated)
      ├── userId: "abc123..."
      ├── hollandCode: "RIA"
      ├── topThreeTypes: [
      │     {type: "R", score: 45, percentage: 0.75, description: "..."},
      │     {type: "I", score: 40, percentage: 0.67, description: "..."},
      │     {type: "A", score: 35, percentage: 0.58, description: "..."}
      │   ]
      ├── personality: "您是一個..."
      ├── strengths: ["動手能力強", "邏輯思維", ...]
      ├── careerDirections: ["工程師", "數據分析師", ...]
      ├── timestamp: Date(2024-10-25T...)
      └── createdAt: 1729876543210
```

---

## 🔒 安全規則（重要！）

在 Firebase Console → Firestore Database → Rules，添加安全規則：

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // 測評結果：只能讀寫自己的數據
    match /assessments/{document} {
      allow read, write: if request.auth != null 
        && resource.data.userId == request.auth.uid;
      allow create: if request.auth != null 
        && request.resource.data.userId == request.auth.uid;
    }
  }
}
```

這確保：
- ✅ 只有登錄用戶才能操作
- ✅ 用戶只能訪問自己的測評結果
- ✅ 防止數據洩露

---

## 🔐 用戶認證

### 匿名登錄（最簡單）

如果您還沒有用戶系統，可以使用 Firebase 匿名登錄：

```kotlin
import com.google.firebase.auth.FirebaseAuth

val auth = FirebaseAuth.getInstance()

// 匿名登錄
auth.signInAnonymously()
    .addOnSuccessListener { authResult ->
        Log.d("Auth", "匿名登錄成功：${authResult.user?.uid}")
        // 現在可以保存數據了
    }
    .addOnFailureListener { e ->
        Log.e("Auth", "匿名登錄失敗", e)
    }
```

### 在 Application 類中初始化

在 `app/src/main/java/com/youthcareerguide/app/YouthCareerGuideApp.kt`：

```kotlin
class YouthCareerGuideApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Firebase 會自動初始化，但確保用戶登錄
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            // 自動匿名登錄
            auth.signInAnonymously()
                .addOnSuccessListener {
                    Log.d("App", "用戶已匿名登錄")
                }
        }
    }
}
```

---

## 📈 查詢示例

### 獲取用戶的最新測評

```kotlin
suspend fun getLatestAssessment(): AssessmentResult? {
    val userId = auth.currentUser?.uid ?: return null
    
    val snapshot = firestore.collection("assessments")
        .whereEqualTo("userId", userId)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(1)
        .get()
        .await()
    
    return snapshot.documents.firstOrNull()?.let {
        // 轉換為 AssessmentResult
    }
}
```

### 獲取歷史記錄（最近 10 次）

```kotlin
suspend fun getAssessmentHistory(): List<AssessmentResult> {
    val userId = auth.currentUser?.uid ?: return emptyList()
    
    val snapshot = firestore.collection("assessments")
        .whereEqualTo("userId", userId)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(10)
        .get()
        .await()
    
    return snapshot.documents.mapNotNull {
        // 轉換為 AssessmentResult
    }
}
```

---

## 🧪 測試 Firebase 連接

創建一個簡單的測試函數：

```kotlin
fun testFirebaseConnection() {
    lifecycleScope.launch {
        try {
            // 測試寫入
            val testData = hashMapOf("test" to "Hello Firebase!")
            val docRef = firestore.collection("test")
                .add(testData)
                .await()
            
            Log.d("Firebase", "✅ 連接成功！文檔 ID: ${docRef.id}")
            
            // 測試讀取
            val doc = firestore.collection("test")
                .document(docRef.id)
                .get()
                .await()
            
            Log.d("Firebase", "✅ 讀取成功：${doc.data}")
            
            // 清理測試數據
            docRef.delete().await()
            
        } catch (e: Exception) {
            Log.e("Firebase", "❌ 連接失敗", e)
        }
    }
}
```

---

## 📱 完整示例：保存按鈕點擊事件

```kotlin
saveToCloudButton.setOnClickListener {
    // 顯示加載動畫
    progressBar.visibility = View.VISIBLE
    
    lifecycleScope.launch {
        try {
            // 確保用戶登錄
            var userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId == null) {
                // 自動匿名登錄
                FirebaseAuth.getInstance()
                    .signInAnonymously()
                    .await()
                userId = FirebaseAuth.getInstance().currentUser?.uid
            }
            
            // 準備數據
            val data = hashMapOf(
                "userId" to userId,
                "hollandCode" to assessmentResult.hollandCode,
                "personality" to assessmentResult.personality,
                "strengths" to assessmentResult.strengths,
                "careerDirections" to assessmentResult.careerDirections,
                "timestamp" to Date()
            )
            
            // 保存到 Firestore
            val docRef = FirebaseFirestore.getInstance()
                .collection("assessments")
                .add(data)
                .await()
            
            // 隱藏加載動畫
            progressBar.visibility = View.GONE
            
            // 顯示成功提示
            Toast.makeText(this@AssessmentResultActivity,
                "✅ 已保存到雲端！", Toast.LENGTH_SHORT).show()
                
            // 可選：更新 UI
            saveToCloudButton.text = "✓ 已保存"
            saveToCloudButton.isEnabled = false
            
        } catch (e: Exception) {
            // 隱藏加載動畫
            progressBar.visibility = View.GONE
            
            // 顯示錯誤
            Log.e("Assessment", "保存失敗", e)
            Toast.makeText(this@AssessmentResultActivity,
                "❌ 保存失敗：${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
```

---

## 💰 成本估算（零成本方案）

### Firebase 免費額度：

| 服務 | 每天免費額度 | 您的預估使用 |
|------|------------|------------|
| **Firestore 讀取** | 50,000 次 | ~100 次 |
| **Firestore 寫入** | 20,000 次 | ~50 次 |
| **Firestore 刪除** | 20,000 次 | ~10 次 |
| **儲存空間** | 1 GB | < 10 MB |

### 結論：
✅ **完全免費** - 除非您的應用有 **數千名每日活躍用戶**

---

## 🔧 故障排除

### 問題 1：`User not authenticated`
**解決方案：** 確保用戶已登錄（匿名或其他方式）

```kotlin
if (FirebaseAuth.getInstance().currentUser == null) {
    FirebaseAuth.getInstance().signInAnonymously().await()
}
```

### 問題 2：`PERMISSION_DENIED`
**解決方案：** 檢查 Firestore 安全規則（見上文）

### 問題 3：`google-services.json not found`
**解決方案：** 確認文件在 `app/` 目錄下

---

## ✅ 檢查清單

- [x] Firebase SDK 已添加到 `app/build.gradle`
- [x] Firebase SDK 已添加到 `core/data/build.gradle`
- [x] `google-services.json` 已放置在 `app/` 目錄
- [x] Google Services plugin 已應用
- [ ] 在 Firebase Console 啟用 Firestore
- [ ] 在 Firebase Console 啟用 Authentication（匿名登錄）
- [ ] 配置 Firestore 安全規則
- [ ] 實現保存邏輯
- [ ] 測試保存功能

---

## 📞 需要幫助？

如果遇到問題：

1. **檢查 Logcat**：查找 Firebase 相關錯誤
2. **Firebase Console**：檢查數據是否已保存
3. **安全規則**：確保規則允許您的操作
4. **網絡連接**：Firebase 需要網絡連接

---

## 🎉 完成！

現在您已經知道如何：
- ✅ 保存 `AssessmentResult` 到 Firebase Firestore
- ✅ 查詢用戶的測評歷史
- ✅ 實現零成本雲端同步

**下一步：** 實現用戶查看歷史記錄的 UI 界面！

---

**版本：** 1.0  
**最後更新：** 2024-10-25

