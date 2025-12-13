@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   完整修復並安裝
echo ==========================================
echo.
echo 📋 本次修復包含:
echo.
echo ✅ 修復1: AI 識別保存問題
echo    - 清理 AI 返回的 markdown 代碼塊標記
echo    - 正確提取 achievement_type 字段
echo    - 添加詳細調試日誌
echo.
echo ✅ 修復2: 資料檢視功能
echo    - 支持查看所有已保存的數據
echo    - 按類型分組顯示
echo    - 顯示統計信息
echo.
echo ==========================================
echo.

echo [步驟 1/4] 清理舊編譯文件...
call gradlew.bat clean

echo.
echo [步驟 2/4] 重新編譯 APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗！請查看錯誤信息
    pause
    exit /b 1
)

echo.
echo [步驟 3/4] 完全卸載舊應用...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [步驟 4/4] 安裝新應用...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   🎉 修復完成並安裝成功！
    echo ==========================================
    echo.
    echo 📱 完整測試流程:
    echo.
    echo 【測試1: AI 識別保存】
    echo   1. 打開應用 → 履歷
    echo   2. 點擊"新增資料" → "上傳文件識別"
    echo   3. 選擇"獎狀"類型
    echo   4. 上傳圖片（例如：蕭宥寧的獎狀）
    echo   5. 等待 AI 識別完成
    echo   6. 點擊"保存到履歷"
    echo   7. ✅ 應該成功保存！
    echo.
    echo 【測試2: 資料檢視】
    echo   1. 在履歷頁面
    echo   2. 點擊"目前資料檢視"按鈕
    echo   3. ✅ 應該顯示所有已保存的數據！
    echo   4. 查看數據統計和分組列表
    echo.
    echo 🔍 查看詳細日誌:
    echo   adb logcat -s AiProcessingViewModel DeepSeekAiService
    echo.
) else (
    echo.
    echo ❌ 安裝失敗
    echo.
    echo 可能原因:
    echo   • 手機未連接或未開啟 USB 調試
    echo   • 運行 'adb devices' 檢查設備
    echo.
    echo 手動安裝:
    echo   1. 複製 app\build\outputs\apk\debug\app-debug.apk 到手機
    echo   2. 點擊文件安裝
    echo.
)

pause


