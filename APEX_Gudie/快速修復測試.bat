@echo off
chcp 65001 > nul
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  🔧 OCR 功能增強修復 - 快速測試腳本                     ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 📋 已完成的修復：
echo    ✅ Material3 版本升級 (1.1.2 → 1.2.1)
echo    ✅ ResumeDatabase 版本升級 (3 → 4)
echo    ✅ OCR Context 參數修復
echo    ✅ 網路檢測與自動重試 (3次)
echo    ✅ 友好錯誤提示與開發模式
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.

echo [步驟 1/4] 清理專案...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
call gradlew.bat clean
if errorlevel 1 (
    echo.
    echo ❌ 清理失敗！
    echo.
    pause
    exit /b 1
)
echo ✅ 清理完成
echo.

echo [步驟 2/4] 編譯 Debug 版本...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
call gradlew.bat assembleDebug
if errorlevel 1 (
    echo.
    echo ❌ 編譯失敗！
    echo.
    echo 💡 請檢查：
    echo    1. 是否有編譯錯誤
    echo    2. 網絡連接是否正常（需要下載依賴）
    echo    3. 查看上面的錯誤訊息
    echo.
    pause
    exit /b 1
)
echo ✅ 編譯完成
echo.

echo [步驟 3/4] 檢查設備連接...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
adb devices
echo.
echo 💡 如果上面沒有顯示設備，請：
echo    1. 確保 USB 調試已開啟
echo    2. 設備已連接到電腦
echo    3. 已授權 USB 調試
echo.
set /p continue="是否繼續安裝？(Y/N): "
if /i not "%continue%"=="Y" (
    echo.
    echo 已取消安裝
    pause
    exit /b 0
)
echo.

echo [步驟 4/4] 安裝應用...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
call gradlew.bat installDebug
if errorlevel 1 (
    echo.
    echo ❌ 安裝失敗！
    echo.
    echo 💡 請檢查：
    echo    1. 設備是否正確連接
    echo    2. USB 調試是否已開啟
    echo    3. 是否授權了 USB 調試
    echo.
    pause
    exit /b 1
)
echo ✅ 安裝完成
echo.

echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo 🎉 所有步驟完成！
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  📋 測試檢查清單                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo □ 1. 啟動應用
echo □ 2. 點擊「履歷」按鈕
echo □ 3. 檢查：是否成功進入履歷頁面？
echo      └─ ✅ 應該成功（Material3 問題已修復）
echo.
echo □ 4. 點擊「上傳文檔」按鈕
echo □ 5. 選擇一個測試文件（PDF/JPG/PNG）
echo □ 6. 檢查：是否不再顯示 Room 錯誤？
echo      └─ ✅ 應該不再顯示 "Room cannot verify" 錯誤
echo.
echo □ 7. 檢查：文件是否成功上傳？
echo      └─ ✅ 應該可以看到文件名
echo.
echo □ 8. 【新功能測試】上傳圖片文件（JPG/PNG）
echo □ 9. 檢查：是否自動執行 OCR 識別？
echo      ├─ ✅ 有網路：應該識別圖片文字
echo      ├─ ⚠️ 無網路：應該顯示友好錯誤或測試數據
echo      └─ 🔄 網路不穩：應該看到自動重試（最多3次）
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo 💡 提示：
echo    • 首次運行可能會清空舊的履歷數據（這是正常的）
echo    • OCR 識別需要網路連接（或開發模式會返回測試數據）
echo    • 如果遇到問題，請查看：🔍 OCR系統對比分析.md
echo.
echo 🧪 開發模式特性：
echo    • 無網路時自動返回測試數據（模擬履歷）
echo    • 網路錯誤時自動重試 3 次（延遲 2s, 4s, 6s）
echo    • 詳細的錯誤診斷和解決建議
echo.
echo 📞 如果仍有問題，請提供：
echo    1. 錯誤截圖
echo    2. logcat 日誌（運行：adb logcat -d -s BaiduOcrService ^> ocr_error.txt）
echo    3. 網路環境說明（WiFi/行動數據/無網路）
echo.
pause

