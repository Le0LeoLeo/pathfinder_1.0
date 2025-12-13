@echo off
chcp 65001 >nul
echo ========================================
echo   Firebase 數據問題診斷工具
echo ========================================
echo.

echo 📋 診斷步驟：
echo 1. 清除舊日誌
echo 2. 重新安裝應用程式
echo 3. 啟動應用程式並監控日誌
echo 4. 分析結果
echo.
echo 按任意鍵開始診斷...
pause >nul

echo.
echo ========================================
echo 步驟 1: 清除舊日誌
echo ========================================
adb logcat -c
echo ✅ 日誌已清除
echo.

echo ========================================
echo 步驟 2: 重新安裝應用程式
echo ========================================
echo 正在安裝最新版本...
adb install -r app\build\outputs\apk\debug\app-debug.apk

if %ERRORLEVEL% EQU 0 (
    echo ✅ 應用程式安裝成功
) else (
    echo ❌ 應用程式安裝失敗
    echo 請確認：
    echo 1. APK 文件存在
    echo 2. 手機已連接
    pause
    exit /b 1
)

echo.
echo ========================================
echo 步驟 3: 啟動應用程式
echo ========================================
echo.
echo 請在手機上：
echo 1. 關閉應用程式（如果正在運行）
echo 2. 準備重新打開應用程式
echo.
echo 按任意鍵後，請立即打開應用程式...
pause >nul

echo.
echo 🔍 開始監控 Firebase 日誌...
echo ========================================
echo.
echo 監控以下標籤：
echo - FirebaseDataImporter (數據檢查)
echo - FirebaseFirestore (Firestore 操作)
echo - YouthCareerGuideApp (應用程式主日誌)
echo - FirebaseUniversityRepository (大學數據庫)
echo.
echo 按 Ctrl+C 停止監控
echo.

adb logcat -v time FirebaseDataImporter:D FirebaseFirestore:D YouthCareerGuideApp:D FirebaseUniversityRepository:D *:S


