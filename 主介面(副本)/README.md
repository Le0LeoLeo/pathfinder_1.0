# 青少年職涯指南 Android App

一個幫助青少年探索職涯道路、準備大學入學的模組化 Android 應用程式。

## 📱 專案概述

這個應用程式專為青少年設計，提供以下主要功能：

- **面試測試**：提供各種面試題目和模擬測試
- **履歷編寫**：協助建立專業履歷和作品集
- **AI 助手**：使用 AI 技術分析興趣和提供職涯建議
- **大學資料庫**：提供完整的大學和科系資訊
- **個人設定**：管理用戶偏好和學習進度

## 🏗️ 專案架構

### 模組化設計

```
app/                          # 主應用程式模組
├── src/main/java/com/youthcareerguide/app/
│   ├── MainActivity.kt       # 主活動
│   └── Application.kt        # 應用程式類別

core/                         # 核心模組
├── common/                   # 通用工具和常數
├── data/                     # 資料層（Repository、DAO、資料庫）
├── ui/                       # UI 主題和共用元件
└── navigation/               # 導航邏輯

feature/                      # 功能模組
├── home/                     # 首頁功能
├── interview/                # 面試測試功能
├── resume/                   # 履歷編寫功能
├── ai_assistant/             # AI 助手功能
├── university/               # 大學資料功能
└── settings/                 # 設定功能
```

### 技術架構

- **UI 框架**：Jetpack Compose + 傳統 View 系統
- **架構模式**：MVVM (Model-View-ViewModel)
- **依賴注入**：Hilt (Dagger)
- **資料庫**：Room
- **網路請求**：Retrofit
- **導航**：Jetpack Navigation
- **狀態管理**：StateFlow + Compose State

## 🚀 快速開始

### 環境要求

- Android Studio Hedgehog 或更新版本
- JDK 8 或更新版本
- Android SDK API 24+ (Android 7.0)
- Kotlin 1.9.10+

### 安裝步驟

1. **克隆專案**
   ```bash
   git clone <repository-url>
   cd youth-career-guide
   ```

2. **開啟專案**
   - 使用 Android Studio 開啟專案根目錄
   - 等待 Gradle 同步完成

3. **執行應用程式**
   - 連接 Android 裝置或啟動模擬器
   - 點擊 Run 按鈕或使用 `./gradlew installDebug`

### 建置專案

```bash
# 建置 Debug 版本
./gradlew assembleDebug

# 建置 Release 版本
./gradlew assembleRelease

# 執行測試
./gradlew test

# 執行 Lint 檢查
./gradlew lint
```

## 📚 模組說明

### Core 模組

#### common
- `Result.kt`：統一結果封裝類別
- `Constants.kt`：應用程式常數定義
- `Extensions.kt`：Kotlin 擴展函數

#### data
- `model/`：資料模型定義
- `database/`：Room 資料庫和 DAO
- `repository/`：Repository 介面和實作
- `datasource/`：資料來源（API、本地資料）

#### ui
- `theme/`：Material Design 3 主題設定
- `components/`：共用 UI 元件

#### navigation
- `NavigationDestinations.kt`：路由定義
- `BottomNavItem.kt`：底部導航項目

### Feature 模組

每個功能模組都包含：
- `ui/`：UI 相關程式碼（Compose、XML）
- `viewmodel/`：ViewModel 和業務邏輯
- `repository/`：功能特定的 Repository
- `di/`：模組依賴注入設定

## 🧪 測試

### 單元測試

```bash
# 執行所有單元測試
./gradlew test

# 執行特定模組測試
./gradlew :feature:home:test
```

### UI 測試

```bash
# 執行 UI 測試
./gradlew connectedAndroidTest
```

### 測試覆蓋率

```bash
# 生成測試覆蓋率報告
./gradlew jacocoTestReport
```

## 👥 團隊分工建議

### 前端開發者
- **負責模組**：`core:ui`、`feature:home`、`feature:settings`
- **主要工作**：
  - 設計和實作 UI 元件
  - 實作 Compose 畫面
  - 優化使用者體驗
  - 實作主題和樣式

