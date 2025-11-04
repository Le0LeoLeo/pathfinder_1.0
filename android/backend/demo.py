#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統 - 演示腳本
展示系統的主要功能和對話流程
"""

import json
import time
from datetime import datetime
from macau_education_qa_system import (
    MacauEducationQASystem,
    MacauEducationDataProcessor,
    PromptSystem,
    InteractionType
)

def print_header():
    """打印演示標題"""
    print("\n" + "="*80)
    print("🎓 澳門升學AI諮詢系統 - 功能演示")
    print("="*80)
    print(f"📅 演示時間：{datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("🎯 展示系統的智能對話和個性化推薦功能")
    print("="*80)

def demo_data_processing():
    """演示數據處理功能"""
    print("\n📊 【數據處理演示】")
    print("-" * 50)
    
    try:
        processor = MacauEducationDataProcessor("澳門升學數據庫.json")
        
        # 展示本地大學資訊
        universities = processor.get_local_universities()
        print(f"✅ 成功載入 {len(universities)} 所澳門本地院校：")
        for name, info in list(universities.items())[:2]:
            print(f"   • {name}: {info.get('特色', 'N/A')}")
        
        # 展示統計數據
        stats = processor.get_admission_statistics()
        print(f"\n📈 關鍵統計數據：")
        if "2025年全國聯招澳門區" in stats:
            联招_data = stats["2025年全國聯招澳門區"]
            print(f"   • 2025年全國聯招錄取率：{联招_data.get('錄取率', 'N/A')}")
        
        if "2025年保送生" in stats:
            保送_data = stats["2025年保送生"]
            print(f"   • 2025年保送生錄取人數：{保送_data.get('總錄取人數', 'N/A')}人")
        
        # 展示專業分布
        majors = processor.get_major_distribution()
        print(f"\n🎯 熱門專業分析：")
        if "2025年全國聯招" in majors:
            for major, data in list(majors["2025年全國聯招"].items())[:2]:
                print(f"   • {major}: 錄取{data.get('錄取人數', 'N/A')}人")
        
    except Exception as e:
        print(f"❌ 數據處理演示失敗：{e}")

def demo_prompt_system():
    """演示提示詞系統"""
    print("\n💬 【智能提示詞演示】")
    print("-" * 50)
    
    try:
        from macau_education_qa_system import PromptSystem, ConversationContext, UserProfile
        
        prompt_system = PromptSystem()
        
        # 展示不同類型的提示詞
        interaction_types = [
            (InteractionType.EXPLORATION, "探索性問題"),
            (InteractionType.PERSONALIZED, "個性化建議"),
            (InteractionType.CLARIFICATION, "澄清需求"),
            (InteractionType.REFLECTION, "深入思考"),
            (InteractionType.DECISION_SUPPORT, "決策支持")
        ]
        
        context = ConversationContext(
            user_profile=UserProfile(
                tme_subjects=["經濟", "英文"],
                interests=["旅遊業"]
            )
        )
        
        for interaction_type, type_name in interaction_types:
            prompt = prompt_system.get_prompt(interaction_type, context)
            print(f"📝 {type_name}：")
            print(f"   「{prompt[:60]}...」")
            
    except Exception as e:
        print(f"❌ 提示詞系統演示失敗：{e}")

def demo_conversation_flow():
    """演示對話流程"""
    print("\n🤖 【智能對話演示】")
    print("-" * 50)
    
    # 模擬對話場景
    conversation_scenarios = [
        {
            "user_type": "高三學生",
            "background": "TME選了經濟和英文，對旅遊業有興趣",
            "messages": [
                "我是高三學生，TME選了經濟和英文",
                "我對旅遊業很有興趣，想留在澳門讀大學",
                "UM和IFTM哪個比較適合我？"
            ]
        },
        {
            "user_type": "家長",
            "background": "關心孩子的升學選擇和就業前景",
            "messages": [
                "我孩子數學很好，想了解澳門的科技專業",
                "MUST的電腦科學怎麼樣？",
                "畢業後在澳門好找工作嗎？"
            ]
        }
    ]
    
    for i, scenario in enumerate(conversation_scenarios, 1):
        print(f"\n🎭 場景 {i}：{scenario['user_type']}")
        print(f"背景：{scenario['background']}")
        print("-" * 30)
        
        for j, message in enumerate(scenario['messages'], 1):
            print(f"\n👤 用戶 {j}: {message}")
            
            # 模擬AI回應（基於規則的演示回應）
            ai_response = generate_demo_response(message, scenario['user_type'])
            print(f"🤖 AI: {ai_response}")
            
            # 模擬推薦
            if j == len(scenario['messages']):
                recommendations = generate_demo_recommendations(scenario['user_type'])
                if recommendations:
                    print(f"\n📋 個性化推薦：")
                    for rec in recommendations:
                        print(f"   • {rec}")

def generate_demo_response(message, user_type):
    """生成演示回應"""
    responses = {
        "我是高三學生，TME選了經濟和英文": 
            "太好了！經濟和英文是很好的組合！😊 這為你在澳門的升學提供了很多選擇。你對哪個領域更感興趣呢？",
        
        "我對旅遊業很有興趣，想留在澳門讀大學": 
            "澳門的旅遊業非常發達！IFTM的旅遊管理專業直接對接澳門的核心產業，升學率高達94.7%。UM也有相關的商科專業。",
        
        "UM和IFTM哪個比較適合我？": 
            "基於你的背景，兩所學校都很適合：\n• IFTM：專業對口，實務導向，直接進入旅遊業\n• UM：國際化程度高，學術深度強，升學機會多",
        
        "我孩子數學很好，想了解澳門的科技專業": 
            "數學好是很大的優勢！MUST的電腦科學和人工智能專業都很適合，配合澳門智慧城市發展，前景很好。",
        
        "MUST的電腦科學怎麼樣？": 
            "MUST的電腦科學專業很強！結合澳門科技創新發展，畢業生在金融科技、智慧旅遊等領域都有很好的機會。",
        
        "畢業後在澳門好找工作嗎？": 
            "澳門正在推動經濟適度多元化，科技人才需求增加。除了傳統的博彩旅遊業，金融科技、電子商務等新興領域也在發展。"
    }
    
    return responses.get(message, "這是一個很好的問題！讓我為你詳細分析...")

def generate_demo_recommendations(user_type):
    """生成演示推薦"""
    recommendations = {
        "高三學生": [
            "IFTM旅遊管理 - 直接對接澳門旅遊業，實務性強",
            "UM國際整合工商管理 - 結合你的經濟背景，國際化程度高",
            "考慮JAE志願策略 - 建議第一志願選IFTM，第二志願選UM相關專業"
        ],
        "家長": [
            "MUST電腦科學 - 數學基礎好，適合科技發展趨勢",
            "考慮雙重保障 - 本地升學 + 海外申請並行",
            "關注澳門科技政策 - 智慧城市建設帶來就業機會"
        ]
    }
    
    return recommendations.get(user_type, [])

def demo_recommendations():
    """演示推薦系統"""
    print("\n🎯 【個性化推薦演示】")
    print("-" * 50)
    
    # 模擬不同用戶檔案的推薦
    user_profiles = [
        {
            "name": "學生A",
            "tme_subjects": ["經濟", "英文"],
            "interests": ["金融業"],
            "study_preference": "澳門本地"
        },
        {
            "name": "學生B", 
            "tme_subjects": ["數學", "物理"],
            "interests": ["科技業"],
            "study_preference": "海外"
        },
        {
            "name": "學生C",
            "tme_subjects": ["中文", "旅遊"],
            "interests": ["旅遊業", "文化創意"],
            "study_preference": "澳門本地"
        }
    ]
    
    for profile in user_profiles:
        print(f"\n👤 {profile['name']} 的推薦：")
        print(f"   TME科目：{', '.join(profile['tme_subjects'])}")
        print(f"   興趣領域：{', '.join(profile['interests'])}")
        print(f"   升學偏好：{profile['study_preference']}")
        
        # 基於檔案生成推薦
        recommendations = generate_profile_recommendations(profile)
        print(f"   📋 推薦方案：")
        for i, rec in enumerate(recommendations, 1):
            print(f"      {i}. {rec}")

def generate_profile_recommendations(profile):
    """基於用戶檔案生成推薦"""
    recommendations = []
    
    # 基於TME科目
    if "經濟" in profile["tme_subjects"]:
        recommendations.append("UM金融學 - 經濟基礎好，適合澳門金融業")
    
    if "數學" in profile["tme_subjects"]:
        recommendations.append("MUST電腦科學 - 數學優勢明顯，科技前景好")
    
    if "旅遊" in profile["tme_subjects"]:
        recommendations.append("IFTM旅遊管理 - 專業對口，直接就業")
    
    # 基於興趣
    if "金融業" in profile["interests"]:
        recommendations.append("考慮內地保送 - 人大經濟學錄取機會較高")
    
    if "科技業" in profile["interests"]:
        recommendations.append("海外申請 - 澳洲/英國的IT專業世界領先")
    
    if "旅遊業" in profile["interests"]:
        recommendations.append("IFTM + UM雙重申請 - 增加錄取機會")
    
    return recommendations[:3]  # 返回前3個推薦

def demo_system_features():
    """演示系統特色功能"""
    print("\n⭐ 【系統特色功能】")
    print("-" * 50)
    
    features = [
        ("🎯 澳門本地化", "專門針對澳門學生，結合本地產業特色"),
        ("📊 數據驅動", "基於2025年最新升學數據，提供準確資訊"),
        ("🤖 AI智能", "使用DEEPSEEK大語言模型，智能對話"),
        ("💡 個性化", "根據TME/JAE成績和興趣提供客製化建議"),
        ("🌐 全平台", "支持桌面和移動設備，隨時隨地諮詢"),
        ("🔄 上下文", "記住對話歷史，提供連貫的諮詢體驗"),
        ("📱 現代化", "美觀的界面設計，良好的用戶體驗"),
        ("🛡️ 安全性", "本地數據存儲，保護用戶隱私")
    ]
    
    for feature, description in features:
        print(f"{feature} {description}")

def interactive_demo():
    """互動演示"""
    print("\n🎮 【互動演示】")
    print("-" * 50)
    print("你可以輸入問題來體驗系統回應（輸入 'quit' 退出）：")
    
    demo_responses = {
        "我想了解澳門的大學": "澳門有四所主要高等院校：UM（澳門大學）、MUST（澳門科技大學）、IFTM（旅遊學院）、MIM（管理學院）。每所都有不同特色！",
        "jae考試難嗎": "JAE考試競爭確實激烈，特別是熱門專業。建議做好充分準備，同時考慮多個志願選擇。",
        "旅遊管理好嗎": "在澳門學旅遊管理很有優勢！澳門是國際旅遊城市，IFTM的旅遊管理專業直接對接產業需求。",
        "我數學不好": "數學不好也有很多選擇！可以考慮文科專業，如UM的傳播學、葡語研究，或IFTM的旅遊管理。"
    }
    
    while True:
        try:
            user_input = input("\n👤 你的問題: ").strip()
            if user_input.lower() in ['quit', 'exit', '退出']:
                print("👋 演示結束，謝謝參與！")
                break
            
            if not user_input:
                continue
            
            # 簡單的關鍵詞匹配
            response = None
            for key, value in demo_responses.items():
                if any(keyword in user_input.lower() for keyword in key.split()):
                    response = value
                    break
            
            if not response:
                response = "這是一個很好的問題！在實際系統中，AI會根據澳門升學數據庫為你提供詳細的個性化建議。"
            
            print(f"🤖 AI: {response}")
            
        except KeyboardInterrupt:
            print("\n👋 演示結束！")
            break

def main():
    """主演示函數"""
    print_header()
    
    # 演示選單
    demos = [
        ("1", "數據處理功能", demo_data_processing),
        ("2", "智能提示詞系統", demo_prompt_system),
        ("3", "對話流程展示", demo_conversation_flow),
        ("4", "個性化推薦", demo_recommendations),
        ("5", "系統特色功能", demo_system_features),
        ("6", "互動演示", interactive_demo),
        ("7", "完整演示", lambda: [demo() for _, _, demo in demos[:-2]])
    ]
    
    print("\n🎯 請選擇演示內容：")
    for code, name, _ in demos:
        print(f"   {code}. {name}")
    
    try:
        choice = input("\n請輸入選擇 (1-7): ").strip()
        
        demo_func = None
        for code, name, func in demos:
            if choice == code:
                demo_func = func
                break
        
        if demo_func:
            if choice == "7":
                print("\n🚀 開始完整演示...")
                for code, name, func in demos[:-2]:
                    print(f"\n{'='*20} {name} {'='*20}")
                    func()
                    time.sleep(1)
            else:
                demo_func()
        else:
            print("❌ 無效選擇")
            
    except KeyboardInterrupt:
        print("\n👋 演示已中斷")
    except Exception as e:
        print(f"❌ 演示過程中發生錯誤：{e}")
    
    print("\n" + "="*80)
    print("🎓 澳門升學AI諮詢系統演示完成")
    print("💡 想要體驗完整功能，請運行 python start_system.py")
    print("="*80)

if __name__ == "__main__":
    main()
