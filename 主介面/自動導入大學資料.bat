@echo off
chcp 65001 >nul
echo ========================================
echo   自動導入大學資料工具
echo ========================================
echo.

REM 設置 ADB 路徑
set ADB=C:\Users\user\AppData\Local\Android\Sdk\platform-tools\adb.exe

echo 步驟 1: 複製 JSON 文件到手機...
echo.
"%ADB%" push "C:\Users\acer\OneDrive\Desktop\大學json.txt" /sdcard/Download/大學json.txt

if %ERRORLEVEL% EQU 0 (
    echo ✅ 文件複製成功
) else (
    echo ❌ 文件複製失敗
    echo 請確認：
    echo 1. 文件路徑正確
    echo 2. 手機已連接並啟用 USB 調試
    pause
    exit /b 1
)

echo.
echo 步驟 2: 啟動自動導入...
echo.

"%ADB%" shell am start -n com.youthcareerguide.app/.AutoImportActivity

if %ERRORLEVEL% EQU 0 (
    echo ✅ 導入程序已啟動
    echo.
    echo 📝 導入進行中...
    echo    - 請保持應用程式在前台
    echo    - 導入可能需要幾分鐘
    echo    - 完成後會顯示 Toast 訊息
    echo.
    echo 💡 查看詳細進度，請執行：
    echo    查看導入進度.bat
) else (
    echo ❌ 啟動失敗
    echo.
    echo 請確認：
    echo 1. 應用程式已安裝
    echo 2. adb 命令可用
)

echo.
echo 步驟 3: 顯示導入日誌...
echo.
timeout /t 2 >nul

"%ADB%" logcat -c
"%ADB%" logcat -s AutoImportActivity:D BulkUniversityImporter:D

