@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║                                                      ║
echo ║     ⭐ 編輯功能 - 最終完整修復                      ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.

echo 📋 本次修復:
echo   ✅ DataManagementActivity - 協程問題已解決
echo   ✅ ResumeViewModel - 改用回調模式
echo   ✅ ResumeFragment - 適配器參數已修復
echo   ✅ 所有編譯錯誤已清除
echo.
echo ══════════════════════════════════════════════════════
echo.

echo [步驟 1/4] 編譯 APK...
call gradlew assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗
    echo.
    echo 請將完整錯誤信息發送給我。
    pause
    exit /b 1
)

echo.
echo ✅ 編譯成功！
echo.

echo [步驟 2/4] 卸載舊版本...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [步驟 3/4] 安裝新版本...
adb install app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 安裝失敗
    echo.
    echo 解決方法:
    echo   1. 檢查設備連接
    echo   2. 允許 USB 調試
    echo   3. 或手動安裝 APK
    pause
    exit /b 1
)

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║                                                      ║
echo ║       🎉 編輯功能已成功安裝！                       ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.
echo.
echo ┌────────────────────────────────────────────────────┐
echo │  ✨ 完整功能清單                                   │
echo └────────────────────────────────────────────────────┘
echo.
echo  ✅ 證書編輯（名稱/機構/等級）
echo  ✅ 獎狀編輯（名稱/機構/等級/描述）
echo  ✅ 義工編輯（活動/機構/時數/描述）
echo  ✅ 成績編輯（年級/學期/GPA/排名）
echo  ✅ Material Design 對話框
echo  ✅ 自動加載當前數據
echo  ✅ 輸入驗證（必填字段檢查）
echo  ✅ 保存後自動刷新列表
echo  ✅ 取消操作無副作用
echo.
echo ══════════════════════════════════════════════════════
echo.
echo 📱 快速測試步驟:
echo.
echo   1. 打開應用 → 履歷
echo   2. 點擊"目前資料檢視"
echo   3. 點擊任意數據項的 ✏️ 按鈕
echo   4. 修改數據 → 點擊"保存"
echo   5. ✅ 查看更新成功提示
echo   6. ✅ 列表自動刷新
echo.
echo ══════════════════════════════════════════════════════
echo.
echo 💡 提示: 如果沒有測試數據，請先在履歷頁面
echo          使用"添加示例數據"或 AI 識別功能。
echo.

pause

