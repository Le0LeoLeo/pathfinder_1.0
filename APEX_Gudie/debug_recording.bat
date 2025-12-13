@echo off
chcp 65001 >nul
echo ========================================
echo 錄音功能調試腳本
echo ========================================
echo.

echo [1] 檢查錄音權限...
adb shell dumpsys package com.interviewapp | findstr RECORD_AUDIO
echo.

echo [2] 授予錄音權限...
adb shell pm grant com.interviewapp android.permission.RECORD_AUDIO
echo 權限已授予
echo.

echo [3] 查看暫存錄音文件...
adb shell ls -l /data/data/com.interviewapp/cache/interview_temp_*.amr
echo.

echo [4] 查看已保存的錄音文件...
adb shell ls -l /data/data/com.interviewapp/files/interviews/
echo.

echo [5] 開始監控錄音相關日誌...
echo 按 Ctrl+C 停止監控
echo.
adb logcat -s InterviewActivity:D BaiduAIService:D TTSService:D

