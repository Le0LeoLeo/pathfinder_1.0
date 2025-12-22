package com.youthcareerguide.feature.university.model

import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity

/**
 * 大學選擇表單資料
 */
data class UniversitySelectionForm(
    val currentScore: Int = 0,                    // 目前分數
    val currentRanking: Int = 0,                  // 目前排名
    val preferredCities: List<String> = emptyList(), // 偏好城市
    val subjectType: SubjectType = SubjectType.SCIENCE, // 文理科
    val interestSubjects: List<String> = emptyList(),   // 興趣學科
    val budget: IntRange = 0..100000,            // 預算範圍
    val universityType: UniversityType = UniversityType.ANY, // 大學類型
    val maxDistance: Int = Int.MAX_VALUE         // 最大距離（公里）
)

/**
 * 文理科類型
 */
enum class SubjectType(val displayName: String) {
    SCIENCE("理科"),
    ARTS("文科"),
    BOTH("文理兼收")
}

/**
 * 大學類型
 */
enum class UniversityType(val displayName: String) {
    ANY("不限"),
    PUBLIC("公立"),
    PRIVATE("私立"),
    TECHNICAL("技職"),
    VOCATIONAL("高職")
}

/**
 * 大學推薦結果
 */
data class UniversityRecommendation(
    val university: FirebaseUniversity,
    val matchScore: Int,                    // 匹配分數 (0-100)
    val admissionProbability: AdmissionProbability, // 錄取機率
    val recommendedMajors: List<String>,     // 推薦專業
    val matchReasons: List<String>,         // 匹配原因
    val riskLevel: RiskLevel               // 風險等級
)

/**
 * 錄取機率
 */
enum class AdmissionProbability(val percentage: String, val description: String) {
    VERY_HIGH("90-100%", "非常穩"),
    HIGH("70-89%", "很有希望"),
    MEDIUM("50-69%", "可以一試"),
    LOW("30-49%", "較為困難"),
    VERY_LOW("0-29%", "機會較小")
}

/**
 * 風險等級
 */
enum class RiskLevel(val displayName: String, val color: String) {
    LOW("保一保", "#4CAF50"),      // 綠色
    MEDIUM("穩一穩", "#FF9800"),   // 橙色
    HIGH("衝一衝", "#F44336")      // 紅色
}

/**
 * 推薦結果分組
 */
data class UniversityRecommendations(
    val reach: List<UniversityRecommendation>,    // 衝一衝 (高風險)
    val target: List<UniversityRecommendation>,   // 穩一穩 (適中)
    val safety: List<UniversityRecommendation>    // 保一保 (低風險)
)

/**
 * 篩選條件
 */
data class UniversityFilter(
    val minScore: Int? = null,
    val maxScore: Int? = null,
    val cities: List<String> = emptyList(),
    val subjectTypes: List<SubjectType> = emptyList(),
    val universityTypes: List<UniversityType> = emptyList(),
    val maxTuition: Int? = null,
    val maxRanking: Int? = null,
    val interestSubjects: List<String> = emptyList()
)

/**
 * 匹配分析結果
 */
data class MatchAnalysis(
    val scoreMatch: Int,        // 分數匹配度 (0-100)
    val locationMatch: Int,     // 地點匹配度 (0-100)
    val majorMatch: Int,        // 專業匹配度 (0-100)
    val budgetMatch: Int,       // 預算匹配度 (0-100)
    val overallScore: Int       // 總體匹配度 (0-100)
)
