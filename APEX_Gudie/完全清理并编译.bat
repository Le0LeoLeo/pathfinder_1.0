@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ══════════════════════════════════════════════════════
echo   完全清理並重新編譯
echo ══════════════════════════════════════════════════════
echo.

echo [1/5] 停止 Gradle Daemon...
call gradlew --stop

echo.
echo [2/5] 清理所有編譯緩存...
call gradlew clean

echo.
echo [3/5] 刪除 build 文件夾...
rd /s /q app\build 2>nul
rd /s /q build 2>nul
rd /s /q .gradle 2>nul

echo.
echo [4/5] 重新編譯項目...
call gradlew assembleDebug --no-daemon --rerun-tasks

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗
    pause
    exit /b 1
)

echo.
echo [5/5] 安裝 APK...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul
adb install app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ 成功！
) else (
    echo.
    echo ❌ 安裝失敗
)

pause

