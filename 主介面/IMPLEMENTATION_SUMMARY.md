# 智能目標系統實現總結

## 📊 當前實現狀態

### ✅ 已完成（70%）

1. **資料庫設計** - 100%
   - ✅ TargetEntity（目標實體）
   - ✅ MilestoneEntity（里程碑實體）
   - ✅ DAO 層（TargetDao, MilestoneDao）
   - ✅ AppDatabase 已包含實體（版本 16）

2. **Repository 層** - 100%
   - ✅ GoalRepository（完整的 CRUD 操作）
   - ✅ 進度自動計算邏輯
   - ✅ 距離目標日期計算

3. **ViewModel 層** - 100%
   - ✅ GoalViewModel（狀態管理）
   - ✅ 目標和里程碑的創建、更新、刪除

4. **AI 分析服務** - 100%
   - ✅ GoalAnalysisService（百度文心 4.5T API）
   - ✅ 錄取難度分析
   - ✅ 里程碑生成（3-5 個，權重總和 100%）

5. **設定目標 UI** - 80%
   - ✅ SetTargetBottomSheet（完整的 BottomSheetDialog）
   - ⚠️ 需要整合到大學詳情頁
   - ⚠️ 需要整合到 AI 聊天室

### ⚠️ 待實現（30%）

1. **進度條與待辦事項的連動 UI** - 0%
   - ❌ 進度條組件（只讀，動畫更新）
   - ❌ 待辦列表 UI（勾選框）
   - ❌ UI 綁定和動畫效果

2. **面試倒數與通知** - 0%
   - ❌ WorkManager 排程（每天早上 8:00）
   - ❌ 通知內容生成（AI 生成每日建議）
   - ❌ 連續紀錄（Streak）追蹤

3. **AI 對話更新進度** - 0%
   - ❌ IntelligentQAService 關鍵字檢測
   - ❌ Function Calling 或關鍵字解析
   - ❌ 自動更新資料庫

4. **探索模式內容生成優化** - 部分完成
   - ✅ DiscoveryFeedRefreshWorker（每日刷新）
   - ⚠️ 需要優化內容生成 Prompt
   - ⚠️ 需要個性化通知（Nudge）

---

## 🎯 下一步實現建議

### 優先級 1：完成 UI 整合

1. **在大學詳情頁添加「設定為目標」按鈕**
   ```kotlin
   // 在 UniversityDetailScreen.kt 中添加
   Button(
       onClick = { showSetTargetDialog = true },
       modifier = Modifier.padding(16.dp)
   ) {
       Icon(Icons.Default.TrackChanges, "設定為目標")
       Text("設定為目標")
   }
   
   if (showSetTargetDialog) {
       SetTargetBottomSheet(
           universityName = university.name,
           majorName = selectedMajor ?: "",
           onDismiss = { showSetTargetDialog = false },
           onTargetSet = { targetId ->
               // 處理目標設定成功
           },
           goalViewModel = goalViewModel,
           goalAnalysisService = goalAnalysisService
       )
   }
   ```

2. **在 AI 聊天室中檢測關鍵字**
   ```kotlin
   // 在 IntelligentQAService.kt 中添加
   private fun detectGoalSettingIntent(userMessage: String): GoalSettingIntent? {
       val patterns = listOf(
           "我把(.+)設為目標",
           "設定(.+)為目標",
           "我要考(.+)"
       )
       // 解析並返回 GoalSettingIntent
   }
   ```

### 優先級 2：實現進度條與待辦事項 UI

1. **創建 GoalProgressScreen.kt**
   - 顯示目標信息
   - 進度條（只讀，動畫更新）
   - 待辦列表（勾選框）

2. **實現動畫效果**
   - 使用 `animateFloatAsState` 實現進度條動畫
   - 使用 `AnimatedVisibility` 實現列表項動畫

### 優先級 3：實現 WorkManager 通知

1. **創建 GoalNotificationWorker.kt**
   ```kotlin
   class GoalNotificationWorker(
       context: Context,
       params: WorkerParameters
   ) : CoroutineWorker(context, params) {
       override suspend fun doWork(): Result {
           // 1. 獲取活躍目標
           // 2. 計算距離天數
           // 3. 調用 AI 生成每日建議
           // 4. 發送通知
       }
   }
   ```

2. **在 Application.kt 中排程**
   ```kotlin
   // 每天早上 8:00 執行
   val constraints = Constraints.Builder()
       .setRequiredNetworkType(NetworkType.CONNECTED)
       .build()
   
   val workRequest = PeriodicWorkRequestBuilder<GoalNotificationWorker>(
       repeatInterval = 1,
       repeatIntervalTimeUnit = TimeUnit.DAYS
   )
       .setConstraints(constraints)
       .setInitialDelay(calculateDelayTo8AM(), TimeUnit.MILLISECONDS)
       .build()
   ```

### 優先級 4：實現 AI 對話更新進度

1. **在 IntelligentQAService.kt 中添加關鍵字檢測**
   ```kotlin
   suspend fun generateIntelligentResponse(...): String {
       // 檢測目標設定意圖
       val goalIntent = detectGoalSettingIntent(userMessage)
       if (goalIntent != null) {
           // 處理目標設定
           return handleGoalSetting(goalIntent)
       }
       
       // 檢測任務完成意圖
       val taskIntent = detectTaskCompletionIntent(userMessage)
       if (taskIntent != null) {
           // 處理任務完成
           return handleTaskCompletion(taskIntent)
       }
       
       // 正常 AI 回應
       return generateAIResponse(userMessage)
   }
   ```

---

## 📝 技術細節

### 進度計算公式
```kotlin
TotalProgress = Sum(CompletedMilestone.weight)
```
- 進度條數值**不允許手動拉動**
- 當用戶在「待辦列表」勾選完成一項時，觸發動畫更新進度條

### AI Prompt 模板
已包含在 `GoalAnalysisService.kt` 中，使用百度文心 4.5T API。

### 數據庫版本
- **AppDatabase 版本**：16
- **包含實體**：TargetEntity, MilestoneEntity
- **TypeConverter**：MilestoneConverters（處理 MilestoneStatus 枚舉）

---

## 🔍 相關文件

### 已實現
- `core/data/src/main/java/com/youthcareerguide/core/data/model/TargetEntity.kt`
- `core/data/src/main/java/com/youthcareerguide/core/data/model/MilestoneEntity.kt`
- `core/data/src/main/java/com/youthcareerguide/core/data/repository/GoalRepository.kt`
- `feature/home/src/main/java/com/youthcareerguide/feature/home/GoalViewModel.kt`
- `feature/home/src/main/java/com/youthcareerguide/feature/home/service/GoalAnalysisService.kt`
- `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/SetTargetBottomSheet.kt` ✅ 新增

### 待實現
- `feature/home/src/main/java/com/youthcareerguide/feature/home/ui/GoalProgressScreen.kt` ⏳
- `feature/home/src/main/java/com/youthcareerguide/feature/home/worker/GoalNotificationWorker.kt` ⏳
- `app/src/main/java/com/youthcareerguide/app/ai/chatbot/service/IntelligentQAService.kt` ⚠️ 需要修改

---

## ✅ 驗證清單

- [x] 資料庫設計完成
- [x] Repository 層完成
- [x] ViewModel 層完成
- [x] AI 分析服務完成
- [x] 設定目標 UI 組件完成
- [ ] 大學詳情頁整合
- [ ] AI 聊天室整合
- [ ] 進度條與待辦事項 UI
- [ ] WorkManager 通知
- [ ] AI 對話更新進度

---

**最後更新**：2025-01-XX  
**完成度**：70%