### 後端開發者
- **負責模組**：`core:data`、`feature:interview`、`feature:university`
- **主要工作**：
  - 設計資料模型
  - 實作 Repository 和資料來源
  - 整合 API 服務
  - 優化資料庫查詢

### AI/ML 工程師
- **負責模組**：`feature:ai_assistant`
- **主要工作**：
  - 實作 AI 聊天功能
  - 開發興趣分析演算法
  - 整合機器學習模型
  - 優化推薦系統

### 全端開發者
- **負責模組**：`core:navigation`、`feature:resume`
- **主要工作**：
  - 實作導航邏輯
  - 整合各模組功能
  - 實作履歷編輯器
  - 處理模組間通訊

## 🔧 開發指南

### 新增功能模組

1. **建立模組目錄**
   ```bash
   mkdir -p feature/new_feature/src/main/java/com/youthcareerguide/feature/new_feature
   ```

2. **建立 build.gradle**
   ```gradle
   plugins {
       id 'com.android.library'
       id 'org.jetbrains.kotlin.android'
       id 'kotlin-kapt'
       id 'dagger.hilt.android.plugin'
   }
   
   dependencies {
       implementation project(':core:common')
       implementation project(':core:data')
       implementation project(':core:ui')
       implementation project(':core:navigation')
       // 其他依賴...
   }
   ```

3. **更新 settings.gradle**
   ```gradle
   include ':feature:new_feature'
   ```

4. **在主應用程式中整合**
   ```gradle
   implementation project(':feature:new_feature')
   ```

### 程式碼風格

- 遵循 [Kotlin 官方程式碼風格指南](https://kotlinlang.org/docs/coding-conventions.html)
- 使用 ktlint 進行程式碼格式化
- 撰寫詳細的 KDoc 註釋
- 保持函數簡潔，單一職責

### Git 工作流程

1. **建立功能分支**
   ```bash
   git checkout -b feature/新功能名稱
   ```

2. **提交變更**
   ```bash
   git add .
   git commit -m "feat: 新增面試測試功能"
   ```

3. **推送並建立 PR**
   ```bash
   git push origin feature/新功能名稱
   ```

### 提交訊息規範

- `feat:` 新功能
- `fix:` 修復錯誤
- `docs:` 文件更新
- `style:` 程式碼格式調整
- `refactor:` 重構程式碼
- `test:` 測試相關
- `chore:` 建置或工具相關

## 📱 功能特色

### 面試測試
- 多種題型：選擇題、開放式問題、情境題
- 難度分級：初級、中級、高級
- 即時評分和詳細解析
- 學習進度追蹤

### 履歷編寫
- 多種履歷範本
- 即時預覽功能
- 匯出 PDF 格式
- 專業建議和優化提示

### AI 助手
- 智能聊天對話
- 興趣分析測試
- 個性化職涯建議
- 學習路徑規劃

### 大學資料庫
- 完整的大學和科系資訊
- 入學要求查詢
- 就業前景分析
- 搜尋和篩選功能

## 🔒 安全性

- 使用 Hilt 進行安全的依賴注入
- 敏感資料加密儲存
- 網路請求使用 HTTPS
- 遵循 Android 安全最佳實踐

## 📈 效能優化

- 使用 Room 進行本地資料快取
- 圖片載入使用 Coil 或 Glide
- 實作分頁載入減少記憶體使用
- 使用 ProGuard 進行程式碼混淆

## 🐛 問題回報

如果您發現任何問題，請：

1. 檢查 [Issues](https://github.com/your-repo/issues) 是否已有相同問題
2. 建立新的 Issue，包含：
   - 問題描述
   - 重現步驟
   - 預期行為
   - 實際行為
   - 裝置資訊和 Android 版本

## 📄 授權條款

本專案採用 MIT 授權條款。詳見 [LICENSE](LICENSE) 檔案。

## 🤝 貢獻指南

歡迎貢獻程式碼！請：

1. Fork 本專案
2. 建立功能分支
3. 提交變更
4. 建立 Pull Request

## 📞 聯絡資訊

- 專案維護者：[您的姓名]
- 電子郵件：[your-email@example.com]
- 專案網站：[https://your-website.com]

---

**注意**：本專案仍在開發中，部分功能可能尚未完成。歡迎提供建議和回饋！
