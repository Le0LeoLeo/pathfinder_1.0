@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   修復履歷統計功能
echo ==========================================
echo.
echo 問題: 履歷統計數據無法正確顯示
echo 原因: 數據庫查詢字段名與實際表結構不匹配
echo.
echo 修復內容:
echo   1. Certificate: dateObtained → issueDate ✅
echo   2. Award: dateReceived → awardDate ✅
echo   3. GradeReport: level → gradeLevel ✅
echo   4. VolunteerHours: 添加 COALESCE 避免 NULL ✅
echo.
echo ==========================================
echo.

echo [步驟 1/3] 編譯 APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗！
    pause
    exit /b 1
)

echo.
echo [步驟 2/3] 卸載舊版本...
adb uninstall com.youthcareerguide.app 2>nul

echo.
echo [步驟 3/3] 安裝新版本...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   ✅ 修復完成並安裝成功！
    echo ==========================================
    echo.
    echo 📱 測試步驟:
    echo.
    echo 【測試統計功能】
    echo   1. 打開應用 → 進入"履歷"
    echo   2. 查看統計數據：
    echo      • 證書數量
    echo      • 獎項數量
    echo      • 義工時數
    echo      • 成績狀態（高一/高二/高三）
    echo   3. ✅ 應該正確顯示數字！
    echo.
    echo 【添加測試數據】
    echo   1. 點擊"新增資料" → "添加示例數據"
    echo   2. 確認添加
    echo   3. 查看統計更新：
    echo      • 證書：3 張
    echo      • 獎項：2 個
    echo      • 義工：50 小時
    echo      • 成績：高一、高二已加入
    echo.
    echo 【查看詳細數據】
    echo   1. 點擊"目前資料檢視"
    echo   2. 查看所有已保存的數據
    echo   3. 確認數據完整顯示
    echo.
) else (
    echo.
    echo ❌ 安裝失敗
    echo 請檢查設備連接
    echo.
)

pause


