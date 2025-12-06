@echo off
chcp 65001 >nul
echo ========================================
echo 粵語模式調試腳本
echo ========================================
echo.

echo [1] 清除舊日誌...
adb logcat -c
echo 日誌已清除
echo.

echo [2] 啟動粵語模式...
adb shell am start -n com.interviewapp/.InterviewActivity --es language_mode "CANTONESE"
echo 應用已啟動（粵語模式）
echo.

echo [3] 開始監控日誌...
echo 按 Ctrl+C 停止監控
echo.
adb logcat -s InterviewActivity:D BaiduAIService:D TTSService:D

