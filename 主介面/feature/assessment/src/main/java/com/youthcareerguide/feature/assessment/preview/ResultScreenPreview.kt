package com.youthcareerguide.feature.assessment.preview

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.youthcareerguide.feature.assessment.data.MBTIResult
import com.youthcareerguide.feature.assessment.service.AnalysisResult
import com.youthcareerguide.feature.assessment.service.RecommendedMajor
import com.youthcareerguide.feature.assessment.ui.*

/**
 * 測評結果畫面 Preview
 * 用於 Android Studio 的 Compose Preview
 */

// ============================================
// 1. MBTI 類型卡片 Preview
// ============================================

@Preview(name = "MBTI 類型卡片", showBackground = true)
@Composable
fun MBTITypeCardPreview() {
    val sampleResult = MBTIResult(
        type = "INTJ",
        eScore = 35,
        iScore = 65,
        sScore = 42,
        nScore = 58,
        tScore = 72,
        fScore = 28,
        jScore = 78,
        pScore = 22
    )
    
    MBTITypeCard(result = sampleResult)
}

@Preview(name = "MBTI 類型卡片 - 平衡型", showBackground = true)
@Composable
fun MBTITypeCardBalancedPreview() {
    val balancedResult = MBTIResult(
        type = "ENFP",
        eScore = 52,
        iScore = 48,
        sScore = 45,
        nScore = 55,
        tScore = 48,
        fScore = 52,
        jScore = 43,
        pScore = 57
    )
    
    MBTITypeCard(result = balancedResult)
}

// ============================================
// 2. AI 分析中卡片 Preview
// ============================================

@Preview(name = "AI 分析中", showBackground = true)
@Composable
fun AIAnalyzingCardPreview() {
    AIAnalyzingCard()
}

// ============================================
// 3. 推薦專業卡片 Preview
// ============================================

@Preview(name = "推薦專業卡片 - Top 1", showBackground = true)
@Composable
fun RecommendedMajorCardPreview() {
    val sampleMajor = RecommendedMajor(
        name = "資訊工程",
        reason = "你的高思考分數（72%）和判斷型特質非常適合需要邏輯思維和系統化的資訊工程領域。這個專業需要強大的邏輯思維、系統化的問題解決能力。",
        universities = "台大資工、清大資工、交大資工、成大資工、政大資科",
        career = "軟體工程師、系統架構師、AI 工程師。起薪 50-70k，3年後可達 80-120k，5年後優秀人才可達 150k+。",
        matchScore = 92
    )
    
    RecommendedMajorCard(major = sampleMajor, rank = 1)
}

@Preview(name = "推薦專業卡片 - Top 2", showBackground = true)
@Composable
fun RecommendedMajorCardTop2Preview() {
    val sampleMajor = RecommendedMajor(
        name = "電機工程",
        reason = "電機工程結合了理論深度和實務應用，非常適合你的思考型和判斷型特質。",
        universities = "台大電機、清大電機、交大電機、成大電機",
        career = "硬體工程師、IC 設計工程師。起薪 55-75k，台積電等大廠可達 80-100k。",
        matchScore = 88
    )
    
    RecommendedMajorCard(major = sampleMajor, rank = 2)
}

@Preview(name = "推薦專業卡片 - Top 3", showBackground = true)
@Composable
fun RecommendedMajorCardTop3Preview() {
    val sampleMajor = RecommendedMajor(
        name = "數據科學",
        reason = "數據科學完美結合了數學、統計和程式設計，非常適合你的邏輯思維和直覺特質。",
        universities = "台大資料科學、政大統計、交大數據科學",
        career = "數據科學家、機器學習工程師。起薪 60-80k，資深職位可達 100-150k。",
        matchScore = 90
    )
    
    RecommendedMajorCard(major = sampleMajor, rank = 3)
}

// ============================================
// 4. AI 分析錯誤卡片 Preview
// ============================================

@Preview(name = "AI 分析錯誤", showBackground = true)
@Composable
fun AIAnalysisErrorCardPreview() {
    AIAnalysisErrorCard(onRetry = {})
}

// ============================================
// 5. 完整結果畫面 Preview
// ============================================

