package com.youthcareerguide.feature.assessment.service

import android.content.Context
import android.util.Log
import com.youthcareerguide.feature.assessment.data.AssessmentResult
import com.youthcareerguide.feature.assessment.data.MBTIResult
import com.youthcareerguide.feature.assessment.utils.AssessmentPromptProvider
import org.json.JSONObject

/**
 * 測評分析服務
 * 整合 DeepSeek AI 進行綜合測評分析
 */
class AssessmentAnalysisService {
    
    companion object {
        private const val TAG = "AssessmentAnalysis"
    }
    
    /**
     * 構建 MBTI 測評的 AI 分析提示詞
     * 
     * 使用 4 選項李克特量表的詳細結果進行分析
     * 
     * @param context 用於獲取當前語言設定
     * @param mbtiResult MBTI 測評結果
     * @param assessmentResult 完整測評結果
     */
    fun buildMBTIAnalysisPrompt(
        context: Context,
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ): String {
        // 获取 MBTI 类型的标准描述
        val mbtiTypeDescription = getMBTITypeDescription(mbtiResult.type)
        
        // 使用 AssessmentPromptProvider 根據語言設定返回對應的提示詞
        return AssessmentPromptProvider.buildMBTIAnalysisPrompt(
            context,
            mbtiResult,
            mbtiTypeDescription
        )
    }
    
