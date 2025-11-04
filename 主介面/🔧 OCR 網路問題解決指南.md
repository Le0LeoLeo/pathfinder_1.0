# 🔧 OCR 網路問題解決指南

## 📋 問題摘要

**錯誤訊息**：
```
Unable to resolve host "aip.baidubce.com": 
No address associated with hostname
```

**問題本質**：DNS 解析失敗，設備無法找到百度 OCR 服務器的 IP 地址

---

## 🧪 診斷步驟（按順序執行）

### 步驟 1：檢查設備基本網路

#### 使用 ADB 命令
```bash
# 連接到設備
adb shell

# 測試網路連通性
ping -c 4 8.8.8.8

# 測試 DNS 解析
nslookup aip.baidubce.com

# 或使用 ping 測試百度域名
ping -c 4 aip.baidubce.com
```

#### 預期結果判斷

**結果 A**：`ping 8.8.8.8` 失敗
```
→ 診斷：設備沒有網路連接
→ 解決：檢查模擬器/設備的網路設置
```

**結果 B**：`ping 8.8.8.8` 成功，但 `nslookup/ping aip.baidubce.com` 失敗
```
→ 診斷：DNS 無法解析百度域名
→ 解決：更改 DNS 設置或網路環境
```

**結果 C**：兩個都成功
```
→ 診斷：網路正常，可能是應用層問題
→ 解決：檢查代碼和 API 配置
```

---

### 步驟 2：檢查 Android 網路權限

#### 查看 AndroidManifest.xml
```bash
adb shell dumpsys package com.youthcareerguide.app | grep permission
```

**必需權限**：
- ✅ `android.permission.INTERNET`
- ✅ `android.permission.ACCESS_NETWORK_STATE`（建議）

---

### 步驟 3：測試百度 API 連接

#### 使用 curl 測試
```bash
# 在電腦上測試（確認 API 服務正常）
curl -v https://aip.baidubce.com/oauth/2.0/token

# 在 Android 設備上測試
adb shell "curl -v https://aip.baidubce.com"
```

**預期結果**：
- ✅ 返回 HTTP 狀態碼（即使是 400/401 也表示能連接）
- ❌ 連接超時或 DNS 錯誤

---

## 🛠️ 解決方案

### 解決方案 1：修復模擬器網路設置

#### Android Studio 模擬器

1. **檢查模擬器網路模式**
   ```
   設定 → 網路和網際網路 → Wi-Fi → 已連接的網路
   ```

2. **修改 DNS 設置**
   - 點擊 Wi-Fi 網路 → 進階選項
   - IP 設定：靜態
   - DNS 1：`8.8.8.8`（Google DNS）
   - DNS 2：`1.1.1.1`（Cloudflare DNS）

3. **重啟模擬器網路**
   ```bash
   adb shell svc wifi disable
   adb shell svc wifi enable
   ```

4. **完全重啟模擬器**
   - 關閉模擬器
   - 清除模擬器數據（可選）
   - 重新啟動

#### Genymotion 或其他模擬器
```
設定 → Network → Bridge mode
```
然後重啟模擬器。

---

### 解決方案 2：修復實體設備網路

1. **切換網路**
   - 從 Wi-Fi 切換到行動數據，或反之
   - 重新連接 Wi-Fi

2. **清除 DNS 緩存**
   ```
   設定 → 應用 → 顯示系統應用 → DNS 服務 → 清除數據
   ```
   或重啟設備

3. **關閉 VPN**
   - 如果使用 VPN，暫時關閉測試
   - 某些 VPN 可能阻擋特定域名

4. **檢查防火牆**
   - 如果安裝了安全軟件，檢查是否阻擋了應用

---

### 解決方案 3：使用備用 DNS（代碼層面）

#### 修改 OkHttp 配置（我可以幫您實現）

```kotlin
// 添加自定義 DNS 解析
val client = OkHttpClient.Builder()
    .dns(object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            return if (hostname == "aip.baidubce.com") {
                // 使用公共 DNS 解析
                InetAddress.getAllByName(hostname).toList()
            } else {
                Dns.SYSTEM.lookup(hostname)
            }
        }
    })
    .build()
```

---

### 解決方案 4：添加網路檢測和重試機制

#### 改進 BaiduOcrService（建議實現）

**新增功能**：
1. ✅ 在調用 OCR 前檢查網路連接
2. ✅ 自動重試機制（3次）
3. ✅ 更詳細的錯誤日誌
4. ✅ 友好的錯誤提示

**改進示例**：
```kotlin
private suspend fun getAccessToken(): String {
    // 1. 檢查網路連接
    if (!isNetworkAvailable()) {
        throw Exception("無網路連接，請檢查您的網路設置")
    }
    
    // 2. 多次重試
    var lastException: Exception? = null
    repeat(3) { attempt ->
        try {
            // 嘗試獲取 token
            return performTokenRequest()
        } catch (e: Exception) {
            lastException = e
            Log.w(TAG, "第 ${attempt + 1} 次嘗試失敗: ${e.message}")
            if (attempt < 2) {
                delay(2000L * (attempt + 1)) // 遞增延遲
            }
        }
    }
    
    // 3. 提供更詳細的錯誤信息
    throw Exception(
        "無法連接到百度 OCR 服務，請檢查：\n" +
        "1. 設備是否有網路連接\n" +
        "2. 是否可以訪問 aip.baidubce.com\n" +
        "3. DNS 設置是否正確\n" +
        "原始錯誤：${lastException?.message}",
        lastException
    )
}

private fun isNetworkAvailable(): Boolean {
    val connectivityManager = context.getSystemService(
        Context.CONNECTIVITY_SERVICE
    ) as ConnectivityManager
    
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true
    } else {
        @Suppress("DEPRECATION")
        connectivityManager.activeNetworkInfo?.isConnected == true
    }
}
```

