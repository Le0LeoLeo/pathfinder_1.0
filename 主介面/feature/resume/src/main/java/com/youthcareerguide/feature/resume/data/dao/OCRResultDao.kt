package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.OCRResultEntity
import kotlinx.coroutines.flow.Flow

/**
 * OCR 識別結果 DAO
 */
@Dao
interface OCRResultDao {
    
    // ========== 基本 CRUD ==========
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOCRResult(ocrResult: OCRResultEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOCRResults(ocrResults: List<OCRResultEntity>): List<Long>
    
    @Update
    suspend fun updateOCRResult(ocrResult: OCRResultEntity)
    
    @Delete
    suspend fun deleteOCRResult(ocrResult: OCRResultEntity)
    
    @Query("DELETE FROM ocr_results WHERE ocrId = :ocrId")
    suspend fun deleteOCRResultById(ocrId: String)
    
    @Query("DELETE FROM ocr_results WHERE userId = :userId")
    suspend fun deleteAllOCRResultsByUser(userId: String)
    
    // ========== 查詢 ==========
    
    @Query("SELECT * FROM ocr_results WHERE ocrId = :ocrId")
    suspend fun getOCRResultById(ocrId: String): OCRResultEntity?
    
    @Query("SELECT * FROM ocr_results WHERE fileId = :fileId")
    suspend fun getOCRResultByFileId(fileId: String): OCRResultEntity?
    
    @Query("SELECT * FROM ocr_results WHERE fileId = :fileId")
    fun getOCRResultByFileIdFlow(fileId: String): Flow<OCRResultEntity?>
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId ORDER BY processedAt DESC")
    fun getAllOCRResults(userId: String): Flow<List<OCRResultEntity>>
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId ORDER BY processedAt DESC")
    suspend fun getAllOCRResultsOnce(userId: String): List<OCRResultEntity>
    
    // ========== 修正狀態查詢 ==========
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId AND isCorrected = 1 ORDER BY correctedAt DESC")
    fun getCorrectedOCRResults(userId: String): Flow<List<OCRResultEntity>>
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId AND isCorrected = 0 ORDER BY processedAt DESC")
    fun getUncorrectedOCRResults(userId: String): Flow<List<OCRResultEntity>>
    
    // ========== 信心度查詢 ==========
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId AND confidence < :threshold ORDER BY confidence ASC")
    suspend fun getLowConfidenceResults(userId: String, threshold: Double = 0.8): List<OCRResultEntity>
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId AND confidence >= :threshold ORDER BY processedAt DESC")
    fun getHighConfidenceResults(userId: String, threshold: Double = 0.9): Flow<List<OCRResultEntity>>
    
    // ========== 表格識別 ==========
    
    @Query("SELECT * FROM ocr_results WHERE userId = :userId AND isTable = 1 ORDER BY processedAt DESC")
    fun getTableOCRResults(userId: String): Flow<List<OCRResultEntity>>
    
    // ========== OCR 引擎查詢 ==========
    
    @Query("SELECT * FROM ocr_results WHERE ocrEngine = :engine ORDER BY processedAt DESC")
    suspend fun getResultsByEngine(engine: String): List<OCRResultEntity>
    
    // ========== 統計 ==========
    
    @Query("SELECT COUNT(*) FROM ocr_results WHERE userId = :userId")
    suspend fun getOCRResultCount(userId: String): Int
    
    @Query("SELECT COUNT(*) FROM ocr_results WHERE userId = :userId AND isCorrected = 1")
    suspend fun getCorrectedCount(userId: String): Int
    
    @Query("SELECT AVG(confidence) FROM ocr_results WHERE userId = :userId")
    suspend fun getAverageConfidence(userId: String): Double?
    
    @Query("SELECT AVG(processingTimeMs) FROM ocr_results WHERE userId = :userId")
    suspend fun getAverageProcessingTime(userId: String): Long?
    
    @Query("SELECT COUNT(*) FROM ocr_results WHERE userId = :userId AND confidence < :threshold")
    suspend fun getLowConfidenceCount(userId: String, threshold: Double = 0.8): Int
    
    // ========== 更新操作 ==========
    
    @Query("""
        UPDATE ocr_results 
        SET correctedText = :correctedText, 
            isCorrected = 1, 
            correctedAt = :timestamp,
            correctedFields = :correctedFields
        WHERE ocrId = :ocrId
    """)
    suspend fun updateCorrection(
        ocrId: String, 
        correctedText: String, 
        correctedFields: String?,
        timestamp: Long = System.currentTimeMillis()
    )
    
    @Query("UPDATE ocr_results SET structuredData = :structuredData WHERE ocrId = :ocrId")
    suspend fun updateStructuredData(ocrId: String, structuredData: String)
    
    // ========== 搜尋 ==========
    
    @Query("""
        SELECT * FROM ocr_results 
        WHERE userId = :userId 
        AND (rawText LIKE '%' || :query || '%' OR correctedText LIKE '%' || :query || '%')
        ORDER BY processedAt DESC
    """)
    fun searchOCRResults(userId: String, query: String): Flow<List<OCRResultEntity>>
    
    // ========== 批量操作 ==========
    
    @Query("DELETE FROM ocr_results WHERE ocrId IN (:ocrIds)")
    suspend fun deleteOCRResultsByIds(ocrIds: List<String>)
    
    @Query("DELETE FROM ocr_results WHERE fileId IN (:fileIds)")
    suspend fun deleteOCRResultsByFileIds(fileIds: List<String>)
}

