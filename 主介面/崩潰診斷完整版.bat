@echo off
chcp 65001 > nul
echo ========================================
echo 🔍 崩潰診斷完整版
echo ========================================
echo.

echo 此工具會:
echo   1. 編譯並安裝應用
echo   2. 清除日誌
echo   3. 啟動應用
echo   4. 捕獲完整崩潰堆棧
echo.

pause

echo.
echo ========================================
echo [1/5] 編譯應用
echo ========================================
call gradlew.bat :app:assembleDebug
if errorlevel 1 (
    echo ❌ 編譯失敗
    pause
    exit /b 1
)

echo.
echo ========================================
echo [2/5] 安裝應用
echo ========================================
adb install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 (
    echo ❌ 安裝失敗
    pause
    exit /b 1
)

echo.
echo ========================================
echo [3/5] 清除日誌
echo ========================================
adb logcat -c
echo ✅ 日誌已清除

echo.
echo ========================================
echo [4/5] 啟動應用
echo ========================================
adb shell am start -n com.youthcareerguide.app/com.youthcareerguide.app.MainActivity
timeout /t 2 /nobreak > nul
echo ✅ 應用已啟動

echo.
echo ========================================
echo [5/5] 監控日誌（等待崩潰）
echo ========================================
echo.
echo 📱 請在手機上:
echo    1. 點擊「履歷」按鈕
echo    2. 觀察是否崩潰
echo.
echo 💡 日誌將自動保存到: crash_full.txt
echo.
echo ⚠️  按 Ctrl+C 停止監控
echo.

REM 捕獲所有日誌並保存
adb logcat -v threadtime > crash_full.txt

echo.
echo ========================================
echo ✅ 日誌已保存
echo ========================================
echo.
echo 📄 文件位置: crash_full.txt
echo.
pause


