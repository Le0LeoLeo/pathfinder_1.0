@echo off
chcp 65001 > nul
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  🌐 OCR 網路診斷工具                                     ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 此工具將幫助您診斷百度 OCR API 的網路連接問題
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.

:menu
echo 請選擇要執行的診斷：
echo.
echo 1. 完整診斷（推薦）
echo 2. DNS 解析測試
echo 3. Ping 測試
echo 4. 路由追蹤
echo 5. 網路連接測試
echo 6. 查看 OCR 日誌
echo 7. 查看完整應用日誌
echo 8. 清除應用數據並重啟
echo 0. 退出
echo.
set /p choice="請輸入選項 (0-8): "

if "%choice%"=="1" goto full_diagnosis
if "%choice%"=="2" goto dns_test
if "%choice%"=="3" goto ping_test
if "%choice%"=="4" goto traceroute_test
if "%choice%"=="5" goto connection_test
if "%choice%"=="6" goto ocr_logs
if "%choice%"=="7" goto full_logs
if "%choice%"=="8" goto clear_data
if "%choice%"=="0" goto end

echo 無效的選項，請重新選擇
echo.
goto menu

:full_diagnosis
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  📊 完整網路診斷                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo [1/5] DNS 解析測試...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
nslookup aip.baidubce.com
echo.

echo [2/5] Ping 測試...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
ping aip.baidubce.com -n 4
echo.

echo [3/5] 路由追蹤...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
tracert -d -h 10 aip.baidubce.com
echo.

echo [4/5] HTTPS 連接測試...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
curl -I -s --connect-timeout 10 https://aip.baidubce.com/oauth/2.0/token
if errorlevel 1 (
    echo ❌ HTTPS 連接失敗
    echo 💡 可能需要安裝 curl 或使用其他測試方法
) else (
    echo ✅ HTTPS 連接成功
)
echo.

echo [5/5] 檢查防火牆與代理...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 當前代理設置：
netsh winhttp show proxy
echo.

echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo 診斷完成！
echo.
echo 📋 診斷結果分析：
echo.
echo 如果 DNS 解析失敗：
echo    • 嘗試使用其他 DNS 服務器（如 8.8.8.8 或 1.1.1.1）
echo    • 檢查 hosts 文件是否有錯誤配置
echo.
echo 如果 Ping 失敗：
echo    • 檢查防火牆設置
echo    • 嘗試使用 VPN 或代理
echo    • 確認網路運營商是否封鎖
echo.
echo 如果 HTTPS 連接失敗：
echo    • 檢查系統時間是否正確
echo    • 檢查 SSL 證書配置
echo    • 嘗試更新系統證書
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
pause
goto menu

:dns_test
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  🔍 DNS 解析測試                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 測試百度 OCR API 域名解析...
echo.
nslookup aip.baidubce.com
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo 📋 結果說明：
echo.
echo ✅ 如果看到 IP 地址（如 180.x.x.x）：DNS 解析正常
echo ❌ 如果顯示「找不到」或超時：DNS 解析失敗
echo.
echo 💡 DNS 解析失敗的解決方法：
echo    1. 更改 DNS 服務器：
echo       • Google DNS: 8.8.8.8 / 8.8.4.4
echo       • Cloudflare DNS: 1.1.1.1 / 1.0.0.1
echo    2. 清除 DNS 緩存：ipconfig /flushdns
echo    3. 檢查 hosts 文件：C:\Windows\System32\drivers\etc\hosts
echo.
pause
goto menu

:ping_test
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  📡 Ping 測試                                            ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 測試到百度 OCR API 服務器的連接...
echo.
ping aip.baidubce.com -n 10
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo 📋 結果說明：
echo.
echo ✅ 延遲 ^<100ms：連接極佳
echo ⚠️ 延遲 100-300ms：連接正常
echo ❌ 延遲 ^>300ms 或丟包：網路不穩定
echo ❌ 請求超時：無法連接
echo.
pause
goto menu

