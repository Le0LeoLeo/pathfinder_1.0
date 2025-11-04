@echo off
chcp 65001 >nul
echo ========================================
echo   快速重新構建並安裝應用
echo ========================================
echo.

echo 步驟 1: 構建 APK...
echo.
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo ❌ 構建失敗
    pause
    exit /b 1
)

echo.
echo ✅ 構建成功
echo.

echo 步驟 2: 安裝到手機...
echo.
echo 請手動執行以下命令安裝：
echo adb install -r app\build\outputs\apk\debug\app-debug.apk
echo.
echo 然後啟動應用：
echo adb shell am start -n com.youthcareerguide.app/.MainActivity
echo.

pause

