@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ╔═══════════════════════════════════════════════════════╗
echo ║   🔧 百度 OCR API 配置檢查工具                        ║
echo ╚═══════════════════════════════════════════════════════╝
echo.

:: 檢查 local.properties 文件是否存在
echo [1/5] 檢查 local.properties 文件...
if not exist "local.properties" (
    echo ❌ local.properties 文件不存在！
    echo.
    echo 正在創建 local.properties 文件...
    (
        echo ## This file must *NOT* be checked into Version Control Systems,
        echo # as it contains information specific to your local configuration.
        echo #
        echo # Location of the SDK. This is only used by Gradle.
        echo sdk.dir=C\:\\Users\\%USERNAME%\\AppData\\Local\\Android\\Sdk
        echo.
        echo # 百度 OCR API 配置
        echo # 請到 https://console.bce.baidu.com/ai/#/ai/ocr/overview/index 申請
        echo BAIDU_OCR_API_KEY=your_api_key_here
        echo BAIDU_OCR_SECRET_KEY=your_secret_key_here
    ) > local.properties
    echo ✅ 已創建 local.properties 模板文件
    echo.
    echo ⚠️  請編輯 local.properties 文件，填入您的百度 OCR API 密鑰
    echo.
    pause
    exit /b 1
)

echo ✅ local.properties 文件存在

:: 檢查 API Key 配置
echo.
echo [2/5] 檢查百度 OCR API Key 配置...

set "API_KEY_FOUND=0"
set "SECRET_KEY_FOUND=0"
set "API_KEY_VALUE="
set "SECRET_KEY_VALUE="

for /f "tokens=1,* delims==" %%a in (local.properties) do (
    set "line=%%a"
    set "value=%%b"
    
    if "!line!"=="BAIDU_OCR_API_KEY" (
        set "API_KEY_FOUND=1"
        set "API_KEY_VALUE=!value!"
    )
    
    if "!line!"=="BAIDU_OCR_SECRET_KEY" (
        set "SECRET_KEY_FOUND=1"
        set "SECRET_KEY_VALUE=!value!"
    )
)

:: 驗證 API Key
if "!API_KEY_FOUND!"=="0" (
    echo ❌ 未找到 BAIDU_OCR_API_KEY 配置
    echo.
    echo 請在 local.properties 文件中添加：
    echo BAIDU_OCR_API_KEY=your_api_key_here
    echo.
    set "CONFIG_ERROR=1"
) else (
    if "!API_KEY_VALUE!"=="your_api_key_here" (
        echo ⚠️  BAIDU_OCR_API_KEY 還是默認值，請修改為實際的 API Key
        set "CONFIG_ERROR=1"
    ) else if "!API_KEY_VALUE!"=="" (
        echo ❌ BAIDU_OCR_API_KEY 為空
        set "CONFIG_ERROR=1"
    ) else (
        echo ✅ BAIDU_OCR_API_KEY 已配置
        echo    值: !API_KEY_VALUE:~0,10!...（已隱藏部分內容）
    )
)

:: 驗證 Secret Key
if "!SECRET_KEY_FOUND!"=="0" (
    echo ❌ 未找到 BAIDU_OCR_SECRET_KEY 配置
    echo.
    echo 請在 local.properties 文件中添加：
    echo BAIDU_OCR_SECRET_KEY=your_secret_key_here
    echo.
    set "CONFIG_ERROR=1"
) else (
    if "!SECRET_KEY_VALUE!"=="your_secret_key_here" (
        echo ⚠️  BAIDU_OCR_SECRET_KEY 還是默認值，請修改為實際的 Secret Key
        set "CONFIG_ERROR=1"
    ) else if "!SECRET_KEY_VALUE!"=="" (
        echo ❌ BAIDU_OCR_SECRET_KEY 為空
        set "CONFIG_ERROR=1"
    ) else (
        echo ✅ BAIDU_OCR_SECRET_KEY 已配置
        echo    值: !SECRET_KEY_VALUE:~0,10!...（已隱藏部分內容）
    )
)

