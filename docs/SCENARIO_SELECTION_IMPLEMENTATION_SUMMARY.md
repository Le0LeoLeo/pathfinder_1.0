# 🎯 場景選擇功能實現總結

## ✅ 已完成的修改

### 修改的文件
1. `app/src/main/java/com/youthcareerguide/app/ui/ai_assistant/AiChatComposeActivity.kt`
2. `app/src/main/java/com/youthcareerguide/app/ui/ai_assistant/viewmodel/AiChatViewModel.kt`
3. `app/src/main/java/com/youthcareerguide/app/ui/ai/AIAssistantFragment.kt`
4. `app/src/main/res/layout/fragment_ai_assistant.xml`

---

## 📋 功能說明

### 兩個 Activity 的區別

| Activity | 技術 | ViewModel | 功能 | 使用狀態 |
|----------|------|-----------|------|---------|
| `AiChatActivity.kt` | XML + ViewBinding | AiChatViewModel | 基本對話 | ❌ 未使用 |
| `AiChatComposeActivity.kt` | Jetpack Compose | AiChatViewModelWithHistory | 對話 + 歷史記錄 + **場景選擇** | ✅ **正在使用** |

**重要**：應用目前使用的是 `AiChatComposeActivity`（Compose 版本）

---

## 🎨 實現的場景選擇功能

### 職業建議（PSYCHOLOGY）- 6 個場景

當用戶點擊「心理輔導」卡片後，會看到：

```
┌─────────────────────────────────────┐
│ APEX助手                            │
│ 你好呀 🧸 我是 APEX助手。           │
│ ...歡迎消息...                      │
├─────────────────────────────────────┤
│ 💡 選擇職場場景                     │
│                                     │
│ [💰 薪資談判] [🤝 職場人際]         │
│ [🔄 轉行焦慮] [😰 工作壓力]         │
│ [📈 職業發展] [🚪 離職決策]         │
└─────────────────────────────────────┘
```

**實現代碼**：
```kotlin
@Composable
fun CareerScenariosChips(onScenarioClick: (String) -> Unit) {
    val scenarios = listOf(
        "💰 薪資談判" to "我想諮詢關於薪資談判的問題",
        "🤝 職場人際" to "我想諮詢關於職場人際的問題",
        "🔄 轉行焦慮" to "我想諮詢關於轉行焦慮的問題",
        "😰 工作壓力" to "我想諮詢關於工作壓力的問題",
        "📈 職業發展" to "我想諮詢關於職業發展的問題",
        "🚪 離職決策" to "我想諮詢關於離職決策的問題"
    )
    
    // 3 行 × 2 列布局
    Column {
        Row { /* 第1-2個場景 */ }
        Row { /* 第3-4個場景 */ }
        Row { /* 第5-6個場景 */ }
    }
}
```

### 職涯規劃（CAREER）- 3 個引導問題

當用戶點擊「職涯規劃」卡片後，會看到：

```
┌─────────────────────────────────────┐
│ APEX助手                            │
│ 您好！我是您的職涯規劃助手 🗺️       │
│ ...歡迎消息...                      │
├─────────────────────────────────────┤
│ 💡 點擊問題開始回答                 │
│                                     │
│ [💰 收入目標]                       │
│ [⚖️ 工作平衡]                       │
│ [💪 個人優勢]                       │
└─────────────────────────────────────┘
```

**實現代碼**：
```kotlin
@Composable
fun CareerPlanningQuestionsChips(onScenarioClick: (String) -> Unit) {
    val questions = listOf(
        "💰 收入目標" to "我希望5年後達到的收入水平是：",
        "⚖️ 工作平衡" to "關於工作與生活平衡，我的想法是：",
        "💪 個人優勢" to "我認為自己最大的優勢是："
    )
    
    // 垂直排列
    Column {
        questions.forEach { (label, prompt) ->
            SuggestionChip(
                onClick = { onScenarioClick(prompt) },
                label = { Text(label) }
            )
        }
    }
}
```

---

## 🔧 技術實現細節

### 顯示邏輯

場景選擇按鈕會在以下條件下顯示：
```kotlin
// 在 LazyColumn 中
if (chatMessages.size == 1 && !chatMessages.first().isFromUser) {
    item {
        QuickScenariosSection(
            assistantType = assistantType,
            onScenarioClick = { scenario ->
                viewModel.sendMessage(scenario)
            }
        )
    }
}
```

