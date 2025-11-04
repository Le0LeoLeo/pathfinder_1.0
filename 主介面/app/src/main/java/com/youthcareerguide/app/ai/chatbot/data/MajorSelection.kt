package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * 專業選擇數據模型
 */
@Entity(tableName = "major_selection")
data class MajorSelection(
    @PrimaryKey
    val id: String,
    val name: String,                          // 專業名稱
    val code: String,                          // 專業代碼
    val category: String,                      // 專業類別（理工、商科、醫學等）
    val description: String,                   // 專業描述
    val suitableSubjects: String,              // 適合科目（JSON Array）
    val suitableInterests: String,             // 適合興趣（JSON Array）
    val personalityTraits: String,             // 性格特質（JSON Array）
    val careerProspect: String,                // 就業前景
    val careerProspectRating: Int,             // 就業前景評分（1-5星）
    val recommendedUniversities: String,       // 推薦學校（JSON Array）
    val enrollmentData2024: String,            // 2024年錄取數據（JSON）
    val careerPaths: String,                   // 職業方向（JSON Array）
    val salaryRange: String,                   // 薪資範圍（JSON）
    val specialRequirements: String? = null    // 特殊要求（可選）
)

/**
 * 用戶專業偏好檔案
 */
@Entity(tableName = "major_preference_profile")
data class MajorPreferenceProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "default_user",      // 用戶ID
    val strongSubjects: String? = null,        // 強項科目（JSON Array）
    val interests: String? = null,             // 興趣領域（JSON Array）
    val personalityType: String? = null,       // 性格類型
    val careerGoals: String? = null,           // 職業目標
    val salaryExpectation: String? = null,     // 薪資期望
    val studyLocation: String? = null,         // 升學偏好（本地/內地/海外）
    val interactionStage: String = "探索中",   // 對話階段
    val lastUpdated: Long = System.currentTimeMillis()
)

/**
 * 專業匹配結果
 */
data class MajorMatchResult(
    val major: MajorSelection,
    val matchScore: Int,                       // 匹配分數（0-100）
    val matchReasons: List<String>,            // 匹配原因
    val warnings: List<String> = emptyList()   // 注意事項
)

/**
 * 專業推薦卡片數據
 */
data class MajorRecommendationCard(
    val title: String,
    val category: String,
    val matchPercentage: Int,
    val highlightReasons: List<String>,
    val universities: List<String>,
    val careerProspect: String,
    val salaryRange: String,
    val majorId: String
)

/**
 * MajorSelection DAO
 */
@Dao
interface MajorSelectionDao {
    @Query("SELECT * FROM major_selection ORDER BY name ASC")
    fun getAllMajors(): Flow<List<MajorSelection>>
    
    @Query("SELECT * FROM major_selection WHERE category = :category ORDER BY careerProspectRating DESC")
    suspend fun getMajorsByCategory(category: String): List<MajorSelection>
    
    @Query("SELECT * FROM major_selection WHERE id = :id")
    suspend fun getMajorById(id: String): MajorSelection?
    
    @Query("SELECT COUNT(*) FROM major_selection")
    suspend fun getMajorCount(): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMajor(major: MajorSelection)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMajors(majors: List<MajorSelection>)
    
    @Query("DELETE FROM major_selection")
    suspend fun deleteAllMajors()
}

/**
 * MajorPreferenceProfile DAO
 */
@Dao
interface MajorPreferenceProfileDao {
    @Query("SELECT * FROM major_preference_profile WHERE userId = :userId LIMIT 1")
    suspend fun getProfileByUserId(userId: String): MajorPreferenceProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: MajorPreferenceProfile)
    
    @Query("DELETE FROM major_preference_profile WHERE userId = :userId")
    suspend fun deleteProfile(userId: String)
}

