package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.Resume
import kotlinx.coroutines.flow.Flow

/**
 * 履歷資料存取物件
 */
@Dao
interface ResumeDao {
    
    @Query("SELECT * FROM resumes WHERE userId = :userId ORDER BY updatedAt DESC")
    suspend fun getResumesByUserId(userId: String): List<Resume>
    
    @Query("SELECT * FROM resumes WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getResumesByUserIdFlow(userId: String): Flow<List<Resume>>
    
    @Query("SELECT * FROM resumes WHERE id = :resumeId")
    suspend fun getResumeById(resumeId: String): Resume?
    
    @Query("SELECT * FROM resumes WHERE userId = :userId AND title LIKE :searchQuery")
    suspend fun searchResumesByUserId(userId: String, searchQuery: String): List<Resume>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: Resume)
    
    @Update
    suspend fun updateResume(resume: Resume)
    
    @Delete
    suspend fun deleteResume(resume: Resume)
    
    @Query("DELETE FROM resumes WHERE id = :resumeId")
    suspend fun deleteResumeById(resumeId: String)
    
    @Query("DELETE FROM resumes WHERE userId = :userId")
    suspend fun deleteResumesByUserId(userId: String)
}
