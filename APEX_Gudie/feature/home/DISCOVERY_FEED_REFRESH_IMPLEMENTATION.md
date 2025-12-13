# 發現流每日刷新和本地保存實現

## 📋 概述

實現了發現流的每日自動刷新機制，並將內容保存到本地 Room 數據庫，確保用戶每天都能看到新鮮的內容，同時支持離線訪問。

## ✅ 已實現功能

### 1. 本地數據存儲（Room Database）

**文件**:
- `feature/home/src/main/java/com/youthcareerguide/feature/home/data/database/DiscoveryFeedDatabase.kt`
- `feature/home/src/main/java/com/youthcareerguide/feature/home/data/model/InspirationCardEntity.kt`
- `feature/home/src/main/java/com/youthcareerguide/feature/home/data/dao/DiscoveryFeedDao.kt`

**功能**:
- ✅ 使用 Room 數據庫持久化存儲發現流內容
- ✅ 按日期鍵（yyyy-MM-dd）組織內容，支持每日刷新
- ✅ 自動清理過期內容（保留最近7天）
- ✅ 支持查詢指定日期的內容或最新內容

### 2. 每日自動刷新（WorkManager）

**文件**:
- `feature/home/src/main/java/com/youthcareerguide/feature/home/worker/DiscoveryFeedRefreshWorker.kt`

**功能**:
- ✅ 每天早上 6:00 自動刷新發現流內容
- ✅ 調用 AI API 生成新內容
- ✅ 自動保存到本地數據庫
- ✅ 清理過期內容（保留最近7天）
- ✅ 支持網絡連接檢查（需要網絡調用 AI API）

### 3. ViewModel 集成

**文件**:
- `feature/home/src/main/java/com/youthcareerguide/feature/home/HomeViewModel.kt`

**更新內容**:
- ✅ 優先從本地數據庫加載今天的內容
- ✅ 如果沒有今天的內容，加載最新的內容
- ✅ 如果本地也沒有，則使用 AI 生成新內容並保存
- ✅ 新增 `refreshDiscoveryFeed()` 方法支持手動刷新

### 4. 應用啟動時排程

**文件**:
- `app/src/main/java/com/youthcareerguide/app/Application.kt`

**更新內容**:
- ✅ 在應用啟動時自動排程每日刷新任務

## 🔄 工作流程

```
應用啟動
    ↓
排程 WorkManager（每天早上 6:00）
    ↓
用戶打開探索模式
    ↓
HomeViewModel.loadDiscoveryFeed()
    ├─ 檢查本地數據庫（今天的內容）
    │   ├─ 有 → 直接顯示 ✅
    │   └─ 無 → 繼續
    ├─ 檢查本地數據庫（最新內容）
    │   ├─ 有 → 顯示最新內容 ✅
    │   └─ 無 → 繼續
    └─ 調用 AI 生成新內容
        ├─ 保存到本地數據庫
        └─ 顯示新內容 ✅

每天早上 6:00
    ↓
WorkManager 觸發
    ↓
DiscoveryFeedRefreshWorker.doWork()
    ├─ 調用 AI 生成新內容
    ├─ 保存到本地數據庫（今天的日期鍵）
    └─ 清理過期內容（7天前）
```

## 📊 數據結構

### InspirationCardEntity

```kotlin
data class InspirationCardEntity(
    val id: Long,                    // 主鍵
    val type: String,                // 類型（CAREER_FACT, SUCCESS_STORY 等）
    val title: String,               // 標題
    val content: String,             // 內容
    val actionText: String,          // 操作按鈕文字
    val imageUrl: String? = null,    // 圖片 URL（可選）
    val createdAt: Long,            // 創建時間戳
    val dateKey: String              // 日期鍵（yyyy-MM-dd）
)
```

## 🎯 使用方式

### 自動刷新

應用啟動後，WorkManager 會自動排程每日刷新任務，無需手動操作。

### 手動刷新

在 ViewModel 中調用：

```kotlin
homeViewModel.refreshDiscoveryFeed()
```

## 📝 注意事項

1. **網絡要求**: WorkManager 需要網絡連接才能調用 AI API 生成內容
2. **存儲空間**: 自動保留最近7天的內容，過期內容會自動清理
3. **日期鍵格式**: 使用 `yyyy-MM-dd` 格式（例如：`2024-01-15`）
4. **數據庫版本**: 當前版本為 1，未來如需修改表結構，需要增加版本號並提供 Migration

## 🔍 調試

### 查看日誌

使用以下關鍵字過濾日誌：
- `DiscoveryFeedRefreshWorker` - WorkManager 相關日誌
- `HomeViewModel` - ViewModel 相關日誌
- `發現流` - 所有發現流相關日誌

### 檢查數據庫

可以使用 Android Studio 的 Database Inspector 查看 `discovery_feed_database` 數據庫中的內容。

## 🚀 未來改進

1. **通知功能**: 可以在刷新完成後發送通知提醒用戶
2. **自定義刷新時間**: 允許用戶自定義每日刷新時間
3. **離線模式**: 改進離線情況下的處理邏輯
4. **數據同步**: 如果需要跨設備同步，可以考慮使用 Firebase










