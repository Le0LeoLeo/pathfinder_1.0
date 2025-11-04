@echo off
echo 正在构建面試App项目...
echo.

REM 检查Java版本
echo 检查Java版本:
java -version
echo.

REM 清理缓存
echo 清理Gradle缓存...
if exist "%USERPROFILE%\.gradle" (
    rmdir /s /q "%USERPROFILE%\.gradle\caches" 2>nul
    rmdir /s /q "%USERPROFILE%\.gradle\daemon" 2>nul
)

REM 清理项目缓存
if exist ".gradle" rmdir /s /q ".gradle" 2>nul
if exist "app\build" rmdir /s /q "app\build" 2>nul
if exist "build" rmdir /s /q "build" 2>nul

echo 缓存清理完成！
echo.

REM 尝试使用Android Studio的Gradle
echo 尝试使用Android Studio的Gradle...
set ANDROID_STUDIO_GRADLE="C:\Program Files\Android\Android Studio\gradle\gradle-7.5\bin\gradle.bat"

if exist %ANDROID_STUDIO_GRADLE% (
    echo 找到Android Studio Gradle，使用它来构建...
    %ANDROID_STUDIO_GRADLE% clean build
) else (
    echo 未找到Android Studio Gradle，请手动在Android Studio中打开项目
    echo.
    echo 手动构建步骤:
    echo 1. 打开Android Studio
    echo 2. 选择 "Open an existing project"
    echo 3. 选择当前项目目录: %CD%
    echo 4. 等待项目同步完成
    echo 5. 点击 "Build" -> "Make Project"
)

echo.
echo 构建完成！
pause
