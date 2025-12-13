# 雙模式核心功能實現總結

## 概述

本文件總結了「雙模式」核心功能模組的實現情況。系統支持兩種用戶模式：
- **衝刺模式 (Sprint Mode)**: 適合有明確目標的用戶，提供數據分析和進度追蹤
- **探索模式 (Explore Mode)**: 適合還在尋找方向的用戶，提供靈感發現和輕鬆引導

## 已實現的文件

### 1. 首頁功能 (Feature: Home)

#### ✅ `HomeViewModel.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/HomeViewModel.kt`

**功能**:
- 注入 `UserModeManager`（通過直接使用單例）
- 提供 `userMode` StateFlow 供 UI 監聽
- 根據模式自動載入對應數據：
  - 衝刺模式：載入儀表板數據（目標、任務、面試倒數等）
  - 探索模式：載入發現流數據（職業冷知識、轉行故事等）

**關鍵代碼**:
```kotlin
// 直接使用 UserModeManager 的 Flow
val userMode: StateFlow<UserMode> = UserModeManager.observeMode()

// 監聽模式變化並載入對應數據
private fun observeUserMode() {
    viewModelScope.launch {
        userMode.collectLatest { mode ->
            when (mode) {
                UserMode.SPRINT -> loadDashboardData()
                UserMode.EXPLORE -> loadDiscoveryFeed()
            }
        }
    }
}
```

#### ✅ `ModeAwareHomeScreen.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/ModeAwareHomeScreen.kt`

**功能**:
- 監聽 ViewModel 的模式狀態
- 使用 `Crossfade` 動畫在 `SprintDashboard` 和 `ExploreDiscoveryFeed` 之間平滑切換
- 根據模式顯示不同的背景漸變色

**關鍵特性**:
- 使用 `Crossfade` 動畫（300ms 過渡時間）
- 直接從 `UserModeManager` 監聽模式變化
- 支持完整的數據回調和導航回調

**關鍵代碼**:
```kotlin
// 使用 Crossfade 動畫在模式間切換
Crossfade(
    targetState = userMode,
    animationSpec = tween(durationMillis = 300),
    label = "ModeSwitch"
) { mode ->
    when (mode) {
        UserMode.SPRINT -> SprintDashboard(...)
        UserMode.EXPLORE -> ExploreDiscoveryFeed(...)
    }
}
```

#### ✅ `SprintDashboard.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/sprint/SprintDashboard.kt`

**功能**:
- 衝刺模式專用的儀表板
- 包含以下組件：
  - ✅ 目標進度卡片 (GoalProgressCard)
  - ✅ 待辦事項清單 (TodoListCard)
  - ✅ 面試倒計時卡片 (InterviewCountdownCard)
  - ✅ 差距分析卡片 (GapAnalysisCard) - 基礎版，完整雷達圖待實現
  - ✅ 競爭排名卡片 (RankingCard)
  - ✅ 統計概覽卡片 (StatsOverviewCard)

#### ✅ `ExploreDiscoveryFeed.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/explore/ExploreDiscoveryFeed.kt`

**功能**:
- 探索模式專用的發現流
- 包含以下組件：
  - ✅ 每日一句 (DailyQuoteCard)
  - ✅ 職業靈感卡片 (DiscoveryCard)
  - ✅ 職業圖鑒卡片 (CareerCardItem)
  - ⏳ 興趣探測入口 - UI 已準備，具體實現待完成

### 2. AI 服務 (AI Service)

#### ✅ `DynamicPromptProvider.kt`
**位置**: `app/src/main/java/com/youthcareerguide/app/ai/utils/DynamicPromptProvider.kt`

**功能**:
- 實作 `getSystemPrompt(mode: UserMode)` 方法
- 根據模式返回不同的 Prompt：
  - **衝刺模式**: 魔鬼教練 Prompt
    - 語氣：嚴格、直接、高效率
    - 策略：專注目標達成，數據驅動
    - 關鍵詞：數據、行動、差距、結果
  - **探索模式**: 溫柔嚮導 Prompt
    - 語氣：溫暖、包容、啟發性
    - 策略：開放式引導，發現興趣
    - 關鍵詞：熱情、故事、可能性、沒關係

**使用方式**:
```kotlin
@Inject
lateinit var promptProvider: DynamicPromptProvider

val systemPrompt = promptProvider.getSystemPrompt(UserMode.SPRINT)
// 或
val systemPrompt = promptProvider.getSystemPrompt(UserMode.EXPLORE)
```

**提示詞特點**:
- 衝刺模式：直接指出弱點，要求立即行動，用數據衡量進度
- 探索模式：多問開放式問題，提供情緒價值，減少焦慮感

## 核心依賴

