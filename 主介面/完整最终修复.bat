@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   🎯 完整最終修復（包含 ViewModel）
echo ==========================================
echo.
echo 📋 本次修復包含以下五個主要問題:
echo.
echo ✅ 修復1: AI 識別保存功能
echo    • 清理 JSON markdown 標記
echo    • 正確提取 achievement_type 字段
echo.
echo ✅ 修復2: 資料檢視功能  
echo    • 支持無參數查看所有數據模式
echo    • 按類型分組顯示
echo.
echo ✅ 修復3: 履歷統計功能
echo    • 修正數據庫查詢字段名
echo    • Certificate: issueDate
echo    • Award: awardDate
echo    • GradeReport: gradeLevel
echo.
echo ✅ 修復4: AndroidManifest 注册
echo    • 添加 DataManagementActivity
echo.
echo ✅ 修復5: ResumeViewModel 恢復
echo    • 重新創建完整 ViewModel
echo    • 修復 allResumeData 數據流
echo    • 正確設置 type 字段
echo.
echo ==========================================
echo.

echo [步驟 1/4] 清理舊編譯文件...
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
    echo 請查看錯誤信息並解決問題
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
    echo │  第1步: 添加示例數據                │
    echo └─────────────────────────────────────┘
    echo   1. 打開應用 → 進入"履歷"
    echo   2. 點擊"新增資料" → "添加示例數據"
    echo   3. 確認添加
    echo   4. 等待數據添加完成
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  第2步: 查看統計更新                │
    echo └─────────────────────────────────────┘
    echo   應該顯示：
    echo   ✅ 證書：3 張
    echo   ✅ 獎項：2 個  
    echo   ✅ 義工：50 小時
    echo   ✅ 成績：高一、高二已加入
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  第3步: 測試資料檢視功能            │
    echo └─────────────────────────────────────┘
    echo   1. 點擊"目前資料檢視"按鈕
    echo   2. ✅ 應該正常顯示所有數據！
    echo   3. 查看完整列表：
    echo      📊 數據統計
    echo      證書: 3 張
    echo      獎狀: 2 個
    echo      義工: 50 條
    echo      成績: 2 份
    echo      ──────────────
    echo      🏆 證書列表
    echo      • 英語能力證書
    echo      • 數學奧林匹克證書
    echo      • 急救證書
    echo      🏅 獎狀列表
    echo      • 優秀學生獎
    echo      • 創新科技比賽冠軍
    echo      🤝 義工記錄
    echo      • 社區清潔活動
    echo      • 老人院探訪
    echo      📚 成績記錄
    echo      • 高一成績表
    echo      • 高二成績表
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  第4步: 測試 AI 識別保存            │
    echo └─────────────────────────────────────┘
    echo   1. 點擊"新增資料" → "上傳文件識別"
    echo   2. 選擇"獎狀"類型
    echo   3. 上傳圖片
    echo   4. 點擊"保存到履歷"
    echo   5. ✅ 應該成功保存！
    echo   6. 返回查看：
    echo      • 獎項統計 +1
    echo      • 資料檢視中顯示新數據
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  第5步: 測試生成履歷功能            │
    echo └─────────────────────────────────────┘
    echo   1. 點擊"生成履歷"
    echo   2. 選擇模板
    echo   3. 查看預覽
    echo   4. ✅ 應該包含所有數據
    echo.
    echo 🔍 查看詳細日誌:
    echo   adb logcat -s ResumeViewModel DataManagementActivity
    echo.
    echo ==========================================
    echo.
    echo 💡 關鍵修復說明:
    echo.
    echo   問題: 統計和生成履歷有數據，但資料檢視為空
    echo   原因: ResumeViewModel.kt 文件損壞（為空）
    echo   修復: 重新創建完整的 ViewModel，包含：
    echo         • allResumeData Flow 數據流
    echo         • 正確的 type 字段映射
    echo         • 證書 → "證書"
    echo         • 獎狀 → "獎狀"  
    echo         • 義工 → "義工"
    echo         • 成績 → "成績"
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
    echo 手動安裝:
    echo   1. 複製 app\build\outputs\apk\debug\app-debug.apk 到手機
    echo   2. 完全卸載舊版本應用
    echo   3. 點擊 APK 文件安裝
    echo.
)

pause

