# 🚀 快速API配置指南

## 當前狀態
您的應用已經構建成功，但需要配置百度API密鑰才能使用AI功能。

## 📋 問題診斷
根據logcat輸出，目前的問題：
1. **API密鑰未配置** - 仍在使用占位符文本
2. **TTS初始化失敗** - 狀態 -1 (設備可能不支持TTS或需要安裝語言包)

## ⚡ 快速解決方案

### 選項1：使用模擬模式（推薦用於測試）
應用已經配置了備用方案，可以在沒有真實API的情況下運行：
- AI回應將使用模擬數據
- TTS將靜默運行（不會播放聲音）
- 所有功能都可以測試，只是沒有真實的AI交互

### 選項2：配置真實API密鑰
如果您想使用真實的百度AI服務：

1. **獲取百度API密鑰**
   - 訪問 https://ai.baidu.com/
   - 註冊並創建應用
   - 獲取 App ID、API Key、Secret Key

2. **配置密鑰**
   編輯 `app/src/main/res/values/strings.xml`：
   ```xml
   <!-- API配置 -->
   <string name="baidu_app_id">您的真實App ID</string>
   <string name="baidu_api_key">您的真實API Key</string>
   <string name="baidu_secret_key">您的真實Secret Key</string>
   ```

3. **重新構建應用**
   ```bash
   .\gradlew assembleDebug
   ```

## 🔧 TTS問題解決

TTS初始化失敗（狀態-1）通常由以下原因造成：

### 常見原因及解決方案：
1. **設備沒有TTS引擎**
   - 安裝 Google TTS 或其他TTS應用
   - 在設置 → 語言和輸入 → 文字轉語音中配置

2. **缺少中文語言包**
   - 在TTS設置中下載中文語言包
   - 或者應用會自動降級到英文

3. **模擬器問題**
   - 在真實設備上測試
   - 確保模擬器已安裝Google Play服務

### 應用已實現的備用方案：
- TTS失敗時會靜默運行
- 不會阻塞應用的其他功能
- 在logcat中會看到詳細的錯誤信息

## 📱 測試步驟

1. **啟動應用**
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

2. **檢查logcat輸出**
   ```bash
   adb logcat | findstr "com.interviewapp"
   ```

3. **預期行為**
   - 應用正常啟動
   - 看到"API密鑰未配置，請查看配置指南"（正常）
   - TTS可能失敗但應用繼續運行（正常）

## ✅ 成功標誌

應用運行正常的標誌：
- 主界面正常顯示
- 可以點擊"開始面試"按鈕
- 沒有應用崩潰
- logcat中看到服務初始化消息

## 🆘 如果仍有問題

1. **清理並重新構建**
   ```bash
   .\gradlew clean
   .\gradlew assembleDebug
   ```

2. **檢查Android版本兼容性**
   - 確保目標設備API級別 >= 21

3. **查看完整錯誤日誌**
   ```bash
   adb logcat > logcat_full.txt
   ```

---

## 📋 總結

您的應用現在應該可以正常運行了！雖然沒有真實的AI功能，但所有界面和基本功能都可以測試。如果需要完整的AI功能，請按照上述步驟配置真實的API密鑰。
