@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   修復 AndroidManifest 注册問題
echo ==========================================
echo.
echo 問題: DataManagementActivity 未在 Manifest 中注册
echo 錯誤: ActivityNotFoundException
echo.
echo 修復內容:
echo   ✅ 在 AndroidManifest.xml 中添加 DataManagementActivity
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
    echo   1. 打開應用 → 進入"履歷"
    echo   2. 點擊"目前資料檢視"按鈕
    echo   3. ✅ 應該正常打開資料管理頁面！
    echo   4. 查看所有已保存的數據
    echo.
) else (
    echo.
    echo ❌ 安裝失敗
    echo 請檢查設備連接
    echo.
)

pause


