@echo off
chcp 65001 >nul
echo ========================================
echo   大學 JSON 數據格式驗證工具
echo ========================================
echo.

set JSON_FILE=C:\Users\acer\OneDrive\Desktop\大學json.txt

echo 📁 驗證文件: %JSON_FILE%
echo.

python JSON數據驗證工具.py "%JSON_FILE%"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   ✅ 可以執行自動導入
    echo ========================================
    echo.
    echo 按任意鍵執行自動導入...
    pause >nul
    call 自動導入大學資料.bat
) else (
    echo.
    echo ========================================
    echo   ❌ 請先修正錯誤
    echo ========================================
    echo.
    pause
)

