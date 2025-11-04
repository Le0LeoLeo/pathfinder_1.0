package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.FileEntity
import kotlinx.coroutines.flow.Flow

/**
 * 文件管理 DAO
 */
@Dao
interface FileDao {
    
    // ========== 基本 CRUD ==========
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<FileEntity>): List<Long>
    
    @Update
    suspend fun updateFile(file: FileEntity)
    
    @Delete
    suspend fun deleteFile(file: FileEntity)
    
    @Query("DELETE FROM files WHERE fileId = :fileId")
    suspend fun deleteFileById(fileId: String)
    
    @Query("DELETE FROM files WHERE userId = :userId")
    suspend fun deleteAllFilesByUser(userId: String)
    
    // ========== 查詢 ==========
    
    @Query("SELECT * FROM files WHERE fileId = :fileId")
    suspend fun getFileById(fileId: String): FileEntity?
    
    @Query("SELECT * FROM files WHERE userId = :userId ORDER BY uploadedAt DESC")
    fun getAllFiles(userId: String): Flow<List<FileEntity>>
    
    @Query("SELECT * FROM files WHERE userId = :userId ORDER BY uploadedAt DESC")
    suspend fun getAllFilesOnce(userId: String): List<FileEntity>
    
    // ========== 按年級查詢 ==========
    
    @Query("SELECT * FROM files WHERE userId = :userId AND academicYear = :year ORDER BY uploadedAt DESC")
    fun getFilesByYear(userId: String, year: String): Flow<List<FileEntity>>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND academicYear = :year")
    suspend fun getFilesByYearOnce(userId: String, year: String): List<FileEntity>
    
    // ========== 按分類查詢 ==========
    
    @Query("SELECT * FROM files WHERE userId = :userId AND category = :category ORDER BY uploadedAt DESC")
    fun getFilesByCategory(userId: String, category: String): Flow<List<FileEntity>>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND category IN (:categories) ORDER BY uploadedAt DESC")
    fun getFilesByCategories(userId: String, categories: List<String>): Flow<List<FileEntity>>
    
    // ========== 按重要性查詢 ==========
    
    @Query("SELECT * FROM files WHERE userId = :userId AND importance = :importance ORDER BY uploadedAt DESC")
    fun getFilesByImportance(userId: String, importance: String): Flow<List<FileEntity>>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND isFavorite = 1 ORDER BY uploadedAt DESC")
    fun getFavoriteFiles(userId: String): Flow<List<FileEntity>>
    
    // ========== OCR 狀態查詢 ==========
    
    @Query("SELECT * FROM files WHERE ocrStatus = :status LIMIT :limit")
    suspend fun getFilesByOCRStatus(status: String, limit: Int = 50): List<FileEntity>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND ocrStatus = 'pending' ORDER BY uploadedAt ASC")
    suspend fun getPendingOCRFiles(userId: String): List<FileEntity>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND ocrStatus = 'completed' ORDER BY uploadedAt DESC")
    fun getCompletedOCRFiles(userId: String): Flow<List<FileEntity>>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND ocrStatus = 'failed' ORDER BY uploadedAt DESC")
    fun getFailedOCRFiles(userId: String): Flow<List<FileEntity>>
    
    // ========== AI 分析狀態查詢 ==========
    
    @Query("SELECT * FROM files WHERE aiAnalysisStatus = :status LIMIT :limit")
    suspend fun getFilesByAIStatus(status: String, limit: Int = 50): List<FileEntity>
    
    @Query("SELECT * FROM files WHERE userId = :userId AND aiAnalysisStatus = 'pending' ORDER BY uploadedAt ASC")
    suspend fun getPendingAIAnalysisFiles(userId: String): List<FileEntity>
    
    // ========== 複合查詢 ==========
    
    @Query("""
        SELECT * FROM files 
        WHERE userId = :userId 
        AND academicYear = :year 
        AND category = :category 
        ORDER BY uploadedAt DESC
    """)
    fun getFilesByYearAndCategory(userId: String, year: String, category: String): Flow<List<FileEntity>>
    
    @Query("""
        SELECT * FROM files 
        WHERE userId = :userId 
        AND ocrStatus = 'completed' 
        AND aiAnalysisStatus = 'completed'
        ORDER BY uploadedAt DESC
    """)
    fun getFullyProcessedFiles(userId: String): Flow<List<FileEntity>>
    
    // ========== 搜尋 ==========
    
    @Query("""
        SELECT * FROM files 
        WHERE userId = :userId 
        AND (originalFileName LIKE '%' || :query || '%' 
            OR description LIKE '%' || :query || '%'
            OR tags LIKE '%' || :query || '%')
        ORDER BY uploadedAt DESC
    """)
    fun searchFiles(userId: String, query: String): Flow<List<FileEntity>>
    
    // ========== 統計 ==========
    
    @Query("SELECT COUNT(*) FROM files WHERE userId = :userId")
    suspend fun getFileCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM files WHERE userId = :userId AND academicYear = :year")
    suspend fun getFileCountByYear(userId: String, year: String): Int
    
    @Query("SELECT COUNT(*) FROM files WHERE userId = :userId AND category = :category")
    suspend fun getFileCountByCategory(userId: String, category: String): Int
    
    @Query("SELECT SUM(fileSize) FROM files WHERE userId = :userId")
    suspend fun getTotalStorageUsed(userId: String): Long?
    
    @Query("SELECT COUNT(*) FROM files WHERE userId = :userId AND ocrStatus = 'pending'")
    suspend fun getPendingOCRCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM files WHERE userId = :userId AND aiAnalysisStatus = 'pending'")
    suspend fun getPendingAIAnalysisCount(userId: String): Int
    
    // ========== 更新狀態 ==========
    
    @Query("UPDATE files SET ocrStatus = :status, ocrResultId = :ocrId, updatedAt = :timestamp WHERE fileId = :fileId")
    suspend fun updateOCRStatus(fileId: String, status: String, ocrId: String?, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE files SET aiAnalysisStatus = :status, aiAnalysisId = :analysisId, updatedAt = :timestamp WHERE fileId = :fileId")
    suspend fun updateAIAnalysisStatus(fileId: String, status: String, analysisId: String?, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE files SET isFavorite = :isFavorite, updatedAt = :timestamp WHERE fileId = :fileId")
    suspend fun updateFavoriteStatus(fileId: String, isFavorite: Boolean, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE files SET importance = :importance, updatedAt = :timestamp WHERE fileId = :fileId")
    suspend fun updateImportance(fileId: String, importance: String, timestamp: Long = System.currentTimeMillis())
    
    // ========== 批量操作 ==========
    
    @Query("DELETE FROM files WHERE fileId IN (:fileIds)")
    suspend fun deleteFilesByIds(fileIds: List<String>)
    
    @Query("UPDATE files SET category = :category, updatedAt = :timestamp WHERE fileId IN (:fileIds)")
    suspend fun updateCategoryBatch(fileIds: List<String>, category: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE files SET academicYear = :year, updatedAt = :timestamp WHERE fileId IN (:fileIds)")
    suspend fun updateAcademicYearBatch(fileIds: List<String>, year: String, timestamp: Long = System.currentTimeMillis())
}

