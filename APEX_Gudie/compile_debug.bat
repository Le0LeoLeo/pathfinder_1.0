@echo off
chcp 65001 >nul 2>&1
cd /d "D:\pathfinder_1.0\主介面"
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

