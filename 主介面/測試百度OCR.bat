@echo off
chcp 65001 >nul
echo ========================================
echo 百度 OCR API 測試工具
echo ========================================
echo.

REM 從 local.properties 讀取 API Key
for /f "tokens=1,2 delims==" %%a in (local.properties) do (
    if "%%a"=="BAIDU_OCR_API_KEY" set API_KEY=%%b
    if "%%a"=="BAIDU_OCR_SECRET_KEY" set SECRET_KEY=%%b
)

echo [1/3] 檢查 API Key 配置...
if "%API_KEY%"=="" (
    echo ❌ BAIDU_OCR_API_KEY 未配置！
    echo.
    echo 📝 請在 local.properties 中添加：
    echo    BAIDU_OCR_API_KEY=你的API密鑰
    echo    BAIDU_OCR_SECRET_KEY=你的Secret密鑰
    echo.
    echo 💡 獲取 API Key：
    echo    1. 訪問：https://console.bce.baidu.com/ai/#/ai/ocr/overview/index
    echo    2. 創建應用
    echo    3. 複製 API Key 和 Secret Key
    pause
    exit /b 1
)

echo ✅ API Key: %API_KEY%
echo ✅ Secret Key: %SECRET_KEY:~0,10%...
echo.

echo [2/3] 獲取 Access Token...
curl -G "https://aip.baidubce.com/oauth/2.0/token" ^
  --data-urlencode "grant_type=client_credentials" ^
  --data-urlencode "client_id=%API_KEY%" ^
  --data-urlencode "client_secret=%SECRET_KEY%" ^
  -o token_response.json 2>nul

if errorlevel 1 (
    echo ❌ 網絡請求失敗！請檢查網絡連接。
    pause
    exit /b 1
)

echo.
echo 📄 Token 響應:
type token_response.json
echo.
echo.

REM 檢查是否有錯誤
findstr /C:"error" token_response.json >nul
if not errorlevel 1 (
    echo ❌ 獲取 Access Token 失敗！
    echo 💡 常見原因：
    echo    1. API Key 或 Secret Key 錯誤
    echo    2. 未開通 OCR 服務
    echo    3. 配額已用完
    pause
    del token_response.json
    exit /b 1
)

echo ✅ Access Token 獲取成功！
echo.

echo [3/3] 測試 OCR API 連接...
echo 💡 建議：使用履歷功能中的「掃描證書」測試實際 OCR 識別效果
echo.

del token_response.json

echo ========================================
echo ✅ OCR API 配置正常！
echo ========================================
echo.
echo 📝 下一步：
echo    1. 編譯應用程式：.\编译应用.bat
echo    2. 安裝應用程式：.\安裝應用.bat
echo    3. 在履歷功能中測試掃描證書
echo.
pause

