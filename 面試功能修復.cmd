@echo off
chcp 65001 >nul
echo ========================================
echo   面試功能修復完成
echo ========================================
echo.
echo 🔧 修復內容：
echo   ✅ 第二輪問題開始緊密結合用戶回答
echo   ✅ 面試問題可結合2024-2025年時事
echo   ✅ 改為繁體中文提示詞
echo   ✅ 添加詳細的回答分析
echo.
echo 📝 修復的方法：
echo   - buildFollowUpQuestionPrompt() - 完全重寫
echo   - buildCombinedPrompt() - 大幅改進
echo.
echo ----------------------------------------
echo   開始編譯...
echo ----------------------------------------
echo.

call gradlew.bat :app:assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗！
    pause
    exit /b 1
)

echo.
echo ----------------------------------------
echo   準備安裝...
echo ----------------------------------------
echo.

adb uninstall com.youthcareerguide.app 2>nul
adb install app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 安裝失敗！
    pause
    exit /b 1
)

echo.
echo ========================================
echo ✅ 面試功能修復完成！
echo ========================================
echo.
echo 📱 測試步驟：
echo   1. 打開應用 → 面試準備 → 開始模擬面試
echo   2. 回答第一個問題（例如：「我用Python做數據分析」）
echo   3. 檢查第二個問題是否緊密關聯你的回答
echo   4. 檢查是否結合了時事（如AI、雲端等趨勢）
echo   5. 繼續對話，每個問題都應該關聯前一個回答
echo.
echo 📋 預期效果：
echo   修復前：
echo   Q1: 介紹技術背景
echo   A1: 我用Python做數據分析
echo   Q2: 你對項目管理有什麼看法？❌（沒關聯）
echo.
echo   修復後：
echo   Q1: 介紹技術背景
echo   A1: 我用Python做數據分析
echo   Q2: 能分享一個用Python處理複雜數據的案例嗎？✅
echo       在2024年有很多新的數據分析工具...✅（結合時事）
echo.
echo 📋 查看日誌（如果需要）：
echo   adb logcat -s BaiduAIService:D InterviewActivity:D
echo.
pause

