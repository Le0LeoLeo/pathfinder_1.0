# 雙模式系統 (Dual Mode System) 完整實現文檔

## 📋 概述

本系統實現了基於用戶意向 (User Intent) 的動態架構，支持兩種用戶模式：
- **衝刺模式 (SPRINT)**: 適合有明確目標的用戶，提供數據分析和進度追蹤
- **探索模式 (EXPLORE)**: 適合還在尋找方向的用戶，提供靈感發現和輕鬆引導

## ✅ 已實現的文件

### 1. 核心數據層 (Core Data Layer)

#### ✅ `core/data/model/UserMode.kt`
**位置**: `core/data/src/main/java/com/youthcareerguide/core/data/model/UserMode.kt`

**功能**:
- 定義 `UserMode` 枚舉：`SPRINT` (衝刺模式) 和 `EXPLORE` (探索模式)
- 提供 `fromValue()` 方法用於從字符串值轉換
- 提供默認模式 (`EXPLORE`)

**狀態**: ✅ 已存在，無需修改

---

#### ✅ `core/data/session/UserModeManager.kt`
**位置**: `core/data/src/main/java/com/youthcareerguide/core/data/session/UserModeManager.kt`

**功能**:
- 使用 `SharedPreferences` 儲存用戶模式
- 支持 Hilt 依賴注入（`@Singleton`, `@Inject`）
- 提供 `userModeFlow: Flow<UserMode>` 供觀察模式變化
- 提供 `suspend fun setMode(mode: UserMode)` 設置模式
- 提供 `observeMode(): StateFlow<UserMode>` 觀察模式
- 提供 `getUserMode(): UserMode` 獲取當前模式
- 提供同步版本的 `setModeSync()` 用於向后兼容
- 包含向后兼容的全局訪問器 `UserModeManagerObject`

**關鍵代碼**:
```kotlin
@Singleton
class UserModeManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val userModeFlow: Flow<UserMode> = _currentMode.asStateFlow()
    
    suspend fun setMode(mode: UserMode) { ... }
    
    fun observeMode(): StateFlow<UserMode> { ... }
}
```

**狀態**: ✅ 已更新，支持 Hilt 注入

---

### 2. 認證與引導層 (Auth & Onboarding)

#### ✅ `feature/auth/ui/IntentSelectionScreen.kt`
**位置**: `feature/auth/src/main/java/com/youthcareerguide/feature/auth/IntentSelectionScreen.kt`

**功能**:
- 顯示兩個大卡片供用戶選擇模式：
  1. **衝刺模式卡片** (紅色系，Icon: `TrendingUp`): 標題「我有明確目標」
  2. **探索模式卡片** (藍色系，Icon: `Explore`): 標題「我還在尋找方向」
- 點擊卡片後立即回調 `onModeSelected(UserMode)`
- 使用動畫效果（縮放和彈簧動畫）

**關鍵特性**:
- 全屏大卡片設計
- 漸變背景
- 點擊動畫反饋
- 選擇指示器

**狀態**: ✅ 已更新，使用 `TrendingUp` 圖標（代表衝刺/火箭發射）

---

### 3. 首頁功能層 (Feature Home)

#### ✅ `feature/home/ui/SprintDashboard.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/sprint/SprintDashboard.kt`

**功能**:
- 顯示「今日衝刺進度」區塊
- 包含統計卡片 (StatCard)：面試倒數、目標達成率
- 包含「差距分析」文字區塊
- 包含「待辦清單」區塊
- 包含其他衝刺模式相關組件

**狀態**: ✅ 已存在，功能完整

---

#### ✅ `feature/home/ui/ExploreDiscoveryFeed.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/explore/ExploreDiscoveryFeed.kt`

**功能**:
- 顯示「每日一句」卡片 (Quote Card)
- 顯示「職業靈感」卡片列表
- 提供「興趣探測」按鈕

**狀態**: ✅ 已存在，功能完整

---

#### ✅ `feature/home/HomeViewModel.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/HomeViewModel.kt`

**功能**:
- 監聽 `UserModeManager` 的模式變化
- 將 `userModeFlow` 轉換為 `StateFlow` 供 UI 使用
- 根據模式自動載入對應數據：
  - 衝刺模式：載入儀表板數據（目標、任務、面試倒數等）
  - 探索模式：載入發現流數據（職業靈感、每日一句等）

