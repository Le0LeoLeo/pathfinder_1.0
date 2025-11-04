@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   ✅ 最終修復 - 所有問題已解決
echo ==========================================
echo.
echo 修復的問題清單:
echo.
echo 【問題 1】AI 識別成功但保存失敗
echo   ✅ 清理 JSON markdown 標記 (```json)
echo   ✅ 優先提取 achievement_type 字段
echo.
echo 【問題 2】目前資料檢視無法使用
echo   ✅ 支持無參數查看所有數據模式
echo   ✅ 按類型分組顯示
echo.
echo 【問題 3】履歷統計有問題
echo   ✅ 修正數據庫 SQL 字段名
echo   ✅ issueDate, awardDate, gradeLevel
echo.
echo 【問題 4】資料檢視顯示為空
echo   ✅ 重新創建 ResumeViewModel.kt
echo   ✅ 恢復 allResumeData Flow
echo.
echo 【問題 5】編譯失敗 - ConversationStage
echo   ✅ 重新創建 ConversationStage.kt
echo   ✅ 11個對話階段枚舉
echo.
echo 【問題 6】方法名衝突
echo   ✅ extractKeywords → extractMessageKeywords
echo   ✅ stageName → displayName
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
    echo 請將錯誤信息發送給我，我會繼續修復。
    pause
    exit /b 1
)

echo.
echo ✅ 編譯成功！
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
    echo   🎉 所有修復完成！應用已成功安裝！
    echo ==========================================
    echo.
    echo 📱 完整測試指南:
    echo.
    echo ╔════════════════════════════════════════╗
    echo ║  第1步: 添加測試數據（首次使用）      ║
    echo ╚════════════════════════════════════════╝
    echo   1. 打開應用 → 進入"履歷"
    echo   2. 點擊"新增資料"
    echo   3. 選擇"添加示例數據"
    echo   4. 等待添加完成（會添加：
    echo      • 3張證書
    echo      • 2個獎項
    echo      • 2條義工記錄（共50小時）
    echo      • 2份成績表）
    echo.
    echo ╔════════════════════════════════════════╗
    echo ║  第2步: 測試資料檢視功能              ║
    echo ╚════════════════════════════════════════╝
    echo   1. 返回履歷主頁
    echo   2. 點擊"目前資料檢視"按鈕
    echo.
    echo   ✅ 預期結果:
    echo   ┌────────────────────────────────────┐
    echo   │ 📊 數據統計                        │
    echo   │ 證書: 3 張                         │
    echo   │ 獎狀: 2 個                         │
    echo   │ 義工: 2 條                         │
    echo   │ 成績: 2 份                         │
    echo   │ ──────────────────────────────────│
    echo   │ 🏆 證書列表                        │
    echo   │ • 英語能力證書                     │
    echo   │   香港考試及評核局 - B級           │
    echo   │ • 數學奧林匹克證書                 │
    echo   │   香港數學教育學會 - 銀獎          │
    echo   │ • 急救證書                         │
    echo   │   香港紅十字會 - 合格              │
    echo   │                                    │
    echo   │ 🏅 獎狀列表                        │
    echo   │ • 優秀學生獎                       │
    echo   │   學校 - 校級                      │
    echo   │ • 創新科技比賽冠軍                 │
    echo   │   香港科技園 - 區級                │
    echo   │                                    │
    echo   │ 🤝 義工記錄                        │
    echo   │ • 社區清潔活動                     │
    echo   │   環保協會 - 30小時                │
    echo   │ • 老人院探訪                       │
    echo   │   社會福利署 - 20小時              │
    echo   │                                    │
    echo   │ 📚 成績記錄                        │
    echo   │ • 高一成績表                       │
    echo   │   上學期 - GPA: 3.8                │
    echo   │ • 高二成績表                       │
    echo   │   上學期 - GPA: 4.0                │
    echo   └────────────────────────────────────┘
    echo.
    echo ╔════════════════════════════════════════╗
    echo ║  第3步: 測試統計功能                  ║
    echo ╚════════════════════════════════════════╝
    echo   查看履歷主頁的統計卡片:
    echo   ✅ 證書：3 張
    echo   ✅ 獎項：2 個
    echo   ✅ 義工：50 小時
    echo   ✅ 成績：已加入（高一、高二）
    echo.
    echo ╔════════════════════════════════════════╗
    echo ║  第4步: 測試 AI 識別保存功能          ║
    echo ╚════════════════════════════════════════╝
    echo   1. 點擊"新增資料" → "上傳文件識別"
    echo   2. 選擇"獎狀"類型
    echo   3. 上傳一張獎狀圖片
    echo   4. AI 自動識別（會提取：
    echo      • 獎項名稱（優先從 achievement_type）
    echo      • 頒獎機構
    echo      • 獎項等級
    echo      • 日期）
    echo   5. 點擊"保存到履歷"
    echo.
    echo   ✅ 預期結果:
    echo   • 保存成功提示
    echo   • 獎項統計 +1
    echo   • 資料檢視中出現新數據
    echo.
    echo ╔════════════════════════════════════════╗
    echo ║  第5步: 測試 AI 助手對話追蹤          ║
    echo ╚════════════════════════════════════════╝
    echo   1. 進入"AI 助手"
    echo   2. 測試不同類型的對話:
    echo      • "我喜歡畫畫" → 識別為"興趣探索"
    echo      • "我擅長數學" → 識別為"能力評估"
    echo      • "我想當設計師" → 識別為"目標設定"
    echo      • "如何準備面試" → 識別為"面試準備"
    echo.
    echo   ✅ 預期結果:
    echo   • AI 回應包含階段提示
    echo   • 顯示諮詢進度百分比
    echo   • 提供針對性引導問題
    echo.
    echo ╔════════════════════════════════════════╗
    echo ║  第6步: 測試生成履歷功能              ║
    echo ╚════════════════════════════════════════╝
    echo   1. 點擊"生成履歷"
    echo   2. 選擇模板
    echo   3. 查看預覽
    echo.
    echo   ✅ 預期結果:
    echo   • 包含所有證書、獎項、義工、成績
    echo   • 格式正確
    echo   • 可以導出 PDF
    echo.
    echo ==========================================
    echo.
    echo 🔍 如需查看詳細運行日誌:
    echo   adb logcat -s ResumeViewModel DataManagementActivity ^
    echo                  ConversationStage IntelligentQAService ^
    echo                  DeepSeekAiService AiProcessingViewModel
    echo.
    echo 💡 所有修復文件:
    echo   • ConversationStage.kt (重新創建)
    echo   • ResumeViewModel.kt (重新創建)
    echo   • IntelligentQAService.kt (修復方法名衝突)
    echo   • DeepSeekAiService.kt (清理JSON標記)
    echo   • AiProcessingViewModel.kt (優化字段提取)
    echo   • DataManagementActivity.kt (支持查看所有數據)
    echo   • ResumeDao.kt (修正SQL字段名)
    echo.
    echo ==========================================
    echo.
) else (
    echo.
    echo ==========================================
    echo   ❌ 安裝失敗
    echo ==========================================
    echo.
    echo 可能原因:
    echo   1. 手機未連接
    echo   2. USB 調試未開啟
    echo   3. 設備授權問題
    echo.
    echo 解決方法:
    echo   1. 運行 'adb devices' 檢查設備
    echo   2. 手機上允許 USB 調試授權
    echo   3. 或手動安裝:
    echo      • 複製 app\build\outputs\apk\debug\app-debug.apk
    echo      • 傳送到手機
    echo      • 完全卸載舊版本
    echo      • 點擊 APK 文件安裝
    echo.
)

pause

