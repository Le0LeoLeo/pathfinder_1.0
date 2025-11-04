@echo off
chcp 65001 >nul
echo ========================================
echo   完整修复：数据库缓存 + UI 风格
echo ========================================
echo.

cd /d "%~dp0"

echo [步骤 1/7] 停止 Gradle 守护进程...
call gradlew.bat --stop
if %ERRORLEVEL% NEQ 0 (
    echo 警告: 停止守护进程失败，继续...
)
echo.

echo [步骤 2/7] 清理构建缓存...
call gradlew.bat clean
if %ERRORLEVEL% NEQ 0 (
    echo ❌ 清理失败
    pause
    exit /b 1
)
echo ✓ 缓存已清理
echo.

echo [步骤 3/7] 卸载旧版应用（清除数据库）...
adb uninstall com.youthcareerguide.app
if %ERRORLEVEL% EQU 0 (
    echo ✓ 旧应用已卸载（数据库已清除）
) else (
    echo ℹ 未找到已安装的应用
)
echo.

echo [步骤 4/7] 删除 Room 数据库生成的代码缓存...
if exist "app\build\generated\source\kapt" (
    rd /s /q "app\build\generated\source\kapt"
    echo ✓ Room 缓存已删除
)
if exist "app\build\tmp\kapt3" (
    rd /s /q "app\build\tmp\kapt3"
    echo ✓ Kapt 缓存已删除
)
echo.

echo [步骤 5/7] 重新编译应用...
echo 这可能需要几分钟，请耐心等待...
call gradlew.bat :app:assembleDebug --no-build-cache
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 编译失败！请检查上方错误信息
    pause
    exit /b 1
)
echo ✓ 编译成功
echo.

echo [步骤 6/7] 安装新版本...
adb install -r "app\build\outputs\apk\debug\app-debug.apk"
if %ERRORLEVEL% NEQ 0 (
    echo ❌ 安装失败
    pause
    exit /b 1
)
echo ✓ 安装成功
echo.

echo [步骤 7/7] 启动应用...
adb shell am start -n com.youthcareerguide.app/.MainActivity
echo.

echo ========================================
echo   ✅ 全部完成！
echo ========================================
echo.
echo 修复内容：
echo  ✓ 卡片设计已统一为玻璃效果风格
echo  ✓ Room 数据库缓存已清理
echo  ✓ 编辑和删除功能应该可以正常使用了
echo.
echo 请测试：
echo  1. 进入"履歷"页面
echo  2. 点击"目前資料檢視"
echo  3. 尝试编辑和删除数据
echo  4. 检查卡片样式是否与主界面一致
echo.
pause

