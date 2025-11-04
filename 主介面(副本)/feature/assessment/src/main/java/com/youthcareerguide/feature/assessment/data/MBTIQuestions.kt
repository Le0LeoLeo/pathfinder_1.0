package com.youthcareerguide.feature.assessment.data

/**
 * MBTI 測試題庫
 * 基於 Myers-Briggs Type Indicator 理論
 * 共 40 題，每個維度 10 題
 * 
 * 使用 4 選項李克特量表：
 * - 非常傾向A (給A類型 3分)
 * - 較傾向A (給A類型 1分)
 * - 較傾向B (給B類型 1分)
 * - 非常傾向B (給B類型 3分)
 */
object MBTIQuestions {
    
    val questions = listOf(
        // ========== E/I 維度 (能量來源) - 10 題 ==========
        MBTIQuestion(
            id = 1,
            question = "在聚會中，你通常：",
            optionA = "主動與多人交談，享受熱鬧的氛圍",
            optionB = "更喜歡與少數人深入交流",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 2,
            question = "休息日你更喜歡：",
            optionA = "出去見朋友，參加活動",
            optionB = "在家休息，做自己的事情",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 3,
            question = "當你遇到問題時：",
            optionA = "喜歡和別人討論，聽取意見",
            optionB = "更傾向於自己思考解決",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 4,
            question = "工作或學習時，你更喜歡：",
            optionA = "團隊合作，與他人互動",
            optionB = "獨立完成，專注在自己的任務上",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 5,
            question = "你是否容易與陌生人開啟對話？",
            optionA = "是的，我很容易就能打開話題",
            optionB = "不太容易，需要一些時間熱身",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 6,
            question = "參加社交活動後，你通常感覺：",
            optionA = "充滿活力，想繼續社交",
            optionB = "有些疲憊，需要獨處恢復",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 7,
            question = "你更喜歡的學習方式是：",
            optionA = "小組討論、互動學習",
            optionB = "自己閱讀、獨立思考",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 8,
            question = "打電話和發訊息，你更喜歡：",
            optionA = "打電話，直接溝通",
            optionB = "發訊息，有時間思考",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 9,
            question = "朋友圈的大小：",
            optionA = "我有很多朋友和熟人",
            optionB = "我有少數幾個深交的朋友",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        MBTIQuestion(
            id = 10,
            question = "在課堂上，你更可能：",
            optionA = "積極發言，參與討論",
            optionB = "安靜聽講，做筆記",
            dimension = MBTIDimension.EI,
            scoreTypeA = MBTIScore.E,
            scoreTypeB = MBTIScore.I
        ),
        
        // ========== S/N 維度 (認知方式) - 10 題 ==========
        MBTIQuestion(
            id = 11,
            question = "學習新知識時，你更注重：",
            optionA = "具體的事實和步驟",
            optionB = "整體概念和理論",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 12,
            question = "你更喜歡的工作方式是：",
            optionA = "按照既定的流程和規範",
            optionB = "嘗試新方法，創新改進",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 13,
            question = "描述一個物品時，你會：",
            optionA = "詳細說明它的外觀、尺寸、功能",
            optionB = "強調它的意義和可能用途",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 14,
            question = "你更相信：",
            optionA = "實際經驗和已證實的方法",
            optionB = "直覺和新的可能性",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 15,
            question = "閱讀時，你更關注：",
            optionA = "具體的細節和例子",
            optionB = "背後的含義和啟示",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 16,
            question = "做事時，你更傾向於：",
            optionA = "一步一步按部就班",
            optionB = "跳躍式思考，先看大局",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 17,
            question = "你更擅長記住：",
            optionA = "具體的事實、日期、名字",
            optionB = "概念、理論、整體印象",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 18,
            question = "面對問題，你會：",
            optionA = "用過去的經驗來解決",
            optionB = "想出創新的解決方案",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 19,
            question = "你更喜歡的課程是：",
            optionA = "實務操作、應用型課程",
            optionB = "理論探討、概念型課程",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        MBTIQuestion(
            id = 20,
            question = "規劃旅行時，你會：",
            optionA = "詳細安排每個景點和時間",
            optionB = "大概計劃，保留彈性空間",
            dimension = MBTIDimension.SN,
            scoreTypeA = MBTIScore.S,
            scoreTypeB = MBTIScore.N
        ),
        
        // ========== T/F 維度 (判斷方式) - 10 題 ==========
        MBTIQuestion(
            id = 21,
            question = "做決定時，你更看重：",
            optionA = "邏輯分析和客觀事實",
            optionB = "個人價值觀和他人感受",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 22,
            question = "評價一件事，你更關注：",
            optionA = "是否合理、有效率",
            optionB = "是否公平、對人有益",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 23,
            question = "當朋友遇到困難，你會：",
            optionA = "分析問題，提供解決方案",
            optionB = "先給予情感支持和安慰",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 24,
            question = "你認為一個好的決定應該：",
            optionA = "基於客觀分析，邏輯嚴密",
            optionB = "考慮所有人的感受和需求",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 25,
            question = "批評別人時，你會：",
            optionA = "直接指出問題所在",
            optionB = "顧慮對方感受，委婉表達",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 26,
            question = "職涯選擇中，你更看重：",
            optionA = "薪資、發展前景、專業性",
            optionB = "工作意義、團隊氛圍、幫助他人",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 27,
            question = "別人說你是：",
            optionA = "理性、客觀、講道理",
            optionB = "溫暖、體貼、善解人意",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 28,
            question = "解決衝突時，你傾向：",
            optionA = "找出對錯，講清道理",
            optionB = "化解矛盾，維護關係",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 29,
            question = "你更容易被說服的方式是：",
            optionA = "數據、證據、邏輯推理",
            optionB = "故事、情感、真誠態度",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        MBTIQuestion(
            id = 30,
            question = "團隊合作中，你更重視：",
            optionA = "效率和結果",
            optionB = "和諧和合作氛圍",
            dimension = MBTIDimension.TF,
            scoreTypeA = MBTIScore.T,
            scoreTypeB = MBTIScore.F
        ),
        
        // ========== J/P 維度 (生活方式) - 10 題 ==========
        MBTIQuestion(
            id = 31,
            question = "你的房間/書桌通常是：",
            optionA = "整齊有序，物品有固定位置",
            optionB = "有些凌亂，但自己知道在哪",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 32,
            question = "處理任務時，你傾向：",
            optionA = "提前計劃，按時完成",
            optionB = "靈活應對，最後衝刺",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 33,
            question = "你更喜歡的日程安排是：",
            optionA = "事先安排好，按計劃執行",
            optionB = "保持彈性，隨機應變",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 34,
            question = "面對截止日期，你通常：",
            optionA = "早早開始，留有餘地",
            optionB = "接近期限才有動力",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 35,
            question = "購物時，你會：",
            optionA = "列清單，按需購買",
            optionB = "隨意逛逛，看到喜歡就買",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 36,
            question = "做決定時，你傾向：",
            optionA = "快速決定，然後執行",
            optionB = "保持開放，看看還有什麼選項",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 37,
            question = "你的工作方式是：",
            optionA = "制定計劃，逐步推進",
            optionB = "靈活調整，隨時改變方向",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 38,
            question = "學期開始時，你會：",
            optionA = "制定學習計劃和目標",
            optionB = "走一步算一步，順其自然",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 39,
            question = "你更喜歡的狀態是：",
            optionA = "事情都安排好，心裡踏實",
            optionB = "保持多種可能性，充滿探索",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        ),
        MBTIQuestion(
            id = 40,
            question = "別人眼中的你是：",
            optionA = "有條理、可靠、守時",
            optionB = "隨和、靈活、適應力強",
            dimension = MBTIDimension.JP,
            scoreTypeA = MBTIScore.J,
            scoreTypeB = MBTIScore.P
        )
    )
}


