# Android 調試命令速查表（Cursor 終端使用）

## 📱 設備管理

```bash
# 查看已連接設備
adb devices

# 連接無線設備（需先 USB 連接一次）
adb tcpip 5555
adb connect 192.168.1.100:5555

# 重啟 ADB 服務
adb kill-server
adb start-server
```

---

## 📋 日誌查看（Logcat）

```bash
# 查看所有日誌
adb logcat

# 清除舊日誌
adb logcat -c

# 過濾特定 TAG
adb logcat -s InterviewActivity

# 過濾多個 TAG
adb logcat -s InterviewActivity:D BaiduAIService:D TTSService:D

# 過濾日誌等級（V=Verbose, D=Debug, I=Info, W=Warning, E=Error, F=Fatal）
adb logcat *:E  # 只顯示 Error 和 Fatal

# 搜尋關鍵字
adb logcat | grep "錄音"
adb logcat | findstr "錄音"  # Windows

# 保存日誌到文件
adb logcat > debug.log
adb logcat -s InterviewActivity > interview_debug.log

# 即時查看並保存
adb logcat | tee debug.log
```

---

## 📦 應用管理

```bash
# 安裝 APK
adb install app/build/outputs/apk/debug/app-debug.apk

# 覆蓋安裝（保留數據）
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 卸載應用
adb uninstall com.interviewapp

# 啟動應用
adb shell am start -n com.interviewapp/.MainActivity

# 啟動特定 Activity
adb shell am start -n com.interviewapp/.InterviewActivity \
  --es language_mode "CANTONESE"

# 停止應用
adb shell am force-stop com.interviewapp

# 清除應用數據
adb shell pm clear com.interviewapp
```

---

## 🗂️ 文件管理

```bash
# 查看應用文件目錄
adb shell ls /data/data/com.interviewapp/files
adb shell ls /data/data/com.interviewapp/cache

# 拉取文件到電腦
adb pull /data/data/com.interviewapp/files/interviews/ ./local_interviews/

# 推送文件到設備
adb push test_audio.amr /sdcard/Download/

# 查看文件內容
adb shell cat /data/data/com.interviewapp/shared_prefs/interview_prefs.xml

# 刪除文件
adb shell rm /data/data/com.interviewapp/cache/interview_temp_*.amr
```

---

## 🔍 應用狀態檢查

```bash
# 查看應用進程
adb shell ps | grep com.interviewapp
adb shell ps | findstr com.interviewapp  # Windows

# 查看應用內存使用
adb shell dumpsys meminfo com.interviewapp

# 查看應用 CPU 使用
adb shell top -n 1 | grep com.interviewapp

# 查看應用權限
adb shell dumpsys package com.interviewapp | grep permission

# 查看應用版本
adb shell dumpsys package com.interviewapp | grep versionName
```

---

## 🎤 錄音相關調試

```bash
# 檢查錄音權限
adb shell dumpsys package com.interviewapp | grep android.permission.RECORD_AUDIO

# 授予錄音權限
adb shell pm grant com.interviewapp android.permission.RECORD_AUDIO

# 撤銷錄音權限
adb shell pm revoke com.interviewapp android.permission.RECORD_AUDIO

# 查看音頻文件
adb shell ls -lh /data/data/com.interviewapp/files/interviews/*/

# 拉取錄音文件
adb pull /data/data/com.interviewapp/files/interviews/ ./recordings/

# 播放音頻文件（需要設備支援）
adb shell am start -a android.intent.action.VIEW \
  -d file:///data/data/com.interviewapp/files/interviews/user_*.amr
```

---

## 🌐 網絡調試

```bash
# 查看網絡連接
adb shell netstat | grep com.interviewapp

# 查看 DNS 解析
adb shell nslookup aip.baidubce.com

# 測試網絡連接
adb shell ping -c 4 aip.baidubce.com

# 查看應用網絡流量
adb shell dumpsys package com.interviewapp | grep "User 0"
```

---

## 🐛 崩潰調試

```bash
# 查看崩潰日誌
adb logcat -b crash

# 查看 ANR（Application Not Responding）
adb shell ls /data/anr/
adb pull /data/anr/traces.txt

# 查看 Tombstone（Native Crash）
adb shell ls /data/tombstones/
adb pull /data/tombstones/

# 即時監控崩潰
adb logcat -s AndroidRuntime:E
```

---

## 📸 截圖與錄屏

```bash
# 截圖
adb shell screencap /sdcard/screenshot.png
adb pull /sdcard/screenshot.png

# 錄屏（Ctrl+C 停止）
adb shell screenrecord /sdcard/recording.mp4
adb pull /sdcard/recording.mp4

# 限制錄屏時間（秒）
adb shell screenrecord --time-limit 30 /sdcard/recording.mp4
```

---

## 🔧 性能分析

```bash
# 查看 FPS
adb shell dumpsys gfxinfo com.interviewapp

# 查看 GPU 渲染
adb shell setprop debug.hwui.profile visual_bars

# 查看佈局邊界
adb shell setprop debug.layout true

# 查看過度繪製
adb shell setprop debug.hwui.overdraw show

# 關閉調試選項
adb shell setprop debug.layout false
adb shell setprop debug.hwui.overdraw false
```

---

## 🚀 快速調試腳本

### Windows PowerShell

