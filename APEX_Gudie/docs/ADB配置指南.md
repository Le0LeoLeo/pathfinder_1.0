# ADB 配置指南

## 问题症状

当您在 PowerShell 或 CMD 中运行 `adb` 命令时，看到以下错误：

```powershell
adb : 無法辨識 'adb' 詞彙是否為 Cmdlet、函數、指令檔或可執行程式的名稱。
```

这表示 Android Debug Bridge (ADB) 没有正确配置到系统环境变量中。

---

## 解决方案

### 方案 1: 使用 Android Studio 自带的 ADB（推荐）

#### 步骤 1: 找到 ADB 路径

ADB 通常位于 Android SDK 的 `platform-tools` 目录中。常见路径：

**Windows 默认路径**:
```
C:\Users\[您的用户名]\AppData\Local\Android\Sdk\platform-tools
```

**如果安装了 Android Studio**，可以在以下位置找到：
```
C:\Users\[您的用户名]\AppData\Local\Android\Sdk\platform-tools\adb.exe
```

#### 步骤 2: 验证 ADB 存在

```powershell
# 检查文件是否存在
Test-Path "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk\platform-tools\adb.exe"
```

如果返回 `True`，说明 ADB 存在。

#### 步骤 3: 添加到环境变量（永久方案）

**方法 A - 使用图形界面**:

1. 按 `Win + X`，选择"系统"
2. 点击"高级系统设置"
3. 点击"环境变量"
4. 在"系统变量"或"用户变量"中找到 `Path`
5. 点击"编辑"
6. 点击"新增"
7. 输入 ADB 所在目录：
   ```
   C:\Users\[您的用户名]\AppData\Local\Android\Sdk\platform-tools
   ```
8. 点击"确定"保存
9. **重启 PowerShell** 使更改生效

**方法 B - 使用 PowerShell 命令**（需要管理员权限）:

```powershell
# 以管理员身份运行 PowerShell
$adbPath = "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk\platform-tools"

# 添加到用户 PATH
[Environment]::SetEnvironmentVariable(
    "Path",
    [Environment]::GetEnvironmentVariable("Path", "User") + ";$adbPath",
    "User"
)

Write-Host "✅ ADB 路径已添加到环境变量" -ForegroundColor Green
Write-Host "⚠️ 请重启 PowerShell 使更改生效" -ForegroundColor Yellow
```

#### 步骤 4: 验证配置

关闭并重新打开 PowerShell，然后运行：

```powershell
adb version
```

**预期输出**:
```
Android Debug Bridge version 1.0.41
Version 34.0.5-10900879
Installed as C:\Users\...\platform-tools\adb.exe
```

---

### 方案 2: 使用完整路径（临时方案）

如果不想修改环境变量，可以在命令中使用 ADB 的完整路径。

#### 修改监听脚本

更新 `查看MBTI推荐日志.ps1`：

```powershell
# 定义 ADB 路径
$adbPath = "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk\platform-tools\adb.exe"

# 使用完整路径
& $adbPath logcat -c
& $adbPath logcat | Select-String "RecommendedUniversities|MBTIActivity|mbti_type"
```

---

### 方案 3: 下载独立的 ADB 工具

如果没有安装 Android Studio，可以下载独立的 Platform Tools：

#### 步骤 1: 下载

访问 Google 官方页面：
```
https://developer.android.com/studio/releases/platform-tools
```

下载 **Windows 版本**（platform-tools_xxx_windows.zip）

#### 步骤 2: 解压

将下载的 zip 文件解压到一个固定位置，例如：
```
C:\Android\platform-tools
```

#### 步骤 3: 添加到 PATH

按照**方案 1 的步骤 3** 添加到环境变量。

---

## 快速诊断脚本

创建一个诊断脚本来检查 ADB 配置：

### `检查ADB配置.ps1`

