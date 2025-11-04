# 🎉 立即開始使用AI系統

> **狀態**: ✅ 核心組件已成功導入  
> **準備時間**: 5-10分鐘  
> **開始日期**: 2025-10-29

---

## 🚀 快速開始（3步驟）

### 步驟 1: 添加Gradle依賴（2分鐘）

打開 `app/build.gradle`，添加以下內容：

```gradle
plugins {
    id 'kotlin-kapt'  // 新增此行
}

dependencies {
    // Room 數據庫
    implementation "androidx.room:room-runtime:2.6.0"
    implementation "androidx.room:room-ktx:2.6.0"
    kapt "androidx.room:room-compiler:2.6.0"
    
    // Retrofit (DeepSeek API)
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.11.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.11.0'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    
    // JSON
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

然後點擊 **Sync Now**。

> **提示**: 完整依賴配置請查看 `app\build.gradle.ai_dependencies.txt`

### 步驟 2: 配置API Key（1分鐘）

編輯文件: `app/src/main/java/com/youthcareerguide/app/ai/chatbot/network/DeepSeekApiService.kt`

找到第16行，替換為您的API Key：

```kotlin
"Authorization: Bearer YOUR_DEEPSEEK_API_KEY_HERE"
```

> **獲取API Key**: https://platform.deepseek.com/

### 步驟 3: 開始使用（2分鐘）

在您的Activity中添加：

```kotlin
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase
import com.youthcareerguide.app.ai.chatbot.network.RetrofitClient
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager

class YourActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化AI服務
        val database = AppDatabase.getDatabase(this)
        val apiService = RetrofitClient.getDeepSeekApiService()
        val localQAManager = LocalQAManager(database.localQADao())
        val intelligentQAService = IntelligentQAService(apiService, localQAManager)
        
        // 測試AI
        lifecycleScope.launch {
            val response = intelligentQAService.generateIntelligentResponse("歡迎")
            println("AI回應: $response")
            // 在TextView或Toast中顯示response
        }
    }
}
```

---

## ✅ 測試清單

完成以下測試確認系統正常：

- [ ] Gradle同步成功
- [ ] 編譯通過（無錯誤）
- [ ] API Key已配置
- [ ] 執行測試代碼，收到歡迎消息
- [ ] 嘗試提問："我想了解澳門升學"，收到個性化回應

---

## 📚 更多功能

### 智能問答

```kotlin
// 發送任意問題
val response = intelligentQAService.generateIntelligentResponse(
    "我TME英文很好，想讀商科，有什麼推薦？"
)
```

### MBTI人格測試

```kotlin
val personalityQuizService = PersonalityQuizService()
personalityQuizService.startQuiz()

// 監聽結果
personalityQuizService.quizState.collect { state ->
    when (state) {
        is QuizState.Completed -> {
            println("人格類型: ${state.result.personality.code}")
            println("推薦專業: ${state.result.matchedMajors}")
        }
    }
}
```

---

## 📖 完整文檔

| 文檔 | 說明 |
|------|------|
| `AI系統導入完成報告.md` | 已導入組件清單 |
| `AI系統導入指南.md` | 完整導入指南 |
| `AI系統使用示例.kt` | 代碼使用示例 |
| `app\build.gradle.ai_dependencies.txt` | Gradle依賴詳解 |

---

## ⚙️ 已導入的核心功能

✅ **智能升學諮詢** - 基於DeepSeek AI  
✅ **MBTI人格測試** - 10題快速測評  
✅ **專業智能匹配** - 基於興趣和能力  
✅ **本地問答支持** - 離線備份  
✅ **文本清理工具** - 優化顯示  

---

## 🐛 遇到問題？

### Q: 編譯錯誤 "Unresolved reference"
**A**: 確保已添加所有依賴並執行 Sync Now

### Q: API調用失敗 403
**A**: 檢查API Key是否正確，確認DeepSeek賬戶有餘額

### Q: Room數據庫錯誤
**A**: 清除app數據重試，或查看Logcat錯誤信息

---

## 🎊 開始探索！

您已經準備好使用AI系統了！

**建議您**:
1. 先運行測試代碼確認功能正常
2. 查看 `AI系統使用示例.kt` 了解更多用法
3. 根據需求自定義UI界面
4. 添加更多本地QA模板

**需要幫助？**  
查看 `AI系統導入指南.md` 獲取詳細說明

---

**最後更新**: 2025-10-29  
**狀態**: ✅ 可立即使用

