package com.youthcareerguide.app.data.models

/**
 * AI推薦項目數據模型
 */
data class RecommendationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val type: RecommendationType,
    val matchScore: Int = 0, // 匹配度 0-100
    val icon: String = "🎯",
    val actionUrl: String? = null, // 點擊後跳轉的URL或ID
    val category: String = ""
) {
    /**
     * 推薦類型
     */
    enum class RecommendationType {
        UNIVERSITY,      // 大學推薦
        MAJOR,          // 專業推薦
        COURSE,         // 課程推薦
        ACTIVITY,       // 活動推薦
        ARTICLE,        // 文章推薦
        CAREER          // 職涯推薦
    }
}

