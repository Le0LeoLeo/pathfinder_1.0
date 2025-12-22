package com.youthcareerguide.app.data.cache

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * AI 生成內容的本地緩存（L1 緩存）
 * 用於快速訪問大學的 AI 生成資訊
 */
@Entity(tableName = "ai_cache")
data class AICacheEntity(
    @PrimaryKey 
    val cacheKey: String,          // 緩存鍵，例如："{universityId}_admission_2025"
    
    val dataType: String,          // 數據類型："admission"（入學資訊）或 "department"（學科優勢）
    val universityId: String,      // 大學ID
    val jsonData: String,          // JSON格式的完整數據
    val generatedAt: Long,         // 生成時間戳（毫秒）
    val expiresAt: Long,           // 過期時間戳（毫秒）
    val version: Int = 1           // 版本號，用於強制更新
) {
    /**
     * 檢查緩存是否已過期
     */
    fun isExpired(): Boolean {
        return System.currentTimeMillis() > expiresAt
    }
    
    /**
     * 獲取緩存年齡（小時）
     */
    fun getAgeInHours(): Long {
        return (System.currentTimeMillis() - generatedAt) / (1000 * 60 * 60)
    }
    
    /**
     * 獲取剩餘有效時間（小時）
     */
    fun getRemainingHours(): Long {
        val remaining = expiresAt - System.currentTimeMillis()
        return if (remaining > 0) remaining / (1000 * 60 * 60) else 0
    }
}




