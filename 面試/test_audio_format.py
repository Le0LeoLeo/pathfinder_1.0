#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
测试音频格式配置和百度语音识别API参数
"""

import requests
import json
import base64
import os

def test_baidu_asr_format():
    """测试百度语音识别API的音频格式参数"""
    
    # 百度语音识别API配置
    API_KEY = "your_api_key_here"
    SECRET_KEY = "your_secret_key_here"
    TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
    ASR_URL = "https://vop.baidu.com/server_api"
    
    print("=== 百度语音识别API格式测试 ===")
    
    # 1. 获取访问令牌
    print("1. 获取访问令牌...")
    token_params = {
        "grant_type": "client_credentials",
        "client_id": API_KEY,
        "client_secret": SECRET_KEY
    }
    
    try:
        token_response = requests.post(TOKEN_URL, data=token_params)
        if token_response.status_code == 200:
            token_data = token_response.json()
            access_token = token_data.get("access_token")
            print(f"✓ 访问令牌获取成功: {access_token[:20]}...")
        else:
            print(f"✗ 访问令牌获取失败: {token_response.status_code}")
            return
    except Exception as e:
        print(f"✗ 访问令牌获取异常: {e}")
        return
    
    # 2. 测试不同的音频格式参数
    print("\n2. 测试音频格式参数...")
    
    # 创建一个小的测试音频数据（模拟AMR格式）
    test_audio_data = b'\x23\x21\x41\x4d\x52\x0a' + b'\x00' * 1000  # AMR文件头 + 一些数据
    audio_base64 = base64.b64encode(test_audio_data).decode('utf-8')
    
    # 测试参数配置
    test_configs = [
        {
            "name": "AMR格式配置",
            "params": {
                "format": "amr",
                "rate": 16000,
                "channel": 1,
                "cuid": "fVJnFSjlGAl2BfZ2mcxcEaVhCi6iBbtc",
                "token": access_token,
                "speech": audio_base64,
                "len": len(test_audio_data),
                "dev_pid": 1537,
                "speech_url": ""
            }
        },
        {
            "name": "PCM格式配置",
            "params": {
                "format": "pcm",
                "rate": 16000,
                "channel": 1,
                "cuid": "fVJnFSjlGAl2BfZ2mcxcEaVhCi6iBbtc",
                "token": access_token,
                "speech": audio_base64,
                "len": len(test_audio_data),
                "dev_pid": 1537,
                "speech_url": ""
            }
        }
    ]
    
    for config in test_configs:
        print(f"\n测试 {config['name']}:")
        print(f"参数: {json.dumps(config['params'], indent=2, ensure_ascii=False)}")
        
        try:
            headers = {
                "Content-Type": "application/json",
                "Accept": "application/json"
            }
            
            response = requests.post(
                ASR_URL,
                headers=headers,
                data=json.dumps(config['params']),
                timeout=30
            )
            
            print(f"响应状态码: {response.status_code}")
            
            if response.status_code == 200:
                result = response.json()
                print(f"响应内容: {json.dumps(result, indent=2, ensure_ascii=False)}")
                
                if "err_no" in result:
                    err_no = result["err_no"]
                    err_msg = result.get("err_msg", "未知错误")
                    
                    if err_no == 0:
                        print("✓ 格式参数正确")
                    else:
                        print(f"✗ 错误码: {err_no}, 错误信息: {err_msg}")
                        
                        # 提供错误码解释
                        error_explanations = {
                            3301: "音频质量错误 - 音频质量不符合要求",
                            3312: "音频格式参数错误 - 格式参数不在支持范围内",
                            3300: "音频数据错误 - 音频数据有问题",
                            3302: "音频识别失败 - 无法识别音频内容"
                        }
                        
                        if err_no in error_explanations:
                            print(f"错误解释: {error_explanations[err_no]}")
                else:
                    print("✓ 请求成功，无错误码")
            else:
                print(f"✗ HTTP请求失败: {response.text}")
                
        except Exception as e:
            print(f"✗ 请求异常: {e}")
    
    print("\n=== 测试完成 ===")
    print("\n建议:")
    print("1. 确保使用支持的音频格式: pcm, wav, amr")
    print("2. 采样率设置为16kHz")
    print("3. 使用单声道录音")
    print("4. 确保音频质量良好，在安静环境中录音")
    print("5. 音频长度至少1-2秒")

if __name__ == "__main__":
    test_baidu_asr_format()
