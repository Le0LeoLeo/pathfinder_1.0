@echo off
chcp 65001 >nul 2>&1
REM 获取短路径名以避免中文路径问题
for %%I in ("%~dp0.") do set SHORT_PATH=%%~sI
cd /d "%SHORT_PATH%"
echo 当前工作目录: %CD%
echo 开始编译 Debug 版本...
call gradlew.bat assembleDebug --stacktrace
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo 编译成功！
    echo ========================================
    echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo.
    echo ========================================
    echo 编译失败，请查看上面的错误信息
    echo ========================================
)
pause

