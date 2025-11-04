@echo off
cd /d "D:\APP_CPA\主介面"
call gradlew.bat :app:assembleDebug
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo.
    echo ========================================
    echo   ✅ 編譯成功！
    echo ========================================
    echo.
    echo 📍 APK 位置：
    echo    app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo 💡 接下來：
    echo    1. 將 APK 複製到手機
    echo    2. 在手機上安裝
    echo    3. 打開「開發者選單」應用
    echo    4. 點擊「批量導入大學資料」
    echo.
) else (
    echo.
    echo ❌ 編譯失敗！
    echo.
)
pause

