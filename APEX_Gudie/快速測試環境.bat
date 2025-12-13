@echo off
chcp 65001 >nul
title 快速測試環境

echo.
echo ==========================================
echo    🔍 快速測試環境
echo ==========================================
echo.

REM 1. 檢查 Python
echo [1/4] 檢查 Python...
python --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Python 未安裝
    echo 💡 請從 https://www.python.org/downloads/ 下載安裝
    set PYTHON_OK=0
) else (
    python --version
    echo ✅ Python 已安裝
    set PYTHON_OK=1
)
echo.

REM 2. 檢查 ADB
echo [2/4] 檢查 ADB...
adb version >nul 2>&1
if errorlevel 1 (
    echo ❌ ADB 未安裝或不在 PATH 中
    echo 💡 請安裝 Android SDK Platform-tools
    set ADB_OK=0
) else (
    adb version | findstr "Android"
    echo ✅ ADB 已安裝
    set ADB_OK=1
)
echo.

REM 3. 檢查設備
echo [3/4] 檢查設備連接...
adb devices >nul 2>&1
if errorlevel 1 (
    echo ❌ 無法檢查設備
    set DEVICE_OK=0
) else (
    adb devices | findstr "device" | findstr /v "List"
    if errorlevel 1 (
        echo ❌ 未檢測到設備
        echo 💡 請檢查:
        echo    - USB 連接
        echo    - 手機已開啟 USB 調試
        echo    - 已授權此電腦
        set DEVICE_OK=0
    ) else (
        echo ✅ 設備已連接
        set DEVICE_OK=1
    )
)
echo.

REM 4. 檢查 APK
echo [4/4] 檢查 APK 文件...
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo ✅ APK 文件存在
    for %%A in ("app\build\outputs\apk\debug\app-debug.apk") do (
        set size=%%~zA
        set /a sizeMB=!size! / 1048576
    )
    echo    路徑: app\build\outputs\apk\debug\app-debug.apk
    set APK_OK=1
) else (
    echo ❌ APK 文件不存在
    echo 💡 請先編譯 APK
    set APK_OK=0
)
echo.

REM 總結
echo ==========================================
echo    📊 測試結果總結
echo ==========================================
echo.

if "%PYTHON_OK%"=="1" (
    echo ✅ Python
) else (
    echo ❌ Python
)

if "%ADB_OK%"=="1" (
    echo ✅ ADB
) else (
    echo ❌ ADB
)

if "%DEVICE_OK%"=="1" (
    echo ✅ 設備
) else (
    echo ❌ 設備
)

if "%APK_OK%"=="1" (
    echo ✅ APK
) else (
    echo ❌ APK
)

echo.

if "%PYTHON_OK%%ADB_OK%%DEVICE_OK%%APK_OK%"=="1111" (
    echo ==========================================
    echo    🎉 所有檢查通過！
    echo    可以開始調試了！
    echo ==========================================
    echo.
    echo 💡 執行以下命令開始調試:
    echo    python android_debug.py
    echo.
    echo 💡 或者雙擊執行:
    echo    🎯 一鍵調試.bat
) else (
    echo ==========================================
    echo    ⚠️ 有些檢查未通過
    echo    請先解決上述問題
    echo ==========================================
)

echo.
pause

