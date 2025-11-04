 # 百度AI API 完整配置指南

## 📋 API服務概覽

根據您提供的文檔，我們需要配置以下百度AI服務：

### 🎯 核心服務
1. **短語音識別API** - 將60秒以內語音轉為文字
2. **短文本在線合成API** - 將文字轉為語音
3. **文本生成API** - 文心一言對話功能

### 🔑 認證方式
- **API Key認證** (推薦) - 使用Bearer Token格式
- **Access Token認證** - 傳統方式

## 🚀 快速配置步驟

### 1. 獲取百度AI開放平台密鑰

1. **訪問百度AI開放平台**: https://ai.baidu.com/
2. **註冊並登錄**您的賬戶
3. **創建新應用**:
   - 應用名稱: 智能面試助手
   - 應用類型: Android應用
   - 應用描述: 基於AI的面試練習應用
4. **獲取認證信息**:
   - **APP ID**: 8位數字 (例如: 12345678)
   - **API Key**: 24位字符串
   - **Secret Key**: 32位字符串
5. **開通所需服務**:
   - ✅ 短語音識別標準版
   - ✅ 短文本在線合成
   - ✅ 文心一言 (文本生成)

### 2. 配置API密鑰

編輯 `app/src/main/res/values/strings.xml` 文件，將以下占位符替換為您的真實API密鑰：

```xml
<!-- 百度AI開放平台配置 -->
<string name="baidu_app_id">您的百度APP ID</string>
<string name="baidu_api_key">您的百度API Key</string>
<string name="baidu_secret_key">您的百度Secret Key</string>

<!-- API端點配置 -->
<string name="baidu_speech_recognition_url">http://vop.baidu.com/server_api</string>
<string name="baidu_text_to_speech_url">http://tsn.baidu.com/text2audio</string>
<string name="baidu_chat_completion_url">https://qianfan.baidubce.com/v2/chat/completions</string>
```

### 3. API端點詳情

#### 🎤 短語音識別API
- **端點**: `http://vop.baidu.com/server_api`
- **支持格式**: PCM, WAV, AMR, M4A
- **採樣率**: 16000Hz (推薦), 8000Hz
- **最大時長**: 60秒
- **認證**: Bearer Token 或 Access Token

#### 🔊 短文本在線合成API
- **端點**: `http://tsn.baidu.com/text2audio`
- **支持格式**: MP3, PCM, WAV
- **最大文本**: 1024 GBK字節
- **推薦長度**: 120 GBK字節 (約60個漢字)
- **認證**: Access Token

#### 🤖 文本生成API (文心一言)
- **端點**: `https://qianfan.baidubce.com/v2/chat/completions`
- **支持模型**: ERNIE-Bot, DeepSeek等
- **認證**: Bearer Token (API Key)
- **格式**: OpenAI兼容格式

### 4. 驗證配置

確保：
- ✅ API密鑰沒有多餘的空格或字符
- ✅ 所有三個值都已正確填入
- ✅ 密鑰對應的應用已啟用相關服務
- ✅ 網絡連接正常，可以訪問百度API服務器

### 5. 重新構建應用

```bash
.\gradlew assembleDebug
```

### 6. 測試功能

運行應用程序並檢查logcat輸出，應該看到：
- ✅ `成功獲取訪問令牌: [token]`
- ✅ `語音識別成功: [識別結果]`
- ✅ `語音合成成功`
- ❌ 而不是 `invalid_client` 錯誤

## 常見問題

### Q: 如何確認API密鑰是否有效？
A: 您可以在百度AI開放平台的在線測試工具中測試您的API密鑰。

### Q: 為什麼會出現 `invalid_client` 錯誤？
A: 這通常表示API密鑰、Secret密鑰或APP ID不匹配，或者密鑰已過期。

### Q: 如何檢查API密鑰格式？
A: 百度API密鑰通常是24位字符串，Secret密鑰通常是32位字符串。

## 注意事項

- 請勿將真實的API密鑰提交到版本控制系統
- 定期檢查API密鑰是否過期
- 確保應用已啟用所需的AI服務