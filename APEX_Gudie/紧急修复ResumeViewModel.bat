@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   🚨 緊急修復 ResumeViewModel
echo ==========================================
echo.
echo 問題: 資料檢視顯示為空
echo 原因: ResumeViewModel.kt 文件損壞/為空
echo.
echo 修復內容:
echo   ✅ 重新創建 ResumeViewModel.kt
echo   ✅ 恢復 allResumeData 數據流
echo   ✅ 正確設置 type 字段（證書/獎狀/義工/成績）
echo   ✅ 添加示例數據功能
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
    echo 【重要：先清除舊數據】
    echo   由於 ViewModel 重新創建，建議：
    echo   1. 進入應用 → 履歷
    echo   2. 點擊"新增資料" → "添加示例數據"
    echo   3. 等待數據添加完成
    echo.
    echo 【測試資料檢視】
    echo   1. 點擊"目前資料檢視"
    echo   2. ✅ 應該正常顯示所有數據！
    echo   3. 查看統計：
    echo      • 證書: 3 張
    echo      • 獎狀: 2 個
    echo      • 義工: 50 小時
    echo      • 成績: 2 份
    echo.
    echo 【查看詳細列表】
    echo   • 🏆 證書列表
    echo   • 🏅 獎狀列表
    echo   • 🤝 義工記錄
    echo   • 📚 成績記錄
    echo.
) else (
    echo.
    echo ❌ 安裝失敗
    echo 請檢查設備連接
    echo.
)

pause

