#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統啟動腳本
集成DeepSeek API和澳門升學數據庫
"""

import os
import sys
import json
import logging
from pathlib import Path

# 配置日誌
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    handlers=[
        logging.StreamHandler(),
        logging.FileHandler('qa_system.log', encoding='utf-8')
    ]
)
logger = logging.getLogger(__name__)

def check_requirements():
    """檢查系統要求"""
    logger.info("🔍 檢查系統要求...")
    
    # 檢查Python版本
    if sys.version_info < (3, 7):
        logger.error("❌ 需要Python 3.7或更高版本")
        return False
    
    # 檢查必要文件
    required_files = [
        "macau_education_qa_system.py",
        "web_app.py", 
        "config.json",
        "requirements.txt"
    ]
    
    missing_files = []
    for file in required_files:
        if not os.path.exists(file):
            missing_files.append(file)
    
    if missing_files:
        logger.error(f"❌ 缺少必要文件: {', '.join(missing_files)}")
        return False
    
    # 檢查數據庫文件
    data_file = "D:/Cursor/澳門升學數據庫.json"
    if not os.path.exists(data_file):
        logger.error(f"❌ 澳門升學數據庫文件不存在: {data_file}")
        return False
    
    logger.info("✅ 系統要求檢查通過")
    return True

def check_dependencies():
    """檢查依賴包"""
    logger.info("📦 檢查依賴包...")
    
    required_packages = [
        "flask",
        "flask_cors", 
        "requests",
        "dataclasses"
    ]
    
    missing_packages = []
    for package in required_packages:
        try:
            __import__(package)
        except ImportError:
            missing_packages.append(package)
    
    if missing_packages:
        logger.warning(f"⚠️ 缺少依賴包: {', '.join(missing_packages)}")
        logger.info("請運行: pip install -r requirements.txt")
        return False
    
    logger.info("✅ 依賴包檢查通過")
    return True

def check_config():
    """檢查配置"""
    logger.info("⚙️ 檢查配置...")
    
    try:
        with open("config.json", "r", encoding="utf-8") as f:
            config = json.load(f)
        
        # 檢查DeepSeek API密鑰
        api_key = config.get("api_config", {}).get("deepseek_api_key", "")
        if not api_key or api_key == "your_api_key_here":
            logger.error("❌ 請在config.json中設置有效的DeepSeek API密鑰")
            return False
        
        # 檢查數據文件路徑
        data_file = config.get("data_config", {}).get("data_file", "")
        if not data_file or not os.path.exists(data_file):
            logger.error(f"❌ 數據文件路徑無效: {data_file}")
            return False
        
        logger.info("✅ 配置檢查通過")
        return True
        
    except Exception as e:
        logger.error(f"❌ 配置檢查失敗: {e}")
        return False

def test_system():
    """測試系統功能"""
    logger.info("🧪 測試系統功能...")
    
    try:
        from macau_education_qa_system import MacauEducationQASystem
        
        # 初始化系統
        qa_system = MacauEducationQASystem()
        logger.info("✅ QA系統初始化成功")
        
        # 測試對話功能
        user_id = "test_user"
        welcome_msg = qa_system.start_conversation(user_id)
        logger.info("✅ 對話功能測試成功")
        
        # 測試數據庫加載
        data_processor = qa_system.data_processor
        universities = data_processor.get_local_universities()
        if universities:
            logger.info(f"✅ 數據庫加載成功，包含{len(universities)}所本地院校")
        else:
            logger.warning("⚠️ 數據庫加載但無院校數據")
        
        return True
        
    except Exception as e:
        logger.error(f"❌ 系統測試失敗: {e}")
        return False

def start_web_server():
    """啟動Web服務器"""
    logger.info("🚀 啟動Web服務器...")
    
    try:
        from web_app import app, initialize_qa_system
        
        # 初始化QA系統
        initialize_qa_system()
        
        # 獲取配置
        with open("config.json", "r", encoding="utf-8") as f:
            config = json.load(f)
        
        web_config = config.get("web_config", {})
        host = web_config.get("host", "0.0.0.0")
        port = web_config.get("port", 5000)
        debug = web_config.get("debug", False)
        
        logger.info(f"🌐 服務器將在 http://{host}:{port} 啟動")
        logger.info("📱 請在瀏覽器中打開上述地址使用系統")
        logger.info("⏹️ 按 Ctrl+C 停止服務器")
        
        # 啟動服務器
        app.run(
            host=host,
            port=port,
            debug=debug,
            threaded=True
        )
        
    except KeyboardInterrupt:
        logger.info("👋 服務器已停止")
    except Exception as e:
        logger.error(f"❌ 服務器啟動失敗: {e}")

def main():
    """主函數"""
    print("=" * 60)
    print("🎓 澳門升學AI諮詢系統")
    print("🔗 集成DeepSeek API和澳門升學數據庫")
    print("=" * 60)
    
    # 檢查系統要求
    if not check_requirements():
        logger.error("❌ 系統要求檢查失敗，請解決問題後重試")
        return
    
    # 檢查依賴包
    if not check_dependencies():
        logger.error("❌ 依賴包檢查失敗，請安裝缺少的包後重試")
        return
    
    # 檢查配置
    if not check_config():
        logger.error("❌ 配置檢查失敗，請修正配置後重試")
        return
    
    # 測試系統
    if not test_system():
        logger.error("❌ 系統測試失敗，請檢查錯誤信息")
        return
    
    print("\n" + "=" * 60)
    print("✅ 所有檢查通過！系統準備就緒")
    print("=" * 60)
    
    # 啟動Web服務器
    start_web_server()

if __name__ == "__main__":
    main()
