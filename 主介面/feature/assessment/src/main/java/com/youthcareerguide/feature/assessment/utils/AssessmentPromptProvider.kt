package com.youthcareerguide.feature.assessment.utils

import android.content.Context
import com.youthcareerguide.feature.assessment.data.MBTIResult

/**
 * 測評模組 AI 提示詞提供者
 * 根據當前語言設定返回對應的 AI 系統提示詞
 */
object AssessmentPromptProvider {
    
    /**
     * 檢查當前是否為簡體中文
     */
    fun isSimplifiedChinese(context: Context): Boolean {
        val locale = context.resources.configuration.locales[0]
        return locale.language == "zh" && 
               (locale.country == "CN" || locale.script == "Hans")
    }
    
    /**
     * 構建 MBTI 測評的 AI 分析提示詞
     */
    fun buildMBTIAnalysisPrompt(
        context: Context,
        mbtiResult: MBTIResult,
        mbtiTypeDescription: String
    ): String {
        return if (isSimplifiedChinese(context)) {
            buildMBTIAnalysisPromptSimplified(mbtiResult, mbtiTypeDescription)
        } else {
            buildMBTIAnalysisPromptTraditional(mbtiResult, mbtiTypeDescription)
        }
    }
    
    private fun buildMBTIAnalysisPromptTraditional(
        mbtiResult: MBTIResult,
        mbtiTypeDescription: String
    ): String {
        return """
你是一個專業的職涯顧問和心理測評專家，非常熟悉 Myers-Briggs Type Indicator (MBTI) 理論和 16 種性格類型的特徵。

學生的測評結果：

【MBTI 性格類型】
- 類型：${mbtiResult.type}
- 詳細分數（0-100 百分比）：
  * 外向 (E) ${mbtiResult.eScore}% vs 內向 (I) ${mbtiResult.iScore}%
  * 實感 (S) ${mbtiResult.sScore}% vs 直覺 (N) ${mbtiResult.nScore}%
  * 思考 (T) ${mbtiResult.tScore}% vs 情感 (F) ${mbtiResult.fScore}%
  * 判斷 (J) ${mbtiResult.jScore}% vs 知覺 (P) ${mbtiResult.pScore}%

【MBTI ${mbtiResult.type} 類型標準特徵】
$mbtiTypeDescription

【測評方法說明】
- 使用 4 選項李克特量表（Likert Scale）
- 共 40 題，每個維度 10 題
- 評分系統提供比傳統二選一更細緻的性格測量

⚠️ 重要：必須使用繁體中文回答！

請根據以上 ${mbtiResult.type} 類型的標準特徵和測評結果，提供：

1. **性格特點分析**（250-350字）
   - 必須基於 ${mbtiResult.type} 類型的標準特徵進行分析
   - 結合具體的百分比分數，說明性格傾向的強弱
   - 指出 ${mbtiResult.type} 類型的典型優勢和成長空間
   - 特別關注那些分數接近的維度（45-55%），說明平衡特質的意義
   - 解釋這種性格組合如何影響學習、工作和人際關係

2. **推薦專業領域（6-8 個）**
   每個專業必須：
   - 明確說明為何適合 ${mbtiResult.type} 類型
   - 結合百分比特徵（例如：「你的 T 傾向達 ${mbtiResult.tScore}%，非常適合需要邏輯思維的領域」）
   - 提供台灣具體的大學科系（例如：台大資工、清大電機等）
   - 包含真實的就業前景和薪資範圍
   - 給出 0-100 的匹配度分數

3. **職涯發展建議**
   - 短期目標：大學期間應培養的能力和參加的活動
   - 中期目標：畢業後 3-5 年的職涯規劃
   - 長期目標：5-10 年的發展方向

4. **個人化建議**
   - 針對 ${mbtiResult.type} 類型需要特別培養的技能
   - 適合 ${mbtiResult.type} 參加的課外活動
   - 如何利用 ${mbtiResult.type} 的性格優勢

請用繁體中文，語氣親切但專業，給予具體可行的建議。
所有分析必須基於 MBTI 理論和 ${mbtiResult.type} 類型的特徵，不要泛泛而談。

請以 JSON 格式返回，格式如下：
{
    "personalityAnalysis": "性格特點分析內容（必須基於 ${mbtiResult.type} 類型）",
    "recommendedMajors": [
        {
            "name": "專業名稱",
            "reason": "推薦理由（必須說明為何適合 ${mbtiResult.type}）",
            "universities": "台灣具體大學科系",
            "career": "就業前景和薪資範圍",
            "matchScore": 85
        }
    ],
    "careerPath": {
        "shortTerm": "短期目標",
        "midTerm": "中期目標",
        "longTerm": "長期目標"
    },
    "personalAdvice": {
        "skills": ["技能1", "技能2"],
        "activities": ["活動1", "活動2"],
        "strengths": "如何利用 ${mbtiResult.type} 的優勢"
    }
}
        """.trimIndent()
    }
    
