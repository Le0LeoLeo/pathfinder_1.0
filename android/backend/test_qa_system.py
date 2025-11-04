#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統測試腳本
測試DeepSeek API集成和數據庫功能
"""

import os
import sys
import json
import logging
from datetime import datetime

# 配置日誌
logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)

def test_data_loading():
    """測試數據庫加載"""
    logger.info("📊 測試數據庫加載...")
    
    try:
        from macau_education_qa_system import MacauEducationDataProcessor
        
        # 初始化數據處理器
        data_processor = MacauEducationDataProcessor("D:/Cursor/澳門升學數據庫.json")
        
        # 測試各種數據獲取
        universities = data_processor.get_local_universities()
        logger.info(f"✅ 本地院校數據: {len(universities)}所")
        
        stats = data_processor.get_admission_statistics()
        logger.info(f"✅ 入學統計數據: {len(stats)}個類別")
        
        majors = data_processor.get_major_distribution()
        logger.info(f"✅ 專業分布數據: {len(majors)}個類別")
        
        pathways = data_processor.get_pathway_analysis()
        logger.info(f"✅ 升學路徑數據: {len(pathways)}個路徑")
        
        return True
        
    except Exception as e:
        logger.error(f"❌ 數據庫加載測試失敗: {e}")
        return False

def test_deepseek_api():
    """測試DeepSeek API"""
    logger.info("🤖 測試DeepSeek API...")
    
    try:
        from macau_education_qa_system import DeepSeekAPI
        
        # 讀取配置
        with open("config.json", "r", encoding="utf-8") as f:
            config = json.load(f)
        
        api_key = config.get("api_config", {}).get("deepseek_api_key", "")
        if not api_key:
            logger.error("❌ 未找到DeepSeek API密鑰")
            return False
        
        # 初始化API
        api = DeepSeekAPI(api_key)
        
        # 測試簡單對話
        test_messages = [
            {"role": "user", "content": "你好，我是澳門學生，想了解升學選擇"}
        ]
        
        response = api.generate_response(test_messages, "你是一個友好的升學顧問")
        
        if response and len(response) > 10:
            logger.info("✅ DeepSeek API測試成功")
            logger.info(f"📝 回應示例: {response[:100]}...")
            return True
        else:
            logger.error("❌ DeepSeek API回應異常")
            return False
            
    except Exception as e:
        logger.error(f"❌ DeepSeek API測試失敗: {e}")
        return False

def test_conversation_system():
    """測試對話系統"""
    logger.info("💬 測試對話系統...")
    
    try:
        from macau_education_qa_system import MacauEducationQASystem
        
        # 初始化系統
        qa_system = MacauEducationQASystem()
        
        # 測試用戶
        user_id = "test_user_001"
        
        # 開始對話
        welcome_msg = qa_system.start_conversation(user_id)
        logger.info("✅ 歡迎消息生成成功")
        
        # 測試用戶訊息處理
        test_messages = [
            "我是高三學生，TME選了經濟和英文",
            "我對旅遊業很有興趣，想留在澳門讀大學",
            "UM和IFTM哪個比較適合我？"
        ]
        
        for i, msg in enumerate(test_messages, 1):
            logger.info(f"📤 測試訊息 {i}: {msg}")
            response = qa_system.process_message(user_id, msg)
            logger.info(f"📥 AI回應 {i}: {response[:100]}...")
        
        # 測試推薦生成
        recommendations = qa_system.get_recommendations(user_id)
        logger.info(f"✅ 推薦生成成功: {len(recommendations)}個推薦")
        
        # 測試用戶檔案
        profile = qa_system.get_user_profile(user_id)
        logger.info(f"✅ 用戶檔案: {profile}")
        
        return True
        
    except Exception as e:
        logger.error(f"❌ 對話系統測試失敗: {e}")
        return False

def test_web_interface():
    """測試Web界面"""
    logger.info("🌐 測試Web界面...")
    
    try:
        from web_app import app
        
        # 測試路由
        with app.test_client() as client:
            # 測試主頁
            response = client.get('/')
            if response.status_code == 200:
                logger.info("✅ 主頁加載成功")
            else:
                logger.error(f"❌ 主頁加載失敗: {response.status_code}")
                return False
            
            # 測試健康檢查
            response = client.get('/health')
            if response.status_code == 200:
                health_data = response.get_json()
                logger.info(f"✅ 健康檢查成功: {health_data}")
            else:
                logger.error(f"❌ 健康檢查失敗: {response.status_code}")
                return False
        
        return True
        
    except Exception as e:
        logger.error(f"❌ Web界面測試失敗: {e}")
        return False

def run_all_tests():
    """運行所有測試"""
    print("=" * 60)
    print("🧪 澳門升學AI諮詢系統測試")
    print("=" * 60)
    
    tests = [
        ("數據庫加載", test_data_loading),
        ("DeepSeek API", test_deepseek_api),
        ("對話系統", test_conversation_system),
        ("Web界面", test_web_interface)
    ]
    
    results = []
    
    for test_name, test_func in tests:
        print(f"\n🔍 測試: {test_name}")
        print("-" * 40)
        
        try:
            result = test_func()
            results.append((test_name, result))
            
            if result:
                print(f"✅ {test_name} 測試通過")
            else:
                print(f"❌ {test_name} 測試失敗")
                
        except Exception as e:
            print(f"❌ {test_name} 測試異常: {e}")
            results.append((test_name, False))
    
    # 總結結果
    print("\n" + "=" * 60)
    print("📊 測試結果總結")
    print("=" * 60)
    
    passed = 0
    total = len(results)
    
    for test_name, result in results:
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"{test_name}: {status}")
        if result:
            passed += 1
    
    print(f"\n總計: {passed}/{total} 測試通過")
    
    if passed == total:
        print("🎉 所有測試通過！系統運行正常")
        return True
    else:
        print("⚠️ 部分測試失敗，請檢查錯誤信息")
        return False

if __name__ == "__main__":
    success = run_all_tests()
    sys.exit(0 if success else 1)
