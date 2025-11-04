@echo off
chcp 65001 >nul
echo ========================================
echo 使用干净环境构建项目
echo ========================================
echo.

echo 正在构建，这可能需要几分钟...
echo.

REM 停止现有的 daemon
call gradlew.bat --stop 2>nul

REM 使用 --no-daemon 和 --no-build-cache 确保干净构建
call gradlew.bat clean --no-daemon --no-build-cache

echo.
echo 清理完成，开始构建...
echo.

REM 构建项目
call gradlew.bat assembleDebug --no-daemon --no-build-cache --stacktrace

echo.
if %errorlevel% equ 0 (
    echo ========================================
    echo ✓ 构建成功！
    echo ========================================
    echo.
    echo APK 位置:
    echo app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ========================================
    echo ✗ 构建失败
    echo ========================================
    echo.
    echo 请查看上方的错误信息
    echo 或运行：彻底修复构建.bat
)

echo.
pause

