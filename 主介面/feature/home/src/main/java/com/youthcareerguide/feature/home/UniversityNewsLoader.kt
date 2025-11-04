package com.youthcareerguide.feature.home

import android.content.Context

/**
 * 大學新聞載入器（接口）
 * 實際實現在 app 模組中（使用緩存服務）
 */
object UniversityNewsLoader {
    
    /**
     * 新聞提供者（由 app 模組注入）
     */
    var newsProvider: NewsProvider? = null
    
    /**
     * 載入大學新聞（優先使用緩存）
     */
    suspend fun loadNews(context: Context): List<UniversityNewsData> {
        return newsProvider?.loadNews(context) ?: emptyList()
    }
    
    /**
     * 刷新新聞（強制跳過緩存）
     */
    suspend fun refreshNews(context: Context): List<UniversityNewsData> {
        return newsProvider?.refreshNews(context) ?: emptyList()
    }
}

/**
 * 新聞提供者接口
 */
interface NewsProvider {
    suspend fun loadNews(context: Context): List<UniversityNewsData>
    suspend fun refreshNews(context: Context): List<UniversityNewsData>
}


