package com.youthcareerguide.feature.assessment.data

/**
 * 遊戲技能分析題庫
 * 特別針對喜歡打遊戲的青少年，將遊戲興趣轉化為職涯優勢
 * 
 * 分析維度：
 * 1. 遊戲類型偏好（了解興趣方向）
 * 2. 遊戲中的角色定位（發現潛在技能）
 * 3. 遊戲動機（了解內在驅動力）
 * 4. 遊戲技能（可轉化的職場能力）
 */
object GamingQuestions {
    
    /**
     * 第一部分：遊戲類型偏好（多選題）
     * 用於了解學生喜歡的遊戲類型
     */
    val gameTypeQuestions = listOf(
        GameTypeQuestion(
            id = 1,
            question = "你最喜歡玩以下哪些類型的遊戲？（可多選）",
            options = listOf(
                GameTypeOption(GameType.FPS, "第一人稱射擊遊戲（如：CS、Valorant、Apex）"),
                GameTypeOption(GameType.MOBA, "多人在線戰術競技（如：英雄聯盟、傳說對決）"),
                GameTypeOption(GameType.RPG, "角色扮演遊戲（如：原神、最終幻想、黑色沙漠）"),
                GameTypeOption(GameType.STRATEGY, "策略遊戲（如：世紀帝國、星海爭霸、文明帝國）"),
                GameTypeOption(GameType.SIMULATION, "模擬經營遊戲（如：模擬城市、動物森友會、星露谷物語）"),
                GameTypeOption(GameType.RHYTHM, "音樂節奏遊戲（如：太鼓達人、節奏天國、OSU）"),
                GameTypeOption(GameType.PUZZLE, "解謎遊戲（如：傳送門、見證者、紀念碑谷）"),
                GameTypeOption(GameType.SPORTS, "體育競技遊戲（如：FIFA、NBA 2K、極速快感）")
            )
        )
    )
    
    /**
     * 第二部分：遊戲角色與技能（單選題）
     * 每個問題對應特定的職場技能
     */
    val skillQuestions = listOf(
        GamingSkillQuestion(
            id = 2,
            question = "在團隊遊戲中，你通常扮演什麼角色？",
            options = listOf(
                SkillOption(
                    text = "隊長/指揮官 - 我負責制定戰術和指揮隊友",
                    skillType = GamingSkillType.LEADERSHIP,
                    relatedCareerSkills = listOf("團隊領導", "決策能力", "溝通協調")
                ),
                SkillOption(
                    text = "核心輸出 - 我負責造成最大傷害",
                    skillType = GamingSkillType.PRECISION,
                    relatedCareerSkills = listOf("精準執行", "壓力管理", "專注力")
                ),
                SkillOption(
                    text = "輔助/支援 - 我負責幫助隊友",
                    skillType = GamingSkillType.SOCIAL,
                    relatedCareerSkills = listOf("團隊合作", "同理心", "服務意識")
                ),
                SkillOption(
                    text = "戰術規劃 - 我負責分析對手和制定策略",
                    skillType = GamingSkillType.STRATEGY,
                    relatedCareerSkills = listOf("戰略思考", "分析能力", "問題解決")
                )
            )
        ),
        
        GamingSkillQuestion(
            id = 3,
            question = "你最享受遊戲中的哪個環節？",
            options = listOf(
                SkillOption(
                    text = "研究攻略、分析數據、優化配置",
                    skillType = GamingSkillType.ANALYSIS,
                    relatedCareerSkills = listOf("數據分析", "邏輯思維", "系統優化")
                ),
                SkillOption(
                    text = "創造角色、設計外觀、打造個性化內容",
                    skillType = GamingSkillType.CREATIVITY,
                    relatedCareerSkills = listOf("創意設計", "美感", "個性化思維")
                ),
                SkillOption(
                    text = "與其他玩家交流、組隊、建立社群",
                    skillType = GamingSkillType.SOCIAL,
                    relatedCareerSkills = listOf("人際交往", "社群經營", "溝通能力")
                ),
                SkillOption(
                    text = "挑戰高難度關卡、追求完美操作",
                    skillType = GamingSkillType.PRECISION,
                    relatedCareerSkills = listOf("追求卓越", "毅力", "自我挑戰")
                )
            )
        ),
        
        GamingSkillQuestion(
            id = 4,
            question = "玩遊戲時，你通常如何學習新技能？",
            options = listOf(
                SkillOption(
                    text = "自己摸索，反覆嘗試直到掌握",
                    skillType = GamingSkillType.ANALYSIS,
                    relatedCareerSkills = listOf("自主學習", "試錯能力", "堅持不懈")
                ),
                SkillOption(
                    text = "看攻略、教學影片，快速學習",
                    skillType = GamingSkillType.STRATEGY,
                    relatedCareerSkills = listOf("資訊搜集", "快速學習", "效率優先")
                ),
                SkillOption(
                    text = "向高手請教，觀察他們的操作",
                    skillType = GamingSkillType.SOCIAL,
                    relatedCareerSkills = listOf("謙虛學習", "模仿能力", "人際學習")
                ),
                SkillOption(
                    text = "與朋友一起練習，互相切磋",
                    skillType = GamingSkillType.LEADERSHIP,
                    relatedCareerSkills = listOf("合作學習", "教學相長", "團隊成長")
                )
            )
        ),
        
        GamingSkillQuestion(
            id = 5,
            question = "遊戲中遇到挫折（連敗、卡關）時，你會怎麼做？",
            options = listOf(
                SkillOption(
                    text = "冷靜分析失敗原因，調整策略再戰",
                    skillType = GamingSkillType.STRATEGY,
                    relatedCareerSkills = listOf("情緒管理", "反思能力", "適應調整")
                ),
                SkillOption(
                    text = "休息一下，放鬆心情後再繼續",
                    skillType = GamingSkillType.SOCIAL,
                    relatedCareerSkills = listOf("自我照顧", "壓力管理", "平衡生活")
                ),
                SkillOption(
                    text = "更努力練習，直到克服困難",
                    skillType = GamingSkillType.PRECISION,
                    relatedCareerSkills = listOf("毅力", "目標導向", "永不放棄")
                ),
                SkillOption(
                    text = "找隊友或高手幫忙，一起解決",
                    skillType = GamingSkillType.LEADERSHIP,
                    relatedCareerSkills = listOf("求助能力", "資源整合", "團隊協作")
                )
            )
        ),
        
        GamingSkillQuestion(
            id = 6,
            question = "你最欣賞遊戲中的哪種成就？",
            options = listOf(
                SkillOption(
                    text = "達到最高等級或排名",
                    skillType = GamingSkillType.PRECISION,
                    relatedCareerSkills = listOf("追求卓越", "競爭力", "目標達成")
                ),
                SkillOption(
                    text = "完成所有成就或收集全圖鑑",
                    skillType = GamingSkillType.ANALYSIS,
                    relatedCareerSkills = listOf("完整性", "細心", "系統性思維")
                ),
                SkillOption(
                    text = "創造獨特的角色或作品",
                    skillType = GamingSkillType.CREATIVITY,
                    relatedCareerSkills = listOf("創新", "個性化", "藝術表達")
                ),
                SkillOption(
                    text = "帶領團隊獲得勝利",
                    skillType = GamingSkillType.LEADERSHIP,
                    relatedCareerSkills = listOf("領導力", "團隊榮譽", "影響力")
                )
            )
        )
    )
    
