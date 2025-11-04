# 百度千帆 AI API 設定說明

## 概述

本應用程式已更改為使用百度千帆 AI API，該 API 內建 Web 搜索功能，無需額外的第三方搜尋服務。

## API 金鑰設定

### 1. 在 build.gradle 中添加 API 金鑰

```gradle
android {
    buildTypes {
        debug {
            buildConfigField "String", "BAIDU_QIANFAN_API_KEY", "\"bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61\""
        }
        release {
            buildConfigField "String", "BAIDU_QIANFAN_API_KEY", "\"bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61\""
        }
    }
}
```

### 2. 在 local.properties 中添加 (可選)

```properties
BAIDU_QIANFAN_API_KEY=bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61
```

## 功能特點

### ✅ **內建 Web 搜索**
- 百度千帆 AI 內建 Web 搜索功能
- 無需額外的第三方搜尋 API
- 支援實時網路資訊獲取

### ✅ **智能分析**
- AI 會自動搜尋最新的 2025 年大學排名
- 基於 QS、THE、軟科等權威來源
- 自動解析搜尋結果並更新數據庫

### ✅ **多格式支援**
- 支援多種回應格式解析
- 自動提取排名和學費資訊
- 智能錯誤處理和重試機制

## 工作原理

1. **用戶請求** → 百度千帆 AI 接收
2. **Web 搜索** → AI 自動搜尋最新排名和學費資訊
3. **智能分析** → AI 分析搜尋結果
4. **數據更新** → 自動更新到數據庫
5. **界面顯示** → 用戶看到最新資訊

## 使用方式

```kotlin
// 使用百度千帆 AI 搜尋並生成 2025 年最新排行榜
viewModel.generate2025RankingsWithAI()

// 使用百度千帆 AI 搜尋最新學費
viewModel.updateTuitionWithAI()
```

## API 限制

- **每日免費額度**: 100 次
- **支援按量付費**: 超出免費額度後
- **搜尋來源**: 百度搜索技術
- **多模態支援**: 文本、圖像等

## 優勢

1. **簡化架構** - 無需額外的搜尋 API
2. **內建搜索** - 直接使用百度的搜索技術
3. **實時數據** - 獲取最新的網路資訊
4. **成本效益** - 每日 100 次免費額度
5. **中文優化** - 對中文搜尋結果有更好的理解

## 注意事項

1. 確保網路連線正常
2. API 金鑰設定正確
3. 注意每日使用額度
4. 搜尋結果的準確性取決於網路資訊的品質

## 與 DeepSeek 的比較

| 功能 | DeepSeek | 百度千帆 |
|------|----------|----------|
| Web 搜索 | ❌ 需要第三方 API | ✅ 內建支援 |
| 中文支援 | 一般 | ✅ 優秀 |
| 成本 | 較高 | ✅ 每日 100 次免費 |
| 設定複雜度 | 複雜 | ✅ 簡單 |
