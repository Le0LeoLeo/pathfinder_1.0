package com.youthcareerguide.app.ai.chatbot.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 人格测试问答系统
 * 通过一系列问题了解学生的性格、兴趣、能力，最终推荐匹配的澳门升学专业
 */
class PersonalityQuizService {
    
    private val _quizState = MutableStateFlow<QuizState>(QuizState.NotStarted)
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()
    
    private val _currentQuestion = MutableStateFlow<Question?>(null)
    val currentQuestion: StateFlow<Question?> = _currentQuestion.asStateFlow()
    
    private val _progress = MutableStateFlow(QuizProgress(0, 0))
    val progress: StateFlow<QuizProgress> = _progress.asStateFlow()
    
    private val answers = mutableMapOf<String, Any>()
    private var currentQuestionIndex = 0
    
    /**
     * 开始测试
     */
    fun startQuiz() {
        answers.clear()
        currentQuestionIndex = 0
        _quizState.value = QuizState.InProgress
        _currentQuestion.value = questions[0]
        updateProgress()
    }
    
    /**
     * 回答当前问题
     */
    fun answerQuestion(questionId: String, answer: Any) {
        answers[questionId] = answer
        
        if (currentQuestionIndex < questions.size - 1) {
            currentQuestionIndex++
            _currentQuestion.value = questions[currentQuestionIndex]
            updateProgress()
        } else {
            // 测试完成，生成结果
            completeQuiz()
        }
    }
    
