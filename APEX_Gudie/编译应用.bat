@echo off
chcp 65001 > nul
cd /d "%~dp0"
echo 开始编译应用...
call gradlew.bat :app:assembleDebug
echo.
echo 编译完成！
pause


