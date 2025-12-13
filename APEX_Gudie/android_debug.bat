@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM ============================================
REM Android 開發調試腳本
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

REM Logcat 過濾級別（V=Verbose, D=Debug, I=Info, W=Warning, E=Error）
set LOG_LEVEL=D

REM ==================================================

echo.
echo ========================================
echo   Android 開發調試腳本
echo ========================================
echo.
echo 包名: %PACKAGE_NAME%
echo APK: %APK_PATH%
echo 主活動: %MAIN_ACTIVITY%
echo.
echo ========================================
echo.

REM ==================== 步驟 1: 檢查 ADB ====================
echo [步驟 1/6] 檢查 ADB 工具...
where adb >nul 2>&1
if %errorlevel% neq 0 (
    echo [錯誤] 找不到 ADB 工具！
    echo 請確保 Android SDK 已安裝，並將 platform-tools 加入系統 PATH。
    echo.
    pause
    exit /b 1
)
echo [✓] ADB 工具已就緒
echo.

REM ==================== 步驟 2: 檢查設備連接 ====================
echo [步驟 2/6] 檢查 Android 設備連接...
adb devices | findstr /r "device$" >nul
if %errorlevel% neq 0 (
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

echo [✓] 設備已連接
echo.
echo 連接的設備：
adb devices
echo.

REM ==================== 步驟 3: 檢查 APK 文件 ====================
echo [步驟 3/6] 檢查 APK 文件...
if not exist "%APK_PATH%" (
    echo [錯誤] 找不到 APK 文件：%APK_PATH%
    echo.
    echo 請確保：
    echo   1. APK 文件路徑正確
    echo   2. 已編譯生成 APK 文件
    echo.
    pause
    exit /b 1
)
echo [✓] APK 文件存在：%APK_PATH%
echo.

REM ==================== 步驟 4: 卸載舊版本 ====================
if "%UNINSTALL_OLD%"=="1" (
    echo [步驟 4/6] 卸載舊版本應用...
    
    REM 檢查應用是否已安裝
    adb shell pm list packages | findstr "%PACKAGE_NAME%" >nul
    if %errorlevel% equ 0 (
        echo 正在卸載 %PACKAGE_NAME%...
        adb uninstall %PACKAGE_NAME%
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
    echo [步驟 4/6] 跳過卸載舊版本（配置為覆蓋安裝）
    echo.
)

REM ==================== 步驟 5: 安裝 APK ====================
echo [步驟 5/6] 安裝 APK...
if "%UNINSTALL_OLD%"=="1" (
    REM 全新安裝
    adb install "%APK_PATH%"
) else (
    REM 覆蓋安裝（保留數據）
    adb install -r "%APK_PATH%"
)

if %errorlevel% neq 0 (
    echo [錯誤] APK 安裝失敗！
    echo.
    echo 可能的原因：
    echo   1. APK 簽名不匹配（需要先卸載舊版本）
    echo   2. 設備存儲空間不足
    echo   3. APK 文件損壞
    echo   4. 設備架構不兼容
    echo.
    pause
    exit /b 1
)
echo [✓] APK 安裝成功
echo.

REM ==================== 步驟 6: 啟動應用 ====================
echo [步驟 6/6] 啟動應用...
adb shell am start -n %PACKAGE_NAME%/%MAIN_ACTIVITY%
if %errorlevel% neq 0 (
    echo [錯誤] 應用啟動失敗！
    echo.
    echo 請檢查 MainActivity 類名是否正確：%MAIN_ACTIVITY%
    echo.
    pause
    exit /b 1
)
echo [✓] 應用已啟動
echo.

REM ==================== 步驟 7: 清除並開始抓取 Log ====================
echo ========================================
echo   開始抓取 Logcat
echo ========================================
echo.
echo 清除舊的 Logcat 緩存...
adb logcat -c
echo [✓] Logcat 已清除
echo.
echo 開始監控應用日誌（按 Ctrl+C 停止）...
echo 包名: %PACKAGE_NAME%
echo 日誌級別: %LOG_LEVEL% 及以上
echo.
echo ----------------------------------------
echo.

REM 抓取指定包名的日誌
adb logcat | findstr "%PACKAGE_NAME%"

REM 如果上面的命令被中斷，顯示結束訊息
echo.
echo ========================================
echo   調試會話已結束
echo ========================================
echo.
pause

