# 🚀 Android 調試工具完整指南

## 📦 工具包內容

本工具包提供了多種 Android 調試方案，適用於不同場景：

### Python 版本（推薦）✨

- **android_debug.py** - Python 版調試工具
  - ✅ 最穩定、最 AI 友好
  - ✅ 彩色輸出、智能過濾
  - ✅ 即時刷新、自動保存日誌
  - ✅ 跨平台支援

### Batch 版本（Windows）

- **android_debug.bat** - 標準版調試腳本
- **android_debug_advanced.bat** - 進階版調試腳本
- **test_debug.bat** - 快速測試腳本
- **debug_recording.bat** - 錄音功能專用
- **debug_cantonese.bat** - 粵語模式專用
- **pull_recordings.bat** - 拉取錄音文件

### 文檔

- **Cursor_Terminal_Fix.md** - Cursor 終端機配置指南 ⭐
- **調試腳本使用說明.md** - Batch 腳本詳細說明
- **如何執行調試腳本.md** - 執行方式指南
- **Android調試命令速查.md** - ADB 命令參考

---

## 🎯 快速開始

### 方案 A：Python 版本（強烈推薦）

#### 1. 檢查 Python

```bash
python --version
```

如果沒有安裝，請從 [python.org](https://www.python.org/downloads/) 下載。

#### 2. 配置腳本

打開 `android_debug.py`，修改：

```python
PACKAGE_NAME = "com.interviewapp"  # 您的包名
APK_PATH = r"app\build\outputs\apk\debug\app-debug.apk"  # APK 路徑
MAIN_ACTIVITY = ".MainActivity"  # 主 Activity
```

#### 3. 執行

在 Cursor 終端機中（`Ctrl + ~`）：

```bash
python android_debug.py
```

#### 4. 享受 AI 輔助開發

- 錯誤訊息會即時顯示
- 彩色輸出，一目了然
- 直接告訴 AI："看上面的錯誤"
- AI 立即分析並給出修復建議

---

### 方案 B：Batch 版本（Windows）

#### 1. 雙擊執行（最簡單）

1. 打開 Windows 檔案總管
2. 導航到項目目錄
3. 雙擊 `android_debug.bat`

#### 2. 從終端執行

```cmd
# CMD
cd /d "D:\pathfinder_1.0\主介面"
android_debug.bat

# PowerShell
cd "D:\pathfinder_1.0\主介面"
.\android_debug.bat
```

#### 3. 在 Cursor 中執行

如果 Cursor 終端無法執行 `.bat`，請參考 `Cursor_Terminal_Fix.md` 切換終端機為 CMD。

---

## 📊 方案對比

| 特性 | Python 版 | Batch 版 |
|------|----------|---------|
| **穩定性** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **AI 可讀性** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **彩色輸出** | ✅ | ❌ |
| **智能過濾** | ✅ | ⚠️ 部分 |
| **即時刷新** | ✅ | ⚠️ |
| **跨平台** | ✅ | ❌ Windows Only |
| **Cursor 支援** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |
| **配置難度** | 簡單 | 簡單 |

---

## 🔧 功能對比

### Python 版功能

```
✅ 檢查 ADB 工具
✅ 檢查設備連接（含詳細信息）
✅ 檢查 APK 文件（含大小）
✅ 卸載舊版本
✅ 安裝新 APK
✅ 啟動應用
✅ 智能過濾 Logcat
✅ 彩色輸出（錯誤紅色、警告黃色）
✅ 即時刷新（sys.stdout.flush）
✅ 自動保存日誌到文件
✅ 可配置過濾關鍵字
✅ 顯示統計信息
```

### Batch 版功能

**標準版 (android_debug.bat)**：
```
✅ 檢查 ADB 工具
✅ 檢查設備連接
✅ 檢查 APK 文件
✅ 卸載舊版本
✅ 安裝新 APK
✅ 啟動應用
✅ 抓取 Logcat
```

**進階版 (android_debug_advanced.bat)**：
```
✅ 所有標準版功能
✅ 顯示設備詳細信息
✅ 自定義 TAG 過濾
✅ 時間戳顯示
✅ 自動保存日誌
✅ 啟動等待時間配置
```

---

## 📝 使用場景

### 場景 1：日常開發調試

**推薦**：Python 版

```bash
# 修改代碼後
python android_debug.py
# 查看即時日誌，AI 協助分析錯誤
```

**優勢**：
- 快速迭代
- AI 能直接看到錯誤
- 彩色輸出清晰

---

### 場景 2：特定功能調試

**錄音功能**：
```cmd
debug_recording.bat
```

**粵語模式**：
```cmd
debug_cantonese.bat
```

**優勢**：
- 針對性強
- 預設好過濾條件

---

### 場景 3：快速環境檢查

**推薦**：test_debug.bat

```cmd
test_debug.bat
```

**優勢**：
- 快速檢查 ADB、設備、APK
- 不執行安裝，節省時間

---

### 場景 4：拉取設備文件

**推薦**：pull_recordings.bat

```cmd
pull_recordings.bat
```

**優勢**：
- 快速拉取錄音文件
- 自動組織目錄結構

---

## 🛠️ 配置指南

### Python 版配置

打開 `android_debug.py`：

```python
# ================= 配置區域 =================

# [必填] 您的 APP 包名
PACKAGE_NAME = "com.interviewapp"

# [必填] APK 檔案路徑
APK_PATH = r"app\build\outputs\apk\debug\app-debug.apk"

# [選填] 啟動 Activity
MAIN_ACTIVITY = ".MainActivity"

# [選填] ADB 命令路徑
ADB_CMD = "adb"
# 如果 adb 不在 PATH 中，使用完整路徑：
# ADB_CMD = r"C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe"

# [選填] 日誌過濾關鍵字
FILTER_KEYWORDS = [
    PACKAGE_NAME,
    "AndroidRuntime",
    "System.err",
    "FATAL",
    "InterviewActivity",
    "BaiduAIService",
    "TTSService",
    "RecordingService",
    "E/",  # Error 級別
]

# [選填] 是否保存日誌到文件
SAVE_LOG = True
LOG_DIR = "logs"
```

### Batch 版配置

打開 `android_debug.bat` 或 `android_debug_advanced.bat`：

```batch
REM ==================== 配置變數 ====================

REM 應用包名
set PACKAGE_NAME=com.interviewapp

REM APK 文件路徑
set APK_PATH=app\build\outputs\apk\debug\app-debug.apk

REM MainActivity 的完整類名
set MAIN_ACTIVITY=.MainActivity

REM 是否在安裝前卸載舊版本（1=是, 0=否）
set UNINSTALL_OLD=1

REM Logcat 過濾級別（V/D/I/W/E）
set LOG_LEVEL=D
```

進階版額外配置：

```batch
REM 自定義 TAG 過濾（用空格分隔）
set CUSTOM_TAGS=InterviewActivity BaiduAIService TTSService

REM 是否顯示時間戳（1=是, 0=否）
set SHOW_TIMESTAMP=1

REM 是否保存日誌到文件（1=是, 0=否）
set SAVE_LOG=1

REM 啟動後等待時間（秒）
set WAIT_SECONDS=2
```

---

## 🐛 常見問題

### 問題 1：找不到 ADB

**解決**：

1. **Python 版**：在腳本中設置完整路徑
```python
ADB_CMD = r"C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe"
```

2. **Batch 版**：在腳本中設置
```batch
set ADB_PATH=C:\Users\YourName\AppData\Local\Android\Sdk\platform-tools\adb.exe
```

3. **添加到 PATH**：
   - `Win + R` → `sysdm.cpl`
   - 進階 → 環境變數
   - 系統變數 → Path → 編輯 → 新增
   - 添加 platform-tools 路徑

---

### 問題 2：找不到設備

**解決**：

1. 檢查 USB 連接
2. 在手機上開啟 USB 調試
3. 授權此電腦進行調試
4. 執行：
```bash
adb kill-server
adb start-server
adb devices
```

---

### 問題 3：APK 安裝失敗

**解決**：

1. 確認 APK 文件存在
2. 檢查設備存儲空間
3. 先卸載舊版本
4. 檢查簽名是否一致

---

### 問題 4：Cursor 終端無法執行 .bat

**解決**：

參考 `Cursor_Terminal_Fix.md`，切換終端機為 CMD：

1. `Ctrl + Shift + P`
2. 輸入 `Terminal: Select Default Profile`
3. 選擇 `Command Prompt`
4. 重新打開終端機

或者，**使用 Python 版本**（推薦）！

---

### 問題 5：日誌輸出亂碼

**解決**：

Python 版已經處理編碼問題。如果還有亂碼：

```bash
# 在終端機執行
chcp 65001
```

---

## 💡 進階技巧

### 技巧 1：一鍵編譯+調試

創建 `quick_debug.py`：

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

執行：
```bash
python quick_debug.py
```

---

### 技巧 2：創建桌面快捷方式

1. 右鍵拖動腳本到桌面
2. 選擇「在此處創建快捷方式」
3. 重命名為「Android 調試」
4. 以後直接雙擊執行

---

### 技巧 3：VS Code Tasks 整合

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

然後按 `Ctrl + Shift + B` 執行。

---

### 技巧 4：自定義過濾規則

編輯 `android_debug.py` 中的 `should_show_line` 函數：

```python
def should_show_line(line):
    # 自定義過濾邏輯
    if "DEBUG" in line and "MyTag" in line:
        return True
    if any(keyword in line for keyword in FILTER_KEYWORDS):
        return True
    return False
```

---

## 📚 完整文檔索引

### 入門文檔

1. **README_調試工具.md**（本文件）- 總覽
2. **Cursor_Terminal_Fix.md** - Cursor 配置指南 ⭐
3. **如何執行調試腳本.md** - 執行方式

### 詳細文檔

4. **調試腳本使用說明.md** - Batch 腳本詳解
5. **Android調試命令速查.md** - ADB 命令參考

### 腳本文件

6. **android_debug.py** - Python 版調試工具 ⭐
7. **android_debug.bat** - 標準版 Batch 腳本
8. **android_debug_advanced.bat** - 進階版 Batch 腳本
9. **test_debug.bat** - 快速測試
10. **debug_recording.bat** - 錄音調試
11. **debug_cantonese.bat** - 粵語調試
12. **pull_recordings.bat** - 拉取文件

---

## ✅ 推薦工作流程

### 初次設置

```bash
# 1. 檢查環境
python --version
adb version

# 2. 配置 Python 腳本
# 編輯 android_debug.py，設置 PACKAGE_NAME 和 APK_PATH

# 3. 測試運行
python android_debug.py
```

### 日常開發

```bash
# 1. 修改代碼
# 2. 編譯 APK（或讓 Android Studio 自動編譯）
# 3. 調試
python android_debug.py

# 4. 查看日誌，AI 協助分析
# 5. 修復問題
# 6. 重複步驟 3-5
```

### AI 輔助開發閉環

```
修改代碼
    ↓
python android_debug.py
    ↓
即時看到 Logcat（彩色、過濾）
    ↓
發現錯誤 → 告訴 AI："看上面的錯誤"
    ↓
AI 分析 Stack Trace
    ↓
AI 給出修復建議
    ↓
修改代碼
    ↓
...循環...
```

---

## 🎉 開始使用

### 立即開始（3 步驟）

```bash
# 1. 打開 Cursor 終端機
Ctrl + ~

# 2. 執行 Python 腳本
python android_debug.py

# 3. 享受 AI 輔助開發！
```

---

## 📞 需要幫助？

1. 查看 `Cursor_Terminal_Fix.md` - 終端機配置
2. 查看 `調試腳本使用說明.md` - 詳細說明
3. 查看腳本中的註釋和錯誤提示

---

## 🌟 為什麼選擇 Python 版？

### 開發體驗對比

**使用 Python 版之前**：
```
修改代碼 → 編譯 → 手動安裝 → 手動啟動 → 
打開 Logcat → 找錯誤 → 複製錯誤 → 貼給 AI → 
AI 分析 → 修改代碼 → ...
```
⏱️ 每次迭代：5-10 分鐘

**使用 Python 版之後**：
```
修改代碼 → python android_debug.py → 
AI 直接看到錯誤 → AI 給建議 → 修改代碼 → ...
```
⏱️ 每次迭代：1-2 分鐘

### 效率提升

- 🚀 **速度提升 3-5 倍**
- 🤖 **AI 協助更精準**（直接看到完整 Stack Trace）
- 🎨 **視覺體驗更好**（彩色輸出）
- 📝 **自動記錄**（不怕錯過重要日誌）

---

## 🎯 總結

### 最佳實踐

✅ **使用 Python 版本**（`android_debug.py`）  
✅ 在 Cursor 終端機中執行  
✅ 讓 AI 直接看到錯誤輸出  
✅ 快速迭代，高效開發  

### 備用方案

⚠️ 如果 Python 不可用，使用 Batch 版本  
⚠️ 記得切換 Cursor 終端機為 CMD  
⚠️ 或者在外部終端執行  

---

**祝您開發順利！🚀**

如有問題，請參考相關文檔或查看腳本中的註釋。