:: 如果配置有錯誤，提供幫助信息並退出
if defined CONFIG_ERROR (
    echo.
    echo ═══════════════════════════════════════════════════════
    echo ❌ 配置不完整或有錯誤！
    echo ═══════════════════════════════════════════════════════
    echo.
    echo 📖 如何獲取百度 OCR API Key：
    echo.
    echo 1. 訪問 https://console.bce.baidu.com/ai/#/ai/ocr/overview/index
    echo 2. 登錄或註冊百度智能雲賬號
    echo 3. 創建應用
    echo 4. 複製 API Key 和 Secret Key
    echo 5. 粘貼到 local.properties 文件中
    echo.
    echo 📝 local.properties 格式：
    echo.
    echo    BAIDU_OCR_API_KEY=你的API_Key
    echo    BAIDU_OCR_SECRET_KEY=你的Secret_Key
    echo.
    echo ═══════════════════════════════════════════════════════
    pause
    exit /b 1
)

:: 檢查 BuildConfig
echo.
echo [3/5] 檢查 BuildConfig.java 配置...

set "BUILDCONFIG_PATH=app\build\generated\source\buildConfig\debug\com\youthcareerguide\app\BuildConfig.java"

if not exist "!BUILDCONFIG_PATH!" (
    echo ⚠️  BuildConfig.java 尚未生成
    echo    這是正常的，BuildConfig 會在編譯時生成
) else (
    echo ✅ BuildConfig.java 存在
    
    findstr /C:"BAIDU_OCR_API_KEY" "!BUILDCONFIG_PATH!" >nul 2>&1
    if errorlevel 1 (
        echo ⚠️  BuildConfig 中未找到 BAIDU_OCR_API_KEY
        echo    需要重新編譯以更新 BuildConfig
    ) else (
        echo ✅ BuildConfig 包含 BAIDU_OCR_API_KEY
    )
)

:: 檢查 build.gradle 配置
echo.
echo [4/5] 檢查 build.gradle 配置...

set "BUILD_GRADLE_FOUND=0"

findstr /C:"BAIDU_OCR_API_KEY" "app\build.gradle" >nul 2>&1
if not errorlevel 1 (
    set "BUILD_GRADLE_FOUND=1"
)

findstr /C:"BAIDU_OCR_API_KEY" "app\build.gradle.kts" >nul 2>&1
if not errorlevel 1 (
    set "BUILD_GRADLE_FOUND=1"
)

if "!BUILD_GRADLE_FOUND!"=="1" (
    echo ✅ build.gradle 中已配置 BuildConfig 字段
) else (
    echo ⚠️  build.gradle 中可能缺少 BuildConfig 配置
    echo.
    echo 請確保 app/build.gradle 中包含：
    echo.
    echo     android {
    echo         defaultConfig {
    echo             buildConfigField "String", "BAIDU_OCR_API_KEY", "\"${project.findProperty('BAIDU_OCR_API_KEY') ?: ''}\""
    echo             buildConfigField "String", "BAIDU_OCR_SECRET_KEY", "\"${project.findProperty('BAIDU_OCR_SECRET_KEY') ?: ''}\""
    echo         }
    echo     }
)

:: 網絡連接測試
echo.
echo [5/5] 測試百度 OCR API 連接...
echo （可選，按 Ctrl+C 跳過）
echo.

timeout /t 2 >nul

curl --version >nul 2>&1
if not errorlevel 1 (
    echo 正在測試連接到百度 OCR API...
    curl -s -m 5 "https://aip.baidubce.com" >nul 2>&1
    if not errorlevel 1 (
        echo ✅ 網絡連接正常，可以訪問百度 OCR API
    ) else (
        echo ⚠️  無法連接到百度 OCR API
        echo    請檢查網絡連接或防火牆設置
    )
) else (
    echo ℹ️  未安裝 curl，跳過網絡測試
)

:: 總結
echo.
echo ╔═══════════════════════════════════════════════════════╗
echo ║   ✅ 配置檢查完成                                     ║
echo ╚═══════════════════════════════════════════════════════╝
echo.
echo 📋 檢查總結：
echo    • local.properties: ✅ 存在且已配置
echo    • API Key: ✅ 已設置
echo    • Secret Key: ✅ 已設置
echo.
echo 🚀 下一步：
echo    1. 運行「✅ 一鍵修復並測試.bat」編譯並安裝應用
echo    2. 在應用中測試文件上傳和 OCR 識別功能
echo    3. 查看日誌確認 OCR 是否正常工作
echo.
echo 📊 監控日誌命令：
echo    adb logcat -s DocumentUploadViewModel:* BaiduOcrService:* *:E
echo.

pause

endlocal


