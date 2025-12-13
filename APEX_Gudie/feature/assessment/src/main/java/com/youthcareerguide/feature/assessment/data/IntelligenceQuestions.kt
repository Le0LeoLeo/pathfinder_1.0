package com.youthcareerguide.feature.assessment.data

/**
 * 多元智能測試題庫
 * 基於 Howard Gardner 的多元智能理論 (1983)
 * 
 * 八種智能類型：
 * - LINGUISTIC: 語言智能 - 對語言文字的敏感度
 * - LOGICAL: 邏輯數學智能 - 數學運算和邏輯推理能力
 * - SPATIAL: 空間智能 - 空間感知和視覺想像能力
 * - MUSICAL: 音樂智能 - 對音樂的感知和創作能力
 * - BODILY: 肢體動覺智能 - 身體協調和運動能力
 * - INTERPERSONAL: 人際智能 - 理解和與他人互動的能力
 * - INTRAPERSONAL: 內省智能 - 自我認識和反思能力
 * - NATURALISTIC: 自然智能 - 對自然環境的認識和親和力
 * 
 * 每種智能 3 題，共 24 題
 * 採用 5 分制：1=非常不符合, 2=不太符合, 3=普通, 4=符合, 5=非常符合
 */
object IntelligenceQuestions {
    
    val questions = listOf(
        // ========== LINGUISTIC (語言智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 1,
            question = "我擅長用文字表達自己的想法和感受",
            type = IntelligenceType.LINGUISTIC
        ),
        IntelligenceQuestion(
            id = 2,
            question = "我喜歡閱讀各種書籍，並能記住故事的細節",
            type = IntelligenceType.LINGUISTIC
        ),
        IntelligenceQuestion(
            id = 3,
            question = "我在寫作、演講或辯論方面表現出色",
            type = IntelligenceType.LINGUISTIC
        ),
        
