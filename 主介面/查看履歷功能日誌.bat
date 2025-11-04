@echo off
chcp 65001 >nul
echo ========================================
echo 履歷功能日誌監控工具
echo ========================================
echo.
echo 請在應用中使用履歷功能，此窗口將顯示相關日誌...
echo.
echo 監控以下內容:
echo - 履歷創建/編輯
echo - 數據上傳/保存
echo - ViewModel 狀態
echo - Repository 操作
echo - 數據庫操作
echo - 錯誤和異常
echo.
echo 按 Ctrl+C 停止監控
echo ========================================
echo.

%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat | findstr /I "Resume ViewModel Repository Room Database Exception Error FATAL"

pause

