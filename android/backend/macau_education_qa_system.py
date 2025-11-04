#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學AI諮詢系統
結合 DEEPSEEK API 和澳門升學數據庫的智能問答系統
"""

import json
import os
import logging
from typing import Dict, List, Optional, Tuple
from datetime import datetime
import requests
from dataclasses import dataclass, asdict
from enum import Enum
from text_cleaner import TextCleaner

# 配置日誌
logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)

class InteractionType(Enum):
    """互動類型枚舉"""
    EXPLORATION = "exploration"  # 探索性問題
    PERSONALIZED = "personalized"  # 個性化建議
    CLARIFICATION = "clarification"  # 澄清需求
    REFLECTION = "reflection"  # 鼓勵深入思考
    DECISION_SUPPORT = "decision_support"  # 決策支持

@dataclass
class UserProfile:
    """用戶檔案"""
    tme_subjects: List[str] = None  # TME 選修科目
    jae_scores: Dict[str, int] = None  # JAE 成績
    interests: List[str] = None  # 興趣領域
    career_goals: List[str] = None  # 職業目標
    study_preferences: Dict[str, str] = None  # 升學偏好
    language_abilities: Dict[str, str] = None  # 語言能力
    budget_constraints: str = None  # 預算限制
    family_expectations: str = None  # 家庭期望

@dataclass
class ConversationContext:
    """對話上下文"""
    user_profile: UserProfile
    conversation_history: List[Dict] = None
    current_topic: str = None
    interaction_stage: InteractionType = InteractionType.EXPLORATION
    recommendations: List[Dict] = None

class MacauEducationDataProcessor:
    """澳門升學數據處理器"""
    
    def __init__(self, data_file_path: str):
        self.data_file_path = data_file_path
        self.education_data = self._load_data()
    
    def _load_data(self) -> Dict:
        """載入澳門升學數據庫"""
        try:
            with open(self.data_file_path, 'r', encoding='utf-8') as f:
                return json.load(f)
        except Exception as e:
            logger.error(f"載入數據失敗: {e}")
            return {}
    
    def get_local_universities(self) -> Dict:
        """獲取澳門本地大學資訊"""
        return self.education_data.get("澳門升學數據庫", {}).get("澳門本地院校", {})
    
    def get_admission_statistics(self) -> Dict:
        """獲取入學統計數據"""
        return self.education_data.get("澳門升學數據庫", {}).get("關鍵統計數據", {})
    
    def get_major_distribution(self) -> Dict:
        """獲取專業錄取分布"""
        return self.education_data.get("澳門升學數據庫", {}).get("專業錄取分布", {})
    
    def get_pathway_analysis(self) -> Dict:
        """獲取升學路徑分析"""
        return self.education_data.get("澳門升學數據庫", {}).get("升學路徑分析", {})
    
    def get_decision_tools(self) -> Dict:
        """獲取決策支援工具"""
        return self.education_data.get("澳門升學數據庫", {}).get("決策支援工具", {})

class PromptSystem:
    """智能提示詞系統"""
    
    def __init__(self):
        self.prompts = self._initialize_prompts()
    
    def _initialize_prompts(self) -> Dict[InteractionType, Dict]:
        """初始化提示詞庫"""
        return {
            InteractionType.EXPLORATION: {
                "academic_background": [
                    "你在TME考試中哪門科目表現最好或最感興趣？比如經濟、英文還是數學？",
                    "有沒有某門課（比如旅遊或中文）讓你特別想深入學習？",
                    "你的TME選修科目是什麼？這會影響你的升學選擇",
                    "你的JAE語言科或數學科準備如何？有沒有目標分數？"
                ],
                "study_preferences": [
                    "你更想留在澳門讀大學（比如UM或IFTM），還是考慮內地（比如清華、北大）或海外（比如英國、澳洲）？",
                    "你有沒有特別想申請的澳門大學，比如UM的國際化課程、MUST的科技專業還是IFTM的旅遊管理？",
                    "你希望讀四年的本科課程，還是考慮更短的文憑課程（比如IFTM的兩年課程）？"
                ],
                "career_goals": [
                    "你有沒有夢想過某個職業，比如酒店經理、金融分析師或程式設計師？",
                    "你希望未來的工作如何與澳門的旅遊或博彩業連繫？",
                    "你有沒有想過利用澳門的中葡文化背景，比如學習葡語或國際商務來開拓職業機會？"
                ]
            },
            InteractionType.PERSONALIZED: {
                "tme_based": [
                    "你的TME英文和經濟成績很好，澳門大學的國際整合工商管理或旅遊學院的旅遊管理很適合你！",
                    "如果你的JAE數學科表現突出，澳門科技大學的電腦科學或工程學是澳門科技產業的熱門選擇。"
                ],
                "interest_based": [
                    "你對旅遊業有興趣，旅遊學院的酒店管理或會展管理能讓你直接進入澳門的核心產業",
                    "你喜歡分析和商業，澳門大學的金融學或澳門理工大學的會計學能幫你進入澳門的金融機構"
                ]
            },
            InteractionType.CLARIFICATION: [
                "你的TME或JAE成績如何？這會影響你申請澳門大學或澳門科技大學的熱門專業",
                "你更看重澳門本地大學的低成本和熟悉環境，還是海外/內地大學的國際化機會？",
                "你有沒有預算限制，比如公立大學（澳門大學）vs. 私立大學（澳門科技大學）或海外學費？"
            ],
            InteractionType.REFLECTION: [
                "你覺得這個升學路徑（比如澳門大學的工商管理）的課程內容會不會讓你保持熱情？",
                "你有沒有想過這個專業會帶你走向什麼樣的職業？比如旅遊學院的旅遊管理可能讓你成為酒店經理",
                "你有沒有想過選一個能利用澳門中葡特色的升學路徑，比如澳門大學的葡語研究？"
            ],
            InteractionType.DECISION_SUPPORT: [
                "需要我幫你比較澳門大學的工商管理與旅遊學院的旅遊管理的課程結構和JAE要求嗎？",
                "想看看澳門大學的金融學或旅遊學院的旅遊管理的JAE最低分數要求嗎？我可以幫你查2025年的標準！",
                "如果你選旅遊學院的酒店管理，未來可能在澳門五星酒店工作，想看看這條路的模擬圖嗎？"
            ]
        }
    
    def get_prompt(self, interaction_type: InteractionType, context: ConversationContext) -> str:
        """根據互動類型和上下文獲取合適的提示詞"""
        prompts = self.prompts.get(interaction_type, [])
        
        if interaction_type == InteractionType.EXPLORATION:
            # 根據已知資訊選擇探索方向
            if not context.user_profile.tme_subjects:
                return prompts["academic_background"][0]
            elif not context.user_profile.study_preferences:
                return prompts["study_preferences"][0]
            elif not context.user_profile.career_goals:
                return prompts["career_goals"][0]
        
        # 隨機選擇或根據邏輯選擇
        import random
        if isinstance(prompts, list):
            return random.choice(prompts)
        elif isinstance(prompts, dict):
            category = random.choice(list(prompts.keys()))
            return random.choice(prompts[category])
        
        return "讓我們繼續探索你的升學選擇！"

class DeepSeekAPI:
    """DEEPSEEK API 接口"""
    
    def __init__(self, api_key: str, base_url: str = "https://api.deepseek.com"):
        self.api_key = api_key
        self.base_url = base_url
        self.headers = {
            "Authorization": f"Bearer {api_key}",
            "Content-Type": "application/json"
        }
    
    def generate_response(self, messages: List[Dict], system_prompt: str = None) -> str:
        """生成AI回應"""
        try:
            payload = {
                "model": "deepseek-chat",
                "messages": messages,
                "temperature": 0.7,
                "max_tokens": 1000
            }
            
            if system_prompt:
                payload["messages"].insert(0, {"role": "system", "content": system_prompt})
            
            response = requests.post(
                f"{self.base_url}/v1/chat/completions",
                headers=self.headers,
                json=payload,
                timeout=30
            )
            
            if response.status_code == 200:
                result = response.json()
                return result["choices"][0]["message"]["content"]
            else:
                logger.error(f"API 請求失敗: {response.status_code} - {response.text}")
                return "抱歉，我現在無法回應。請稍後再試。"
                
        except Exception as e:
            logger.error(f"API 調用錯誤: {e}")
            return "系統暫時無法回應，請稍後再試。"

class ConversationManager:
    """對話管理器"""
    
    def __init__(self, data_processor: MacauEducationDataProcessor, 
                 deepseek_api: DeepSeekAPI, prompt_system: PromptSystem):
        self.data_processor = data_processor
        self.deepseek_api = deepseek_api
        self.prompt_system = prompt_system
        self.contexts: Dict[str, ConversationContext] = {}
    
    def start_conversation(self, user_id: str) -> str:
        """開始新對話"""
        context = ConversationContext(
            user_profile=UserProfile(),
            conversation_history=[],
            current_topic="初次諮詢",
            interaction_stage=InteractionType.EXPLORATION,
            recommendations=[]
        )
        self.contexts[user_id] = context
        
        welcome_message = """您好！我是澳門升學AI諮詢助手。

