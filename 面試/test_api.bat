@echo off
chcp 65001 >nul
echo 🧪 百度AI API 配置測試工具
echo ================================================
echo.

REM 檢查Python是否安裝
python --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Python未安裝或未添加到PATH
    echo 請先安裝Python: https://www.python.org/downloads/
    pause
    exit /b 1
)

REM 檢查requests庫是否安裝
python -c "import requests" >nul 2>&1
if %errorlevel% neq 0 (
    echo 📦 正在安裝requests庫...
    pip install requests
    if %errorlevel% neq 0 (
        echo ❌ 安裝requests庫失敗
        pause
        exit /b 1
    )
)

echo ✅ Python環境檢查通過
echo.

REM 運行測試
echo 🚀 開始運行API測試...
python test_baidu_api.py

echo.
echo 測試完成！
pause
