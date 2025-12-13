@echo off
chcp 65001 >nul
echo ========================================
echo 履歷模板數據庫查詢工具
echo ========================================
echo.
echo 正在查詢數據庫中的模板...
echo.

REM 查詢模板表
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe shell "su 0 sqlite3 /data/data/com.youthcareerguide.app/databases/resume_database 'SELECT id, name, description, category FROM resume_templates;'" 2>nul

if %errorlevel% neq 0 (
    echo.
    echo ⚠️ 無法查詢數據庫（設備可能未root）
    echo.
    echo 嘗試查看應用日誌中的模板信息...
    echo.
    %LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -d | findstr /I "Template 模板" | findstr /V "Choreographer"
)

echo.
echo ========================================
echo 查詢完成
echo ========================================
pause

