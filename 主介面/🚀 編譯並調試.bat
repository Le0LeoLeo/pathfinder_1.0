@echo off
chcp 65001 >nul
title 編譯並調試 - 一鍵完成

echo.
echo ╔══════════════════════════════════════════════════════════════╗
echo ║                                                              ║
echo ║          🚀 編譯並調試 - 一鍵完成                           ║
echo ║                                                              ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.

REM 切換到腳本所在目錄
cd /d "%~dp0"

echo 📂 當前目錄: %CD%
echo.

REM ==================== 步驟 1: 編譯 APK ====================
echo ┌──────────────────────────────────────────────────────────────┐
echo │  步驟 1/2: 編譯 APK                                          │
echo └──────────────────────────────────────────────────────────────┘
echo.

REM 檢查編譯腳本是否存在
if not exist "编译.cmd" (
    echo ❌ 找不到 编译.cmd
    echo.
    echo 💡 請確認您在正確的專案目錄中
    echo.
    pause
    exit /b 1
)

echo 🔨 開始編譯...
echo.

REM 調用原有的編譯腳本
call "编译.cmd"

REM 檢查編譯結果
if errorlevel 1 (
    echo.
    echo ❌ 編譯失敗！
    echo.
    echo 💡 請檢查編譯錯誤訊息
    echo.
    pause
    exit /b 1
)

echo.
echo ✅ 編譯成功！
echo.

REM 檢查 APK 是否生成
if not exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo ❌ 找不到編譯好的 APK
    echo.
    echo 💡 請檢查編譯輸出目錄
    echo.
    pause
    exit /b 1
)

echo ✅ APK 文件已生成
echo    路徑: app\build\outputs\apk\debug\app-debug.apk
echo.

REM ==================== 步驟 2: 調試 ====================
echo ┌──────────────────────────────────────────────────────────────┐
echo │  步驟 2/2: 開始調試                                          │
echo └──────────────────────────────────────────────────────────────┘
echo.

REM 檢查 Python 是否安裝
echo 🔍 檢查 Python...
python --version >nul 2>&1
if errorlevel 1 (
    echo ❌ 找不到 Python！
    echo.
    echo 💡 請先安裝 Python:
    echo    https://www.python.org/downloads/
    echo.
    echo 💡 或者使用 Batch 版本調試:
    echo    android_debug.bat
    echo.
    pause
    exit /b 1
)

python --version
echo ✅ Python 已就緒
echo.

REM 檢查調試腳本是否存在
if not exist "android_debug.py" (
    echo ❌ 找不到 android_debug.py
    echo.
    echo 💡 請確認調試腳本在當前目錄
    echo.
    pause
    exit /b 1
)

echo ✅ 找到調試腳本
echo.

REM 執行調試
echo ╔══════════════════════════════════════════════════════════════╗
echo ║                                                              ║
echo ║          🚀 開始調試...                                      ║
echo ║                                                              ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.

python android_debug.py

echo.
echo ╔══════════════════════════════════════════════════════════════╗
echo ║                                                              ║
echo ║          🎉 完成！                                           ║
echo ║                                                              ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.
pause
