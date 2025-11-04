@echo off
chcp 65001 > nul

echo.
echo ====================================
echo 🎓 澳门升学AI咨询系统 - 快速启动
echo ====================================
echo.

REM 检查Python是否安装
where python >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误：未找到Python，请先安装Python 3.8或更高版本
    echo    下载地址：https://www.python.org/downloads/
    pause
    exit /b 1
)

echo ✅ Python已安装
echo.

REM 检查是否存在虚拟环境
if not exist "venv" (
    echo 📦 创建虚拟环境...
    python -m venv venv
    if %errorlevel% neq 0 (
        echo ❌ 创建虚拟环境失败
        pause
        exit /b 1
    )
    echo ✅ 虚拟环境创建成功
)

REM 激活虚拟环境
echo 🔄 激活虚拟环境...
call venv\Scripts\activate.bat
if %errorlevel% neq 0 (
    echo ❌ 激活虚拟环境失败
    pause
    exit /b 1
)

REM 升级pip
echo ⬆️  升级pip...
python -m pip install --upgrade pip

REM 安装依赖
echo 📚 安装依赖包...
pip install -r requirements.txt
if %errorlevel% neq 0 (
    echo ❌ 安装依赖失败
    pause
    exit /b 1
)

echo ✅ 依赖安装完成
echo.

REM 检查API密钥
if not exist ".env" (
    if exist "env_example.txt" (
        echo 📝 创建环境配置文件...
        copy env_example.txt .env >nul
        echo.
        echo ⚠️  重要：请编辑 .env 文件，填入你的 DEEPSEEK API 密钥
        echo    DEEPSEEK_API_KEY=your_api_key_here
        echo.
        echo 📖 如何获取API密钥：
        echo    1. 访问 https://platform.deepseek.com/
        echo    2. 注册并登入账号
        echo    3. 在API设置中创建新的API密钥
        echo    4. 将密钥填入 .env 文件
        echo.
        pause
    )
)

REM 启动系统
echo 🚀 启动澳门升学AI咨询系统...
echo.
python backend\macau_education_qa_system.py

pause
