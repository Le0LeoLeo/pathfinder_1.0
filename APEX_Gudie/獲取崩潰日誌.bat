@echo off
echo 獲取應用崩潰日誌...
echo.

adb logcat -d AndroidRuntime:E *:S > crash_log.txt
echo 崩潰日誌已保存到 crash_log.txt

echo.
echo ========================================
echo 顯示崩潰日誌內容:
echo ========================================
type crash_log.txt

pause


