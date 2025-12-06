package com.youthcareerguide.app.data.models

/**
 * 新聞項目數據模型
 */
data class NewsItem(
    val id: Int,
    val title: String,
    val category: String,
    val date: String,
    val imageUrl: String? = null,
    val summary: String? = null,  // 新聞摘要
    val url: String? = null,      // 新聞連結
    val source: String? = null     // 新聞來源
)


