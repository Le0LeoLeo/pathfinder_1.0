@echo off
chcp 65001 >nul
echo ========================================
echo   查看大學詳情日誌
echo ========================================
echo.

REM 設置 ADB 路徑
set ADB=C:\Users\user\AppData\Local\Android\Sdk\platform-tools\adb.exe

echo 📝 說明：
echo    此工具會顯示大學列表和詳情頁面的日誌
echo    用於調試點擊大學卡片後的導航問題
echo.
echo 🔍 監聽的標籤：
echo    - UniversityListScreen (列表頁面)
echo    - UniversityDetailViewModel (詳情 ViewModel)
echo    - FirebaseUniversityRepository (Firebase 操作)
echo.
echo ========================================
echo.

echo 🔍 開始監聽 Logcat...
echo.

"%ADB%" logcat -c
"%ADB%" logcat -s UniversityListScreen:D UniversityDetailViewModel:D FirebaseUniversityRepository:D

pause

