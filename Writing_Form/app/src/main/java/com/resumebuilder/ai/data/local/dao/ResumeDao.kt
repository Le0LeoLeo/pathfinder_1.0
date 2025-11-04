package com.resumebuilder.ai.data.local.dao

import androidx.room.*
import com.resumebuilder.ai.data.local.entity.ResumeEntity
import kotlinx.coroutines.flow.Flow

/**
 * 履历数据访问对象
 */
@Dao
interface ResumeDao {
    
    @Query("SELECT * FROM resumes ORDER BY updatedAt DESC")
    fun getAllResumes(): Flow<List<ResumeEntity>>
    
    @Query("SELECT * FROM resumes WHERE id = :id")
    suspend fun getResumeById(id: Long): ResumeEntity?
    
    @Query("SELECT * FROM resumes WHERE id = :id")
    fun getResumeByIdFlow(id: Long): Flow<ResumeEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: ResumeEntity): Long
    
    @Update
    suspend fun updateResume(resume: ResumeEntity)
    
    @Delete
    suspend fun deleteResume(resume: ResumeEntity)
    
    @Query("DELETE FROM resumes WHERE id = :id")
    suspend fun deleteResumeById(id: Long)
    
    @Query("SELECT COUNT(*) FROM resumes")
    suspend fun getResumeCount(): Int
}

