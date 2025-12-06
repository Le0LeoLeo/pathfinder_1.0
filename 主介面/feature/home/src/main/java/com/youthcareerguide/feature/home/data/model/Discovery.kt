package com.youthcareerguide.feature.home.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 发现流内容模型
 * 用于探索模式，包含职业冷知识、转行故事、每日一句等
 */
@Parcelize
data class Discovery(
    val id: String,
    val type: DiscoveryType,
    val title: String,
    val content: String,
    val imageUrl: String? = null,
    val author: String? = null,
    val publishDate: Long = System.currentTimeMillis(),
    val tags: List<String> = emptyList(),
    val viewCount: Int = 0,
    val likeCount: Int = 0,
    val isLiked: Boolean = false
) : Parcelable

/**
 * 发现流内容类型
 */
enum class DiscoveryType(val displayName: String) {
    CAREER_TRIVIA("职业冷知识"),      // 职业冷知识
    CAREER_STORY("转行故事"),        // 转行故事
    DAILY_QUOTE("每日一句"),         // 每日一句
    CAREER_INSIGHT("职场洞察"),      // 职场洞察
    INTERVIEW_TIP("面试技巧"),       // 面试技巧
    SUCCESS_STORY("成功案例"),       // 成功案例
    INDUSTRY_TREND("行业趋势"),      // 行业趋势
    OTHER("其他")
}

/**
 * 职业卡片模型（用于收集图鉴）
 */
@Parcelize
data class CareerCard(
    val id: String,
    val careerName: String,
    val category: String,
    val description: String,
    val icon: String,
    val imageUrl: String? = null,
    val requirements: List<String> = emptyList(), // 要求
    val salaryRange: String? = null, // 薪资范围
    val growth: String? = null, // 发展前景
    val unlockedAt: Long? = null, // 解锁时间
    val isUnlocked: Boolean = false
) : Parcelable

/**
 * 兴趣卡片模型（用于Tinder式兴趣探测）
 */
@Parcelize
data class InterestCard(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String? = null,
    val category: String,
    val relatedCareers: List<String> = emptyList() // 相关职业
) : Parcelable

/**
 * 每日一句模型
 */
@Parcelize
data class DailyQuote(
    val id: String,
    val quote: String,
    val author: String? = null,
    val date: Long = System.currentTimeMillis(),
    val category: String? = null
) : Parcelable

