@echo off
chcp 65001 >nul
echo ========================================
echo   修复大学列表重复问题
echo ========================================
echo.
echo 问题：大学列表中出现重复的大学
echo 原因：Firebase查询结果没有去重
echo 修复：在搜索结果中添加 distinctBy { it.name } 去重
echo.
pause
echo.

echo [1/3] 清理缓存...
call gradlew.bat clean

echo.
echo [2/3] 重新编译...
call gradlew.bat :app:assembleDebug

echo.
echo [3/3] 安装新版本...
adb install -r app\build\outputs\apk\debug\app-debug.apk

echo.
echo ========================================
echo   完成！
echo ========================================
echo.
echo 修复内容：
echo  ✅ 在 searchUniversities 方法中添加去重逻辑
echo  ✅ 使用 distinctBy { it.name } 按大学名称去重
echo  ✅ 添加日志显示去重前后的数量
echo.
echo 请测试：
echo  1. 打开应用
echo  2. 进入"大學"页面
echo  3. 检查是否还有重复的大学
echo  4. 检查数据是否完整（地址等信息）
echo.
pause

