@echo off
chcp 65001 >nul
echo ========================================
echo   彻底清理并重新安装应用
echo ========================================
echo.

cd /d "%~dp0"

echo [1/6] 停止 Gradle 守护进程...
call gradlew.bat --stop
echo.

echo [2/6] 清理所有构建缓存...
call gradlew.bat clean cleanBuildCache
echo.

echo [3/6] 卸载旧版本应用...
adb uninstall com.youthcareerguide.app 2>nul
if %ERRORLEVEL% EQU 0 (
    echo ✓ 应用已卸载
) else (
    echo ℹ 未找到已安装的应用
)
echo.

echo [4/6] 删除本地构建缓存...
if exist ".gradle" rd /s /q ".gradle"
if exist "app\build" rd /s /q "app\build"
if exist "build" rd /s /q "build"
echo ✓ 本地缓存已清理
echo.

echo [5/6] 重新编译应用（这可能需要几分钟）...
call gradlew.bat :app:assembleDebug
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！请检查错误信息
    pause
    exit /b 1
)
echo ✓ 编译成功
echo.

echo [6/6] 安装新版本...
adb install -r "app\build\outputs\apk\debug\app-debug.apk"
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 安装失败！
    pause
    exit /b 1
)
echo.
echo ========================================
echo   ✓ 全部完成！
echo ========================================
echo.
echo 应用已完全重新编译并安装
echo 请在手机上测试编辑和删除功能
echo.
pause

