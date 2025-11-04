package com.youthcareerguide.feature.assessment.service

import android.util.Log
import com.youthcareerguide.feature.assessment.data.AssessmentResult
import com.youthcareerguide.feature.assessment.data.MBTIResult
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
     */
    fun buildMBTIAnalysisPrompt(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ): String {
        return """
你是一個專業的職涯顧問和心理測評專家。

學生的測評結果：

【MBTI 性格類型】
- 類型：${mbtiResult.type}
- 詳細分數（0-100 百分比）：
  * 外向 (E) ${mbtiResult.eScore}% vs 內向 (I) ${mbtiResult.iScore}%
  * 實感 (S) ${mbtiResult.sScore}% vs 直覺 (N) ${mbtiResult.nScore}%
  * 思考 (T) ${mbtiResult.tScore}% vs 情感 (F) ${mbtiResult.fScore}%
  * 判斷 (J) ${mbtiResult.jScore}% vs 知覺 (P) ${mbtiResult.pScore}%

【測評方法說明】
- 使用 4 選項李克特量表（Likert Scale）
- 共 40 題，每個維度 10 題
- 評分系統：
  * 非常傾向A選項 → 給A類型特質 +3 分
  * 較傾向A選項 → 給A類型特質 +1 分
  * 較傾向B選項 → 給B類型特質 +1 分
  * 非常傾向B選項 → 給B類型特質 +3 分
- 每個維度最高 30 分，轉換為 0-100 百分比
- 此評分系統提供比傳統二選一更細緻的性格測量

請根據以上測評結果，提供：

1. **性格特點分析**（200-300字）
   - 深入分析 MBTI 各維度的百分比分佈特徵
   - 指出性格優勢和潛在挑戰
   - 特別關注那些分數接近的維度（例如 E/I 都在 45-55%），說明平衡特質的意義
   - 避免過於二元化的判斷，充分利用李克特量表的細緻度

2. **推薦專業領域（5-8 個）**
   每個專業包含：
   - 專業名稱
   - 推薦理由（結合 MBTI 百分比特徵）
   - 適合的大學類型
   - 就業前景簡述
   - 匹配度分數（0-100）

3. **職涯發展建議**
   - 短期目標（大學期間可以做什麼）
   - 中期目標（畢業後 3-5 年）
   - 長期目標（5-10 年）

4. **個人化建議**
   - 需要培養的技能
   - 推薦的課外活動
   - 如何利用性格優勢

請用繁體中文，語氣親切但專業，給予具體可行的建議。
請以 JSON 格式返回，格式如下：
{
    "personalityAnalysis": "性格特點分析內容",
    "recommendedMajors": [
        {
            "name": "專業名稱",
            "reason": "推薦理由",
            "universities": "適合大學類型",
            "career": "就業前景",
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
        "strengths": "如何利用優勢"
    }
}
        """.trimIndent()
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