**條件**：
1. 只有一條消息（歡迎消息）
2. 該消息不是用戶發送的（是 AI 的歡迎消息）

**行為**：
- 用戶點擊場景按鈕
- 自動發送對應的消息
- 場景按鈕消失（因為 chatMessages.size > 1）

### 布局方式

使用 `Column + Row` 代替 `FlowRow`：
- ✅ 更好的兼容性
- ✅ 避免 ExperimentalLayoutApi
- ✅ 精確控制布局

---

## 🐛 修復的錯誤

### 錯誤 1：ExperimentalLayoutApi 導入錯誤
```kotlin
// ❌ 錯誤
import androidx.compose.material3.ExperimentalLayoutApi
import androidx.compose.material3.FlowRow

// ✅ 修復：不使用 FlowRow，改用 Column + Row
```

### 錯誤 2：字符編碼問題
```kotlin
// ❌ 錯誤（第 795 行）
text =[object Object]擊問題開始回答"

// ✅ 修復
text = "💡 點擊問題開始回答"
```

### 錯誤 3：AssistantType 映射錯誤
```kotlin
// ❌ 錯誤
AssistantType.CAREER_PLANNING  // 不存在

// ✅ 修復
AssistantType.PSYCHOLOGY  // career → 職業建議
AssistantType.CAREER      // career_planning → 職涯規劃
```

---

## 📊 完整的功能映射

### AssistantType 枚舉定義
```kotlin
enum class AssistantType(val chatType: String) {
    EDUCATION("university"),        // 升學咨詢
    INTERVIEW("interview"),         // 模擬面試
    CAREER("career_planning"),      // 職涯規劃
    PSYCHOLOGY("career")            // 心理輔導/職業建議
}
```

### 3 Mode AI 映射

| 模式 | 卡片 | chat_type | AssistantType | 場景/輸出 |
|------|------|-----------|---------------|----------|
| 職業建議 | 心理輔導 | `career` | `PSYCHOLOGY` | 6 個職場場景 |
| 升學咨詢 | 大學選擇 | `university` | `EDUCATION` | 三梯度推薦 |
| 職涯規劃 | 職涯規劃 | `career_planning` | `CAREER` | 時間軸 + SWOT |

---

## 🚀 編譯狀態

### 當前編譯
⏳ 正在編譯中...

### 修復的問題
- [x] ExperimentalLayoutApi 導入錯誤
- [x] FlowRow 兼容性問題
- [x] 字符編碼錯誤
- [x] AssistantType 映射錯誤

### 預期結果
✅ 編譯成功

---

## 📱 測試步驟

編譯成功後：

### 1. 安裝應用
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 2. 測試職業建議
```bash
# 啟動應用
adb shell am start -n com.youthcareerguide.app/.NewUIMainActivity

# 點擊 AI 助手標籤
adb shell input tap 150 2300

# 點擊心理輔導卡片
adb shell input tap 540 400

# 等待 2 秒
Start-Sleep -Seconds 2

# 截圖查看場景按鈕
adb exec-out screencap -p > screenshots/career_scenarios_final.png
```

### 3. 預期看到
- ✅ 6 個職場場景按鈕（3 行 × 2 列）
- ✅ 每個按鈕都可點擊
- ✅ 點擊後自動發送消息

### 4. 測試職涯規劃
```bash
# 返回
adb shell input keyevent KEYCODE_BACK

# 點擊職涯規劃卡片
adb shell input tap 540 900

# 截圖查看引導問題按鈕
adb exec-out screencap -p > screenshots/career_planning_questions_final.png
```

### 5. 預期看到
- ✅ 3 個引導問題按鈕（垂直排列）
- ✅ 每個按鈕都可點擊
- ✅ 點擊後自動發送提示文字

---

## 🎉 最終效果

### 職業建議
用戶可以：
1. 看到 6 個職場場景選項
2. 點擊任一場景
3. 自動發送："我想諮詢關於[場景]的問題"
4. AI 提供針對性建議

### 職涯規劃
用戶可以：
1. 看到 3 個引導問題
2. 點擊任一問題
3. 自動發送提示："我希望5年後達到的收入水平是："
4. 用戶補充回答
5. AI 生成結構化的職涯規劃

---

**文檔創建時間**：2025-12-21 23:50  
**狀態**：等待編譯完成  
**預計完成時間**：編譯成功後即可使用


















