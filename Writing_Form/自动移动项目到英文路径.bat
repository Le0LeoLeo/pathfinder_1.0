@echo off
chcp 65001 > nul
echo ========================================
echo  自动移动项目到英文路径工具
echo ========================================
echo.
echo 当前项目路径：%CD%
echo 包含中文字符，导致 jlink.exe 失败！
echo.
echo ========================================
echo  推荐的新路径：
echo ========================================
echo 1. D:\APP_CPA\ResumeBuilder
echo 2. D:\ResumeBuilderAI
echo 3. C:\projects\ResumeBuilder
echo 4. 自定义路径
echo.
set /p choice="请选择 (1-4): "

if "%choice%"=="1" set "newpath=D:\APP_CPA\ResumeBuilder"
if "%choice%"=="2" set "newpath=D:\ResumeBuilderAI"
if "%choice%"=="3" set "newpath=C:\projects\ResumeBuilder"
if "%choice%"=="4" (
    set /p newpath="请输入新路径（必须是纯英文）: "
)

echo.
echo ========================================
echo  即将执行以下操作：
echo ========================================
echo 1. 创建新文件夹：%newpath%
echo 2. 复制所有文件到新位置
echo 3. 打开新位置的文件夹
echo.
set /p confirm="确认执行？(Y/N): "

if /i not "%confirm%"=="Y" (
    echo 操作已取消。
    pause
    exit /b
)

echo.
echo [1/3] 创建新文件夹...
if not exist "%newpath%" (
    mkdir "%newpath%"
    if errorlevel 1 (
        echo ❌ 创建文件夹失败！请检查路径是否有效。
        pause
        exit /b
    )
    echo ✅ 文件夹创建成功！
) else (
    echo ⚠️ 文件夹已存在！
    set /p overwrite="是否覆盖？(Y/N): "
    if /i not "%overwrite%"=="Y" (
        echo 操作已取消。
        pause
        exit /b
    )
)

echo.
echo [2/3] 复制文件中...
echo 这可能需要几分钟，请稍候...
xcopy "%CD%" "%newpath%" /E /I /H /Y /EXCLUDE:%CD%\排除文件列表.txt
if errorlevel 1 (
    echo ❌ 复制失败！
    pause
    exit /b
)
echo ✅ 文件复制成功！

echo.
echo [3/3] 打开新文件夹...
explorer "%newpath%"

echo.
echo ========================================
echo  ✅ 项目移动成功！
echo ========================================
echo.
echo 📌 接下来请执行以下步骤：
echo.
echo 1. 在 Android Studio 中：
echo    File → Open → 选择新路径：
echo    %newpath%
echo.
echo 2. 等待 Gradle 同步完成
echo.
echo 3. 执行清理：
echo    Build → Clean Project
echo.
echo 4. 重新构建：
echo    Build → Rebuild Project
echo.
echo 5. 运行应用：
echo    Run → Run 'app'
echo.
echo ========================================
echo 🎉 现在 jlink.exe 错误应该彻底消失了！
echo ========================================
echo.
pause

