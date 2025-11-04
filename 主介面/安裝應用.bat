@echo off
chcp 65001 > nul
cls

echo ========================================
echo 📱 安裝應用到設備
echo ========================================
echo.
echo 正在安裝 app-debug.apk...
echo.

adb install -r app\build\outputs\apk\debug\app-debug.apk

echo.
echo ========================================
echo 安裝完成！
echo ========================================
echo.
pause