```powershell
# debug.ps1 - 快速啟動調試
param(
    [string]$mode = "MANDARIN"
)

Write-Host "🔄 重新安裝應用..."
adb install -r app/build/outputs/apk/debug/app-debug.apk

Write-Host "🧹 清除日誌..."
adb logcat -c

Write-Host "🚀 啟動應用（語言模式: $mode）..."
adb shell am start -n com.interviewapp/.InterviewActivity --es language_mode $mode

Write-Host "📋 開始監控日誌..."
adb logcat -s InterviewActivity:D BaiduAIService:D TTSService:D
```

**使用方式**：
```powershell
# 普通話模式
.\debug.ps1

# 粵語模式
.\debug.ps1 -mode CANTONESE
```

### Linux/Mac Bash

```bash
#!/bin/bash
# debug.sh - 快速啟動調試

MODE=${1:-MANDARIN}

echo "🔄 重新安裝應用..."
adb install -r app/build/outputs/apk/debug/app-debug.apk

echo "🧹 清除日誌..."
adb logcat -c

echo "🚀 啟動應用（語言模式: $MODE）..."
adb shell am start -n com.interviewapp/.InterviewActivity --es language_mode $MODE

echo "📋 開始監控日誌..."
adb logcat -s InterviewActivity:D BaiduAIService:D TTSService:D
```

**使用方式**：
```bash
# 普通話模式
./debug.sh

# 粵語模式
./debug.sh CANTONESE
```

---

## 💡 調試技巧

### 1. 組合命令快速調試

```bash
# 一鍵重裝並查看日誌
adb install -r app-debug.apk && adb logcat -c && adb shell am start -n com.interviewapp/.MainActivity && adb logcat -s InterviewActivity
```

### 2. 使用別名（Alias）

在 `~/.bashrc` 或 `~/.zshrc` 中添加：

```bash
alias alog='adb logcat -s InterviewActivity:D BaiduAIService:D TTSService:D'
alias aclear='adb logcat -c'
alias ainstall='adb install -r app/build/outputs/apk/debug/app-debug.apk'
alias astart='adb shell am start -n com.interviewapp/.MainActivity'
alias astop='adb shell am force-stop com.interviewapp'
```

### 3. 實時過濾日誌

```bash
# 只看錄音相關日誌
adb logcat | grep -E "(錄音|Recording|STT|TTS)"

# 只看錯誤和異常
adb logcat | grep -E "(Error|Exception|Crash)"

# 彩色輸出（需要安裝 pidcat）
pidcat com.interviewapp
```

---

## 🎯 針對您的應用的調試命令

### 測試粵語模式

```bash
# 啟動粵語模式
adb shell am start -n com.interviewapp/.InterviewActivity \
  --es language_mode "CANTONESE"

# 查看語言相關日誌
adb logcat -s InterviewActivity | grep -E "(語言|Language|粵語|Cantonese)"
```

### 測試錄音功能

```bash
# 授予錄音權限
adb shell pm grant com.interviewapp android.permission.RECORD_AUDIO

# 查看錄音狀態日誌
adb logcat -s InterviewActivity | grep -E "(錄音|Recording|REVIEW|PLAYING)"

# 查看錄音文件
adb shell ls -lh /data/data/com.interviewapp/cache/interview_temp_*.amr
adb shell ls -lh /data/data/com.interviewapp/files/interviews/
```

### 測試 STT/TTS

```bash
# 查看 STT 日誌
adb logcat -s BaiduAIService | grep -E "(STT|speechToText|dev_pid)"

# 查看 TTS 日誌
adb logcat -s TTSService | grep -E "(TTS|speak|per=)"

# 查看 API 請求
adb logcat | grep -E "(HTTP|Request|Response)"
```

---

## 📚 進階調試工具

### 1. 使用 scrcpy 實時查看屏幕

```bash
# 安裝 scrcpy（需要單獨安裝）
# Windows: choco install scrcpy
# Mac: brew install scrcpy
# Linux: apt install scrcpy

# 啟動屏幕鏡像
scrcpy

# 高性能模式
scrcpy --max-fps 60 --bit-rate 8M
```

### 2. 使用 Stetho 調試網絡

在 `build.gradle` 中添加：

```gradle
dependencies {
    debugImplementation 'com.facebook.stetho:stetho:1.6.0'
    debugImplementation 'com.facebook.stetho:stetho-okhttp3:1.6.0'
}
```

在 Application 中初始化：

```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Stetho.initializeWithDefaults(this)
        }
    }
}
```

在 Chrome 中打開 `chrome://inspect` 查看網絡請求。

---

## ⚠️ 注意事項

1. **Root 權限**：某些命令需要 Root 權限（如訪問 `/data/data/`）
2. **API 版本**：某些命令在不同 Android 版本中可能不可用
3. **性能影響**：大量日誌輸出會影響應用性能
4. **發布版本**：記得在發布前關閉調試日誌（`BuildConfig.DEBUG`）

---

## 🔗 相關資源

- [ADB 官方文檔](https://developer.android.com/studio/command-line/adb)
- [Logcat 官方文檔](https://developer.android.com/studio/command-line/logcat)
- [scrcpy GitHub](https://github.com/Genymobile/scrcpy)
- [Stetho GitHub](https://github.com/facebook/stetho)

