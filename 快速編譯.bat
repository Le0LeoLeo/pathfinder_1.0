@echo off
chcp 65001 >nul
echo ========================================
echo   APEX Guide - 快速編譯
echo ========================================
echo.
echo 正在編譯 Debug 版本...
call gradlew assembleDebug
echo.
echo ========================================
echo   編譯完成！
echo ========================================
echo.
echo APK 位置：app\build\outputs\apk\debug\app-debug.apk
echo.
pause


















