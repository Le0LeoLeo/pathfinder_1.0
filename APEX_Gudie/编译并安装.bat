@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo   编译并安装 APK
echo ========================================
echo.

REM 设置 Android SDK 环境变量
set ANDROID_HOME=C:\Users\acer\AppData\Local\Android\Sdk
set ANDROID_SDK_ROOT=C:\Users\acer\AppData\Local\Android\Sdk

echo [1/3] 检查 Android SDK...
if not exist "%ANDROID_HOME%" (
    echo [错误] SDK 路径不存在: %ANDROID_HOME%
    pause
    exit /b 1
)
echo [✓] SDK 路径: %ANDROID_HOME%
echo.

echo [2/3] 编译 APK...
call gradlew.bat assembleDebug
if %errorlevel% neq 0 (
    echo [错误] 编译失败！
    pause
    exit /b 1
)
echo [✓] 编译成功
echo.

echo [3/3] 检查设备并安装...
adb devices | findstr /r "device$" >nul
if %errorlevel% neq 0 (
    echo [警告] 未检测到设备，跳过安装
    pause
    exit /b 0
)

echo [安装 APK...]
adb install -r app\build\outputs\apk\debug\app-debug.apk
if %errorlevel% neq 0 (
    echo [错误] 安装失败！
    pause
    exit /b 1
)
echo [✓] 安装成功
echo.

echo [启动应用...]
adb shell am force-stop com.youthcareerguide.app
adb shell am start -n com.youthcareerguide.app/.NewUIMainActivity
echo [✓] 应用已启动
echo.

echo ========================================
echo   完成！
echo ========================================
pause

