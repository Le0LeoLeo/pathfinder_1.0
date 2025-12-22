package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.UniversityFavorite
import kotlinx.coroutines.flow.Flow

/**
 * 大学收藏 DAO
 */
@Dao
interface UniversityFavoriteDao {
    
    @Query("SELECT * FROM university_favorites WHERE userId = :userId ORDER BY createdAt DESC")
    fun getUserFavorites(userId: String): Flow<List<UniversityFavorite>>
    
    @Query("SELECT * FROM university_favorites WHERE userId = :userId AND universityId = :universityId LIMIT 1")
    suspend fun getFavorite(userId: String, universityId: Int): UniversityFavorite?
    
    @Query("SELECT COUNT(*) FROM university_favorites WHERE userId = :userId AND universityId = :universityId")
    suspend fun isFavorite(userId: String, universityId: Int): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: UniversityFavorite)
    
    @Delete
    suspend fun deleteFavorite(favorite: UniversityFavorite)
    
    @Query("DELETE FROM university_favorites WHERE userId = :userId AND universityId = :universityId")
    suspend fun deleteFavoriteByIds(userId: String, universityId: Int)
    
    @Query("DELETE FROM university_favorites WHERE userId = :userId")
    suspend fun deleteAllUserFavorites(userId: String)
    
    @Query("SELECT COUNT(*) FROM university_favorites WHERE userId = :userId")
    suspend fun getFavoriteCount(userId: String): Int
}

