package com.youthcareerguide.feature.assessment.data

/**
 * Holland 職業興趣測試題庫
 * 基於 John Holland 的職業選擇理論（RIASEC Model）
 * 
 * 六種職業興趣類型：
 * - R (Realistic) 實際型：喜歡動手操作、使用工具
 * - I (Investigative) 研究型：喜歡觀察、學習、分析
 * - A (Artistic) 藝術型：喜歡創作、表達、創新
 * - S (Social) 社會型：喜歡幫助他人、與人互動
 * - E (Enterprising) 企業型：喜歡領導、說服、經營
 * - C (Conventional) 常規型：喜歡組織、整理、遵循規則
 * 
 * 每種類型 5 題，共 30 題
 */
object HollandQuestions {
    
    val questions = listOf(
        // ========== R (Realistic) 實際型 - 5 題 ==========
        HollandQuestion(
            id = 1,
            question = "我喜歡修理壞掉的電器或機械設備",
            type = HollandType.R
        ),
        HollandQuestion(
            id = 2,
            question = "我喜歡操作機器、工具或戶外設備",
            type = HollandType.R
        ),
        HollandQuestion(
            id = 3,
            question = "我喜歡組裝模型、拼裝家具或製作手工藝品",
            type = HollandType.R
        ),
        HollandQuestion(
            id = 4,
            question = "我喜歡運動、健身或戶外活動（登山、露營等）",
            type = HollandType.R
        ),
        HollandQuestion(
            id = 5,
            question = "我對汽車、飛機、機器人等機械原理很感興趣",
            type = HollandType.R
        ),
        
        // ========== I (Investigative) 研究型 - 5 題 ==========
        HollandQuestion(
            id = 6,
            question = "我喜歡研究科學問題，探索事物的原理",
            type = HollandType.I
        ),
        HollandQuestion(
            id = 7,
            question = "我喜歡閱讀科學、技術或哲學類的書籍",
            type = HollandType.I
        ),
        HollandQuestion(
            id = 8,
            question = "我喜歡做實驗，驗證自己的想法或假設",
            type = HollandType.I
        ),
        HollandQuestion(
            id = 9,
            question = "我喜歡分析數據、解決邏輯問題或數學題",
            type = HollandType.I
        ),
        HollandQuestion(
            id = 10,
            question = "我對宇宙、生物、化學等自然科學充滿好奇",
            type = HollandType.I
        ),
        
        // ========== A (Artistic) 藝術型 - 5 題 ==========
        HollandQuestion(
            id = 11,
            question = "我喜歡畫畫、設計或其他藝術創作",
            type = HollandType.A
        ),
        HollandQuestion(
            id = 12,
            question = "我喜歡寫作、寫詩或創作故事",
            type = HollandType.A
        ),
        HollandQuestion(
            id = 13,
            question = "我喜歡音樂、唱歌或演奏樂器",
            type = HollandType.A
        ),
        HollandQuestion(
            id = 14,
            question = "我喜歡表演、戲劇或用身體語言表達情感",
            type = HollandType.A
        ),
        HollandQuestion(
            id = 15,
            question = "我喜歡攝影、拍影片或剪輯視頻",
            type = HollandType.A
        ),
        
        // ========== S (Social) 社會型 - 5 題 ==========
        HollandQuestion(
            id = 16,
            question = "我喜歡幫助別人解決問題或提供建議",
            type = HollandType.S
        ),
        HollandQuestion(
            id = 17,
            question = "我喜歡教導他人或分享我的知識",
            type = HollandType.S
        ),
        HollandQuestion(
            id = 18,
            question = "我喜歡參與志工活動或社區服務",
            type = HollandType.S
        ),
        HollandQuestion(
            id = 19,
            question = "我喜歡與人交流，了解他們的想法和感受",
            type = HollandType.S
        ),
        HollandQuestion(
            id = 20,
            question = "我喜歡照顧他人，關心朋友和家人",
            type = HollandType.S
        ),
        
        // ========== E (Enterprising) 企業型 - 5 題 ==========
        HollandQuestion(
            id = 21,
            question = "我喜歡領導團隊，組織和指揮活動",
            type = HollandType.E
        ),
        HollandQuestion(
            id = 22,
            question = "我喜歡說服他人接受我的想法或建議",
            type = HollandType.E
        ),
        HollandQuestion(
            id = 23,
            question = "我喜歡銷售產品或推廣想法",
            type = HollandType.E
        ),
        HollandQuestion(
            id = 24,
            question = "我喜歡挑戰，追求成功和成就感",
            type = HollandType.E
        ),
        HollandQuestion(
            id = 25,
            question = "我對經營、創業或管理很感興趣",
            type = HollandType.E
        ),
        
        // ========== C (Conventional) 常規型 - 5 題 ==========
        HollandQuestion(
            id = 26,
            question = "我喜歡整理資料、分類檔案或管理文件",
            type = HollandType.C
        ),
        HollandQuestion(
            id = 27,
            question = "我喜歡按照規則和程序做事",
            type = HollandType.C
        ),
        HollandQuestion(
            id = 28,
            question = "我喜歡處理數字、表格或數據輸入工作",
            type = HollandType.C
        ),
        HollandQuestion(
            id = 29,
            question = "我喜歡有條理、有秩序的工作環境",
            type = HollandType.C
        ),
        HollandQuestion(
            id = 30,
            question = "我擅長注意細節，確保工作準確無誤",
            type = HollandType.C
        )
    )
    