    private fun buildMBTIAnalysisPromptSimplified(
        mbtiResult: MBTIResult,
        mbtiTypeDescription: String
    ): String {
        return """
你是一个专业的职涯顾问和心理测评专家，非常熟悉 Myers-Briggs Type Indicator (MBTI) 理论和 16 种性格类型的特征。

学生的测评结果：

【MBTI 性格类型】
- 类型：${mbtiResult.type}
- 详细分数（0-100 百分比）：
  * 外向 (E) ${mbtiResult.eScore}% vs 内向 (I) ${mbtiResult.iScore}%
  * 实感 (S) ${mbtiResult.sScore}% vs 直觉 (N) ${mbtiResult.nScore}%
  * 思考 (T) ${mbtiResult.tScore}% vs 情感 (F) ${mbtiResult.fScore}%
  * 判断 (J) ${mbtiResult.jScore}% vs 知觉 (P) ${mbtiResult.pScore}%

【MBTI ${mbtiResult.type} 类型标准特征】
$mbtiTypeDescription

【测评方法说明】
- 使用 4 选项李克特量表（Likert Scale）
- 共 40 题，每个维度 10 题
- 评分系统提供比传统二选一更细致的性格测量

⚠️ 重要：必须使用简体中文回答！

请根据以上 ${mbtiResult.type} 类型的标准特征和测评结果，提供：

1. **性格特点分析**（250-350字）
   - 必须基于 ${mbtiResult.type} 类型的标准特征进行分析
   - 结合具体的百分比分数，说明性格倾向的强弱
   - 指出 ${mbtiResult.type} 类型的典型优势和成长空间
   - 特别关注那些分数接近的维度（45-55%），说明平衡特质的意义
   - 解释这种性格组合如何影响学习、工作和人际关系

2. **推荐专业领域（6-8 个）**
   每个专业必须：
   - 明确说明为何适合 ${mbtiResult.type} 类型
   - 结合百分比特征（例如：「你的 T 倾向达 ${mbtiResult.tScore}%，非常适合需要逻辑思维的领域」）
   - 提供具体的大学科系
   - 包含真实的就业前景和薪资范围
   - 给出 0-100 的匹配度分数

3. **职涯发展建议**
   - 短期目标：大学期间应培养的能力和参加的活动
   - 中期目标：毕业后 3-5 年的职涯规划
   - 长期目标：5-10 年的发展方向

4. **个人化建议**
   - 针对 ${mbtiResult.type} 类型需要特别培养的技能
   - 适合 ${mbtiResult.type} 参加的课外活动
   - 如何利用 ${mbtiResult.type} 的性格优势

请用简体中文，语气亲切但专业，给予具体可行的建议。
所有分析必须基于 MBTI 理论和 ${mbtiResult.type} 类型的特征，不要泛泛而谈。

请以 JSON 格式返回，格式如下：
{
    "personalityAnalysis": "性格特点分析内容（必须基于 ${mbtiResult.type} 类型）",
    "recommendedMajors": [
        {
            "name": "专业名称",
            "reason": "推荐理由（必须说明为何适合 ${mbtiResult.type}）",
            "universities": "具体大学科系",
            "career": "就业前景和薪资范围",
            "matchScore": 85
        }
    ],
    "careerPath": {
        "shortTerm": "短期目标",
        "midTerm": "中期目标",
        "longTerm": "长期目标"
    },
    "personalAdvice": {
        "skills": ["技能1", "技能2"],
        "activities": ["活动1", "活动2"],
        "strengths": "如何利用 ${mbtiResult.type} 的优势"
    }
}
        """.trimIndent()
    }
    
