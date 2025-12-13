@echo off
echo ========================================
echo   修复编辑/删除功能 + 统一UI设计
echo ========================================
echo.
echo 正在执行以下操作：
echo  1. 停止 Gradle 守护进程
echo  2. 清理所有缓存
echo  3. 卸载旧应用（清除数据库）
echo  4. 重新编译
echo  5. 安装新版本
echo.
pause
echo.

call gradlew.bat --stop
call gradlew.bat clean
adb uninstall com.youthcareerguide.app
call gradlew.bat :app:assembleDebug --no-build-cache
adb install -r app\build\outputs\apk\debug\app-debug.apk

echo.
echo ========================================
echo   完成！
echo ========================================
echo.
echo 修复内容：
echo  ✅ UI设计已统一为玻璃效果
echo  ✅ 数据库缓存已清理
echo  ✅ 编辑和删除功能应该可以正常使用了
echo.
echo 请测试：
echo  1. 打开应用
echo  2. 进入"履歷"页面
echo  3. 点击"目前資料檢視"
echo  4. 尝试编辑和删除数据
echo  5. 检查UI是否与主界面一致
echo.
pause

