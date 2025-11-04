@echo off
chcp 65001 >nul
echo ========================================
echo 修复 GRADLE_USER_HOME 并构建项目
echo ========================================
echo.

REM 设置正确的 GRADLE_USER_HOME
set GRADLE_USER_HOME=%USERPROFILE%\.gradle
echo GRADLE_USER_HOME 已设置为: %GRADLE_USER_HOME%
echo.

REM 停止现有的 Gradle Daemon
echo 停止 Gradle Daemon...
call gradlew.bat --stop
echo.

REM 清理并构建
echo 开始清理和构建...
call gradlew.bat clean assembleDebug --no-daemon --stacktrace

echo.
echo ========================================
echo 构建完成！
echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
echo ========================================
pause


