#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學人格測試系統 v2.0 - 整合霍蘭德職業興趣測驗（RIASEC）

結合MBTI人格測試 + 霍蘭德職業興趣測驗
基於2023-2024年真實保送生錄取數據（2,579人）
提供精準的升學專業推薦
"""

from typing import List, Dict, Any, Optional, Tuple
from dataclasses import dataclass, field
from enum import Enum
import json
import os
from text_cleaner import TextCleaner

class QuestionType(Enum):
    """問題類型"""
    SINGLE_CHOICE = "single_choice"
    MULTIPLE_CHOICE = "multiple_choice"
    SCALE = "scale"  # 1-5 量表

@dataclass
class Option:
    """選項"""
    text: str
    value: str
    mbti_dimension: Optional[str] = None  # MBTI維度 E/I, S/N, T/F, J/P
    mbti_score: int = 0  # MBTI分數
    holland_type: Optional[str] = None  # 霍蘭德類型 R/I/A/S/E/C
    holland_score: int = 0  # 霍蘭德分數

@dataclass
class Question:
    """問題"""
    id: str
    title: str
    text: str
    type: QuestionType
    options: List[Option]
    category: str  # 問題類別：background, mbti, holland, academic, career
    order: int

@dataclass
class HollandProfile:
    """霍蘭德職業興趣檔案"""
    scores: Dict[str, int]  # R, I, A, S, E, C 六個維度的分數
    primary_type: str  # 主要類型
    secondary_type: str  # 次要類型
    code: str  # 例如 "RIA" 三字碼
    description: str
    suitable_careers: List[str]

@dataclass
class PersonalityProfile:
    """MBTI人格檔案"""
    code: str  # 例如 "ENTJ"
    name: str
    description: str
    dimensions: Dict[str, int]  # E/I, S/N, T/F, J/P 分數
    strengths: List[str]
    learning_style: str

@dataclass
class MajorMatch:
    """專業匹配結果"""
    major_id: str
    major_name: str
    universities: List[str]
    match_score: int  # 0-100
    match_reasons: List[str]
    holland_match: str  # 霍蘭德匹配說明
    mbti_match: str  # MBTI匹配說明
    admission_data: str  # 錄取數據
    employment_info: str  # 就業信息
    pathway: str  # 升學路徑

class HollandPersonalityQuizSystem:
    """整合霍蘭德測驗的人格測試系統"""
    
    def __init__(self, major_db_path: Optional[str] = None):
        self.questions = self._init_questions()
        
        # 載入專業數據庫
        if major_db_path is None:
            major_db_path = os.path.join(os.path.dirname(__file__), 
                                        'holland_riasec_majors_database.json')
        
        with open(major_db_path, 'r', encoding='utf-8') as f:
            self.major_db = json.load(f)
        
        # 會話存儲
        self.sessions: Dict[str, Dict[str, Any]] = {}
    
    def _init_questions(self) -> List[Question]:
        """初始化問題庫 - 整合MBTI + 霍蘭德"""
        
        questions = []
        
        # ========== 第1題：基本背景 ==========
        questions.append(Question(
            id="background",
            title="第1題：您的基本情況",
            text="您目前的學習階段是？",
            type=QuestionType.SINGLE_CHOICE,
            category="background",
            order=1,
            options=[
                Option("高一", "high1"),
                Option("高二", "high2"),
                Option("高三", "high3")
            ]
        ))
        
        # ========== 第2題：TME選修科目（學術偏好） ==========
        questions.append(Question(
            id="tme_subjects",
            title="第2題：您的TME選修科目",
            text="您的TME選修科目是？（可多選）",
            type=QuestionType.MULTIPLE_CHOICE,
            category="academic",
            order=2,
            options=[
                Option("經濟", "economics"),
                Option("英文", "english"),
                Option("數學", "math"),
                Option("中文", "chinese"),
                Option("資訊科技", "it"),
                Option("其他", "other")
            ]
        ))
        
        # ========== 第3-6題：MBTI維度測量 ==========
        
        # 第3題：E/I（外向vs內向）
        questions.append(Question(
            id="social_preference",
            title="第3題：社交偏好",
            text="在小組合作學習中，您通常扮演什麼角色？",
            type=QuestionType.SINGLE_CHOICE,
            category="mbti",
            order=3,
            options=[
                Option("積極主導討論，喜歡表達想法", "leader", "E", 80),
                Option("參與討論，會分享自己的看法", "participant", "E", 60),
                Option("傾向聆聽，偶爾發表意見", "listener", "I", 60),
                Option("更喜歡獨立完成分配的任務", "individual", "I", 80)
            ]
        ))
        
        # 第4題：S/N（實感vs直覺）
        questions.append(Question(
            id="learning_style",
            title="第4題：學習方式",
            text="學習新知識時，您更喜歡？",
            type=QuestionType.SINGLE_CHOICE,
            category="mbti",
            order=4,
            options=[
                Option("從具體例子開始，逐步理解概念", "concrete", "S", 80),
                Option("喜歡記住重要事實和細節", "details", "S", 70),
                Option("先了解整體框架，再深入細節", "big_picture", "N", 80),
                Option("喜歡探索理論和抽象概念", "theory", "N", 70)
            ]
        ))
        
        # 第5題：T/F（思考vs情感）
        questions.append(Question(
            id="decision_style",
            title="第5題：決策風格",
            text="選擇未來專業時，您最看重？",
            type=QuestionType.SINGLE_CHOICE,
            category="mbti",
            order=5,
            options=[
                Option("就業前景和薪資水平", "career_money", "T", 80),
                Option("專業的邏輯性和系統性", "logic", "T", 70),
                Option("是否能幫助他人、貢獻社會", "help_others", "F", 80),
                Option("個人興趣和價值觀契合度", "personal_fit", "F", 70)
            ]
        ))
        
        # 第6題：J/P（判斷vs感知）
        questions.append(Question(
            id="organization_style",
            title="第6題：時間管理",
            text="面對作業截止日期，您通常？",
            type=QuestionType.SINGLE_CHOICE,
            category="mbti",
            order=6,
            options=[
                Option("提前規劃，按計劃完成", "planned", "J", 80),
                Option("列清單，喜歡井然有序", "organized", "J", 70),
                Option("根據狀況靈活調整", "flexible", "P", 70),
                Option("在壓力下激發靈感，最後衝刺", "last_minute", "P", 80)
            ]
        ))
        
        # ========== 第7-12題：霍蘭德六維度測量（RIASEC） ==========
        
        # 第7題：R型（實際型）
        questions.append(Question(
            id="holland_realistic",
            title="第7題：動手實作興趣",
            text="您對動手操作、技術工作的興趣程度？",
            type=QuestionType.SCALE,
            category="holland",
            order=7,
            options=[
                Option("1 - 完全沒興趣", "1", holland_type="R", holland_score=0),
                Option("2 - 不太有興趣", "2", holland_type="R", holland_score=25),
                Option("3 - 一般", "3", holland_type="R", holland_score=50),
                Option("4 - 有興趣", "4", holland_type="R", holland_score=75),
                Option("5 - 非常有興趣", "5", holland_type="R", holland_score=100)
            ]
        ))
        
        # 第8題：I型（研究型）
        questions.append(Question(
            id="holland_investigative",
            title="第8題：研究分析興趣",
            text="您喜歡研究問題、分析數據、探索原理嗎？",
            type=QuestionType.SCALE,
            category="holland",
            order=8,
            options=[
                Option("1 - 完全不喜歡", "1", holland_type="I", holland_score=0),
                Option("2 - 不太喜歡", "2", holland_type="I", holland_score=25),
                Option("3 - 一般", "3", holland_type="I", holland_score=50),
                Option("4 - 喜歡", "4", holland_type="I", holland_score=75),
                Option("5 - 非常喜歡", "5", holland_type="I", holland_score=100)
            ]
        ))
        
        # 第9題：A型（藝術型）
        questions.append(Question(
            id="holland_artistic",
            title="第9題：創意藝術興趣",
            text="您對創意表達、藝術設計、寫作的興趣？",
            type=QuestionType.SCALE,
            category="holland",
            order=9,
            options=[
                Option("1 - 完全沒興趣", "1", holland_type="A", holland_score=0),
                Option("2 - 不太有興趣", "2", holland_type="A", holland_score=25),
                Option("3 - 一般", "3", holland_type="A", holland_score=50),
                Option("4 - 有興趣", "4", holland_type="A", holland_score=75),
                Option("5 - 非常有興趣", "5", holland_type="A", holland_score=100)
            ]
        ))
        
        # 第10題：S型（社會型）
        questions.append(Question(
            id="holland_social",
            title="第10題：幫助他人興趣",
            text="您對教導、幫助、關懷他人的工作感興趣嗎？",
            type=QuestionType.SCALE,
            category="holland",
            order=10,
            options=[
                Option("1 - 完全沒興趣", "1", holland_type="S", holland_score=0),
                Option("2 - 不太有興趣", "2", holland_type="S", holland_score=25),
                Option("3 - 一般", "3", holland_type="S", holland_score=50),
                Option("4 - 有興趣", "4", holland_type="S", holland_score=75),
                Option("5 - 非常有興趣", "5", holland_type="S", holland_score=100)
            ]
        ))
        
        # 第11題：E型（企業型）
        questions.append(Question(
            id="holland_enterprising",
            title="第11題：領導管理興趣",
            text="您喜歡領導團隊、說服他人、商業管理嗎？",
            type=QuestionType.SCALE,
            category="holland",
            order=11,
            options=[
                Option("1 - 完全不喜歡", "1", holland_type="E", holland_score=0),
                Option("2 - 不太喜歡", "2", holland_type="E", holland_score=25),
                Option("3 - 一般", "3", holland_type="E", holland_score=50),
                Option("4 - 喜歡", "4", holland_type="E", holland_score=75),
                Option("5 - 非常喜歡", "5", holland_type="E", holland_score=100)
            ]
        ))
        
        # 第12題：C型（事務型）
        questions.append(Question(
            id="holland_conventional",
            title="第12題：組織事務興趣",
            text="您對數據處理、文件整理、系統化工作的興趣？",
            type=QuestionType.SCALE,
            category="holland",
            order=12,
            options=[
                Option("1 - 完全沒興趣", "1", holland_type="C", holland_score=0),
                Option("2 - 不太有興趣", "2", holland_type="C", holland_score=25),
                Option("3 - 一般", "3", holland_type="C", holland_score=50),
                Option("4 - 有興趣", "4", holland_type="C", holland_score=75),
                Option("5 - 非常有興趣", "5", holland_type="C", holland_score=100)
            ]
        ))
        
        # ========== 第13-15題：職業興趣、升學偏好 ==========
        
        # 第13題：職業領域興趣
        questions.append(Question(
            id="career_field",
            title="第13題：職業興趣領域",
            text="您對哪個領域最感興趣？",
            type=QuestionType.SINGLE_CHOICE,
            category="career",
            order=13,
            options=[
                Option("金融投資銀行", "finance", holland_type="E"),
                Option("科技IT軟件", "tech", holland_type="I"),
                Option("醫療保健護理", "healthcare", holland_type="S"),
                Option("教育培訓", "education", holland_type="S"),
                Option("藝術設計傳媒", "arts", holland_type="A"),
                Option("酒店旅遊服務", "hospitality", holland_type="E"),
                Option("法律公共管理", "law", holland_type="E"),
                Option("工程製造", "engineering", holland_type="R")
            ]
        ))
        
        # 第14題：升學地點偏好
        questions.append(Question(
            id="study_location",
            title="第14題：升學地點偏好",
            text="您希望在哪裡升學？",
            type=QuestionType.SINGLE_CHOICE,
            category="background",
            order=14,
            options=[
                Option("澳門本地（澳門大學/澳門科技大學/旅遊學院）", "macau"),
                Option("內地保送（985/211名校）", "mainland_preserved"),
                Option("內地聯招（競爭激烈）", "mainland_joint"),
                Option("海外留學（港台/歐美）", "overseas")
            ]
        ))
        
        # 第15題：學習壓力應對（補充J/P）
        questions.append(Question(
            id="stress_handling",
            title="第15題：壓力應對方式",
            text="面對學業壓力時，您通常？",
            type=QuestionType.SINGLE_CHOICE,
            category="mbti",
            order=15,
            options=[
                Option("制定計劃，逐步解決", "planned_approach", "J", 70),
                Option("尋求支持，與人討論", "seek_support", "F", 60),
                Option("靈活應變，見招拆招", "flexible_approach", "P", 70),
                Option("獨立思考，分析問題", "analytical", "T", 60)
            ]
        ))
        
        return questions
    
    def start_quiz(self, user_id: str) -> Dict[str, Any]:
        """開始測試"""
        self.sessions[user_id] = {
            "answers": {},
            "current_question_index": 0,
            "completed": False,
            "mbti_scores": {"E": 0, "I": 0, "S": 0, "N": 0, "T": 0, "F": 0, "J": 0, "P": 0},
            "holland_scores": {"R": 0, "I": 0, "A": 0, "S": 0, "E": 0, "C": 0},
            "academic_preferences": [],
            "career_interest": None,
            "study_location": None
        }
        
        return {
            "success": True,
            "message": "測試已開始！基於2024年1,305名保送生真實數據",
            "total_questions": len(self.questions),
            "first_question": self._get_question_data(0),
            "info": {
                "test_type": "MBTI + 霍蘭德職業興趣測驗",
                "duration": "約10分鐘",
                "data_source": "2023-2024年保送生錄取數據（2,579人）"
            }
        }
    
    def answer_question(self, user_id: str, question_id: str, 
                       answer: Any) -> Dict[str, Any]:
        """回答問題"""
        if user_id not in self.sessions:
            return {"success": False, "error": "會話不存在"}
        
        session = self.sessions[user_id]
        question = next((q for q in self.questions if q.id == question_id), None)
        
        if not question:
            return {"success": False, "error": "問題不存在"}
        
        # 保存答案
        session["answers"][question_id] = answer
        
        # 更新分數
        self._update_scores(session, question, answer)
        
        # 移動到下一題
        current_idx = session["current_question_index"]
        session["current_question_index"] = current_idx + 1
        
        # 檢查是否完成
        if session["current_question_index"] >= len(self.questions):
            session["completed"] = True
            result = self._generate_result(user_id)
            return {
                "success": True,
                "completed": True,
                "result": result
            }
        
        # 返回下一題
        return {
            "success": True,
            "completed": False,
            "next_question": self._get_question_data(session["current_question_index"]),
            "progress": {
                "current": session["current_question_index"] + 1,
                "total": len(self.questions),
                "percentage": int((session["current_question_index"] + 1) / len(self.questions) * 100)
            }
        }
    
    def previous_question(self, user_id: str) -> Dict[str, Any]:
        """返回上一題"""
        if user_id not in self.sessions:
            return {"success": False, "error": "會話不存在"}
        
        session = self.sessions[user_id]
        if session["current_question_index"] == 0:
            return {"success": False, "error": "已經是第一題"}
        
        session["current_question_index"] -= 1
        session["completed"] = False
        
        return {
            "success": True,
            "question": self._get_question_data(session["current_question_index"]),
            "progress": {
                "current": session["current_question_index"] + 1,
                "total": len(self.questions)
            }
        }
    
    def _update_scores(self, session: Dict, question: Question, answer: Any):
        """更新MBTI和霍蘭德分數"""
        if question.type == QuestionType.MULTIPLE_CHOICE:
            # 多選題（如TME科目）
            if question.id == "tme_subjects":
                session["academic_preferences"] = answer if isinstance(answer, list) else [answer]
        
        elif question.type == QuestionType.SINGLE_CHOICE:
            # 單選題
            selected_option = next((opt for opt in question.options 
                                  if opt.value == answer), None)
            if selected_option:
                # 更新MBTI分數
                if selected_option.mbti_dimension:
                    dim = selected_option.mbti_dimension
                    session["mbti_scores"][dim] += selected_option.mbti_score
                
                # 更新霍蘭德分數
                if selected_option.holland_type:
                    htype = selected_option.holland_type
                    session["holland_scores"][htype] += selected_option.holland_score
                
                # 保存特殊答案
                if question.id == "career_field":
                    session["career_interest"] = answer
                elif question.id == "study_location":
                    session["study_location"] = answer
        
        elif question.type == QuestionType.SCALE:
            # 量表題（霍蘭德）
            selected_option = next((opt for opt in question.options 
                                  if opt.value == answer), None)
            if selected_option and selected_option.holland_type:
                htype = selected_option.holland_type
                session["holland_scores"][htype] += selected_option.holland_score
    
    def _generate_result(self, user_id: str) -> Dict[str, Any]:
        """生成測試結果"""
        session = self.sessions[user_id]
        
        # 1. 分析MBTI
        mbti_profile = self._analyze_mbti(session["mbti_scores"])
        
        # 2. 分析霍蘭德
        holland_profile = self._analyze_holland(session["holland_scores"])
        
        # 3. 匹配專業
        matched_majors = self._match_majors(
            mbti_profile, 
            holland_profile,
            session["academic_preferences"],
            session.get("career_interest"),
            session.get("study_location")
        )
        
        # 4. 生成詳細報告（清理所有文本字段）
        return {
            "mbti": {
                "code": mbti_profile.code,
                "name": TextCleaner.clean_for_app(mbti_profile.name),
                "description": TextCleaner.clean_for_app(mbti_profile.description),
                "dimensions": mbti_profile.dimensions,
                "strengths": [TextCleaner.clean_for_app(s) for s in mbti_profile.strengths],
                "learning_style": TextCleaner.clean_for_app(mbti_profile.learning_style)
            },
            "holland": {
                "scores": holland_profile.scores,
                "primary_type": holland_profile.primary_type,
                "secondary_type": holland_profile.secondary_type,
                "code": holland_profile.code,
                "description": TextCleaner.clean_for_app(holland_profile.description),
                "suitable_careers": [TextCleaner.clean_for_app(c) for c in holland_profile.suitable_careers]
            },
            "academic_preferences": session["academic_preferences"],
            "career_interest": session.get("career_interest"),
            "study_location": session.get("study_location"),
            "matched_majors": [
                {
                    "major_name": TextCleaner.clean_for_app(m.major_name),
                    "universities": m.universities,
                    "match_score": m.match_score,
                    "match_reasons": [TextCleaner.clean_for_app(r) for r in m.match_reasons],
                    "holland_match": TextCleaner.clean_for_app(m.holland_match),
                    "mbti_match": TextCleaner.clean_for_app(m.mbti_match),
                    "admission_data": TextCleaner.clean_for_app(m.admission_data),
                    "employment_info": TextCleaner.clean_for_app(m.employment_info),
                    "pathway": TextCleaner.clean_for_app(m.pathway)
                }
                for m in matched_majors[:5]  # Top 5
            ],
            "insights": [TextCleaner.clean_for_app(insight) 
                        for insight in self._generate_insights(mbti_profile, holland_profile, 
                                                               matched_majors, session)]
        }
    
    def _analyze_mbti(self, scores: Dict[str, int]) -> PersonalityProfile:
        """分析MBTI人格"""
        # 確定每個維度
        E_I = "E" if scores["E"] >= scores["I"] else "I"
        S_N = "S" if scores["S"] >= scores["N"] else "N"
        T_F = "T" if scores["T"] >= scores["F"] else "F"
        J_P = "J" if scores["J"] >= scores["P"] else "J"
        
        code = f"{E_I}{S_N}{T_F}{J_P}"
        
        # MBTI類型數據
        mbti_data = {
            "ENTJ": {
                "name": "指揮官",
                "description": "天生的領導者，善於規劃和組織，適合商業管理類專業",
                "strengths": ["領導力", "戰略思維", "決策能力", "組織協調"],
                "learning_style": "目標導向，喜歡挑戰性任務"
            },
            "INTJ": {
                "name": "建築師",
                "description": "獨立思考，邏輯縝密，適合理工科和研究類專業",
                "strengths": ["分析能力", "創新思維", "系統規劃", "獨立研究"],
                "learning_style": "理論深入，重視效率"
            },
            "ENTP": {
                "name": "辯論家",
                "description": "富有創意，善於辯論，適合法律和創新類專業",
                "strengths": ["創意思維", "邏輯辯證", "快速學習", "靈活應變"],
                "learning_style": "探索新知，喜歡挑戰權威"
            },
            "INTP": {
                "name": "邏輯學家",
                "description": "理論專家，追求真理，適合科學和技術類專業",
                "strengths": ["邏輯分析", "抽象思維", "問題解決", "理論研究"],
                "learning_style": "深度思考，追求精確"
            },
            "ENFJ": {
                "name": "教育家",
                "description": "善於激勵他人，適合教育和社會服務類專業",
                "strengths": ["同理心", "溝通能力", "激勵他人", "團隊建設"],
                "learning_style": "互動學習，關注他人成長"
            },
            "INFJ": {
                "name": "提倡者",
                "description": "理想主義者，洞察力強，適合心理學和人文類專業",
                "strengths": ["洞察力", "同理心", "創造力", "堅定信念"],
                "learning_style": "深度反思，追求意義"
            },
            "ENFP": {
                "name": "倡導者",
                "description": "充滿熱情，富有創造力，適合藝術和傳媒類專業",
                "strengths": ["創意表達", "熱情活力", "適應能力", "人際關係"],
                "learning_style": "多元探索，富有想像力"
            },
            "INFP": {
                "name": "調停者",
                "description": "理想主義，重視價值觀，適合人文和藝術類專業",
                "strengths": ["創意寫作", "同理心", "價值堅守", "獨立思考"],
                "learning_style": "自主探索，追求內在價值"
            },
            "ESTJ": {
                "name": "執行者",
                "description": "實務導向，組織能力強，適合管理和行政類專業",
                "strengths": ["組織管理", "執行力", "責任感", "系統思維"],
                "learning_style": "結構化學習，重視實踐"
            },
            "ISTJ": {
                "name": "物流師",
                "description": "可靠負責，注重細節，適合會計和法律類專業",
                "strengths": ["細節處理", "責任心", "邏輯思維", "穩定可靠"],
                "learning_style": "系統學習，重視準確性"
            },
            "ESFJ": {
                "name": "執政官",
                "description": "關懷他人，善於協調，適合護理和教育類專業",
                "strengths": ["人際協調", "關懷他人", "組織活動", "團隊合作"],
                "learning_style": "互動學習，服務他人"
            },
            "ISFJ": {
                "name": "守衛者",
                "description": "細心體貼，盡職盡責，適合醫療和教育類專業",
                "strengths": ["細心照顧", "責任感", "記憶力強", "穩定可靠"],
                "learning_style": "系統學習，重視實用性"
            },
            "ESTP": {
                "name": "企業家",
                "description": "行動派，善於應變，適合商業和旅遊類專業",
                "strengths": ["行動力", "靈活應變", "實務能力", "冒險精神"],
                "learning_style": "從做中學，喜歡挑戰"
            },
            "ISTP": {
                "name": "鑑賞家",
                "description": "技術專家，善於動手，適合工程和技術類專業",
                "strengths": ["技術能力", "邏輯思維", "動手能力", "問題解決"],
                "learning_style": "實作學習，追求效率"
            },
            "ESFP": {
                "name": "表演者",
                "description": "熱情友善，善於社交，適合酒店和表演類專業",
                "strengths": ["社交能力", "熱情活力", "適應能力", "團隊協作"],
                "learning_style": "體驗學習，享受過程"
            },
            "ISFP": {
                "name": "探險家",
                "description": "藝術感強，追求美感，適合設計和藝術類專業",
                "strengths": ["藝術創作", "美感", "靈活性", "獨立思考"],
                "learning_style": "感性學習，追求美感"
            }
        }
        
        data = mbti_data.get(code, mbti_data["ENTJ"])
        
        # 計算維度百分比
        total_EI = scores["E"] + scores["I"] or 1
        total_SN = scores["S"] + scores["N"] or 1
        total_TF = scores["T"] + scores["F"] or 1
        total_JP = scores["J"] + scores["P"] or 1
        
        dimensions = {
            "E": int(scores["E"] / total_EI * 100) if E_I == "E" else 100 - int(scores["E"] / total_EI * 100),
            "I": int(scores["I"] / total_EI * 100) if E_I == "I" else 100 - int(scores["I"] / total_EI * 100),
            "S": int(scores["S"] / total_SN * 100) if S_N == "S" else 100 - int(scores["S"] / total_SN * 100),
            "N": int(scores["N"] / total_SN * 100) if S_N == "N" else 100 - int(scores["N"] / total_SN * 100),
            "T": int(scores["T"] / total_TF * 100) if T_F == "T" else 100 - int(scores["T"] / total_TF * 100),
            "F": int(scores["F"] / total_TF * 100) if T_F == "F" else 100 - int(scores["F"] / total_TF * 100),
            "J": int(scores["J"] / total_JP * 100) if J_P == "J" else 100 - int(scores["J"] / total_JP * 100),
            "P": int(scores["P"] / total_JP * 100) if J_P == "P" else 100 - int(scores["P"] / total_JP * 100)
        }
        
        return PersonalityProfile(
            code=code,
            name=data["name"],
            description=data["description"],
            dimensions=dimensions,
            strengths=data["strengths"],
            learning_style=data["learning_style"]
        )
    
    def _analyze_holland(self, scores: Dict[str, int]) -> HollandProfile:
        """分析霍蘭德職業興趣"""
        # 排序找出前三名
        sorted_types = sorted(scores.items(), key=lambda x: x[1], reverse=True)
        primary = sorted_types[0][0]
        secondary = sorted_types[1][0] if len(sorted_types) > 1 else primary
        tertiary = sorted_types[2][0] if len(sorted_types) > 2 else secondary
        
        code = f"{primary}{secondary}{tertiary}"
        
        # 霍蘭德類型描述
        holland_descriptions = self.major_db["riasec_framework"]
        primary_data = holland_descriptions[primary]
        
        return HollandProfile(
            scores=scores,
            primary_type=primary,
            secondary_type=secondary,
            code=code,
            description=primary_data["description"],
            suitable_careers=primary_data["suitable_careers"]
        )
    
    def _match_majors(self, mbti: PersonalityProfile, holland: HollandProfile,
                     academic_prefs: List[str], career_interest: Optional[str],
                     study_location: Optional[str]) -> List[MajorMatch]:
        """匹配專業"""
        matches = []
        
        for major_data in self.major_db["majors"]:
            # 計算匹配分數
            score = 0
            reasons = []
            
            # 1. 霍蘭德匹配 (40分)
            if holland.primary_type in major_data.get("holland_types", []):
                score += 30
                reasons.append(f"您的{holland.primary_type}型興趣與此專業高度吻合")
            elif holland.secondary_type in major_data.get("holland_types", []):
                score += 15
                reasons.append(f"您的{holland.secondary_type}型興趣與此專業部分匹配")
            
            # 2. MBTI匹配 (25分)
            if mbti.code in major_data.get("personality_match", []):
                score += 25
                reasons.append(f"您的{mbti.name}人格非常適合此專業")
            elif mbti.code[:2] in [p[:2] for p in major_data.get("personality_match", [])]:
                score += 12
                reasons.append(f"您的人格特質與此專業有一定契合度")
            
            # 3. TME科目匹配 (20分)
            tme_match = set(academic_prefs) & set(major_data.get("tme_preference", []))
            if tme_match:
                score += 15
                reasons.append(f"您的TME科目({','.join(tme_match)})與此專業相關")
            
            # 4. 職業興趣匹配 (15分)
            if career_interest and self._career_matches_major(career_interest, major_data):
                score += 15
                reasons.append("直接對接您感興趣的職業領域")
            
            # 只推薦分數>=40的專業
            if score >= 40:
                # 準備詳細信息
                admission_data = self._format_admission_data(major_data)
                employment_info = self._format_employment_info(major_data)
                holland_match = self._format_holland_match(holland, major_data)
                mbti_match = self._format_mbti_match(mbti, major_data)
                
                matches.append(MajorMatch(
                    major_id=major_data["id"],
                    major_name=major_data["name"],
                    universities=major_data["universities"],
                    match_score=score,
                    match_reasons=reasons,
                    holland_match=holland_match,
                    mbti_match=mbti_match,
                    admission_data=admission_data,
                    employment_info=employment_info,
                    pathway=major_data["pathway"]
                ))
        
        # 按匹配分數排序
        matches.sort(key=lambda x: x.match_score, reverse=True)
        return matches
    
    def _career_matches_major(self, career: str, major_data: Dict) -> bool:
        """判斷職業興趣是否匹配專業"""
        career_major_map = {
            "finance": ["經濟學類", "金融學", "會計學", "工商管理類"],
            "tech": ["計算機類", "電子信息類", "電腦科學"],
            "healthcare": ["臨床醫學", "中醫學", "護理學"],
            "education": ["學前教育/小學教育", "心理學"],
            "arts": ["設計藝術類", "新聞傳播學", "傳播學"],
            "hospitality": ["酒店管理"],
            "law": ["法學"],
            "engineering": ["電子信息類", "計算機類"]
        }
        return major_data["name"] in career_major_map.get(career, [])
    
    def _format_admission_data(self, major: Dict) -> str:
        """格式化錄取數據"""
        if "admissions_2024" in major:
            return f"2024年錄取{major['admissions_2024']}人，2023年{major.get('admissions_2023', 0)}人"
        return "詳見學校官網"
    
    def _format_employment_info(self, major: Dict) -> str:
        """格式化就業信息"""
        rate = major.get("employment_rate", "未知")
        salary = major.get("average_salary_mop", 0)
        industry = major.get("macau_industry", "")
        return f"就業率{rate}，平均起薪MOP {salary:,}，主要行業：{industry}"
    
    def _format_holland_match(self, holland: HollandProfile, major: Dict) -> str:
        """格式化霍蘭德匹配說明"""
        major_types = major.get("holland_types", [])
        if holland.primary_type in major_types:
            return f"完美匹配！您的{holland.primary_type}型特質是此專業的核心要求"
        elif holland.secondary_type in major_types:
            return f"良好匹配，您的{holland.secondary_type}型興趣與此專業契合"
        return "部分匹配"
    
    def _format_mbti_match(self, mbti: PersonalityProfile, major: Dict) -> str:
        """格式化MBTI匹配說明"""
        if mbti.code in major.get("personality_match", []):
            return f"您的{mbti.name}（{mbti.code}）人格與此專業高度契合"
        return "您的人格特質適合此專業"
    
    def _generate_insights(self, mbti: PersonalityProfile, 
                          holland: HollandProfile,
                          matches: List[MajorMatch],
                          session: Dict) -> List[str]:
        """生成個性化洞察"""
        insights = []
        
        # 1. 人格洞察
        insights.append(f"作為{mbti.name}（{mbti.code}），{mbti.description}")
        
        # 2. 霍蘭德洞察
        insights.append(f"您的職業興趣類型為{holland.code}，主要是{holland.primary_type}型（{holland.description}）")
        
        # 3. 升學路徑建議
        study_loc = session.get("study_location")
        if study_loc == "mainland_preserved":
            insights.append("內地保送是您的首選！2024年錄取1,305人，機會遠大於聯招（僅6人）")
        elif study_loc == "macau":
            insights.append("本地升學是穩妥選擇！2023-24學年本地升學率達98.3%")
        elif study_loc == "mainland_joint":
            insights.append("注意：2025年聯招錄取率僅4.5%（6/134人），建議同時準備保送和本地升學")
        
        # 4. 專業推薦摘要
        if matches:
            top_major = matches[0]
            insights.append(f"最推薦：{top_major.major_name}（匹配度{top_major.match_score}%），{top_major.admission_data}")
        
        # 5. 數據趨勢
        insights.append(f"數據顯示：商業行政法律（20.8%）和衛生福利（20.1%）是最熱門專業領域")
        
        return insights
    
    def _get_question_data(self, index: int) -> Dict[str, Any]:
        """獲取問題數據"""
        if index >= len(self.questions):
            return None
        
        question = self.questions[index]
        return {
            "id": question.id,
            "title": question.title,
            "text": question.text,
            "type": question.type.value,
            "category": question.category,
            "order": question.order,
            "options": [
                {"text": opt.text, "value": opt.value}
                for opt in question.options
            ]
        }


# ========== 測試代碼 ==========
if __name__ == "__main__":
    print("=" * 60)
    print("澳門升學人格測試系統 v2.0")
    print("MBTI + 霍蘭德職業興趣測驗")
    print("=" * 60)
    print()
    
    # 初始化系統
    system = HollandPersonalityQuizSystem()
    
    # 模擬測試
    test_user = "test_user_123"
    result = system.start_quiz(test_user)
    print(f"✓ 測試開始：{result['message']}")
    print(f"  總題數：{result['total_questions']}題")
    print()
    
    # 模擬回答（商科傾向學生）
    test_answers = [
        ("background", "high3"),
        ("tme_subjects", ["economics", "english"]),
        ("social_preference", "participant"),  # E
        ("learning_style", "big_picture"),  # N
        ("decision_style", "career_money"),  # T
        ("organization_style", "planned"),  # J
        ("holland_realistic", "2"),  # R=25
        ("holland_investigative", "4"),  # I=75
        ("holland_artistic", "3"),  # A=50
        ("holland_social", "3"),  # S=50
        ("holland_enterprising", "5"),  # E=100
        ("holland_conventional", "4"),  # C=75
        ("career_field", "finance"),
        ("study_location", "mainland_preserved"),
        ("stress_handling", "planned_approach")
    ]
    
    print("正在回答問題...")
    for q_id, answer in test_answers:
        result = system.answer_question(test_user, q_id, answer)
        if not result["success"]:
            print(f"✗ 錯誤：{result.get('error')}")
            break
        
        if result["completed"]:
            print("✓ 測試完成！\n")
            print("=" * 60)
            print("測試結果")
            print("=" * 60)
            
            res = result["result"]
            
            # MBTI結果
            print(f"\n【MBTI人格】")
            print(f"類型：{res['mbti']['code']} - {res['mbti']['name']}")
            print(f"描述：{res['mbti']['description']}")
            print(f"優勢：{', '.join(res['mbti']['strengths'])}")
            print(f"學習風格：{res['mbti']['learning_style']}")
            
            # 霍蘭德結果
            print(f"\n【霍蘭德職業興趣】")
            print(f"類型代碼：{res['holland']['code']}")
            print(f"主要類型：{res['holland']['primary_type']}型")
            print(f"描述：{res['holland']['description']}")
            print(f"適合職業：{', '.join(res['holland']['suitable_careers'])}")
            print(f"\n各維度分數：")
            for htype, score in res['holland']['scores'].items():
                print(f"  {htype}型：{score}分")
            
            # 專業推薦
            print(f"\n【專業推薦 Top 5】")
            for i, major in enumerate(res['matched_majors'], 1):
                print(f"\n{i}. {major['major_name']} - 匹配度{major['match_score']}%")
                print(f"   院校：{', '.join(major['universities'][:2])}")
                print(f"   匹配原因：")
                for reason in major['match_reasons']:
                    print(f"     • {reason}")
                print(f"   錄取數據：{major['admission_data']}")
                print(f"   就業信息：{major['employment_info']}")
            
            # 洞察建議
            print(f"\n【個性化建議】")
            for insight in res['insights']:
                print(f"• {insight}")
            
            break
    
    print("\n" + "=" * 60)
    print("測試系統運行正常！")
    print("=" * 60)