### UserModeManager
**位置**: `core/data/src/main/java/com/youthcareerguide/core/data/session/UserModeManager.kt`

這是一個單例對象，提供以下功能：
- `observeMode(): StateFlow<UserMode>` - 觀察模式變化
- `getUserMode(): UserMode` - 獲取當前模式
- `setMode(mode: UserMode)` - 設置模式
- `hasSelectedMode(): Boolean` - 檢查是否已選擇模式

### UserMode 枚舉
**位置**: `core/data/src/main/java/com/youthcareerguide/core/data/model/UserMode.kt`

定義兩種模式：
- `UserMode.SPRINT` - 衝刺模式
- `UserMode.EXPLORE` - 探索模式

## 使用示例

### 1. 在首頁使用 ModeAwareHomeScreen

```kotlin
@Composable
fun HomeScreen() {
    ModeAwareHomeScreen(
        // 數據
        goals = goals,
        tasks = tasks,
        discoveries = discoveries,
        dailyQuote = dailyQuote,
        
        // 回調
        onGoalClick = { goal -> /* 處理目標點擊 */ },
        onTaskClick = { task -> /* 處理任務點擊 */ },
        onDiscoveryClick = { discovery -> /* 處理發現點擊 */ },
        
        // 導航
        onNavigateToAI = { /* 導航到 AI 助手 */ },
        onNavigateToInterview = { /* 導航到面試 */ }
    )
}
```

### 2. 在 AI 服務中使用 DynamicPromptProvider

```kotlin
class IntelligentQAService @Inject constructor(
    private val promptProvider: DynamicPromptProvider
) {
    fun getSystemPrompt(): String {
        val currentMode = UserModeManager.getUserMode()
        return promptProvider.getSystemPrompt(currentMode)
    }
}
```

### 3. 切換用戶模式

```kotlin
// 在設置頁面或其他地方
UserModeManager.setMode(UserMode.SPRINT)  // 切換到衝刺模式
UserModeManager.setMode(UserMode.EXPLORE) // 切換到探索模式
```

## 模式切換流程

1. **用戶在設置頁面選擇模式**
   - 調用 `UserModeManager.setMode(newMode)`

2. **UserModeManager 更新內部狀態**
   - 更新 `_currentMode` StateFlow
   - 保存到 SharedPreferences

3. **HomeViewModel 監聽到變化**
   - `userMode.collectLatest { mode -> ... }`
   - 根據模式載入對應數據

4. **ModeAwareHomeScreen 響應變化**
   - `Crossfade` 動畫觸發
   - 平滑切換到對應的儀表板或發現流

5. **AI 服務使用新模式 Prompt**
   - 下次對話時使用新的系統提示詞

## 待實現功能

### 1. 差距分析雷達圖（完整版）
- 當前：基礎卡片 UI
- 待實現：完整的可視化雷達圖

### 2. 興趣探測功能
- 當前：UI 入口已準備
- 待實現：Tinder-style 滑動交互

### 3. 魔鬼教練功能（完整版）
- 當前：Prompt 已實現
- 待實現：主動追問進度的具體邏輯

### 4. 溫柔夥伴功能（完整版）
- 當前：Prompt 已實現
- 待實現：情緒價值提供的具體機制

## 技術細節

### 動畫實現
- 使用 Jetpack Compose 的 `Crossfade` 動畫
- 過渡時間：300ms
- 背景漸變根據模式動態變化

### 狀態管理
- 使用 Kotlin Flow 和 StateFlow
- ViewModel 負責業務邏輯和狀態管理
- UI 通過 `collectAsStateWithLifecycle` 觀察狀態

### 依賴注入
- `DynamicPromptProvider` 使用 `@Singleton` 和 `@Inject`
- `HomeViewModel` 目前不使用 Hilt（可選升級）

## 測試建議

1. **模式切換測試**
   - 驗證模式切換時的動畫效果
   - 驗證數據載入邏輯

2. **AI Prompt 測試**
   - 驗證不同模式下的 Prompt 是否正確
   - 驗證 AI 回應是否符合模式風格

3. **數據持久化測試**
   - 驗證模式選擇是否正確保存
   - 驗證應用重啟後模式是否保持

## 相關文件

- `core/data/src/main/java/com/youthcareerguide/core/data/model/UserMode.kt` - 模式定義
- `core/data/src/main/java/com/youthcareerguide/core/data/session/UserModeManager.kt` - 模式管理器
- `feature/home/src/main/java/com/youthcareerguide/feature/home/data/model/Goal.kt` - 數據模型
- `feature/home/IMPLEMENTATION_SUMMARY.md` - 詳細實現說明
- `feature/home/QUICK_START.md` - 快速開始指南

---

**最後更新**: 2024年
**狀態**: ✅ 核心功能已實現，部分高級功能待完善

