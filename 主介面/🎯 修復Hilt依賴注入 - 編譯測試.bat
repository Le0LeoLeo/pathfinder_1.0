@echo off
chcp 65001 > nul
echo ========================================
echo 🎯 修復 Hilt 依賴注入 - 編譯測試
echo ========================================
echo.

echo 🔍 問題分析：
echo    ImageManager 和 SecureDataManager 已有 @Inject 註解
echo    Hilt 會自動提供這些依賴
echo    無需在 ResumeModule 中重複提供
echo.

echo [步驟 1] 清理舊的構建文件...
call gradlew.bat clean
if errorlevel 1 (
    echo ❌ 清理失敗
    pause
    exit /b 1
)
echo ✅ 清理完成
echo.

echo [步驟 2] 編譯應用（包含 Hilt 處理）...
call gradlew.bat :app:assembleDebug --stacktrace
if errorlevel 1 (
    echo ❌ 編譯失敗
    pause
    exit /b 1
)
echo ✅ 編譯成功
echo.

echo [步驟 3] 安裝到設備...
adb install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 (
    echo ❌ 安裝失敗
    pause
    exit /b 1
)
echo ✅ 安裝成功
echo.

echo [步驟 4] 清除應用數據...
adb shell pm clear com.youthcareerguide.app
echo ✅ 數據已清除
echo.

echo [步驟 5] 啟動應用...
adb shell am start -n com.youthcareerguide.app/.MainActivity
echo ✅ 應用已啟動
echo.

echo ========================================
echo 💡 測試步驟：
echo    1. 點擊「履歷」按鈕
echo    2. 檢查是否正常進入履歷頁面
echo    3. 如果仍然崩潰，查看日誌
echo ========================================
echo.

timeout /t 5

echo.
echo [步驟 6] 監控應用日誌...
echo 正在監控...（請點擊「履歷」按鈕）
echo.

adb logcat -c
adb logcat -v threadtime *:E *:W AndroidRuntime:E com.youthcareerguide.app:V | findstr /C:"youthcareerguide" /C:"Exception" /C:"Error" /C:"Crash"

pause


