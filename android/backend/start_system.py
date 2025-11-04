#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統 - 啟動腳本
提供系統檢查、配置驗證和啟動功能
"""

import os
import sys
import json
import logging
from datetime import datetime
from pathlib import Path

def check_python_version():
    """檢查Python版本"""
    if sys.version_info < (3, 8):
        print("❌ 錯誤：需要Python 3.8或更高版本")
        print(f"   當前版本：{sys.version}")
        return False
    print(f"✅ Python版本檢查通過：{sys.version.split()[0]}")
    return True

def check_dependencies():
    """檢查依賴包"""
    required_packages = [
        'flask', 'requests', 'flask_cors'
    ]
    
    missing_packages = []
    for package in required_packages:
        try:
            __import__(package)
            print(f"✅ {package} 已安裝")
        except ImportError:
            missing_packages.append(package)
            print(f"❌ {package} 未安裝")
    
    if missing_packages:
        print(f"\n請安裝缺少的依賴包：")
        print(f"pip install {' '.join(missing_packages)}")
        return False
    
    return True

def check_config_files():
    """檢查配置文件"""
    required_files = [
        'config.json',
        '澳門升學數據庫.json',
        'templates/index.html'
    ]
    
    missing_files = []
    for file_path in required_files:
        if os.path.exists(file_path):
            print(f"✅ {file_path} 存在")
        else:
            missing_files.append(file_path)
            print(f"❌ {file_path} 不存在")
    
    if missing_files:
        print(f"\n缺少必要文件，請確保以下文件存在：")
        for file in missing_files:
            print(f"  - {file}")
        return False
    
    return True

def check_api_key():
    """檢查API密鑰"""
    # 檢查環境變數
    api_key = os.getenv('DEEPSEEK_API_KEY')
    if api_key:
        print("✅ DEEPSEEK_API_KEY 環境變數已設置")
        return True
    
    # 檢查.env文件
    if os.path.exists('.env'):
        with open('.env', 'r') as f:
            content = f.read()
            if 'DEEPSEEK_API_KEY=' in content and 'your_deepseek_api_key_here' not in content:
                print("✅ .env文件中的API密鑰已配置")
                return True
    
    # 檢查config.json
    try:
        with open('config.json', 'r', encoding='utf-8') as f:
            config = json.load(f)
            if config.get('api_config', {}).get('deepseek_api_key'):
                print("✅ config.json中的API密鑰已配置")
                return True
    except:
        pass
    
    print("⚠️  警告：未找到DEEPSEEK API密鑰")
    print("   請設置環境變數或在config.json中配置API密鑰")
    print("   系統將以演示模式運行（無法調用真實API）")
    return True  # 允許演示模式

def create_directories():
    """創建必要的目錄"""
    directories = ['logs', 'templates']
    
    for directory in directories:
        Path(directory).mkdir(exist_ok=True)
        print(f"✅ 目錄 {directory} 已準備")

def display_system_info():
    """顯示系統資訊"""
    print("\n" + "="*60)
    print("🎓 澳門升學AI諮詢系統")
    print("="*60)
    print(f"📅 啟動時間：{datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print(f"🐍 Python版本：{sys.version.split()[0]}")
    print(f"📁 工作目錄：{os.getcwd()}")
    print(f"🌐 系統平台：{sys.platform}")
    print("="*60)

def run_system_check():
    """運行系統檢查"""
    print("🔍 正在進行系統檢查...")
    print("-" * 40)
    
    checks = [
        ("Python版本", check_python_version),
        ("依賴包", check_dependencies),
        ("配置文件", check_config_files),
        ("API密鑰", check_api_key)
    ]
    
    all_passed = True
    for check_name, check_func in checks:
        print(f"\n📋 檢查 {check_name}:")
        if not check_func():
            all_passed = False
    
    print("\n" + "-" * 40)
    if all_passed:
        print("✅ 所有檢查通過！系統準備就緒。")
    else:
        print("❌ 部分檢查未通過，請修復後重試。")
    
    return all_passed

def start_web_app():
    """啟動網頁應用"""
    try:
        print("\n🚀 正在啟動澳門升學AI諮詢系統...")
        
        # 創建必要目錄
        create_directories()
        
        # 導入並啟動應用
        from web_app import app, initialize_qa_system
        
        # 初始化QA系統
        initialize_qa_system()
        
        # 獲取配置
        port = int(os.environ.get('PORT', 5000))
        debug = os.environ.get('DEBUG', 'False').lower() == 'true'
        
        print(f"🌐 服務器地址：http://localhost:{port}")
        print("📱 支持移動設備訪問")
        print("🛑 按 Ctrl+C 停止服務器")
        print("\n" + "="*60)
        
        # 啟動Flask應用
        app.run(
            host='0.0.0.0',
            port=port,
            debug=debug,
            threaded=True
        )
        
    except KeyboardInterrupt:
        print("\n\n👋 系統已停止，感謝使用！")
    except Exception as e:
        print(f"\n❌ 啟動失敗：{e}")
        sys.exit(1)

def main():
    """主函數"""
    display_system_info()
    
    # 運行系統檢查
    if not run_system_check():
        print("\n❌ 系統檢查未通過，請修復問題後重試。")
        sys.exit(1)
    
    # 詢問是否繼續
    try:
        response = input("\n🚀 是否啟動系統？(y/N): ").strip().lower()
        if response in ['y', 'yes', '是']:
            start_web_app()
        else:
            print("👋 已取消啟動。")
    except KeyboardInterrupt:
        print("\n👋 已取消啟動。")

if __name__ == "__main__":
    main()
