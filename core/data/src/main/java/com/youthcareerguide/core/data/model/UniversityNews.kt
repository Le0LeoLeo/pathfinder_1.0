package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 大學新聞資訊
 * 從權威網站爬取的最新大學相關新聞
 */
@Entity(tableName = "university_news")
data class UniversityNews(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** 新聞標題 */
    val title: String,
    
    /** 新聞摘要 */
    val summary: String,
    
    /** 新聞來源 */
    val source: String,
    
    /** 新聞URL */
    val url: String,
    
    /** 相關大學名稱（可選） */
    val universityName: String? = null,
    
    /** 發布日期（時間戳） */
    val publishDate: Long,
    
    /** 新聞類別（招生、排名、活動等） */
    val category: String,
    
    /** 新聞圖片URL（可選） */
    val imageUrl: String? = null,
    
    /** AI生成的深度分析 */
    val aiAnalysis: String? = null,
    
    /** 爬取時間 */
    val crawledAt: Long = System.currentTimeMillis(),
    
    /** 是否已讀 */
    val isRead: Boolean = false
)

/**
 * 大學動態資訊
 * 用於顯示在主頁的大學最新動態
 */
data class UniversityUpdate(
    val id: Long,
    val universityName: String,
    val updateType: UpdateType,
    val title: String,
    val description: String,
    val timestamp: Long,
    val sourceUrl: String? = null
)

/**
 * 更新類型
 */
enum class UpdateType {
    RANKING,      // 排名變動
    ADMISSION,    // 招生資訊
    EVENT,        // 校園活動
    NEWS,         // 一般新聞
    SCHOLARSHIP   // 獎學金資訊
}

/**
 * 爬蟲來源配置
 */
data class CrawlerSource(
    val name: String,
    val url: String,
    val category: String,
    val enabled: Boolean = true,
    val lastCrawled: Long? = null
)

