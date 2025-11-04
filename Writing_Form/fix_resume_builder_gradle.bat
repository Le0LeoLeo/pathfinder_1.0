@echo off
chcp 65001 >nul
echo ========================================
echo 修复 Resume Builder 项目构建问题
echo ========================================
echo.

echo [1/4] 停止所有 Gradle 进程...
call gradlew.bat --stop 2>nul
taskkill /F /IM java.exe /T 2>nul

echo.
echo [2/4] 删除损坏的 Gradle 缓存文件...
echo 删除 sdk-common 缓存...
if exist "%USERPROFILE%\.gradle\caches\modules-2\files-2.1\com.android.tools\sdk-common" rmdir /s /q "%USERPROFILE%\.gradle\caches\modules-2\files-2.1\com.android.tools\sdk-common"

echo 删除 transforms 缓存...
if exist "%USERPROFILE%\.gradle\caches\transforms-3" rmdir /s /q "%USERPROFILE%\.gradle\caches\transforms-3"

echo 删除 jars 缓存...
if exist "%USERPROFILE%\.gradle\caches\jars-9" rmdir /s /q "%USERPROFILE%\.gradle\caches\jars-9"

echo.
echo [3/4] 删除项目构建目录...
if exist "app\build" rmdir /s /q "app\build"
if exist "build" rmdir /s /q "build"
if exist ".gradle" rmdir /s /q ".gradle"

echo.
echo [4/4] 重新构建项目...
call gradlew.bat clean assembleDebug --no-daemon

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
    echo 建议: 尝试完全删除 Gradle 缓存
    echo 运行: rmdir /s /q "%USERPROFILE%\.gradle\caches"
)

echo.
pause

