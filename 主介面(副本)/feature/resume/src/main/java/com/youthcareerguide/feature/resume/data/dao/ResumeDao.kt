package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.ResumeEntity
import kotlinx.coroutines.flow.Flow

/**
 * 履歷數據訪問對象
 */
@Dao
interface ResumeDao {
    
    @Query("SELECT * FROM resumes ORDER BY updatedAt DESC")
    fun getAllResumes(): Flow<List<ResumeEntity>>
    
    @Query("SELECT * FROM resumes WHERE id = :id")
    suspend fun getResumeById(id: String): ResumeEntity?
    
    @Query("SELECT * FROM resumes WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteResumes(): Flow<List<ResumeEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: ResumeEntity)
    
    @Update
    suspend fun updateResume(resume: ResumeEntity)
    
    @Delete
    suspend fun deleteResume(resume: ResumeEntity)
    
    @Query("DELETE FROM resumes WHERE id = :id")
    suspend fun deleteResumeById(id: String)
    
    @Query("UPDATE resumes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)
}
