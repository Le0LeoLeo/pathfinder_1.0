@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"

echo.
echo ╔══════════════════════════════════════════════════════╗
echo ║                                                      ║
echo ║     🎉 編輯功能 - 終極完整版本                      ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.

echo 📋 本次修復（全部完成）:
echo   ✅ ResumeViewModel - 回調模式
echo   ✅ DataManagementActivity - 協程問題解決
echo   ✅ ResumeFragment - 所有適配器參數已添加
echo   ✅ onItemClick + onEditClick + onDeleteClick
echo.
echo ══════════════════════════════════════════════════════
echo.

echo [1/4] 編譯 APK...
call gradlew assembleDebug

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ 編譯失敗
    pause
    exit /b 1
)

echo.
echo ✅ 編譯成功！
echo.

echo [2/4] 卸載舊版本...
adb uninstall com.youthcareerguide.app 2>nul
timeout /t 2 >nul

echo.
echo [3/4] 安裝新版本...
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
echo ║       🎊 編輯功能完整安裝成功！                     ║
echo ║                                                      ║
echo ╚══════════════════════════════════════════════════════╝
echo.
echo.
echo 📱 快速測試:
echo   1. 打開應用 → 履歷 → 目前資料檢視
echo   2. 點擊 ✏️ 按鈕 → 編輯數據 → 保存
echo   3. ✅ 查看更新成功提示和自動刷新
echo.

pause

