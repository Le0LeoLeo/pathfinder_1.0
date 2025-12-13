@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ══════════════════════════════════════════════════════
echo   編輯功能 - 編譯並安裝
echo ══════════════════════════════════════════════════════
echo.

echo [1/4] 清理緩存...
call gradlew clean

echo.
echo [2/4] 編譯APK...
call gradlew assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗，請查看錯誤信息
    pause
    exit /b 1
)

echo.
echo [3/4] 卸載舊版本...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [4/4] 安裝新版本...
adb install app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ 編輯功能已安裝成功！
    echo.
    echo 測試步驟:
    echo   1. 履歷 → 目前資料檢視
    echo   2. 點擊任意數據項的 ✏️ 按鈕
    echo   3. 編輯數據並保存
    echo.
) else (
    echo.
    echo ❌ 安裝失敗
    echo.
)

pause

