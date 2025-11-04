#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試 API 優先 + 數據庫整合架構
驗證智能數據注入和 DeepSeek API 集成
"""

import sys
import os

# 添加backend目錄到路徑
sys.path.insert(0, os.path.join(os.path.dirname(__file__), 'backend'))

from macau_education_qa_system import MacauEducationQASystem
import json

def print_section(title):
    """打印分隔線"""
    print("\n" + "="*60)
    print(f"  {title}")
    print("="*60 + "\n")

def test_database_loading():
    """測試數據庫加載"""
    print_section("測試 1: 數據庫加載")
    
    try:
        with open('澳門升學數據庫.json', 'r', encoding='utf-8') as f:
            db = json.load(f)
            
        print("✅ 數據庫加載成功！")
        print(f"📊 數據源數量: {len(db['澳門升學數據庫']['數據來源'])}")
        print(f"📊 更新日期: {db['澳門升學數據庫']['更新日期']}")
        
        # 檢查關鍵數據
        key_stats = db['澳門升學數據庫']['關鍵統計數據']
        print(f"\n關鍵統計數據:")
        print(f"  • 2025年全國聯招: {key_stats['2025年全國聯招澳門區']['報名人數']}人報名, {key_stats['2025年全國聯招澳門區']['錄取人數']}人錄取")
        print(f"  • 2025年保送生: {key_stats['2025年保送生']['總錄取人數']}人")
        print(f"  • 23-24學年升學率: {key_stats['23-24學年澳門高中畢業生']['升學率']}")
        
        return True
        
    except Exception as e:
        print(f"❌ 數據庫加載失敗: {e}")
        return False

def test_system_initialization():
    """測試系統初始化"""
    print_section("測試 2: 系統初始化")
    
    try:
        # 使用config.json或環境變量
        qa_system = MacauEducationQASystem("backend/config.json")
        print("✅ QA系統初始化成功！")
        
        # 檢查組件
        print("\n系統組件:")
        print(f"  • DataProcessor: {qa_system.data_processor is not None}")
        print(f"  • DeepSeekAPI: {qa_system.deepseek_api is not None}")
        print(f"  • PromptSystem: {qa_system.prompt_system is not None}")
        print(f"  • ConversationManager: {qa_system.conversation_manager is not None}")
        
        return qa_system
        
    except Exception as e:
        print(f"❌ 系統初始化失敗: {e}")
        return None

def test_intelligent_database_injection(qa_system):
    """測試智能數據庫注入"""
    print_section("測試 3: 智能數據庫注入")
    
    if not qa_system:
        print("⚠️  跳過測試（系統未初始化）")
        return False
    
    try:
        # 創建測試用戶
        test_user_id = "test_user_001"
        
        # 啟動對話（初始化上下文）
        welcome_msg = qa_system.start_conversation(test_user_id)
        print(f"✅ 對話啟動成功")
        print(f"歡迎消息: {welcome_msg[:100]}...")
        
        # 獲取用戶上下文
        context = qa_system.conversation_manager.get_user_context(test_user_id)
        
        # 測試數據庫注入
        database_context = qa_system.conversation_manager._build_intelligent_database_context(context)
        
        print(f"\n📊 數據庫注入統計:")
        print(f"  • 注入內容長度: {len(database_context)} 字符")
        print(f"  • 包含「關鍵統計數據」: {'關鍵統計數據' in database_context}")
        print(f"  • 包含「專業錄取分布」: {'專業錄取分布' in database_context}")
        print(f"  • 包含「澳門本地院校」: {'澳門本地院校' in database_context}")
        print(f"  • 包含「升學路徑分析」: {'升學路徑分析' in database_context}")
        print(f"  • 包含「決策支援工具」: {'決策支援工具' in database_context}")
        
        # 預覽部分內容
        print(f"\n📝 數據注入預覽（前500字符）:")
        print(database_context[:500])
        print("...")
        
        return True
        
    except Exception as e:
        print(f"❌ 數據庫注入測試失敗: {e}")
        import traceback
        traceback.print_exc()
        return False

def test_system_prompt_generation(qa_system):
    """測試系統提示詞生成"""
    print_section("測試 4: 系統提示詞生成")
    
    if not qa_system:
        print("⚠️  跳過測試（系統未初始化）")
        return False
    
    try:
        test_user_id = "test_user_002"
        qa_system.start_conversation(test_user_id)
        
        # 模擬用戶提問
        user_message = "我TME經濟科目表現不錯，想了解內地升學的機會"
        
        # 獲取上下文
        context = qa_system.conversation_manager.get_user_context(test_user_id)
        
        # 更新用戶檔案
        qa_system.conversation_manager._update_user_profile(context, user_message)
        
        # 生成系統提示詞
        system_prompt = qa_system.conversation_manager._generate_system_prompt(context)
        
        print(f"✅ 系統提示詞生成成功")
        print(f"\n📊 提示詞統計:")
        print(f"  • 總長度: {len(system_prompt)} 字符")
        print(f"  • 包含用戶檔案: {'用戶檔案' in system_prompt}")
        print(f"  • 包含回應策略: {'回應策略' in system_prompt}")
        print(f"  • 包含數據庫注入: {'完整澳門升學數據庫' in system_prompt}")
        
        # 檢查用戶檔案是否更新
        print(f"\n👤 用戶檔案更新:")
        print(f"  • TME科目: {context.user_profile.tme_subjects}")
        print(f"  • 興趣領域: {context.user_profile.interests}")
        print(f"  • 升學偏好: {context.user_profile.study_preferences}")
        
        # 預覽提示詞
        print(f"\n📝 系統提示詞預覽（前800字符）:")
        print(system_prompt[:800])
        print("...")
        
        return True
        
    except Exception as e:
        print(f"❌ 系統提示詞生成測試失敗: {e}")
        import traceback
        traceback.print_exc()
        return False

def test_api_integration(qa_system):
    """測試 API 集成（僅檢查配置，不實際調用）"""
    print_section("測試 5: API 集成檢查")
    
    if not qa_system:
        print("⚠️  跳過測試（系統未初始化）")
        return False
    
    try:
        api = qa_system.deepseek_api
        
        print("✅ DeepSeek API 配置檢查:")
        print(f"  • API Key 已設置: {bool(api.api_key)}")
        print(f"  • Base URL: {api.base_url}")
        print(f"  • Headers 配置: {list(api.headers.keys())}")
        
        if not api.api_key:
            print("\n⚠️  注意: API Key 未設置")
            print("  請在 backend/config.json 中配置 deepseek_api_key")
            print("  或設置環境變量: export DEEPSEEK_API_KEY='your_key'")
        else:
            print("\n✅ API 已就緒，可進行實際調用")
        
        return True
        
    except Exception as e:
        print(f"❌ API 集成檢查失敗: {e}")
        return False

def test_conversation_flow(qa_system):
    """測試完整對話流程（不調用API）"""
    print_section("測試 6: 對話流程模擬")
    
    if not qa_system:
        print("⚠️  跳過測試（系統未初始化）")
        return False
    
    try:
        test_user_id = "test_user_003"
        
        # 1. 啟動對話
        welcome = qa_system.start_conversation(test_user_id)
        print(f"✅ Step 1: 啟動對話")
        print(f"   歡迎消息: {welcome[:80]}...")
        
        # 2. 模擬用戶消息處理流程（不實際調用API）
        context = qa_system.conversation_manager.get_user_context(test_user_id)
        
        test_messages = [
            "我TME數學成績很好",
            "對科技和人工智能比較感興趣",
            "想了解內地保送的機會"
        ]
        
        for i, msg in enumerate(test_messages, 2):
            print(f"\n✅ Step {i}: 處理用戶消息")
            print(f"   用戶: {msg}")
            
            # 更新用戶檔案
            qa_system.conversation_manager._update_user_profile(context, msg)
            
            # 記錄消息
            context.conversation_history.append({
                "role": "user",
                "content": msg,
                "timestamp": "test"
            })
        
        # 檢查最終用戶檔案
        print(f"\n📊 最終用戶檔案:")
        profile = context.user_profile
        print(f"  • TME科目: {profile.tme_subjects}")
        print(f"  • 興趣領域: {profile.interests}")
        print(f"  • 升學偏好: {profile.study_preferences}")
        print(f"  • 對話輪數: {len(context.conversation_history)}")
        
        # 生成推薦
        recommendations = qa_system.conversation_manager.generate_recommendations(test_user_id)
        print(f"\n💡 生成推薦數量: {len(recommendations)}")
        for rec in recommendations[:3]:
            print(f"  • {rec.get('title', 'N/A')}: {rec.get('reason', 'N/A')}")
        
        return True
        
    except Exception as e:
        print(f"❌ 對話流程測試失敗: {e}")
        import traceback
        traceback.print_exc()
        return False

def main():
    """主測試流程"""
    print("\n" + "🎯"*30)
    print("  澳門升學AI系統 - API優先+數據庫整合架構測試")
    print("🎯"*30)
    
    results = {}
    
    # 測試1: 數據庫加載
    results['數據庫加載'] = test_database_loading()
    
    # 測試2: 系統初始化
    qa_system = test_system_initialization()
    results['系統初始化'] = qa_system is not None
    
    # 測試3: 智能數據庫注入
    results['數據庫注入'] = test_intelligent_database_injection(qa_system)
    
    # 測試4: 系統提示詞生成
    results['提示詞生成'] = test_system_prompt_generation(qa_system)
    
    # 測試5: API 集成
    results['API集成'] = test_api_integration(qa_system)
    
    # 測試6: 對話流程
    results['對話流程'] = test_conversation_flow(qa_system)
    
    # 總結
    print_section("測試總結")
    
    total_tests = len(results)
    passed_tests = sum(1 for v in results.values() if v)
    
    print(f"📊 測試結果:")
    for test_name, result in results.items():
        status = "✅ 通過" if result else "❌ 失敗"
        print(f"  • {test_name}: {status}")
    
    print(f"\n🎯 總體結果: {passed_tests}/{total_tests} 測試通過")
    
    if passed_tests == total_tests:
        print("\n🎉 恭喜！所有測試通過！")
        print("✅ API 優先 + 數據庫整合架構運行正常")
        print("\n📝 下一步:")
        print("  1. 配置 DeepSeek API Key")
        print("  2. 啟動後端服務: cd backend && python main.py")
        print("  3. 啟動 Android 應用進行實際測試")
    else:
        print("\n⚠️  部分測試失敗，請檢查錯誤信息")
    
    print("\n" + "="*60 + "\n")

if __name__ == "__main__":
    main()

