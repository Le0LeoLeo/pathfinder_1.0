@echo off
chcp 65001 > nul
cls

echo ========================================
echo 📊 實時監控大學資料批次導入
echo ========================================
echo.
echo 監控批次:
echo   - 第 1 批: 排名 26-43 (18 所)
echo   - 第 2 批: 排名 13-18 (6 所)
echo   - 第 3 批: 排名 19-25 (7 所)
echo.
echo 正在啟動日誌監控...
echo 提示: 請在手機上打開應用以開始導入
echo ========================================
echo.

adb logcat -c
adb logcat -s "MainActivity:D" "ImportBatch1:D" "ImportBatch2:D" "ImportBatch3:D" "FirebaseUniversityRepository:D"

pause

