@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   快速重新编译（不清理）
echo ==========================================
echo.

call gradlew.bat assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   编译成功！
    echo ==========================================
    echo.
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        echo APK 已生成: app\build\outputs\apk\debug\app-debug.apk
        echo.
        echo 如果手机已连接，运行以下命令安装:
        echo adb install -r app\build\outputs\apk\debug\app-debug.apk
        echo.
        
        REM 自动尝试安装
        echo 尝试自动安装...
        adb install -r "app\build\outputs\apk\debug\app-debug.apk" 2>nul
        if %ERRORLEVEL% EQU 0 (
            echo.
            echo ✅ 安装成功！
            echo 请打开应用查看 AI 助手功能
        ) else (
            echo.
            echo ⚠️ 自动安装失败
            echo 请手动安装 APK 或检查设备连接
        )
    )
) else (
    echo.
    echo ==========================================
    echo   编译失败
    echo ==========================================
)

echo.
pause


