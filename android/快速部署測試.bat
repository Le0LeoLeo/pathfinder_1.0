@echo off
chcp 65001 >nul
echo ========================================
echo   澳門升學 AI 助手 - 雙功能系統部署
echo ========================================
echo.

:: 檢查是否在正確目錄
if not exist "gradlew.bat" (
    echo ❌ 錯誤：請在 android 目錄下運行此腳本
    pause
    exit /b 1
)

echo 📦 步驟 1/4：清理舊構建文件...
call gradlew.bat clean
if errorlevel 1 (
    echo ❌ 清理失敗
    pause
    exit /b 1
)
echo ✅ 清理完成
echo.

echo 🔨 步驟 2/4：編譯 Debug APK...
call gradlew.bat assembleDebug
if errorlevel 1 (
    echo ❌ 編譯失敗
    pause
    exit /b 1
)
echo ✅ 編譯成功
echo.

echo 📱 步驟 3/4：檢查設備連接...
adb devices
echo.
echo 請確認上方有設備顯示（狀態為 device）
pause

echo 🚀 步驟 4/4：安裝到設備...
adb install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 (
    echo ❌ 安裝失敗，嘗試先卸載舊版本...
    adb uninstall com.macau.university.chatbot
    echo 重新安裝...
    adb install app\build\outputs\apk\debug\app-debug.apk
)
echo ✅ 安裝成功
echo.

echo ========================================
echo   ✨ 部署完成！
echo ========================================
echo.
echo 📱 現在可以在手機上測試兩個功能：
echo    1️⃣  升學途徑諮詢（藍色 Tab）
echo    2️⃣  專業選擇輔導（紫色 Tab）
echo.
echo 💡 測試建議：
echo    • 先測試「升學途徑」，輸入「我是高二學生」
echo    • 切換到「專業選擇」，點擊「我理科比較好」
echo    • 來回切換，確認對話記錄獨立保存
echo.
echo 📊 查看日誌（可選）：
echo    adb logcat ^| findstr "MajorSelectionService IntelligentQAService"
echo.
pause

