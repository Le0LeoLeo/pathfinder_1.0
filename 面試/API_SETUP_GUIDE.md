# 🔑 API配置指南

## 您已提供的API密鑰

### ✅ 百度千帆API密鑰
```
BAIDU_QIANFAN_API_KEY=bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61
```

## 🚀 快速配置步驟

### 第一步：獲取百度AI開放平台密鑰

1. **訪問百度AI開放平台**
   - 網址：https://ai.baidu.com/
   - 註冊並登錄賬戶

2. **創建應用**
   - 點擊"控制台" → "創建應用"
   - 應用名稱：智能面試助手
   - 應用類型：Android應用

3. **獲取密鑰信息**
   創建成功後，您會看到：
   ```
   App ID: 12345678
   API Key: your_api_key_here
   Secret Key: your_secret_key_here
   ```

4. **開通所需服務**
   在應用管理頁面開通：
   - ✅ 語音識別
   - ✅ 語音合成
   - ✅ 自然語言處理

### 第二步：配置App中的API密鑰

#### 方法一：修改配置文件（推薦）

編輯 `app/src/main/res/values/api_config.xml`：

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 百度千帆API配置 -->
    <string name="qianfan_api_key">bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61</string>
    
    <!-- 百度AI開放平台配置 -->
    <string name="baidu_app_id">您的App ID</string>
    <string name="baidu_api_key">您的API Key</string>
    <string name="baidu_secret_key">您的Secret Key</string>
</resources>
```

#### 方法二：通過App設置界面

1. 運行App
2. 點擊"設置"
3. 在"API設置"部分輸入：
   - App ID
   - API Key
   - Secret Key
4. 點擊"保存"

### 第三步：測試API連接

1. 在設置界面點擊"測試API連接"
2. 點擊"測試語音合成"
3. 確認所有服務正常工作

## 📋 完整的API配置清單

### 必需的API密鑰

| 服務 | 密鑰類型 | 獲取地址 | 狀態 |
|------|----------|----------|------|
| 百度千帆 | API Key | 已提供 ✅ | ✅ 已配置 |
| 語音識別 | App ID + API Key + Secret Key | https://ai.baidu.com/ | ❌ 待配置 |
| 語音合成 | App ID + API Key + Secret Key | https://ai.baidu.com/ | ❌ 待配置 |
| 情感分析 | App ID + API Key + Secret Key | https://ai.baidu.com/ | ❌ 待配置 |

### 可選的API密鑰

| 服務 | 用途 | 獲取地址 |
|------|------|----------|
| 百度地圖 | 位置服務 | https://lbsyun.baidu.com/ |
| 百度翻譯 | 多語言支持 | https://fanyi-api.baidu.com/ |

## 🔧 代碼配置示例

### 在MainActivity中配置

```kotlin
private fun setupApiKeys() {
    val appId = getString(R.string.baidu_app_id)
    val apiKey = getString(R.string.baidu_api_key)
    val secretKey = getString(R.string.baidu_secret_key)
    
    baiduAIService.setApiKeys(appId, apiKey, secretKey)
    ttsService.setApiKeys(appId, apiKey, secretKey)
}
```

### 在BaiduAIService中使用千帆API

```kotlin
private suspend fun callQianfanAPI(prompt: String, emotion: EmotionType): AIResponse {
    val qianfanApiKey = getString(R.string.qianfan_api_key)
    // 實現千帆API調用邏輯
}
```

## ⚠️ 重要注意事項

### 安全性
- ❌ 不要將API密鑰提交到Git倉庫
- ✅ 使用環境變量或配置文件
- ✅ 定期輪換API密鑰

### 配額管理
- 語音識別：每天500次免費
- 語音合成：每天500次免費
- 情感分析：每天1000次免費
- 千帆API：根據模型計費

### 網絡要求
- 確保設備有穩定的網絡連接
- 建議使用WiFi進行測試
- 注意防火牆設置

## 🧪 測試檢查清單

- [ ] 百度AI開放平台賬戶已註冊
- [ ] 應用已創建並獲取密鑰
- [ ] 所需服務已開通
- [ ] App中已配置所有API密鑰
- [ ] API連接測試通過
- [ ] 語音合成測試通過
- [ ] 語音識別測試通過
- [ ] 情緒檢測測試通過

## 🆘 常見問題

### Q: API密鑰無效
A: 檢查密鑰是否正確複製，確保沒有多餘的空格

### Q: 語音識別失敗
A: 檢查網絡連接，確保在安靜環境中測試

### Q: TTS播放失敗
A: 檢查設備音量設置，確保有音頻輸出設備

### Q: 情緒檢測不準確
A: 確保語音清晰，避免背景噪音

## 📞 技術支持

- 百度AI技術支持：https://ai.baidu.com/support
- 千帆平台支持：https://qianfan.cloud.baidu.com/support
- 開發者社區：https://ai.baidu.com/forum/

---

配置完成後，您的面試App就可以正常使用所有AI功能了！🎉
