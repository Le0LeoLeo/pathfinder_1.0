package com.youthcareerguide.feature.assessment.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import java.util.UUID

/**
 * 測評結果數據模型
 * 整合 MBTI、Holland、多元智能、遊戲技能等多維度測評
 */
@Entity(tableName = "assessment_results")
@Parcelize
data class AssessmentResult(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    
    // MBTI 結果
    val mbtiType: String? = null,  // 例如 "INTJ"
    val mbtiScores: String? = null, // JSON: {"E":40,"I":60,"S":45,"N":55,"T":65,"F":35,"J":70,"P":30}
    val mbtiCompleted: Boolean = false,
    val mbtiCompletedAt: Long? = null,
    
    // Holland 結果
    val hollandType: String? = null,  // 例如 "RIA"（前三高）
    val hollandScores: String? = null, // JSON: {"R":80,"I":75,"A":60,"S":45,"E":40,"C":50}
    val hollandCompleted: Boolean = false,
    val hollandCompletedAt: Long? = null,
    
    // 多元智能結果
    val intelligenceScores: String? = null, // JSON: {"linguistic":70,"logical":85,...}
    val intelligenceCompleted: Boolean = false,
    val intelligenceCompletedAt: Long? = null,
    
    // 遊戲技能分析
    val gamingSkills: String? = null, // JSON
    val gamingCompleted: Boolean = false,
    val gamingCompletedAt: Long? = null,
    
    // AI 分析報告
    val aiAnalysis: String? = null,
    val careerRecommendations: String? = null, // JSON 陣列
    val majorRecommendations: String? = null,  // JSON 陣列
    val aiAnalysisGenerated: Boolean = false,
    val aiAnalysisGeneratedAt: Long? = null,
    
    // 元數據
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdatedAt: Long = System.currentTimeMillis()
) : Parcelable

/**
 * MBTI 測試問題（使用 4 選項李克特量表）
 * 用戶選擇：非常傾向A (1分) → 較傾向A (2分) → 較傾向B (3分) → 非常傾向B (4分)
 */
@Parcelize
data class MBTIQuestion(
    val id: Int,
    val question: String,
    val optionA: String,         // 例如："主動與多人交談，享受熱鬧的氛圍"
    val optionB: String,         // 例如："更喜歡與少數人深入交流"
    val dimension: MBTIDimension,  // E/I, S/N, T/F, J/P
    val scoreTypeA: MBTIScore,   // 選擇 A 側增加的分數類型（例如 E）
    val scoreTypeB: MBTIScore    // 選擇 B 側增加的分數類型（例如 I）
) : Parcelable

enum class MBTIDimension {
    EI,  // Extraversion/Introversion
    SN,  // Sensing/Intuition
    TF,  // Thinking/Feeling
    JP   // Judging/Perceiving
}

enum class MBTIScore {
    E, I, S, N, T, F, J, P
}

/**
 * MBTI 結果數據
 */
