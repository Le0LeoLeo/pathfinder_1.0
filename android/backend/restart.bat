@echo off
chcp 65001 > nul
echo ======================================
echo    重启澳门升学AI后端服务
echo ======================================
echo.

echo [1/3] 正在停止现有服务...
taskkill /F /IM python.exe 2>nul
if %errorlevel%==0 (
    echo ✓ 服务已停止
) else (
    echo ✓ 没有运行中的服务
)
echo.

echo [2/3] 等待2秒...
timeout /t 2 /nobreak > nul
echo ✓ 准备就绪
echo.

echo [3/3] 启动新服务...
start /B python macau_education_qa_system.py
timeout /t 3 /nobreak > nul
echo ✓ 服务已启动
echo.

echo ======================================
echo    服务重启完成！
echo ======================================
echo.
echo 服务地址: http://localhost:5001
echo 健康检查: http://localhost:5001/health
echo.
pause
