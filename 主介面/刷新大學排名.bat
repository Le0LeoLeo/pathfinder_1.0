@echo off
chcp 65001 >nul
echo ========================================
echo 🎓 大學排名刷新工具
echo ========================================
echo.
echo 此工具將使用千帆 AI 獲取最新的大學排名數據
echo 並自動更新到 Firebase 數據庫
echo.
echo 功能說明：
echo   - 僅提交大學名稱給千帆 API
echo   - 批次處理（每批 15 所大學）
echo   - 自動更新 QS、THE、ARWU、台灣排名
echo   - 支援失敗重試
echo.
echo ========================================
echo.
echo 請確保：
echo   1. 手機已連接並開啟 USB 調試
echo   2. 應用已安裝在手機上
echo   3. 已配置千帆 API Key
echo.
echo ========================================
echo.

REM 檢查 ADB
where adb >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 錯誤：找不到 ADB，請確保 Android SDK 已安裝
    pause
    exit /b 1
)

REM 檢查設備連接
adb devices | findstr "device$" >nul
if %errorlevel% neq 0 (
    echo ❌ 錯誤：未檢測到 Android 設備
    echo.
    echo 請確保：
    echo   1. 手機已通過 USB 連接到電腦
    echo   2. 手機已開啟 USB 調試模式
    echo   3. 已授權此電腦進行調試
    echo.
    pause
    exit /b 1
)

echo ✅ 設備已連接
echo.

REM 選項菜單
echo 請選擇操作：
echo   1. 刷新所有大學排名（推薦）
echo   2. 查看刷新日誌
echo   3. 測試千帆 API 連接
echo   0. 退出
echo.
set /p choice="請輸入選項 (0-3): "

if "%choice%"=="1" goto refresh_all
if "%choice%"=="2" goto view_logs
if "%choice%"=="3" goto test_api
if "%choice%"=="0" goto end
goto invalid_choice

:refresh_all
echo.
echo ========================================
echo 🔄 開始刷新所有大學排名
echo ========================================
echo.
echo 正在啟動應用並執行刷新...
echo （此過程可能需要 5-10 分鐘，請耐心等待）
echo.

REM 啟動應用並觸發刷新（需要在應用中添加對應的 Activity 或 Broadcast Receiver）
adb shell am broadcast -a com.youthcareerguide.REFRESH_RANKINGS

echo.
echo 正在監控刷新進度...
echo （按 Ctrl+C 可停止監控，但刷新會繼續在後台執行）
echo.

adb logcat -s "UniversityRankingRefresh:D" "UniversityRankingRefresh:I" "UniversityRankingRefresh:W" "UniversityRankingRefresh:E"

goto end

:view_logs
echo.
echo ========================================
echo 📋 查看刷新日誌
echo ========================================
echo.
echo 正在獲取最近的刷新日誌...
echo （按 Ctrl+C 可退出）
echo.

adb logcat -d -s "UniversityRankingRefresh:D" "UniversityRankingRefresh:I" "UniversityRankingRefresh:W" "UniversityRankingRefresh:E" | findstr /C:"刷新" /C:"成功" /C:"失敗" /C:"批次"

goto end

:test_api
echo.
echo ========================================
echo 🧪 測試千帆 API 連接
echo ========================================
echo.
echo 正在測試 API 連接...
echo.

REM 發送測試請求
adb shell am broadcast -a com.youthcareerguide.TEST_QIANFAN_API

timeout /t 3 /nobreak >nul

echo.
echo 查看測試結果：
adb logcat -d -s "UniversityRankingRefresh:D" "UniversityRankingRefresh:E" | findstr /C:"測試" /C:"API" /C:"連接"

goto end

:invalid_choice
echo.
echo ❌ 無效的選項，請重新運行腳本
pause
exit /b 1

:end
echo.
echo ========================================
echo 💡 提示
echo ========================================
echo.
echo 如需手動刷新，可以在應用中：
echo   1. 進入大學列表頁面
echo   2. 下拉刷新
echo   3. 長按「設置」圖標選擇「刷新排名」
echo.
echo 排名數據來源：
echo   - QS 世界大學排名
echo   - THE 世界大學排名
echo   - 軟科世界大學學術排名 (ARWU)
echo   - 台灣地區排名
echo.
echo ========================================
pause

