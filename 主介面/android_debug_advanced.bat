@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM ============================================
REM Android 開發調試腳本（進階版）
REM ============================================

REM ==================== 配置變數 ====================
REM 請根據您的項目修改以下變數

REM 應用包名
set PACKAGE_NAME=com.interviewapp

REM APK 文件路徑（相對或絕對路徑）
set APK_PATH=app\build\outputs\apk\debug\app-debug.apk

REM MainActivity 的完整類名（通常是 .MainActivity）
set MAIN_ACTIVITY=.MainActivity

REM 是否在安裝前卸載舊版本（1=是, 0=否）
set UNINSTALL_OLD=1

REM Logcat 過濾級別（V=Verbose, D=Debug, I=Info, W=Warning, E=Error, F=Fatal）
set LOG_LEVEL=D

REM 自定義 TAG 過濾（用空格分隔多個 TAG，留空則不過濾）
REM 例如：set CUSTOM_TAGS=InterviewActivity BaiduAIService TTSService
set CUSTOM_TAGS=InterviewActivity BaiduAIService TTSService

REM 是否顯示時間戳（1=是, 0=否）
set SHOW_TIMESTAMP=1

REM 是否保存日誌到文件（1=是, 0=否）
set SAVE_LOG=1

REM 日誌文件保存路徑
set LOG_FILE=logs\debug_%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%%time:~6,2%.log
set LOG_FILE=%LOG_FILE: =0%

REM 是否在啟動後等待幾秒（給應用初始化時間）
set WAIT_SECONDS=2

REM ==================================================

echo.
echo ========================================
echo   Android 開發調試腳本（進階版）
echo ========================================
echo.
echo 包名: %PACKAGE_NAME%
echo APK: %APK_PATH%
echo 主活動: %MAIN_ACTIVITY%
echo 日誌級別: %LOG_LEVEL%
if not "%CUSTOM_TAGS%"=="" (
    echo 自定義 TAG: %CUSTOM_TAGS%
)
if "%SAVE_LOG%"=="1" (
    echo 日誌保存: %LOG_FILE%
)
echo.
echo ========================================
echo.

REM ==================== 步驟 1: 檢查 ADB ====================
echo [步驟 1/7] 檢查 ADB 工具...
where adb >nul 2>&1
if %errorlevel% neq 0 (
    echo [錯誤] 找不到 ADB 工具！
    echo 請確保 Android SDK 已安裝，並將 platform-tools 加入系統 PATH。
    echo.
    pause
    exit /b 1
)

REM 獲取 ADB 版本
for /f "tokens=5" %%v in ('adb version ^| findstr "Version"') do set ADB_VERSION=%%v
echo [✓] ADB 工具已就緒（版本: %ADB_VERSION%）
echo.

REM ==================== 步驟 2: 檢查設備連接 ====================
echo [步驟 2/7] 檢查 Android 設備連接...

REM 計算連接的設備數量
set DEVICE_COUNT=0
for /f "skip=1 tokens=1,2" %%a in ('adb devices') do (
    if "%%b"=="device" (
        set /a DEVICE_COUNT+=1
        set DEVICE_ID=%%a
    )
)

if %DEVICE_COUNT% equ 0 (
    echo [錯誤] 未檢測到 Android 設備！
    echo.
    echo 請確保：
    echo   1. 設備已通過 USB 連接或無線連接
    echo   2. 設備已開啟 USB 調試模式
    echo   3. 已授權此電腦進行調試
    echo.
    echo 當前連接的設備：
    adb devices
    echo.
    pause
    exit /b 1
)

echo [✓] 檢測到 %DEVICE_COUNT% 個設備
echo.
echo 連接的設備：
adb devices
echo.

REM 獲取設備信息
echo 設備詳細信息：
for /f "delims=" %%i in ('adb shell getprop ro.product.model') do set DEVICE_MODEL=%%i
for /f "delims=" %%i in ('adb shell getprop ro.build.version.release') do set ANDROID_VERSION=%%i
for /f "delims=" %%i in ('adb shell getprop ro.build.version.sdk') do set API_LEVEL=%%i
echo   型號: %DEVICE_MODEL%
echo   Android 版本: %ANDROID_VERSION% (API %API_LEVEL%)
echo.

REM ==================== 步驟 3: 檢查 APK 文件 ====================
echo [步驟 3/7] 檢查 APK 文件...
if not exist "%APK_PATH%" (
    echo [錯誤] 找不到 APK 文件：%APK_PATH%
    echo.
    echo 請確保：
    echo   1. APK 文件路徑正確
    echo   2. 已編譯生成 APK 文件
    echo.
    echo 提示：您可以執行以下命令編譯 APK：
    echo   gradlew assembleDebug
    echo.
    pause
    exit /b 1
)

REM 獲取 APK 文件大小
for %%F in ("%APK_PATH%") do set APK_SIZE=%%~zF
set /a APK_SIZE_MB=%APK_SIZE% / 1048576
echo [✓] APK 文件存在：%APK_PATH%
echo   文件大小: %APK_SIZE_MB% MB
echo.

