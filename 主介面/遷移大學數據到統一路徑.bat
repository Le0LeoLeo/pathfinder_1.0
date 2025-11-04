@echo off
chcp 65001 >nul
echo ========================================
echo   Firebase 大學數據遷移工具
echo ========================================
echo.
echo 此腳本將把大學數據從：
echo   /uni/uni/{大學名稱}/{大學名稱}
echo.
echo 遷移到：
echo   /uni/uni/universities/{大學名稱}
echo.
echo ========================================
echo.

cd /d "%~dp0"

echo 步驟 1: 檢查 Node.js 環境...
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ 錯誤: 未安裝 Node.js
    echo 請先安裝 Node.js: https://nodejs.org/
    pause
    exit /b 1
)
echo ✅ Node.js 已安裝

echo.
echo 步驟 2: 運行遷移腳本...
node 遷移大學數據.js

echo.
echo ========================================
echo 遷移完成！
echo ========================================
pause

