package com.youthcareerguide.app.data.model

/**
 * 權重模板數據類
 * 用於大學推薦的各維度權重配置
 */
data class WeightTemplate(
    val id: String,
    val name: String,
    val description: String,
    val weights: RecommendationWeights
)

/**
 * 推薦權重數據類
 */
data class RecommendationWeights(
    val rankingWeight: Float = 0.2f,       // 排名權重
    val majorMatchWeight: Float = 0.2f,    // 專業匹配權重 (同 academicMatch)
    val locationWeight: Float = 0.15f,     // 地理位置權重 (同 livingConditions)
    val employmentWeight: Float = 0.15f,   // 就業率權重
    val tuitionWeight: Float = 0.15f,      // 學費權重 (同 economicFactor)
    val researchWeight: Float = 0.05f,     // 科研實力權重
    val personalityFit: Float = 0.1f       // 性格適配權重
) {
    // 便捷訪問字段
    val academicMatch: Float get() = majorMatchWeight
    val livingConditions: Float get() = locationWeight
    val economicFactor: Float get() = tuitionWeight
    val culturalFit: Float get() = researchWeight
    /**
     * 獲取權重總和（應該為 1.0）
     */
    fun getTotalWeight(): Float {
        return rankingWeight + majorMatchWeight + locationWeight + 
               employmentWeight + tuitionWeight + researchWeight + personalityFit
    }
    
    /**
     * 驗證權重是否有效
     */
    fun isValid(): Boolean {
        val total = getTotalWeight()
        return total >= 0.99f && total <= 1.01f // 允許小誤差
    }
    
    /**
     * 標準化權重（使總和為 1.0）
     */
    fun normalize(): RecommendationWeights {
        val total = getTotalWeight()
        if (total == 0f) return this
        
        return RecommendationWeights(
            rankingWeight = rankingWeight / total,
            majorMatchWeight = majorMatchWeight / total,
            locationWeight = locationWeight / total,
            employmentWeight = employmentWeight / total,
            tuitionWeight = tuitionWeight / total,
            researchWeight = researchWeight / total
        )
    }
    
    companion object {
        /**
         * 預設權重配置
         */
        fun getDefault() = RecommendationWeights()
        
        /**
         * 學術導向權重
         */
        fun getAcademicFocused() = RecommendationWeights(
            rankingWeight = 0.4f,
            majorMatchWeight = 0.3f,
            locationWeight = 0.05f,
            employmentWeight = 0.05f,
            tuitionWeight = 0.05f,
            researchWeight = 0.15f
        )
        
        /**
         * 就業導向權重
         */
        fun getEmploymentFocused() = RecommendationWeights(
            rankingWeight = 0.15f,
            majorMatchWeight = 0.25f,
            locationWeight = 0.2f,
            employmentWeight = 0.3f,
            tuitionWeight = 0.05f,
            researchWeight = 0.05f
        )
        
        /**
         * 經濟導向權重
         */
        fun getEconomyFocused() = RecommendationWeights(
            rankingWeight = 0.1f,
            majorMatchWeight = 0.2f,
            locationWeight = 0.25f,
            employmentWeight = 0.15f,
            tuitionWeight = 0.25f,
            researchWeight = 0.05f
        )
    }
}



