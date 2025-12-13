@echo off
chcp 65001 > nul
echo ========================================
echo ✅ 最終修復 - 編譯並測試
echo ========================================
echo.

echo 📝 修復內容:
echo   ✅ 移除 ResumeViewModel init 塊自動初始化
echo   ✅ 添加 initialize() 延遲初始化方法
echo   ✅ 在 LaunchedEffect 中安全初始化
echo   ✅ 加強 Flow 異常處理 (.catch)
echo   ✅ 修復所有導航參數
echo.

pause

echo.
echo ========================================
echo [1/5] 清理並編譯
echo ========================================
call gradlew.bat clean :app:assembleDebug
if errorlevel 1 (
    echo.
    echo ❌ 編譯失敗
    pause
    exit /b 1
)

echo.
echo ========================================
echo [2/5] 安裝到設備
echo ========================================
adb install -r app\build\outputs\apk\debug\app-debug.apk
if errorlevel 1 (
    echo.
    echo ❌ 安裝失敗
    pause
    exit /b 1
)

echo.
echo ========================================
echo [3/5] 清除應用數據和日誌
echo ========================================
adb shell pm clear com.youthcareerguide.app
adb logcat -c
echo ✅ 已清除

timeout /t 1 /nobreak > nul

echo.
echo ========================================
echo [4/5] 啟動應用
echo ========================================
adb shell am start -n com.youthcareerguide.app/com.youthcareerguide.app.MainActivity

timeout /t 3 /nobreak > nul

echo.
echo ========================================
echo [5/5] 監控日誌（按 Ctrl+C 停止）
echo ========================================
echo.
echo 📱 請在手機上測試:
echo    1. 點擊「履歷」進入新履歷功能
echo    2. 確認不再崩潰 ✅
echo    3. 測試所有按鈕功能
echo    4. 測試文檔上傳
echo.
echo 💡 日誌將顯示在下方
echo.

REM 捕獲所有錯誤日誌和應用日誌
adb logcat *:E AndroidRuntime:E System.err:W com.youthcareerguide.app:V

echo.
echo ========================================
echo 測試完成
echo ========================================
pause


