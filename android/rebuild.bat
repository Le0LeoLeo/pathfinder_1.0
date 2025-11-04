@echo off
chcp 65001 > nul
echo ======================================
echo    重新編譯澳門升學AI Android應用
echo ======================================
echo.

echo [1/4] 清理之前的構建...
call gradlew clean
echo ✓ 清理完成
echo.

echo [2/4] 編譯新版本...
call gradlew assembleDebug
if %errorlevel%==0 (
    echo ✓ 編譯成功
) else (
    echo ✗ 編譯失敗
    pause
    exit /b 1
)
echo.

echo [3/4] 卸載舊版本...
adb uninstall com.macau.university.chatbot 2>nul
echo ✓ 卸載完成
echo.

echo [4/4] 安裝新版本...
adb install app\build\outputs\apk\debug\app-debug.apk
if %errorlevel%==0 (
    echo ✓ 安裝成功
) else (
    echo ✗ 安裝失敗
    pause
    exit /b 1
)
echo.

echo ======================================
echo    編譯和安裝完成！
echo ======================================
echo.
echo APK位置：app\build\outputs\apk\debug\app-debug.apk
echo.

echo 正在啟動應用...
adb shell am start -n com.macau.university.chatbot/.MainActivity
echo.
pause




