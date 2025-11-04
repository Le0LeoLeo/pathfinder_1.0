@echo off
chcp 65001 >nul
echo ========================================
echo   查看大學列表載入日誌
echo ========================================
echo.

REM 設置 ADB 路徑
set ADB=C:\Users\user\AppData\Local\Android\Sdk\platform-tools\adb.exe

echo 清除舊日誌...
"%ADB%" logcat -c

echo.
echo 📱 請在手機上：
echo    1. 打開 Youth Career Guide 應用
echo    2. 點擊 "大學" 選項卡
echo    3. 等待列表載入
echo.
echo 🔍 正在監聽日誌...
echo    按 Ctrl+C 停止
echo.
echo ========================================
echo.

"%ADB%" logcat | findstr /C:"FirebaseUniversityRepository" /C:"UniversityViewModel" /C:"UniversityListScreen"

