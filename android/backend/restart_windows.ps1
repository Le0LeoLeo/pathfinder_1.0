# 澳门升学AI咨询系统 - Windows 重启脚本

Write-Host ""
Write-Host "====================================" -ForegroundColor Cyan
Write-Host "🔄 重启澳门升学AI咨询系统" -ForegroundColor Cyan
Write-Host "====================================" -ForegroundColor Cyan
Write-Host ""

# 停止旧服务
Write-Host "🛑 停止旧服务..." -ForegroundColor Yellow
$port = 5001
$process = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique

if ($process) {
    foreach ($pid in $process) {
        Write-Host "   停止进程 PID: $pid" -ForegroundColor Yellow
        Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds 2
    Write-Host "✅ 旧服务已停止" -ForegroundColor Green
} else {
    Write-Host "   没有运行中的服务" -ForegroundColor Gray
}

Write-Host ""

# 检查Python
Write-Host "🔍 检查Python环境..." -ForegroundColor Yellow
$pythonCmd = $null
if (Get-Command python -ErrorAction SilentlyContinue) {
    $pythonCmd = "python"
} elseif (Get-Command python3 -ErrorAction SilentlyContinue) {
    $pythonCmd = "python3"
} elseif (Get-Command py -ErrorAction SilentlyContinue) {
    $pythonCmd = "py"
} else {
    Write-Host "❌ 错误：未找到Python" -ForegroundColor Red
    Write-Host "   请先安装Python 3.8或更高版本" -ForegroundColor Red
    exit 1
}

Write-Host "✅ Python命令: $pythonCmd" -ForegroundColor Green
Write-Host ""

# 检查当前目录
$currentDir = Get-Location
Write-Host "📂 当前目录: $currentDir" -ForegroundColor Gray

# 如果不在backend目录，尝试切换
if (-not (Test-Path "app.py")) {
    if (Test-Path "backend\app.py") {
        Write-Host "   切换到backend目录..." -ForegroundColor Yellow
        Set-Location backend
    } elseif (Test-Path "..\backend\app.py") {
        Write-Host "   切换到backend目录..." -ForegroundColor Yellow
        Set-Location ..\backend
    } else {
        Write-Host "❌ 错误：找不到app.py文件" -ForegroundColor Red
        Write-Host "   请确保在项目根目录或backend目录下运行此脚本" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""

# 安装/更新依赖（可选）
Write-Host "📦 检查依赖..." -ForegroundColor Yellow
if (Test-Path "requirements.txt") {
    $response = Read-Host "是否更新依赖包？(y/n) [默认: n]"
    if ($response -eq "y" -or $response -eq "Y") {
        Write-Host "   安装依赖包..." -ForegroundColor Yellow
        & $pythonCmd -m pip install -r requirements.txt
        if ($LASTEXITCODE -ne 0) {
            Write-Host "⚠️  警告：依赖安装失败，但继续启动..." -ForegroundColor Yellow
        } else {
            Write-Host "✅ 依赖安装完成" -ForegroundColor Green
        }
    }
}

Write-Host ""

# 测试清理器（可选）
Write-Host "🧪 是否测试文本清理器？(y/n) [默认: n]" -ForegroundColor Yellow
$testResponse = Read-Host
if ($testResponse -eq "y" -or $testResponse -eq "Y") {
    Write-Host "   运行测试..." -ForegroundColor Yellow
    & $pythonCmd test_cleaner_fix.py
    Write-Host ""
}

# 启动服务
Write-Host "🚀 启动服务..." -ForegroundColor Green
Write-Host ""
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Cyan
Write-Host "  服务地址: http://localhost:5001" -ForegroundColor White
Write-Host "  健康检查: http://localhost:5001/health" -ForegroundColor White
Write-Host "  按 Ctrl+C 停止服务" -ForegroundColor White
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Cyan
Write-Host ""

# 启动app.py
& $pythonCmd app.py


