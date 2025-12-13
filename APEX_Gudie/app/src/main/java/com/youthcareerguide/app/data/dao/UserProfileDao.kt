package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * 用戶資料 DAO
 */
@Dao
interface UserProfileDao {
    
    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    suspend fun getUserProfile(userId: String): UserProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)
    
    @Update
    suspend fun updateUserProfile(userProfile: UserProfile)
    
    @Query("SELECT * FROM user_profiles WHERE userId = :userId")
    fun getUserProfileFlow(userId: String): Flow<UserProfile?>
}
