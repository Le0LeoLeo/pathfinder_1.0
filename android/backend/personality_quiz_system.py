#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
澳門升學人格測試系統
通過問答了解學生性格、興趣、能力，推薦匹配的升學專業
"""

from typing import List, Dict, Any, Optional
from dataclasses import dataclass, field
from enum import Enum
import json
from text_cleaner import TextCleaner

class QuestionType(Enum):
    """問題類型"""
    SINGLE_CHOICE = "single_choice"
    MULTIPLE_CHOICE = "multiple_choice"
    SCALE = "scale"
    TEXT = "text"

@dataclass
class Option:
    """選項"""
    text: str
    value: str
    score: int = 50  # 分數 0-100

@dataclass
class Question:
    """問題"""
    id: str
    title: str
    text: str
    type: QuestionType
    options: List[Option]
    dimension: str  # 測量的維度
    order: int  # 題目順序

@dataclass
class PersonalityProfile:
    """人格檔案"""
    code: str  # MBTI代碼
    name: str  # 人格名稱
    description: str
    dimensions: Dict[str, int]  # 各維度分數
    academic_preference: str  # 學術偏好
    career_interest: str  # 職業興趣
    strengths: List[str]  # 優勢特質
    learning_style: str  # 學習風格

@dataclass
class Major:
    """專業"""
    name: str
    university: str
    academic_area: str
    related_areas: List[str]
    career_fields: List[str]
    suitable_personalities: List[str]
    required_skills: List[str]
    learning_style: str
    admission_path: str
    career_prospect: str
    enrollment_data: str

@dataclass
class MajorMatch:
    """專業匹配"""
    major: Major
    match_score: int  # 匹配度 0-100
    match_reasons: List[str]

class PersonalityQuizSystem:
    """人格測試系統"""
    
    def __init__(self):
        self.questions = self._init_questions()
        self.major_database = self._init_major_database()
        self.personality_data = self._init_personality_data()
        
        # 存儲測試會話
        self.sessions: Dict[str, Dict[str, Any]] = {}
    
    def start_quiz(self, user_id: str) -> Dict[str, Any]:
        """開始測試"""
        self.sessions[user_id] = {
            "answers": {},
            "current_question_index": 0,
            "started_at": None,
            "completed": False
        }
        
        return {
            "success": True,
            "message": "測試已開始",
            "total_questions": len(self.questions),
            "first_question": self._get_question_data(0)
        }
    
    def get_question(self, user_id: str) -> Dict[str, Any]:
        """獲取當前問題"""
        if user_id not in self.sessions:
            return {"success": False, "error": "測試未開始"}
        
        session = self.sessions[user_id]
        index = session["current_question_index"]
        
        if index >= len(self.questions):
            return {"success": False, "error": "測試已完成"}
        
        return {
            "success": True,
            "question": self._get_question_data(index),
            "progress": {
                "current": index + 1,
                "total": len(self.questions),
                "percentage": int((index + 1) * 100 / len(self.questions))
            }
        }
    
    def answer_question(self, user_id: str, question_id: str, answer: Any) -> Dict[str, Any]:
        """回答問題"""
        if user_id not in self.sessions:
            return {"success": False, "error": "測試未開始"}
        
        session = self.sessions[user_id]
        session["answers"][question_id] = answer
        session["current_question_index"] += 1
        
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
        next_question = self._get_question_data(session["current_question_index"])
        return {
            "success": True,
            "completed": False,
            "next_question": next_question,
            "progress": {
                "current": session["current_question_index"] + 1,
                "total": len(self.questions),
                "percentage": int((session["current_question_index"] + 1) * 100 / len(self.questions))
            }
        }
    
    def previous_question(self, user_id: str) -> Dict[str, Any]:
        """返回上一題"""
        if user_id not in self.sessions:
            return {"success": False, "error": "測試未開始"}
        
        session = self.sessions[user_id]
        if session["current_question_index"] > 0:
            session["current_question_index"] -= 1
        
        return self.get_question(user_id)
    
    def _generate_result(self, user_id: str) -> Dict[str, Any]:
        """生成測試結果"""
        session = self.sessions[user_id]
        answers = session["answers"]
        
        # 分析人格
        personality = self._analyze_personality(answers)
        
        # 匹配專業
        matched_majors = self._match_majors(personality)
        
        # 生成詳細分析
        detailed_analysis = self._generate_detailed_analysis(personality, matched_majors)
        
        # 清理分析報告中的表情符號和特殊符號
        cleaned_analysis = TextCleaner.clean_for_app(detailed_analysis)
        
        return {
            "personality": self._personality_to_dict(personality),
            "matched_majors": [self._major_match_to_dict(m) for m in matched_majors],
            "detailed_analysis": cleaned_analysis
        }
    
    def _analyze_personality(self, answers: Dict[str, Any]) -> PersonalityProfile:
        """分析人格類型"""
        # 計算各維度分數
        dimensions = {
            "EI": self._calculate_dimension_score(answers, "extraversion"),
            "SN": self._calculate_dimension_score(answers, "sensing"),
            "TF": self._calculate_dimension_score(answers, "thinking"),
            "JP": self._calculate_dimension_score(answers, "judging")
        }
        
        # 確定學術偏好
        academic_preference = self._determine_academic_preference(answers)
        
        # 確定職業興趣
        career_interest = self._determine_career_interest(answers)
        
        # 生成MBTI代碼
        code = ""
        code += "E" if dimensions["EI"] > 50 else "I"
        code += "N" if dimensions["SN"] > 50 else "S"
        code += "T" if dimensions["TF"] > 50 else "F"
        code += "J" if dimensions["JP"] > 50 else "P"
        
        # 獲取人格數據
        personality_info = self.personality_data.get(code, {})
        
        # 確定學習風格
        learning_style = self._determine_learning_style(code)
        
        return PersonalityProfile(
            code=code,
            name=personality_info.get("name", "綜合型"),
            description=personality_info.get("description", "您具有綜合性的人格特質"),
            dimensions=dimensions,
            academic_preference=academic_preference,
            career_interest=career_interest,
            strengths=personality_info.get("strengths", ["適應力強", "學習能力佳"]),
            learning_style=learning_style
        )
    
    def _calculate_dimension_score(self, answers: Dict[str, Any], dimension: str) -> int:
        """計算維度分數"""
        relevant_questions = [q for q in self.questions if q.dimension == dimension]
        if not relevant_questions:
            return 50
        
        total_score = 0
        count = 0
        
        for question in relevant_questions:
            answer = answers.get(question.id)
            if answer and answer != "跳過":
                # 找到對應選項的分數
                for option in question.options:
                    if option.value == answer:
                        total_score += option.score
                        count += 1
                        break
        
        return total_score // count if count > 0 else 50
    
    def _determine_academic_preference(self, answers: Dict[str, Any]) -> str:
        """確定學術偏好"""
        tme_subjects = answers.get("tme_subjects", [])
        if isinstance(tme_subjects, str):
            tme_subjects = [tme_subjects]
        
        preferences = {}
        
        for subject in tme_subjects:
            if subject == "economics":
                preferences["商科"] = preferences.get("商科", 0) + 30
            elif subject == "english":
                preferences["語言"] = preferences.get("語言", 0) + 30
                preferences["國際化"] = preferences.get("國際化", 0) + 20
            elif subject == "math":
                preferences["理工"] = preferences.get("理工", 0) + 30
                preferences["科技"] = preferences.get("科技", 0) + 20
            elif subject == "chinese":
                preferences["人文"] = preferences.get("人文", 0) + 30
            elif subject == "it":
                preferences["科技"] = preferences.get("科技", 0) + 40
        
        if not preferences:
            return "綜合"
        
        return max(preferences.items(), key=lambda x: x[1])[0]
    
    def _determine_career_interest(self, answers: Dict[str, Any]) -> str:
        """確定職業興趣"""
        career_answer = answers.get("career_interest", "")
        
        career_mapping = {
            "tourism": "旅遊酒店業",
            "finance": "金融業",
            "technology": "科技業",
            "education": "教育業",
            "healthcare": "醫療健康",
            "arts": "藝術設計",
            "law": "法律公職",
            "exploring": "未確定"
        }
        
        return career_mapping.get(career_answer, "未確定")
    
    def _determine_learning_style(self, code: str) -> str:
        """確定學習風格"""
        if "E" in code and "S" in code:
            return "實踐導向"
        elif "E" in code and "N" in code:
            return "互動探索"
        elif "I" in code and "S" in code:
            return "系統學習"
        elif "I" in code and "N" in code:
            return "理論研究"
        else:
            return "混合"
    
    def _match_majors(self, personality: PersonalityProfile) -> List[MajorMatch]:
        """匹配專業"""
        matches = []
        
        for major in self.major_database:
            match_score = self._calculate_match_score(personality, major)
            if match_score >= 60:  # 只返回60%以上的匹配
                matches.append(MajorMatch(
                    major=major,
                    match_score=match_score,
                    match_reasons=self._generate_match_reasons(personality, major)
                ))
        
        # 按匹配度排序，取前5個
        matches.sort(key=lambda x: x.match_score, reverse=True)
        return matches[:5]
    
    def _calculate_match_score(self, personality: PersonalityProfile, major: Major) -> int:
        """計算匹配分數"""
        score = 0
        
        # 人格代碼匹配 (30分)
        if personality.code in major.suitable_personalities:
            score += 30
        elif any(p[:2] == personality.code[:2] for p in major.suitable_personalities):
            score += 15
        
        # 學術偏好匹配 (25分)
        if major.academic_area == personality.academic_preference:
            score += 25
        elif personality.academic_preference in major.related_areas:
            score += 15
        
        # 職業興趣匹配 (25分)
        if personality.career_interest in major.career_fields:
            score += 25
        
        # 學習風格匹配 (20分)
        if major.learning_style == personality.learning_style:
            score += 20
        elif major.learning_style == "混合":
            score += 10
        
        return score
    
    def _generate_match_reasons(self, personality: PersonalityProfile, major: Major) -> List[str]:
        """生成匹配原因"""
        reasons = []
        
        if personality.code in major.suitable_personalities:
            reasons.append(f"您的{personality.name}人格特質非常適合這個專業")
        
        if major.academic_area == personality.academic_preference:
            reasons.append(f"與您的{personality.academic_preference}學術偏好高度吻合")
        
        if personality.career_interest in major.career_fields:
            reasons.append(f"直接對接您感興趣的{personality.career_interest}")
        
        for strength in personality.strengths:
            if strength in major.required_skills:
                reasons.append(f"您的{strength}優勢在這裡能充分發揮")
        
        return reasons
    
    def _generate_detailed_analysis(self, personality: PersonalityProfile, matches: List[MajorMatch]) -> str:
        """生成詳細分析報告"""
        lines = []
        lines.append("=== 您的升學人格分析報告 ===\n")
        
        lines.append(f"【人格類型】{personality.name} ({personality.code})")
        lines.append(personality.description)
        lines.append("")
        
        lines.append("【性格維度】")
        for dim, score in personality.dimensions.items():
            if dim == "EI":
                label = f"外向型 (E): {score}%" if score > 50 else f"內向型 (I): {100-score}%"
            elif dim == "SN":
                label = f"直覺型 (N): {score}%" if score > 50 else f"實感型 (S): {100-score}%"
            elif dim == "TF":
                label = f"思考型 (T): {score}%" if score > 50 else f"情感型 (F): {100-score}%"
            elif dim == "JP":
                label = f"判斷型 (J): {score}%" if score > 50 else f"感知型 (P): {100-score}%"
            else:
                label = f"{dim}: {score}%"
            lines.append(f"  • {label}")
        lines.append("")
        
        lines.append(f"【學術偏好】{personality.academic_preference}")
        lines.append(f"【職業興趣】{personality.career_interest}")
        lines.append(f"【學習風格】{personality.learning_style}")
        lines.append("")
        
        lines.append("【您的優勢】")
        for strength in personality.strengths:
            lines.append(f"  • {strength}")
        lines.append("")
        
        lines.append("【為您推薦的升學專業】")
        for i, match in enumerate(matches):
            lines.append(f"\n{i+1}. {match.major.name} - {match.major.university}")
            lines.append(f"   匹配度: {match.match_score}%")
            lines.append("   匹配原因:")
            for reason in match.match_reasons:
                lines.append(f"     • {reason}")
            lines.append(f"   升學途徑: {match.major.admission_path}")
            lines.append(f"   就業前景: {match.major.career_prospect}")
        
        return "\n".join(lines)
    
    def _get_question_data(self, index: int) -> Dict[str, Any]:
        """獲取問題數據"""
        question = self.questions[index]
        return {
            "id": question.id,
            "title": question.title,
            "text": question.text,
            "type": question.type.value,
            "options": [
                {"text": opt.text, "value": opt.value}
                for opt in question.options
            ],
            "order": question.order
        }
    
    def _personality_to_dict(self, personality: PersonalityProfile) -> Dict[str, Any]:
        """將人格檔案轉為字典（清理文本字段）"""
        return {
            "code": personality.code,
            "name": TextCleaner.clean_for_app(personality.name),
            "description": TextCleaner.clean_for_app(personality.description),
            "dimensions": personality.dimensions,
            "academic_preference": TextCleaner.clean_for_app(personality.academic_preference),
            "career_interest": TextCleaner.clean_for_app(personality.career_interest),
            "strengths": [TextCleaner.clean_for_app(s) for s in personality.strengths],
            "learning_style": TextCleaner.clean_for_app(personality.learning_style)
        }
    
    def _major_match_to_dict(self, match: MajorMatch) -> Dict[str, Any]:
        """將專業匹配轉為字典（清理文本字段）"""
        return {
            "major": {
                "name": TextCleaner.clean_for_app(match.major.name),
                "university": TextCleaner.clean_for_app(match.major.university),
                "academic_area": TextCleaner.clean_for_app(match.major.academic_area),
                "career_fields": [TextCleaner.clean_for_app(f) for f in match.major.career_fields],
                "admission_path": TextCleaner.clean_for_app(match.major.admission_path),
                "career_prospect": TextCleaner.clean_for_app(match.major.career_prospect),
                "enrollment_data": TextCleaner.clean_for_app(match.major.enrollment_data)
            },
            "match_score": match.match_score,
            "match_reasons": [TextCleaner.clean_for_app(r) for r in match.match_reasons]
        }
    
    def _init_questions(self) -> List[Question]:
        """初始化問題列表"""
        return [
            Question(
                id="background",
                title="第1題：您的基本情況",
                text="您目前的學習階段是？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("高一", "high1"),
                    Option("高二", "high2"),
                    Option("高三", "high3")
                ],
                dimension="background",
                order=1
            ),
            
            Question(
                id="tme_subjects",
                title="第2題：學術興趣",
                text="您的TME選修科目是？（可多選）",
                type=QuestionType.MULTIPLE_CHOICE,
                options=[
                    Option("經濟", "economics"),
                    Option("英文", "english"),
                    Option("數學", "math"),
                    Option("中文", "chinese"),
                    Option("資訊科技", "it"),
                    Option("其他", "other")
                ],
                dimension="academic",
                order=2
            ),
            
            Question(
                id="extraversion_1",
                title="第3題：社交偏好",
                text="在小組合作學習中，您通常扮演什麼角色？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("積極主導討論，喜歡表達想法", "leader", 100),
                    Option("參與討論，會分享自己的看法", "participant", 75),
                    Option("傾向聆聽，偶爾發表意見", "listener", 25),
                    Option("更喜歡獨立完成分配的任務", "solo", 0)
                ],
                dimension="extraversion",
                order=3
            ),
            
            Question(
                id="sensing_1",
                title="第4題：學習偏好",
                text="學習新知識時，您更偏好哪種方式？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("從基礎概念開始，循序漸進", "step_by_step", 0),
                    Option("先了解整體框架，再深入細節", "big_picture", 100),
                    Option("通過實際案例和練習來學習", "practical", 25),
                    Option("混合使用多種方法", "mixed", 50)
                ],
                dimension="sensing",
                order=4
            ),
            
            Question(
                id="thinking_1",
                title="第5題：決策風格",
                text="選擇升學專業時，您會更看重？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("就業前景和薪資水平", "logical", 100),
                    Option("個人興趣和熱情", "feeling", 0),
                    Option("家人和朋友的建議", "social", 25),
                    Option("專業的社會影響力", "impact", 50)
                ],
                dimension="thinking",
                order=5
            ),
            
            Question(
                id="judging_1",
                title="第6題：時間管理",
                text="面對考試或作業截止日期，您通常？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("提前規劃，按計劃完成", "planner", 100),
                    Option("有大概安排，但會調整", "flexible", 75),
                    Option("接近期限才開始準備", "spontaneous", 25),
                    Option("在壓力下效率最高", "last_minute", 0)
                ],
                dimension="judging",
                order=6
            ),
            
            Question(
                id="career_interest",
                title="第7題：職業興趣",
                text="您對哪個領域最感興趣？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("旅遊酒店管理", "tourism"),
                    Option("金融投資銀行", "finance"),
                    Option("科技程式開發", "technology"),
                    Option("教育培訓", "education"),
                    Option("醫療健康", "healthcare"),
                    Option("藝術設計", "arts"),
                    Option("法律公職", "law"),
                    Option("還在探索中", "exploring")
                ],
                dimension="career",
                order=7
            ),
            
            Question(
                id="location_preference",
                title="第8題：升學地點",
                text="您希望在哪裡升學？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("澳門本地（熟悉環境、成本低）", "macau"),
                    Option("內地（更大平台、名校資源）", "mainland"),
                    Option("海外（國際視野、語言環境）", "overseas"),
                    Option("都可以考慮", "flexible")
                ],
                dimension="location",
                order=8
            ),
            
            Question(
                id="stress_handling",
                title="第9題：壓力應對",
                text="面對學業壓力，您通常如何應對？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("制定計劃，逐步解決", "systematic", 100),
                    Option("找朋友傾訴，尋求支持", "social", 50),
                    Option("運動放鬆，調整心態", "active", 75),
                    Option("獨處思考，自我調節", "reflective", 25)
                ],
                dimension="judging",
                order=9
            ),
            
            Question(
                id="extracurricular",
                title="第10題：課外興趣",
                text="您最喜歡的課外活動類型是？",
                type=QuestionType.SINGLE_CHOICE,
                options=[
                    Option("團隊運動競賽", "team_sports", 100),
                    Option("社團組織活動", "clubs", 75),
                    Option("閱讀研究學習", "study", 0),
                    Option("藝術創作表演", "arts", 50)
                ],
                dimension="extraversion",
                order=10
            )
        ]
    
    def _init_major_database(self) -> List[Major]:
        """初始化專業數據庫"""
        return [
            Major(
                name="國際整合工商管理",
                university="澳門大學",
                academic_area="商科",
                related_areas=["經濟", "管理"],
                career_fields=["金融業", "商業管理"],
                suitable_personalities=["ENTJ", "ESTJ", "ENTP", "INTJ"],
                required_skills=["領導力", "分析能力", "組織協調", "戰略思維"],
                learning_style="混合",
                admission_path="JAE聯招（競爭激烈）/ 保送 / 本地申請",
                career_prospect="澳門金融業、跨國企業管理層",
                enrollment_data="2025年聯招商業行政法律錄取1人"
            ),
            
            Major(
                name="酒店管理",
                university="澳門旅遊學院",
                academic_area="旅遊管理",
                related_areas=["服務業", "商科"],
                career_fields=["旅遊酒店業"],
                suitable_personalities=["ESFJ", "ESFP", "ENFJ", "ESTP"],
                required_skills=["溝通能力", "服務精神", "組織力", "社交能力"],
                learning_style="實踐導向",
                admission_path="本地申請（升學率95.7%）",
                career_prospect="五星級酒店管理、會展業、旅遊規劃",
                enrollment_data="升學率94.7%，就業率高"
            ),
            
            Major(
                name="電腦科學",
                university="澳門科技大學",
                academic_area="科技",
                related_areas=["理工", "數學"],
                career_fields=["科技業"],
                suitable_personalities=["INTJ", "INTP", "ISTJ", "ISTP"],
                required_skills=["邏輯思維", "分析能力", "技術能力", "專注力"],
                learning_style="系統學習",
                admission_path="保送（2024年電子信息類錄取多）/ 本地申請",
                career_prospect="軟件開發、數據分析、AI研發",
                enrollment_data="2024年保送電子信息類錄取量大"
            ),
            
            Major(
                name="傳播學",
                university="澳門大學",
                academic_area="語言",
                related_areas=["人文", "國際化"],
                career_fields=["媒體業", "公關業"],
                suitable_personalities=["ENFP", "ENTP", "ENFJ", "ESFP"],
                required_skills=["溝通能力", "創造力", "表現力", "適應性"],
                learning_style="互動探索",
                admission_path="2025聯招藝術與人文（錄取3人）/ 本地申請",
                career_prospect="媒體編輯、公關經理、內容創作",
                enrollment_data="2025年聯招藝術與人文錄取3人"
            ),
            
            Major(
                name="金融學",
                university="澳門大學",
                academic_area="商科",
                related_areas=["經濟", "數學"],
                career_fields=["金融業", "銀行業"],
                suitable_personalities=["ENTJ", "INTJ", "ESTJ", "ISTJ"],
                required_skills=["分析能力", "邏輯思維", "決策能力", "數學能力"],
                learning_style="系統學習",
                admission_path="2025聯招商業行政法律（錄取1人，競爭極激烈）",
                career_prospect="投資銀行、證券業、金融分析師",
                enrollment_data="2025年聯招商業行政法律錄取1人"
            ),
            
            Major(
                name="中醫學",
                university="北京中醫藥大學",
                academic_area="醫療健康",
                related_areas=["生物", "化學"],
                career_fields=["醫療健康"],
                suitable_personalities=["ISFJ", "INFJ", "ISTJ", "INFP"],
                required_skills=["細心", "同理心", "記憶力", "責任感"],
                learning_style="系統學習",
                admission_path="保送（2024年錄取20人）",
                career_prospect="中醫師、養生顧問、醫療研究",
                enrollment_data="2024年保送錄取20人"
            ),
            
            Major(
                name="經濟學",
                university="中國人民大學",
                academic_area="商科",
                related_areas=["數學", "社會科學"],
                career_fields=["金融業", "政策研究"],
                suitable_personalities=["INTJ", "ENTJ", "INTP", "ENTP"],
                required_skills=["分析能力", "邏輯思維", "數學能力", "研究能力"],
                learning_style="理論研究",
                admission_path="保送（2024年經濟類錄取20人）",
                career_prospect="經濟分析師、政策研究員、金融機構",
                enrollment_data="2024年保送經濟類錄取20人"
            ),
            
            Major(
                name="工程學",
                university="清華大學",
                academic_area="理工",
                related_areas=["數學", "科技"],
                career_fields=["科技業", "製造業"],
                suitable_personalities=["INTJ", "ISTJ", "ISTP", "INTP"],
                required_skills=["邏輯思維", "技術能力", "解決問題", "創新力"],
                learning_style="系統學習",
                admission_path="保送（2024年工科試驗班錄取21人）",
                career_prospect="工程師、技術研發、項目管理",
                enrollment_data="2024年保送工科試驗班錄取21人"
            ),
            
            Major(
                name="設計藝術",
                university="北京服裝學院",
                academic_area="藝術設計",
                related_areas=["創意", "美學"],
                career_fields=["藝術設計", "時尚業"],
                suitable_personalities=["ISFP", "INFP", "ENFP", "ESFP"],
                required_skills=["創造力", "藝術感", "審美能力", "表現力"],
                learning_style="實踐導向",
                admission_path="保送（2024年錄取10人）",
                career_prospect="服裝設計師、視覺設計師、品牌策劃",
                enrollment_data="2024年保送錄取10人"
            ),
            
            Major(
                name="護理學",
                university="南京醫科大學",
                academic_area="醫療健康",
                related_areas=["生物", "關懷服務"],
                career_fields=["醫療健康"],
                suitable_personalities=["ISFJ", "ESFJ", "INFJ", "ENFJ"],
                required_skills=["同理心", "責任感", "細心", "服務精神"],
                learning_style="實踐導向",
                admission_path="保送（2024年錄取15人）/ 2025聯招衛生福利（錄取1人）",
                career_prospect="註冊護士、護理管理、醫療顧問",
                enrollment_data="2024年保送錄取15人，2025聯招衛生福利錄取1人"
            )
        ]
    
    def _init_personality_data(self) -> Dict[str, Dict]:
        """初始化人格數據"""
        return {
            "ENTJ": {
                "name": "指揮官",
                "description": "天生的領導者，善於規劃和組織，適合商業管理類專業",
                "strengths": ["領導力", "戰略思維", "決策能力", "組織協調"]
            },
            "ENTP": {
                "name": "辯論家",
                "description": "創新思維者，喜歡挑戰和辯論，適合法律、科技創新專業",
                "strengths": ["創新思維", "邏輯分析", "辯論能力", "適應力強"]
            },
            "ENFJ": {
                "name": "教育家",
                "description": "富有同理心的領導者，適合教育、心理諮詢專業",
                "strengths": ["同理心", "溝通能力", "影響力", "組織能力"]
            },
            "ENFP": {
                "name": "倡導者",
                "description": "充滿熱情的創意者，適合傳媒、藝術、人文專業",
                "strengths": ["創造力", "熱情", "溝通力", "適應性"]
            },
            "ESTJ": {
                "name": "執行者",
                "description": "務實的執行者，適合工商管理、會計金融專業",
                "strengths": ["執行力", "責任感", "組織能力", "務實"]
            },
            "ESTP": {
                "name": "企業家",
                "description": "行動派創業者，適合酒店管理、旅遊業專業",
                "strengths": ["行動力", "應變能力", "實踐能力", "社交能力"]
            },
            "ESFJ": {
                "name": "執政官",
                "description": "關懷他人的組織者，適合護理、社會工作專業",
                "strengths": ["同理心", "責任感", "組織力", "服務精神"]
            },
            "ESFP": {
                "name": "表演者",
                "description": "熱情的表演者，適合表演藝術、旅遊服務專業",
                "strengths": ["熱情", "表現力", "社交能力", "靈活性"]
            },
            "INTJ": {
                "name": "建築師",
                "description": "戰略規劃者，適合工程、資訊科技、研究專業",
                "strengths": ["戰略思維", "獨立性", "分析能力", "創新力"]
            },
            "INTP": {
                "name": "邏輯學家",
                "description": "理性分析者，適合科學研究、數學、電腦科學專業",
                "strengths": ["邏輯思維", "分析力", "創新性", "專注力"]
            },
            "INFJ": {
                "name": "提倡者",
                "description": "理想主義者，適合心理學、社會學、文學專業",
                "strengths": ["洞察力", "同理心", "創造力", "理想主義"]
            },
            "INFP": {
                "name": "調停者",
                "description": "創意寫作者，適合文學、藝術、心理諮詢專業",
                "strengths": ["創造力", "同理心", "適應性", "理想主義"]
            },
            "ISTJ": {
                "name": "物流師",
                "description": "可靠的傳統主義者，適合會計、法律、工程專業",
                "strengths": ["可靠性", "細節關注", "責任感", "組織力"]
            },
            "ISTP": {
                "name": "鑑賞家",
                "description": "靈活的技術專家，適合工程、資訊科技專業",
                "strengths": ["技術能力", "解決問題", "靈活性", "冷靜"]
            },
            "ISFJ": {
                "name": "守衛者",
                "description": "細心的守護者，適合護理、教育、行政管理專業",
                "strengths": ["責任感", "細心", "可靠性", "服務精神"]
            },
            "ISFP": {
                "name": "探險家",
                "description": "藝術家氣質，適合設計、藝術、廚藝專業",
                "strengths": ["藝術感", "靈活性", "同理心", "創造力"]
            }
        }


# 測試代碼
if __name__ == "__main__":
    quiz = PersonalityQuizSystem()
    
    # 開始測試
    user_id = "test_user"
    result = quiz.start_quiz(user_id)
    print("開始測試:", result["message"])
    print(f"總共 {result['total_questions']} 題")
    print()
    
    # 模擬回答所有問題
    test_answers = {
        "background": "high3",
        "tme_subjects": ["economics", "english"],
        "extraversion_1": "participant",
        "sensing_1": "big_picture",
        "thinking_1": "logical",
        "judging_1": "planner",
        "career_interest": "finance",
        "location_preference": "macau",
        "stress_handling": "systematic",
        "extracurricular": "clubs"
    }
    
    for question in quiz.questions:
        answer = test_answers.get(question.id, question.options[0].value)
        result = quiz.answer_question(user_id, question.id, answer)
        
        if result["completed"]:
            print("\n測試完成！")
            print("\n" + result["result"]["detailed_analysis"])
            print("\n最佳匹配專業:")
            for i, match in enumerate(result["result"]["matched_majors"][:3]):
                print(f"\n{i+1}. {match['major']['name']}")
                print(f"   匹配度: {match['match_score']}%")
                print(f"   原因: {', '.join(match['match_reasons'][:2])}")
        else:
            next_q = result["next_question"]
            print(f"回答完成: {next_q['title']}")