    /**
     * 回到上一题
     */
    fun previousQuestion() {
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--
            _currentQuestion.value = questions[currentQuestionIndex]
            updateProgress()
        }
    }
    
    /**
     * 跳过当前问题
     */
    fun skipQuestion() {
        answerQuestion(questions[currentQuestionIndex].id, "跳过")
    }
    
    /**
     * 完成测试并生成结果
     */
    private fun completeQuiz() {
        val personality = analyzePersonality()
        val matchedMajors = matchMajors(personality)
        val result = QuizResult(
            personality = personality,
            matchedMajors = matchedMajors,
            detailedAnalysis = generateDetailedAnalysis(personality, matchedMajors)
        )
        _quizState.value = QuizState.Completed(result)
    }
    
    /**
     * 分析人格类型
     */
    private fun analyzePersonality(): PersonalityProfile {
        // 计算各维度分数
        val dimensions = mutableMapOf<String, Int>()
        
        // 维度1: 外向(E) vs 内向(I)
        val extraversionScore = calculateDimensionScore("extraversion")
        dimensions["EI"] = extraversionScore
        
        // 维度2: 实感(S) vs 直觉(N)
        val sensingScore = calculateDimensionScore("sensing")
        dimensions["SN"] = sensingScore
        
        // 维度3: 思考(T) vs 情感(F)
        val thinkingScore = calculateDimensionScore("thinking")
        dimensions["TF"] = thinkingScore
        
        // 维度4: 判断(J) vs 感知(P)
        val judgingScore = calculateDimensionScore("judging")
        dimensions["JP"] = judgingScore
        
        // 额外维度: 学术偏好
        val academicPreference = determineAcademicPreference()
        
        // 额外维度: 职业兴趣
        val careerInterest = determineCareerInterest()
        
        // 生成人格代码 (如 ENFP)
        val personalityCode = buildString {
            append(if (dimensions["EI"]!! > 50) "E" else "I")
            append(if (dimensions["SN"]!! > 50) "N" else "S")
            append(if (dimensions["TF"]!! > 50) "T" else "F")
            append(if (dimensions["JP"]!! > 50) "J" else "P")
        }
        
        return PersonalityProfile(
            code = personalityCode,
            name = getPersonalityName(personalityCode),
            description = getPersonalityDescription(personalityCode),
            dimensions = dimensions,
            academicPreference = academicPreference,
            careerInterest = careerInterest,
            strengths = getPersonalityStrengths(personalityCode),
            learningStyle = getLearningStyle(personalityCode)
        )
    }
    
    /**
     * 计算维度分数 (0-100)
     */
    private fun calculateDimensionScore(dimension: String): Int {
        val relevantQuestions = questions.filter { it.dimension == dimension }
        if (relevantQuestions.isEmpty()) return 50
        
        var totalScore = 0
        var count = 0
        
        relevantQuestions.forEach { question ->
            val answer = answers[question.id]
            if (answer != null && answer != "跳过") {
                val score = when (answer) {
                    is Int -> answer
                    is String -> question.options.indexOfFirst { it.text == answer } * 25
                    else -> 50
                }
                totalScore += score
                count++
            }
        }
        
        return if (count > 0) totalScore / count else 50
    }
    
    /**
     * 确定学术偏好
     */
    private fun determineAcademicPreference(): String {
        val subjectPreferences = mutableMapOf<String, Int>()
        
        // 从TME科目问题获取
        val tmeAnswer = answers["tme_subjects"] as? List<*>
        tmeAnswer?.forEach { subject ->
            when (subject) {
                "經濟" -> subjectPreferences["商科"] = (subjectPreferences["商科"] ?: 0) + 30
                "英文" -> {
                    subjectPreferences["語言"] = (subjectPreferences["語言"] ?: 0) + 30
                    subjectPreferences["國際化"] = (subjectPreferences["國際化"] ?: 0) + 20
                }
                "數學" -> {
                    subjectPreferences["理工"] = (subjectPreferences["理工"] ?: 0) + 30
                    subjectPreferences["科技"] = (subjectPreferences["科技"] ?: 0) + 20
                }
                "中文" -> subjectPreferences["人文"] = (subjectPreferences["人文"] ?: 0) + 30
                "資訊科技" -> subjectPreferences["科技"] = (subjectPreferences["科技"] ?: 0) + 40
            }
        }
        
        return subjectPreferences.maxByOrNull { it.value }?.key ?: "綜合"
    }
    
    /**
     * 确定职业兴趣
     */
    private fun determineCareerInterest(): String {
        val careerAnswer = answers["career_interest"] as? String
        return when {
            careerAnswer?.contains("旅遊") == true || careerAnswer?.contains("酒店") == true -> "旅遊酒店業"
            careerAnswer?.contains("金融") == true || careerAnswer?.contains("銀行") == true -> "金融業"
            careerAnswer?.contains("科技") == true || careerAnswer?.contains("IT") == true -> "科技業"
            careerAnswer?.contains("教育") == true -> "教育業"
            careerAnswer?.contains("醫療") == true || careerAnswer?.contains("健康") == true -> "醫療健康"
            careerAnswer?.contains("藝術") == true || careerAnswer?.contains("設計") == true -> "藝術設計"
            careerAnswer?.contains("法律") == true || careerAnswer?.contains("公務員") == true -> "法律公職"
            else -> "未確定"
        }
    }
    
    /**
     * 匹配专业
     */
    private fun matchMajors(personality: PersonalityProfile): List<MajorMatch> {
        val matches = mutableListOf<MajorMatch>()
        
        // 遍历所有专业，计算匹配度
        majorDatabase.forEach { major ->
            val matchScore = calculateMatchScore(personality, major)
            if (matchScore >= 60) { // 只返回匹配度60%以上的
                matches.add(
                    MajorMatch(
                        major = major,
                        matchScore = matchScore,
                        matchReasons = generateMatchReasons(personality, major)
                    )
                )
            }
        }
        
        // 按匹配度排序
        return matches.sortedByDescending { it.matchScore }.take(5)
    }
    
    /**
     * 计算专业匹配分数
     */
    private fun calculateMatchScore(personality: PersonalityProfile, major: Major): Int {
        var score = 0
        
        // 人格代码匹配 (30分)
        if (major.suitablePersonalities.contains(personality.code)) {
            score += 30
        } else if (major.suitablePersonalities.any { it.take(2) == personality.code.take(2) }) {
            score += 15 // 部分匹配
        }
        
        // 学术偏好匹配 (25分)
        if (major.academicArea == personality.academicPreference) {
            score += 25
        } else if (major.relatedAreas.contains(personality.academicPreference)) {
            score += 15
        }
        
        // 职业兴趣匹配 (25分)
        if (major.careerFields.contains(personality.careerInterest)) {
            score += 25
        }
        
        // 学习风格匹配 (20分)
        if (major.learningStyle == personality.learningStyle) {
            score += 20
        } else if (major.learningStyle == "混合") {
            score += 10
        }
        
        return score
    }
    
    /**
     * 生成匹配原因
     */
    private fun generateMatchReasons(personality: PersonalityProfile, major: Major): List<String> {
        val reasons = mutableListOf<String>()
        
        if (major.suitablePersonalities.contains(personality.code)) {
            reasons.add("您的${personality.name}人格特質非常適合這個專業")
        }
        
        if (major.academicArea == personality.academicPreference) {
            reasons.add("與您的${personality.academicPreference}學術偏好高度吻合")
        }
        
        if (major.careerFields.contains(personality.careerInterest)) {
            reasons.add("直接對接您感興趣的${personality.careerInterest}")
        }
        
        personality.strengths.forEach { strength ->
            if (major.requiredSkills.contains(strength)) {
                reasons.add("您的${strength}優勢在這裡能充分發揮")
            }
        }
        
        return reasons
    }
    
    /**
     * 生成详细分析报告
     */
    private fun generateDetailedAnalysis(
        personality: PersonalityProfile,
        matches: List<MajorMatch>
    ): String {
        return buildString {
            appendLine("=== 您的升學人格分析報告 ===\n")
            
            appendLine("【人格類型】${personality.name} (${personality.code})")
            appendLine(personality.description)
            appendLine()
            
            appendLine("【性格維度】")
            personality.dimensions.forEach { (dim, score) ->
                val label = when (dim) {
                    "EI" -> if (score > 50) "外向型 (E)" else "內向型 (I)"
                    "SN" -> if (score > 50) "直覺型 (N)" else "實感型 (S)"
                    "TF" -> if (score > 50) "思考型 (T)" else "情感型 (F)"
                    "JP" -> if (score > 50) "判斷型 (J)" else "感知型 (P)"
                    else -> dim
                }
                appendLine("  • $label: $score%")
            }
            appendLine()
            
            appendLine("【學術偏好】${personality.academicPreference}")
            appendLine("【職業興趣】${personality.careerInterest}")
            appendLine("【學習風格】${personality.learningStyle}")
            appendLine()
            
            appendLine("【您的優勢】")
            personality.strengths.forEach {
                appendLine("  ✓ $it")
            }
            appendLine()
            
            appendLine("【為您推薦的升學專業】")
            matches.forEachIndexed { index, match ->
                appendLine("\n${index + 1}. ${match.major.name} - ${match.major.university}")
                appendLine("   匹配度: ${match.matchScore}%")
                appendLine("   匹配原因:")
                match.matchReasons.forEach { reason ->
                    appendLine("     • $reason")
                }
                appendLine("   升學途徑: ${match.major.admissionPath}")
                appendLine("   就業前景: ${match.major.careerProspect}")
            }
        }
    }
    
    private fun updateProgress() {
        _progress.value = QuizProgress(
            current = currentQuestionIndex + 1,
            total = questions.size
        )
    }
    
    // ===== 辅助函数 =====
    
    private fun getPersonalityName(code: String): String {
        return personalityNames[code] ?: "綜合型"
    }
    
    private fun getPersonalityDescription(code: String): String {
        return personalityDescriptions[code] ?: "您具有綜合性的人格特質"
    }
    
    private fun getPersonalityStrengths(code: String): List<String> {
        return personalityStrengths[code] ?: listOf("適應力強", "學習能力佳")
    }
    
    private fun getLearningStyle(code: String): String {
        return when {
            code.contains("E") && code.contains("S") -> "實踐導向"
            code.contains("E") && code.contains("N") -> "互動探索"
            code.contains("I") && code.contains("S") -> "系統學習"
            code.contains("I") && code.contains("N") -> "理論研究"
            else -> "混合"
        }
    }
    
    companion object {
        // 问题列表
        private val questions = listOf(
            // 第1题: 基本背景
            Question(
                id = "background",
                title = "第1題：您的基本情況",
                text = "您目前的學習階段是？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("高一", "high1"),
                    Option("高二", "high2"),
                    Option("高三", "high3")
                ),
                dimension = "background"
            ),
            
            // 第2题: TME科目
            Question(
                id = "tme_subjects",
                title = "第2題：學術興趣",
                text = "您的TME選修科目是？（可多選）",
                type = QuestionType.MULTIPLE_CHOICE,
                options = listOf(
                    Option("經濟", "economics"),
                    Option("英文", "english"),
                    Option("數學", "math"),
                    Option("中文", "chinese"),
                    Option("資訊科技", "it"),
                    Option("其他", "other")
                ),
                dimension = "academic"
            ),
            
            // 第3题: 外向性
            Question(
                id = "extraversion_1",
                title = "第3題：社交偏好",
                text = "在小組合作學習中，您通常扮演什麼角色？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("積極主導討論，喜歡表達想法", "leader", 100),
                    Option("參與討論，會分享自己的看法", "participant", 75),
                    Option("傾向聆聽，偶爾發表意見", "listener", 25),
                    Option("更喜歡獨立完成分配的任務", "solo", 0)
                ),
                dimension = "extraversion"
            ),
            
            // 第4题: 学习方式
            Question(
                id = "sensing_1",
                title = "第4題：學習偏好",
                text = "學習新知識時，您更偏好哪種方式？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("從基礎概念開始，循序漸進", "step_by_step", 0),
                    Option("先了解整體框架，再深入細節", "big_picture", 100),
                    Option("通過實際案例和練習來學習", "practical", 25),
                    Option("混合使用多種方法", "mixed", 50)
                ),
                dimension = "sensing"
            ),
            
            // 第5题: 决策方式
            Question(
                id = "thinking_1",
                title = "第5題：決策風格",
                text = "選擇升學專業時，您會更看重？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("就業前景和薪資水平", "logical", 100),
                    Option("個人興趣和熱情", "feeling", 0),
                    Option("家人和朋友的建議", "social", 25),
                    Option("專業的社會影響力", "impact", 50)
                ),
                dimension = "thinking"
            ),
            
            // 第6题: 计划性
            Question(
                id = "judging_1",
                title = "第6題：時間管理",
                text = "面對考試或作業截止日期，您通常？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("提前規劃，按計劃完成", "planner", 100),
                    Option("有大概安排，但會調整", "flexible", 75),
                    Option("接近期限才開始準備", "spontaneous", 25),
                    Option("在壓力下效率最高", "last_minute", 0)
                ),
                dimension = "judging"
            ),
            
            // 第7题: 职业兴趣
            Question(
                id = "career_interest",
                title = "第7題：職業興趣",
                text = "您對哪個領域最感興趣？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("旅遊酒店管理", "tourism"),
                    Option("金融投資銀行", "finance"),
                    Option("科技程式開發", "technology"),
                    Option("教育培訓", "education"),
                    Option("醫療健康", "healthcare"),
                    Option("藝術設計", "arts"),
                    Option("法律公職", "law"),
                    Option("還在探索中", "exploring")
                ),
                dimension = "career"
            ),
            
            // 第8题: 升学地点偏好
            Question(
                id = "location_preference",
                title = "第8題：升學地點",
                text = "您希望在哪裡升學？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("澳門本地（熟悉環境、成本低）", "macau"),
                    Option("內地（更大平台、名校資源）", "mainland"),
                    Option("海外（國際視野、語言環境）", "overseas"),
                    Option("都可以考慮", "flexible")
                ),
                dimension = "location"
            ),
            
            // 第9题: 压力处理
            Question(
                id = "stress_handling",
                title = "第9題：壓力應對",
                text = "面對學業壓力，您通常如何應對？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("制定計劃，逐步解決", "systematic", 100),
                    Option("找朋友傾訴，尋求支持", "social", 50),
                    Option("運動放鬆，調整心態", "active", 75),
                    Option("獨處思考，自我調節", "reflective", 25)
                ),
                dimension = "judging"
            ),
            
            // 第10题: 课外活动
            Question(
                id = "extracurricular",
                title = "第10題：課外興趣",
                text = "您最喜歡的課外活動類型是？",
                type = QuestionType.SINGLE_CHOICE,
                options = listOf(
                    Option("團隊運動競賽", "team_sports", 100),
                    Option("社團組織活動", "clubs", 75),
                    Option("閱讀研究學習", "study", 0),
                    Option("藝術創作表演", "arts", 50)
                ),
                dimension = "extraversion"
            )
        )
        
        // 人格名称映射
        private val personalityNames = mapOf(
            "ENTJ" to "指揮官",
            "ENTP" to "辯論家",
            "ENFJ" to "教育家",
            "ENFP" to "倡導者",
            "ESTJ" to "執行者",
            "ESTP" to "企業家",
            "ESFJ" to "執政官",
            "ESFP" to "表演者",
            "INTJ" to "建築師",
            "INTP" to "邏輯學家",
            "INFJ" to "提倡者",
            "INFP" to "調停者",
            "ISTJ" to "物流師",
            "ISTP" to "鑑賞家",
            "ISFJ" to "守衛者",
            "ISFP" to "探險家"
        )
        
        // 人格描述
        private val personalityDescriptions = mapOf(
            "ENTJ" to "天生的領導者，善於規劃和組織，適合商業管理類專業",
            "ENTP" to "創新思維者，喜歡挑戰和辯論，適合法律、科技創新專業",
            "ENFJ" to "富有同理心的領導者，適合教育、心理諮詢專業",
            "ENFP" to "充滿熱情的創意者，適合傳媒、藝術、人文專業",
            "ESTJ" to "務實的執行者，適合工商管理、會計金融專業",
            "ESTP" to "行動派創業者，適合酒店管理、旅遊業專業",
            "ESFJ" to "關懷他人的組織者，適合護理、社會工作專業",
            "ESFP" to "熱情的表演者，適合表演藝術、旅遊服務專業",
            "INTJ" to "戰略規劃者，適合工程、資訊科技、研究專業",
            "INTP" to "理性分析者，適合科學研究、數學、電腦科學專業",
            "INFJ" to "理想主義者，適合心理學、社會學、文學專業",
            "INFP" to "創意寫作者，適合文學、藝術、心理諮詢專業",
            "ISTJ" to "可靠的傳統主義者，適合會計、法律、工程專業",
            "ISTP" to "靈活的技術專家，適合工程、資訊科技專業",
            "ISFJ" to "細心的守護者，適合護理、教育、行政管理專業",
            "ISFP" to "藝術家氣質，適合設計、藝術、廚藝專業"
        )
        
        // 人格优势
        private val personalityStrengths = mapOf(
            "ENTJ" to listOf("領導力", "戰略思維", "決策能力", "組織協調"),
            "ENTP" to listOf("創新思維", "邏輯分析", "辯論能力", "適應力強"),
            "ENFJ" to listOf("同理心", "溝通能力", "影響力", "組織能力"),
            "ENFP" to listOf("創造力", "熱情", "溝通力", "適應性"),
            "ESTJ" to listOf("執行力", "責任感", "組織能力", "務實"),
            "ESTP" to listOf("行動力", "應變能力", "實踐能力", "社交能力"),
            "ESFJ" to listOf("同理心", "責任感", "組織力", "服務精神"),
            "ESFP" to listOf("熱情", "表現力", "社交能力", "靈活性"),
            "INTJ" to listOf("戰略思維", "獨立性", "分析能力", "創新力"),
            "INTP" to listOf("邏輯思維", "分析力", "創新性", "專注力"),
            "INFJ" to listOf("洞察力", "同理心", "創造力", "理想主義"),
            "INFP" to listOf("創造力", "同理心", "適應性", "理想主義"),
            "ISTJ" to listOf("可靠性", "細節關注", "責任感", "組織力"),
            "ISTP" to listOf("技術能力", "解決問題", "靈活性", "冷靜"),
            "ISFJ" to listOf("責任感", "細心", "可靠性", "服務精神"),
            "ISFP" to listOf("藝術感", "靈活性", "同理心", "創造力")
        )
        
        // 专业数据库（基于澳门升学数据）
        private val majorDatabase = listOf(
            Major(
                name = "國際整合工商管理",
                university = "澳門大學",
                academicArea = "商科",
                relatedAreas = listOf("經濟", "管理"),
                careerFields = listOf("金融業", "商業管理"),
                suitablePersonalities = listOf("ENTJ", "ESTJ", "ENTP", "INTJ"),
                requiredSkills = listOf("領導力", "分析能力", "組織協調", "戰略思維"),
                learningStyle = "混合",
                admissionPath = "JAE聯招（競爭激烈）/ 保送 / 本地申請",
                careerProspect = "澳門金融業、跨國企業管理層",
                enrollmentData = "2025年聯招商業行政法律錄取1人"
            ),
            
            Major(
                name = "酒店管理",
                university = "澳門旅遊學院",
                academicArea = "旅遊管理",
                relatedAreas = listOf("服務業", "商科"),
                careerFields = listOf("旅遊酒店業"),
                suitablePersonalities = listOf("ESFJ", "ESFP", "ENFJ", "ESTP"),
                requiredSkills = listOf("溝通能力", "服務精神", "組織力", "社交能力"),
                learningStyle = "實踐導向",
                admissionPath = "本地申請（升學率95.7%）",
                careerProspect = "五星級酒店管理、會展業、旅遊規劃",
                enrollmentData = "升學率94.7%，就業率高"
            ),
            
            Major(
                name = "電腦科學",
                university = "澳門科技大學",
                academicArea = "科技",
                relatedAreas = listOf("理工", "數學"),
                careerFields = listOf("科技業"),
                suitablePersonalities = listOf("INTJ", "INTP", "ISTJ", "ISTP"),
                requiredSkills = listOf("邏輯思維", "分析能力", "技術能力", "專注力"),
                learningStyle = "系統學習",
                admissionPath = "保送（2024年電子信息類錄取多）/ 本地申請",
                careerProspect = "軟件開發、數據分析、AI研發",
                enrollmentData = "2024年保送電子信息類錄取量大"
            ),
            
            Major(
                name = "傳播學",
                university = "澳門大學",
                academicArea = "語言",
                relatedAreas = listOf("人文", "國際化"),
                careerFields = listOf("媒體業", "公關業"),
                suitablePersonalities = listOf("ENFP", "ENTP", "ENFJ", "ESFP"),
                requiredSkills = listOf("溝通能力", "創造力", "表現力", "適應性"),
                learningStyle = "互動探索",
                admissionPath = "2025聯招藝術與人文（錄取3人）/ 本地申請",
                careerProspect = "媒體編輯、公關經理、內容創作",
                enrollmentData = "2025年聯招藝術與人文錄取3人"
            ),
            
            Major(
                name = "金融學",
                university = "澳門大學",
                academicArea = "商科",
                relatedAreas = listOf("經濟", "數學"),
                careerFields = listOf("金融業", "銀行業"),
                suitablePersonalities = listOf("ENTJ", "INTJ", "ESTJ", "ISTJ"),
                requiredSkills = listOf("分析能力", "邏輯思維", "決策能力", "數學能力"),
                learningStyle = "系統學習",
                admissionPath = "2025聯招商業行政法律（錄取1人，競爭極激烈）",
                careerProspect = "投資銀行、證券業、金融分析師",
                enrollmentData = "2025年聯招商業行政法律錄取1人"
            )
        )
    }
}