**關鍵代碼**:
```kotlin
val userMode: StateFlow<UserMode> = UserModeManager.observeMode()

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

**狀態**: ✅ 已更新，正確監聽用戶模式

---

#### ✅ `feature/home/ui/ModeAwareHomeScreen.kt`
**位置**: `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/ModeAwareHomeScreen.kt`

**功能**:
- 監聽 ViewModel 的 `userMode` 狀態
- 使用 `Crossfade` 動畫在 `SprintDashboard` 與 `ExploreDiscoveryFeed` 之間平滑切換
- 根據模式顯示不同的背景漸變色

**關鍵特性**:
- 使用 `Crossfade` 動畫（300ms 過渡時間）
- 直接從 `UserModeManager` 監聽模式變化
- 支持完整的數據回調和導航回調

**關鍵代碼**:
```kotlin
val userMode by UserModeManager.observeMode().collectAsStateWithLifecycle()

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

**狀態**: ✅ 已存在，功能完整

---

### 4. AI 服務層 (AI Service)

#### ✅ `app/ai/utils/DynamicPromptProvider.kt`
**位置**: `app/src/main/java/com/youthcareerguide/app/ai/utils/DynamicPromptProvider.kt`

**功能**:
- 實現 `getSystemPrompt(mode: UserMode): String` 方法
- 根據模式返回不同的 Prompt：
  - **SPRINT 模式**：魔鬼教練 Prompt
    - 語氣：嚴格、直接、高效率
    - 策略：專注目標達成，數據驅動
    - 關鍵詞：數據、行動、差距、結果
  - **EXPLORE 模式**：溫柔嚮導 Prompt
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

**狀態**: ✅ 已創建，功能完整

---

## 🔧 使用方法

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
    private val promptProvider: DynamicPromptProvider,
    private val userModeManager: UserModeManager
) {
    fun getSystemPrompt(): String {
        val currentMode = userModeManager.getUserMode()
        return promptProvider.getSystemPrompt(currentMode)
    }
}
```

### 3. 切換用戶模式

**通過 Hilt 注入（推薦）**:
```kotlin
class SettingsViewModel @Inject constructor(
    private val userModeManager: UserModeManager
) : ViewModel() {
    
    fun switchToSprintMode() {
        viewModelScope.launch {
            userModeManager.setMode(UserMode.SPRINT)
        }
    }
}
```

**向后兼容方式（不推薦）**:
```kotlin
// 在設置頁面或其他地方
UserModeManager.getInstance(context).setModeSync(UserMode.SPRINT)  // 同步
// 或
viewModelScope.launch {
    UserModeManager.getInstance(context).setMode(UserMode.EXPLORE)  // 異步
}
```

### 4. 觀察模式變化

```kotlin
@Composable
fun ModeIndicator() {
    val userMode by UserModeManager.observeMode().collectAsStateWithLifecycle()
    
    Text("當前模式: ${userMode.displayName}")
}
```

---

## 🔄 模式切換流程

1. **用戶在設置頁面選擇模式**
   - 調用 `userModeManager.setMode(newMode)`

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

---

## 📝 注意事項

### 向后兼容

為了保持與現有代碼的兼容性，`UserModeManager` 提供了多種訪問方式：

1. **Hilt 注入（推薦）**：
   ```kotlin
   @Inject
   lateinit var userModeManager: UserModeManager
   ```

2. **全局實例（向后兼容）**：
   ```kotlin
   UserModeManager.getInstance(context).setModeSync(mode)
   ```

3. **Object 包裝器（向后兼容）**：
   ```kotlin
   UserModeManagerObject.setMode(mode, context)
   ```

### 初始化

如果使用 Hilt，無需手動初始化。`UserModeManager` 會在首次注入時自動初始化。

如果使用向后兼容方式，需要在 Application 中初始化：
```kotlin
// 在 Application.onCreate() 中
UserModeManager.getInstance(this)
```

---

## 🎯 後續改進建議

1. **Hilt Module 配置**
   - 確保 `UserModeManager` 在 Hilt 模組中正確提供
   - 可在 `core/data/di/DataModule.kt` 中添加（如果需要）

2. **模式切換動畫優化**
   - 可以添加更豐富的過渡動畫
   - 可以添加模式切換的確認對話框

3. **數據持久化**
   - 當前使用 SharedPreferences，可以考慮升級到 DataStore

4. **測試**
   - 添加單元測試驗證模式切換邏輯
   - 添加 UI 測試驗證模式切換動畫

---

## 📂 相關文件

- `core/data/src/main/java/com/youthcareerguide/core/data/model/UserMode.kt` - 模式定義
- `core/data/src/main/java/com/youthcareerguide/core/data/session/UserModeManager.kt` - 模式管理器
- `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/ModeAwareHomeScreen.kt` - 模式感知首頁
- `feature/home/DUAL_MODE_IMPLEMENTATION.md` - 詳細實現說明
- `app/src/main/java/com/youthcareerguide/app/ai/utils/DynamicPromptProvider.kt` - AI 提示詞提供者

---

**最後更新**: 2024年
**狀態**: ✅ 核心功能已實現並可正常使用