        // ========== LOGICAL (邏輯數學智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 4,
            question = "我喜歡解決邏輯謎題和數學問題",
            type = IntelligenceType.LOGICAL
        ),
        IntelligenceQuestion(
            id = 5,
            question = "我善於分析因果關係，找出事物的規律",
            type = IntelligenceType.LOGICAL
        ),
        IntelligenceQuestion(
            id = 6,
            question = "我能快速理解抽象概念和複雜的推理過程",
            type = IntelligenceType.LOGICAL
        ),
        
        // ========== SPATIAL (空間智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 7,
            question = "我能在腦中想像物體的三維形狀和旋轉",
            type = IntelligenceType.SPATIAL
        ),
        IntelligenceQuestion(
            id = 8,
            question = "我擅長繪畫、設計或看懂地圖",
            type = IntelligenceType.SPATIAL
        ),
        IntelligenceQuestion(
            id = 9,
            question = "我對色彩、形狀和空間佈局很敏感",
            type = IntelligenceType.SPATIAL
        ),
        
        // ========== MUSICAL (音樂智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 10,
            question = "我能輕易辨別不同的音高、節奏和旋律",
            type = IntelligenceType.MUSICAL
        ),
        IntelligenceQuestion(
            id = 11,
            question = "我喜歡唱歌、演奏樂器或創作音樂",
            type = IntelligenceType.MUSICAL
        ),
        IntelligenceQuestion(
            id = 12,
            question = "音樂能強烈影響我的情緒和心情",
            type = IntelligenceType.MUSICAL
        ),
        
        // ========== BODILY (肢體動覺智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 13,
            question = "我在運動、舞蹈或體育活動中表現優秀",
            type = IntelligenceType.BODILY
        ),
        IntelligenceQuestion(
            id = 14,
            question = "我喜歡用手工製作、組裝或操作工具",
            type = IntelligenceType.BODILY
        ),
        IntelligenceQuestion(
            id = 15,
            question = "我的身體協調性和平衡感很好",
            type = IntelligenceType.BODILY
        ),
        
        // ========== INTERPERSONAL (人際智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 16,
            question = "我能敏銳察覺他人的情緒和感受",
            type = IntelligenceType.INTERPERSONAL
        ),
        IntelligenceQuestion(
            id = 17,
            question = "我擅長與不同性格的人相處和溝通",
            type = IntelligenceType.INTERPERSONAL
        ),
        IntelligenceQuestion(
            id = 18,
            question = "朋友常找我傾訴或尋求建議",
            type = IntelligenceType.INTERPERSONAL
        ),
        
        // ========== INTRAPERSONAL (內省智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 19,
            question = "我很了解自己的優點、缺點和情緒變化",
            type = IntelligenceType.INTRAPERSONAL
        ),
        IntelligenceQuestion(
            id = 20,
            question = "我喜歡獨處，反思自己的想法和經歷",
            type = IntelligenceType.INTRAPERSONAL
        ),
        IntelligenceQuestion(
            id = 21,
            question = "我有明確的人生目標和價值觀",
            type = IntelligenceType.INTRAPERSONAL
        ),
        
        // ========== NATURALISTIC (自然智能) - 3 題 ==========
        IntelligenceQuestion(
            id = 22,
            question = "我喜歡觀察和研究動植物或自然現象",
            type = IntelligenceType.NATURALISTIC
        ),
        IntelligenceQuestion(
            id = 23,
            question = "我關心環保議題，對大自然有深厚感情",
            type = IntelligenceType.NATURALISTIC
        ),
        IntelligenceQuestion(
            id = 24,
            question = "我能輕易分辨不同種類的植物、動物或礦物",
            type = IntelligenceType.NATURALISTIC
        )
    )
    
    /**
     * 智能類型描述
     */
    val typeDescriptions = mapOf(
        IntelligenceType.LINGUISTIC to IntelligenceTypeDescription(
            type = IntelligenceType.LINGUISTIC,
            name = "語言智能",
            description = "對語言文字有高度敏感，善於閱讀、寫作和口語表達",
            strengths = listOf(
                "閱讀理解能力強",
                "寫作和演講能力出色",
                "記憶力好，尤其是文字內容",
                "善於用語言說服和影響他人"
            ),
            suitableCarrers = listOf(
                "作家", "記者", "編輯", "律師", "教師",
                "翻譯", "主持人", "演說家", "公關"
            ),
            suitableMajors = listOf(
                "中文", "外文", "新聞", "法律", "教育",
                "傳播", "廣告", "公共關係"
            ),
            developmentTips = listOf(
                "多閱讀不同類型的書籍",
                "練習寫作日記或文章",
                "參加辯論或演講活動",
                "學習新語言"
            )
        ),
        
        IntelligenceType.LOGICAL to IntelligenceTypeDescription(
            type = IntelligenceType.LOGICAL,
            name = "邏輯數學智能",
            description = "善於數學運算、邏輯推理和問題解決",
            strengths = listOf(
                "數學和科學能力強",
                "邏輯思維清晰",
                "善於分析和歸納",
                "喜歡探究事物的規律"
            ),
            suitableCarrers = listOf(
                "科學家", "工程師", "程式設計師", "會計師",
                "數學家", "統計學家", "數據分析師", "經濟學家"
            ),
            suitableMajors = listOf(
                "數學", "物理", "化學", "資訊工程",
                "電機工程", "統計", "經濟", "會計"
            ),
            developmentTips = listOf(
                "解決數學和邏輯謎題",
                "學習程式設計",
                "參加科學競賽",
                "培養批判性思考"
            )
        ),
        
        IntelligenceType.SPATIAL to IntelligenceTypeDescription(
            type = IntelligenceType.SPATIAL,
            name = "空間智能",
            description = "對空間、色彩、形狀有高度感知，能在腦中想像和操作圖像",
            strengths = listOf(
                "視覺記憶力強",
                "方向感好",
                "藝術創作能力",
                "空間想像力豐富"
            ),
            suitableCarrers = listOf(
                "建築師", "設計師", "藝術家", "攝影師",
                "飛行員", "外科醫生", "動畫師", "室內設計師"
            ),
            suitableMajors = listOf(
                "建築", "設計", "美術", "多媒體設計",
                "工業設計", "航空", "醫學", "地理"
            ),
            developmentTips = listOf(
                "練習繪畫和設計",
                "玩拼圖和積木遊戲",
                "學習攝影或3D建模",
                "培養觀察力"
            )
        ),
        
        IntelligenceType.MUSICAL to IntelligenceTypeDescription(
            type = IntelligenceType.MUSICAL,
            name = "音樂智能",
            description = "對音高、節奏、旋律敏感，能創作和欣賞音樂",
            strengths = listOf(
                "辨別音高能力強",
                "節奏感好",
                "能快速學習樂器",
                "對音樂有深刻感受"
            ),
            suitableCarrers = listOf(
                "音樂家", "作曲家", "歌手", "音樂教師",
                "音效師", "DJ", "音樂治療師", "樂器製作師"
            ),
            suitableMajors = listOf(
                "音樂", "音樂教育", "作曲", "表演藝術",
                "音樂工程", "音樂治療"
            ),
            developmentTips = listOf(
                "學習演奏樂器",
                "參加合唱團或樂團",
                "嘗試作曲或編曲",
                "多聆聽不同風格的音樂"
            )
        ),
        
        IntelligenceType.BODILY to IntelligenceTypeDescription(
            type = IntelligenceType.BODILY,
            name = "肢體動覺智能",
            description = "身體協調性好，善於用身體表達和操作",
            strengths = listOf(
                "運動能力強",
                "手眼協調好",
                "動作學習快",
                "觸覺敏銳"
            ),
            suitableCarrers = listOf(
                "運動員", "舞者", "演員", "外科醫生",
                "技師", "廚師", "雕塑家", "物理治療師"
            ),
            suitableMajors = listOf(
                "體育", "舞蹈", "戲劇", "醫學",
                "物理治療", "職能治療", "烹飪藝術"
            ),
            developmentTips = listOf(
                "參加體育活動",
                "學習舞蹈或武術",
                "練習手工藝",
                "培養身體感知力"
            )
        ),
        
        IntelligenceType.INTERPERSONAL to IntelligenceTypeDescription(
            type = IntelligenceType.INTERPERSONAL,
            name = "人際智能",
            description = "善於理解和與他人互動，具有同理心和領導力",
            strengths = listOf(
                "同理心強",
                "溝通能力好",
                "善於團隊合作",
                "能影響和領導他人"
            ),
            suitableCarrers = listOf(
                "教師", "心理諮商師", "社工", "人力資源",
                "業務", "政治家", "公關", "活動策劃"
            ),
            suitableMajors = listOf(
                "教育", "心理學", "社會工作", "人力資源管理",
                "公共關係", "政治", "社會學", "輔導與諮商"
            ),
            developmentTips = listOf(
                "參加團體活動",
                "練習傾聽和同理",
                "擔任幹部或志工",
                "學習人際溝通技巧"
            )
        ),
        
        IntelligenceType.INTRAPERSONAL to IntelligenceTypeDescription(
            type = IntelligenceType.INTRAPERSONAL,
            name = "內省智能",
            description = "了解自己的情緒、動機和目標，善於自我反思",
            strengths = listOf(
                "自我認識深刻",
                "情緒管理能力強",
                "目標明確",
                "獨立思考能力"
            ),
            suitableCarrers = listOf(
                "心理學家", "哲學家", "作家", "研究員",
                "諮商師", "生涯規劃師", "企業家", "宗教工作者"
            ),
            suitableMajors = listOf(
                "心理學", "哲學", "神學", "文學",
                "諮商輔導", "社會學", "人類學"
            ),
            developmentTips = listOf(
                "寫反思日記",
                "練習冥想或正念",
                "設定個人目標",
                "探索自己的價值觀"
            )
        ),
        
        IntelligenceType.NATURALISTIC to IntelligenceTypeDescription(
            type = IntelligenceType.NATURALISTIC,
            name = "自然智能",
            description = "對自然環境敏感，善於觀察和分類動植物",
            strengths = listOf(
                "觀察力敏銳",
                "分類能力強",
                "對自然有親和力",
                "環保意識高"
            ),
            suitableCarrers = listOf(
                "生物學家", "環境科學家", "獸醫", "農藝師",
                "園藝師", "動物訓練師", "環保工作者", "地質學家"
            ),
            suitableMajors = listOf(
                "生物", "環境科學", "農業", "獸醫",
                "林業", "地質學", "海洋學", "生態學"
            ),
            developmentTips = listOf(
                "多接觸大自然",
                "飼養寵物或種植植物",
                "參加環保活動",
                "學習生物或地理知識"
            )
        )
    )
}

/**
 * 智能類型詳細描述
 */
data class IntelligenceTypeDescription(
    val type: IntelligenceType,
    val name: String,
    val description: String,
    val strengths: List<String>,
    val suitableCarrers: List<String>,
    val suitableMajors: List<String>,
    val developmentTips: List<String>
)