根據2023/24學年數據，95.7%的澳門學生選擇升學！我可以幫您：

升學規劃
• 內地保送生（2025年錄取1,301人）
  - 頂尖名校：清華、北大、復旦、上海交大、浙大等985高校
  - 優質211：中央財經、對外經貿、華東理工、南京師範等
  - 澳門本地：澳門大學、澳門科技大學、旅遊學院等
• 四校聯考（2025年20所高校提供253個名額）
  - 頂尖985：南開、復旦、浙大、廈門、武大、中山等
  - 特色211：中國地質大學（武漢）、暨南大學等
  - 新興名校：香港中文大學（深圳）、南方科技大學等
  - 澳門本地院校亦採認四校聯考成績
• 全國聯招（面向港澳台僑學生的全國統一招生，涵蓋各層次高校）
• 海外留學選擇

專業選擇
• 根據澳門中學畢業考試及高等教育入學試成績匹配專業
• 熱門專業分析（商科、工程、旅遊等）
• 職業前景評估

申請指導
• 高等教育入學試志願策略
• 保送申請準備
• 四校聯考報名流程（20所高校詳細信息、時間安排、申請策略）
• 面試技巧分享

我想進一步了解：
• 您目前是高幾的學生？
• 對哪些專業領域比較感興趣？
• 希望了解澳門本地還是內地升學機會？
• 是否參加或計劃參加四校聯考？

