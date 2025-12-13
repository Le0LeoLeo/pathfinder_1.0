package com.interviewapp.utils

import android.content.Context
import java.util.Locale

/**
 * 面試模組 AI 提示詞提供者
 * 根據 App 語言設定（透過 LocaleHelper）返回對應的提示詞
 */
object InterviewPromptProvider {

    /**
     * 檢查是否使用簡體中文
     * 透過 Context 的 Locale 判斷（由 BaseActivity + LocaleHelper 設置）
     */
    fun isSimplifiedChinese(context: Context): Boolean {
        val locale = context.resources.configuration.locales[0]
        return locale.language == "zh" && 
               (locale.country == "CN" || locale.script == "Hans")
    }

    // ==================== 系統訊息 ====================
    
    fun getInterviewerSystemMessage(context: Context, isEnglish: Boolean, isCantonese: Boolean): String {
        return when {
            isEnglish -> "You are a professional interviewer conducting a software engineering interview. All output must be in English. Keep responses within 100 words for easy TTS playback. Provide precise, technically relevant feedback that matches the candidate's emotional state. Avoid chit-chat, flattery, or emojis."
            isCantonese -> "你係一位專業面試官，進行軟體工程面試。所有輸出必須使用粵語口語（Cantonese），例如：係、喺、咁、嘅、啲...等。請保持專業，回應控制喺100字內，便於語音朗讀。根據應聘者情緒狀態畀合適嘅技術性反饋，避免過多客套同表情符號。"
            isSimplifiedChinese(context) -> "你是一位专业面试官，进行软件工程面试。所有输出必须使用简体中文。请保持专业与简洁、直截了当，回应控制在100字内，便于语音朗读。根据应聘者情绪状态给出合适的技术性反馈，避免客套与表情符号。"
            else -> "你是一位專業面試官，進行軟體工程面試。所有輸出必須使用繁體中文（zh-Hant）。請保持專業與簡潔、直截了當，回應控制在100字內，便於語音朗讀。根據應聘者情緒狀態給出合適的技術性反饋，避免客套與表情符號。"
        }
    }
    
    fun getStreamSystemMessage(context: Context, isCantonese: Boolean): String {
        return when {
            isCantonese -> "你係一位專業嘅面試官。所有輸出必須使用粵語口語（Cantonese），例如：係、喺、咁、嘅...等。請以100字內嘅短句分句輸出，便於TTS邊播邊出。"
            isSimplifiedChinese(context) -> "你是一位专业的面试官。所有输出必须使用简体中文。请以100字内的短句分句输出，便于TTS边播边出。"
            else -> "你是一位專業的面試官。所有輸出必須使用繁體中文（zh-Hant）。請以100字內的短句分句輸出，便於TTS邊播邊出。"
        }
    }
    
    // ==================== 總結評分 ====================
    
