# 🧪 百度AI API 測試指南

## 🎯 **測試目的**

在修改Android應用之前，先測試百度AI API配置是否正確，避免在Android應用中調試API問題。

## 📋 **測試文件說明**

### 1. **test_baidu_api.py** - 主要測試腳本
- 測試百度API訪問令牌獲取
- 測試TTS (文字轉語音) API
- 測試語音識別API (基礎測試)
- 自動保存配置到文件

### 2. **test_api.bat** - Windows批處理文件
- 自動檢查Python環境
- 自動安裝必要的庫
- 運行測試腳本

### 3. **api_config_template.txt** - 配置模板
- 提供配置格式示例
- 包含獲取API信息的說明

## 🚀 **快速開始**

### 方法1: 使用批處理文件 (推薦)
```bash
# 雙擊運行
test_api.bat
```

### 方法2: 手動運行
```bash
# 安裝依賴
pip install requests

# 運行測試
python test_baidu_api.py
```

## 🔑 **獲取API配置**

### 1. 訪問百度AI開放平台
- 網址: https://ai.baidu.com/
- 註冊並登錄您的賬戶

### 2. 創建應用
- 點擊"控制台" → "應用管理"
- 創建新應用或使用現有應用
- 確保啟用以下服務：
  - ✅ 語音識別
  - ✅ 語音合成 (TTS)
  - ✅ 自然語言處理

### 3. 獲取配置信息
在應用詳情頁面找到：
- **APP ID**: 應用的唯一標識符
- **API Key**: 用於API調用的密鑰
- **Secret Key**: 用於獲取訪問令牌的密鑰

## 📝 **配置方式**

### 方式1: 交互式輸入
運行測試腳本時，會提示您輸入配置信息：
```
🔑 請輸入您的百度AI API配置:
APP ID: 12345678
API Key: your_24_char_api_key_here
Secret Key: your_32_char_secret_key_here
```

### 方式2: 配置文件
創建 `api_config.txt` 文件：
```
APP_ID=12345678
API_KEY=your_24_char_api_key_here
SECRET_KEY=your_32_char_secret_key_here
```

## 🧪 **測試項目**

### 1. **訪問令牌測試** ✅
- 測試API Key和Secret Key是否正確
- 驗證能否成功獲取access_token
- 檢查令牌有效期

### 2. **TTS API測試** ✅
- 測試文字轉語音功能
- 驗證音頻數據返回
- 檢查API調用是否成功

### 3. **語音識別API測試** ℹ️
- 基礎API連接測試
- 實際語音識別需要在Android應用中測試

## 📊 **測試結果示例**

### ✅ 成功示例
```
🚀 開始百度AI API配置測試
==================================================

✅ 從 api_config.txt 加載配置成功

📋 當前配置:
   APP ID: 12345678
   API Key: your_24_char...
   Secret Key: your_32_char...

🔐 測試獲取百度API訪問令牌...
📤 發送請求到: https://aip.baidubce.com/oauth/2.0/token
📥 響應狀態碼: 200
✅ 成功獲取訪問令牌: 24.abc123def456...
✅ 令牌有效期: 2592000 秒

🔊 測試TTS (文字轉語音) API...
📤 發送TTS請求...
📥 TTS響應狀態碼: 200
✅ TTS API 調用成功，返回音頻數據
✅ 音頻大小: 12345 字節

🎤 測試語音識別API...
ℹ️  語音識別API需要真實的音頻文件進行測試
ℹ️  建議在Android應用中測試此功能

🎉 所有API測試通過！
✅ 您的百度AI API配置正確
✅ 可以繼續修改Android應用
```

### ❌ 失敗示例
```
❌ 從 api_config.txt 加載配置失敗: 配置文件不存在
🔑 請輸入您的百度AI API配置:
APP ID: 
❌ 配置信息不完整
```

## 🔧 **故障排除**

### 1. **Python環境問題**
```
❌ Python未安裝或未添加到PATH
```
**解決方案:**
- 下載並安裝Python: https://www.python.org/downloads/
- 確保勾選"Add Python to PATH"

### 2. **requests庫問題**
```
❌ 安裝requests庫失敗
```
**解決方案:**
```bash
pip install requests
# 或使用
python -m pip install requests
```

### 3. **API配置問題**
```
❌ HTTP錯誤: 400
❌ 錯誤詳情: {"error":"invalid_client"}
```
**解決方案:**
- 檢查API Key和Secret Key是否正確
- 確認應用已啟用相關服務
- 檢查密鑰是否過期

### 4. **網絡連接問題**
```
❌ 網絡連接錯誤
```
**解決方案:**
- 檢查網絡連接
- 確認防火牆設置
- 嘗試使用VPN

## 📱 **測試成功後的下一步**

### 1. **更新Android應用配置**
將測試成功的配置複製到 `app/src/main/res/values/strings.xml`:
```xml
<string name="baidu_app_id">12345678</string>
<string name="baidu_api_key">your_24_char_api_key_here</string>
<string name="baidu_secret_key">your_32_char_secret_key_here</string>
```

### 2. **重新編譯Android應用**
```bash
./gradlew assembleDebug
```

### 3. **測試Android應用功能**
- 啟動應用
- 測試語音識別
- 測試TTS播放
- 測試AI回應生成

## 🎯 **測試檢查清單**

### 準備工作 ✅
- [ ] Python環境已安裝
- [ ] requests庫已安裝
- [ ] 百度AI賬戶已註冊
- [ ] 應用已創建並啟用服務

### API配置 ✅
- [ ] APP ID已獲取
- [ ] API Key已獲取
- [ ] Secret Key已獲取
- [ ] 配置信息已驗證

### 測試執行 ✅
- [ ] 訪問令牌測試通過
- [ ] TTS API測試通過
- [ ] 語音識別API基礎測試通過
- [ ] 所有測試無錯誤

### 後續步驟 ✅
- [ ] 配置已複製到Android應用
- [ ] Android應用已重新編譯
- [ ] Android應用功能測試通過

## 📞 **獲取幫助**

如果遇到問題：
1. 檢查百度AI開放平台文檔: https://ai.baidu.com/docs
2. 查看API測試日誌輸出
3. 確認網絡連接和防火牆設置
4. 驗證API配額和權限

---

**🎉 測試成功後，您就可以放心地修改Android應用了！**
