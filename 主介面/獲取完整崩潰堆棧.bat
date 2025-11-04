@echo off
chcp 65001 > nul
echo ========================================
echo 🔍 獲取完整崩潰堆棧信息
echo ========================================
echo.

echo 📋 說明:
echo    此工具會持續監控應用日誌
echo    並捕獲完整的異常堆棧信息
echo.
echo 📱 請在另一個窗口執行以下操作:
echo    1. 啟動應用
echo    2. 點擊「履歷」
echo    3. 等待崩潰
echo.
echo ⚠️  不要關閉此窗口！
echo.

pause

echo ========================================
echo 開始監控日誌...
echo ========================================
echo.

echo [步驟 1] 清除舊日誌
adb logcat -c

echo [步驟 2] 啟動日誌捕獲（按 Ctrl+C 停止）
echo.

REM 捕獲所有級別的日誌，特別關注 AndroidRuntime (崩潰信息)
adb logcat *:E AndroidRuntime:E System.err:W

echo.
echo ========================================
echo 日誌監控已停止
echo ========================================


