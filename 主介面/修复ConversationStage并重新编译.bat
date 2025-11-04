@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   🔧 修復 ConversationStage + ViewModel
echo ==========================================
echo.
echo 問題診斷:
echo   ❌ ConversationStage.kt 文件為空
echo   ❌ ResumeViewModel.kt 文件為空
echo   ❌ IntelligentQAService 引用錯誤
echo.
echo 修復內容:
echo   ✅ 重新創建 ConversationStage.kt（完整enum）
echo   ✅ 重新創建 ResumeViewModel.kt（完整ViewModel）
echo   ✅ 修復 IntelligentQAService 引用:
echo      • detectFromKeywords → detectFromMessage
echo      • stageName → displayName  
echo      • keyPhrases → extractKeywords()
echo      • keyObjective → displayName + guidingQuestions
echo   ✅ 添加 extractKeywords() 輔助方法
echo.
echo ==========================================
echo.

echo [步驟 1/4] 清理舊編譯緩存...
call gradlew.bat clean

echo.
echo [步驟 2/4] 重新編譯 APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ==========================================
    echo   ❌ 編譯失敗！
    echo ==========================================
    echo.
    echo 請檢查上方錯誤信息
    pause
    exit /b 1
)

echo.
echo [步驟 3/4] 完全卸載舊應用...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [步驟 4/4] 安裝新應用...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ==========================================
    echo   🎉 所有修復完成並安裝成功！
    echo ==========================================
    echo.
    echo 📱 完整測試流程:
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試1: AI助手對話追蹤功能         │
    echo └─────────────────────────────────────┘
    echo   1. 打開 AI 助手
    echo   2. 測試多輪對話
    echo   3. 查看對話階段識別:
    echo      ✅ 兴趣探索
    echo      ✅ 能力评估
    echo      ✅ 目标设定
    echo      ✅ 路径规划
    echo      ✅ 行动建议
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試2: 履歷數據檢視               │
    echo └─────────────────────────────────────┘
    echo   1. 進入"履歷" → "新增資料"
    echo   2. 添加示例數據（或上傳真實數據）
    echo   3. 點擊"目前資料檢視"
    echo   4. ✅ 應該正常顯示所有數據
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試3: 統計功能                   │
    echo └─────────────────────────────────────┘
    echo   查看主頁統計卡片:
    echo   ✅ 證書數量
    echo   ✅ 獎項數量
    echo   ✅ 義工時數
    echo   ✅ 成績報告
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試4: AI識別保存                 │
    echo └─────────────────────────────────────┘
    echo   1. 上傳獎狀圖片
    echo   2. AI 識別
    echo   3. 保存到履歷
    echo   4. ✅ 檢查數據檢視中是否出現
    echo.
    echo 🔍 查看詳細日誌:
    echo   adb logcat -s ConversationStage ResumeViewModel IntelligentQAService
    echo.
    echo ==========================================
    echo.
    echo 💡 修復說明:
    echo.
    echo   ConversationStage.kt（重新創建）:
    echo   • 11個對話階段枚舉（INITIAL, INTEREST_EXPLORATION等）
    echo   • detectFromMessage() - 智能檢測對話階段
    echo   • getGuidingQuestions() - 獲取每個階段的引導問題
    echo.
    echo   ResumeViewModel.kt（重新創建）:
    echo   • allResumeData Flow - 整合所有履歷數據
    echo   • 正確的 type 字段映射（證書/獎狀/義工/成績）
    echo   • addSampleData() - 快速添加測試數據
    echo.
    echo   IntelligentQAService.kt（修復引用）:
    echo   • extractKeywords() - 從消息提取關鍵詞
    echo   • buildStageGuidedPrompt() - 使用正確的屬性
    echo.
) else (
    echo.
    echo ==========================================
    echo   ❌ 安裝失敗
    echo ==========================================
    echo.
    echo 可能原因:
    echo   • 手機未連接或未開啟 USB 調試
    echo   • 運行 'adb devices' 檢查設備
    echo.
)

pause