REM ==================== 步驟 4: 卸載舊版本 ====================
if "%UNINSTALL_OLD%"=="1" (
    echo [步驟 4/7] 卸載舊版本應用...
    
    REM 檢查應用是否已安裝
    adb shell pm list packages | findstr "%PACKAGE_NAME%" >nul
    if %errorlevel% equ 0 (
        REM 獲取舊版本信息
        for /f "tokens=2 delims==" %%v in ('adb shell dumpsys package %PACKAGE_NAME% ^| findstr "versionName"') do (
            set OLD_VERSION=%%v
            goto :version_found
        )
        :version_found
        
        echo 檢測到舊版本: %OLD_VERSION%
        echo 正在卸載 %PACKAGE_NAME%...
        adb uninstall %PACKAGE_NAME% >nul 2>&1
        if %errorlevel% equ 0 (
            echo [✓] 舊版本已卸載
        ) else (
            echo [警告] 卸載失敗，但將繼續安裝
        )
    ) else (
        echo [✓] 未檢測到舊版本，跳過卸載
    )
    echo.
) else (
    echo [步驟 4/7] 跳過卸載舊版本（配置為覆蓋安裝）
    echo.
)

REM ==================== 步驟 5: 安裝 APK ====================
echo [步驟 5/7] 安裝 APK...
echo 正在安裝，請稍候...

if "%UNINSTALL_OLD%"=="1" (
    REM 全新安裝
    adb install "%APK_PATH%" 2>&1 | findstr /v "Performing"
) else (
    REM 覆蓋安裝（保留數據）
    adb install -r "%APK_PATH%" 2>&1 | findstr /v "Performing"
)

if %errorlevel% neq 0 (
    echo [錯誤] APK 安裝失敗！
    echo.
    echo 可能的原因：
    echo   1. APK 簽名不匹配（需要先卸載舊版本）
    echo   2. 設備存儲空間不足
    echo   3. APK 文件損壞
    echo   4. 設備架構不兼容（檢查 ABI）
    echo   5. 權限問題
    echo.
    pause
    exit /b 1
)
echo [✓] APK 安裝成功
echo.

REM ==================== 步驟 6: 啟動應用 ====================
echo [步驟 6/7] 啟動應用...
adb shell am start -n %PACKAGE_NAME%/%MAIN_ACTIVITY% >nul 2>&1
if %errorlevel% neq 0 (
    echo [錯誤] 應用啟動失敗！
    echo.
    echo 請檢查 MainActivity 類名是否正確：%MAIN_ACTIVITY%
    echo.
    echo 提示：您可以執行以下命令查看所有 Activity：
    echo   adb shell dumpsys package %PACKAGE_NAME% ^| findstr "Activity"
    echo.
    pause
    exit /b 1
)
echo [✓] 應用已啟動
echo.

REM 等待應用初始化
if %WAIT_SECONDS% gtr 0 (
    echo 等待 %WAIT_SECONDS% 秒讓應用初始化...
    timeout /t %WAIT_SECONDS% /nobreak >nul
    echo.
)

REM ==================== 步驟 7: 清除並開始抓取 Log ====================
echo [步驟 7/7] 準備 Logcat...
echo.
echo ========================================
echo   開始抓取 Logcat
echo ========================================
echo.
echo 清除舊的 Logcat 緩存...
adb logcat -c
echo [✓] Logcat 已清除
echo.

REM 創建日誌目錄
if "%SAVE_LOG%"=="1" (
    if not exist "logs" mkdir logs
    echo [✓] 日誌將保存到：%LOG_FILE%
    echo.
)

echo 開始監控應用日誌（按 Ctrl+C 停止）...
echo 包名: %PACKAGE_NAME%
echo 日誌級別: %LOG_LEVEL% 及以上
if not "%CUSTOM_TAGS%"=="" (
    echo 過濾 TAG: %CUSTOM_TAGS%
)
echo.
echo ----------------------------------------
echo.

REM 構建 Logcat 命令
set LOGCAT_CMD=adb logcat

REM 添加時間戳
if "%SHOW_TIMESTAMP%"=="1" (
    set LOGCAT_CMD=%LOGCAT_CMD% -v time
)

REM 添加 TAG 過濾
if not "%CUSTOM_TAGS%"=="" (
    set TAG_FILTER=
    for %%t in (%CUSTOM_TAGS%) do (
        set TAG_FILTER=!TAG_FILTER! -s %%t:%LOG_LEVEL%
    )
    set LOGCAT_CMD=%LOGCAT_CMD% !TAG_FILTER!
) else (
    REM 只過濾包名
    set LOGCAT_CMD=%LOGCAT_CMD% *:%LOG_LEVEL%
)

REM 執行 Logcat
if "%SAVE_LOG%"=="1" (
    REM 同時顯示和保存日誌
    if not "%CUSTOM_TAGS%"=="" (
        %LOGCAT_CMD% | tee %LOG_FILE%
    ) else (
        %LOGCAT_CMD% | findstr "%PACKAGE_NAME%" | tee %LOG_FILE%
    )
) else (
    REM 只顯示日誌
    if not "%CUSTOM_TAGS%"=="" (
        %LOGCAT_CMD%
    ) else (
        %LOGCAT_CMD% | findstr "%PACKAGE_NAME%"
    )
)

REM 如果上面的命令被中斷，顯示結束訊息
echo.
echo ========================================
echo   調試會話已結束
echo ========================================
if "%SAVE_LOG%"=="1" (
    echo.
    echo 日誌已保存到：%LOG_FILE%
)
echo.
pause

