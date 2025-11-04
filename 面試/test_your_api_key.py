#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試您現有的百度API密鑰
使用您提供的密鑰進行測試
"""

import requests
import json
import time

class YourAPIKeyTester:
    def __init__(self):
        # 您提供的API密鑰
        self.your_api_key = "bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61"
        
        # 可能的端點
        self.endpoints = {
            "千帆文本生成": "https://qianfan.baidubce.com/v2/chat/completions",
            "文心一言": "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions",
            "文心一言Turbo": "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/eb-instant",
        }
        
    def test_endpoint(self, name, url):
        """測試特定端點"""
        print(f"🧪 測試 {name}...")
        print(f"📍 端點: {url}")
        
        headers = {
            "Authorization": f"Bearer {self.your_api_key}",
            "Content-Type": "application/json"
        }
        
        data = {
            "messages": [{"role": "user", "content": "你好"}],
            "temperature": 0.7
        }
        
        try:
            response = requests.post(url, headers=headers, json=data, timeout=10)
            print(f"📊 狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                
                # 檢查是否成功
                if "choices" in result:
                    content = result["choices"][0]["message"]["content"]
                    print(f"✅ {name} 測試成功!")
                    print(f"🤖 AI回復: {content}")
                    return True, url
                elif "result" in result:
                    print(f"✅ {name} 測試成功!")
                    print(f"🤖 AI回復: {result['result']}")
                    return True, url
                elif "error_code" in result:
                    print(f"❌ {name} 錯誤: {result['error_msg']}")
                    if result['error_code'] == 23:
                        print("💡 這表示API密鑰認證失敗")
                    return False, None
                else:
                    print(f"📄 響應: {json.dumps(result, ensure_ascii=False, indent=2)}")
                    return False, None
            else:
                print(f"❌ 請求失敗: {response.status_code}")
                print(f"📄 響應: {response.text[:200]}")
                return False, None
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False, None
    
    def test_all_endpoints(self):
        """測試所有可能的端點"""
        print("🚀 測試您現有的百度API密鑰")
        print("=" * 50)
        print(f"🔑 使用密鑰: {self.your_api_key[:30]}...")
        print("=" * 50)
        
        successful_endpoints = []
        
        for name, url in self.endpoints.items():
            print(f"\n🧪 測試 {name}")
            print("-" * 30)
            success, endpoint = self.test_endpoint(name, url)
            if success:
                successful_endpoints.append((name, endpoint))
            print("-" * 30)
            time.sleep(1)
        
        # 顯示結果
        print("\n📊 測試結果摘要")
        print("=" * 50)
        
        if successful_endpoints:
            print("✅ 找到可用的端點:")
            for name, url in successful_endpoints:
                print(f"  🎯 {name}: {url}")
            
            print(f"\n🎉 恭喜！您的API密鑰可以正常工作！")
            print("💡 建議使用第一個成功的端點進行開發")
            return successful_endpoints[0][1]
        else:
            print("❌ 所有端點都無法使用")
            print("💡 可能的原因:")
            print("   1. API密鑰已過期或無效")
            print("   2. 密鑰沒有開通相應服務")
            print("   3. 網絡連接問題")
            print("   4. 需要重新獲取百度AI開放平台的密鑰")
            return None
    
    def provide_next_steps(self, working_endpoint):
        """提供下一步建議"""
        print("\n💡 下一步建議")
        print("=" * 50)
        
        if working_endpoint:
            print("✅ 您的API密鑰可以正常使用！")
            print(f"🎯 建議使用端點: {working_endpoint}")
            print("\n📱 Android應用配置:")
            print("1. 在 strings.xml 中更新API密鑰")
            print("2. 使用找到的端點進行開發")
            print("3. 測試語音識別和語音合成功能")
        else:
            print("❌ 需要重新獲取API密鑰")
            print("\n🔑 獲取新的百度AI開放平台密鑰:")
            print("1. 訪問 https://ai.baidu.com/")
            print("2. 註冊並登錄")
            print("3. 創建新應用")
            print("4. 獲取 APP ID, API Key, Secret Key")
            print("5. 開通所需服務:")
            print("   - 短語音識別標準版")
            print("   - 短文本在線合成")
            print("   - 文心一言")

def main():
    tester = YourAPIKeyTester()
    
    # 測試所有端點
    working_endpoint = tester.test_all_endpoints()
    
    # 提供下一步建議
    tester.provide_next_steps(working_endpoint)

if __name__ == "__main__":
    main()
