package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.model.Award
import kotlinx.coroutines.flow.Flow

/**
 * 獎項資料存取物件
 */
@Dao
interface AwardDao {
    
    @Query("SELECT * FROM awards WHERE userId = :userId ORDER BY awardDate DESC")
    fun getAwardsByUserFlow(userId: String): Flow<List<Award>>
    
    @Query("SELECT * FROM awards WHERE userId = :userId ORDER BY awardDate DESC")
    suspend fun getAwardsByUser(userId: String): List<Award>
    
    @Query("SELECT * FROM awards WHERE id = :id")
    suspend fun getAwardById(id: String): Award?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAward(award: Award)
    
    @Update
    suspend fun updateAward(award: Award)
    
    @Delete
    suspend fun deleteAward(award: Award)
    
    @Query("DELETE FROM awards WHERE id = :id")
    suspend fun deleteAwardById(id: String)
    
    @Query("DELETE FROM awards WHERE userId = :userId")
    suspend fun deleteAllAwardsByUserId(userId: String)
    
    @Query("SELECT COUNT(*) FROM awards WHERE userId = :userId")
    suspend fun getAwardCount(userId: String): Int
}
