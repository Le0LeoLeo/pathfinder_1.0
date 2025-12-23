# 🔧 缺失功能實現計劃

## 📋 問題分析

根據截圖和代碼檢查，發現以下功能**已定義但未實現**：

### ❌ 缺失功能 1：職業建議場景選擇頁面

**預期**：用戶點擊「心理輔導」卡片後，應該看到 6 個職場場景選擇
**實際**：直接進入 AI 聊天界面

**場景列表**（已定義但未顯示）：
1. 薪資談判 (salary_negotiation)
2. 職場人際 (workplace_relationships)
3. 轉行焦慮 (career_change_anxiety)
4. 工作壓力 (work_pressure)
5. 職業發展 (career_development)
6. 離職決策 (resignation_decision)

**位置**：`feature/careeradvice/src/main/java/com/youthcareerguide/feature/careeradvice/CareerAdviceScreen.kt`

### ❌ 缺失功能 2：職涯規劃結構化輸出

**預期**：用戶填寫問卷後，應該看到：
- 5年職涯時間軸（短期/中期/長期）
- SWOT 分析（優勢/劣勢/機會/威脅）
- 具體行動步驟

**實際**：只有 AI 文字對話，沒有結構化展示

**位置**：`feature/careerplanning/src/main/java/com/youthcareerguide/feature/careerplanning/CareerPlanningScreen.kt`

---

## 🎯 實現方案

### 方案 A：快速修復（使用現有 AI 聊天系統）⭐ 推薦

#### 優點
- 無需大改架構
- 快速上線（1-2 小時）
- 利用現有 AI 能力

#### 實現步驟

##### 1. 職業建議：添加快速場景按鈕

在 `AiChatActivity` 中添加場景快捷按鈕：

```kotlin
// 在 AiChatActivity.kt 中添加
private fun showCareerScenarios() {
    val scenarios = listOf(
        "💰 薪資談判：如何與主管談判薪資",
        "🤝 職場人際：處理與同事或老闆的關係",
        "🔄 轉行焦慮：評估轉行的風險與機會",
        "😰 工作壓力：如何應對高壓的工作環境",
        "📈 職業發展：規劃未來的晉升道路",
        "🚪 離職決策：判斷是否應該離開現有崗位"
    )
    
    // 在聊天界面頂部顯示場景選擇
    binding.scenarioChipsContainer.removeAllViews()
    scenarios.forEach { scenario ->
        val chip = Chip(this).apply {
            text = scenario
            setOnClickListener {
                sendMessage("我想諮詢關於${scenario.substringBefore("：")}的問題")
            }
        }
        binding.scenarioChipsContainer.addView(chip)
    }
}
```

##### 2. 職涯規劃：優化 AI 提示詞生成結構化輸出

修改 `AIPromptProvider.kt`，讓 AI 返回結構化的職涯規劃：

```kotlin
fun getCareerPlanningPrompt(userAnswers: Map<String, String>): String {
    return """
你是一位專業的職涯規劃顧問。請根據以下信息為用戶生成一份完整的5年職涯規劃：

用戶信息：
- 收入目標：${userAnswers["income_goal"]}
- 工作生活平衡：${userAnswers["work_life_balance"]}
- 個人優勢：${userAnswers["personal_strength"]}

請按照以下格式輸出（使用 Markdown 格式）：

## 📅 5年職涯時間軸

### 短期目標（1年內）
- 目標1：[具體目標]
- 目標2：[具體目標]
- 行動步驟：[具體步驟]

### 中期目標（3-5年）
- 目標1：[具體目標]
- 目標2：[具體目標]
- 行動步驟：[具體步驟]

### 長期願景（5年以上）
- 願景：[描述]
- 預期成就：[具體成就]

## 🎯 SWOT 分析

### 優勢 (Strengths)
- [優勢1]
- [優勢2]
- [優勢3]

### 劣勢 (Weaknesses)
- [劣勢1]
- [劣勢2]

### 機會 (Opportunities)
- [機會1]
- [機會2]

### 威脅 (Threats)
- [威脅1]
- [威脅[object Object] 具體行動計劃

### 第1階段（前6個月）
- [ ] 行動1
- [ ] 行動2

### 第2階段（6-12個月）
- [ ] 行動1
- [ ] 行動2

### 第3階段（1-2年）
- [ ] 行動1
- [ ] 行動2

## 📚 所需資源
- 學習資源：[具體資源]
- 人脈資源：[具體人脈]
- 財務資源：[預算建議]

請提供詳細且可執行的建議。
""".trimIndent()
}
```