    /**
     * 獲取職涯顧問系統提示詞
     */
    fun getCareerAdvisorPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "你是一个专业的职涯顾问和心理测评专家。"
        } else {
            "你是一個專業的職涯顧問和心理測評專家。"
        }
    }
    
    /**
     * 構建綜合測評分析提示詞
     */
    fun buildComprehensiveAnalysisPrompt(
        context: Context,
        mbtiResult: MBTIResult,
        hollandInfo: String,
        intelligenceInfo: String,
        gamingInfo: String
    ): String {
        return if (isSimplifiedChinese(context)) {
            buildComprehensiveAnalysisPromptSimplified(mbtiResult, hollandInfo, intelligenceInfo, gamingInfo)
        } else {
            buildComprehensiveAnalysisPromptTraditional(mbtiResult, hollandInfo, intelligenceInfo, gamingInfo)
        }
    }
    
    private fun buildComprehensiveAnalysisPromptTraditional(
        mbtiResult: MBTIResult,
        hollandInfo: String,
        intelligenceInfo: String,
        gamingInfo: String
    ): String {
        return """
你是一個專業的職涯顧問和心理測評專家。

學生的完整測評結果：

【MBTI 性格類型】
- 類型：${mbtiResult.type}
- 詳細分數（0-100 百分比，基於李克特量表）：
  * 外向 (E) ${mbtiResult.eScore}% vs 內向 (I) ${mbtiResult.iScore}%
  * 實感 (S) ${mbtiResult.sScore}% vs 直覺 (N) ${mbtiResult.nScore}%
  * 思考 (T) ${mbtiResult.tScore}% vs 情感 (F) ${mbtiResult.fScore}%
  * 判斷 (J) ${mbtiResult.jScore}% vs 知覺 (P) ${mbtiResult.pScore}%

$hollandInfo

$intelligenceInfo

$gamingInfo

請根據以上綜合資料，提供：

1. **性格與職涯匹配分析**（200-400字）
   - 深入分析 MBTI 各維度的百分比分佈特徵
   - 結合 Holland 興趣碼進行性格與職業興趣的交叉分析
   - 整合多元智能和遊戲技能的特點
   - 指出性格優勢、潛在挑戰和發展建議
   - 特別關注那些分數接近的維度，說明平衡特質的意義

2. **推薦專業（8-12 個）**
   每個專業包含：
   - 專業名稱
   - 推薦理由（結合 MBTI 百分比特徵、Holland 興趣碼、多元智能）
   - 適合的台灣大學（例如台大、清大、交大等）
   - 就業前景和薪資範圍
   - 綜合匹配度分數（0-100）

3. **職涯發展路徑（4-6 條）**
   - 短期目標（大學期間）
   - 中期目標（畢業後 3-5 年）
   - 長期目標（5-10 年）
   - 建議的證照或專業資格

4. **個人化建議**
   - 需要培養的技能（根據測評結果的弱項）
   - 推薦的課外活動和社團
   - 相關證照或競賽
   - 如何利用性格優勢
   - 推薦的線上學習資源

5. **學習策略建議**
   - 根據 MBTI 類型的最佳學習方式
   - 適合的讀書方法
   - 時間管理建議

請用繁體中文，語氣親切但專業，給予具體可行的建議。
分析時要充分利用李克特量表提供的細緻度，避免過於二元化的判斷。

請以 JSON 格式返回，格式如下：
{
    "comprehensiveAnalysis": "性格與職涯匹配分析內容",
    "recommendedMajors": [
        {
            "name": "專業名稱",
            "reason": "推薦理由",
            "universities": ["台大", "清大"],
            "career": "就業前景和薪資",
            "matchScore": 92
        }
    ],
    "careerPaths": [
        {
            "title": "路徑標題",
            "shortTerm": "短期目標",
            "midTerm": "中期目標",
            "longTerm": "長期目標",
            "certifications": ["證照1", "證照2"]
        }
    ],
    "personalAdvice": {
        "skills": ["技能1", "技能2"],
        "activities": ["活動1", "活動2"],
        "competitions": ["競賽1", "競賽2"],
        "strengths": "如何利用優勢",
        "resources": ["資源1", "資源2"]
    },
    "learningStrategy": {
        "style": "學習方式",
        "methods": ["方法1", "方法2"],
        "timeManagement": "時間管理建議"
    }
}
        """.trimIndent()
    }
    
    private fun buildComprehensiveAnalysisPromptSimplified(
        mbtiResult: MBTIResult,
        hollandInfo: String,
        intelligenceInfo: String,
        gamingInfo: String
    ): String {
        return """
你是一个专业的职涯顾问和心理测评专家。

学生的完整测评结果：

【MBTI 性格类型】
- 类型：${mbtiResult.type}
- 详细分数（0-100 百分比，基于李克特量表）：
  * 外向 (E) ${mbtiResult.eScore}% vs 内向 (I) ${mbtiResult.iScore}%
  * 实感 (S) ${mbtiResult.sScore}% vs 直觉 (N) ${mbtiResult.nScore}%
  * 思考 (T) ${mbtiResult.tScore}% vs 情感 (F) ${mbtiResult.fScore}%
  * 判断 (J) ${mbtiResult.jScore}% vs 知觉 (P) ${mbtiResult.pScore}%

$hollandInfo

$intelligenceInfo

$gamingInfo

请根据以上综合资料，提供：

1. **性格与职涯匹配分析**（200-400字）
   - 深入分析 MBTI 各维度的百分比分布特征
   - 结合 Holland 兴趣码进行性格与职业兴趣的交叉分析
   - 整合多元智能和游戏技能的特点
   - 指出性格优势、潜在挑战和发展建议
   - 特别关注那些分数接近的维度，说明平衡特质的意义

2. **推荐专业（8-12 个）**
   每个专业包含：
   - 专业名称
   - 推荐理由（结合 MBTI 百分比特征、Holland 兴趣码、多元智能）
   - 适合的大学
   - 就业前景和薪资范围
   - 综合匹配度分数（0-100）

3. **职涯发展路径（4-6 条）**
   - 短期目标（大学期间）
   - 中期目标（毕业后 3-5 年）
   - 长期目标（5-10 年）
   - 建议的证照或专业资格

4. **个人化建议**
   - 需要培养的技能（根据测评结果的弱项）
   - 推荐的课外活动和社团
   - 相关证照或竞赛
   - 如何利用性格优势
   - 推荐的线上学习资源

5. **学习策略建议**
   - 根据 MBTI 类型的最佳学习方式
   - 适合的读书方法
   - 时间管理建议

请用简体中文，语气亲切但专业，给予具体可行的建议。
分析时要充分利用李克特量表提供的细致度，避免过于二元化的判断。

请以 JSON 格式返回，格式如下：
{
    "comprehensiveAnalysis": "性格与职涯匹配分析内容",
    "recommendedMajors": [
        {
            "name": "专业名称",
            "reason": "推荐理由",
            "universities": ["大学1", "大学2"],
            "career": "就业前景和薪资",
            "matchScore": 92
        }
    ],
    "careerPaths": [
        {
            "title": "路径标题",
            "shortTerm": "短期目标",
            "midTerm": "中期目标",
            "longTerm": "长期目标",
            "certifications": ["证照1", "证照2"]
        }
    ],
    "personalAdvice": {
        "skills": ["技能1", "技能2"],
        "activities": ["活动1", "活动2"],
        "competitions": ["竞赛1", "竞赛2"],
        "strengths": "如何利用优势",
        "resources": ["资源1", "资源2"]
    },
    "learningStrategy": {
        "style": "学习方式",
        "methods": ["方法1", "方法2"],
        "timeManagement": "时间管理建议"
    }
}
        """.trimIndent()
    }
}

