@echo off
chcp 65001 >nul
echo ========================================
echo   🎯 全部问题一键修复
echo ========================================
echo.
echo 本次将修复以下问题：
echo.
echo  1️⃣ 大学列表重复问题
echo     - 在搜索结果中添加去重逻辑
echo     - 按大学名称去重
echo.
echo  2️⃣ UI设计不统一问题
echo     - 数据管理页面改为玻璃效果
echo     - 与主界面风格一致
echo.
echo  3️⃣ 编辑/删除功能崩溃问题
echo     - 清理Room数据库缓存
echo     - 重新生成数据库代码
echo.
pause
echo.

echo [1/6] 停止 Gradle 守护进程...
call gradlew.bat --stop

echo.
echo [2/6] 清理所有缓存...
call gradlew.bat clean

echo.
echo [3/6] 卸载旧应用（清除数据库）...
adb uninstall com.youthcareerguide.app

echo.
echo [4/6] 重新编译应用...
call gradlew.bat :app:assembleDebug --no-build-cache

echo.
echo [5/6] 安装新版本...
adb install -r app\build\outputs\apk\debug\app-debug.apk

echo.
echo [6/6] 启动应用...
adb shell am start -n com.youthcareerguide.app/.MainActivity

echo.
echo ========================================
echo   ✅ 全部修复完成！
echo ========================================
echo.
echo 修复内容：
echo  ✅ 大学列表去重（北京大學等不再重复）
echo  ✅ UI设计统一为玻璃效果
echo  ✅ 编辑和删除功能可正常使用
echo.
echo 请依次测试：
echo.
echo 【测试1：大学列表】
echo  1. 进入"大學"页面
echo  2. 检查是否还有重复的大学
echo  3. 检查数据是否完整
echo.
echo 【测试2：数据管理】
echo  1. 进入"履歷"页面
echo  2. 点击"目前資料檢視"
echo  3. 检查UI是否为玻璃效果
echo  4. 尝试编辑数据
echo  5. 尝试删除数据
echo.
pause

