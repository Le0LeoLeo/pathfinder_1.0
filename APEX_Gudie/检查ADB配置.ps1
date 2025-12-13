# ADB 配置诊断工具
# 用于检查 ADB 是否正确配置

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   ADB 配置诊断工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 ADB 是否在 PATH 中
Write-Host "1. 检查 ADB 命令是否可用..." -ForegroundColor Yellow
$adbAvailable = $false
try {
    $adbVersion = & adb version 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   ✅ ADB 已正确配置" -ForegroundColor Green
        Write-Host "   版本信息:" -ForegroundColor White
        $adbVersion | ForEach-Object { Write-Host "   $_" -ForegroundColor Gray }
        $adbAvailable = $true
    }
} catch {
    Write-Host "   ❌ ADB 未在 PATH 中" -ForegroundColor Red
}

Write-Host ""

# 检查常见路径
Write-Host "2. 检查常见 ADB 安装路径..." -ForegroundColor Yellow

$commonPaths = @(
    "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk\platform-tools\adb.exe",
    "C:\Android\platform-tools\adb.exe",
    "C:\Program Files (x86)\Android\android-sdk\platform-tools\adb.exe",
    "D:\Android\Sdk\platform-tools\adb.exe"
)

$foundPath = $null
foreach ($path in $commonPaths) {
    if (Test-Path $path) {
        Write-Host "   ✅ 找到 ADB: $path" -ForegroundColor Green
        $foundPath = $path
        break
    } else {
        Write-Host "   ❌ 未找到: $path" -ForegroundColor Gray
    }
}

Write-Host ""

# 提供解决方案
if (-not $foundPath -and -not $adbAvailable) {
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "   需要安装 ADB" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "请选择以下方式之一：" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "方式 1: 安装 Android Studio (推荐)" -ForegroundColor White
    Write-Host "   - 包含完整的 Android SDK 和 ADB" -ForegroundColor Gray
    Write-Host "   - 下载地址: https://developer.android.com/studio" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "方式 2: 下载独立的 Platform Tools" -ForegroundColor White
    Write-Host "   - 只包含 ADB 等命令行工具，体积小" -ForegroundColor Gray
    Write-Host "   - 下载地址: https://developer.android.com/studio/releases/platform-tools" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "详细步骤请查看: docs\ADB配置指南.md" -ForegroundColor Yellow
    
} elseif ($foundPath -and -not $adbAvailable) {
    Write-Host "========================================" -ForegroundColor Yellow
    Write-Host "   需要配置环境变量" -ForegroundColor Yellow
    Write-Host "========================================" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "✅ ADB 已找到，但未添加到 PATH。" -ForegroundColor White
    Write-Host ""
    $adbDir = Split-Path $foundPath
    Write-Host "请按照以下步骤操作：" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "方法 1 - 自动添加（推荐）:" -ForegroundColor Cyan
    Write-Host "   运行以下命令（需要管理员权限）:" -ForegroundColor White
    Write-Host ""
    Write-Host "   `$path = '$adbDir'" -ForegroundColor Gray
    Write-Host "   [Environment]::SetEnvironmentVariable('Path', [Environment]::GetEnvironmentVariable('Path', 'User') + ';' + `$path, 'User')" -ForegroundColor Gray
    Write-Host ""
    Write-Host "方法 2 - 手动添加:" -ForegroundColor Cyan
    Write-Host "   1. 按 Win + X，选择'系统'" -ForegroundColor White
    Write-Host "   2. 点击'高级系统设置'" -ForegroundColor White
    Write-Host "   3. 点击'环境变量'" -ForegroundColor White
    Write-Host "   4. 在'用户变量'中找到 'Path'，点击'编辑'" -ForegroundColor White
    Write-Host "   5. 点击'新增'，输入以下路径:" -ForegroundColor White
    Write-Host "      $adbDir" -ForegroundColor Yellow
    Write-Host "   6. 点击'确定'保存" -ForegroundColor White
    Write-Host "   7. 重启 PowerShell" -ForegroundColor White
    Write-Host ""
    Write-Host "详细步骤请查看: docs\ADB配置指南.md" -ForegroundColor Gray
    
} else {
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "   ✅ ADB 配置正常" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    
    # 检查设备连接
    Write-Host "3. 检查已连接的设备..." -ForegroundColor Yellow
    try {
        $devices = & adb devices 2>&1
        $deviceList = $devices | Select-Object -Skip 1 | Where-Object { $_ -match '\S' }
        
        if ($deviceList) {
            Write-Host "   ✅ 发现已连接的设备:" -ForegroundColor Green
            $deviceList | ForEach-Object { 
                if ($_ -match '(\S+)\s+(\w+)') {
                    $deviceId = $matches[1]
                    $status = $matches[2]
                    $statusColor = switch ($status) {
                        "device" { "Green" }
                        "unauthorized" { "Yellow" }
                        "offline" { "Red" }
                        default { "Gray" }
                    }
                    Write-Host "      $deviceId - $status" -ForegroundColor $statusColor
                }
            }
            
            # 检查是否有未授权的设备
            if ($devices -match "unauthorized") {
                Write-Host ""
                Write-Host "   ⚠️ 有设备未授权" -ForegroundColor Yellow
                Write-Host "      请在设备上点击'允许 USB 调试'" -ForegroundColor Gray
            }
            
            # 检查是否有离线的设备
            if ($devices -match "offline") {
                Write-Host ""
                Write-Host "   ⚠️ 有设备离线" -ForegroundColor Yellow
                Write-Host "      请尝试拔掉重新插入 USB 线" -ForegroundColor Gray
            }
        } else {
            Write-Host "   ⚠️ 没有检测到设备" -ForegroundColor Yellow
            Write-Host ""
            Write-Host "   请确保:" -ForegroundColor White
            Write-Host "   1. 设备已通过 USB 连接到电脑" -ForegroundColor Gray
            Write-Host "   2. 设备已开启 USB 调试" -ForegroundColor Gray
            Write-Host "   3. USB 线缆工作正常" -ForegroundColor Gray
            Write-Host ""
            Write-Host "   如何开启 USB 调试:" -ForegroundColor Cyan
            Write-Host "   1. 进入'设置' > '关于手机'" -ForegroundColor Gray
            Write-Host "   2. 连续点击'版本号' 7 次" -ForegroundColor Gray
            Write-Host "   3. 返回'设置' > '系统' > '开发者选项'" -ForegroundColor Gray
            Write-Host "   4. 启用'USB 调试'" -ForegroundColor Gray
        }
    } catch {
        Write-Host "   ❌ 无法检查设备状态" -ForegroundColor Red
    }
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "   您可以开始使用日志监听工具了" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "运行以下命令开始监听日志：" -ForegroundColor White
    Write-Host "   .\查看MBTI推荐日志.ps1" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "或查看快速测试指南：" -ForegroundColor White
    Write-Host "   start docs\MBTI推荐功能快速测试.md" -ForegroundColor Cyan
}

Write-Host ""
Write-Host "按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

