@echo off
chcp 65001 >nul
echo ========================================
echo   測試 Firebase 大學列表
echo ========================================
echo.

REM 設置 ADB 路徑
set ADB=C:\Users\user\AppData\Local\Android\Sdk\platform-tools\adb.exe

echo 📝 說明：
echo    此工具會測試 Firebase 中實際存在的大學
echo    並輸出可用的大學列表
echo.
echo 📋 使用方法：
echo    1. 確保應用已安裝並運行
echo    2. 在應用中調用測試函數
echo    3. 查看下方的 Logcat 輸出
echo.
echo ========================================
echo.

echo 🔍 開始監聽 Logcat...
echo.

"%ADB%" logcat -c
"%ADB%" logcat -s UniversityListTest:D

pause

