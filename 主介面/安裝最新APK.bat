@echo off
chcp 65001 >nul
echo ========================================
echo   安裝最新構建的 APK
echo ========================================
echo.

REM 嘗試多個可能的 ADB 路徑
set ADB_PATH=""

if exist "C:\Users\user\AppData\Local\Android\Sdk\platform-tools\adb.exe" (
    set ADB_PATH="C:\Users\user\AppData\Local\Android\Sdk\platform-tools\adb.exe"
)

if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    set ADB_PATH="%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
)

if exist "%ANDROID_HOME%\platform-tools\adb.exe" (
    set ADB_PATH="%ANDROID_HOME%\platform-tools\adb.exe"
)

if %ADB_PATH%=="" (
    echo ❌ 找不到 ADB 工具
    echo.
    echo 請確保：
    echo   1. 已安裝 Android SDK
    echo   2. ADB 路徑正確
    echo.
    echo 您可以手動安裝 APK：
    echo   位置: app\build\outputs\apk\debug\app-debug.apk
    echo.
    pause
    exit /b 1
)

echo 📱 正在安裝 APK...
echo.

%ADB_PATH% install -r app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ✅ 安裝成功！
    echo.
    echo 下一步：
    echo   1. 執行 "查看大學詳情日誌.bat" 開始監聽日誌
    echo   2. 打開應用程式
    echo   3. 點擊任一大學卡片
    echo   4. 查看日誌輸出
) else (
    echo.
    echo ❌ 安裝失敗
    echo.
    echo 請檢查：
    echo   1. 設備是否已連接
    echo   2. USB 調試是否已啟用
    echo   3. 是否已授權此電腦
)

echo.
pause

