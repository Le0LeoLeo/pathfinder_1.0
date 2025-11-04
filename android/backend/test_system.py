#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統 - 測試腳本
測試系統各個組件的功能
"""

import json
import unittest
from unittest.mock import Mock, patch
import sys
import os

# 添加當前目錄到Python路徑
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from macau_education_qa_system import (
    MacauEducationDataProcessor,
    PromptSystem,
    ConversationManager,
    UserProfile,
    ConversationContext,
    InteractionType
)

class TestMacauEducationDataProcessor(unittest.TestCase):
    """測試數據處理器"""
    
    def setUp(self):
        """設置測試環境"""
        self.test_data = {
            "澳門升學數據庫": {
                "澳門本地院校": {
                    "澳門大學": {
                        "特色": "國際化程度高",
                        "熱門專業": {
                            "工商管理": {
                                "JAE要求": "高分"
                            }
                        }
                    }
                },
                "關鍵統計數據": {
                    "2025年全國聯招澳門區": {
                        "錄取率": "4.5%"
                    }
                }
            }
        }
        
        # 創建測試數據文件
        with open('test_data.json', 'w', encoding='utf-8') as f:
            json.dump(self.test_data, f, ensure_ascii=False, indent=2)
        
        self.processor = MacauEducationDataProcessor('test_data.json')
    
    def tearDown(self):
        """清理測試環境"""
        if os.path.exists('test_data.json'):
            os.remove('test_data.json')
    
    def test_load_data(self):
        """測試數據載入"""
        self.assertIsNotNone(self.processor.education_data)
        self.assertIn("澳門升學數據庫", self.processor.education_data)
    
    def test_get_local_universities(self):
        """測試獲取本地大學資訊"""
        universities = self.processor.get_local_universities()
        self.assertIn("澳門大學", universities)
        self.assertEqual(universities["澳門大學"]["特色"], "國際化程度高")
    
    def test_get_admission_statistics(self):
        """測試獲取入學統計"""
        stats = self.processor.get_admission_statistics()
        self.assertIn("2025年全國聯招澳門區", stats)
        self.assertEqual(stats["2025年全國聯招澳門區"]["錄取率"], "4.5%")

class TestPromptSystem(unittest.TestCase):
    """測試提示詞系統"""
    
    def setUp(self):
        self.prompt_system = PromptSystem()
        self.context = ConversationContext(
            user_profile=UserProfile(),
            conversation_history=[],
            interaction_stage=InteractionType.EXPLORATION
        )
    
    def test_initialization(self):
        """測試初始化"""
        self.assertIsNotNone(self.prompt_system.prompts)
        self.assertIn(InteractionType.EXPLORATION, self.prompt_system.prompts)
    
    def test_get_exploration_prompt(self):
        """測試獲取探索性提示詞"""
        prompt = self.prompt_system.get_prompt(InteractionType.EXPLORATION, self.context)
        self.assertIsInstance(prompt, str)
        self.assertGreater(len(prompt), 0)
    
    def test_get_personalized_prompt(self):
        """測試獲取個性化提示詞"""
        self.context.user_profile.tme_subjects = ["經濟", "英文"]
        prompt = self.prompt_system.get_prompt(InteractionType.PERSONALIZED, self.context)
        self.assertIsInstance(prompt, str)

class TestUserProfile(unittest.TestCase):
    """測試用戶檔案"""
    
    def test_user_profile_creation(self):
        """測試用戶檔案創建"""
        profile = UserProfile()
        self.assertIsNone(profile.tme_subjects)
        self.assertIsNone(profile.interests)
    
    def test_user_profile_with_data(self):
        """測試帶數據的用戶檔案"""
        profile = UserProfile(
            tme_subjects=["經濟", "英文"],
            interests=["旅遊業", "金融業"]
        )
        self.assertEqual(profile.tme_subjects, ["經濟", "英文"])
        self.assertEqual(profile.interests, ["旅遊業", "金融業"])

class TestConversationManager(unittest.TestCase):
    """測試對話管理器"""
    
    def setUp(self):
        # 創建模擬組件
        self.mock_data_processor = Mock()
        self.mock_deepseek_api = Mock()
        self.mock_prompt_system = Mock()
        
        # 設置模擬返回值
        self.mock_data_processor.get_local_universities.return_value = {}
        self.mock_data_processor.get_admission_statistics.return_value = {}
        self.mock_data_processor.get_pathway_analysis.return_value = {}
        
        self.mock_deepseek_api.generate_response.return_value = "這是一個測試回應"
        
        self.conversation_manager = ConversationManager(
            self.mock_data_processor,
            self.mock_deepseek_api,
            self.mock_prompt_system
        )
    
    def test_start_conversation(self):
        """測試開始對話"""
        user_id = "test_user"
        response = self.conversation_manager.start_conversation(user_id)
        
        self.assertIsInstance(response, str)
        self.assertIn(user_id, self.conversation_manager.contexts)
        self.assertGreater(len(response), 0)
    
    def test_process_message(self):
        """測試處理訊息"""
        user_id = "test_user"
        
        # 先開始對話
        self.conversation_manager.start_conversation(user_id)
        
        # 處理訊息
        response = self.conversation_manager.process_message(user_id, "我是高三學生")
        
        self.assertIsInstance(response, str)
        self.mock_deepseek_api.generate_response.assert_called()
    
    def test_update_user_profile(self):
        """測試更新用戶檔案"""
        user_id = "test_user"
        self.conversation_manager.start_conversation(user_id)
        
        context = self.conversation_manager.contexts[user_id]
        
        # 測試TME科目檢測
        self.conversation_manager._update_user_profile(context, "我TME選了經濟和英文")
        self.assertIn("經濟", context.user_profile.tme_subjects)
        self.assertIn("英文", context.user_profile.tme_subjects)
        
        # 測試興趣檢測
        self.conversation_manager._update_user_profile(context, "我對旅遊業很有興趣")
        self.assertIn("旅遊酒店業", context.user_profile.interests)

class TestSystemIntegration(unittest.TestCase):
    """測試系統整合"""
    
    @patch('macau_education_qa_system.DeepSeekAPI')
    def test_system_initialization(self, mock_deepseek):
        """測試系統初始化"""
        # 創建測試配置
        test_config = {
            "data_file": "澳門升學數據庫.json",
            "deepseek_api_key": "test_key"
        }
        
        with open('test_config.json', 'w', encoding='utf-8') as f:
            json.dump(test_config, f)
        
        try:
            from macau_education_qa_system import MacauEducationQASystem
            system = MacauEducationQASystem('test_config.json')
            
            self.assertIsNotNone(system.data_processor)
            self.assertIsNotNone(system.prompt_system)
            self.assertIsNotNone(system.conversation_manager)
            
        finally:
            if os.path.exists('test_config.json'):
                os.remove('test_config.json')

def run_functional_tests():
    """運行功能測試"""
    print("開始功能測試...")
    print("-" * 50)
    
    # 測試數據處理
    print("測試數據處理...")
    try:
        processor = MacauEducationDataProcessor("澳門升學數據庫.json")
        universities = processor.get_local_universities()
        print(f"成功載入 {len(universities)} 所本地院校")
        
        stats = processor.get_admission_statistics()
        print(f"成功載入統計數據")
        
    except Exception as e:
        print(f"數據處理測試失敗: {e}")
    
    # 測試提示詞系統
    print("\n測試提示詞系統...")
    try:
        prompt_system = PromptSystem()
        context = ConversationContext(
            user_profile=UserProfile(),
            interaction_stage=InteractionType.EXPLORATION
        )
        
        prompt = prompt_system.get_prompt(InteractionType.EXPLORATION, context)
        print(f"成功生成提示詞: {prompt[:50]}...")
        
    except Exception as e:
        print(f"提示詞系統測試失敗: {e}")
    
    print("\n" + "-" * 50)
    print("功能測試完成")

def run_demo_conversation():
    """運行演示對話"""
    print("\n演示對話模式")
    print("-" * 50)
    
    try:
        # 創建模擬的QA系統
        from macau_education_qa_system import MacauEducationQASystem
        
        # 使用模擬API
        with patch('macau_education_qa_system.DeepSeekAPI') as mock_api:
            mock_api.return_value.generate_response.return_value = """
