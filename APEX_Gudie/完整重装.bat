@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   完整重新编译和安装流程
echo ==========================================
echo.

echo [步骤 1/5] 清理旧编译文件...
call gradlew.bat clean

echo.
echo [步骤 2/5] 重新编译 Debug APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！请查看错误信息
    pause
    exit /b 1
)

echo.
echo [步骤 3/5] 检查 APK 文件...
if not exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo ❌ APK 文件未生成！
    pause
    exit /b 1
)

echo ✅ APK 文件已生成

echo.
echo [步骤 4/5] 卸载旧应用...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [步骤 5/5] 安装新应用...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   🎉 安装成功！
    echo ==========================================
    echo.
    echo 📱 测试步骤:
    echo   1. 打开应用
    echo   2. 点击底部 "助手" 标签
    echo   3. 应该看到:
    echo      • 职业建议 卡片 💡
    echo      • 面试准备 卡片 💬
    echo   4. 点击卡片进入 AI 对话
    echo.
) else (
    echo.
    echo ==========================================
    echo   ❌ 安装失败
    echo ==========================================
    echo.
    echo 可能原因:
    echo   • 手机未连接或未开启 USB 调试
    echo   • 运行 'adb devices' 检查设备
    echo.
    echo 手动安装:
    echo   1. 复制 app\build\outputs\apk\debug\app-debug.apk 到手机
    echo   2. 点击文件安装
    echo.
)

echo.
pause
