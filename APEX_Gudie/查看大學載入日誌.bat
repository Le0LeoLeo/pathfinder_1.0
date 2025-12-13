@echo off
chcp 65001 >nul
echo ========================================
echo 📱 查看大學載入日誌
echo ========================================
echo.
echo 正在等待您點擊大學選項...
echo.
echo 請在手機上點擊底部導航欄的"大學"選項
echo 然後按任意鍵查看日誌...
pause >nul
echo.
echo ========================================
echo 📊 大學載入日誌
echo ========================================
echo.

D:\adb\adb.exe logcat -d -s FirebaseUniversityRepository:*

echo.
echo ========================================
echo 完成
echo ========================================
pause


