@echo off
chcp 65001 >nul
echo ========================================
echo 拉取錄音文件到本地
echo ========================================
echo.

echo 創建本地目錄...
if not exist "recordings" mkdir recordings
echo.

echo 拉取錄音文件...
adb pull /data/data/com.interviewapp/files/interviews/ ./recordings/
echo.

echo 拉取暫存文件...
adb pull /data/data/com.interviewapp/cache/ ./recordings/cache/
echo.

echo ========================================
echo 完成！錄音文件已保存到 recordings 目錄
echo ========================================
pause