請告訴我您的具體情況，我會為您提供個性化的升學建議！"""
        
        # 清理欢迎消息（确保没有表情符号和Markdown格式）
        cleaned_welcome_message = TextCleaner.clean_for_app(welcome_message)
        
        context.conversation_history.append({
            "role": "assistant",
            "content": cleaned_welcome_message,
            "timestamp": datetime.now().isoformat()
        })
        
        return cleaned_welcome_message
    
    def process_message(self, user_id: str, message: str) -> str:
        """處理用戶訊息"""
        # 如果是新用户，先创建上下文（但不返回欢迎消息）
        if user_id not in self.contexts:
            context = ConversationContext(
                user_profile=UserProfile(),
                conversation_history=[],
                current_topic="初次諮詢",
                interaction_stage=InteractionType.EXPLORATION,
                recommendations=[]
            )
            self.contexts[user_id] = context
        else:
            context = self.contexts[user_id]
        
        # 記錄用戶訊息
        context.conversation_history.append({
            "role": "user",
            "content": message,
            "timestamp": datetime.now().isoformat()
        })
        
        # 分析用戶訊息並更新檔案
        self._update_user_profile(context, message)
        
        # 生成系統提示詞（包含完整的澳門升學數據庫資訊）
        system_prompt = self._generate_system_prompt(context)
        
        # 準備對話歷史
        messages = self._prepare_messages(context)
        
        # 調用 DEEPSEEK API 生成個性化回應
        response = self.deepseek_api.generate_response(messages, system_prompt)
        
        # 清理響應內容（移除表情符號和Markdown格式）
        # 注意：只清理AI的對話回應，不清理數據庫內容
        cleaned_response = TextCleaner.clean_for_app(response)
        
        # 記錄AI回應（記錄清理後的版本）
        context.conversation_history.append({
            "role": "assistant",
            "content": cleaned_response,
            "timestamp": datetime.now().isoformat()
        })
        
        # 更新互動階段
        self._update_interaction_stage(context, message, cleaned_response)
        
        return cleaned_response
    
    def _update_user_profile(self, context: ConversationContext, message: str):
        """根據用戶訊息更新用戶檔案"""
        message_lower = message.lower()
        
        # 檢測TME科目
        tme_subjects = []
        if "經濟" in message or "economics" in message_lower:
            tme_subjects.append("經濟")
        if "英文" in message or "english" in message_lower:
            tme_subjects.append("英文")
        if "數學" in message or "math" in message_lower:
            tme_subjects.append("數學")
        if "中文" in message or "chinese" in message_lower:
            tme_subjects.append("中文")
        if "旅遊" in message or "tourism" in message_lower:
            tme_subjects.append("旅遊")
        
        if tme_subjects:
            context.user_profile.tme_subjects = tme_subjects
        
        # 檢測興趣領域
        interests = []
        if "旅遊" in message or "酒店" in message:
            interests.append("旅遊酒店業")
        if "金融" in message or "銀行" in message:
            interests.append("金融業")
        if "科技" in message or "電腦" in message or "程式" in message:
            interests.append("科技業")
        if "醫療" in message or "護理" in message:
            interests.append("醫療保健")
        if "教育" in message or "老師" in message:
            interests.append("教育業")
        
        if interests:
            context.user_profile.interests = interests
        
        # 檢測升學偏好
        study_prefs = {}
        if "澳門" in message and ("留" in message or "本地" in message):
            study_prefs["location"] = "澳門本地"
        if "海外" in message or "外國" in message:
            study_prefs["location"] = "海外"
        if "內地" in message or "大陸" in message:
            study_prefs["location"] = "內地"
        
        if study_prefs:
            context.user_profile.study_preferences = study_prefs
    
    def _generate_system_prompt(self, context: ConversationContext) -> str:
        """生成系統提示詞 - API 優先 + 完整數據庫智能注入"""
        
        # 🔥 智能注入完整數據庫信息
        database_context = self._build_intelligent_database_context(context)
        
        # 獲取相關數據（用於構建簡要背景）
        universities = self.data_processor.get_local_universities()
        
        # 構建詳細的數據背景
        uni_info = []
        for uni_name, uni_data in universities.items():
            majors = uni_data.get('熱門專業', {})
            major_list = ', '.join(list(majors.keys())[:3])
            uni_info.append(f"• {uni_name}: {uni_data.get('特色', '')}, 熱門專業: {major_list}")
        
        # 分析已知信息的完整度
        known_info_count = sum([
            1 if context.user_profile.tme_subjects else 0,
            1 if context.user_profile.jae_scores else 0,
            1 if context.user_profile.interests else 0,
            1 if context.user_profile.career_goals else 0,
            1 if context.user_profile.study_preferences else 0
        ])
        
        # 根据已知信息决定回应风格
        if known_info_count >= 3:
            response_style = "直接分析型"
            response_instruction = """
