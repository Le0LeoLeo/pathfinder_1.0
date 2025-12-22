@echo off
chcp 65001 >nul
echo ========================================
echo   APEX Guide - 清理後重新編譯
echo ========================================
echo.
echo 正在清理舊的編譯文件...
call gradlew clean
echo.
echo 正在重新同步依賴...
call gradlew --refresh-dependencies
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