    /**
     * 構建 MBTI 測評的 AI 分析提示詞（不帶 Context，使用繁體中文）
     * 保留此方法以保持向後兼容
     */
    @Deprecated("Use buildMBTIAnalysisPrompt(context, mbtiResult, assessmentResult) instead")
    fun buildMBTIAnalysisPrompt(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ): String {
        // 获取 MBTI 类型的标准描述
        val mbtiTypeDescription = getMBTITypeDescription(mbtiResult.type)
        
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
    
    /**
     * 獲取 MBTI 類型的標準描述
     * 基於 Myers-Briggs Type Indicator 理論
     */
    private fun getMBTITypeDescription(type: String): String {
        return when (type) {
            "ISTJ" -> """
            ISTJ（檢查員/督導者）：
            - 可靠、實際、注重細節的組織者
            - 重視傳統和秩序，喜歡按計劃行事
            - 責任感強，認真負責，追求準確性
            - 擅長邏輯分析和事實管理
            - 適合需要精確度和系統化的工作
            - 典型職業：會計師、審計師、行政管理、法律、工程等
            """.trimIndent()
            
            "ISFJ" -> """
            ISFJ（守護者/保護者）：
            - 溫暖、謹慎、忠誠的支持者
            - 關注他人需求，樂於助人
            - 實際且注重細節，認真負責
            - 重視傳統和穩定性
            - 適合需要照顧和支持他人的工作
            - 典型職業：護理、教育、社工、行政助理、圖書館員等
            """.trimIndent()
            
            "INFJ" -> """
            INFJ（提倡者/諮詢者）：
            - 富有洞察力和同理心的理想主義者
            - 關心他人成長，追求意義和價值
            - 創意豐富，善於理解複雜概念
            - 有強烈的道德觀和使命感
            - 適合需要深度思考和人文關懷的工作
            - 典型職業：心理諮商、教育、寫作、人力資源、非營利組織等
            """.trimIndent()
            
            "INTJ" -> """
            INTJ（建築師/策劃者）：
            - 獨立、戰略性的創新思考者
            - 善於長期規劃和系統設計
            - 追求知識和理解，重視能力
            - 高度自信，目標導向
            - 適合需要戰略思維和創新的工作
            - 典型職業：科學研究、系統架構、戰略規劃、工程、資訊技術等
            """.trimIndent()
            
            "ISTP" -> """
            ISTP（技師/工匠）：
            - 冷靜、靈活、實用主義的問題解決者
            - 擅長理解機械原理和技術系統
            - 動手能力強，喜歡實驗和探索
            - 適應能力強，善於應對危機
            - 適合需要技術技能和實務操作的工作
            - 典型職業：工程師、機械師、飛行員、運動員、急救人員等
            """.trimIndent()
            
            "ISFP" -> """
            ISFP（藝術家/冒險家）：
            - 溫和、敏感、富有藝術氣質
            - 重視美感和和諧，追求個人表達
            - 活在當下，珍惜體驗
            - 靈活適應，不喜歡被束縛
            - 適合需要創意和審美的工作
            - 典型職業：設計師、藝術家、音樂家、攝影師、美容師等
            """.trimIndent()
            
            "INFP" -> """
            INFP（調停者/治癒者）：
            - 理想主義、富有同情心的創作者
            - 追求意義和真實性，重視個人價值
            - 創意豐富，喜歡文學和藝術
            - 適應力強，但堅守核心信念
            - 適合需要創意和人文關懷的工作
            - 典型職業：作家、心理諮商、教育、社工、藝術創作等
            """.trimIndent()
            
            "INTP" -> """
            INTP（邏輯學家/思考者）：
            - 好奇、分析性的理論家
            - 追求理解和知識，喜歡抽象思考
            - 獨立思考，重視邏輯一致性
            - 創新能力強，但不重視實務細節
            - 適合需要分析和創新思維的工作
            - 典型職業：科學研究、軟體開發、哲學、數學、理論物理等
            """.trimIndent()
            
            "ESTP" -> """
            ESTP（企業家/行動者）：
            - 精力充沛、務實的行動派
            - 善於抓住機會，反應靈敏
            - 喜歡刺激和變化，適應能力強
            - 實用主義，注重結果
            - 適合需要快速決策和行動的工作
            - 典型職業：銷售、創業、行銷、急救人員、運動員等
            """.trimIndent()
            
            "ESFP" -> """
            ESFP（表演者/娛樂者）：
            - 外向、友善、熱情的享樂主義者
            - 喜歡與人互動，帶給他人歡樂
            - 活在當下，享受生活
            - 實際且靈活，適應能力強
            - 適合需要人際互動和娛樂的工作
            - 典型職業：銷售、表演、教育、活動企劃、服務業等
            """.trimIndent()
            
            "ENFP" -> """
            ENFP（競選者/激勵者）：
            - 熱情、創意、富有魅力的激勵者
            - 善於看到可能性，追求新體驗
            - 重視人際關係和個人成長
            - 靈活適應，但容易分心
            - 適合需要創意和人際互動的工作
            - 典型職業：行銷、公關、教育、諮商、創意產業等
            """.trimIndent()
            
            "ENTP" -> """
            ENTP（辯論家/發明家）：
            - 聰明、好辯、富有創意的創新者
            - 善於看到模式和可能性
            - 喜歡智力挑戰和辯論
            - 適應能力強，但容易厭倦常規
            - 適合需要創新和策略思維的工作
            - 典型職業：創業、顧問、法律、科技創新、戰略規劃等
            """.trimIndent()
            
            "ESTJ" -> """
            ESTJ（總經理/管理者）：
            - 務實、有組織、果斷的領導者
            - 重視效率和秩序，善於管理
            - 責任感強，堅持原則
            - 直接溝通，注重結果
            - 適合需要管理和組織的工作
            - 典型職業：管理、行政、軍事、法律、商業等
            """.trimIndent()
            
            "ESFJ" -> """
            ESFJ（執政官/供給者）：
            - 溫暖、負責、善於照顧他人
            - 重視和諧和傳統，樂於助人
            - 組織能力強，注重細節
            - 善於建立關係，團隊合作能力強
            - 適合需要服務和支持他人的工作
            - 典型職業：護理、教育、人力資源、銷售、行政管理等
            """.trimIndent()
            
            "ENFJ" -> """
            ENFJ（主人公/教育家）：
            - 富有魅力、鼓舞人心的領導者
            - 關心他人成長，善於溝通
            - 組織能力強，有社會責任感
            - 理想主義，追求和諧
            - 適合需要領導和激勵他人的工作
            - 典型職業：教育、諮商、人力資源、公共關係、非營利組織等
            """.trimIndent()
            
            "ENTJ" -> """
            ENTJ（指揮官/統帥）：
            - 自信、果斷、具有戰略眼光的領導者
            - 善於長期規劃和組織管理
            - 邏輯思維強，追求效率
            - 直接溝通，目標導向
            - 適合需要領導和戰略規劃的工作
            - 典型職業：企業管理、創業、法律、工程、顧問等
            """.trimIndent()
            
            else -> """
            這是一個獨特的性格類型組合。
            請根據四個維度的特徵進行綜合分析。
            """.trimIndent()
        }
    }
    
    /**
     * 構建綜合測評分析提示詞
     * 整合 MBTI、Holland、多元智能、遊戲技能等多維度結果
     */
    fun buildComprehensiveAnalysisPrompt(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ): String {
        val hollandInfo = if (assessmentResult.hollandCompleted) {
            """
【Holland 興趣碼】
- 類型：${assessmentResult.hollandType}
- 詳細分數：${assessmentResult.hollandScores}
            """.trimIndent()
        } else {
            "（尚未完成 Holland 測評）"
        }
        
        val intelligenceInfo = if (assessmentResult.intelligenceCompleted) {
            """
【多元智能分數】
${assessmentResult.intelligenceScores}
            """.trimIndent()
        } else {
            "（尚未完成多元智能測評）"
        }
        
        val gamingInfo = if (assessmentResult.gamingCompleted) {
            """
【遊戲技能分析】
${assessmentResult.gamingSkills}
            """.trimIndent()
        } else {
            "（尚未完成遊戲技能分析）"
        }
        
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
    
    /**
     * 解析 DeepSeek AI 返回的 JSON 分析結果
     */
    fun parseAnalysisResult(aiResponse: String): AnalysisResult? {
        return try {
            // 提取 JSON 部分（移除可能的額外說明文字）
            val jsonStart = aiResponse.indexOf("{")
            val jsonEnd = aiResponse.lastIndexOf("}") + 1
            
            if (jsonStart == -1 || jsonEnd <= jsonStart) {
                Log.e(TAG, "無法找到有效的 JSON 格式")
                return null
            }
            
            val jsonString = aiResponse.substring(jsonStart, jsonEnd)
            val json = JSONObject(jsonString)
            
            // 解析基本分析
            val personalityAnalysis = json.optString("personalityAnalysis", "")
            val comprehensiveAnalysis = json.optString("comprehensiveAnalysis", "")
            
            // 解析推薦專業
            val majorsArray = json.optJSONArray("recommendedMajors")
            val recommendedMajors = mutableListOf<RecommendedMajor>()
            
            if (majorsArray != null) {
                for (i in 0 until majorsArray.length()) {
                    val majorJson = majorsArray.getJSONObject(i)
                    recommendedMajors.add(
                        RecommendedMajor(
                            name = majorJson.optString("name", ""),
                            reason = majorJson.optString("reason", ""),
                            universities = majorJson.optString("universities", ""),
                            career = majorJson.optString("career", ""),
                            matchScore = majorJson.optInt("matchScore", 0)
                        )
                    )
                }
            }
            
            AnalysisResult(
                personalityAnalysis = personalityAnalysis.ifEmpty { comprehensiveAnalysis },
                recommendedMajors = recommendedMajors,
                rawJson = jsonString
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "解析 AI 分析結果失敗", e)
            null
        }
    }
}

/**
 * AI 分析結果
 */
data class AnalysisResult(
    val personalityAnalysis: String,
    val recommendedMajors: List<RecommendedMajor>,
    val rawJson: String
)

/**
 * 推薦專業
 */
data class RecommendedMajor(
    val name: String,
    val reason: String,
    val universities: String,
    val career: String,
    val matchScore: Int
)

