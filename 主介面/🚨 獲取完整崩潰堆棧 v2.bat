@echo off
chcp 65001 > nul
echo ========================================
echo 🚨 獲取完整崩潰堆棧信息
echo ========================================
echo.

echo 📝 準備捕獲崩潰...
echo.

REM 清除舊日誌
adb logcat -c

echo ✅ 日誌已清空
echo.
echo 📱 請執行以下操作:
echo    1. 點擊應用圖標啟動
echo    2. 點擊「履歷」按鈕
echo    3. 等待崩潰發生
echo    4. 按 Ctrl+C 停止日誌捕獲
echo.
echo 💡 正在監控所有日誌（包括崩潰堆棧）...
echo.

REM 捕獲所有相關日誌，包括崩潰堆棧
adb logcat -v threadtime *:E *:W AndroidRuntime:E System.err:W dalvikvm:E DEBUG:I ActivityManager:I com.youthcareerguide.app:V

echo.
echo ========================================
echo 日誌捕獲結束
echo ========================================
pause


