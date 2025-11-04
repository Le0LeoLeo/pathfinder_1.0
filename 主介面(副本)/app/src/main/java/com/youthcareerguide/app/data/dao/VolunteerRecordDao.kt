package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.model.VolunteerRecord
import kotlinx.coroutines.flow.Flow

/**
 * 義工記錄資料存取物件
 */
@Dao
interface VolunteerRecordDao {
    
    @Query("SELECT * FROM volunteer_records WHERE userId = :userId ORDER BY startDate DESC")
    fun getVolunteerRecordsByUserFlow(userId: String): Flow<List<VolunteerRecord>>
    
    @Query("SELECT * FROM volunteer_records WHERE userId = :userId ORDER BY startDate DESC")
    suspend fun getVolunteerRecordsByUser(userId: String): List<VolunteerRecord>
    
    @Query("SELECT * FROM volunteer_records WHERE id = :id")
    suspend fun getVolunteerRecordById(id: String): VolunteerRecord?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolunteerRecord(volunteerRecord: VolunteerRecord)
    
    @Update
    suspend fun updateVolunteerRecord(volunteerRecord: VolunteerRecord)
    
    @Delete
    suspend fun deleteVolunteerRecord(volunteerRecord: VolunteerRecord)
    
    @Query("DELETE FROM volunteer_records WHERE id = :id")
    suspend fun deleteVolunteerRecordById(id: String)
    
    @Query("DELETE FROM volunteer_records WHERE userId = :userId")
    suspend fun deleteAllVolunteerRecordsByUserId(userId: String)
    
    @Query("SELECT SUM(hours) FROM volunteer_records WHERE userId = :userId")
    suspend fun getTotalVolunteerHours(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM volunteer_records WHERE userId = :userId")
    suspend fun getVolunteerRecordCount(userId: String): Int
}
