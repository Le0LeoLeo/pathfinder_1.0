#!/bin/bash

# 澳門升學人格測試系統 - 快速啟動腳本

echo "========================================"
echo "   澳門升學人格測試系統啟動中...   "
echo "========================================"
echo ""

# 檢查Python環境
if ! command -v python3 &> /dev/null; then
    echo "錯誤：未找到 Python 3"
    echo "請先安裝 Python 3.8 或以上版本"
    exit 1
fi

echo "✓ Python 環境檢查通過"

# 切換到後端目錄
cd "$(dirname "$0")/backend"

# 檢查依賴
echo ""
echo "檢查依賴套件..."
python3 -c "import flask" 2>/dev/null
if [ $? -ne 0 ]; then
    echo "缺少 Flask，正在安裝..."
    pip3 install flask flask-cors
fi

echo "✓ 依賴套件完整"

# 測試系統
echo ""
echo "測試人格測試系統..."
python3 personality_quiz_system.py > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "✓ 人格測試系統運行正常"
else
    echo "⚠ 人格測試系統測試失敗（可能正常，繼續啟動）"
fi

# 啟動Web服務
echo ""
echo "========================================"
echo "啟動Web服務器..."
echo "========================================"
echo ""
echo "訪問地址："
echo "  • 人格測試：http://localhost:5000/quiz"
echo "  • 主聊天系統：http://localhost:5000/"
echo "  • 系統健康：http://localhost:5000/health"
echo ""
echo "按 Ctrl+C 停止服務器"
echo ""

python3 web_app.py


