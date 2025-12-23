# 📚 AI 聊天 Activities 說明文檔

## 🎯 兩個 Activity 的區別

### 1. AiChatActivity.kt - XML 版本（舊版）❌

**技術棧**：
- UI：XML 布局 + ViewBinding
- RecyclerView + Adapter
- 傳統 Android View 系統

**ViewModel**：
- `AiChatViewModel`（基礎版本）
- 只支援單一對話

**功能**：
- ✅ 基本 AI 對話
- ❌ 無歷史記錄
- ❌ 無多會話管理

**使用狀態**：
- ❌ **目前未被使用**
- 保留作為備用方案

---

### 2. AiChatComposeActivity.kt - Compose 版本（新版）✅

**技術棧**：
- UI：Jetpack Compose（現代化聲明式 UI）
- LazyColumn
- Material3 設計系統

**ViewModel**：
- `AiChatViewModelWithHistory`（增強版本）
- 支援多會話管理

**功能**：
- ✅ AI 對話
- ✅ **側邊欄歷史記錄**
- ✅ 多會話管理
- ✅ 創建/切換/刪除對話
- ✅ **場景選擇按鈕**（新增）

**使用狀態**：
- ✅ **目前正在使用**
- 所有 AI 助手功能都使用此 Activity

---

## 🔄 應用實際使用的流程

### 用戶點擊 AI 助手卡片時

```kotlin
// 在 AIAssistantFragment.kt 中
private fun startAiChat(chatType: String) {
    // ✅ 使用 Compose 版本
    val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
        putExtra("chat_type", chatType)
    }
    startActivity(intent)
}
```

**結論**：所有 AI 功能都使用 `AiChatComposeActivity`

---

## ✅ 最新實現的場景選擇功能

### 實現位置
`app/src/main/java/com/youthcareerguide/app/ui/ai_assistant/AiChatComposeActivity.kt`

### 新增的 Composable 函數

#### 1. QuickScenariosSection
```kotlin
@Composable
fun QuickScenariosSection(
    assistantType: AssistantType,
    onScenarioClick: (String) -> Unit
) {
    when (assistantType) {
        AssistantType.PSYCHOLOGY -> CareerScenariosChips(...)  // 6 個場景
        AssistantType.CAREER -> CareerPlanningQuestionsChips(...)  // 3 個問題
        else -> { /* 不顯示 */ }
    }
}
```

#### 2. CareerScenariosChips - 6 個職場場景
```kotlin
@Composable
fun CareerScenariosChips(onScenarioClick: (String) -> Unit) {
    // 顯示 6 個場景按鈕：
    // 💰 薪資談判  🤝 職場人際
    // 🔄 轉行焦慮  😰 工作壓力
    // 📈 職業發展  🚪 離職決策
}
```

#### 3. CareerPlanningQuestionsChips - 3 個引導問題
```kotlin
@Composable
fun CareerPlanningQuestionsChips(onScenarioClick: (String) -> Unit) {
    // 顯示 3 個問題按鈕：
    // 💰 收入目標
    // ⚖️ 工作平衡
    // 💪 個人優勢
}
```

