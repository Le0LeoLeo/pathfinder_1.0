package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import kotlinx.coroutines.flow.Flow

/**
 * 履历资料 DAO
 */
@Dao
interface ResumeDataDao {
    
    @Query("SELECT * FROM resume_data WHERE userId = :userId ORDER BY type, date DESC")
    fun getAllResumeData(userId: String): Flow<List<ResumeDataEntity>>
    
    @Query("SELECT * FROM resume_data WHERE userId = :userId AND type = :type ORDER BY date DESC")
    fun getResumeDataByType(userId: String, type: ResumeDataEntity.DataType): Flow<List<ResumeDataEntity>>
    
    @Query("SELECT * FROM resume_data WHERE id = :id")
    suspend fun getResumeDataById(id: String): ResumeDataEntity?
    
    @Query("SELECT COUNT(*) FROM resume_data WHERE userId = :userId AND type = :type")
    fun getCountByType(userId: String, type: ResumeDataEntity.DataType): Flow<Int>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResumeData(resumeData: ResumeDataEntity)
    
    @Update
    suspend fun updateResumeData(resumeData: ResumeDataEntity)
    
    @Delete
    suspend fun deleteResumeData(resumeData: ResumeDataEntity)
    
    @Query("DELETE FROM resume_data WHERE id = :id")
    suspend fun deleteResumeDataById(id: String)
}


