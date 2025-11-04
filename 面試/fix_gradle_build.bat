@echo off
chcp 65001 >nul
echo ========================================
echo 修复 Gradle 构建问题
echo ========================================
echo.

echo [1/4] 清理项目...
call gradlew.bat clean

echo.
echo [2/4] 停止 Gradle Daemon...
call gradlew.bat --stop

echo.
echo [3/4] 清理 Gradle 缓存...
rmdir /s /q "%USERPROFILE%\.gradle\caches\transforms-3" 2>nul
rmdir /s /q "%USERPROFILE%\.gradle\caches\jars-9" 2>nul

echo.
echo [4/4] 重新构建项目...
call gradlew.bat assembleDebug --no-daemon --warning-mode all

echo.
echo ========================================
echo 构建完成！
echo ========================================
pause

