# 智能面試助手 (Interview App)

一個基於百度AI技術的Android面試練習應用，集成了語音識別、情緒檢測、文字轉語音和3D Avatar功能。

## 功能特色

### 🎯 核心功能
- **AI面試官對話**: 基於百度千帆AI的智能面試官，提供個性化面試問題
- **實時語音識別**: 支持中文語音輸入，自動轉換為文字
- **情緒檢測**: 實時分析用戶語音情緒，調整面試策略
- **語音合成**: 百度TTS技術，自然流暢的語音輸出
- **3D Avatar**: 虛擬面試官頭像，增強沉浸式體驗

### 🎨 用戶體驗
- **現代化UI**: Material Design設計風格
- **實時反饋**: 情緒狀態實時顯示
- **個性化設置**: 可自定義語音參數和API配置
- **面試記錄**: 保存面試歷史，便於回顧分析

## 技術架構

### 核心技術棧
- **開發語言**: Kotlin
- **UI框架**: Android ViewBinding + Material Design
- **AI服務**: 百度千帆AI (Qianfan)
- **語音技術**: 百度語音識別 + TTS
- **3D渲染**: OpenGL ES + Sceneform
- **網絡請求**: Retrofit + OkHttp

### 項目結構
```
app/
├── src/main/java/com/interviewapp/
│   ├── data/                    # 數據模型
│   │   ├── EmotionType.kt
│   │   └── InterviewSession.kt
│   ├── service/                 # 核心服務
│   │   ├── BaiduAIService.kt    # 百度AI服務
│   │   ├── TTSService.kt        # 語音合成服務
│   │   ├── EmotionDetectionService.kt  # 情緒檢測服務
│   │   └── AvatarService.kt     # 3D Avatar服務
│   ├── utils/                   # 工具類
│   │   └── PermissionHelper.kt  # 權限管理
│   ├── MainActivity.kt          # 主界面
│   ├── InterviewActivity.kt     # 面試界面
│   └── SettingsActivity.kt      # 設置界面
└── src/main/res/                # 資源文件
    ├── layout/                  # 佈局文件
    ├── drawable/                # 圖標資源
    ├── values/                  # 字符串、顏色、主題
    └── mipmap/                  # 應用圖標
```

## 安裝和配置

### 環境要求
- Android Studio Arctic Fox 或更高版本
- Android SDK API Level 24+ (Android 7.0)
- 百度AI Cloud賬戶

### 安裝步驟

1. **克隆項目**
   ```bash
   git clone <repository-url>
   cd interview-app
   ```

2. **配置百度AI服務**
   - 註冊百度AI Cloud賬戶: https://cloud.baidu.com/
   - 創建應用獲取API密鑰
   - 在設置界面配置API信息

3. **編譯運行**
   ```bash
   ./gradlew assembleDebug
   ```

### API配置

在設置界面中配置以下信息：
- **App ID**: 百度AI應用ID
- **API Key**: 百度AI API密鑰
- **Secret Key**: 百度AI Secret密鑰

## 使用指南

### 開始面試
1. 打開應用，點擊"開始面試"
2. 允許錄音權限
3. 點擊"開始說話"按鈕開始回答問題
4. AI面試官會根據你的回答和情緒狀態調整問題

### 設置選項
- **語音設置**: 調整語音速度、音調和性別
- **API設置**: 配置百度AI服務密鑰
- **測試功能**: 測試API連接和語音合成

### 情緒檢測
應用會實時檢測你的語音情緒：
- **自信**: 流暢、穩定的語音
- **緊張**: 高音調、停頓較多
- **興奮**: 語速較快、音調較高
- **平靜**: 標準語音狀態

## 技術實現詳情

### 百度AI集成
```kotlin
// 語音識別
val result = baiduAIService.speechToText(audioData)

// 情緒檢測
val emotion = baiduAIService.detectEmotion(text)

// AI對話生成
val response = baiduAIService.generateInterviewResponse(
    userInput, emotion, sessionHistory
)
```

### 語音合成
```kotlin
// 根據情緒調整語音參數
ttsService.setTTSSettings(rate, pitch, volume, gender)
ttsService.speakWithAndroidTTS(text, emotion)
```

### 情緒檢測算法
- **音頻特徵提取**: 音調、能量、過零率、頻譜特徵
- **機器學習分類**: 基於特徵向量進行情緒分類
- **實時處理**: 持續監聽和分析用戶語音

### 3D Avatar同步
- **唇形同步**: 根據TTS音頻實時調整唇形
- **表情動畫**: 根據情緒狀態播放相應動畫
- **手勢控制**: 支持點頭、搖頭等手勢

## 性能優化

### 音頻處理優化
- 使用多線程處理音頻數據
- 實現音頻緩衝區管理
- 優化FFT算法性能

### 3D渲染優化
- LOD (Level of Detail) 技術
- 紋理壓縮和內存管理
- 60FPS流暢動畫

### 網絡請求優化
- 請求緩存機制
- 超時和重試策略
- 異步處理避免阻塞UI

## 故障排除

### 常見問題

**Q: 語音識別不準確**
A: 檢查網絡連接，確保在安靜環境中使用，檢查麥克風權限

**Q: TTS播放失敗**
A: 檢查API密鑰配置，確保網絡連接正常

**Q: 情緒檢測不準確**
A: 確保語音清晰，避免背景噪音，檢查錄音權限

**Q: 3D Avatar不顯示**
A: 檢查OpenGL支持，確保設備性能足夠

### 調試模式
在開發者選項中啟用：
- 音頻調試日誌
- 網絡請求日誌
- 3D渲染調試信息

## 開發計劃

### 短期目標
- [ ] 完善3D Avatar動畫系統
- [ ] 添加更多面試題庫
- [ ] 實現面試記錄分析功能
- [ ] 優化情緒檢測準確率

### 長期目標
- [ ] 支持多語言面試
- [ ] 添加視頻面試功能
- [ ] 集成更多AI服務提供商
- [ ] 開發Web版本

## 貢獻指南

歡迎貢獻代碼！請遵循以下步驟：

1. Fork 項目
2. 創建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 開啟 Pull Request

## 許可證

本項目採用 MIT 許可證 - 查看 [LICENSE](LICENSE) 文件了解詳情

## 聯繫方式

- 項目維護者: [Your Name]
- 郵箱: [your.email@example.com]
- 項目鏈接: [https://github.com/yourusername/interview-app]

## 致謝

- 百度AI Cloud 提供的AI服務
- Android 開發社區的開源庫
- Material Design 設計指南
- 所有貢獻者和測試用戶

---

**注意**: 本應用僅用於面試練習，不應替代真實的面試準備。請確保在實際面試前進行充分準備。