:traceroute_test
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  🛣️ 路由追蹤                                             ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 追蹤到百度 OCR API 的網路路徑...
echo （這可能需要 30-60 秒）
echo.
tracert -d -h 15 aip.baidubce.com
echo.
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo.
echo 📋 結果說明：
echo.
echo • 每一跳顯示網路路徑上的路由器
echo • 星號 (*) 表示該路由器不回應
echo • 如果在某一跳開始全是星號，可能是防火牆封鎖
echo.
pause
goto menu

:connection_test
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  🔌 網路連接測試                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo [1/3] 測試百度 OAuth Token API...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
curl -v --connect-timeout 10 https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials 2>&1 | findstr /C:"Connected" /C:"SSL" /C:"HTTP"
if errorlevel 1 (
    echo ❌ 連接失敗（可能未安裝 curl）
) else (
    echo ✅ 連接測試完成
)
echo.

echo [2/3] 測試百度 OCR API...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
curl -v --connect-timeout 10 https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic 2>&1 | findstr /C:"Connected" /C:"SSL" /C:"HTTP"
if errorlevel 1 (
    echo ❌ 連接失敗
) else (
    echo ✅ 連接測試完成
)
echo.

echo [3/3] 檢查系統網路設置...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
ipconfig | findstr /C:"IPv4" /C:"子網掩碼" /C:"默認網關"
echo.

echo 代理設置：
netsh winhttp show proxy
echo.
pause
goto menu

:ocr_logs
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  📝 OCR 日誌查看                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 正在擷取 OCR 相關日誌...
echo.

set logfile=ocr_logs_%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%%time:~6,2%.txt
set logfile=%logfile: =0%

adb logcat -d -s BaiduOcrService:* DocumentUploadViewModel:* > "%logfile%"

if exist "%logfile%" (
    echo ✅ 日誌已保存到：%logfile%
    echo.
    echo 📋 最近的 OCR 日誌（最後 50 行）：
    echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    powershell -Command "Get-Content '%logfile%' -Tail 50"
    echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
) else (
    echo ❌ 無法擷取日誌
    echo 💡 請確認：
    echo    1. 設備已連接（運行 adb devices 確認）
    echo    2. USB 調試已開啟
    echo    3. adb 已正確安裝
)
echo.
pause
goto menu

:full_logs
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  📚 完整應用日誌                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo 正在擷取完整應用日誌...
echo （這可能需要一些時間）
echo.

set fulllogfile=app_full_logs_%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%%time:~6,2%.txt
set fulllogfile=%fulllogfile: =0%

adb logcat -d com.youthcareerguide.app:* *:E > "%fulllogfile%"

if exist "%fulllogfile%" (
    echo ✅ 日誌已保存到：%fulllogfile%
    echo.
    echo 📊 日誌統計：
    powershell -Command "(Get-Content '%fulllogfile%').Count" 2>nul
    echo 行
    echo.
    echo 💡 您可以使用文本編輯器打開此文件查看完整日誌
) else (
    echo ❌ 無法擷取日誌
)
echo.
pause
goto menu

:clear_data
echo.
echo ╔══════════════════════════════════════════════════════════╗
echo ║  🗑️ 清除應用數據                                         ║
echo ╚══════════════════════════════════════════════════════════╝
echo.
echo ⚠️ 警告：此操作將：
echo    • 清除所有應用數據（包括履歷）
echo    • 清除 Room 數據庫
echo    • 重置所有設置
echo.
set /p confirm="確定要繼續嗎？(Y/N): "
if /i not "%confirm%"=="Y" (
    echo 已取消
    echo.
    pause
    goto menu
)

echo.
echo 正在清除應用數據...
adb shell pm clear com.youthcareerguide.app
if errorlevel 1 (
    echo ❌ 清除失敗
) else (
    echo ✅ 應用數據已清除
    echo.
    echo 正在重新啟動應用...
    adb shell am start -n com.youthcareerguide.app/.MainActivity
    if errorlevel 1 (
        echo ⚠️ 自動啟動失敗，請手動打開應用
    ) else (
        echo ✅ 應用已啟動
    )
)
echo.
pause
goto menu

:end
echo.
echo 感謝使用 OCR 網路診斷工具！
echo.
pause
exit /b 0


