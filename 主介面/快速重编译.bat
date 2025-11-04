@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   快速重新编译
echo ==========================================
echo.

call gradlew.bat :app:assembleDebug --no-daemon

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   编译成功！
    echo ==========================================
    echo.
    
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
        echo.
        
        REM 尝试自动安装
        echo 正在检查设备连接...
        adb devices | find "device" >nul
        if %ERRORLEVEL% EQU 0 (
            echo 正在安装到设备...
            adb install -r "app\build\outputs\apk\debug\app-debug.apk"
            
            if %ERRORLEVEL% EQU 0 (
                echo.
                echo ✅ 安装成功！请打开应用测试
            ) else (
                echo.
                echo ⚠️  自动安装失败，请手动安装 APK
            )
        ) else (
            echo.
            echo ⚠️  未检测到设备，请手动安装 APK
        )
    )
) else (
    echo.
    echo ==========================================
    echo   编译失败！
    echo ==========================================
)

echo.
pause