    /**
     * Holland 類型描述
     */
    val typeDescriptions = mapOf(
        HollandType.R to HollandTypeDescription(
            type = HollandType.R,
            name = "實際型 (Realistic)",
            characteristics = listOf(
                "喜歡動手操作和使用工具",
                "偏好戶外或體力活動",
                "務實、坦率、謙遜",
                "喜歡具體的任務和明確的目標"
            ),
            suitableCarrers = listOf(
                "機械工程師", "電機工程師", "建築師", "飛機維修技師",
                "汽車技師", "木工", "廚師", "運動員", "農業技術員"
            ),
            suitableMajors = listOf(
                "機械工程", "電機工程", "土木工程", "建築",
                "航空工程", "農業", "體育", "工業設計"
            )
        ),
        
        HollandType.I to HollandTypeDescription(
            type = HollandType.I,
            name = "研究型 (Investigative)",
            characteristics = listOf(
                "喜歡觀察、學習和分析",
                "善於邏輯思考和問題解決",
                "好奇、理性、獨立",
                "喜歡抽象思考和理論研究"
            ),
            suitableCarrers = listOf(
                "科學家", "醫生", "研究員", "程式設計師",
                "數據分析師", "藥劑師", "心理學家", "實驗室技術員"
            ),
            suitableMajors = listOf(
                "物理", "化學", "生物", "醫學", "藥學",
                "數學", "資訊工程", "心理學", "環境科學"
            )
        ),
        
        HollandType.A to HollandTypeDescription(
            type = HollandType.A,
            name = "藝術型 (Artistic)",
            characteristics = listOf(
                "喜歡創作和自我表達",
                "富有想像力和創造力",
                "獨立、感性、理想主義",
                "重視美感和個性"
            ),
            suitableCarrers = listOf(
                "設計師", "藝術家", "作家", "音樂家",
                "攝影師", "演員", "導演", "動畫師", "建築師"
            ),
            suitableMajors = listOf(
                "美術", "設計", "音樂", "戲劇", "電影",
                "文學", "建築", "多媒體設計", "時裝設計"
            )
        ),
        
        HollandType.S to HollandTypeDescription(
            type = HollandType.S,
            name = "社會型 (Social)",
            characteristics = listOf(
                "喜歡與人互動和幫助他人",
                "善於溝通和理解他人",
                "友善、合作、有同理心",
                "重視人際關係和團隊合作"
            ),
            suitableCarrers = listOf(
                "教師", "輔導員", "社工", "護士",
                "人力資源", "客服", "心理諮商師", "公關"
            ),
            suitableMajors = listOf(
                "教育", "社會工作", "護理", "心理學",
                "輔導與諮商", "人力資源管理", "公共關係", "社會學"
            )
        ),
        
        HollandType.E to HollandTypeDescription(
            type = HollandType.E,
            name = "企業型 (Enterprising)",
            characteristics = listOf(
                "喜歡領導和影響他人",
                "善於說服和談判",
                "自信、積極、有野心",
                "喜歡挑戰和競爭"
            ),
            suitableCarrers = listOf(
                "經理", "銷售", "律師", "企業家",
                "政治家", "行銷", "房地產經紀", "保險業務"
            ),
            suitableMajors = listOf(
                "工商管理", "市場營銷", "法律", "政治",
                "經濟", "國際貿易", "企業管理", "財務金融"
            )
        ),
        
        HollandType.C to HollandTypeDescription(
            type = HollandType.C,
            name = "常規型 (Conventional)",
            characteristics = listOf(
                "喜歡有序和結構化的工作",
                "重視規則和程序",
                "細心、謹慎、有條理",
                "擅長處理細節和數據"
            ),
            suitableCarrers = listOf(
                "會計師", "銀行職員", "秘書", "圖書管理員",
                "檔案管理員", "數據輸入員", "行政助理", "審計師"
            ),
            suitableMajors = listOf(
                "會計", "財務", "統計", "圖書館學",
                "商業管理", "行政管理", "資訊管理", "經濟"
            )
        )
    )
}

/**
 * Holland 類型詳細描述
 */
data class HollandTypeDescription(
    val type: HollandType,
    val name: String,
    val characteristics: List<String>,
    val suitableCarrers: List<String>,
    val suitableMajors: List<String>
)