@Preview(name = "結果畫面 - 分析中", showBackground = true)
@Composable
fun AssessmentResultScreenAnalyzingPreview() {
    val sampleResult = MBTIResult(
        type = "INTJ",
        eScore = 35,
        iScore = 65,
        sScore = 42,
        nScore = 58,
        tScore = 72,
        fScore = 28,
        jScore = 78,
        pScore = 22
    )
    
    AssessmentResultScreen(
        mbtiResult = sampleResult,
        analysisResult = null,
        isAnalyzing = true,
        onBackToHome = {}
    )
}

@Preview(name = "結果畫面 - 成功", showBackground = true)
@Composable
fun AssessmentResultScreenSuccessPreview() {
    val sampleResult = MBTIResult(
        type = "INTJ",
        eScore = 35,
        iScore = 65,
        sScore = 42,
        nScore = 58,
        tScore = 72,
        fScore = 28,
        jScore = 78,
        pScore = 22
    )
    
    val sampleAnalysis = AnalysisResult(
        personalityAnalysis = """
            根據你的 MBTI 測評結果，你展現出豐富而平衡的性格特質。在外向/內向維度上，你略傾向內向（65%），這意味著你更傾向從獨處和深度思考中獲得能量，但也不排斥社交互動。
            
            你的直覺特質顯著（58%），善於看到事物的潛在可能性和整體模式，而非僅關注細節。在思考/情感維度上，你明顯偏向思考型（72%），傾向用邏輯和客觀標準做決策。
            
            最後，你的判斷型特質很強（78%），喜歡有計劃、有組織的生活方式。這種性格組合讓你特別適合需要深度思考、戰略規劃和系統化方法的領域。
        """.trimIndent(),
        recommendedMajors = listOf(
            RecommendedMajor(
                name = "資訊工程",
                reason = "你的高思考分數（72%）和判斷型特質非常適合資訊工程領域。這個專業需要強大的邏輯思維、系統化的問題解決能力。",
                universities = "台大資工、清大資工、交大資工、成大資工",
                career = "軟體工程師、系統架構師、AI 工程師。起薪 50-70k，5年後 100-150k。",
                matchScore = 92
            ),
            RecommendedMajor(
                name = "電機工程",
                reason = "電機工程結合了理論深度和實務應用，非常適合你的思考型和判斷型特質。",
                universities = "台大電機、清大電機、交大電機、成大電機",
                career = "硬體工程師、IC 設計工程師。起薪 55-75k，資深 120-180k。",
                matchScore = 88
            ),
            RecommendedMajor(
                name = "數據科學",
                reason = "數據科學完美結合了數學、統計和程式設計，非常適合你的邏輯思維和直覺特質。",
                universities = "台大資料科學、政大統計、交大數據科學",
                career = "數據科學家、機器學習工程師。起薪 60-80k，頂尖 200k+。",
                matchScore = 90
            ),
            RecommendedMajor(
                name = "財務金融",
                reason = "金融業需要強大的分析能力和戰略思維，現代金融越來越依賴量化分析。",
                universities = "台大財金、政大財管、清大量化財務",
                career = "金融分析師、量化交易員。起薪 50-70k，資深 150-300k+。",
                matchScore = 82
            ),
            RecommendedMajor(
                name = "工業工程",
                reason = "工業工程著重於系統優化和流程改善，與你的判斷型和思考型特質完美契合。",
                universities = "清大工工、交大工工、成大工工",
                career = "製程工程師、生產管理、供應鏈分析師。起薪 45-60k。",
                matchScore = 78
            )
        ),
        rawJson = "{}"
    )
    
    AssessmentResultScreen(
        mbtiResult = sampleResult,
        analysisResult = sampleAnalysis,
        isAnalyzing = false,
        onBackToHome = {}
    )
}

@Preview(name = "結果畫面 - 錯誤", showBackground = true)
@Composable
fun AssessmentResultScreenErrorPreview() {
    val sampleResult = MBTIResult(
        type = "INTJ",
        eScore = 35,
        iScore = 65,
        sScore = 42,
        nScore = 58,
        tScore = 72,
        fScore = 28,
        jScore = 78,
        pScore = 22
    )
    
    AssessmentResultScreen(
        mbtiResult = sampleResult,
        analysisResult = null,
        isAnalyzing = false,
        onRetryAnalysis = {},
        onBackToHome = {}
    )
}