    /**
     * 第三部分：遊戲動機分析
     */
    val motivationQuestions = listOf(
        GamingMotivationQuestion(
            id = 7,
            question = "你玩遊戲最主要的原因是什麼？",
            options = listOf(
                MotivationOption(
                    text = "享受競爭和勝利的快感",
                    motivation = "成就導向",
                    careerImplication = "適合目標明確、有挑戰性的工作"
                ),
                MotivationOption(
                    text = "與朋友一起玩，享受社交樂趣",
                    motivation = "社交導向",
                    careerImplication = "適合團隊合作、人際互動的工作"
                ),
                MotivationOption(
                    text = "沉浸在遊戲世界，體驗不同人生",
                    motivation = "探索導向",
                    careerImplication = "適合創意、多元化、富變化的工作"
                ),
                MotivationOption(
                    text = "放鬆心情，逃離現實壓力",
                    motivation = "壓力舒緩",
                    careerImplication = "需要注意工作與生活平衡，避免高壓環境"
                )
            )
        )
    )
    
    /**
     * 遊戲類型與職涯方向的對應關係
     */
    val gameTypeCareerMapping = mapOf(
        GameType.FPS to GameTypeCareerMap(
            gameType = GameType.FPS,
            typeName = "第一人稱射擊",
            keySkills = listOf("反應速度", "手眼協調", "空間感知", "壓力管理"),
            relatedCareers = listOf(
                "電競選手", "遊戲測試員", "3D 設計師", "動畫師",
                "飛行員", "外科醫生（需精準操作）", "機械操作員"
            ),
            relatedMajors = listOf(
                "多媒體設計", "遊戲設計", "動畫", "3D 建模",
                "航空", "機械工程", "工業設計"
            ),
            transferableSkills = "FPS 遊戲培養的快速反應和精準操作能力，適合需要高度專注和手眼協調的職業"
        ),
        
        GameType.MOBA to GameTypeCareerMap(
            gameType = GameType.MOBA,
            typeName = "多人戰術競技",
            keySkills = listOf("團隊合作", "戰略思考", "溝通協調", "決策能力"),
            relatedCareers = listOf(
                "電競選手", "電競教練", "項目經理", "團隊領導",
                "市場策略", "企業管理", "活動策劃"
            ),
            relatedMajors = listOf(
                "企業管理", "市場營銷", "專案管理",
                "遊戲設計", "電競管理", "運動管理"
            ),
            transferableSkills = "MOBA 遊戲培養的團隊協作和戰略規劃能力，適合需要領導和協調的管理職位"
        ),
        
        GameType.RPG to GameTypeCareerMap(
            gameType = GameType.RPG,
            typeName = "角色扮演",
            keySkills = listOf("創意想像", "故事理解", "角色扮演", "耐心毅力"),
            relatedCareers = listOf(
                "遊戲編劇", "小說家", "角色設計師", "劇本創作",
                "演員", "配音員", "遊戲企劃", "美術設計"
            ),
            relatedMajors = listOf(
                "文學創作", "戲劇", "遊戲設計", "多媒體設計",
                "動畫", "劇本創作", "藝術設計"
            ),
            transferableSkills = "RPG 遊戲培養的創意和敘事能力，適合創作和藝術相關職業"
        ),
        
        GameType.STRATEGY to GameTypeCareerMap(
            gameType = GameType.STRATEGY,
            typeName = "策略遊戲",
            keySkills = listOf("戰略規劃", "資源管理", "長期思考", "分析能力"),
            relatedCareers = listOf(
                "策略顧問", "企業管理", "財務規劃", "城市規劃",
                "軍事策略", "商業分析", "投資分析"
            ),
            relatedMajors = listOf(
                "企業管理", "經濟學", "財務金融", "城市規劃",
                "政治", "國際關係", "商業分析"
            ),
            transferableSkills = "策略遊戲培養的規劃和資源管理能力，適合需要長期規劃的管理和分析職位"
        ),
        
        GameType.SIMULATION to GameTypeCareerMap(
            gameType = GameType.SIMULATION,
            typeName = "模擬經營",
            keySkills = listOf("經營管理", "系統思考", "創意設計", "細節關注"),
            relatedCareers = listOf(
                "企業家", "店面經營", "餐廳管理", "室內設計",
                "城市規劃", "農場經營", "旅遊規劃"
            ),
            relatedMajors = listOf(
                "企業管理", "餐飲管理", "觀光旅遊", "室內設計",
                "農業經營", "城市規劃", "不動產"
            ),
            transferableSkills = "模擬經營遊戲培養的管理和規劃能力，適合創業和經營管理相關職業"
        ),
        
        GameType.RHYTHM to GameTypeCareerMap(
            gameType = GameType.RHYTHM,
            typeName = "音樂節奏",
            keySkills = listOf("節奏感", "音樂感知", "精準操作", "反應速度"),
            relatedCareers = listOf(
                "音樂家", "DJ", "音樂製作", "舞者",
                "音樂教師", "音效師", "遊戲音效設計"
            ),
            relatedMajors = listOf(
                "音樂", "音樂製作", "舞蹈", "表演藝術",
                "音效設計", "多媒體音樂"
            ),
            transferableSkills = "音樂遊戲培養的節奏感和音樂能力，適合音樂和表演相關職業"
        ),
        
        GameType.PUZZLE to GameTypeCareerMap(
            gameType = GameType.PUZZLE,
            typeName = "解謎遊戲",
            keySkills = listOf("邏輯思考", "問題解決", "創新思維", "耐心細心"),
            relatedCareers = listOf(
                "程式設計師", "遊戲設計師", "工程師", "研究員",
                "數學教師", "謎題設計師", "測試工程師"
            ),
            relatedMajors = listOf(
                "資訊工程", "遊戲設計", "數學", "工程",
                "物理", "邏輯學", "人工智慧"
            ),
            transferableSkills = "解謎遊戲培養的邏輯和問題解決能力，適合技術和研究相關職業"
        ),
        
        GameType.SPORTS to GameTypeCareerMap(
            gameType = GameType.SPORTS,
            typeName = "體育競技",
            keySkills = listOf("競爭意識", "規則理解", "團隊配合", "運動感知"),
            relatedCareers = listOf(
                "運動員", "體育教練", "體育記者", "賽事策劃",
                "運動行銷", "健身教練", "運動經紀"
            ),
            relatedMajors = listOf(
                "體育", "運動管理", "運動科學", "體育教育",
                "運動行銷", "運動傷害防護"
            ),
            transferableSkills = "體育遊戲培養的競爭意識和團隊精神，適合運動和團隊相關職業"
        )
    )
}

/**
 * 遊戲類型問題（多選）
 */
data class GameTypeQuestion(
    val id: Int,
    val question: String,
    val options: List<GameTypeOption>
)

data class GameTypeOption(
    val type: GameType,
    val description: String
)

/**
 * 遊戲技能問題（單選）
 */
data class GamingSkillQuestion(
    val id: Int,
    val question: String,
    val options: List<SkillOption>
)

data class SkillOption(
    val text: String,
    val skillType: GamingSkillType,
    val relatedCareerSkills: List<String>
)

/**
 * 遊戲動機問題
 */
data class GamingMotivationQuestion(
    val id: Int,
    val question: String,
    val options: List<MotivationOption>
)

data class MotivationOption(
    val text: String,
    val motivation: String,
    val careerImplication: String
)

/**
 * 遊戲類型與職涯對應
 */
data class GameTypeCareerMap(
    val gameType: GameType,
    val typeName: String,
    val keySkills: List<String>,
    val relatedCareers: List<String>,
    val relatedMajors: List<String>,
    val transferableSkills: String
)

