@echo off
chcp 65001 > nul
echo ========================================
echo 🔨 編譯並安裝應用
echo ========================================
echo.

echo [1/4] 編譯應用...
call gradlew.bat :app:assembleDebug
if errorlevel 1 (
    echo.
    echo ❌ 編譯失敗！
    pause
    exit /b 1
)

echo.
echo [2/4] 安裝到設備...
adb install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 (
    echo.
    echo ❌ 安裝失敗！請確保設備已連接
    pause
    exit /b 1
)

echo.
echo [3/4] 清除應用數據...
adb shell pm clear com.youthcareerguide.app
timeout /t 1 /nobreak > nul

echo.
echo [4/4] 啟動應用...
adb shell am start -n com.youthcareerguide.app/com.youthcareerguide.app.MainActivity

echo.
echo ========================================
echo ✅ 完成！
echo ========================================
echo.
echo 📱 請在手機上測試:
echo    1. 點擊「履歷」進入履歷功能
echo    2. 測試各個按鈕是否正常
echo    3. 確認無崩潰
echo.

pause


