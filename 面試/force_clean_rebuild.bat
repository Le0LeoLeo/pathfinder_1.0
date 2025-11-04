@echo off
chcp 65001 >nul
echo ========================================
echo 强制清理并重建项目
echo ========================================
echo.

echo [1/5] 停止所有 Gradle 进程...
taskkill /F /IM java.exe /T 2>nul
call gradlew.bat --stop 2>nul

echo.
echo [2/5] 删除项目构建目录...
if exist "app\build" rmdir /s /q "app\build"
if exist "build" rmdir /s /q "build"
if exist ".gradle" rmdir /s /q ".gradle"

echo.
echo [3/5] 清理 Gradle 缓存...
if exist "%USERPROFILE%\.gradle\caches\transforms-3" rmdir /s /q "%USERPROFILE%\.gradle\caches\transforms-3"
if exist "%USERPROFILE%\.gradle\caches\jars-9" rmdir /s /q "%USERPROFILE%\.gradle\caches\jars-9"
if exist "%USERPROFILE%\.gradle\caches\modules-2" rmdir /s /q "%USERPROFILE%\.gradle\caches\modules-2"

echo.
echo [4/5] 等待 3 秒...
timeout /t 3 /nobreak >nul

echo.
echo [5/5] 重新构建项目 (使用 --no-daemon 模式)...
call gradlew.bat clean assembleDebug --no-daemon --stacktrace

echo.
if %ERRORLEVEL% EQU 0 (
    echo ========================================
    echo ✅ 构建成功！
    echo ========================================
    echo.
    echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ========================================
    echo ❌ 构建失败！
    echo ========================================
    echo.
    echo 请检查上面的错误信息
)

echo.
pause






