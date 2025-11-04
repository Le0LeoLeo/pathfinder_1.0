#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統演示腳本
展示系統核心功能和使用方法
"""

import os
import sys
import json
import time
from datetime import datetime

def print_banner():
    """打印系統橫幅"""
    print("=" * 80)
    print("澳門升學AI諮詢系統演示")
    print("集成DeepSeek API和澳門升學數據庫")
    print("=" * 80)

def print_section(title):
    """打印章節標題"""
    print(f"\n{title}")
    print("-" * 60)

def demo_data_loading():
    """演示數據庫加載功能"""
    print_section("數據庫加載演示")
    
    try:
        from macau_education_qa_system import MacauEducationDataProcessor
        
        # 初始化數據處理器
        data_processor = MacauEducationDataProcessor("D:/Cursor/澳門升學數據庫.json")
        
        # 展示本地院校數據
        universities = data_processor.get_local_universities()
        print(f"澳門本地院校 ({len(universities)}所):")
        for uni_name, uni_data in universities.items():
            print(f"  • {uni_name}: {uni_data.get('特色', 'N/A')}")
        
        # 展示統計數據
        stats = data_processor.get_admission_statistics()
        print(f"\n關鍵統計數據:")
        for category, data in list(stats.items())[:3]:  # 只顯示前3個
            print(f"  • {category}: {data}")
        
        # 展示專業分布
        majors = data_processor.get_major_distribution()
        print(f"\n專業錄取分布:")
        for category, data in list(majors.items())[:2]:  # 只顯示前2個
            print(f"  • {category}: {data}")
        
        return True
        
    except Exception as e:
        print(f"數據庫加載失敗: {e}")
        return False

def demo_conversation():
    """演示對話功能"""
    print_section("對話系統演示")
    
    try:
        from macau_education_qa_system import MacauEducationQASystem
        
        # 初始化系統
        qa_system = MacauEducationQASystem()
        
        # 測試用戶
        user_id = "demo_user"
        
        print("AI助手: 正在初始化...")
        time.sleep(1)
        
        # 開始對話
        welcome_msg = qa_system.start_conversation(user_id)
        print(f"AI助手: {welcome_msg[:200]}...")
        
        # 模擬對話
        demo_messages = [
            "我是高三學生，TME選了經濟和英文",
            "我對金融業有興趣，想了解澳門本地升學選擇",
            "UM和MUST哪個更適合我？"
        ]
        
        for i, msg in enumerate(demo_messages, 1):
            print(f"\n學生: {msg}")
            time.sleep(1)
            
            response = qa_system.process_message(user_id, msg)
            print(f"AI助手: {response[:300]}...")
            time.sleep(2)
        
        # 展示推薦
        recommendations = qa_system.get_recommendations(user_id)
        print(f"\n個性化推薦 ({len(recommendations)}個):")
        for rec in recommendations:
            print(f"  • {rec['title']}: {rec['reason']}")
        
        # 展示用戶檔案
        profile = qa_system.get_user_profile(user_id)
        print(f"\n用戶檔案:")
        for key, value in profile.items():
            if value:
                print(f"  • {key}: {value}")
        
        return True
        
    except Exception as e:
        print(f"對話演示失敗: {e}")
        return False

def demo_api_integration():
    """演示API集成"""
    print_section("DeepSeek API集成演示")
    
    try:
        from macau_education_qa_system import DeepSeekAPI
        
        # 讀取配置
        with open("config.json", "r", encoding="utf-8") as f:
            config = json.load(f)
        
        api_key = config.get("api_config", {}).get("deepseek_api_key", "")
        if not api_key:
            print("未找到DeepSeek API密鑰，跳過API演示")
            return True
        
        # 初始化API
        api = DeepSeekAPI(api_key)
        
        # 測試對話
        test_messages = [
            {"role": "user", "content": "你好，我是澳門學生，想了解升學選擇"}
        ]
        
        print("正在調用DeepSeek API...")
        response = api.generate_response(test_messages, "你是一個友好的升學顧問")
        
        if response:
            print(f"API調用成功")
            print(f"回應示例: {response[:200]}...")
        else:
            print("API調用失敗")
            return False
        
        return True
        
    except Exception as e:
        print(f"API演示失敗: {e}")
        return False

def demo_web_interface():
    """演示Web界面"""
    print_section("Web界面演示")
    
    try:
        from web_app import app
        
        print("Web界面功能:")
        print("  • 響應式聊天界面")
        print("  • 實時用戶檔案更新")
        print("  • 個性化推薦顯示")
        print("  • 快速操作按鈕")
        print("  • 打字指示器")
        
        # 測試路由
        with app.test_client() as client:
            response = client.get('/')
            if response.status_code == 200:
                print("主頁路由正常")
            else:
                print(f"主頁路由異常: {response.status_code}")
                return False
            
            response = client.get('/health')
            if response.status_code == 200:
                health_data = response.get_json()
                print(f"健康檢查正常: {health_data['status']}")
            else:
                print(f"健康檢查異常: {response.status_code}")
                return False
        
        print("\n啟動Web服務器:")
        print("  python web_app.py")
        print("  然後訪問: http://localhost:5000")
        
        return True
        
    except Exception as e:
        print(f"Web界面演示失敗: {e}")
        return False

def show_usage_guide():
    """顯示使用指南"""
    print_section("使用指南")
    
    print("快速開始:")
    print("  1. 安裝依賴: pip install -r requirements.txt")
    print("  2. 配置API: 編輯config.json設置DeepSeek API密鑰")
    print("  3. 啟動系統: python start_qa_system.py")
    print("  4. 訪問界面: http://localhost:5000")
    
    print("\n測試系統:")
    print("  python test_qa_system.py")
    
    print("\n使用技巧:")
    print("  • 提供具體的個人信息（年級、科目、興趣）")
    print("  • 明確升學目標和偏好")
    print("  • 積極回答系統的引導性問題")
    
    print("\n故障排除:")
    print("  • 檢查config.json中的API密鑰")
    print("  • 確認數據庫文件路徑正確")
    print("  • 運行測試腳本診斷問題")

def main():
    """主函數"""
    print_banner()
    
    demos = [
        ("數據庫加載", demo_data_loading),
        ("對話系統", demo_conversation),
        ("API集成", demo_api_integration),
        ("Web界面", demo_web_interface)
    ]
    
    results = []
    
    for demo_name, demo_func in demos:
        try:
            result = demo_func()
            results.append((demo_name, result))
        except Exception as e:
            print(f"{demo_name}演示異常: {e}")
            results.append((demo_name, False))
    
    # 顯示使用指南
    show_usage_guide()
    
    # 總結結果
    print_section("演示結果總結")
    
    passed = 0
    total = len(results)
    
    for demo_name, result in results:
        status = "成功" if result else "失敗"
        print(f"{demo_name}: {status}")
        if result:
            passed += 1
    
    print(f"\n總計: {passed}/{total} 演示成功")
    
    if passed == total:
        print("所有演示成功！系統功能正常")
    else:
        print("部分演示失敗，請檢查錯誤信息")
    
    print("\n" + "=" * 80)
    print("詳細使用指南請查看: 澳門升學AI諮詢系統使用指南.md")
    print("=" * 80)

if __name__ == "__main__":
    main()