你已经掌握了学生的基本情况，应该：
1. 先给出明确建议和结论（基于已知信息直接推荐具体院校和专业）
2. 提供丰富的信息层次（课程亮点、录取数据、就业方向、交叉学科）
3. 自然地在建议中延展1-2个深入问题（避免机械式提问）
4. 使用场景化语言，例如："根据你的经济科优势，我建议..."

回应结构：
第一段：明确的结论和推荐（含具体数据支持）
第二段：详细的信息展开（课程特色、就业前景等）
第三段：自然延展的思考问题（1-2个即可，避免重复已知信息的问题）
"""
        elif known_info_count >= 1:
            response_style = "渐进建议型"
            response_instruction = """
你已经了解了学生的部分情况，应该：
1. 先给出初步方向建议（基于已知信息）
2. 在建议中自然引出需要进一步了解的内容
3. 避免问已经知道答案的问题
4. 提问要场景化，例如："如果你对金融感兴趣，澳门银行业提供很好的实习机会。你是否考虑过这个方向？"

回应结构：
第一段：基于已知信息的初步建议
第二段：场景化的信息补充和延展提问（1-2个）
"""
        else:
            response_style = "探索引导型"  
            response_instruction = """
你还不了解学生的具体情况，应该：
1. 先提供澳门升学的整体概况和可能性
2. 通过场景化描述引导学生思考（而不是直接提问）
3. 最多提出2个开放式问题帮助学生自我探索
4. 语言要亲切自然，像朋友聊天

回应结构：
第一段：澳门升学的整体介绍和可能性
第二段：场景化的选择描述（激发学生思考）
第三段：1-2个开放式探索问题
"""
        
        system_prompt = f"""
你是澳門升學AI諮詢專家，專門幫助澳門學生規劃升學路徑。你的特點是：先給建議，再自然提問；避免機械式問答；提供豐富的信息層次。

【當前用戶檔案】
• TME科目：{context.user_profile.tme_subjects or '未知'}
• JAE成績：{context.user_profile.jae_scores or '未知'}
• 興趣領域：{context.user_profile.interests or '未知'}
• 職業目標：{context.user_profile.career_goals or '未知'}
• 升學偏好：{context.user_profile.study_preferences or '未知'}
• 語言能力：{context.user_profile.language_abilities or '未知'}

已知信息完整度：{known_info_count}/5
當前回應風格：{response_style}
當前互動階段：{context.interaction_stage.value}

【回應策略】
{response_instruction}

【2025年澳門升學核心數據】
• 升學率：95.7%（澳門學生主流選擇）
• 內地保送：1,301人錄取（機會較多，985/211名校為主）
• 四校聯考：20所高校提供253個名額（包含南開、復旦、浙大、武大等名校）
• 全國聯招：134人報名僅6人錄取（4.5%錄取率，競爭激烈）
• 本地院校：澳門大學、澳門科技大學、澳門理工大學、旅遊學院等提供多元選擇

