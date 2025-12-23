package com.youthcareerguide.feature.university

/**
 * 大學選擇的表單輸入資料
 */
data class UniversitySelectionFormData(
    val currentScore: Int = 0,                   // 目前分數
    val currentRanking: Int = 0,                 // 目前排名
    val preferredCities: List<String> = emptyList(), // 偏好城市
    val subjectType: SubjectType = SubjectType.SCIENCE, // 文理科
    val interestSubjects: List<String> = emptyList(), // 興趣學科
    val budget: IntRange = 0..100000             // 學費預算
)

enum class SubjectType {
    SCIENCE, // 理科
    ARTS     // 文科
}

/**
 * 大學推薦結果
 */
data class UniversityRecommendations(
    val reach: List<UniversityRecommendation>,  // 衝一衝 (高風險)
    val target: List<UniversityRecommendation>, // 穩一穩 (適中)
    val safety: List<UniversityRecommendation>  // 保一保 (低風險)
)

/**
 * 單一大學推薦項目
 */
data class UniversityRecommendation(
    val id: String,                      // 大學ID
    val name: String,                    // 學校名稱
    val recommendedMajor: String,        // 推薦專業
    val admissionRate: Int,              // 預估錄取率
    val city: String,                    // 城市
    val advantageTags: List<String>      // 優勢標籤
)



















