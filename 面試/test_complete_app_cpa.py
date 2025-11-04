#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
測試APP_CPA應用的完整百度AI API密鑰
使用用戶提供的完整Secret Key
"""

import requests
import json
import time
import base64
import urllib.parse

class CompleteAppCPAAPITester:
    def __init__(self):
        # APP_CPA應用的完整密鑰
        self.app_id = "119491055"
        self.api_key = "MzakylxwMs22DzBMokLqZvAN"
        self.secret_key = "FvFP2IZMErVOMyXqgQEXKDUdA9RFbG75"  # 用戶提供的完整密鑰
        
        # API端點
        self.token_url = "https://aip.baidubce.com/oauth/2.0/token"
        self.speech_recognition_url = "http://vop.baidu.com/server_api"
        self.text_to_speech_url = "http://tsn.baidu.com/text2audio"
        
        self.access_token = ""
        
    def get_access_token(self) -> bool:
        """獲取訪問令牌"""
        print("🔑 獲取APP_CPA應用的訪問令牌...")
        print(f"📱 AppID: {self.app_id}")
        print(f"🔑 API Key: {self.api_key}")
        print(f"🔐 Secret Key: {self.secret_key}")
        
        params = {
            "grant_type": "client_credentials",
            "client_id": self.api_key,
            "client_secret": self.secret_key
        }
        
        try:
            response = requests.post(self.token_url, params=params, timeout=10)
            
            if response.status_code == 200:
                result = response.json()
                if "access_token" in result:
                    self.access_token = result["access_token"]
                    print(f"✅ 成功獲取訪問令牌: {self.access_token[:20]}...")
                    print(f"⏰ 令牌有效期: {result.get('expires_in', '未知')} 秒")
                    return True
                else:
                    print(f"❌ 獲取令牌失敗: {result}")
                    return False
            else:
                print(f"❌ 請求失敗: {response.status_code} - {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def test_speech_recognition(self) -> bool:
        """測試語音識別功能"""
        print("🎤 測試語音識別功能...")
        
        # 創建測試音頻數據
        test_audio_data = self.create_test_audio()
        
        # JSON方式上傳
        data = {
            "format": "pcm",
            "rate": 16000,
            "channel": 1,
            "cuid": "app_cpa_test",
            "token": self.access_token,
            "len": len(test_audio_data),
            "speech": base64.b64encode(test_audio_data).decode('utf-8')
        }
        
        headers = {
            "Content-Type": "application/json"
        }
        
        try:
            response = requests.post(self.speech_recognition_url, 
                                   headers=headers, 
                                   json=data, 
                                   timeout=30)
            
            if response.status_code == 200:
                result = response.json()
                if result.get("err_no") == 0:
                    print("✅ 語音識別測試成功!")
                    print(f"🎯 識別結果: {result.get('result', [])}")
                    return True
                else:
                    print(f"❌ 語音識別失敗: {result.get('err_msg', '未知錯誤')}")
                    print(f"📊 錯誤代碼: {result.get('err_no')}")
                    return False
            else:
                print(f"❌ 請求失敗: {response.status_code} - {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def test_text_to_speech(self) -> bool:
        """測試語音合成功能"""
        print("🔊 測試語音合成功能...")
        
        text = "你好，這是APP_CPA應用的語音合成測試，恭喜您成功配置了百度AI服務！"
        
        # URL編碼文本
        encoded_text = urllib.parse.quote(text)
        
        params = {
            "tex": encoded_text,
            "lan": "zh",
            "cuid": "app_cpa_test",
            "ctp": "1",
            "tok": self.access_token,
            "aue": "3",  # MP3格式
            "spd": "5",  # 語速
            "pit": "5",  # 音調
            "vol": "5"   # 音量
        }
        
        try:
            response = requests.get(self.text_to_speech_url, 
                                  params=params, 
                                  timeout=30)
            
            if response.status_code == 200:
                content_type = response.headers.get('Content-Type', '')
                
                if content_type.startswith('audio'):
                    print("✅ 語音合成測試成功!")
                    print(f"🎵 音頻格式: {content_type}")
                    print(f"📏 音頻大小: {len(response.content)} 字節")
                    
                    # 保存測試音頻文件
                    with open("app_cpa_success_audio.mp3", "wb") as f:
                        f.write(response.content)
                    print("💾 測試音頻已保存為 app_cpa_success_audio.mp3")
                    return True
                else:
                    # 可能是錯誤響應
                    try:
                        error_result = response.json()
                        print(f"❌ 語音合成失敗: {error_result}")
                    except:
                        print(f"❌ 語音合成失敗: {response.text}")
                    return False
            else:
                print(f"❌ 請求失敗: {response.status_code} - {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def create_test_audio(self) -> bytes:
        """創建測試音頻數據 (簡單的PCM格式)"""
        import math
        
        sample_rate = 16000
        duration = 1  # 1秒
        frequency = 440  # A4音符
        
        samples = []
        for i in range(int(sample_rate * duration)):
            sample = int(32767 * math.sin(2 * math.pi * frequency * i / sample_rate))
            samples.append(sample)
        
        # 轉換為16位PCM格式
        audio_data = bytearray()
        for sample in samples:
            audio_data.extend(sample.to_bytes(2, byteorder='little', signed=True))
        
        return bytes(audio_data)
    
    def run_complete_test(self) -> bool:
        """運行完整測試"""
        print("🚀 APP_CPA應用 完整API測試")
        print("=" * 60)
        print(f"📱 AppID: {self.app_id}")
        print(f"🔑 API Key: {self.api_key}")
        print(f"🔐 Secret Key: {self.secret_key}")
        print("=" * 60)
        
        # 獲取訪問令牌
        if not self.get_access_token():
            print("❌ 無法獲取訪問令牌，測試終止")
            return False
        
        print("\n" + "=" * 60)
        
        # 運行各項測試
        tests = [
            ("語音識別", self.test_speech_recognition),
            ("語音合成", self.test_text_to_speech)
        ]
        
        results = []
        
        for test_name, test_func in tests:
            print(f"\n🧪 開始測試: {test_name}")
            print("-" * 40)
            success = test_func()
            results.append((test_name, success))
            print("-" * 40)
            time.sleep(2)  # 避免請求過於頻繁
        
        # 顯示測試結果摘要
        print("\n📊 測試結果摘要")
        print("=" * 60)
        passed = 0
        for test_name, success in results:
            status = "✅ 通過" if success else "❌ 失敗"
            print(f"{test_name}: {status}")
            if success:
                passed += 1
        
        print(f"\n🎯 總體結果: {passed}/{len(results)} 測試通過")
        
        if passed == len(results):
            print("🎉 APP_CPA應用API測試全部通過！")
            print("💡 您可以在Android應用中使用這些密鑰了")
            return True
        else:
            print("⚠️ 部分測試失敗，請檢查服務開通狀態")
            return False
    
    def generate_android_config(self):
        """生成Android應用配置"""
        print("\n📱 Android應用配置")
        print("=" * 60)
        print("請將以下配置更新到 app/src/main/res/values/strings.xml:")
        print()
        print(f'<string name="baidu_app_id">{self.app_id}</string>')
        print(f'<string name="baidu_api_key">{self.api_key}</string>')
        print(f'<string name="baidu_secret_key">{self.secret_key}</string>')
        print()
        print("💡 配置完成後，請重新構建Android應用")

def main():
    """主函數"""
    tester = CompleteAppCPAAPITester()
    
    print("🔍 開始測試APP_CPA應用的完整百度AI API...")
    success = tester.run_complete_test()
    
    if success:
        print("\n🎉 恭喜！APP_CPA應用API測試全部通過！")
        print("💡 現在可以更新Android應用的配置了")
        
        # 生成Android配置
        tester.generate_android_config()
        
        print("\n📱 下一步:")
        print("1. 更新Android應用的strings.xml")
        print("2. 重新構建應用: .\\gradlew assembleDebug")
        print("3. 測試語音功能")
    else:
        print("\n❌ 測試失敗，請檢查服務開通狀態")
        print("💡 請確保APP_CPA應用已開通:")
        print("   - 短語音識別標準版")
        print("   - 短文本在線合成")

if __name__ == "__main__":
    main()
