@echo off
chcp 65001 >nul
echo ========================================
echo 履歷功能測試工具
echo ========================================
echo.
echo 正在啟動履歷功能...
echo.

REM 清除舊日誌
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -c

REM 啟動履歷活動
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe shell am start -n com.youthcareerguide.app/.ui.resume.NewResumeActivity

echo.
echo ✅ 履歷功能已啟動
echo.
echo 等待 2 秒後顯示日誌...
timeout /t 2 /nobreak >nul
echo.
echo ========================================
echo 履歷功能日誌 (最近30行):
echo ========================================
echo.

%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -d | findstr /I "Resume Template ViewModel Repository 模板 錯誤 Exception Error" | findstr /V "Choreographer" > temp_log.txt

type temp_log.txt
del temp_log.txt

echo.
echo ========================================
echo 按任意鍵關閉...
pause >nul

