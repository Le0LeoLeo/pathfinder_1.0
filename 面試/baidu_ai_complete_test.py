#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
百度AI開放平台 完整API測試工具
支持語音識別、語音合成、文本生成三大服務
"""

import requests
import json
import time
import base64
import os
import urllib.parse
from typing import Optional, Dict, Any

class BaiduAICompleteTester:
    def __init__(self):
        # 請在這裡填入您的百度AI開放平台密鑰
        self.app_id = "您的百度APP ID"  # 8位數字
        self.api_key = "您的百度API Key"  # 24位字符串
        self.secret_key = "您的百度Secret Key"  # 32位字符串
        
        # API端點
        self.token_url = "https://aip.baidubce.com/oauth/2.0/token"
        self.speech_recognition_url = "http://vop.baidu.com/server_api"
        self.text_to_speech_url = "http://tsn.baidu.com/text2audio"
        self.chat_completion_url = "https://qianfan.baidubce.com/v2/chat/completions"
        
        self.access_token = ""
        
    def check_configuration(self) -> bool:
        """檢查配置是否完整"""
        print("🔍 檢查API配置...")
        
        if (self.app_id == "您的百度APP ID" or 
            self.api_key == "您的百度API Key" or 
            self.secret_key == "您的百度Secret Key"):
            print("❌ 請先配置您的百度AI開放平台密鑰")
            print("💡 請編輯此文件，填入您的真實密鑰")
            return False
        
        print("✅ API配置已填寫")
        print(f"📱 APP ID: {self.app_id}")
        print(f"🔑 API Key: {self.api_key[:10]}...")
        print(f"🔐 Secret Key: {self.secret_key[:10]}...")
        return True
    
    def get_access_token(self) -> bool:
        """獲取訪問令牌"""
        print("🔑 獲取訪問令牌...")
        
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
        
        # 創建一個簡單的測試音頻文件 (PCM格式)
        test_audio_data = self.create_test_audio()
        
        # JSON方式上傳
        data = {
            "format": "pcm",
            "rate": 16000,
            "channel": 1,
            "cuid": "test_user",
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
        
        text = "你好，這是百度語音合成測試"
        
        # URL編碼文本
        encoded_text = urllib.parse.quote(text)
        
        params = {
            "tex": encoded_text,
            "lan": "zh",
            "cuid": "test_user",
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
                    with open("test_audio.mp3", "wb") as f:
                        f.write(response.content)
                    print("💾 測試音頻已保存為 test_audio.mp3")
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
    
    def test_chat_completion(self) -> bool:
        """測試文本生成功能 (文心一言)"""
        print("🤖 測試文本生成功能...")
        
        headers = {
            "Authorization": f"Bearer {self.api_key}",
            "Content-Type": "application/json"
        }
        
        data = {
            "model": "ernie-bot-turbo",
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
            response = requests.post(self.chat_completion_url, 
                                   headers=headers, 
                                   json=data, 
                                   timeout=30)
            
            if response.status_code == 200:
                result = response.json()
                
                if "choices" in result and len(result["choices"]) > 0:
                    content = result["choices"][0]["message"]["content"]
                    print("✅ 文本生成測試成功!")
                    print(f"🤖 AI回復: {content}")
                    return True
                elif "error_code" in result:
                    print(f"❌ 文本生成失敗: {result['error_msg']}")
                    return False
                else:
                    print(f"❌ 響應格式異常: {result}")
                    return False
            else:
                print(f"❌ 請求失敗: {response.status_code} - {response.text}")
                return False
                
        except Exception as e:
            print(f"❌ 發生錯誤: {e}")
            return False
    
    def create_test_audio(self) -> bytes:
        """創建測試音頻數據 (簡單的PCM格式)"""
        # 這是一個簡化的測試音頻生成
        # 實際應用中應該使用真實的錄音數據
        
        # 生成一個簡單的正弦波音頻 (1秒, 16kHz, 16bit)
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
        print("🚀 百度AI開放平台 完整API測試工具")
        print("=" * 60)
        
        # 檢查配置
        if not self.check_configuration():
            return False
        
        print("\n" + "=" * 60)
        
        # 獲取訪問令牌
        if not self.get_access_token():
            print("❌ 無法獲取訪問令牌，測試終止")
            return False
        
        print("\n" + "=" * 60)
        
        # 運行各項測試
        tests = [
            ("語音識別", self.test_speech_recognition),
            ("語音合成", self.test_text_to_speech),
            ("文本生成", self.test_chat_completion)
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
            print("🎉 所有測試通過！API配置完全正確！")
            print("💡 您可以在Android應用中使用這些API了")
            return True
        else:
            print("⚠️ 部分測試失敗，請檢查API配置和服務開通狀態")
            return False

def main():
    """主函數"""
    tester = BaiduAICompleteTester()
    
    print("🔍 開始百度AI API完整測試...")
    success = tester.run_complete_test()
    
    if success:
        print("\n🎉 恭喜！所有百度AI服務測試通過！")
        print("💡 您的API配置完全正確，可以開始開發Android應用了")
    else:
        print("\n❌ 測試失敗，請檢查配置")
        print("💡 請確保：")
        print("   1. 已獲取正確的百度AI開放平台密鑰")
        print("   2. 已開通所需服務")
        print("   3. 網絡連接正常")

if __name__ == "__main__":
    main()
