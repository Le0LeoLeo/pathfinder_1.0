package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.ResumeVersionEntity
import kotlinx.coroutines.flow.Flow

/**
 * 履歷版本控制 DAO
 */
@Dao
interface ResumeVersionDao {
    
    // ========== 基本 CRUD ==========
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: ResumeVersionEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersions(versions: List<ResumeVersionEntity>): List<Long>
    
    @Update
    suspend fun updateVersion(version: ResumeVersionEntity)
    
    @Delete
    suspend fun deleteVersion(version: ResumeVersionEntity)
    
    @Query("DELETE FROM resume_versions WHERE versionId = :versionId")
    suspend fun deleteVersionById(versionId: String)
    
    @Query("DELETE FROM resume_versions WHERE resumeId = :resumeId")
    suspend fun deleteAllVersionsByResume(resumeId: String)
    
    // ========== 查詢 ==========
    
    @Query("SELECT * FROM resume_versions WHERE versionId = :versionId")
    suspend fun getVersionById(versionId: String): ResumeVersionEntity?
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId ORDER BY versionNumber DESC")
    fun getAllVersionsByResume(resumeId: String): Flow<List<ResumeVersionEntity>>
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId ORDER BY versionNumber DESC")
    suspend fun getAllVersionsByResumeOnce(resumeId: String): List<ResumeVersionEntity>
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND versionNumber = :versionNumber")
    suspend fun getVersionByNumber(resumeId: String, versionNumber: Int): ResumeVersionEntity?
    
    // ========== 最新版本 ==========
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId ORDER BY versionNumber DESC LIMIT 1")
    suspend fun getLatestVersion(resumeId: String): ResumeVersionEntity?
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId ORDER BY versionNumber DESC LIMIT 1")
    fun getLatestVersionFlow(resumeId: String): Flow<ResumeVersionEntity?>
    
    // ========== 活動版本 ==========
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND isActive = 1")
    suspend fun getActiveVersion(resumeId: String): ResumeVersionEntity?
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND isActive = 1")
    fun getActiveVersionFlow(resumeId: String): Flow<ResumeVersionEntity?>
    
    // ========== 狀態查詢 ==========
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND status = :status ORDER BY versionNumber DESC")
    fun getVersionsByStatus(resumeId: String, status: String): Flow<List<ResumeVersionEntity>>
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND status = 'final' ORDER BY versionNumber DESC")
    fun getFinalVersions(resumeId: String): Flow<List<ResumeVersionEntity>>
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND status = 'draft' ORDER BY versionNumber DESC")
    fun getDraftVersions(resumeId: String): Flow<List<ResumeVersionEntity>>
    
    // ========== PDF 版本 ==========
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND pdfPath IS NOT NULL ORDER BY versionNumber DESC")
    fun getVersionsWithPDF(resumeId: String): Flow<List<ResumeVersionEntity>>
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND pdfWatermark = :watermark ORDER BY versionNumber DESC")
    fun getVersionsByWatermark(resumeId: String, watermark: String): Flow<List<ResumeVersionEntity>>
    
    // ========== 標籤查詢 ==========
    
    @Query("SELECT * FROM resume_versions WHERE resumeId = :resumeId AND versionTag LIKE '%' || :tag || '%' ORDER BY versionNumber DESC")
    fun getVersionsByTag(resumeId: String, tag: String): Flow<List<ResumeVersionEntity>>
    
    // ========== 統計 ==========
    
    @Query("SELECT COUNT(*) FROM resume_versions WHERE resumeId = :resumeId")
    suspend fun getVersionCount(resumeId: String): Int
    
    @Query("SELECT MAX(versionNumber) FROM resume_versions WHERE resumeId = :resumeId")
    suspend fun getMaxVersionNumber(resumeId: String): Int?
    
    @Query("SELECT COUNT(*) FROM resume_versions WHERE resumeId = :resumeId AND status = 'final'")
    suspend fun getFinalVersionCount(resumeId: String): Int
    
    @Query("SELECT SUM(fileSize) FROM resume_versions WHERE resumeId = :resumeId")
    suspend fun getTotalVersionsSize(resumeId: String): Long?
    
    // ========== 更新操作 ==========
    
    @Query("UPDATE resume_versions SET isActive = 0 WHERE resumeId = :resumeId")
    suspend fun deactivateAllVersions(resumeId: String)
    
    @Query("UPDATE resume_versions SET isActive = 1 WHERE versionId = :versionId")
    suspend fun activateVersion(versionId: String)
    
    @Transaction
    suspend fun setActiveVersion(versionId: String, resumeId: String) {
        deactivateAllVersions(resumeId)
        activateVersion(versionId)
    }
    
    @Query("""
        UPDATE resume_versions 
        SET pdfPath = :pdfPath, 
            pdfWatermark = :watermark, 
            pdfGeneratedAt = :timestamp,
            fileSize = :fileSize
        WHERE versionId = :versionId
    """)
    suspend fun updatePDFInfo(
        versionId: String,
        pdfPath: String,
        watermark: String?,
        fileSize: Long,
        timestamp: Long = System.currentTimeMillis()
    )
    
    @Query("UPDATE resume_versions SET status = :status WHERE versionId = :versionId")
    suspend fun updateStatus(versionId: String, status: String)
    
    @Query("""
        UPDATE resume_versions 
        SET versionTag = :tag, 
            versionDescription = :description
        WHERE versionId = :versionId
    """)
    suspend fun updateVersionInfo(versionId: String, tag: String?, description: String?)
    
    // ========== 批量操作 ==========
    
    @Query("DELETE FROM resume_versions WHERE versionId IN (:versionIds)")
    suspend fun deleteVersionsByIds(versionIds: List<String>)
    
    @Query("UPDATE resume_versions SET status = 'archived' WHERE versionId IN (:versionIds)")
    suspend fun archiveVersions(versionIds: List<String>)
    
    // ========== 搜尋 ==========
    
    @Query("""
        SELECT * FROM resume_versions 
        WHERE resumeId = :resumeId 
        AND (versionTag LIKE '%' || :query || '%' 
            OR versionDescription LIKE '%' || :query || '%'
            OR changeSummary LIKE '%' || :query || '%')
        ORDER BY versionNumber DESC
    """)
    fun searchVersions(resumeId: String, query: String): Flow<List<ResumeVersionEntity>>
}

