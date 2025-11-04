@echo off
chcp 65001 >nul
echo ========================================
echo 🧪 測試 DeepSeek AI 系統
echo ========================================
echo.

cd /d "%~dp0"

echo 📋 步驟1: 清理舊日誌...
adb logcat -c
echo ✅ 日誌已清理
echo.

echo 🚀 步驟2: 啟動應用並觸發AI測試...
echo.
echo 請在應用中手動測試AI功能，然後按任意鍵查看日誌
pause

echo.
echo 📊 步驟3: 查看AI系統日誌...
echo ========================================
echo.

adb logcat -d | findstr /i "IntelligentQAService DeepSeek AI系統 BuildConfig.DEEPSEEK"

echo.
echo ========================================
echo 測試完成！
echo.
echo 📖 查看完整日誌:
echo    adb logcat -d ^| findstr /i "IntelligentQAService"
echo.
echo 🔍 檢查API Key:
echo    在上方日誌中查找 "API Key:" 行
echo.
pause

