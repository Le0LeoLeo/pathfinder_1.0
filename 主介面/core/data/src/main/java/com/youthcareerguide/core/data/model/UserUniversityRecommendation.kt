package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import kotlinx.parcelize.Parcelize

/**
 * 用戶大學AI推薦結果數據模型
 * 存儲基於用戶資料的AI推薦大學列表
 */
@Entity(
    tableName = "user_university_recommendations",
    indices = [Index(value = ["userId"]), Index(value = ["sessionId"])]
)
@Parcelize
data class UserUniversityRecommendation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String, // 用戶ID
    val sessionId: String, // 會話ID（關聯到 UserRecommendationSession）
    val universityId: Int, // 舊版本地大學ID（保留相容性，可為0）
    val universityFirebaseId: String? = null, // Firebase 文檔 ID（新版本使用）
    val universityName: String, // 大學名稱（冗余存儲，方便查詢）
    val matchScore: Double, // AI匹配分數（0.0-100.0，支持小數）
    val recommendationReason: String, // AI推薦理由
    val rank: Int, // 在推薦列表中的排名（1, 2, 3...）
    val modelUsed: String = "ernie-speed-128k", // 使用的AI模型
    val createdAt: Long = System.currentTimeMillis(), // 創建時間
    val updatedAt: Long = System.currentTimeMillis() // 更新時間
) : Parcelable

/**
 * 用戶推薦會話（記錄每次推薦的元數據）
 */
@Entity(
    tableName = "user_recommendation_sessions",
    indices = [Index(value = ["userId"])]
)
@Parcelize
data class UserRecommendationSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String, // 用戶ID
    val sessionId: String, // 會話ID（用於關聯推薦結果）
    val totalRecommendations: Int, // 推薦的大學總數
    val modelUsed: String = "ernie-speed-128k", // 使用的AI模型
    val userProfileSnapshot: String? = null, // 用戶資料快照（JSON格式，用於追蹤）
    val status: String = "completed", // 狀態：pending, completed, failed
    val errorMessage: String? = null, // 錯誤訊息（如果失敗）
    val createdAt: Long = System.currentTimeMillis(), // 創建時間
    val completedAt: Long? = null // 完成時間
) : Parcelable



