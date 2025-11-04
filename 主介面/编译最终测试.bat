@echo off
chcp 65001
echo.
echo ========================================
echo  开始最终编译测试
echo ========================================
echo.

cd /d "%~dp0"

echo [1/2] 正在清理项目...
call gradlew.bat clean

echo.
echo [2/2] 正在编译项目...
call gradlew.bat assembleDebug

echo.
echo ========================================
echo  编译完成！
echo ========================================
echo.

if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo ✅ APK文件已生成！
    echo 位置: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ❌ APK文件未生成，请查看上方错误信息
)

echo.
pause

