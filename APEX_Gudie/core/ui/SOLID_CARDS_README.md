# 實心卡片組件庫

這個組件庫提供了與您界面截圖完全匹配的實心卡片設計，替換了原來的半透明玻璃效果。

## 設計特點

- **實心不透明**：使用深灰色 (`#2C2C2C`) 實心背景
- **白色文字**：卡片內使用白色文字 (`#FFFFFF`) 確保對比度
- **圓角設計**：所有卡片都有圓角，提供現代感
- **陰影效果**：適當的陰影提升層次感
- **邊框細節**：細微的邊框增強視覺定義

## 組件列表

### 1. SolidCard
基礎實心卡片組件
```kotlin
SolidCard(
    onClick = { /* 處理點擊 */ },
    cornerRadius = 20.dp
) {
    // 內容
}
```

### 2. SolidButton
實心按鈕組件
```kotlin
SolidButton(
    text = "按鈕文字",
    onClick = { /* 處理點擊 */ },
    icon = Icons.Filled.Add
)
```

### 3. SolidTitleCard
標題卡片組件
```kotlin
SolidTitleCard(
    title = "標題",
    subtitle = "副標題",
    icon = Icons.Filled.Star
)
```

### 4. SolidFeatureCard
功能卡片組件
```kotlin
SolidFeatureCard(
    title = "功能名稱",
    description = "功能描述",
    icon = Icons.Filled.Settings,
    onClick = { /* 處理點擊 */ }
)
```

### 5. SolidQuickActionCard
快速操作卡片組件（用於2x2網格）
```kotlin
SolidQuickActionCard(
    title = "操作名稱",
    icon = Icons.Filled.Upload,
    onClick = { /* 處理點擊 */ }
)
```

### 6. SolidNavigationBar
實心導航欄組件
```kotlin
SolidNavigationBar {
    // 導航內容
}
```

## 顏色系統

### 實心卡片顏色
- `SolidCardDark` - 深灰色卡片背景 (`#2C2C2C`)
- `SolidCardDarkHover` - 懸停狀態 (`#3A3A3A`)
- `SolidCardLight` - 淺灰色背景 (`#F5F5F5`)
- `SolidCardBorder` - 邊框顏色 (`#404040`)
- `SolidCardText` - 白色文字 (`#FFFFFF`)
- `SolidCardTextSecondary` - 次要文字 (`#B0B0B0`)
- `SolidCardIcon` - 圖標顏色 (`#FFFFFF`)

## 使用示例

### 履歷建構器主頁面
```kotlin
@Composable
fun ResumeBuilderScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd)
                )
            )
            .padding(16.dp)
    ) {
        // 標題
        Text(
            text = "履歷建構器",
            style = MaterialTheme.typography.headlineMedium,
            color = OnBackground
        )
        
        // 歡迎卡片
        SolidTitleCard(
            title = "歡迎來到履歷建構器",
            subtitle = "使用 AI 智能技術自動提取文件內容,快速生成專業履歷",
            icon = Icons.Filled.AutoAwesome
        )
        
        // 快速操作網格
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(getQuickActions()) { action ->
                SolidQuickActionCard(
                    title = action.title,
                    icon = action.icon,
                    onClick = { /* 處理點擊 */ }
                )
            }
        }
    }
}
```

### 底部導航欄
```kotlin
@Composable
fun BottomNavigation() {
    SolidNavigationBar {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavigationItem(
                label = "首頁",
                icon = Icons.Filled.Home,
                isSelected = false,
                onClick = { /* 處理點擊 */ }
            )
            // ... 其他導航項目
        }
    }
}
```

## 與原玻璃效果的區別

| 特性 | 玻璃效果 | 實心卡片 |
|------|----------|----------|
| 背景 | 半透明漸層 | 實心深灰色 |
| 文字 | 深色文字 | 白色文字 |
| 透明度 | 有透明度 | 完全不透明 |
| 視覺效果 | 模糊背景 | 清晰對比 |
| 適用場景 | 現代玻璃擬態 | 實用性界面 |

## 注意事項

1. **文字對比度**：確保在深色背景上使用白色文字
2. **圖標顏色**：使用白色圖標以確保可見性
3. **陰影效果**：適當的陰影可以增強層次感
4. **圓角一致性**：保持所有卡片的圓角半徑一致
5. **間距統一**：使用統一的內邊距和外邊距

這個實心卡片組件庫完全匹配您提供的界面截圖設計，提供了實用且美觀的用戶界面組件。
