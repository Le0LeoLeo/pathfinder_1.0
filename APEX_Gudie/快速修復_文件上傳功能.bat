@echo off
chcp 65001 >nul
echo.
echo ╔═══════════════════════════════════════════════════════════╗
echo ║      🔧 快速修復 - 文件上傳功能                          ║
echo ╚═══════════════════════════════════════════════════════════╝
echo.

set "PROJECT_DIR=%~dp0"
cd /d "%PROJECT_DIR%"

echo [步驟 1/5] 檢查百度 OCR API 配置...
echo ----------------------------------------
if exist "local.properties" (
    findstr /C:"BAIDU_OCR_API_KEY" local.properties >nul
    if errorlevel 1 (
        echo ❌ local.properties 中缺少 BAIDU_OCR_API_KEY
        echo.
        echo 請在 local.properties 文件中添加：
        echo BAIDU_OCR_API_KEY=你的百度OCR API Key
        echo BAIDU_OCR_SECRET_KEY=你的百度OCR Secret Key
        echo.
        pause
        exit /b 1
    ) else (
        echo ✅ BAIDU_OCR_API_KEY 已配置
    )
) else (
    echo ❌ 找不到 local.properties 文件
    echo 請創建 local.properties 並添加百度 OCR API 配置
    pause
    exit /b 1
)
echo.

echo [步驟 2/5] 清理舊的構建緩存...
echo ----------------------------------------
echo 清理 build 目錄...
if exist "app\build\intermediates" (
    rd /s /q "app\build\intermediates" 2>nul
    echo ✅ 已清理 app 模組緩存
)
if exist "feature\resume\build\intermediates" (
    rd /s /q "feature\resume\build\intermediates" 2>nul
    echo ✅ 已清理 resume 模組緩存
)
echo.

echo [步驟 3/5] 編譯應用...
echo ----------------------------------------
echo 正在編譯，請稍候...
call gradlew.bat :app:assembleDebug --warning-mode all 2>&1 | findstr /C:"BUILD SUCCESSFUL" /C:"BUILD FAILED" /C:"error" /C:"Error"
if errorlevel 1 (
    echo ❌ 編譯失敗
    echo 請查看完整日誌: gradlew.bat :app:assembleDebug
    pause
    exit /b 1
) else (
    echo ✅ 編譯成功
)
echo.

echo [步驟 4/5] 檢查設備連接...
echo ----------------------------------------
adb devices | findstr /R "device$" >nul
if errorlevel 1 (
    echo ❌ 沒有檢測到連接的設備
    echo 請連接 Android 設備或啟動模擬器
    pause
    exit /b 1
) else (
    echo ✅ 設備已連接
)
echo.

echo [步驟 5/5] 安裝並啟動應用...
echo ----------------------------------------
echo 正在安裝應用...
adb install -r "app\build\outputs\apk\debug\app-debug.apk" 2>&1 | findstr /C:"Success" /C:"INSTALL_FAILED"
if errorlevel 1 (
    echo ⚠️ 安裝可能失敗，嘗試清除舊數據...
    adb shell pm clear com.youthcareerguide.app
    adb install -r "app\build\outputs\apk\debug\app-debug.apk"
)

echo.
echo ✅ 安裝完成
echo.
echo 正在啟動應用...
adb shell am start -n com.youthcareerguide.app/.MainActivity
echo.

echo ╔═══════════════════════════════════════════════════════════╗
echo ║  ✅ 修復流程完成！                                        ║
echo ╚═══════════════════════════════════════════════════════════╝
echo.
echo 📋 測試步驟：
echo   1. 在應用中進入「履歷」功能
echo   2. 點擊「新增資料」
echo   3. 選擇「上傳文件識別」
echo   4. 上傳一張圖片（JPG/PNG）
echo   5. 查看是否能提取文字
echo.
echo 🔍 查看日誌（另開終端執行）：
echo   adb logcat -s DocumentUpload:* BaiduOcr:* OCR:*
echo.

pause