// ===== 数据类定义 =====

data class Question(
    val id: String,
    val title: String,
    val text: String,
    val type: QuestionType,
    val options: List<Option>,
    val dimension: String
)

data class Option(
    val text: String,
    val value: String,
    val score: Int = 50 // 默认中性分数
)

enum class QuestionType {
    SINGLE_CHOICE,
    MULTIPLE_CHOICE,
    SCALE,
    TEXT
}

data class QuizProgress(
    val current: Int,
    val total: Int
) {
    val percentage: Int get() = if (total > 0) (current * 100 / total) else 0
}

sealed class QuizState {
    object NotStarted : QuizState()
    object InProgress : QuizState()
    data class Completed(val result: QuizResult) : QuizState()
}

data class QuizResult(
    val personality: PersonalityProfile,
    val matchedMajors: List<MajorMatch>,
    val detailedAnalysis: String
)

data class PersonalityProfile(
    val code: String, // MBTI代码，如 ENFP
    val name: String, // 人格名称，如 "倡導者"
    val description: String,
    val dimensions: Map<String, Int>, // 各维度分数
    val academicPreference: String, // 学术偏好
    val careerInterest: String, // 职业兴趣
    val strengths: List<String>, // 优势特质
    val learningStyle: String // 学习风格
)

data class Major(
    val name: String,
    val university: String,
    val academicArea: String, // 学术领域
    val relatedAreas: List<String>, // 相关领域
    val careerFields: List<String>, // 对应职业领域
    val suitablePersonalities: List<String>, // 适合的人格类型
    val requiredSkills: List<String>, // 需要的技能
    val learningStyle: String, // 学习方式
    val admissionPath: String, // 升学途径
    val careerProspect: String, // 就业前景
    val enrollmentData: String // 录取数据
)

data class MajorMatch(
    val major: Major,
    val matchScore: Int, // 匹配度 0-100
    val matchReasons: List<String> // 匹配原因
)