### 顯示邏輯
```kotlin
// 在 LazyColumn 中，當只有一條歡迎消息時顯示場景選項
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

---

## 🎨 UI 布局結構

### 職業建議（PSYCHOLOGY）

```
┌─────────────────────────────────────┐
│ 🧸 心理輔導              [×]        │
├─────────────────────────────────────┤
│                                     │
│ [頭像] APEX助手                     │
│        你好呀 🧸 我是 APEX助手。    │
│        ...歡迎消息...               │
│                                     │
│ ┌─────────────────────────────┐   │
│ │ 💡 選擇職場場景              │   │
│ │                              │   │
│ │ [💰 薪資談判] [🤝 職場人際]  │   │
│ │ [🔄 轉行焦慮] [😰 工作壓力]  │   │
│ │ [📈 職業發展] [🚪 離職決策]  │   │
│ └─────────────────────────────┘   │
│                                     │
│ ┌─────────────────────────────┐   │
│ │ 輸入您的問題...    [發送]   │   │
│ └─────────────────────────────┘   │
└─────────────────────────────────────┘
```

### 職涯規劃（CAREER）

```
┌─────────────────────────────────────┐
│ 🗺️ 職涯規劃              [×]        │
├─────────────────────────────────────┤
│                                     │
│ [頭像] APEX助手                     │
│        您好！我是您的職涯規劃助手   │
│        ...歡迎消息...               │
│                                     │
│ ┌─────────────────────────────┐   │
│ │ 💡 點擊問題開始回答          │   │
│ │                              │   │
│ │ [💰 收入目標]                │   │
│ │ [⚖️ 工作平衡]                │   │
│ │ [💪 個人優勢]                │   │
│ └─────────────────────────────┘   │
│                                     │
│ ┌─────────────────────────────┐   │
│ │ 輸入您的問題...    [發送]   │   │
│ └─────────────────────────────┘   │
└─────────────────────────────────────┘
```

---

## 🔧 技術實現細節

### 避免的問題

#### 問題 1：FlowRow 版本兼容
```kotlin
// ❌ 原本使用 FlowRow（需要較新版本的 Compose）
@OptIn(ExperimentalLayoutApi::class)
FlowRow { ... }

// ✅ 改用 Column + Row（兼容性更好）
Column {
    Row { /* 第1-2個按鈕 */ }
    Row { /* 第3-4個按鈕 */ }
    Row { /* 第5-6個按鈕 */ }
}
```

#### 問題 2：Chip border 類型
```kotlin
// ❌ 原本的寫法
border = SuggestionChipDefaults.suggestionChipBorder(
    borderColor = Color.Transparent
)

// ✅ 簡化寫法（移除 border 參數）
// 直接使用默認的 border
```

### 按鈕布局

#### 職業建議：3 行 × 2 列
```
Row 1: [💰 薪資談判] [🤝 職場人際]
Row 2: [🔄 轉行焦慮] [😰 工作壓力]
Row 3: [📈 職業發展] [🚪 離職決策]
```

#### 職涯規劃：3 行 × 1 列
```
Row 1: [💰 收入目標]
Row 2: [⚖️ 工作平衡]
Row 3: [💪 個人優勢]
```

---

## 📊 功能對比表

| 特性 | AiChatActivity (XML) | AiChatComposeActivity (Compose) |
|------|---------------------|--------------------------------|
| UI 技術 | XML + ViewBinding | Jetpack Compose |
| ViewModel | AiChatViewModel | AiChatViewModelWithHistory |
| 歷史記錄 | ❌ 無 | ✅ 側邊欄 |
| 多會話 | ❌ 無 | ✅ 支援 |
| 場景選擇 | ✅ 已添加（未使用） | ✅ 已添加（**正在使用**） |
| 使用狀態 | ❌ 未使用 | ✅ **正在使用** |

---

## 🚀 編譯與測試

### 編譯狀態
```bash
./gradlew assembleDebug
```
⏳ 正在編譯中...

### 預期結果

編譯成功後，用戶將看到：

#### 職業建議
- ✅ 6 個可點擊的場景按鈕
- ✅ 點擊後自動發送對應消息
- ✅ 發送後按鈕消失

#### 職涯規劃
- ✅ 3 個引導問題按鈕
- ✅ 點擊後輸入框自動填入提示
- ✅ 用戶補充回答即可

---

## 📝 總結

### 當前使用的 Activity
**`AiChatComposeActivity.kt`** ✅

### 已實現的功能
1. ✅ AI 對話
2. ✅ 歷史記錄側邊欄
3. ✅ 多會話管理
4. ✅ **6 個職場場景選擇按鈕**
5. ✅ **3 個職涯規劃引導問題按鈕**

### 修改的文件
1. `AiChatComposeActivity.kt` - 添加場景選擇 UI
2. `AiChatViewModel.kt` - 更新歡迎消息
3. `AIAssistantFragment.kt` - 更新點擊邏輯
4. `fragment_ai_assistant.xml` - 隱藏面試準備卡片

### 下一步
- ⏳ 等待編譯完成
- 📱 安裝到設備
- 📸 截圖驗證
- ✅ 用戶測試

---

**文檔創建時間**：2025-12-21 23:45  
**狀態**：編譯中  
**預計完成**：編譯成功後即可使用


