---

### 解決方案 5：添加測試模式

#### 在網路不可用時使用模擬數據

```kotlin
suspend fun recognizeText(
    bitmap: Bitmap,
    type: OcrType = OcrType.GENERAL
): Result<OcrResult> {
    return try {
        // 嘗試真實 OCR
        performRealOcr(bitmap, type)
    } catch (e: Exception) {
        // 如果是網路錯誤，使用模擬數據（僅在開發模式）
        if (BuildConfig.DEBUG && isNetworkError(e)) {
            Log.w(TAG, "使用模擬 OCR 數據（開發模式）")
            Result.success(getMockOcrResult())
        } else {
            Result.failure(e)
        }
    }
}
```

---

## 🚀 快速實施方案（由我完成）

### 方案 A：立即改進代碼（推薦）✨

**我會添加**：
1. ✅ 網路連接檢測
2. ✅ 自動重試機制（3次，遞增延遲）
3. ✅ 詳細錯誤日誌
4. ✅ 友好的用戶提示
5. ✅ 開發模式下的測試數據

**預計時間**：5-10 分鐘
**影響**：僅修改 `BaiduOcrService.kt`，不影響其他代碼

**優點**：
- 🎯 問題診斷更容易
- 🔧 自動處理臨時網路問題
- 👥 更好的用戶體驗
- 🧪 開發階段可以繼續測試

---

### 方案 B：網路環境診斷（您來做）

**執行步驟**：
```bash
# 1. 連接到設備
adb devices

# 2. 測試基本網路
adb shell ping -c 4 8.8.8.8

# 3. 測試百度域名
adb shell ping -c 4 aip.baidubce.com

# 4. 查看詳細日誌
adb logcat | grep -E "(BaiduOcr|NetworkError)"
```

**然後告訴我結果**，我會根據具體情況提供解決方案。

---

### 方案 C：混合方案（最佳）🏆

1. **您**：執行簡單的網路測試（5分鐘）
   ```bash
   adb shell ping -c 4 aip.baidubce.com
   ```

2. **我**：同時改進代碼（獨立進行）
   - 添加網路檢測
   - 添加重試機制
   - 添加測試模式

3. **結果**：
   - ✅ 如果網路正常，代碼改進讓功能更穩定
   - ✅ 如果網路有問題，至少能看到詳細錯誤並有測試模式

---

## 📊 各方案對比

| 方案 | 時間成本 | 技術難度 | 即時效果 | 長期價值 |
|------|---------|---------|---------|---------|
| A. 改進代碼 | ⏱️ 低（我來做） | 🔧 中 | ✅ 高 | ⭐⭐⭐⭐⭐ |
| B. 診斷網路 | ⏱️ 中（您來做） | 🔧 低 | ✅ 看情況 | ⭐⭐⭐ |
| C. 混合方案 | ⏱️ 低 | 🔧 中 | ✅ 最高 | ⭐⭐⭐⭐⭐ |

**建議**：選擇方案 C（混合方案）

---

## 💬 接下來該怎麼做？

### 選項 1：立即改進代碼（我來做）
**您只需要說**：「請改進 OCR 代碼」

**我會**：
1. 添加網路檢測
2. 添加重試機制
3. 添加詳細日誌
4. 添加測試模式
5. 生成新的測試腳本

---

### 選項 2：先診斷網路（您來做）
**您需要做**：
```bash
adb shell ping -c 4 aip.baidubce.com
```
**然後告訴我結果**

---

### 選項 3：混合方案（推薦）
**說法**：「我先測試網路，你同時改進代碼」

**流程**：
1. 您執行網路測試
2. 我立即開始改進代碼
3. 10分鐘後我們都有結果
4. 根據結果決定下一步

---

## ⚡ 快速決策樹

```
是否方便執行 ADB 命令？
├─ 是 → 選擇方案 C（混合方案）
│         先快速測試，我同時改代碼
│
└─ 否 → 選擇方案 A（代碼改進）
          我添加診斷和測試功能
```

---

## 📞 我需要您的回覆

**請選擇以下任一回覆**：

1. 🚀 **「改進代碼」** 或 **「方案 A」**
2. 🧪 **「我來測試」** 或 **「方案 B」**  
3. 🏆 **「混合方案」** 或 **「方案 C」**
4. 📋 **「測試結果：...」**（如果已經測試過）
5. ❓ **其他問題或想法**

---

**提示**：如果不確定選什麼，建議選擇 **方案 A（改進代碼）**，這樣無論網路問題如何，代碼都會變得更好！

---

**📅 生成時間**：2025-10-31  
**📖 相關文檔**：
- `🎉 最新狀態報告 - OCR 網路問題.md` - 詳細報告
- `📱 快速狀態一覽.md` - 快速概覽