你好！我了解到你是高三學生，TME選了經濟和英文，這是很好的組合！

基於你的背景，我推薦以下升學路徑：

1. 澳門大學國際整合工商管理
   - 你的經濟和英文基礎很適合
   - 結合澳門金融業發展前景

2. 澳門旅遊學院旅遊管理
   - 直接對接澳門核心產業
   - 升學率94.7%，機會較大

你更傾向於哪個方向呢？我可以為你詳細分析！
            """
            
            system = MacauEducationQASystem()
            user_id = "demo_user"
            
            print("AI: " + system.start_conversation(user_id))
            
            test_messages = [
                "我是高三學生，TME選了經濟和英文",
                "我對旅遊業有興趣，想留在澳門",
                "UM和IFTM哪個比較適合我？"
            ]
            
            for msg in test_messages:
                print(f"\n用戶: {msg}")
                response = system.process_message(user_id, msg)
                print(f"AI: {response}")
                
                # 顯示推薦
                recommendations = system.get_recommendations(user_id)
                if recommendations:
                    print("\n個性化推薦:")
                    for rec in recommendations[:2]:  # 只顯示前2個
                        print(f"  • {rec['title']}: {rec['reason']}")
    
    except Exception as e:
        print(f"演示對話失敗: {e}")
    
    print("\n" + "-" * 50)
    print("演示對話完成")

def main():
    """主測試函數"""
    print("澳門升學AI諮詢系統 - 測試套件")
    print("=" * 60)
    
    # 選擇測試模式
    print("請選擇測試模式:")
    print("1. 單元測試 (Unit Tests)")
    print("2. 功能測試 (Functional Tests)")
    print("3. 演示對話 (Demo Conversation)")
    print("4. 全部測試 (All Tests)")
    
    try:
        choice = input("\n請輸入選擇 (1-4): ").strip()
        
        if choice == "1":
            print("\n運行單元測試...")
            unittest.main(argv=[''], exit=False, verbosity=2)
            
        elif choice == "2":
            run_functional_tests()
            
        elif choice == "3":
            run_demo_conversation()
            
        elif choice == "4":
            print("\n運行單元測試...")
            unittest.main(argv=[''], exit=False, verbosity=1)
            run_functional_tests()
            run_demo_conversation()
            
        else:
            print("無效選擇")
            
    except KeyboardInterrupt:
        print("\n\n測試已中斷")
    except Exception as e:
        print(f"\n測試過程中發生錯誤: {e}")
    
    print("\n測試完成！")

if __name__ == "__main__":
    main()
