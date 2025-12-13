@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ================================================================================
echo 新履歷模塊代碼導出工具
echo ================================================================================
echo.

set OUTPUT_FILE=新履歷全部代碼_RESUME_MODULE.java
set RESUME_PATH=feature\resume\src\main\java

echo 正在導出代碼...
echo.

REM 刪除舊文件
if exist "%OUTPUT_FILE%" del "%OUTPUT_FILE%"

REM 寫入文件頭
echo ================================================================================ >> "%OUTPUT_FILE%"
echo 新履歷模塊 - 完整代碼匯總 >> "%OUTPUT_FILE%"
echo ================================================================================ >> "%OUTPUT_FILE%"
echo 生成時間: %date% %time% >> "%OUTPUT_FILE%"
echo 代碼路徑: feature/resume/src/main/java >> "%OUTPUT_FILE%"
echo ================================================================================ >> "%OUTPUT_FILE%"
echo. >> "%OUTPUT_FILE%"
echo. >> "%OUTPUT_FILE%"

REM 遍歷所有 .kt 文件
for /r "%RESUME_PATH%" %%f in (*.kt) do (
    set "filepath=%%f"
    set "relpath=!filepath:%CD%\=!"
    
    echo 導出: !relpath!
    
    echo. >> "%OUTPUT_FILE%"
    echo ================================================================================ >> "%OUTPUT_FILE%"
    echo FILE: !relpath! >> "%OUTPUT_FILE%"
    echo ================================================================================ >> "%OUTPUT_FILE%"
    echo. >> "%OUTPUT_FILE%"
    
    type "%%f" >> "%OUTPUT_FILE%"
    
    echo. >> "%OUTPUT_FILE%"
    echo. >> "%OUTPUT_FILE%"
)

echo.
echo ================================================================================
echo 導出完成！
echo ================================================================================
echo.
echo 輸出文件: %OUTPUT_FILE%
echo.

REM 統計信息
for %%A in ("%OUTPUT_FILE%") do set filesize=%%~zA
echo 文件大小: %filesize% bytes
echo.

REM 統計代碼文件數量
set count=0
for /r "%RESUME_PATH%" %%f in (*.kt) do set /a count+=1
echo 導出文件數量: %count% 個 Kotlin 文件
echo.

echo 按任意鍵打開文件...
pause >nul

notepad "%OUTPUT_FILE%"


