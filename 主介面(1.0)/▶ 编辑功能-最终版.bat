@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║                                                      ║
echo ║     ✏️ 編輯功能 - 最終修復版                        ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.

echo [步驟 1/4] 編譯 APK...
call gradlew assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗，請查看錯誤信息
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
    pause
    exit /b 1
)

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║                                                      ║
echo ║       ✅ 編輯功能已成功安裝！                       ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.
echo.
echo ┌────────────────────────────────────────────────────┐
echo │  📱 快速測試步驟                                   │
echo └────────────────────────────────────────────────────┘
echo.
echo  1. 打開應用 → 履歷
echo  2. 點擊"目前資料檢視"
echo  3. 找到任意數據項
echo  4. 點擊 ✏️ 編輯按鈕
echo  5. 修改數據並保存
echo  6. ✅ 查看更新成功提示
echo  7. ✅ 列表自動刷新
echo.
echo ══════════════════════════════════════════════════════
echo.
echo 💡 提示: 如果沒有數據，請先在履歷頁面添加示例數據。
echo.

pause

