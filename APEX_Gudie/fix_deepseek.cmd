@echo off
chcp 65001 >nul
echo ========================================
echo   修复学科 DeepSeek 功能
echo ========================================
echo.
echo 修复内容：
echo   ✅ 添加超时配置（30-60秒）
echo   ✅ 添加详细的错误日志
echo   ✅ 改进错误处理和提示
echo   ✅ 区分不同类型的错误
echo.
echo ----------------------------------------
echo   开始编译...
echo ----------------------------------------
echo.

call gradlew.bat :app:assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！请查看错误信息。
    pause
    exit /b 1
)

echo.
echo ----------------------------------------
echo   编译成功！准备安装...
echo ----------------------------------------
echo.

adb uninstall com.youthcareerguide.app 2>nul
adb install app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 安装失败！请确保手机已连接。
    pause
    exit /b 1
)

echo.
echo ========================================
echo ✅ 修复完成！应用已安装。
echo ========================================
echo.
echo 📱 测试步骤：
echo   1. 打开应用
echo   2. 进入"大学"标签
echo   3. 点击任意大学（如清华大学）
echo   4. 切换到"学科"标签
echo   5. 点击"AI智能分析学科优势"按钮
echo.
echo 📋 查看日志（如果还有问题）：
echo   adb logcat -s UniversityDetailViewModel:D
echo.
pause

