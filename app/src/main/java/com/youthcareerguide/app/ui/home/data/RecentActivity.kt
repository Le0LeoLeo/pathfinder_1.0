package com.youthcareerguide.app.ui.home.data

/**
 * 最新動態資料類別
 * 基于 XML 设计规范
 */
data class RecentActivity(
    val id: String,
    val type: String,
    val mainText: String,
    val subText: String,
    val iconEmoji: String,
    val lastActivityDaysAgo: Int
)