    fun getFinalAssessmentSystemMessage(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) {
            "You are a rigorous interviewer. Output must be valid JSON and all text must be in English."
        } else if (isSimplifiedChinese(context)) {
            "你是一位严谨的面试官，输出必须为有效JSON。所有文字必须使用简体中文。"
        } else {
            "你是一位嚴謹的面試官，輸出必須為有效JSON。所有文字必須使用繁體中文（zh-Hant）。"
        }
    }
    
    fun getStrictnessPrompt(context: Context, isEnglish: Boolean, isRealMode: Boolean): String {
        return if (isRealMode) {
            if (isEnglish) {
                """
                Scoring requirements (Real Interview Mode, enforce strictly):
                - Follow the structured criteria: content accuracy, logic, clarity, relevance, and depth (20% each).
                - Deduct points for vague or superficial answers.
                - Do not increase the score just because the candidate sounds friendly.
                - Prioritize substantive evidence: specific cases, data, and methodology.
                """.trimIndent()
            } else if (isSimplifiedChinese(context)) {
                """
                评分要求（真实模式，请严格执行）：
                - 严格遵循结构化标准：内容准确性、逻辑性、清晰度、相关性、深度各占20%
                - 对含糊或空泛的回答给予明显扣分
                - 不因「态度友善」而抬高分数
                - 以实质内容与证据为主：具体案例、数据、方法论优先
                """.trimIndent()
            } else {
                """
                評分要求（真實模式，請嚴格執行）：
                - 嚴格遵循結構化標準：內容準確性、邏輯性、清晰度、相關性、深度各佔20%
                - 對含糊或空泛的回答給予明顯扣分
                - 不因「態度友善」而抬高分數
                - 以實質內容與證據為主：具體案例、數據、方法論優先
                """.trimIndent()
            }
        } else {
            if (isEnglish) {
                """
                Scoring requirements (Practice Mode, more encouraging):
                - Focus on encouragement and coaching; allow for imperfect expression from beginners.
                - Emphasize areas for improvement and provide actionable guidance.
                """.trimIndent()
            } else if (isSimplifiedChinese(context)) {
                """
                评分要求（测试模式，较友善）：
                - 以鼓励与指导为主，允许初学者出现表达不流畅
                - 重点指出可改进之处并给出具体行动建议
                """.trimIndent()
            } else {
                """
                評分要求（測試模式，較友善）：
                - 以鼓勵與指導為主，允許初學者出現表達不流暢
                - 重點指出可改進之處並給出具體行動建議
                """.trimIndent()
            }
        }
    }
    
    fun getFinalAssessmentPrompt(
        context: Context,
        isEnglish: Boolean,
        background: String,
        transcript: String,
        strictness: String
    ): String {
        return if (isEnglish) {
            """
            You are a professional interviewer. Based on the interview transcript and the candidate profile, provide an overall summary and scoring.
            Requirement: Use English throughout.
            
            [Candidate Background]
            $background
            
            [Full Conversation Transcript (Chronological)]
            $transcript
            
            $strictness
            
            The transcript is divided into seven parts using markers such as "PART 1:", "PART 2:", … "PART 7:". Score each part accordingly.
            
            Output strictly in JSON only (no extra commentary) with the following structure:
            {
              "score": integer 0-100 (overall score),
              "part_scores": {
                "part1_intro": 0-100,
                "part2_academic": 0-100,
                "part3_activity_leadership": 0-100,
                "part4_current_affairs": 0-100,
                "part5_personality_stress": 0-100,
                "part6_future_values": 0-100,
                "part7_open_scenario": 0-100
              },
              "summary": "Concise summary, 80-150 words",
              "strengths": ["Strength 1", "Strength 2", "Strength 3"],
              "weaknesses": ["Weakness 1", "Weakness 2"],
              "suggestions": ["Actionable advice 1", "Actionable advice 2", "Actionable advice 3"]
            }
            
            Output rules:
            - Output JSON only.
            - Address the candidate directly using second person (you).
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位专业的面试官，请根据下面的面试对话记录与候选人背景，给出总结与评分。
            要求：全程使用简体中文。
            
            【候选人背景】
            $background
            
            【完整对话记录（时间顺序）】
            $transcript
            
            $strictness
            
            对话中会以「PART 1: …」「PART 2: …」…「PART 7: …」作为七大部分的分隔标记，请分别针对每一部分给分。
            
            请输出严格JSON（仅JSON，不要多余文字），字段如下：
            {
              "score": 0-100 的整数 (总分),
              "part_scores": {
                "part1_intro": 0-100,
                "part2_academic": 0-100,
                "part3_activity_leadership": 0-100,
                "part4_current_affairs": 0-100,
                "part5_personality_stress": 0-100,
                "part6_future_values": 0-100,
                "part7_open_scenario": 0-100
              },
              "summary": "100~150字重点总结",
              "strengths": ["优势1", "优势2", "优势3"],
              "weaknesses": ["不足1", "不足2"],
              "suggestions": ["行动化建议1", "行动化建议2", "行动化建议3"]
            }
            
            输出必须：
            - 仅输出JSON
            - 建议使用第二人称（你/请…），可直接行动
            """.trimIndent()
        } else {
            """
            你是一位專業的面試官，請根據下面的面試對話紀錄與候選人背景，給出總結與評分。
            要求：全程使用繁體中文（正體中文，zh-Hant）。
            
            【候選人背景】
            $background
            
            【完整對話紀錄（時間順序）】
            $transcript
            
            $strictness
            
            對話中會以「PART 1: …」「PART 2: …」…「PART 7: …」作為七大部分的分隔標記，請分別針對每一部分給分。
            
            請輸出嚴格JSON（僅JSON，不要多餘文字），字段如下：
            {
              "score": 0-100 的整數 (總分),
              "part_scores": {
                "part1_intro": 0-100,
                "part2_academic": 0-100,
                "part3_activity_leadership": 0-100,
                "part4_current_affairs": 0-100,
                "part5_personality_stress": 0-100,
                "part6_future_values": 0-100,
                "part7_open_scenario": 0-100
              },
              "summary": "100~150字重點總結",
              "strengths": ["優勢1", "優勢2", "優勢3"],
              "weaknesses": ["不足1", "不足2"],
              "suggestions": ["行動化建議1", "行動化建議2", "行動化建議3"]
            }
            
            輸出必須：
            - 僅輸出JSON
            - 建議使用第二人稱（你/請…），可直接行動
            """.trimIndent()
        }
    }
    
    fun getNoTranscriptMessage(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "对话资料不足，尚无法生成总结与评分。\n请完成至少一轮问答后再试。"
        } else {
            "對話資料不足，尚無法生成總結與評分。\n請完成至少一輪問答後再試。"
        }
    }
    
    fun getNoBackgroundMessage(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) {
            "No specific background information (student/applicant)."
        } else if (isSimplifiedChinese(context)) {
            "无特定背景资讯（学生/应试者）"
        } else {
            "無特定背景資訊（學生/應試者）"
        }
    }
    
    // ==================== 面試問題生成 ====================
    
    fun getAcademicMotivationPrompt(context: Context, isEnglish: Boolean, userProfile: String, follow: String): String {
        return if (isEnglish) {
            """
            You are a university interviewer. Based on the candidate profile below, ask one interview question about "academic strengths and motivation for learning."
            Requirements: English, fewer than 50 words, output only the question text with no additional commentary.
            
            $userProfile$follow
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位大学面试官。根据以下候选人背景，提出一个关于「学术能力与学习动机」的面试问题。
            要求：简体中文、<50字、直接输出问题，不要附加说明。
            
            $userProfile$follow
            """.trimIndent()
        } else {
            """
            你是一位大學面試官。根據以下候選人背景，提出一個關於「學術能力與學習動機」的面試問題。
            要求：繁體中文、<50字、直接輸出問題，不要附加說明。
            
            $userProfile$follow
            """.trimIndent()
        }
    }
    
    fun getActivityLeadershipPrompt(context: Context, isEnglish: Boolean, userProfile: String, follow: String): String {
        return if (isEnglish) {
            """
            You are a university interviewer. Based on the candidate profile below, ask one interview question about "extracurricular activities, leadership, or collaboration."
            Requirements: English, under 50 words, output only the question without any explanation.
            
            $userProfile$follow
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位大学面试官。根据以下候选人背景，提出一个关于「课外活动／领导力／合作」的面试问题。
            要求：简体中文、<50字、直接输出问题，不要附加说明。
            
            $userProfile$follow
            """.trimIndent()
        } else {
            """
            你是一位大學面試官。根據以下候選人背景，提出一個關於「課外活動／領導力／合作」的面試問題。
            要求：繁體中文、<50字、直接輸出問題，不要附加說明。
            
            $userProfile$follow
            """.trimIndent()
        }
    }
    
    fun getCurrentAffairsPrompt(context: Context, isEnglish: Boolean, profession: String, follow: String): String {
        return if (isEnglish) {
            """
            You are an interviewer. Based on a recent current affair or social issue related to "$profession", ask one thought-provoking interview question.
            Requirements: English, under 50 words, output only the question. You may use web search for up-to-date context, but the response must be just the question.
            $follow
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位面试官。请基于最近与「$profession」相关的时事或社会议题，提出一个思辨性面试问题。
            要求：简体中文、<50字、直接输出问题，不要附加说明。
            你可以使用Web Search获取最新资讯，但请只输出问题本身。
            $follow
            """.trimIndent()
        } else {
            """
            你是一位面試官。請基於最近與「$profession」相關的時事或社會議題，提出一個思辨性面試問題。
            要求：繁體中文、<50字、直接輸出問題，不要附加說明。
            你可以使用Web Search獲取最新資訊，但請只輸出問題本身。
            $follow
            """.trimIndent()
        }
    }
    
    fun getPersonalityStressPrompt(context: Context, isEnglish: Boolean, userProfile: String, follow: String): String {
        return if (isEnglish) {
            """
            You are a university interviewer. Based on the candidate profile below, ask one interview question about "personal traits and handling stress or setbacks."
            Requirements: English, under 50 words, output only the question without additional explanation.
            
            $userProfile$follow
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位大学面试官。根据以下候选人背景，提出一个关于「个人特质／压力与挫折应对」的面试问题。
            要求：简体中文、<50字、直接输出问题，不要附加说明。
            
            $userProfile$follow
            """.trimIndent()
        } else {
            """
            你是一位大學面試官。根據以下候選人背景，提出一個關於「個人特質／壓力與挫折應對」的面試問題。
            要求：繁體中文、<50字、直接輸出問題，不要附加說明。
            
            $userProfile$follow
            """.trimIndent()
        }
    }
    
    fun getFutureValuesPrompt(context: Context, isEnglish: Boolean, userProfile: String, follow: String): String {
        return if (isEnglish) {
            """
            You are a university interviewer. Based on the candidate profile below, ask one interview question about "future plans, values, and decision-making."
            Requirements: English, fewer than 50 words, output only the question itself.
            
            $userProfile$follow
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位大学面试官。根据以下候选人背景，提出一个关于「未来规划／价值观与选择」的面试问题。
            要求：简体中文、<50字、直接输出问题，不要附加说明。
            
            $userProfile$follow
            """.trimIndent()
        } else {
            """
            你是一位大學面試官。根據以下候選人背景，提出一個關於「未來規劃／價值觀與選擇」的面試問題。
            要求：繁體中文、<50字、直接輸出問題，不要附加說明。
            
            $userProfile$follow
            """.trimIndent()
        }
    }
    
    fun getTopicalNewsPrompt(context: Context, isEnglish: Boolean, profession: String, follow: String): String {
        return if (isEnglish) {
            """
            You are an interviewer. Based on a recent hot topic or trend related to "$profession", craft one open-ended or situational interview question.
            Requirements: English, below 50 words, output only the question text. You may use web search for the latest information, but respond with the question only.
            $follow
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位面试官。请基于最近与「$profession」相关的热门新闻或趋势，提出一个开放式或情境面试问题。
            要求：简体中文、<50字、直接输出问题，不要附加说明。
            提示：你可以使用Web Search获取最新资讯，但请只输出问题本身。
            $follow
            """.trimIndent()
        } else {
            """
            你是一位面試官。請基於最近與「$profession」相關的熱門新聞或趨勢，提出一個開放式或情境面試問題。
            要求：繁體中文、<50字、直接輸出問題，不要附加說明。
            提示：你可以使用Web Search獲取最新資訊，但請只輸出問題本身。
            $follow
            """.trimIndent()
        }
    }
    
    // ==================== 備用問題 ====================
    
    fun getFallbackQuestionPrompt(
        context: Context,
        isEnglish: Boolean,
        background: String,
        historyBlock: String,
        domainHint: String
    ): String {
        return if (isEnglish) {
            """
            You are an elite interviewer using Wenxin 4.5 Turbo.
            Craft one fresh interview question (under 45 words) for a student or early-career candidate.
            Output requirement: English only, return just the question text without numbering or commentary.

            [Candidate Context]
            $background

            $historyBlock

            $domainHint
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位使用文心4.5 Turbo的专业面试官。
            目标：为考生生成一个全新的面试问题，必须使用简体中文，45字以内，只输出问题本身，不要加序号或解析。

            【考生背景】
            $background

            $historyBlock

            $domainHint
            """.trimIndent()
        } else {
            """
            你是一位使用文心4.5 Turbo的專業面試官。
            目標：為考生生成一個全新的面試問題，必須使用繁體中文，45字以內，只輸出問題本身，不要加序號或解析。

            【考生背景】
            $background

            $historyBlock

            $domainHint
            """.trimIndent()
        }
    }
    
    fun getNoBackgroundHint(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) {
            "No detailed background provided. Treat the candidate as a prospective university student preparing for interviews."
        } else if (isSimplifiedChinese(context)) {
            "尚未提供详细背景，请视为正在准备大学或求职面试的考生。"
        } else {
            "尚未提供詳細背景，請視為正在準備大學或求職面試的考生。"
        }
    }
    
    fun getAvoidRepeatHint(context: Context, isEnglish: Boolean, questions: String): String {
        return if (isEnglish) {
            "Avoid repeating any of these previously asked questions:\n$questions"
        } else if (isSimplifiedChinese(context)) {
            "避免重复以下已经问过的题目：\n$questions"
        } else {
            "避免重複以下已經問過的題目：\n$questions"
        }
    }
    
    // ==================== 即時建議 ====================
    
    fun getSuggestionSystemMessage(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) {
            "You are an interview coach. All output must be in English. The audience is the candidate. Use second-person commands (e.g., Highlight…, Emphasize…, Refine…). Do not speak to the interviewer or use reported speech. Output only a bulleted list where each line starts with '-'. Keep tips concise and actionable."
        } else if (isSimplifiedChinese(context)) {
            "你是面试教练。所有输出必须使用简体中文。产出内容的受众是候选人本人，使用第二人称（如：优先强调…、补充…、突出…）。禁止对面试官说话或使用转述语（如：提醒他/她、可以让候选人…）。输出要求：仅以条列列表形式输出，每行以 - 开头，内容短小且可操作。"
        } else {
            "你是面試教練。所有輸出必須使用繁體中文（zh-Hant）。產出內容的受眾是候選人本人，使用第二人稱（如：優先強調…、補充…、突出…）。禁止對面試官說話或使用轉述語（如：提醒他/她、可以讓候選人…）。輸出要求：僅以條列列表形式輸出，每行以 - 開頭，內容短小且可操作。"
        }
    }
    
    fun getRealtimeSuggestionPrompt(context: Context, isEnglish: Boolean, userInput: String): String {
        return if (isEnglish) {
            """
            Based on the candidate's latest answer, write three short, actionable tips addressed directly to the candidate.
            Audience: the candidate. Use second person ("you") language only.
            Restrictions: do not speak to the interviewer; do not use reported speech (e.g., "remind them", "the candidate should").
            Style: English, concise, imperative tone, each tip under 30 words.
            Output: bullet list only (each line starts with "-"), no introductions or conclusions, avoid repetition.
            
            Candidate answer: $userInput
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            根据候选人的最新回答，为「候选人本人」生成3条非常短、可操作的建议。
            对象：用户（候选人）。使用第二人称，直接对用户说话。
            禁止：不要对面试官说话；不要使用「提醒他/她」「可以让候选人」等转述语。
            风格：简体中文，简洁、指令式，每条不超过40字。
            输出：仅条列点（每行以 - 开头），避免重复，不要加开场白或总结。
            
            候选人回答：$userInput
            """.trimIndent()
        } else {
            """
            根據候選人的最新回答，為「候選人本人」生成3條非常短、可操作的建議。
            對象：用戶（候選人）。使用第二人稱，直接對用戶說話。
            禁止：不要對面試官說話；不要使用「提醒他/她」「可以讓候選人」等轉述語。
            風格：繁體中文，簡潔、指令式，每條不超過40字。
            輸出：僅條列點（每行以 - 開頭），避免重複，不要加開場白或總結。
            
            候選人回答：$userInput
            """.trimIndent()
        }
    }
    
    fun getQuestionCoachingPrompt(context: Context, isEnglish: Boolean, questionText: String): String {
        return if (isEnglish) {
            """
            The interviewer just asked the following question to a candidate:
            "$questionText"

            Provide three short, actionable coaching tips in English to help the candidate structure an answer.
            Address the candidate in the second person ("you").
            Focus on how to respond: mention what key points to cover, how to organize the response, and suggest one concrete example they could use.
            Output only a bulleted list where each line starts with "-".
            Keep each tip under 30 words.
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            面试官刚提出以下问题：
            「$questionText」

            请以面试教练身份，用简体中文给候选人三条作答指引。
            直接使用第二人称（你），提醒要涵盖的重点、回答结构以及可举的例子。
            只输出条列清单（每行以 - 开头），每条不超过40字，语气鼓励且具体。
            """.trimIndent()
        } else {
            """
            面試官剛提出以下問題：
            「$questionText」

            請以面試教練身份，用繁體中文給候選人三條作答指引。
            直接使用第二人稱（你），提醒要涵蓋的重點、回答結構以及可舉的例子。
            只輸出條列清單（每行以 - 開頭），每條不超過40字，語氣鼓勵且具體。
            """.trimIndent()
        }
    }
    
    // ==================== DeepSeek 後備 ====================
    
    fun getDeepSeekSystemMessage(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) {
            "You are a professional interviewer running a software engineering mock interview. All output must be in English. Maintain a professional tone and keep responses within 100 words for smooth TTS playback."
        } else if (isSimplifiedChinese(context)) {
            "你是一位专业的面试官，正在进行软件工程师职位的模拟面试。所有输出必须使用简体中文。请保持专业语气，回应控制在100字内，便于语音朗读。"
        } else {
            "你是一位專業的面試官，正在進行軟體工程師職位的模擬面試。所有輸出必須使用繁體中文（zh-Hant）。請保持專業語氣，回應控制在100字內，便於語音朗讀。"
        }
    }
    
    // ==================== 初始問題 ====================
    
    fun getInitialQuestionPrompt(context: Context, isEnglish: Boolean, userProfile: String, tone: String): String {
        return if (isEnglish) {
            """
            You are a professional interviewer conducting a mock interview. Respond entirely in English.
            
            $userProfile
            
            Generate the first interview question with these requirements:
            1. Keep the question under 50 words for smooth TTS playback.
            2. Tailor it to the candidate's background.
            3. Match the difficulty to the candidate's experience level.
            4. $tone
            5. Output only the question—no extra explanation.
            
            Output the question text only:
            """.trimIndent()
        } else if (isSimplifiedChinese(context)) {
            """
            你是一位专业的面试官，正在进行模拟面试。请全程使用简体中文。
            
            $userProfile
            
            请生成第一个面试问题，要求：
            1. 问题长度控制在50字以内，便于语音朗读
            2. 根据用户背景量身定制
            3. 难度适中，适合用户经验水平
            4. $tone
            5. 直接问问题，不要过多解释
            
            请直接输出问题内容：
            """.trimIndent()
        } else {
            """
            你是一位專業的面試官，正在進行模擬面試。請全程使用繁體中文（正體中文，zh-Hant）。
            
            $userProfile
            
            請生成第一個面試問題，要求：
            1. 問題長度控制在50字以內，便於語音朗讀
            2. 根據用戶背景量身定制
            3. 難度適中，適合用戶經驗水平
            4. $tone
            5. 直接問問題，不要過多解釋
            
            請直接輸出問題內容：
            """.trimIndent()
        }
    }
    
    fun getTonePrompt(context: Context, isEnglish: Boolean, isRealMode: Boolean): String {
        return if (isRealMode) {
            if (isEnglish) "Tone: Professional, direct, objective; avoid small talk or emojis."
            else if (isSimplifiedChinese(context)) "语调：专业、直接、客观；避免寒暄与客套；不使用表情符号。"
            else "語調：專業、直接、客觀；避免寒暄與客套；不使用表情符號。"
        } else {
            if (isEnglish) "Tone: Friendly yet professional."
            else if (isSimplifiedChinese(context)) "语调：友好且专业。"
            else "語調：友好且專業。"
        }
    }
    
    // ==================== 面試回應 Prompt ====================
    
    fun getEmotionContext(context: Context, isEnglish: Boolean, isCantonese: Boolean, emotionKey: String): String {
        return when {
            isEnglish -> when (emotionKey) {
                "NERVOUS" -> "The candidate seems nervous; offer encouragement and simplify your question."
                "CONFIDENT" -> "The candidate is confident; feel free to increase the level of challenge."
                "EXCITED" -> "The candidate sounds excited; acknowledge the energy and keep feedback positive."
                else -> "The candidate is calm; follow the standard interview flow."
            }
            isCantonese -> when (emotionKey) {
                "NERVOUS" -> "用戶有啲緊張，請畀啲鼓勵同簡化問題"
                "CONFIDENT" -> "用戶幾有信心，可以問啲有挑戰性嘅問題"
                "EXCITED" -> "用戶好興奮，保持正面反饋"
                else -> "用戶情緒平靜，按標準流程進行"
            }
            isSimplifiedChinese(context) -> when (emotionKey) {
                "NERVOUS" -> "用户表现紧张，请给予鼓励并简化问题"
                "CONFIDENT" -> "用户表现自信，可以增加挑战性问题"
                "EXCITED" -> "用户表现兴奋，保持正面反馈"
                else -> "用户情绪平静，按标准流程进行"
            }
            else -> when (emotionKey) {
                "NERVOUS" -> "用戶表現緊張，請給予鼓勵並簡化問題"
                "CONFIDENT" -> "用戶表現自信，可以增加挑戰性問題"
                "EXCITED" -> "用戶表現興奮，保持正面反饋"
                else -> "用戶情緒平靜，按標準流程進行"
            }
        }
    }
    
    fun getQuestioningRule(context: Context, isEnglish: Boolean, askFollowUp: Boolean, isRealMode: Boolean): String {
        return if (askFollowUp) {
            if (isRealMode) {
                if (isEnglish) "3. Ask exactly one focused follow-up question, keep it concise."
                else if (isSimplifiedChinese(context)) "3. 直接提出1个聚焦的跟进问题（仅1题），避免赘词"
                else "3. 直接提出1個聚焦的跟進問題（僅1題），避免贅詞"
            } else {
                if (isEnglish) "3. Briefly echo the candidate's key points, then ask exactly one focused follow-up question."
                else if (isSimplifiedChinese(context)) "3. 先重述用户要点，然后问1个聚焦的跟进问题（仅1题）"
                else "3. 先重述用戶要點，然後問1個聚焦的跟進問題（僅1題）"
            }
        } else {
            if (isRealMode) {
                if (isEnglish) "3. Do not add a new question; end with one short, professional transition (e.g., \"Let's move on.\")."
                else if (isSimplifiedChinese(context)) "3. 不再提出新问题；以1句简短、专业的过渡语结尾（如「继续下一题。」）"
                else "3. 不再提出新問題；以1句簡短、專業的過渡語結尾（如「繼續下一題。」）"
            } else {
                if (isEnglish) "3. Do not ask any new question; give a concise summary with encouragement and close with a transition sentence (e.g., \"Great, let's move to the next section.\")."
                else if (isSimplifiedChinese(context)) "3. 不要再提出任何新问题；请简短总结并给予鼓励，最后用1句过渡语结尾（例如：「好的，我们继续下一部分。」）"
                else "3. 不要再提出任何新問題；請簡短總結並給予鼓勵，最後用1句過渡語結尾（例如：「好的，我們繼續下一部分。」）"
            }
        }
    }
    
    fun getToneRule(context: Context, isEnglish: Boolean, isCantonese: Boolean, isRealMode: Boolean): String {
        return if (isRealMode) {
            when {
                isEnglish -> "Professional, direct, objective; avoid small talk, compliments, or emojis."
                isCantonese -> "專業、直接、客觀；避免寒暄、客套、稱讚同表情符號"
                isSimplifiedChinese(context) -> "专业、直接、客观；避免寒暄、客套、称赞与表情符号"
                else -> "專業、直接、客觀；避免寒暄、客套、稱讚與表情符號"
            }
        } else {
            when {
                isEnglish -> "Friendly and encouraging."
                isCantonese -> "友好、鼓勵"
                isSimplifiedChinese(context) -> "友好、鼓励"
                else -> "友好、鼓勵"
            }
        }
    }
    
    fun getFeedbackRule(context: Context, isEnglish: Boolean, isRealMode: Boolean): String {
        return if (isRealMode) {
            if (isEnglish) "Provide constructive feedback; avoid unnecessary filler or polite chit-chat."
            else if (isSimplifiedChinese(context)) "避免多余的过场或礼貌性用语"
            else "避免多餘的過場或禮貌性用語"
        } else {
            if (isEnglish) "Provide constructive guidance and keep a positive tone."
            else if (isSimplifiedChinese(context)) "保持正向语气"
            else "保持正向語氣"
        }
    }
    
    // ==================== 默認回應 ====================
    
    fun getNextQuestionDefault(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) "Please continue your answer."
        else if (isSimplifiedChinese(context)) "请继续回答"
        else "請繼續回答"
    }
    
    fun getFeedbackDefault(context: Context, isEnglish: Boolean): String {
        return if (isEnglish) "Great answer, keep it up."
        else if (isSimplifiedChinese(context)) "回答得很好，继续保持"
        else "回答得很好，繼續保持"
    }
}


