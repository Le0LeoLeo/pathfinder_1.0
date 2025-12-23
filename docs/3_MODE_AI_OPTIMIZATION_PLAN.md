# 3 Mode AI 助手優化計劃

## 📋 當前狀態

### ✅ 已部署功能
所有三個 AI 助手功能都已成功部署到應用中：

1. **職業建議** - 通過 AI 聊天系統（`career` 模式）
2. **升學咨詢** - 完整獨立功能 + AI 聊天系統（`university` 模式）
3. **職涯規劃** - 通過 AI 聊天系統（`career_planning` 模式）

### 🎯 用戶訪問路徑
```
主頁 → AI 助手標籤 → 選擇服務卡片 → AI 聊天界面
```

---

## 🚀 優化建議（按優先級排序）

### 優先級 P0：增強用戶體驗

#### 1. 完善職業建議場景選擇 ⭐⭐⭐
**目標**：讓用戶可以直接選擇職場場景，而不是純文字對話

**實現方案**：
```kotlin
// 在 CareerAdviceScreen.kt 中
@Composable
fun CareerAdviceScreen() {
    val careerScenarios = listOf(
        CareerScenario("salary_negotiation", "薪資談判", "如何與主管談判薪資"),
        // ... 其他場景
    )

    LazyVerticalGrid(columns = GridCells.Fixed(2)) {
        items(careerScenarios) { scenario ->
            ScenarioCard(scenario = scenario) { 
                // ✅ 實現：啟動 AI 聊天並預填場景
                val intent = Intent(context, AiChatActivity::class.java).apply {
                    putExtra("chat_type", "career")
                    putExtra("initial_message", "我想諮詢關於${scenario.title}的問題")
                }
                context.startActivity(intent)
            }
        }
    }
}
```

**預估工時**：2-3 小時

---

#### 2. 完善職涯規劃生成按鈕 ⭐⭐⭐
**目標**：讓用戶填寫問卷後可以一鍵生成職涯規劃

**實現方案**：
```kotlin
// 在 CareerPlanningScreen.kt 中
Button(onClick = { 
    // ✅ 實現：調用 AI 生成職涯規劃
    val prompt = buildCareerPlanningPrompt(interviewState.value)
    val intent = Intent(context, AiChatActivity::class.java).apply {
        putExtra("chat_type", "career_planning")
        putExtra("initial_message", prompt)
        putExtra("auto_send", true) // 自動發送
    }
    context.startActivity(intent)
}) {
    Text("生成職涯規劃")
}

// 構建提示詞
fun buildCareerPlanningPrompt(answers: Map<String, String>): String {
    return """
        請根據以下信息為我生成一份5年職涯規劃：
        - 收入目標：${answers["income_goal"]}
        - 工作生活平衡：${answers["work_life_balance"]}
        - 個人優勢：${answers["personal_strength"]}
        
        請包含：
        1. 5年職涯時間軸（短期/中期/長期目標）
        2. SWOT 分析（優勢/劣勢/機會/威脅）
        3. 具體行動建議
    """.trimIndent()
}
```

**預估工時**：3-4 小時

---

### 優先級 P1：功能增強

#### 3. 添加對話歷史記錄查看 ⭐⭐
**目標**：讓用戶可以查看過往的 AI 對話記錄

**實現方案**：
- 在 AI 助手頁面添加「歷史記錄」按鈕
- 顯示按類型分組的對話列表
- 點擊可重新打開對話

**預估工時**：4-6 小時

---

#### 4. 職涯規劃結果保存與展示 ⭐⭐
**目標**：保存 AI 生成的職涯規劃，支援查看和更新

**實現方案**：
```kotlin
// 創建 CareerPlan 數據模型
@Entity(tableName = "career_plans")
data class CareerPlan(
    @PrimaryKey val id: String,
    val userId: String,
    val timeline: List<CareerPhase>,
    val swotAnalysis: SWOTAnalysis,
    val createdAt: Date,
    val updatedAt: Date
)

// 在 CareerPlanningScreen 中添加「查看我的規劃」按鈕
Button(onClick = {
    navController.navigate("career_plan_detail")
}) {
    Text("查看我的職涯規劃")
}
```

**預估工時**：6-8 小時

---

### 優先級 P2：體驗優化

#### 5. 統一 AI 對話風格 ⭐
**目標**：確保四種 AI 人設的對話風格一致且專業

**實現方案**：
- 優化 `AIPromptProvider` 中的系統提示詞
- 添加更多場景化的回應模板
- 測試並調整各人設的語氣

**預估工時**：4-6 小時

---

#### 6. 添加快速問題建議 ⭐
**目標**：在對話界面提供常見問題快捷按鈕

**實現方案**：
```kotlin
// 在 AiChatActivity 中添加快速問題區域
val quickQuestions = when (assistantType) {
    AssistantType.CAREER -> listOf(
        "如何與老闆談加薪？",
        "如何處理職場衝突？",
        "是否應該跳槽？"
    )
    AssistantType.CAREER_PLANNING -> listOf(
        "如何規劃未來5年？",
        "如何提升競爭力？",
        "如何平衡工作與生活？"
    )
    // ... 其他類型
}

// 顯示為可點擊的 Chip
FlowRow {
    quickQuestions.forEach { question ->
        Chip(onClick = { sendMessage(question) }) {
            Text(question)
        }
    }
}
```

**預估工時**：2-3 小時

---

## 📊 優化時間表

### 第一週（核心功能完善）
- [ ] Day 1-2: 完善職業建議場景選擇
- [ ] Day 3-4: 完善職涯規劃生成按鈕
- [ ] Day 5: 測試與修復

### 第二週（功能增強）
- [ ] Day 1-3: 添加對話歷史記錄
- [ ] Day 4-5: 職涯規劃結果保存與展示

### 第三週（體驗優化）
- [ ] Day 1-2: 統一 AI 對話風格
- [ ] Day 3: 添加快速問題建議
- [ ] Day 4-5: 全面測試與優化

---

## 🎯 預期成果

完成所有優化後，用戶將獲得：

1. **更直觀的入口**
   - 職業建議：場景卡片選擇 → AI 對話
   - 職涯規劃：問卷填寫 → 一鍵生成 → 查看結果

2. **更完整的功能**
   - 對話歷史記錄
   - 職涯規劃保存與追蹤
   - 快速問題建議

3. **更好的體驗**
   - 統一的 AI 對話風格
   - 流暢的操作流程
   - 個性化的建議

---

## 📝 結論

**當前狀態**：三個 AI 助手功能都已成功部署並可用 ✅

**優化方向**：
- 短期（1週）：完善核心交互邏輯
- 中期（2-3週）：增強功能完整性
- 長期：持續優化用戶體驗

**建議**：優先完成 P0 級別的優化，這將顯著提升用戶體驗，讓功能更加完整和易用。

---

**文檔更新時間**：2025-12-21  
**作者**：Cascade AI Assistant


