// ============================================
// 6. 各種 MBTI 類型範例
// ============================================

@Preview(name = "ENFP 類型", showBackground = true)
@Composable
fun ENFPResultPreview() {
    val enfpResult = MBTIResult(
        type = "ENFP",
        eScore = 68,
        iScore = 32,
        sScore = 35,
        nScore = 65,
        tScore = 42,
        fScore = 58,
        jScore = 38,
        pScore = 62
    )
    
    MBTITypeCard(result = enfpResult)
}

@Preview(name = "ISTJ 類型", showBackground = true)
@Composable
fun ISTJResultPreview() {
    val istjResult = MBTIResult(
        type = "ISTJ",
        eScore = 28,
        iScore = 72,
        sScore = 75,
        nScore = 25,
        tScore = 68,
        fScore = 32,
        jScore = 82,
        pScore = 18
    )
    
    MBTITypeCard(result = istjResult)
}

@Preview(name = "ESFP 類型", showBackground = true)
@Composable
fun ESFPResultPreview() {
    val esfpResult = MBTIResult(
        type = "ESFP",
        eScore = 75,
        iScore = 25,
        sScore = 70,
        nScore = 30,
        tScore = 35,
        fScore = 65,
        jScore = 32,
        pScore = 68
    )
    
    MBTITypeCard(result = esfpResult)
}

// ============================================
// 7. 測試數據生成器
// ============================================

/**
 * 生成測試用的 MBTIResult
 */
fun generateSampleMBTIResult(type: String = "INTJ"): MBTIResult {
    return when (type) {
        "INTJ" -> MBTIResult("INTJ", 35, 65, 42, 58, 72, 28, 78, 22)
        "ENFP" -> MBTIResult("ENFP", 68, 32, 35, 65, 42, 58, 38, 62)
        "ISTJ" -> MBTIResult("ISTJ", 28, 72, 75, 25, 68, 32, 82, 18)
        "ESFP" -> MBTIResult("ESFP", 75, 25, 70, 30, 35, 65, 32, 68)
        "INFP" -> MBTIResult("INFP", 32, 68, 38, 62, 35, 65, 42, 58)
        "ESTJ" -> MBTIResult("ESTJ", 72, 28, 68, 32, 75, 25, 80, 20)
        "INTP" -> MBTIResult("INTP", 30, 70, 40, 60, 78, 22, 45, 55)
        "ESFJ" -> MBTIResult("ESFJ", 70, 30, 65, 35, 38, 62, 72, 28)
        else -> MBTIResult("INTJ", 35, 65, 42, 58, 72, 28, 78, 22)
    }
}

/**
 * 生成測試用的 AnalysisResult
 */
fun generateSampleAnalysisResult(): AnalysisResult {
    return AnalysisResult(
        personalityAnalysis = """
            根據你的 MBTI 測評結果，你展現出豐富而平衡的性格特質。
            你的內向特質（65%）意味著你更傾向從獨處和深度思考中獲得能量。
            你的直覺特質（58%）讓你善於看到事物的潛在可能性。
            你的思考型特質（72%）使你傾向用邏輯做決策。
            你的判斷型特質（78%）讓你喜歡有計劃的生活方式。
        """.trimIndent(),
        recommendedMajors = listOf(
            RecommendedMajor(
                "資訊工程",
                "適合邏輯思維和系統化能力強的人",
                "台大、清大、交大",
                "軟體工程師，起薪 50-70k",
                92
            ),
            RecommendedMajor(
                "電機工程",
                "結合理論深度和實務應用",
                "台大、清大、成大",
                "IC 設計師，起薪 55-75k",
                88
            ),
            RecommendedMajor(
                "數據科學",
                "結合數學、統計和程式設計",
                "台大、政大、交大",
                "數據科學家，起薪 60-80k",
                90
            )
        ),
        rawJson = "{}"
    )
}


