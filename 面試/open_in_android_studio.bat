@echo off
echo 正在尝试在Android Studio中打开项目...
echo.

REM 检查Android Studio是否安装
set "ANDROID_STUDIO_PATH=C:\Program Files\Android\Android Studio\bin\studio64.exe"
set "ANDROID_STUDIO_PATH_X86=C:\Program Files (x86)\Android\Android Studio\bin\studio64.exe"

if exist "%ANDROID_STUDIO_PATH%" (
    echo 找到Android Studio，正在打开项目...
    start "" "%ANDROID_STUDIO_PATH%" "%CD%"
) else if exist "%ANDROID_STUDIO_PATH_X86%" (
    echo 找到Android Studio (x86)，正在打开项目...
    start "" "%ANDROID_STUDIO_PATH_X86%" "%CD%"
) else (
    echo 未找到Android Studio，请手动打开:
    echo 1. 启动Android Studio
    echo 2. 选择 "Open an existing project"
    echo 3. 选择项目目录: %CD%
    echo.
    echo 或者下载Android Studio:
    echo https://developer.android.com/studio
)

echo.
echo 项目打开后，请按照以下步骤:
echo 1. 等待项目同步完成
echo 2. 如果出现Gradle错误，点击 "Try Again"
echo 3. 等待所有依赖下载完成
echo 4. 点击 "Build" -> "Make Project"
echo 5. 如果成功，点击 "Run" 按钮运行项目

pause
