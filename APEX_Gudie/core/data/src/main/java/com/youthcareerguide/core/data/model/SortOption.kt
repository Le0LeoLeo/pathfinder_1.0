package com.youthcareerguide.core.data.model

/**
 * 排序選項
 * 整合自大學資料庫
 */
enum class SortOption {
    // 名称排序
    NAME_ASC, 
    NAME_DESC,
    
    // QS排名排序
    QS_RANKING_ASC, 
    QS_RANKING_DESC,
    
    // THE排名排序
    THE_RANKING_ASC, 
    THE_RANKING_DESC,
    
    // ARWU排名排序
    ARWU_RANKING_ASC, 
    ARWU_RANKING_DESC,
    
    // 学费排序
    TUITION_ASC, 
    TUITION_DESC,
    
    // AI推荐排序（基于用户资料和4.5T模型）
    AI_RECOMMENDED,
    
    // 推荐值排序（基于AI评分）
    RECOMMENDATION_SCORE_ASC,  // 推荐值升序
    RECOMMENDATION_SCORE_DESC,  // 推荐值降序
    
    // 旧的排序选项（保留向后兼容）
    @Deprecated("请使用 QS_RANKING_ASC 代替")
    RANKING_ASC,
    
    @Deprecated("请使用 QS_RANKING_DESC 代替") 
    RANKING_DESC,
    
    EXTERNAL_RANK_ASC, 
    EXTERNAL_RANK_DESC, 
    EXTERNAL_SCORE_DESC
}