@Parcelize
data class MBTIResult(
    val type: String,  // 例如 "INTJ"
    val eScore: Int,   // E 分數 (0-100)
    val iScore: Int,   // I 分數 (0-100)
    val sScore: Int,   // S 分數 (0-100)
    val nScore: Int,   // N 分數 (0-100)
    val tScore: Int,   // T 分數 (0-100)
    val fScore: Int,   // F 分數 (0-100)
    val jScore: Int,   // J 分數 (0-100)
    val pScore: Int    // P 分數 (0-100)
) : Parcelable {
    companion object {
        /**
         * 計算 MBTI 結果
         * @param answers Map<MBTIScore, Int> - 每個維度的累積分數（李克特量表 1-4 分）
         * 
         * 評分規則：
         * - 每題 4 個選項（李克特量表）
         * - 非常傾向A = 給A類型 3分
         * - 較傾向A = 給A類型 1分
         * - 較傾向B = 給B類型 1分
         * - 非常傾向B = 給B類型 3分
         * 
         * 每個維度 10 題，最高 30 分，轉換為 0-100 的百分比
         */
        fun calculate(answers: Map<MBTIScore, Int>): MBTIResult {
            val maxScorePerDimension = 30 // 每個維度最高 30 分（10題 × 3分）
            
            // 將原始分數轉換為 0-100 的百分比
            val eScore = ((answers[MBTIScore.E] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val iScore = ((answers[MBTIScore.I] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val sScore = ((answers[MBTIScore.S] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val nScore = ((answers[MBTIScore.N] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val tScore = ((answers[MBTIScore.T] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val fScore = ((answers[MBTIScore.F] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val jScore = ((answers[MBTIScore.J] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            val pScore = ((answers[MBTIScore.P] ?: 0).toFloat() / maxScorePerDimension * 100).toInt()
            
            val type = buildString {
                append(if (eScore > iScore) "E" else "I")
                append(if (sScore > nScore) "S" else "N")
                append(if (tScore > fScore) "T" else "F")
                append(if (jScore > pScore) "J" else "P")
            }
            
            return MBTIResult(
                type = type,
                eScore = eScore,
                iScore = iScore,
                sScore = sScore,
                nScore = nScore,
                tScore = tScore,
                fScore = fScore,
                jScore = jScore,
                pScore = pScore
            )
        }
    }
}

/**
 * Holland 測試問題
 */
@Parcelize
data class HollandQuestion(
    val id: Int,
    val question: String,
    val type: HollandType
) : Parcelable

enum class HollandType {
    R,  // Realistic 實際型
    I,  // Investigative 研究型
    A,  // Artistic 藝術型
    S,  // Social 社會型
    E,  // Enterprising 企業型
    C   // Conventional 常規型
}

/**
 * Holland 結果數據
 */
@Parcelize
data class HollandResult(
    val topThree: String,  // 例如 "RIA"
    val rScore: Int,
    val iScore: Int,
    val aScore: Int,
    val sScore: Int,
    val eScore: Int,
    val cScore: Int
) : Parcelable {
    companion object {
        fun calculate(answers: Map<HollandType, Int>): HollandResult {
            val rScore = (answers[HollandType.R] ?: 0) * 20
            val iScore = (answers[HollandType.I] ?: 0) * 20
            val aScore = (answers[HollandType.A] ?: 0) * 20
            val sScore = (answers[HollandType.S] ?: 0) * 20
            val eScore = (answers[HollandType.E] ?: 0) * 20
            val cScore = (answers[HollandType.C] ?: 0) * 20
            
            val sorted = listOf(
                "R" to rScore,
                "I" to iScore,
                "A" to aScore,
                "S" to sScore,
                "E" to eScore,
                "C" to cScore
            ).sortedByDescending { it.second }
            
            val topThree = sorted.take(3).joinToString("") { it.first }
            
            return HollandResult(
                topThree = topThree,
                rScore = rScore,
                iScore = iScore,
                aScore = aScore,
                sScore = sScore,
                eScore = eScore,
                cScore = cScore
            )
        }
    }
}

/**
 * 多元智能類型
 */
enum class IntelligenceType {
    LINGUISTIC,      // 語言智能
    LOGICAL,         // 邏輯數學智能
    SPATIAL,         // 空間智能
    MUSICAL,         // 音樂智能
    BODILY,          // 肢體動覺智能
    INTERPERSONAL,   // 人際智能
    INTRAPERSONAL,   // 內省智能
    NATURALISTIC     // 自然智能
}

/**
 * 多元智能測試問題
 */
@Parcelize
data class IntelligenceQuestion(
    val id: Int,
    val question: String,
    val type: IntelligenceType
) : Parcelable

/**
 * 多元智能結果
 */
@Parcelize
data class IntelligenceResult(
    val linguisticScore: Int,
    val logicalScore: Int,
    val spatialScore: Int,
    val musicalScore: Int,
    val bodilyScore: Int,
    val interpersonalScore: Int,
    val intrapersonalScore: Int,
    val naturalisticScore: Int
) : Parcelable {
    companion object {
        fun calculate(answers: Map<IntelligenceType, Int>): IntelligenceResult {
            val scoresPerType = 3 // 每個類型 3 題
            val maxScore = scoresPerType * 5 // 假設5分制
            
            return IntelligenceResult(
                linguisticScore = ((answers[IntelligenceType.LINGUISTIC] ?: 0).toFloat() / maxScore * 100).toInt(),
                logicalScore = ((answers[IntelligenceType.LOGICAL] ?: 0).toFloat() / maxScore * 100).toInt(),
                spatialScore = ((answers[IntelligenceType.SPATIAL] ?: 0).toFloat() / maxScore * 100).toInt(),
                musicalScore = ((answers[IntelligenceType.MUSICAL] ?: 0).toFloat() / maxScore * 100).toInt(),
                bodilyScore = ((answers[IntelligenceType.BODILY] ?: 0).toFloat() / maxScore * 100).toInt(),
                interpersonalScore = ((answers[IntelligenceType.INTERPERSONAL] ?: 0).toFloat() / maxScore * 100).toInt(),
                intrapersonalScore = ((answers[IntelligenceType.INTRAPERSONAL] ?: 0).toFloat() / maxScore * 100).toInt(),
                naturalisticScore = ((answers[IntelligenceType.NATURALISTIC] ?: 0).toFloat() / maxScore * 100).toInt()
            )
        }
    }
}

/**
 * 遊戲類型
 */
enum class GameType {
    FPS,        // 第一人稱射擊
    MOBA,       // 多人在線戰術競技
    RPG,        // 角色扮演
    STRATEGY,   // 策略遊戲
    SIMULATION, // 模擬經營
    RHYTHM,     // 音樂節奏
    PUZZLE,     // 解謎遊戲
    SPORTS      // 體育競技
}

/**
 * 遊戲技能類型
 */
enum class GamingSkillType {
    LEADERSHIP,      // 團隊指揮
    PRECISION,       // 精準操作
    STRATEGY,        // 戰略規劃
    CREATIVITY,      // 創意角色扮演
    SOCIAL,          // 社交互動
    ANALYSIS         // 數據分析
}

/**
 * 遊戲技能分析結果
 */
@Parcelize
data class GamingSkillResult(
    val favoriteGameTypes: List<GameType>,
    val primarySkills: List<GamingSkillType>,
    val playStyle: String,
    val motivation: String
) : Parcelable


