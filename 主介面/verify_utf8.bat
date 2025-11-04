@echo off
REM UTF-8 编码和字符串资源验证脚本 (Windows)
chcp 65001 >nul
setlocal enabledelayedexpansion

echo 🔍 开始验证 UTF-8 编码和字符串资源实施...
echo.

set PASS=0
set FAIL=0
set WARN=0

echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 📋 检查 1: 配置文件存在性
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

if exist ".editorconfig" (
    echo ✅ PASS: .editorconfig 文件存在
    set /a PASS+=1
) else (
    echo ❌ FAIL: .editorconfig 文件不存在
    set /a FAIL+=1
)

if exist "gradle.properties" (
    echo ✅ PASS: gradle.properties 文件存在
    set /a PASS+=1
) else (
    echo ❌ FAIL: gradle.properties 文件不存在
    set /a FAIL+=1
)

if exist "app\build.gradle" (
    echo ✅ PASS: app\build.gradle 文件存在
    set /a PASS+=1
) else (
    echo ❌ FAIL: app\build.gradle 文件不存在
    set /a FAIL+=1
)

echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 🔧 检查 2: UTF-8 编码配置
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

findstr /C:"charset = utf-8" .editorconfig >nul 2>&1
if !errorlevel! equ 0 (
    echo ✅ PASS: .editorconfig 配置了 UTF-8
    set /a PASS+=1
) else (
    echo ❌ FAIL: .editorconfig 未配置 UTF-8
    set /a FAIL+=1
)

findstr /C:"file.encoding=UTF-8" gradle.properties >nul 2>&1
if !errorlevel! equ 0 (
    echo ✅ PASS: gradle.properties 配置了 UTF-8
    set /a PASS+=1
) else (
    echo ❌ FAIL: gradle.properties 未配置 UTF-8
    set /a FAIL+=1
)

findstr /C:"encoding = 'UTF-8'" app\build.gradle >nul 2>&1
if !errorlevel! equ 0 (
    echo ✅ PASS: app\build.gradle 配置了 UTF-8 编码
    set /a PASS+=1
) else (
    echo ⚠️  WARN: app\build.gradle 可能未配置 UTF-8 编码
    set /a WARN+=1
)

echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 📱 检查 3: XML 资源文件
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

if exist "app\src\main\res\values\strings.xml" (
    echo ✅ PASS: strings.xml 文件存在
    set /a PASS+=1
    
    REM 检查 UTF-8 声明
    findstr /C:"utf-8" app\src\main\res\values\strings.xml | findstr /B /C:"<?xml" >nul 2>&1
    if !errorlevel! equ 0 (
        echo ✅ PASS: strings.xml 包含 UTF-8 编码声明
        set /a PASS+=1
    ) else (
        echo ⚠️  WARN: strings.xml 可能缺少 UTF-8 编码声明
        set /a WARN+=1
    )
    
    REM 统计字符串资源数量
    for /f %%a in ('findstr /C:"<string name=" app\src\main\res\values\strings.xml ^| find /c /v ""') do set STRING_COUNT=%%a
    echo ℹ️  INFO: strings.xml 包含 !STRING_COUNT! 个字符串资源
) else (
    echo ❌ FAIL: strings.xml 文件不存在
    set /a FAIL+=1
)

echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 📚 检查 4: 文档文件
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

if exist "CODING_STANDARDS.md" (
    echo ✅ PASS: 编码规范文档存在
    set /a PASS+=1
) else (
    echo ⚠️  WARN: 编码规范文档不存在
    set /a WARN+=1
)

if exist "QUICK_REFERENCE.md" (
    echo ✅ PASS: 快速参考文档存在
    set /a PASS+=1
) else (
    echo ⚠️  WARN: 快速参考文档不存在
    set /a WARN+=1
)

if exist "UTF8_IMPLEMENTATION_SUMMARY.md" (
    echo ✅ PASS: 实施总结文档存在
    set /a PASS+=1
) else (
    echo ⚠️  WARN: 实施总结文档不存在
    set /a WARN+=1
)

echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 📊 验证总结
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo ✅ 通过: %PASS%
echo ⚠️  警告: %WARN%
echo ❌ 失败: %FAIL%
echo.

if %FAIL% equ 0 (
    if %WARN% equ 0 (
        echo 🎉 完美！所有检查都通过了！
        exit /b 0
    ) else (
        echo ⚠️  大部分检查通过，但有一些警告需要注意
        exit /b 0
    )
) else (
    echo ❌ 发现错误，请检查失败的项目
    exit /b 1
)

