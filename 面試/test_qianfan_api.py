#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
百度千帆API 測試工具
使用您提供的千帆API密鑰進行測試
"""

import requests
import json
import time
import os

class QianfanAPITester:
    def __init__(self):
        self.qianfan_api_key = "bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61"
        self.qianfan_base_url = "https://qianfan.baidubce.com"
        self.chat_endpoint = "/v2/chat/completions"
        self.models_endpoint = "/v2/models"
        
    def test_qianfan_chat(self):
        """測試千帆API聊天功能"""
        print("🧪 測試千帆API聊天功能...")
        
        url = f"{self.qianfan_base_url}{self.chat_endpoint}"
        
        headers = {
            "Authorization": f"Bearer {self.qianfan_api_key}",
            "Content-Type": "application/json"
        }
        
        data = {
            "model": "ernie-4.5-turbo-128k",
            "messages": [
                {
                    "role": "user",
                    "content": "你好，請簡單介紹一下你自己。"
                }
            ],
            "temperature": 0.7,
            "max_tokens": 100
        }
        
        try:
            print("📡 發送請求到千帆API...")
            response = requests.post(url, headers=headers, json=data, timeout=30)
            
            print(f"📊 響應狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                print("✅ 千帆API調用成功!")
                print(f"🤖 AI回復: {result.get('choices', [{}])[0].get('message', {}).get('content', '無內容')}")
                return True
            else:
                print(f"❌ API調用失敗: {response.status_code}")
                print(f"📄 錯誤詳情: {response.text}")
                return False
                
        except requests.exceptions.Timeout:
            print("⏰ 請求超時")
            return False
        except requests.exceptions.ConnectionError:
            print("🌐 網絡連接錯誤")
            return False
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def test_qianfan_models(self):
        """測試獲取可用模型列表"""
        print("🧪 測試獲取千帆API模型列表...")
        
        url = f"{self.qianfan_base_url}{self.models_endpoint}"
        
        headers = {
            "Authorization": f"Bearer {self.qianfan_api_key}",
            "Content-Type": "application/json"
        }
        
        try:
            print("📡 發送請求到千帆API...")
            response = requests.get(url, headers=headers, timeout=30)
            
            print(f"📊 響應狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                print("✅ 成功獲取模型列表!")
                models = result.get('data', [])
                print(f"📋 可用模型數量: {len(models)}")
                for model in models[:5]:  # 只顯示前5個模型
                    print(f"  - {model.get('id', '未知')}: {model.get('object', '未知')}")
                return True
            else:
                print(f"❌ 獲取模型列表失敗: {response.status_code}")
                print(f"📄 錯誤詳情: {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def test_interview_scenario(self):
        """測試面試場景的AI對話"""
        print("🧪 測試面試場景AI對話...")
        
        url = f"{self.qianfan_base_url}{self.chat_endpoint}"
        
        headers = {
            "Authorization": f"Bearer {self.qianfan_api_key}",
            "Content-Type": "application/json"
        }
        
        data = {
            "model": "ernie-4.5-turbo-128k",
            "messages": [
                {
                    "role": "system",
                    "content": "你是一個專業的面試官，請用簡潔的語言進行面試。"
                },
                {
                    "role": "user",
                    "content": "請問您為什麼想要這份工作？"
                }
            ],
            "temperature": 0.7,
            "max_tokens": 200
        }
        
        try:
            print("📡 發送面試場景請求...")
            response = requests.post(url, headers=headers, json=data, timeout=30)
            
            print(f"📊 響應狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                print("✅ 面試場景測試成功!")
                ai_response = result.get('choices', [{}])[0].get('message', {}).get('content', '無內容')
                print(f"🎯 面試官回復: {ai_response}")
                return True
            else:
                print(f"❌ 面試場景測試失敗: {response.status_code}")
                print(f"📄 錯誤詳情: {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def run_all_tests(self):
        """運行所有測試"""
        print("🚀 百度千帆API 配置測試工具")
        print("=" * 50)
        print(f"🔑 使用API密鑰: {self.qianfan_api_key[:20]}...")
        print("=" * 50)
        
        tests = [
            ("千帆API聊天功能", self.test_qianfan_chat),
            ("模型列表獲取", self.test_qianfan_models),
            ("面試場景對話", self.test_interview_scenario)
        ]
        
        results = []
        
        for test_name, test_func in tests:
            print(f"\n🧪 開始測試: {test_name}")
            print("-" * 30)
            success = test_func()
            results.append((test_name, success))
            print("-" * 30)
            time.sleep(1)  # 避免請求過於頻繁
        
        # 顯示測試結果摘要
        print("\n📊 測試結果摘要")
        print("=" * 50)
        passed = 0
        for test_name, success in results:
            status = "✅ 通過" if success else "❌ 失敗"
            print(f"{test_name}: {status}")
            if success:
                passed += 1
        
        print(f"\n🎯 總體結果: {passed}/{len(results)} 測試通過")
        
        if passed == len(results):
            print("🎉 所有測試通過！千帆API配置正確！")
            return True
        else:
            print("⚠️ 部分測試失敗，請檢查API配置")
            return False

def main():
    """主函數"""
    tester = QianfanAPITester()
    
    print("🔍 檢查API密鑰...")
    if not tester.qianfan_api_key or tester.qianfan_api_key == "your_qianfan_api_key_here":
        print("❌ 請先配置千帆API密鑰")
        return
    
    print("✅ API密鑰已配置")
    
    # 運行所有測試
    success = tester.run_all_tests()
    
    if success:
        print("\n🎉 恭喜！千帆API測試全部通過！")
        print("💡 您可以在Android應用中使用這個API密鑰了")
    else:
        print("\n❌ 測試失敗，請檢查API配置")

if __name__ == "__main__":
    main()
