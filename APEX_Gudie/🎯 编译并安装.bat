@echo off
chcp 65001 >nul
echo ====================================
echo   编译并安装应用
echo ====================================
echo.

echo [1/4] 清理旧的构建文件...
call gradlew.bat clean

echo.
echo [2/4] 编译Debug版本...
call gradlew.bat :app:assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！
    pause
    exit /b 1
)

echo.
echo [3/4] 卸载旧版本...
adb uninstall com.youthcareerguide.app

echo.
echo [4/4] 安装新版本...
adb install app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 安装失败！
    pause
    exit /b 1
)

echo.
echo ====================================
echo ✅ 编译并安装成功！
echo ====================================
echo.
echo 新增功能：
echo   📚 高考分数线显示
echo   🇲🇴 澳门入学要求显示
echo.
echo 请打开应用，进入大学详情页面，点击"入学"标签，
echo 然后点击"AI智能获取入学信息"按钮测试新功能。
echo.
pause

