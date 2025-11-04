#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
百度AI API 密鑰診斷工具
幫助診斷和解決API認證問題
"""

import requests
import json
import time

class APIDiagnostic:
    def __init__(self):
        self.api_key = "bce-v3/ALTAK-karvq9B488zcunFR6MY8a/63aba77346c68bd79586adce333d65e6ca9dcd61"
        self.correct_endpoint = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions"
        
    def analyze_api_key(self):
        """分析API密鑰格式"""
        print("🔍 API密鑰格式分析")
        print("=" * 40)
        
        print(f"📏 密鑰長度: {len(self.api_key)} 字符")
        print(f"🔤 密鑰格式: {self.api_key[:20]}...")
        
        # 檢查密鑰格式
        if self.api_key.startswith("bce-v3/"):
            print("✅ 檢測到百度雲BCE格式的API密鑰")
            print("💡 這看起來像是百度雲的API密鑰")
        elif len(self.api_key) == 24:
            print("✅ 檢測到標準百度AI API Key格式")
        elif len(self.api_key) == 32:
            print("✅ 檢測到百度AI Secret Key格式")
        else:
            print("⚠️ 密鑰格式不常見，可能是其他類型的密鑰")
        
        print()
    
    def test_different_auth_methods(self):
        """測試不同的認證方法"""
        print("🧪 測試不同的認證方法")
        print("=" * 40)
        
        # 方法1: Bearer Token
        print("方法1: Bearer Token 認證")
        headers1 = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        
        # 方法2: API Key Header
        print("方法2: API Key Header 認證")
        headers2 = {
            "X-API-Key": self.api_key,
            "Content-Type": "application/json"
        }
        
        # 方法3: Query Parameter
        print("方法3: Query Parameter 認證")
        headers3 = {
            "Content-Type": "application/json"
        }
        
        test_data = {
            "messages": [{"role": "user", "content": "你好"}],
            "temperature": 0.7
        }
        
        methods = [
            ("Bearer Token", headers1, None),
            ("API Key Header", headers2, None),
            ("Query Parameter", headers3, f"?access_token={self.api_key}")
        ]
        
        for method_name, headers, url_suffix in methods:
            print(f"\n🧪 測試 {method_name}...")
            
            url = self.correct_endpoint
            if url_suffix:
                url += url_suffix
            
            try:
                response = requests.post(url, headers=headers, json=test_data, timeout=10)
                print(f"📊 狀態碼: {response.status_code}")
                
                if response.status_code == 200:
                    result = response.json()
                    if 'error_code' in result:
                        print(f"❌ 錯誤: {result['error_msg']}")
                        if result['error_code'] == 23:
                            print("💡 這表示API密鑰認證失敗")
                    else:
                        print("✅ 認證成功!")
                        return method_name, headers, url_suffix
                else:
                    print(f"📄 響應: {response.text[:100]}")
                    
            except Exception as e:
                print(f"❌ 請求失敗: {e}")
            
            time.sleep(1)
        
        return None, None, None
    
    def check_api_key_validity(self):
        """檢查API密鑰有效性"""
        print("🔍 檢查API密鑰有效性")
        print("=" * 40)
        
        # 嘗試獲取模型列表
        model_url = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/models"
        
        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        
        try:
            print("📡 嘗試獲取模型列表...")
            response = requests.get(model_url, headers=headers, timeout=10)
            
            print(f"📊 狀態碼: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                if 'data' in result:
                    print("✅ API密鑰有效，可以獲取模型列表")
                    models = result['data']
                    print(f"📋 可用模型數量: {len(models)}")
                    for model in models[:3]:
                        print(f"  - {model.get('id', '未知')}")
                    return True
                else:
                    print(f"❌ 響應格式異常: {result}")
            else:
                print(f"❌ 獲取模型列表失敗: {response.text}")
                
        except Exception as e:
            print(f"❌ 請求失敗: {e}")
        
        return False
    
    def provide_solutions(self):
        """提供解決方案"""
        print("💡 可能的解決方案")
        print("=" * 40)
        
        print("1. 🔑 檢查API密鑰是否正確:")
        print("   - 確認密鑰沒有多餘的空格或字符")
        print("   - 確認密鑰沒有過期")
        print("   - 確認密鑰對應的應用已啟用相關服務")
        
        print("\n2. 🌐 檢查網絡和權限:")
        print("   - 確認網絡連接正常")
        print("   - 確認沒有防火牆阻擋")
        print("   - 確認API密鑰有足夠的配額")
        
        print("\n3. 📋 檢查應用配置:")
        print("   - 在百度AI開放平台確認應用狀態")
        print("   - 確認已開通文心一言服務")
        print("   - 確認應用類型設置正確")
        
        print("\n4. 🔄 嘗試重新生成密鑰:")
        print("   - 在百度AI開放平台重新生成API密鑰")
        print("   - 使用新的密鑰進行測試")
        
        print("\n5. 📞 聯繫支持:")
        print("   - 如果問題持續，可以聯繫百度AI技術支持")
        print("   - 提供錯誤代碼: 23 (IAM API-KEY authentication failed)")
    
    def run_diagnosis(self):
        """運行完整診斷"""
        print("🚀 百度AI API 密鑰診斷工具")
        print("=" * 50)
        
        # 分析API密鑰
        self.analyze_api_key()
        
        # 測試不同認證方法
        successful_method, successful_headers, successful_url_suffix = self.test_different_auth_methods()
        
        if successful_method:
            print(f"\n✅ 找到有效的認證方法: {successful_method}")
            print("💡 您可以使用這種認證方法")
        else:
            print("\n❌ 所有認證方法都失敗了")
        
        # 檢查API密鑰有效性
        is_valid = self.check_api_key_validity()
        
        if not is_valid:
            print("\n⚠️ API密鑰可能無效或配置有問題")
            self.provide_solutions()
        
        print("\n" + "=" * 50)
        print("🎯 診斷完成")

def main():
    diagnostic = APIDiagnostic()
    diagnostic.run_diagnosis()

if __name__ == "__main__":
    main()
