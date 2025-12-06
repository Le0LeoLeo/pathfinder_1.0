package com.youthcareerguide.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.youthcareerguide.core.data.model.UserRecommendationSession
import com.youthcareerguide.core.data.model.UserUniversityRecommendation
import kotlinx.coroutines.flow.Flow

/**
 * DAO for persisting AI generated university recommendations per user.
 */
@Dao
interface UserUniversityRecommendationDao {

    @Query("SELECT COUNT(*) FROM user_university_recommendations WHERE userId = :userId")
    suspend fun getRecommendationCount(userId: String): Int

    @Query("SELECT * FROM user_university_recommendations WHERE userId = :userId ORDER BY rank ASC")
    fun getRecommendations(userId: String): Flow<List<UserUniversityRecommendation>>

    @Query("SELECT * FROM user_university_recommendations WHERE userId = :userId ORDER BY rank ASC")
    suspend fun getRecommendationsOnce(userId: String): List<UserUniversityRecommendation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<UserUniversityRecommendation>)

    @Query("DELETE FROM user_university_recommendations WHERE userId = :userId")
    suspend fun deleteAllRecommendationsByUserId(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UserRecommendationSession)

    @Update
    suspend fun updateSession(session: UserRecommendationSession)

    @Query("SELECT * FROM user_recommendation_sessions WHERE userId = :userId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestSession(userId: String): UserRecommendationSession?
}

