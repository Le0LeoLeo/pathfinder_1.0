package com.youthcareerguide.app.data.dao

import androidx.room.*
import com.youthcareerguide.app.data.model.GradeReport
import kotlinx.coroutines.flow.Flow

/**
 * 成績表資料存取物件
 */
@Dao
interface GradeReportDao {
    
    @Query("SELECT * FROM grade_reports WHERE userId = :userId ORDER BY academicYear DESC, semester DESC")
    fun getGradeReportsByUserFlow(userId: String): Flow<List<GradeReport>>
    
    @Query("SELECT * FROM grade_reports WHERE userId = :userId ORDER BY academicYear DESC, semester DESC")
    suspend fun getGradeReportsByUser(userId: String): List<GradeReport>
    
    @Query("SELECT * FROM grade_reports WHERE id = :id")
    suspend fun getGradeReportById(id: String): GradeReport?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeReport(gradeReport: GradeReport)
    
    @Update
    suspend fun updateGradeReport(gradeReport: GradeReport)
    
    @Delete
    suspend fun deleteGradeReport(gradeReport: GradeReport)
    
    @Query("DELETE FROM grade_reports WHERE id = :id")
    suspend fun deleteGradeReportById(id: String)
    
    @Query("DELETE FROM grade_reports WHERE userId = :userId")
    suspend fun deleteAllGradeReportsByUserId(userId: String)
    
    @Query("SELECT COUNT(*) FROM grade_reports WHERE userId = :userId")
    suspend fun getGradeReportCount(userId: String): Int
    
    @Query("SELECT * FROM grade_reports WHERE userId = :userId AND gradeLevel = :gradeLevel")
    suspend fun getGradeReportByLevel(userId: String, gradeLevel: String): GradeReport?
    
    @Query("SELECT * FROM grade_reports WHERE userId = :userId AND gradeLevel = :gradeLevel ORDER BY academicYear DESC, semester DESC")
    fun getGradeReportsByLevelFlow(userId: String, gradeLevel: String): Flow<List<GradeReport>>
}