---

### 方案 B：完整實現（獨立頁面）

#### 優點
- 用戶體驗更好
- 功能更完整
- 符合原始設計

#### 缺點
- 開發時間長（1-2 天）
- 需要新增多個頁面

#### 實現步驟

##### 1. 創建職業建議場景選擇頁面

```kotlin
// 新建文件：feature/careeradvice/src/main/java/com/youthcareerguide/feature/careeradvice/CareerScenarioSelectionScreen.kt

@Composable
fun CareerScenarioSelectionScreen(
    onScenarioSelected: (String) -> Unit
) {
    val scenarios = listOf(
        CareerScenario("salary_negotiation", "[object Object] "如何與主管談判薪資"),
        CareerScenario("workplace_relationships",[object Object]際", "處理與同事或老闆的關係"),
        CareerScenario("career_change_anxiety", "🔄 轉行焦慮", "評估轉行的風險與機會"),
        CareerScenario("work_pressure", "😰 工作壓力", "如何應對高壓的工作環境"),
        CareerScenario("career_development",[object Object]", "規劃未來的晉升道路"),
        CareerScenario("resignation_decision", "🚪 離職決策", "判斷是否應該離開現有崗位")
    )
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(scenarios) { scenario ->
            ScenarioCard(
                scenario = scenario,
                onClick = { onScenarioSelected(scenario.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScenarioCard(
    scenario: CareerScenario,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = scenario.icon,
                style = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = scenario.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = scenario.description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class CareerScenario(
    val id: String,
    val icon: String,
    val title: String,
    val description: String
)
```

##### 2. 修改 AIAssistantFragment 導航邏輯

```kotlin
// 在 AIAssistantFragment.kt 中修改
private fun setupAIAssistant(view: View) {
    // 心理輔導 - 導航到場景選擇頁面
    view.findViewById<CardView>(R.id.cardCareer)?.setOnClickListener {
        // 啟動場景選擇 Activity
        val intent = Intent(requireContext(), CareerScenarioSelectionActivity::class.java)
        startActivity(intent)
    }
    
    // 職涯規劃 - 導航到問卷頁面
    view.findViewById<CardView>(R.id.cardCareerPlanning)?.setOnClickListener {
        val intent = Intent(requireContext(), CareerPlanningInterviewActivity::class.java)
        startActivity(intent)
    }
}
```

##### 3. 創建職涯規劃結果展示頁面

```kotlin
// 新建文件：feature/careerplanning/src/main/java/com/youthcareerguide/feature/careerplanning/CareerPlanResultScreen.kt

@Composable
fun CareerPlanResultScreen(
    plan: CareerPlanResponse
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 時間軸
        item {
            TimelineSection(timeline = plan.timeline)
        }
        
        // SWOT 分析
        item {
            SwotSection(swot = plan.swotAnalysis)
        }
        
        // 行動計劃
        item {
            ActionPlanSection(actions = plan.actionPlan)
        }
    }
}

@Composable
private fun TimelineSection(timeline: List<CareerPhase>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "[object Object]年職涯時間軸",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            timeline.forEach { phase ->
                TimelineItem(phase = phase)
                if (phase != timeline.last()) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TimelineItem(phase: CareerPhase) {
    Row {
        // 時間軸圓點
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        CircleShape
                    )
            )
            if (phase.phase != "長期願景") {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(60.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // 內容
        Column {
            Text(
                text = phase.phase,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = phase.title,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = phase.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SwotSection(swot: SWOTAnalysis) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text[object Object]OT 分析",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // 2x2 網格
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SwotQuadrant(
                    title = "優勢 (S)",
                    items = swot.strengths,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                SwotQuadrant(
                    title = "劣勢 (W)",
                    items = swot.weaknesses,
                    color = Color(0xFFF44336),
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SwotQuadrant(
                    title = "機會 (O)",
                    items = swot.opportunities,
                    color = Color(0xFF2196F3),
                    modifier = Modifier.weight(1f)
                )
                SwotQuadrant(
                    title = "威脅 (T)",
                    items = swot.threats,
                    color = Color(0xFFFF9800),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SwotQuadrant(
    title: String,
    items: List<String>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { item ->
                Text(
                    text = "• $item",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
```

