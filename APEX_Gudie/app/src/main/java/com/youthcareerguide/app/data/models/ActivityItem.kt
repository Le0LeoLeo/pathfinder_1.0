package com.youthcareerguide.app.data.models

/**
 * 活動項目數據模型
 */
data class ActivityItem(
    val id: Int,
    val title: String,
    val description: String,
    val time: String,
    val type: ActivityType
)

enum class ActivityType {
    INTERVIEW,
    AI_CHAT,
    UNIVERSITY_SEARCH,
    ACHIEVEMENT
}


