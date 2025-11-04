@echo off
echo ========================================
echo 清理 Gradle 和 Android 构建缓存
echo ========================================
echo.

echo [1/4] 清理项目构建缓存...
if exist "build" (
    rmdir /s /q "build"
    echo 已删除 build 文件夹
) else (
    echo build 文件夹不存在
)

if exist "app\build" (
    rmdir /s /q "app\build"
    echo 已删除 app\build 文件夹
) else (
    echo app\build 文件夹不存在
)

echo.
echo [2/4] 清理 .gradle 缓存...
if exist ".gradle" (
    rmdir /s /q ".gradle"
    echo 已删除 .gradle 文件夹
) else (
    echo .gradle 文件夹不存在
)

echo.
echo [3/4] 清理 Gradle 用户缓存...
echo 位置: %USERPROFILE%\.gradle\caches
if exist "%USERPROFILE%\.gradle\caches" (
    rmdir /s /q "%USERPROFILE%\.gradle\caches"
    echo 已删除 Gradle 用户缓存
) else (
    echo Gradle 用户缓存不存在
)

echo.
echo [4/4] 清理 Android Studio 构建缓存...
if exist "%USERPROFILE%\.android\build-cache" (
    rmdir /s /q "%USERPROFILE%\.android\build-cache"
    echo 已删除 Android 构建缓存
) else (
    echo Android 构建缓存不存在
)

echo.
echo ========================================
echo 缓存清理完成！
echo ========================================
echo.
echo 请在 Android Studio 中执行以下操作：
echo 1. File -^> Invalidate Caches...
echo 2. 选择 "Invalidate and Restart"
echo 3. 等待 Android Studio 重启
echo 4. 点击 "Sync Project with Gradle Files"
echo.
pause

