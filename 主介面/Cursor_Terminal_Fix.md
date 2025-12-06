# 🔧 如何修復 Cursor 內建終端機無法執行 Debug 腳本的問題

## 🎯 目標

讓 AI 能直接在 Cursor Terminal 中看到 Logcat 的報錯訊息，實現：
```
修改代碼 → 一鍵安裝 → AI 分析報錯
```
的完美閉環！

---

## 🐍 方案一：使用 Python 腳本（強烈推薦）✨

### 為什麼選擇 Python？

1. ✅ **原生支援好** - Cursor (VS Code) 對 Python 輸出的支援非常穩定
2. ✅ **跨平台** - 不用擔心是 PowerShell 還是 CMD
3. ✅ **AI 讀得懂** - Python 的錯誤處理和輸出格式，AI 能夠完美解析
4. ✅ **即時輸出** - 使用 `sys.stdout.flush()` 確保報錯訊息第一時間顯示
5. ✅ **智能過濾** - 只顯示您的 App 相關日誌或崩潰訊息

### 使用步驟

#### 1. 檢查 Python 是否已安裝

在 Cursor 終端機中執行：
```bash
python --version
```

如果顯示版本號（如 `Python 3.x.x`），表示已安裝。

如果沒有安裝：
- **Windows**: 從 [python.org](https://www.python.org/downloads/) 下載安裝
- **記得勾選** "Add Python to PATH"

#### 2. 配置 Python 腳本

打開 `android_debug.py`，修改配置區域：

```python
# [必填] 您的 APP 包名
PACKAGE_NAME = "com.interviewapp"  # 改成您的包名

# [必填] APK 檔案路徑
APK_PATH = r"app\build\outputs\apk\debug\app-debug.apk"

# [選填] 啟動 Activity
MAIN_ACTIVITY = ".MainActivity"

# [選填] ADB 命令路徑（如果 adb 不在環境變數中）
ADB_CMD = "adb"
# 或者使用完整路徑：
# ADB_CMD = r"C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe"
```

#### 3. 執行腳本

在 Cursor 終端機中（按 `Ctrl + ~` 打開）：

```bash
python android_debug.py
```

#### 4. 查看效果

腳本會：
1. ✅ 檢查 ADB 工具和設備
2. ✅ 卸載舊版本
3. ✅ 安裝新 APK
4. ✅ 啟動應用
5. ✅ **實時顯示過濾後的 Logcat**（只顯示相關日誌）
6. ✅ 自動保存日誌到 `logs/` 目錄

### Python 腳本的優勢

#### 智能過濾

只顯示以下內容：
- 您的應用包名相關日誌
- 崩潰訊息（AndroidRuntime）
- 錯誤輸出（System.err）
- 致命錯誤（FATAL）
- 自定義關鍵字（可在腳本中配置）

#### 彩色輸出

- 🔴 **紅色** - 錯誤和異常
- 🟡 **黃色** - 警告
- 🟢 **綠色** - 重要訊息
- ⚪ **白色** - 一般訊息

#### 即時刷新

```python
sys.stdout.flush()  # 確保 AI 能立即看到輸出
```

#### 自動保存

日誌自動保存到：
```
logs/debug_20251128_143025.log
```

---

## 🪟 方案二：切換 Cursor 終端機為 CMD（用於 .bat 檔案）

如果您堅持使用 `.bat` 檔案，需要將 Cursor 的終端機從 PowerShell 切換為 CMD。

### 步驟

#### 1. 打開命令面板

按 `Ctrl + Shift + P`（Mac: `Cmd + Shift + P`）

#### 2. 選擇預設終端機

輸入並選擇：
```
Terminal: Select Default Profile
```

#### 3. 選擇 Command Prompt

在列表中選擇 **Command Prompt**

#### 4. 重新打開終端機

1. 關閉目前所有終端機視窗（點擊垃圾桶圖示）
2. 按 `Ctrl + ~` 開啟新終端機
3. 應該會看到 `C:\Users\Name>` 的提示符

#### 5. 執行 .bat 檔案

```cmd
android_debug.bat
```

### 為什麼 PowerShell 會有問題？

PowerShell 對 `.bat` 檔案的執行有以下限制：
1. 路徑解析方式不同
2. 環境變數讀取時機不同
3. 某些 CMD 命令不完全相容

---

## 🔍 方案三：解決 "ADB Command not found" 問題

### 問題原因

Cursor 的終端機沒有讀取到系統最新的環境變數。

### 解決方法

#### 方法 1：在腳本中寫死路徑（最快）

**對於 Python 腳本**：

```python
ADB_CMD = r"C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe"
```

**對於 .bat 腳本**：

```batch
set ADB_PATH=C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe
```

#### 方法 2：找到 ADB 的實際路徑

1. 打開 Windows 檔案總管
2. 導航到：
   ```
   C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\
   ```
3. 確認 `adb.exe` 存在
4. 複製完整路徑

#### 方法 3：重啟 Cursor

如果您剛安裝完 Android SDK 或剛設定好環境變數：

1. 完全關閉 Cursor（`File → Exit`）
2. 重新開啟 Cursor
3. Cursor 會重新讀取系統環境變數

#### 方法 4：手動添加到 PATH

1. 按 `Win + R`，輸入 `sysdm.cpl`
2. 點擊「進階」→「環境變數」
3. 在「系統變數」中找到 `Path`
4. 點擊「編輯」→「新增」
5. 添加：
   ```
   C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools
   ```
6. 確定 → 重啟 Cursor

---

## 📊 三種方案對比

| 特性 | Python 腳本 | CMD + .bat | PowerShell + .bat |
|------|------------|-----------|------------------|
| **穩定性** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| **AI 可讀性** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| **彩色輸出** | ✅ | ❌ | ❌ |
| **智能過濾** | ✅ | ❌ | ❌ |
| **即時刷新** | ✅ | ⚠️ | ⚠️ |
| **跨平台** | ✅ | ❌ | ⚠️ |
| **配置難度** | 簡單 | 中等 | 困難 |

---

## 🎯 推薦使用流程

### 日常開發流程（Python 版）

```bash
# 1. 修改代碼
# 2. 編譯 APK（或讓 Android Studio 自動編譯）
# 3. 在 Cursor 終端機執行：
python android_debug.py

# 4. 查看即時日誌
# 5. 如果有錯誤，直接告訴 AI："看上面的錯誤"
# 6. AI 立即分析並給出修復建議
```

### 一鍵執行（進階）

創建一個快捷腳本 `quick_debug.py`：

```python
import subprocess
import sys

print("🔨 正在編譯 APK...")
result = subprocess.run("gradlew assembleDebug", shell=True)

if result.returncode == 0:
    print("✅ 編譯成功，開始調試...")
    subprocess.run("python android_debug.py", shell=True)
else:
    print("❌ 編譯失敗")
    sys.exit(1)
```

然後只需執行：
```bash
python quick_debug.py
```

---

## 🐛 常見問題排查

### 問題 1：Python 腳本報錯 "No module named ..."

**原因**：缺少 Python 模組（不太可能，因為腳本只用標準庫）

**解決**：
```bash
python -m pip install --upgrade pip
```

### 問題 2：日誌輸出亂碼

**原因**：編碼問題

**解決**：腳本已經處理了編碼問題：
```python
encoding='utf-8',
errors='ignore'  # 忽略編碼錯誤
```

如果還有問題，可以在終端機設置：
```bash
chcp 65001  # 設置為 UTF-8
```

### 問題 3：看不到任何日誌

**原因**：過濾太嚴格

**解決**：修改 `FILTER_KEYWORDS`，添加更多關鍵字：

```python
FILTER_KEYWORDS = [
    PACKAGE_NAME,
    "AndroidRuntime",
    "System.err",
    "FATAL",
    "E/",  # 所有 Error 級別
    "W/",  # 所有 Warning 級別
    # 添加您的自定義關鍵字
]
```

或者暫時註釋掉過濾邏輯，查看所有日誌：

```python
def should_show_line(line):
    return True  # 顯示所有日誌
```

### 問題 4：應用啟動失敗

**原因**：Activity 名稱不正確

**解決**：

1. 查看 `AndroidManifest.xml`：
```xml
<activity android:name=".MainActivity">
```

2. 修改腳本中的 `MAIN_ACTIVITY`：
```python
MAIN_ACTIVITY = ".MainActivity"  # 確保與 Manifest 一致
```

3. 或者手動測試：
```bash
adb shell am start -n com.interviewapp/.MainActivity
```

### 問題 5：Ctrl+C 無法停止

**原因**：進程沒有正確處理中斷信號

**解決**：腳本已經處理了 `KeyboardInterrupt`，如果還是無法停止：

1. 關閉終端機視窗
2. 或者在新終端機執行：
```bash
adb logcat -c  # 清除日誌
```

---

## 💡 進階技巧

### 技巧 1：創建別名

在 Cursor 的 `settings.json` 中添加：

```json
{
  "terminal.integrated.shellArgs.windows": [
    "-NoExit",
    "-Command",
    "function debug { python android_debug.py }"
  ]
}
```

然後在終端機中只需輸入：
```bash
debug
```

### 技巧 2：自動重新安裝

監控文件變化，自動重新安裝：

```python
# watch_and_debug.py
import time
import os
from watchdog.observers import Observer
from watchdog.events import FileSystemEventHandler

class APKHandler(FileSystemEventHandler):
    def on_modified(self, event):
        if event.src_path.endswith('.apk'):
            print("🔄 檢測到 APK 變化，重新安裝...")
            os.system("python android_debug.py")

observer = Observer()
observer.schedule(APKHandler(), path='app/build/outputs/apk/debug', recursive=False)
observer.start()

try:
    while True:
        time.sleep(1)
except KeyboardInterrupt:
    observer.stop()
observer.join()
```

### 技巧 3：整合到 VS Code Tasks

在 `.vscode/tasks.json` 中添加：

```json
{
  "version": "2.0.0",
  "tasks": [
    {
      "label": "Android Debug",
      "type": "shell",
      "command": "python android_debug.py",
      "group": {
        "kind": "build",
        "isDefault": true
      },
      "presentation": {
        "reveal": "always",
        "panel": "new"
      }
    }
  ]
}
```

然後按 `Ctrl + Shift + B` 即可執行。

---

## ✅ 總結

### 最佳實踐

1. ✅ **使用 Python 腳本**（`android_debug.py`）
2. ✅ 在腳本中配置好 `PACKAGE_NAME` 和 `APK_PATH`
3. ✅ 在 Cursor 終端機執行 `python android_debug.py`
4. ✅ 查看彩色、過濾後的即時日誌
5. ✅ 遇到錯誤直接告訴 AI："看上面的錯誤"
6. ✅ AI 立即分析並給出修復建議

### 為什麼這樣最好？

- 🚀 **快速迭代** - 一個命令完成所有步驟
- 🤖 **AI 友好** - 輸出格式 AI 完美解析
- 🎨 **視覺清晰** - 彩色輸出，錯誤一目了然
- 📝 **自動記錄** - 日誌自動保存，方便回溯
- 🔍 **智能過濾** - 只看重要的，不被無關訊息干擾

### 完美閉環

```
修改代碼
    ↓
python android_debug.py
    ↓
即時看到 Logcat
    ↓
AI 分析報錯
    ↓
AI 給出修復建議
    ↓
修改代碼
    ↓
...循環...
```

---

## 🎉 開始使用

現在就試試看：

```bash
# 1. 打開 Cursor 終端機（Ctrl + ~）
# 2. 執行：
python android_debug.py

# 3. 享受無縫的 AI 輔助開發體驗！
```

如果遇到任何問題，請參考上面的「常見問題排查」章節。

祝您開發順利！🚀

