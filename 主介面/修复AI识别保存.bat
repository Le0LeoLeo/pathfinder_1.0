@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   修复 AI 识别保存问题
echo ==========================================
echo.
echo 问题: AI 识别成功但保存失败
echo 原因: JSON 解析时未移除 markdown 代码块标记
echo.
echo 修复内容:
echo   1. 清理 AI 返回的 ```json``` 标记
echo   2. 优先使用 achievement_type 字段
echo   3. 添加详细的调试日志
echo.
echo ==========================================
echo.

echo [步骤 1/3] 快速编译...
call gradlew.bat assembleDebug --no-daemon

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！
    pause
    exit /b 1
)

echo.
echo [步骤 2/3] 卸载旧版本...
adb uninstall com.youthcareerguide.app 2>nul

echo.
echo [步骤 3/3] 安装新版本...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   ✅ 修复完成并安装成功！
    echo ==========================================
    echo.
    echo 📱 测试步骤:
    echo   1. 打开应用
    echo   2. 选择 "獎狀" 类型
    echo   3. 上传同一张图片
    echo   4. 点击 "保存到履歷"
    echo   5. 应该成功保存！
    echo.
    echo 🔍 查看日志:
    echo   adb logcat -s AiProcessingViewModel DeepSeekAiService
    echo.
) else (
    echo.
    echo ❌ 安装失败
    echo 请检查设备连接
    echo.
)

pause


