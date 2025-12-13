@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   开始编译 Android 项目
echo ==========================================
echo.

call gradlew.bat :app:compileDebugKotlin

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Kotlin 编译成功！
    echo.
    echo 继续完整编译...
    call gradlew.bat assembleDebug
    
    if %ERRORLEVEL% EQU 0 (
        echo.
        echo ==========================================
        echo   编译完全成功！
        echo ==========================================
        echo.
        if exist "app\build\outputs\apk\debug\app-debug.apk" (
            echo APK 已生成: app\build\outputs\apk\debug\app-debug.apk
        )
    ) else (
        echo.
        echo [ERROR] 完整编译失败
    )
) else (
    echo.
    echo [ERROR] Kotlin 编译失败，请查看上方错误
)

echo.
pause


