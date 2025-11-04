@echo off
chcp 65001 > nul
echo ========================================
echo 🔍 完整崩潰分析
echo ========================================
echo.

echo 正在獲取最近的崩潰信息...
echo.

REM 獲取最近的崩潰日誌
adb logcat -d -v threadtime > crash_full.txt

echo.
echo ========================================
echo [分析 1] AndroidRuntime 錯誤
echo ========================================
findstr /C:"AndroidRuntime" /C:"FATAL" crash_full.txt
echo.

echo ========================================
echo [分析 2] 應用包相關錯誤
echo ========================================
findstr /C:"com.youthcareerguide.app" crash_full.txt | findstr /C:"E " /C:"Exception" /C:"Error" /C:"Crash"
echo.

echo ========================================
echo [分析 3] 進程結束信息
echo ========================================
findstr /C:"PROCESS ENDED" /C:"PROCESS STARTED" crash_full.txt
echo.

echo ========================================
echo [分析 4] 系統崩潰
echo ========================================
findstr /C:"System.err" /C:"dalvikvm" crash_full.txt
echo.

echo ========================================
echo [分析 5] Activity 生命週期
echo ========================================
findstr /C:"NewResumeActivity" crash_full.txt
echo.

echo.
echo 完整日誌已保存到: crash_full.txt
echo.
echo ========================================
pause

type crash_full.txt


