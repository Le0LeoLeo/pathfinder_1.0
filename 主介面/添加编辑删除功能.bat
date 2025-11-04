@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║                                                      ║
echo ║     📝 資料檢視 - 添加編輯刪除功能                  ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.

echo 📋 新增功能:
echo.
echo  ✅ RecyclerView 列表顯示
echo  ✅ 每個數據項顯示編輯按鈕
echo  ✅ 每個數據項顯示刪除按鈕
echo  ✅ 刪除確認對話框
echo  ✅ ViewModel 刪除方法
echo  ✅ DAO 按ID刪除方法
echo.
echo ══════════════════════════════════════════════════════
echo.

echo [步驟 1/4] 清理編譯緩存...
call gradlew.bat clean

echo.
echo [步驟 2/4] 編譯 APK...
call gradlew.bat assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ╔══════════════════════════════════════════════════════╗
    echo ║  ❌ 編譯失敗                                         ║
    echo ╚══════════════════════════════════════════════════════╝
    echo.
    echo 請將上方錯誤信息發送給我。
    pause
    exit /b 1
)

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║  ✅ 編譯成功！                                       ║
echo ╚══════════════════════════════════════════════════════╝
echo.

echo [步驟 3/4] 卸載舊版本...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [步驟 4/4] 安裝新版本...
adb install "app\build\outputs\apk\debug\app-debug.apk"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ╔══════════════════════════════════════════════════════╗
    echo ║                                                      ║
    echo ║       🎉 安裝成功！編輯刪除功能已添加！             ║
    echo ║                                                      ║
    echo ╚══════════════════════════════════════════════════════╝
    echo.
    echo.
    echo ┌────────────────────────────────────────────────────┐
    echo │  📱 使用指南                                       │
    echo └────────────────────────────────────────────────────┘
    echo.
    echo 【步驟1】進入資料檢視
    echo   履歷 → 目前資料檢視
    echo.
    echo 【步驟2】查看數據列表
    echo   ✓ 所有數據以卡片形式顯示
    echo   ✓ 每個卡片顯示:
    echo     • 標題（證書名/獎項名等）
    echo     • 副標題（機構/等級）
    echo     • 日期
    echo     • 類型標籤
    echo     • ✏️ 編輯按鈕
    echo     • 🗑️ 刪除按鈕
    echo.
    echo 【步驟3】編輯數據
    echo   ✓ 點擊 ✏️ 編輯按鈕
    echo   ✓ （編輯功能開發中提示）
    echo   ✓ 未來版本會支持完整編輯
    echo.
    echo 【步驟4】刪除數據
    echo   1. 點擊 🗑️ 刪除按鈕
    echo   2. 確認對話框顯示：
    echo      "確定要刪除「XXX」嗎？"
    echo      "此操作無法撤銷。"
    echo   3. 點擊"刪除"確認
    echo   4. ✅ 數據立即從列表中移除
    echo   5. ✅ 統計數字自動更新
    echo.
    echo ══════════════════════════════════════════════════════
    echo.
    echo 🔧 技術細節:
    echo.
    echo 【修改的文件】
    echo  • item_resume_data.xml
    echo    → 添加編輯和刪除按鈕
    echo.
    echo  • ResumeDataAdapter.kt
    echo    → 添加 onEditClick, onDeleteClick 回調
    echo.
    echo  • activity_data_management.xml
    echo    → 添加 RecyclerView
    echo.
    echo  • DataManagementActivity.kt
    echo    → 使用 RecyclerView 顯示數據
    echo    → showEditDialog() 編輯對話框
    echo    → showDeleteConfirmation() 刪除確認
    echo    → deleteItem() 刪除邏輯
    echo.
    echo  • ResumeViewModel.kt
    echo    → deleteCertificate()
    echo    → deleteAward()
    echo    → deleteVolunteerRecord()
    echo    → deleteGradeReport()
    echo.
    echo  • ResumeDao.kt
    echo    → deleteCertificateById()
    echo    → deleteAwardById()
    echo    → deleteVolunteerRecordById()
    echo    → deleteGradeReportById()
    echo.
    echo ══════════════════════════════════════════════════════
    echo.
    echo 💡 測試建議:
    echo.
    echo  1. 先添加示例數據（履歷 → 新增資料 → 添加示例數據）
    echo  2. 進入"目前資料檢視"
    echo  3. 查看列表顯示
    echo  4. 測試刪除功能（刪除一個證書）
    echo  5. 查看統計是否更新
    echo  6. 刪除多個數據項
    echo  7. 重新添加數據
    echo.
    echo ══════════════════════════════════════════════════════
    echo.
) else (
    echo.
    echo ╔══════════════════════════════════════════════════════╗
    echo ║  ❌ 安裝失敗                                         ║
    echo ╚══════════════════════════════════════════════════════╝
    echo.
    echo 解決方法:
    echo  1. 檢查設備連接: adb devices
    echo  2. 允許USB調試授權
    echo  3. 或手動安裝 APK
    echo.
)

pause

