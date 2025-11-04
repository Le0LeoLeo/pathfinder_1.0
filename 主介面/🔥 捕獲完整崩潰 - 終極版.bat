@echo off
chcp 65001 > nul
echo ========================================
echo 🔥 終極崩潰日誌捕獲器
echo ========================================
echo.

echo [步驟 1] 清除所有舊日誌...
adb logcat -c
echo ✅ 完成
echo.

echo [步驟 2] 清除應用數據並重啟...
adb shell pm clear com.youthcareerguide.app
timeout /t 1 > nul
echo ✅ 完成
echo.

echo [步驟 3] 啟動應用...
adb shell am start -n com.youthcareerguide.app/.MainActivity
timeout /t 3 > nul
echo ✅ 完成
echo.

echo [步驟 4] 開始捕獲所有日誌（包括崩潰）...
echo.
echo 💡 現在請點擊「履歷」按鈕！
echo.
echo 正在監控中...（按 Ctrl+C 停止）
echo.

REM 捕獲所有日誌，不做任何過濾
adb logcat -v threadtime > full_crash_log.txt

echo.
echo 日誌已保存到: full_crash_log.txt
pause


