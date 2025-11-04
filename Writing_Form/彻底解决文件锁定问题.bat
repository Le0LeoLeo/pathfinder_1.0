@echo off
chcp 65001 >nul
echo ========================================
echo 彻底解决 Gradle 文件锁定问题
echo ========================================
echo.

REM 设置正确的 GRADLE_USER_HOME
set GRADLE_USER_HOME=%USERPROFILE%\.gradle
echo GRADLE_USER_HOME 已设置为: %GRADLE_USER_HOME%
echo.

REM 停止所有 Gradle 进程
echo 停止所有 Gradle Daemon 进程...
call gradlew.bat --stop
echo.

REM 等待进程完全停止
echo 等待进程停止...
timeout /t 3 /nobreak >nul

REM 强制删除所有 Gradle 缓存
echo 删除 Gradle 缓存...
if exist "%USERPROFILE%\.gradle" (
    rmdir /s /q "%USERPROFILE%\.gradle" 2>nul
    echo 已删除用户级缓存
)

if exist "C:\gradle-7.5-extracted" (
    rmdir /s /q "C:\gradle-7.5-extracted" 2>nul
    echo 已删除特殊缓存目录
)

if exist ".gradle" (
    rmdir /s /q ".gradle" 2>nul
    echo 已删除项目级缓存
)

if exist "build" (
    rmdir /s /q "build" 2>nul
    echo 已删除项目构建目录
)

if exist "app\build" (
    rmdir /s /q "app\build" 2>nul
    echo 已删除 app 构建目录
)

echo.
echo 缓存清理完成！
echo.

REM 重新创建 .gradle 目录
mkdir "%USERPROFILE%\.gradle" 2>nul

REM 使用离线模式构建（避免网络问题）
echo 开始离线构建...
call gradlew.bat assembleDebug --offline --no-daemon --stacktrace

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo 离线构建失败，尝试在线构建...
    call gradlew.bat assembleDebug --no-daemon --stacktrace
)

echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo 构建成功！
    echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo 构建失败，请检查错误信息
)
echo ========================================
pause
