package com.youthcareerguide.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 新聞緩存實體
 * 用於本地數據庫緩存新聞數據
 */
@Entity(tableName = "cached_news")
data class CachedNews(
    @PrimaryKey
    val url: String,
    
    val title: String,
    val summary: String,
    val publishTime: String,
    val source: String,
    val imageUrl: String?,
    
    // 緩存元數據
    val cachedAt: Long,           // 緩存時間戳
    val expiresAt: Long,          // 過期時間戳
    val category: String = "general"  // 新聞分類
) {
    /**
     * 檢查緩存是否已過期
     */
    fun isExpired(): Boolean {
        return System.currentTimeMillis() > expiresAt
    }
    
    companion object {
        /**
         * 緩存有效期：24小時（每天自動刷新）
         */
        const val CACHE_DURATION_MS = 86400_000L // 24小時 = 24 * 60 * 60 * 1000
        
        /**
         * 從 NewsItem 創建緩存實體
         */
        fun fromNewsItem(
            title: String,
            url: String,
            summary: String,
            publishTime: String,
            source: String,
            imageUrl: String?,
            category: String = "general"
        ): CachedNews {
            val now = System.currentTimeMillis()
            return CachedNews(
                url = url,
                title = title,
                summary = summary,
                publishTime = publishTime,
                source = source,
                imageUrl = imageUrl,
                cachedAt = now,
                expiresAt = now + CACHE_DURATION_MS,
                category = category
            )
        }
    }
}