```powershell
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   ADB 配置诊断工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 ADB 是否在 PATH 中
Write-Host "1. 检查 ADB 命令是否可用..." -ForegroundColor Yellow
try {
    $adbVersion = adb version 2>&1
    Write-Host "   ✅ ADB 已正确配置" -ForegroundColor Green
    Write-Host "   版本信息:" -ForegroundColor White
    Write-Host "   $adbVersion" -ForegroundColor Gray
} catch {
    Write-Host "   ❌ ADB 未在 PATH 中" -ForegroundColor Red
}

Write-Host ""

# 检查常见路径
Write-Host "2. 检查常见 ADB 安装路径..." -ForegroundColor Yellow

$commonPaths = @(
    "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk\platform-tools\adb.exe",
    "C:\Android\platform-tools\adb.exe",
    "C:\Program Files (x86)\Android\android-sdk\platform-tools\adb.exe"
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
if ($null -eq $foundPath -and $null -eq $adbVersion) {
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "   需要安装 ADB" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "请选择以下方式之一：" -ForegroundColor Yellow
    Write-Host "1. 安装 Android Studio (包含 ADB)" -ForegroundColor White
    Write-Host "   下载: https://developer.android.com/studio" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "2. 下载独立的 Platform Tools" -ForegroundColor White
    Write-Host "   下载: https://developer.android.com/studio/releases/platform-tools" -ForegroundColor Cyan
    
} elseif ($foundPath -and $null -eq $adbVersion) {
    Write-Host "========================================" -ForegroundColor Yellow
    Write-Host "   需要配置环境变量" -ForegroundColor Yellow
    Write-Host "========================================" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "ADB 已找到，但未添加到 PATH。" -ForegroundColor White
    Write-Host ""
    Write-Host "请将以下路径添加到系统 PATH：" -ForegroundColor Yellow
    $adbDir = Split-Path $foundPath
    Write-Host "   $adbDir" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "详细步骤请查看: docs\ADB配置指南.md" -ForegroundColor White
    
} else {
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "   ✅ ADB 配置正常" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "您可以开始使用日志监听工具了：" -ForegroundColor White
    Write-Host "   .\查看MBTI推荐日志.ps1" -ForegroundColor Cyan
}

Write-Host ""
Write-Host "按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
```

---

## 测试 ADB 连接

配置好 ADB 后，测试设备连接：

```powershell
# 列出已连接的设备
adb devices

# 预期输出（设备已连接）:
# List of devices attached
# XXXXXXXXXX      device

# 如果显示 "unauthorized"，请在设备上允许 USB 调试
# 如果显示 "offline"，请拔掉重新插入 USB 线
# 如果没有设备，请检查 USB 调试是否已开启
```

---

## 启用 USB 调试

如果设备未显示，请确保已启用 USB 调试：

### Android 设备设置

1. 进入"设置" > "关于手机"
2. 连续点击"版本号" 7 次，启用"开发者选项"
3. 返回"设置" > "系统" > "开发者选项"
4. 启用"USB 调试"
5. 连接 USB 线时，在设备上点击"允许"

---

## 常见问题

### Q: 添加到 PATH 后仍然无法识别 adb？

**A**: 需要**完全关闭并重新打开** PowerShell。修改环境变量后，已经打开的终端不会自动更新。

### Q: 设备连接后显示 "unauthorized"？

**A**: 在设备上会弹出"允许 USB 调试"的对话框，点击"允许"即可。

### Q: adb devices 显示空列表？

**A**: 可能原因：
1. USB 调试未启用
2. USB 驱动未正确安装
3. USB 线缆问题（尝试更换线缆）
4. USB 端口问题（尝试其他 USB 端口）

### Q: 我使用模拟器（Emulator），如何连接？

**A**: 模拟器通常会自动连接。运行 `adb devices` 应该会看到：
```
emulator-5554   device
```

---

## 验证完整流程

配置完成后，按以下步骤验证：

```powershell
# 1. 检查 ADB 版本
adb version

# 2. 检查设备连接
adb devices

# 3. 运行诊断脚本
.\检查ADB配置.ps1

# 4. 测试日志监听
.\查看MBTI推荐日志.ps1
```

---

## 相关文档

- **[MBTI推荐功能快速测试.md](./MBTI推荐功能快速测试.md)** - 功能测试指南
- **[✅ MBTI推荐功能修复与测试工具完成.md](../✅ MBTI推荐功能修复与测试工具完成.md)** - 修复完成总结

---

**更新日期**: 2024-10-30  
**版本**: 1.0  
**状态**: ✅ 可用

