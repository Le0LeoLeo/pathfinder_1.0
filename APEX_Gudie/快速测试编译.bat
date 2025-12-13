@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   快速编译测试
echo ==========================================
echo.

call gradlew.bat :app:assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   编译成功！
    echo ==========================================
    echo.
    echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo 如果手机已连接，可以运行:
    echo   adb install -r app\build\outputs\apk\debug\app-debug.apk
    echo.
) else (
    echo.
    echo [ERROR] 编译失败
)

pause


