@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo   Build and Install APK
echo ========================================
echo.

REM Set Android SDK environment variables
set ANDROID_HOME=C:\Users\acer\AppData\Local\Android\Sdk
set ANDROID_SDK_ROOT=C:\Users\acer\AppData\Local\Android\Sdk

echo [1/3] Checking Android SDK...
if not exist "%ANDROID_HOME%" (
    echo [ERROR] SDK path not found: %ANDROID_HOME%
    pause
    exit /b 1
)
echo [OK] SDK path: %ANDROID_HOME%
echo.

echo [2/3] Building APK...
call gradlew.bat assembleDebug
if %errorlevel% neq 0 (
    echo [ERROR] Build failed!
    pause
    exit /b 1
)
echo [OK] Build successful
echo.

echo [3/3] Checking device and installing...
adb devices | findstr /r "device$" >nul
if %errorlevel% neq 0 (
    echo [WARNING] No device detected, skipping installation
    pause
    exit /b 0
)

echo [Installing APK...]
adb install -r app\build\outputs\apk\debug\app-debug.apk
if %errorlevel% neq 0 (
    echo [ERROR] Installation failed!
    pause
    exit /b 1
)
echo [OK] Installation successful
echo.

echo [Starting app...]
adb shell am force-stop com.youthcareerguide.app
adb shell am start -n com.youthcareerguide.app/.NewUIMainActivity
echo [OK] App started
echo.

echo ========================================
echo   Complete!
echo ========================================
pause

