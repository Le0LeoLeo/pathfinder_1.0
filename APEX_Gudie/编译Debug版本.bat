@echo off
REM ============================================
REM 编译 Debug 版本 - 支持中文路径
REM ============================================
chcp 65001 >nul 2>&1
setlocal enabledelayedexpansion

REM 切换到脚本所在目录
cd /d "%~dp0"

echo.
echo ========================================
echo   开始编译 Debug 版本
echo ========================================
echo.
echo 当前目录: %CD%
echo.

REM 检查 gradlew.bat 是否存在
if not exist "gradlew.bat" (
    echo [错误] 找不到 gradlew.bat 文件！
    echo 请确保在项目根目录运行此脚本。
    pause
    exit /b 1
)

echo [步骤 1/2] 清理之前的构建...
call gradlew.bat clean >nul 2>&1

echo [步骤 2/2] 编译 Debug APK...
call gradlew.bat assembleDebug --stacktrace

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   ✅ 编译成功！
    echo ========================================
    echo.
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        for %%A in ("app\build\outputs\apk\debug\app-debug.apk") do (
            set size=%%~zA
            set /a sizeMB=!size! / 1048576
        )
        echo APK 位置: %CD%\app\build\outputs\apk\debug\app-debug.apk
        echo APK 大小: !sizeMB! MB
    )
    echo.
) else (
    echo.
    echo ========================================
    echo   ❌ 编译失败
    echo ========================================
    echo.
    echo 请查看上面的错误信息。
    echo.
    echo 如果遇到路径相关错误，建议：
    echo   1. 将项目目录重命名为英文（如：主介面 -> MainInterface）
    echo   2. 或使用短路径名运行
    echo.
)

pause

