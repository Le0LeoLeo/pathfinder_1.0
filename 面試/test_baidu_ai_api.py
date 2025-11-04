#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
百度AI開放平台 API 測試工具
使用您提供的API密鑰進行測試
"""

import requests
import json
import time
import os

class BaiduAITester:
    def __init__(self):
        # 您提供的API密鑰
        self.api_key = "bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61"
        
        # 百度AI開放平台端點
        self.token_url = "https://aip.baidubce.com/oauth/2.0/token"
        self.nlp_url = "https://aip.baidubce.com/rpc/2.0/nlp/v1/sentiment_classify"
        self.tts_url = "https://tsn.baidu.com/text2audio"
        
        self.access_token = ""
        
    def get_access_token(self):
        """獲取訪問令牌"""
        print("🔑 獲取百度AI訪問令牌...")
        
        # 百度AI開放平台需要APP ID和Secret Key來獲取token
        # 但您提供的是API Key格式，我們需要先確認這是什麼類型的密鑰
        
        print("⚠️ 檢測到您提供的是API Key格式的密鑰")
        print("💡 這可能是百度千帆API的密鑰，但我們需要確認正確的端點")
        
        # 嘗試不同的認證方式
        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        
        # 測試不同的端點
        test_endpoints = [
            "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions",
            "https://qianfan.baidubce.com/chat/completions",
            "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/eb-instant",
        ]
        
        for endpoint in test_endpoints:
            print(f"🧪 測試端點: {endpoint}")
            try:
                data = {
                    "messages": [{"role": "user", "content": "你好"}],
                    "temperature": 0.7
                }
                
                response = requests.post(endpoint, headers=headers, json=data, timeout=10)
                print(f"📊 狀態碼: {response.status_code}")
                
                if response.status_code == 200:
                    print("✅ 找到正確的端點!")
                    return endpoint, response.json()
                elif response.status_code == 401:
                    print("🔐 認證失敗，但端點可能正確")
                elif response.status_code == 404:
                    print("❌ 端點不存在")
                else:
                    print(f"📄 響應: {response.text[:200]}")
                    
            except Exception as e:
                print(f"❌ 請求失敗: {e}")
            
            time.sleep(1)
        
        return None, None
    
    def test_chat_completion(self, endpoint):
        """測試聊天完成功能"""
        print("🧪 測試聊天完成功能...")
        
        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        
        data = {
            "messages": [
                {
                    "role": "user",
                    "content": "請簡單介紹一下你自己，並說明你能幫助我做什麼。"
                }
            ],
            "temperature": 0.7,
            "max_tokens": 200
        }
        
        try:
            print("📡 發送聊天請求...")
            response = requests.post(endpoint, headers=headers, json=data, timeout=30)
            
            print(f"📊 響應狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                print("✅ 聊天功能測試成功!")
                
                # 解析響應
                if 'result' in result:
                    print(f"🤖 AI回復: {result['result']}")
                elif 'choices' in result:
                    content = result['choices'][0]['message']['content']
                    print(f"🤖 AI回復: {content}")
                else:
                    print(f"📄 完整響應: {json.dumps(result, ensure_ascii=False, indent=2)}")
                
                return True
            else:
                print(f"❌ 聊天功能測試失敗: {response.status_code}")
                print(f"📄 錯誤詳情: {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def test_interview_scenario(self, endpoint):
        """測試面試場景"""
        print("🧪 測試面試場景...")
        
        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        
        data = {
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
            response = requests.post(endpoint, headers=headers, json=data, timeout=30)
            
            print(f"📊 響應狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                print("✅ 面試場景測試成功!")
                
                # 解析響應
                if 'result' in result:
                    print(f"🎯 面試官回復: {result['result']}")
                elif 'choices' in result:
                    content = result['choices'][0]['message']['content']
                    print(f"🎯 面試官回復: {content}")
                else:
                    print(f"📄 完整響應: {json.dumps(result, ensure_ascii=False, indent=2)}")
                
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
        print("🚀 百度AI API 配置測試工具")
        print("=" * 50)
        print(f"🔑 使用API密鑰: {self.api_key[:30]}...")
        print("=" * 50)
        
        # 首先找到正確的端點
        endpoint, initial_response = self.get_access_token()
        
        if not endpoint:
            print("❌ 無法找到正確的API端點")
            print("💡 請確認您的API密鑰是否正確，或者是否需要其他認證信息")
            return False
        
        print(f"✅ 找到正確端點: {endpoint}")
        
        # 運行功能測試
        tests = [
            ("聊天完成功能", lambda: self.test_chat_completion(endpoint)),
            ("面試場景測試", lambda: self.test_interview_scenario(endpoint))
        ]
        
        results = []
        
        for test_name, test_func in tests:
            print(f"\n🧪 開始測試: {test_name}")
            print("-" * 30)
            success = test_func()
            results.append((test_name, success))
            print("-" * 30)
            time.sleep(2)  # 避免請求過於頻繁
        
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
            print("🎉 所有測試通過！API配置正確！")
            print(f"💡 正確的端點: {endpoint}")
            return True
        else:
            print("⚠️ 部分測試失敗，請檢查API配置")
            return False

def main():
    """主函數"""
    tester = BaiduAITester()
    
    print("🔍 檢查API密鑰...")
    if not tester.api_key or tester.api_key == "your_api_key_here":
        print("❌ 請先配置API密鑰")
        return
    
    print("✅ API密鑰已配置")
    
    # 運行所有測試
    success = tester.run_all_tests()
    
    if success:
        print("\n🎉 恭喜！百度AI API測試全部通過！")
        print("💡 您可以在Android應用中使用這個API密鑰了")
    else:
        print("\n❌ 測試失敗，請檢查API配置")

if __name__ == "__main__":
    main()
