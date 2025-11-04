@echo off
chcp 65001 >nul
echo ========================================
echo 终极解决方案：绕过所有缓存问题
echo ========================================
echo.

REM 设置环境变量
set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set GRADLE_OPTS=-Dorg.gradle.daemon=false -Dorg.gradle.parallel=false

echo 环境变量已设置
echo GRADLE_USER_HOME: %GRADLE_USER_HOME%
echo GRADLE_OPTS: %GRADLE_OPTS%
echo.

REM 停止所有进程
echo 停止所有相关进程...
taskkill /f /im java.exe 2>nul
taskkill /f /im gradle.exe 2>nul
echo.

REM 等待
timeout /t 3 /nobreak >nul

REM 删除缓存
echo 清理缓存...
if exist "%USERPROFILE%\.gradle" rmdir /s /q "%USERPROFILE%\.gradle" 2>nul
if exist "C:\gradle-7.5-extracted" rmdir /s /q "C:\gradle-7.5-extracted" 2>nul
if exist ".gradle" rmdir /s /q ".gradle" 2>nul
if exist "build" rmdir /s /q "build" 2>nul
if exist "app\build" rmdir /s /q "app\build" 2>nul
echo 缓存清理完成
echo.

REM 重新创建目录
mkdir "%USERPROFILE%\.gradle" 2>nul

REM 尝试构建
echo 开始构建...
call gradlew.bat assembleDebug --no-daemon --no-build-cache --offline --stacktrace

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo 离线构建失败，尝试在线构建...
    call gradlew.bat assembleDebug --no-daemon --no-build-cache --stacktrace
)

echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo ✅ 构建成功！
    echo 📱 APK 位置: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ❌ 构建失败
    echo.
    echo 💡 建议解决方案：
    echo 1. 临时关闭杀毒软件
    echo 2. 以管理员身份运行此脚本
    echo 3. 检查磁盘空间是否充足
    echo 4. 重启电脑后重试
)
echo ========================================
pause
