@echo off
chcp 65001 >nul
echo ========================================
echo 彻底修复 Gradle 构建问题
echo ========================================
echo.

echo [1/5] 停止所有 Gradle Daemon...
call gradlew.bat --stop
if exist gradlew.bat (
    gradlew.bat --stop 2>nul
)
timeout /t 2 >nul

echo.
echo [2/5] 清理项目构建缓存...
if exist "build" rmdir /s /q "build"
if exist "app\build" rmdir /s /q "app\build"
if exist ".gradle" rmdir /s /q ".gradle"
echo 项目缓存已清理

echo.
echo [3/5] 清理 Gradle 用户缓存...
if exist "%USERPROFILE%\.gradle\caches" (
    echo 删除: %USERPROFILE%\.gradle\caches
    rmdir /s /q "%USERPROFILE%\.gradle\caches"
)
echo Gradle 用户缓存已清理

echo.
echo [4/5] 清理 Gradle daemon...
if exist "%USERPROFILE%\.gradle\daemon" (
    echo 删除: %USERPROFILE%\.gradle\daemon
    rmdir /s /q "%USERPROFILE%\.gradle\daemon"
)
echo Daemon 已清理

echo.
echo [5/5] 检查 gradle.properties 配置...
findstr /C:"android.enableJdkImageTransform=false" gradle.properties >nul
if %errorlevel% equ 0 (
    echo ✓ JDK Transform 已禁用
) else (
    echo ✗ 配置可能有问题
)

findstr /C:"org.gradle.configuration-cache=false" gradle.properties >nul
if %errorlevel% equ 0 (
    echo ✓ Configuration Cache 已禁用
) else (
    echo ✗ 配置可能有问题
)

echo.
echo ========================================
echo 清理完成！
echo ========================================
echo.
echo 现在请执行以下操作：
echo.
echo 在 Android Studio 中：
echo 1. File ^>^> Invalidate Caches... ^>^> Invalidate and Restart
echo 2. 等待 Android Studio 重启
echo 3. File ^>^> Sync Project with Gradle Files
echo 4. Build ^>^> Rebuild Project
echo.
echo 或者在命令行中：
echo gradlew clean assembleDebug
echo.
pause

