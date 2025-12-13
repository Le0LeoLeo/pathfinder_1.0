@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ==========================================
echo   🎯 最終全部修復並安裝
echo ==========================================
echo.
echo 📋 本次修復包含以下四個主要問題:
echo.
echo ✅ 修復1: AI 識別保存功能
echo    問題: AI 識別成功但保存失敗
echo    原因: JSON 解析時未移除 markdown 代碼塊標記
echo    修復:
echo      • 清理 AI 返回的 ```json``` 標記
echo      • 正確提取 achievement_type 字段
echo      • 優先使用 achievement_type 作為獎項名稱
echo      • 添加詳細調試日誌
echo.
echo ✅ 修復2: 資料檢視功能
echo    問題: 點擊"目前資料檢視"按鈕無法使用
echo    原因: Activity 期望接收參數但未傳遞
echo    修復:
echo      • 支持兩種模式（查看所有/編輯單個）
echo      • 加載所有已保存的履歷數據
echo      • 按類型分組顯示
echo      • 顯示統計信息
echo.
echo ✅ 修復3: 履歷統計功能
echo    問題: 統計數據無法正確顯示
echo    原因: 數據庫查詢字段名與實際表結構不匹配
echo    修復:
echo      • Certificate: dateObtained → issueDate
echo      • Award: dateReceived → awardDate
echo      • GradeReport: level → gradeLevel
echo      • VolunteerHours: 添加 COALESCE 避免 NULL
echo.
echo ✅ 修復4: AndroidManifest 注册問題
echo    問題: ActivityNotFoundException
echo    原因: DataManagementActivity 未在 Manifest 中注册
echo    修復:
echo      • 在 AndroidManifest.xml 中添加 Activity 注册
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
    echo │  測試1: 履歷統計功能                │
    echo └─────────────────────────────────────┘
    echo   1. 打開應用 → 進入"履歷"
    echo   2. 點擊"新增資料" → "添加示例數據"
    echo   3. 確認添加
    echo   4. 查看統計更新：
    echo      ✅ 證書：3 張
    echo      ✅ 獎項：2 個  
    echo      ✅ 義工：50 小時
    echo      ✅ 成績：高一、高二已加入
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試2: 資料檢視功能                │
    echo └─────────────────────────────────────┘
    echo   1. 在履歷頁面
    echo   2. 點擊"目前資料檢視"按鈕
    echo   3. ✅ 應該正常打開並顯示所有數據！
    echo   4. 查看數據統計和分組列表：
    echo      • 🏆 證書列表
    echo      • 🏅 獎狀列表
    echo      • 🤝 義工記錄
    echo      • 📚 成績記錄
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試3: AI 識別保存功能             │
    echo └─────────────────────────────────────┘
    echo   1. 點擊"新增資料" → "上傳文件識別"
    echo   2. 選擇"獎狀"類型
    echo   3. 上傳圖片（例如：蕭宥寧的獎狀）
    echo   4. 等待 AI 識別完成
    echo   5. 點擊"保存到履歷"
    echo   6. ✅ 應該成功保存！
    echo   7. 返回查看統計更新：獎項 +1
    echo.
    echo ┌─────────────────────────────────────┐
    echo │  測試4: 完整流程測試                │
    echo └─────────────────────────────────────┘
    echo   • 添加數據 → 查看統計 → 查看詳細列表
    echo   • AI 識別 → 保存 → 統計更新
    echo   • 生成履歷 → 選擇模板 → 查看預覽
    echo   • 手動輸入 → 保存 → 查看更新
    echo.
    echo 🔍 查看詳細日誌:
    echo   adb logcat -s AiProcessingViewModel DeepSeekAiService ResumeViewModel
    echo.
    echo ==========================================
    echo.
    echo 💡 常見問題:
    echo   Q: 統計數字不更新？
    echo   A: 完全退出應用後重新打開
    echo.
    echo   Q: AI 保存仍然失敗？
    echo   A: 查看日誌確認字段提取情況
    echo.
    echo   Q: 資料檢視空白？
    echo   A: 先添加示例數據測試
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


