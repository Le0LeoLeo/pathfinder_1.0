@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo 履歷模板功能完整測試
echo ========================================
echo.

REM 清除日誌
echo [1/5] 清除舊日誌...
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -c
echo     ✅ 完成
echo.

REM 啟動應用
echo [2/5] 啟動應用主界面...
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe shell am start -n com.youthcareerguide.app/.MainActivity >nul 2>&1
timeout /t 3 /nobreak >nul
echo     ✅ 應用已啟動
echo.

REM 檢查模板初始化
echo [3/5] 檢查模板初始化日誌...
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -d | findstr /I "模板 Template initialization" | findstr /V "Choreographer" >temp1.txt
if exist temp1.txt (
    type temp1.txt
    del temp1.txt
)
echo     ✅ 完成
echo.

REM 啟動履歷功能
echo [4/5] 啟動履歷功能...
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe shell am start -n com.youthcareerguide.app/.ui.resume.NewResumeActivity >nul 2>&1
timeout /t 2 /nobreak >nul
echo     ✅ 履歷功能已啟動
echo.

REM 等待並查看履歷相關日誌
echo [5/5] 查看履歷和模板相關日誌...
timeout /t 2 /nobreak >nul
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -d | findstr /I "Resume Template ViewModel Repository 模板" | findstr /V "Choreographer WindowManager InputMethodManager" >temp2.txt
if exist temp2.txt (
    type temp2.txt
    del temp2.txt
) else (
    echo     沒有發現相關日誌
)
echo.

echo ========================================
echo 測試說明:
echo ========================================
echo.
echo 1. 應用已啟動，履歷功能已開啟
echo 2. 請在設備上：
echo    a. 點擊「生成履歷」按鈕
echo    b. 應該會看到模板選擇界面
echo    c. 檢查是否顯示「簡約」和「專業」兩個模板
echo.
echo 3. 如果看不到模板，請按任意鍵查看詳細日誌
echo ========================================
echo.
pause

echo.
echo ========================================
echo 查看詳細調試日誌:
echo ========================================
echo.
%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe logcat -d -s YouthCareerGuideApp:D ResumeTemplateViewModel:D ResumeTemplateRepository:D

echo.
echo ========================================
pause

