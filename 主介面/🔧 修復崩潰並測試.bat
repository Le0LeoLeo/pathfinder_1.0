@echo off
chcp 65001 > nul
echo ========================================
echo 🔧 修復崩潰並重新編譯測試
echo ========================================
echo.

echo 📝 修復內容:
echo   ✅ 添加 onNavigateToUpload 和 onNavigateToManualInput 參數
echo   ✅ 添加 DocumentUploadScreen 路由
echo   ✅ 修復參數名稱 (onUploadComplete)
echo   ✅ 使用 lazy 初始化 OCR Service 避免崩潰
echo.

echo ========================================
echo 步驟 1: 清理並重新編譯
echo ========================================
call gradlew.bat clean :app:assembleDebug
if errorlevel 1 (
    echo.
    echo ❌ 編譯失敗！
    pause
    exit /b 1
)

echo.
echo ========================================
echo 步驟 2: 安裝到設備
echo ========================================
adb install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 (
    echo.
    echo ❌ 安裝失敗！請確保設備已連接
    pause
    exit /b 1
)

echo.
echo ========================================
echo 步驟 3: 清除應用數據並重啟
echo ========================================
adb shell pm clear com.youthcareerguide.app
timeout /t 2 /nobreak > nul

adb shell am start -n com.youthcareerguide.app/com.youthcareerguide.app.MainActivity
if errorlevel 1 (
    echo.
    echo ❌ 啟動失敗！
    pause
    exit /b 1
)

echo.
echo ========================================
echo 步驟 4: 監控應用日誌
echo ========================================
echo 📱 請在手機上操作:
echo    1. 進入「履歷」功能
echo    2. 點擊任何按鈕測試
echo.
echo 🔍 正在監控日誌...
echo    (按 Ctrl+C 停止)
echo ========================================
echo.

adb logcat -c
adb logcat DocumentUploadViewModel:D ResumeViewModel:D AndroidRuntime:E *:S

pause

