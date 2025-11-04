@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   修复資料檢視功能
echo ==========================================
echo.
echo 問題: 點擊"目前資料檢視"按鈕無法使用
echo 原因: Activity 期望接收參數但未傳遞
echo.
echo 修復內容:
echo   1. DataManagementActivity 支持兩種模式
echo   2. 默認模式：顯示所有已保存的數據
echo   3. 編輯模式：顯示單個文件的提取數據
echo   4. 按類型分組顯示（證書、獎狀、義工、成績）
echo.
echo ==========================================
echo.

echo [步驟 1/3] 編譯 APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗！
    pause
    exit /b 1
)

echo.
echo [步驟 2/3] 卸載舊版本...
adb uninstall com.youthcareerguide.app 2>nul

echo.
echo [步驟 3/3] 安裝新版本...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   ✅ 修復完成並安裝成功！
    echo ==========================================
    echo.
    echo 📱 測試步驟:
    echo   1. 打開應用
    echo   2. 進入"履歷"功能
    echo   3. 點擊"目前資料檢視"按鈕
    echo   4. 應該顯示所有已保存的數據！
    echo.
    echo 📊 顯示內容:
    echo   • 數據統計（證書、獎狀、義工、成績）
    echo   • 按類型分組的詳細列表
    echo   • 如果沒有數據，顯示提示信息
    echo.
) else (
    echo.
    echo ❌ 安裝失敗
    echo 請檢查設備連接
    echo.
)

pause


