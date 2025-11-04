package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import kotlinx.coroutines.flow.Flow

/**
 * 用户基本信息 DAO
 */
@Dao
interface UserBasicInfoDao {
    
    @Query("SELECT * FROM user_basic_info WHERE userId = :userId")
    fun getUserBasicInfo(userId: String): Flow<UserBasicInfoEntity?>
    
    @Query("SELECT * FROM user_basic_info WHERE userId = :userId")
    suspend fun getUserBasicInfoSync(userId: String): UserBasicInfoEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserBasicInfo(userBasicInfo: UserBasicInfoEntity)
    
    @Update
    suspend fun updateUserBasicInfo(userBasicInfo: UserBasicInfoEntity)
    
    @Query("DELETE FROM user_basic_info WHERE userId = :userId")
    suspend fun deleteUserBasicInfo(userId: String)
}