---

## 🚀 推薦實施順序

### 第一階段：快速修復（1-2 小時）⭐

1. **職業建議**：在 AI 聊天界面添加場景快捷按鈕
   - 修改 `AiChatActivity.kt`
   - 添加場景 Chips 顯示
   - 測試 6 個場景的對話

2. **職涯規劃**：優化 AI 提示詞
   - 修改 `AIPromptProvider.kt`
   - 讓 AI 返回 Markdown 格式的結構化輸出
   - 在聊天界面中渲染 Markdown

### 第二階段：完整實現（1-2 天）

1. 創建場景選擇頁面
2. 創建職涯規劃結果展示頁面
3. 添加數據持久化
4. 完善用戶體驗

---

## 📝 立即可執行的快速修復

讓我為您創建快速修復的代碼：

### 文件 1：修改 AIAssistantFragment.kt

在 `setupAIAssistant` 方法中，為職業建議添加場景參數：

```kotlin
private fun setupAIAssistant(view: View) {
    // 心理輔導 - 添加場景選擇提示
    view.findViewById<CardView>(R.id.cardCareer)?.setOnClickListener {
        val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
            putExtra("chat_type", "career")
            putExtra("show_scenarios", true)  // 新增：顯示場景選擇
        }
        startActivity(intent)
    }
    
    // 職涯規劃 - 添加結構化輸出標記
    view.findViewById<CardView>(R.id.cardCareerPlanning)?.setOnClickListener {
        val intent = Intent(requireContext(), AiChatComposeActivity::class.java).apply {
            putExtra("chat_type", "career_planning")
            putExtra("structured_output", true)  // 新增：結構化輸出
        }
        startActivity(intent)
    }
}
```

### 文件 2：修改 AiChatViewModel.kt

添加場景快捷消息：

```kotlin
fun sendWelcomeMessage() {
    val welcomeText = when (assistantType) {
        AssistantType.CAREER -> {
            """
            您好！我是您的職業建議助手 💼
            
            請選擇您想諮詢的職場場景：
            
            💰 薪資談判
            🤝 職場人際
            🔄 轉行焦慮
            😰 工作壓力
            📈 職業發展
            🚪 離職決策
            
            或者直接告訴我您的問題！
            """.trimIndent()
        }
        AssistantType.CAREER_PLANNING -> {
            """
            您好！我是您的職涯規劃助手 🗺️
            
            我將幫您制定一份完整的5年職涯規劃，包括：
            
            📅 職涯時間軸（短期/中期/長期目標）
            🎯 SWOT 分析（優勢/劣勢/機會/威脅）
            📋 具體行動計劃
            
            請回答以下問題：
            1. 您希望5年後達到什麼樣的收入水平？
            2. 您更看重生活平衡還是事業成就？
            3. 您認為自己最大的優勢是什麼？
            """.trimIndent()
        }
        else -> AIPromptProvider.getWelcomeMessage(context, assistantType)
    }
    
    addMessage(
        ChatMessage(
            id = System.currentTimeMillis().toString(),
            text = welcomeText,
            isFromUser = false,
            timestamp = Date()
        )
    )
}
```

---

## ✅ 總結

### 當前狀態
- ❌ 職業建議：缺少場景選擇界面
- ❌ 職涯規劃：缺少結構化輸出展示

### 推薦方案
**方案 A（快速修復）**：
- 在 AI 聊天中添加場景快捷按鈕
- 優化 AI 提示詞生成結構化輸出
- 預計時間：1-2 小時

### 下一步
1. 實施快速修復
2. 測試功能
3. 收集用戶反饋
4. 決定是否需要完整實現

---

**文檔創建時間**：2025-12-21 22:45  
**優先級**：高  
**預計完成時間**：1-2 小時（快速修復）


















