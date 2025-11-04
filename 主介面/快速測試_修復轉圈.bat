@echo off
chcp 65001 >nul
echo.
echo ========================================
echo   🔧 修復加載轉圈問題 - 快速測試
echo ========================================
echo.
echo 📋 修復內容：
echo   ✅ 修復 UserBasicInfoViewModel 加載問題
echo   ✅ 修復 ResumeViewModel 加載問題
echo   ✅ 解決加載動畫持續顯示問題
echo.
echo ========================================
echo   開始編譯和安裝...
echo ========================================
echo.

cd /d "%~dp0"

echo [1/3] 清理專案...
call gradlew.bat clean

echo.
echo [2/3] 編譯專案...
call gradlew.bat assembleDebug

echo.
echo [3/3] 安裝到設備...
call gradlew.bat installDebug

echo.
echo ========================================
echo   ✅ 安裝完成！
echo ========================================
echo.
echo 📝 測試步驟：
echo.
echo   1. 打開應用
echo   2. 點擊底部的「履歷」標籤
echo   3. 檢查：
echo      ✅ 加載動畫應該在 1-2 秒內消失
echo      ✅ 看到完整的履歷統計卡片
echo      ✅ 看到「快速操作」按鈕
echo      ✅ 沒有持續的轉圈動畫
echo.
echo ========================================
echo.
echo 按任意鍵關閉...
pause >nul


