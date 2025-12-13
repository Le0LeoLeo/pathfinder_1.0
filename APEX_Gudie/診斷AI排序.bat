@echo off
chcp 65001 >nul
echo.
echo ====================================
echo 🔍 診斷 AI 排序功能
echo ====================================
echo.
echo 📱 準備工作：
echo    1. 確保應用已啟動
echo    2. 導航到大學列表頁面
echo    3. 準備點擊「🚀 AI 一次性刷新排名」按鈕
echo.
pause
echo.
echo 🗑️  清空日誌...
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" logcat -c
echo.
echo 📊 開始監控日誌（按 Ctrl+C 停止）...
echo.
echo ✋ 現在請在應用中點擊「🚀 AI 一次性刷新排名」按鈕！
echo.
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" logcat -v time | findstr /I "UniversityScreen UniversityListViewModel RankingRefreshService refreshRankingsBatch 🔵"

