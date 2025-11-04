@echo off
echo ========================================
echo 查看大學資料導入日誌
echo ========================================
echo.
echo 正在啟動 logcat 監聽...
echo 按 Ctrl+C 停止
echo.

adb logcat -s "ImportBatch1:D" "ImportBatch1:W" "ImportBatch1:E" "FirebaseUniversityRepository:D"

pause

