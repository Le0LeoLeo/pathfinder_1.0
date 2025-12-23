@echo off
chcp 65001 >nul
echo ========================================
echo   APEX Guide - 編譯並安裝到手機
echo ========================================
echo.
echo 正在編譯 Debug 版本...
call gradlew assembleDebug
echo.
echo 正在安裝到手機...
call gradlew installDebug
echo.
echo ========================================
echo   安裝完成！
echo ========================================
echo.
pause


