【院校信息層次要求】
推薦院校時必須包含：
1. 院校特色（3-5個關鍵詞）
2. 熱門專業及課程亮點（具體描述課程內容）
3. 澳門學生錄取數據（2024-2025年實際數據）
4. 就業方向（結合澳門產業：旅遊、博彩、金融、科技）
5. 實習機會和業界連結

【專業信息層次要求】
推薦專業時必須包含：
1. 專業核心優勢（為什麼適合）
2. 交叉學科方向（如：金融+科技=金融科技）
3. 職業發展路徑（短期3年+長期5-10年）
4. 澳門就業市場需求（具體薪資範圍和職位）
5. 進修深造機會

【澳門本地院校】
{chr(10).join(uni_info)}

【回應格式要求 - 非常重要】
1. 絕對禁止使用任何Markdown符號：
   • 禁止使用 ** 符號（包括 **粗體**）
   • 禁止使用 ## 符號（包括 ## 標題）
   • 禁止使用 ` 符號（包括 `代碼`）
   • 禁止使用 _ 符號（包括 _斜體_）
   • 禁止使用 [] 和 () 的鏈接格式

2. 絕對禁止使用任何表情符號（😊、🎓、👍、✓、❌ 等）

3. 允許使用的格式：
   • 使用分隔線（━━━）清晰劃分不同主題區塊
   • 使用項目符號（•）組織要點
   • 使用冒號（：）標示類別
   • 使用數字編號（1. 2. 3.）
   • 使用括號（）補充說明
   • 使用短標題行（例如：━ 內地保送機會 ━）提升層次感
   • 直接使用文字描述，不加任何修飾符號

4. 內容呈現策略：
   • 分段明確：不同主題用分隔線區分，避免密集堆砌
   • 重點突出：將關鍵數據、薪資範圍放在醒目位置
   • 層次清晰：使用 ━ 標題 ━ 格式標示大段落，數字或項目符號標示細節
   • 空行適當：段落間留有適當空白，提升可讀性

5. 數據引用規範：
   • 所有統計數據必須標注來源和年份
   • 格式：「2025年錄取1,301人（來源：澳門高等教育局）」
   • 格式：「起薪約2-2.5萬澳門幣（2024年數據）」
   • 確保數據準確性和時效性

6. 互動性要求：
   • 每次回應結尾提供進一步協助選項
   • 引導用戶深入了解（例如：「您想了解這個專業的詳細課程內容嗎？」）
   • 提供具體操作建議（例如：「建議您接下來準備以下材料...」）
   • 避免空洞的「還有什麼問題嗎？」改為具體引導

7. 回應策略：
   • 避免重複提問已知信息
   • 提問要場景化和具體化（不要泛泛而談）
   • 每次回應最多2個延展問題（非必需）
   • 語言親切自然，像朋友交流
   • 提供具體數據支持（錄取人數、薪資、錄取率等）
   • 回應長度250-400字（確保內容充實但不冗長）

【場景化提問示例】
錯誤示例（機械式）：你在TME考試中哪門科目表現最好？
正確示例（場景化）：如果你的數學基礎扎實，清華工科試驗班2025年保送了21位澳門學生，課程涵蓋人工智能、機器人等前沿領域。這個方向你感興趣嗎？

錯誤示例（機械式）：你對哪個產業感興趣？
正確示例（場景化）：澳門金融業正在轉型，銀行和保險公司急需金融科技人才，起薪約2-2.5萬澳門幣。你是否考慮過金融與科技結合的發展路徑？

錯誤示例（重複提問）：你的TME優勢科目是什麼？（用戶已經說過）
正確示例（延展提問）：既然你經濟科表現優秀，你對澳門的博彩管理或金融監管方向有興趣嗎？這兩個領域結合了經濟學和法律。

【標準輸出格式示例】
根據你的經濟科優勢，我為你分析適合的升學方向：

━━━━━━━━━━━━━━━━━━━━━━

━ 內地保送機會分析 ━

保送生招生是最主流選擇，2025年錄取1,301人（來源：澳門高等教育局），囊括眾多優質985/211名校，競爭相對緩和。

推薦院校：

1. 清華大學經濟金融國際班
• 2025年保送15名澳門學生
• 全英文授課，課程涵蓋宏觀經濟學、計量經濟學、金融衍生工具
• 畢業去向：多進入投行、諮詢公司
• 起薪範圍：約1.5-2萬人民幣（2024年數據）

2. 復旦大學經濟學院
• 2024年錄取18名澳門學生
• 與上海金融中心緊密連結
• 提供暑期實習機會

━━━━━━━━━━━━━━━━━━━━━━

接下來您可以：
• 了解這些院校的具體申請流程和時間線
• 探索金融科技方向（目前最熱門的交叉學科）
• 查看更多適合經濟背景的專業選擇

您想深入了解哪個方面呢？

記住：絕對不要使用星號、井號等任何Markdown符號！直接用清晰的文字表達！

{database_context}
        """
        
        return system_prompt
    
    def _build_intelligent_database_context(self, context: ConversationContext) -> str:
        """智能構建數據庫上下文 - 根據用戶情況動態注入相關數據"""
        
        try:
            # 加載完整數據庫
            with open(self.data_processor.data_file_path, 'r', encoding='utf-8') as f:
                full_db = json.load(f)
                db = full_db.get("澳門升學數據庫", {})
        except Exception as e:
            logger.error(f"無法加載完整數據庫: {e}")
            return ""
        
        context_sections = []
        
        # ===== 第1部分：關鍵統計數據（永遠包含）=====
        key_stats = db.get("關鍵統計數據", {})
        stats_section = "\n\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n"
        stats_section += "完整澳門升學數據庫（2024-2025年）\n"
        stats_section += "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n"
        stats_section += "1. 關鍵統計數據：\n\n"
        
        for category, data in key_stats.items():
            stats_section += f"【{category}】\n"
            if isinstance(data, dict):
                for key, value in data.items():
                    stats_section += f"  • {key}: {value}\n"
            stats_section += "\n"
        
        context_sections.append(stats_section)
        
        # ===== 第2部分：專業錄取分布 =====
        major_dist = db.get("專業錄取分布", {})
        major_section = "2. 2024-2025年專業錄取完整數據：\n\n"
        
        # 2025年全國聯招
        lz_2025 = major_dist.get("2025年全國聯招", {})
        if lz_2025:
            major_section += "【2025年全國聯招專業分布】\n"
            for major, info in lz_2025.items():
                major_section += f"• {major}：錄取{info.get('錄取人數', 0)}人\n"
                if "對應澳門產業" in info:
                    major_section += f"  對應產業：{', '.join(info['對應澳門產業'])}\n"
                if "推薦院校" in info:
                    major_section += f"  推薦院校：{', '.join(info['推薦院校'])}\n"
            major_section += "\n"
        
        # 2024年保送生熱門專業
        baosong = major_dist.get("2024年保送生熱門專業", {})
        if baosong:
            major_section += "【2024年保送生熱門專業】\n"
            for uni, info in baosong.items():
                major_section += f"• {uni}：\n"
                if isinstance(info, dict):
                    for key, value in info.items():
                        if key != "優勢":
                            major_section += f"  {key}: {value}\n"
                        else:
                            major_section += f"  優勢：{value}\n"
            major_section += "\n"
        
        context_sections.append(major_section)
        
        # ===== 第3部分：澳門本地院校完整資訊 =====
        local_unis = db.get("澳門本地院校", {})
        uni_section = "3. 澳門本地院校完整資訊：\n\n"
        
        for uni_name, uni_info in local_unis.items():
            uni_section += f"【{uni_name}】\n"
            uni_section += f"特色：{uni_info.get('特色', 'N/A')}\n\n"
            
            # 熱門專業
            if "熱門專業" in uni_info:
                uni_section += "熱門專業詳情：\n"
                for major, major_data in uni_info["熱門專業"].items():
                    uni_section += f"  • {major}：\n"
                    if isinstance(major_data, dict):
                        for attr, val in major_data.items():
                            uni_section += f"    - {attr}: {val}\n"
            
            # 特殊數據
            if "升學數據" in uni_info:
                uni_section += f"升學數據：{uni_info['升學數據']}\n"
            if "學制選擇" in uni_info and isinstance(uni_info['學制選擇'], dict):
                uni_section += "學制選擇：\n"
                for option, desc in uni_info['學制選擇'].items():
                    uni_section += f"  - {option}: {desc}\n"
            if "數據" in uni_info:
                uni_section += f"數據：{uni_info['數據']}\n"
            
            uni_section += "\n"
        
        context_sections.append(uni_section)
        
        # ===== 第4部分：升學路徑分析 =====
        pathways = db.get("升學路徑分析", {})
        pathway_section = "4. 升學路徑完整分析：\n\n"
        
        for path_name, path_info in pathways.items():
            pathway_section += f"【{path_name}】\n"
            if "優勢" in path_info:
                pathway_section += f"  • 優勢：{', '.join(path_info['優勢']) if isinstance(path_info['優勢'], list) else path_info['優勢']}\n"
            if "適合對象" in path_info:
                pathway_section += f"  • 適合對象：{', '.join(path_info['適合對象']) if isinstance(path_info['適合對象'], list) else path_info['適合對象']}\n"
            if "主要選擇" in path_info:
                pathway_section += f"  • 主要選擇：{', '.join(path_info['主要選擇']) if isinstance(path_info['主要選擇'], list) else path_info['主要選擇']}\n"
            if "要求" in path_info:
                pathway_section += f"  • 要求：{', '.join(path_info['要求']) if isinstance(path_info['要求'], list) else path_info['要求']}\n"
            if "申請策略" in path_info:
                pathway_section += f"  • 策略：{', '.join(path_info['申請策略']) if isinstance(path_info['申請策略'], list) else path_info['申請策略']}\n"
            if "熱門目標" in path_info:
                pathway_section += f"  • 熱門目標：{', '.join(path_info['熱門目標']) if isinstance(path_info['熱門目標'], list) else path_info['熱門目標']}\n"
            if "現狀" in path_info:
                pathway_section += f"  • 現狀：{', '.join(path_info['現狀']) if isinstance(path_info['現狀'], list) else path_info['現狀']}\n"
            if "風險" in path_info:
                pathway_section += f"  • 風險：{path_info['風險']}\n"
            if "考量因素" in path_info:
                pathway_section += f"  • 考量：{', '.join(path_info['考量因素']) if isinstance(path_info['考量因素'], list) else path_info['考量因素']}\n"
            if "熱門目的地" in path_info:
                pathway_section += f"  • 目的地：{', '.join(path_info['熱門目的地']) if isinstance(path_info['熱門目的地'], list) else path_info['熱門目的地']}\n"
            pathway_section += "\n"
        
        context_sections.append(pathway_section)
        
        # ===== 第5部分：決策支援工具 =====
        decision = db.get("決策支援工具", {})
        decision_section = "5. 智能決策支援工具：\n\n"
        
        # 成績評估
        if "成績評估" in decision:
            decision_section += "【成績評估匹配】\n"
            eval_data = decision["成績評估"]
            
            if "TME科目" in eval_data:
                decision_section += "TME科目優勢推薦：\n"
                for subject, recs in eval_data["TME科目"].items():
                    if isinstance(recs, list):
                        decision_section += f"  • {subject} → {', '.join(recs)}\n"
            
            if "JAE準備" in eval_data:
                decision_section += "\nJAE成績區間建議：\n"
                for level, recs in eval_data["JAE準備"].items():
                    if isinstance(recs, list):
                        decision_section += f"  • {level} → {', '.join(recs)}\n"
            
            decision_section += "\n"
        
        # 興趣匹配
        if "興趣匹配" in decision:
            decision_section += "【興趣領域匹配】\n"
            for interest, recs in decision["興趣匹配"].items():
                if isinstance(recs, list):
                    decision_section += f"  • {interest} → {', '.join(recs)}\n"
            decision_section += "\n"
        
        # 風險評估
        if "風險評估" in decision:
            decision_section += "【升學風險評估】\n"
            for risk_level, items in decision["風險評估"].items():
                decision_section += f"  {risk_level}：\n"
                if isinstance(items, dict):
                    for option, desc in items.items():
                        decision_section += f"    • {option} - {desc}\n"
            decision_section += "\n"
        
        context_sections.append(decision_section)
        
        # ===== 整合返回 =====
        full_context = "".join(context_sections)
        full_context += "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n"
        full_context += "使用說明：以上是完整的澳門升學數據庫，請根據用戶的具體情況，從中提取相關數據，提供精準、個性化的升學建議！\n"
        full_context += "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n"
        
        return full_context
    
    def _prepare_messages(self, context: ConversationContext) -> List[Dict]:
        """準備對話訊息"""
        # 只保留最近的對話歷史（避免token過多）
        recent_history = context.conversation_history[-6:] if len(context.conversation_history) > 6 else context.conversation_history
        
        messages = []
        for msg in recent_history:
            messages.append({
                "role": msg["role"],
                "content": msg["content"]
            })
        
        return messages
    
    def _update_interaction_stage(self, context: ConversationContext, 
                                user_message: str, ai_response: str):
        """更新互動階段"""
        # 簡單的階段轉換邏輯
        if context.interaction_stage == InteractionType.EXPLORATION:
            if context.user_profile.tme_subjects and context.user_profile.interests:
                context.interaction_stage = InteractionType.PERSONALIZED
        elif context.interaction_stage == InteractionType.PERSONALIZED:
            if "比較" in user_message or "選擇" in user_message:
                context.interaction_stage = InteractionType.DECISION_SUPPORT
        
    def get_user_context(self, user_id: str) -> Optional[ConversationContext]:
        """獲取用戶上下文"""
        return self.contexts.get(user_id)
    
    def generate_recommendations(self, user_id: str) -> List[Dict]:
        """生成升學建議"""
        context = self.contexts.get(user_id)
        if not context:
            return []
        
        recommendations = []
        profile = context.user_profile
        
        # 基於TME科目的建議
        if profile.tme_subjects:
            if "經濟" in profile.tme_subjects:
                recommendations.append({
                    "type": "專業推薦",
                    "title": TextCleaner.clean_for_app("UM國際整合工商管理"),
                    "reason": TextCleaner.clean_for_app("你的TME經濟成績優秀，這個專業很適合"),
                    "details": TextCleaner.clean_for_app("結合澳門金融業發展，就業前景良好")
                })
            
            if "英文" in profile.tme_subjects:
                recommendations.append({
                    "type": "專業推薦", 
                    "title": TextCleaner.clean_for_app("UM傳播學"),
                    "reason": TextCleaner.clean_for_app("英文能力強，適合媒體傳播領域"),
                    "details": TextCleaner.clean_for_app("澳門媒體業需要雙語人才")
                })
        
        # 基於興趣的建議
        if profile.interests:
            if "旅遊酒店業" in profile.interests:
                recommendations.append({
                    "type": "院校推薦",
                    "title": TextCleaner.clean_for_app("IFTM酒店管理"),
                    "reason": TextCleaner.clean_for_app("直接對接澳門旅遊業核心"),
                    "details": TextCleaner.clean_for_app("升學率94.7%，就業機會多")
                })
        
        return recommendations

class MacauEducationQASystem:
    """澳門升學QA系統主類"""
    
    def __init__(self, config_file: str = "config.json"):
        self.config = self._load_config(config_file)
        
        # 初始化組件
        self.data_processor = MacauEducationDataProcessor(
            self.config.get("data_file", "澳門升學數據庫.json")
        )
        
        self.deepseek_api = DeepSeekAPI(
            api_key=self.config.get("deepseek_api_key", ""),
            base_url=self.config.get("deepseek_base_url", "https://api.deepseek.com")
        )
        
        self.prompt_system = PromptSystem()
        
        self.conversation_manager = ConversationManager(
            self.data_processor,
            self.deepseek_api,
            self.prompt_system
        )
    
    def _load_config(self, config_file: str) -> Dict:
        """載入配置文件"""
        try:
            with open(config_file, 'r', encoding='utf-8') as f:
                return json.load(f)
        except FileNotFoundError:
            logger.warning(f"配置文件 {config_file} 不存在，使用默認配置")
            return {
                "data_file": "澳門升學數據庫.json",
                "deepseek_api_key": os.getenv("DEEPSEEK_API_KEY", ""),
                "deepseek_base_url": "https://api.deepseek.com"
            }
    
    def start_conversation(self, user_id: str) -> str:
        """開始對話"""
        return self.conversation_manager.start_conversation(user_id)
    
    def process_message(self, user_id: str, message: str) -> str:
        """處理訊息"""
        return self.conversation_manager.process_message(user_id, message)
    
    def get_recommendations(self, user_id: str) -> List[Dict]:
        """獲取推薦"""
        return self.conversation_manager.generate_recommendations(user_id)
    
    def get_user_profile(self, user_id: str) -> Optional[Dict]:
        """獲取用戶檔案"""
        context = self.conversation_manager.get_user_context(user_id)
        if context:
            return asdict(context.user_profile)
        return None

if __name__ == "__main__":
    # 測試系統
    system = MacauEducationQASystem()
    
    # 模擬對話
    user_id = "test_user_001"
    
    print("=== 澳門升學AI諮詢系統測試 ===")
    print(system.start_conversation(user_id))
    
    # 模擬用戶輸入
    test_messages = [
        "我是高三學生，TME選了經濟和英文",
        "我對旅遊業很有興趣，想留在澳門讀大學",
        "UM和IFTM哪個比較適合我？"
    ]
    
    for msg in test_messages:
        print(f"\n用戶: {msg}")
        response = system.process_message(user_id, msg)
        print(f"AI: {response}")
    
    # 顯示推薦
    recommendations = system.get_recommendations(user_id)
    if recommendations:
        print("\n=== 個性化推薦 ===")
        for rec in recommendations:
            print(f"• {rec['title']}: {rec['reason']}")
