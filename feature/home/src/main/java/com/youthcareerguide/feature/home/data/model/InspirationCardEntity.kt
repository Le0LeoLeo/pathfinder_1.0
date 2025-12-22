package com.youthcareerguide.feature.home.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import com.youthcareerguide.feature.home.InspirationType

/**
 * 發現流內容實體（Room Entity）
 * 用於本地持久化存儲發現流內容
 */
@Entity(tableName = "discovery_feed")
data class InspirationCardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "type")
    val type: String, // InspirationType 的字符串表示
    
    @ColumnInfo(name = "title")
    val title: String,
    
    @ColumnInfo(name = "content")
    val content: String,
    
    @ColumnInfo(name = "action_text")
    val actionText: String,
    
    @ColumnInfo(name = "image_url")
    val imageUrl: String? = null,
    
    @ColumnInfo(name = "detail_url")
    val detailUrl: String? = null,        // 详情页面 URL 或来源网站
    
    @ColumnInfo(name = "detail_content")
    val detailContent: String? = null,   // 详细内容
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(), // 創建時間戳
    
    @ColumnInfo(name = "date_key")
    val dateKey: String // 日期鍵（格式：yyyy-MM-dd），用於每日刷新
)

/**
 * 轉換為 InspirationCard
 */
fun InspirationCardEntity.toInspirationCard(): com.youthcareerguide.feature.home.InspirationCard {
    return com.youthcareerguide.feature.home.InspirationCard(
        type = when (type) {
            "CAREER_FACT" -> InspirationType.CAREER_FACT
            "SUCCESS_STORY" -> InspirationType.SUCCESS_STORY
            "INTEREST_QUIZ" -> InspirationType.INTEREST_QUIZ
            "CAREER_EXPLORE" -> InspirationType.CAREER_EXPLORE
            else -> InspirationType.CAREER_FACT
        },
        title = title,
        content = content,
        actionText = actionText,
        imageUrl = imageUrl,
        detailUrl = detailUrl,
        detailContent = detailContent
    )
}

/**
 * 從 InspirationCard 創建 Entity
 */
fun com.youthcareerguide.feature.home.InspirationCard.toEntity(dateKey: String): InspirationCardEntity {
    return InspirationCardEntity(
        type = when (type) {
            InspirationType.CAREER_FACT -> "CAREER_FACT"
            InspirationType.SUCCESS_STORY -> "SUCCESS_STORY"
            InspirationType.INTEREST_QUIZ -> "INTEREST_QUIZ"
            InspirationType.CAREER_EXPLORE -> "CAREER_EXPLORE"
        },
        title = title,
        content = content,
        actionText = actionText,
        imageUrl = imageUrl,
        detailUrl = detailUrl,
        detailContent = detailContent,
        dateKey = dateKey
    )
}










