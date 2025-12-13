@echo off
chcp 65001 >nul
echo ========================================
echo   測試 Firebase 連接和數據讀取
echo ========================================
echo.

echo 🔍 清除舊日誌...
adb logcat -c

echo.
echo 🚀 啟動應用程式並查看 Firebase 日誌...
echo.
echo 請在手機上：
echo 1. 關閉應用程式
echo 2. 重新打開應用程式
echo.
echo 按任意鍵開始監控日誌...
pause >nul

echo.
echo 📊 監控 Firebase 日誌中...
echo ========================================
echo.

adb logcat -s FirebaseDataImporter:* FirebaseFirestore:* Firestore:* YouthCareerGuideApp:* FirebaseUniversityRepository:*


