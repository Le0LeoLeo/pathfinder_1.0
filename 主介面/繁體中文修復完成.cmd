@echo off
chcp 65001 >nul
echo ========================================
echo   所有AI請求已改為繁體中文
echo ========================================
echo.
echo 📝 修復的AI服務：
echo   ✅ 千帆AI（大學入學信息）
echo   ✅ DeepSeek AI（學科分析）
echo   ✅ DeepSeek AI（新聞分析）
echo   ✅ DeepSeek AI（文檔識別）
echo.
echo 🔧 修復內容：
echo   - 提示詞改為繁體中文
echo   - JSON示例改為繁體中文
echo   - 添加明確要求："⚠️ 重要：必須使用繁體中文回答！"
echo.
echo ----------------------------------------
echo   開始編譯...
echo ----------------------------------------
echo.

call gradlew.bat clean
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
echo ✅ 繁體中文修復完成！
echo ========================================
echo.
echo 📱 測試建議：
echo   1. 大學詳情 → 入學 → AI獲取入學信息
echo   2. 大學詳情 → 學科 → AI分析學科優勢
echo   3. 履歷 → AI識別證書/獎狀
echo   4. 查看所有AI回覆是否為繁體中文
echo.
pause

