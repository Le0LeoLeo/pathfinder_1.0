@echo off
chcp 65001 >nul
echo ========================================
echo   🎯 修复大学重复问题（正确版）
echo ========================================
echo.
echo 问题原因：
echo  Firebase中存在两种格式的文档：
echo   1. 随机ID（正确的完整数据）：xFptKxaEijQU4JykWUKv ✓
echo   2. 大学名称ID（重复数据）：上海交通大學 ✗
echo.
echo 解决方案：
echo  保留随机ID文档，过滤掉大学名称ID文档
echo.
pause
echo.

echo [1/4] 清理缓存...
call gradlew.bat clean

echo.
echo [2/4] 重新编译...
call gradlew.bat :app:assembleDebug

echo.
echo [3/4] 安装新版本...
adb install -r app\build\outputs\apk\debug\app-debug.apk

echo.
echo [4/4] 启动应用...
adb shell am start -n com.youthcareerguide.app/.MainActivity

echo.
echo ========================================
echo   ✅ 修复完成！
echo ========================================
echo.
echo 修复内容：
echo  ✅ 保留随机ID文档（完整数据）
echo  ✅ 过滤大学名称ID文档（重复数据）
echo  ✅ 每所大学只显示一次
echo  ✅ 数据完整（地址、电话等）
echo.
echo 请测试：
echo  1. 进入"大學"页面
echo  2. 检查是否还有重复的大学
echo  3. 检查数据是否完整（地址等信息）
echo  4. 查看 Logcat 日志，应该看到：
echo     "✅ 發現大學: 上海交通大學 (ID: xFptKxaEijQU4JykWUKv)"
echo     "⏭️ 跳過重複數據: 上海交通大學"
echo.
pause

