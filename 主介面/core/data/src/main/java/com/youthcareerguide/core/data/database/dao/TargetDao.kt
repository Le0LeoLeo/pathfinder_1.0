package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.TargetEntity
import kotlinx.coroutines.flow.Flow

/**
 * Target DAO
 * 提供目標數據的 CRUD 操作
 */
@Dao
interface TargetDao {
    
    /**
     * 獲取所有目標（按創建時間倒序）
     */
    @Query("SELECT * FROM targets WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllTargets(userId: String): Flow<List<TargetEntity>>
    
    /**
     * 獲取當前活躍目標
     */
    @Query("SELECT * FROM targets WHERE userId = :userId AND isActive = 1 ORDER BY createdAt DESC LIMIT 1")
    fun getActiveTarget(userId: String): Flow<TargetEntity?>
    
    /**
     * 根據 ID 獲取目標
     */
    @Query("SELECT * FROM targets WHERE id = :id")
    suspend fun getTargetById(id: Long): TargetEntity?
    
    /**
     * 插入目標
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: TargetEntity): Long
    
    /**
     * 更新目標
     */
    @Update
    suspend fun updateTarget(target: TargetEntity)
    
    /**
     * 更新目標進度（由 Milestone 完成狀態自動計算）
     */
    @Query("UPDATE targets SET progress = :progress, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProgress(id: Long, progress: Int, updatedAt: java.util.Date)
    
    /**
     * 刪除目標
     */
    @Delete
    suspend fun deleteTarget(target: TargetEntity)
    
    /**
     * 將所有目標設為非活躍（用於切換當前目標）
     */
    @Query("UPDATE targets SET isActive = 0 WHERE userId = :userId")
    suspend fun deactivateAllTargets(userId: String)
}









