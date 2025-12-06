@echo off
chcp 65001 >nul
title 編譯並調試 - 一鍵完成

echo.
echo ==========================================
echo    🚀 編譯並調試 - 一鍵完成
echo ==========================================
echo.

REM 切換到腳本所在目錄
cd /d "%~dp0"

echo 📂 當前目錄: %CD%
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
    echo 💡 或者使用 Batch 版本:
    echo    🚀 編譯並調試.bat
    echo.
    pause
    exit /b 1
)

python --version
echo ✅ Python 已就緒
echo.

REM 檢查腳本是否存在
if not exist "android_build_and_debug.py" (
    echo ❌ 找不到 android_build_and_debug.py
    echo.
    echo 💡 請確認您在正確的目錄中
    echo.
    pause
    exit /b 1
)

echo ✅ 找到調試腳本
echo.

REM 執行 Python 腳本
echo ==========================================
echo    🚀 開始執行...
echo ==========================================
echo.

python android_build_and_debug.py

echo.
echo ==========================================
echo    🎉 完成
echo ==========================================
echo.
pause

