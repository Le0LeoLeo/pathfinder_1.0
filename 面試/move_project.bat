@echo off
echo 正在移动项目到英文路径...
echo.

REM 创建新的项目目录
set "NEW_PROJECT_PATH=D:\APP_CPA\InterviewApp"
echo 新项目路径: %NEW_PROJECT_PATH%

REM 创建目录
if not exist "%NEW_PROJECT_PATH%" (
    mkdir "%NEW_PROJECT_PATH%"
    echo 已创建新目录: %NEW_PROJECT_PATH%
) else (
    echo 目录已存在: %NEW_PROJECT_PATH%
)

REM 复制所有文件
echo 正在复制项目文件...
xcopy /E /I /Y "%CD%" "%NEW_PROJECT_PATH%"

echo.
echo 项目已移动到: %NEW_PROJECT_PATH%
echo.
echo 现在请:
echo 1. 关闭当前Android Studio
echo 2. 打开Android Studio
echo 3. 选择 "Open an existing project"
echo 4. 选择新路径: %NEW_PROJECT_PATH%
echo 5. 等待项目同步完成

pause
