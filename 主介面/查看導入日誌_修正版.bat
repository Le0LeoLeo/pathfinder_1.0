@echo off
chcp 65001 >nul
echo ========================================
echo 📊 實時監控第 1 批大學資料導入
echo ========================================
echo.
echo 正在啟動日誌監控...
echo 提示: 請在手機上打開應用以開始導入
echo.
echo ========================================
echo.

REM 清除舊日誌
adb logcat -c 2>nul

REM 監控導入相關日誌
adb logcat -s "MainActivity:D" "MainActivity:I" "MainActivity:W" "MainActivity:E" "ImportBatch1:D" "ImportBatch1:I" "ImportBatch1:W" "ImportBatch1:E"

pause

