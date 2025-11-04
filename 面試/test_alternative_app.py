#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試其他應用的百度AI API密鑰
嘗試使用截圖中顯示的其他應用
"""

import requests
import json
import time

class AlternativeAppTester:
    def __init__(self):
        # 嘗試使用其他應用的密鑰
        self.test_apps = [
            {
                "name": "APP_CPA",
                "app_id": "119491055",
                "api_key": "MzakylxwMs22DzBMokLqZvAN",
                "secret_key": "FvFP2IZMERVOMyXqgQEXKDUdA9RFbG75"
            }
        ]
        
        self.token_url = "https://aip.baidubce.com/oauth/2.0/token"
        
    def test_app_credentials(self, app_info):
        """測試單個應用的認證信息"""
        print(f"🧪 測試應用: {app_info['name']}")
        print(f"📱 AppID: {app_info['app_id']}")
        print(f"🔑 API Key: {app_info['api_key']}")
        print(f"🔐 Secret Key: {app_info['secret_key'][:10]}...")
        
        params = {
            "grant_type": "client_credentials",
            "client_id": app_info['api_key'],
            "client_secret": app_info['secret_key']
        }
        
        try:
            response = requests.post(self.token_url, params=params, timeout=10)
            
            if response.status_code == 200:
                result = response.json()
                if "access_token" in result:
                    print(f"✅ {app_info['name']} 認證成功!")
                    print(f"🎯 訪問令牌: {result['access_token'][:20]}...")
                    return True, app_info
                else:
                    print(f"❌ {app_info['name']} 認證失敗: {result}")
                    return False, None
            else:
                print(f"❌ {app_info['name']} 請求失敗: {response.status_code}")
                print(f"📄 響應: {response.text}")
                return False, None
                
        except Exception as e:
            print(f"❌ {app_info['name']} 發生錯誤: {e}")
            return False, None
    
    def run_all_tests(self):
        """測試所有應用"""
        print("🚀 測試所有百度AI應用")
        print("=" * 50)
        
        successful_apps = []
        
        for app_info in self.test_apps:
            print(f"\n🧪 測試 {app_info['name']}")
            print("-" * 30)
            success, app = self.test_app_credentials(app_info)
            if success:
                successful_apps.append(app)
            print("-" * 30)
            time.sleep(1)
        
        # 顯示結果
        print("\n📊 測試結果摘要")
        print("=" * 50)
        
        if successful_apps:
            print("✅ 找到可用的應用:")
            for app in successful_apps:
                print(f"  🎯 {app['name']}: {app['app_id']}")
            
            print(f"\n🎉 恭喜！找到 {len(successful_apps)} 個可用的應用！")
            return successful_apps[0]
        else:
            print("❌ 所有應用都無法使用")
            print("💡 建議:")
            print("1. 檢查Secret Key是否完整")
            print("2. 確認服務已開通")
            print("3. 重新生成密鑰")
            return None
    
    def provide_next_steps(self, working_app):
        """提供下一步建議"""
        print("\n💡 下一步建議")
        print("=" * 50)
        
        if working_app:
            print("✅ 找到可用的應用！")
            print(f"🎯 應用名稱: {working_app['name']}")
            print(f"📱 AppID: {working_app['app_id']}")
            print(f"🔑 API Key: {working_app['api_key']}")
            print(f"🔐 Secret Key: {working_app['secret_key']}")
            
            print("\n📱 Android應用配置:")
            print("請將以下信息更新到 strings.xml:")
            print(f'<string name="baidu_app_id">{working_app["app_id"]}</string>')
            print(f'<string name="baidu_api_key">{working_app["api_key"]}</string>')
            print(f'<string name="baidu_secret_key">{working_app["secret_key"]}</string>')
        else:
            print("❌ 需要重新配置應用")
            print("\n🔧 解決方案:")
            print("1. 登錄百度AI開放平台")
            print("2. 進入APP_CPA應用管理")
            print("3. 檢查Secret Key是否完整")
            print("4. 確認已開通語音服務")
            print("5. 如需要，重新生成Secret Key")

def main():
    tester = AlternativeAppTester()
    
    # 測試所有應用
    working_app = tester.run_all_tests()
    
    # 提供下一步建議
    tester.provide_next_steps(working_app)

if __name__ == "__main__":
    main()
