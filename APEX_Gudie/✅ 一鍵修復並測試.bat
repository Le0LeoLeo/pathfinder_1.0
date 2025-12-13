@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ╔═══════════════════════════════════════════════════════╗
echo ║   🔧 完整修復 - 一鍵測試腳本                          ║
echo ║                                                       ║
echo ║   修復內容:                                           ║
echo ║   1. 添加運行時權限請求                               ║
echo ║   2. 支持 Android 13+ 媒體權限                        ║
echo ║   3. 集成 OCR 文字識別功能                            ║
echo ║   4. UI 顯示權限和處理狀態                            ║
echo ╚═══════════════════════════════════════════════════════╝
echo.

:: 檢查 ADB
echo [1/8] 檢查 ADB 工具...
adb version >nul 2>&1
if errorlevel 1 (
    echo ❌ 錯誤: 找不到 ADB，請確保 Android SDK 已安裝
    pause
    exit /b 1
)
echo ✅ ADB 工具正常

:: 檢查設備
echo.
echo [2/8] 檢查已連接的設備...
adb devices
adb shell "echo Connected" >nul 2>&1
if errorlevel 1 (
    echo ❌ 錯誤: 沒有連接的設備，請連接設備或啟動模擬器
    pause
    exit /b 1
)
echo ✅ 設備已連接

:: 獲取 Android 版本
echo.
echo [3/8] 獲取設備信息...
for /f "tokens=*" %%i in ('adb shell getprop ro.build.version.sdk') do set SDK_VERSION=%%i
for /f "tokens=*" %%i in ('adb shell getprop ro.build.version.release') do set ANDROID_VERSION=%%i
echo    設備 Android 版本: %ANDROID_VERSION% (API %SDK_VERSION%)

if %SDK_VERSION% geq 33 (
    echo    ℹ️  需要 READ_MEDIA_IMAGES 權限
) else if %SDK_VERSION% geq 23 (
    echo    ℹ️  需要 READ_EXTERNAL_STORAGE 權限
) else (
    echo    ℹ️  無需運行時權限
)

:: 卸載舊版本
echo.
echo [4/8] 卸載舊版本應用...
adb uninstall com.youthcareerguide.app >nul 2>&1
if errorlevel 1 (
    echo ⚠️  舊版本不存在或已卸載
) else (
    echo ✅ 舊版本已卸載
)

:: 清理構建
echo.
echo [5/8] 清理構建緩存...
if exist "app\build\outputs\apk" (
    rd /s /q "app\build\outputs\apk" >nul 2>&1
)
if exist "feature\resume\build" (
    rd /s /q "feature\resume\build" >nul 2>&1
)
echo ✅ 構建緩存已清理

:: 編譯應用
echo.
echo [6/8] 編譯應用（這可能需要幾分鐘）...
echo    正在執行: gradlew :app:assembleDebug
call gradlew.bat :app:assembleDebug --quiet
if errorlevel 1 (
    echo ❌ 編譯失敗！查看錯誤信息：
    call gradlew.bat :app:assembleDebug
    pause
    exit /b 1
)
echo ✅ 編譯成功

:: 安裝應用
echo.
echo [7/8] 安裝應用到設備...
for /f "tokens=*" %%i in ('dir /s /b "app\build\outputs\apk\debug\*.apk" 2^>nul') do set APK_PATH=%%i
if not defined APK_PATH (
    echo ❌ 找不到 APK 文件
    pause
    exit /b 1
)
echo    APK 路徑: %APK_PATH%
adb install -r "%APK_PATH%"
if errorlevel 1 (
    echo ❌ 安裝失敗
    pause
    exit /b 1
)
echo ✅ 安裝成功

:: 啟動應用並導航到測試頁面
echo.
echo [8/8] 啟動應用...
adb shell am start -n com.youthcareerguide.app/.MainActivity
timeout /t 2 >nul

echo.
echo ╔═══════════════════════════════════════════════════════╗
echo ║   ✅ 修復已應用並安裝成功！                           ║
echo ╚═══════════════════════════════════════════════════════╝
echo.
echo 📱 測試步驟（完整流程）：
echo.
echo 【第1步】授權存儲權限
echo    1. 在應用中進入「履歷」功能
echo    2. 點擊「新增資料」→「上傳文件識別」
echo    3. 第一次點擊「授權並選擇文件」（🔒 鎖定圖標）
echo    4. 在彈出的權限對話框中點擊「允許」
echo.
echo 【第2步】選擇並上傳圖片
echo    5. 第二次點擊「選擇文件上傳」（📤 上傳圖標）
echo    6. 選擇一個包含文字的圖片（證書、成績單、獎狀等）
echo    7. 等待上傳完成（進度條 0%% → 100%%）
echo.
echo 【第3步】驗證 OCR 功能
echo    8. 上傳成功後，點擊已上傳的文件查看詳情
echo    9. 檢查是否顯示「提取的文字」內容
echo    10. ✅ 如果能看到識別的文字 → OCR 成功！
echo    11. ❌ 如果看不到 → 查看日誌診斷問題
echo.
echo 🔍 實時查看日誌（在另一個命令提示字元中執行）：
echo    adb logcat -s DocumentUploadViewModel:* BaiduOcrService:* PermissionChecker:* *:E
echo.
echo 📊 檢查權限狀態：
adb shell dumpsys package com.youthcareerguide.app | findstr "permission" | findstr "READ"
echo.
echo 📝 測試注意事項：
echo    • 首次使用需要配置百度 OCR API Key（見 local.properties）
echo    • OCR 只支持圖片格式（JPG, PNG, BMP, GIF, WEBP）
echo    • PDF 和 Word 文件暫不支持內容提取
echo    • 如果 OCR 失敗，會顯示錯誤信息和配置指南
echo.
echo ═══════════════════════════════════════════════════════
echo 選擇操作：
echo    [1] 開始監控日誌（推薦）
echo    [2] 結束測試
echo ═══════════════════════════════════════════════════════
echo.

choice /c 12 /n /m "請選擇 [1-2]: "

if errorlevel 2 (
    echo.
    echo ✅ 測試完成！如有問題請查看日誌。
    echo.
    endlocal
    exit /b 0
)

if errorlevel 1 (
    echo.
    echo 📡 開始監控日誌...
    echo    按 Ctrl+C 停止監控
    echo.
    timeout /t 2 >nul
    adb logcat -c
    adb logcat -s DocumentUploadViewModel:* BaiduOcrService:* PermissionChecker:* ActivityManager:I *:E
)

endlocal

