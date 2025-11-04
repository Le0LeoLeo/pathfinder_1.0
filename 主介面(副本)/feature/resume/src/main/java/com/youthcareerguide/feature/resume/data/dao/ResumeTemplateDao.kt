package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import kotlinx.coroutines.flow.Flow

/**
 * 履歷模板數據訪問對象
 */
@Dao
interface ResumeTemplateDao {
    
    @Query("SELECT * FROM resume_templates WHERE isActive = 1 ORDER BY createdAt ASC")
    fun getAllActiveTemplates(): Flow<List<ResumeTemplateEntity>>
    
    @Query("SELECT * FROM resume_templates WHERE id = :id")
    suspend fun getTemplateById(id: String): ResumeTemplateEntity?
    
    @Query("SELECT * FROM resume_templates WHERE category = :category AND isActive = 1 ORDER BY createdAt ASC")
    fun getTemplatesByCategory(category: String): Flow<List<ResumeTemplateEntity>>
    
    @Query("SELECT * FROM resume_templates WHERE isDefault = 1 AND isActive = 1")
    suspend fun getDefaultTemplates(): List<ResumeTemplateEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: ResumeTemplateEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<ResumeTemplateEntity>)
    
    @Update
    suspend fun updateTemplate(template: ResumeTemplateEntity)
    
    @Delete
    suspend fun deleteTemplate(template: ResumeTemplateEntity)
    
    @Query("UPDATE resume_templates SET isActive = :isActive WHERE id = :id")
    suspend fun updateActiveStatus(id: String, isActive: Boolean)
}
