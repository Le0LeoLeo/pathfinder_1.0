package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.MilestoneEntity
import com.youthcareerguide.core.data.model.MilestoneStatus
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * Milestone DAO
 * 提供里程碑數據的 CRUD 操作
 */
@Dao
interface MilestoneDao {
    
    /**
     * 獲取目標的所有里程碑
     */
    @Query("SELECT * FROM milestones WHERE targetId = :targetId ORDER BY createdAt ASC")
    fun getMilestonesByTarget(targetId: Long): Flow<List<MilestoneEntity>>
    
    /**
     * 獲取目標的所有里程碑（非 Flow，用於計算進度）
     */
    @Query("SELECT * FROM milestones WHERE targetId = :targetId")
    suspend fun getMilestonesByTargetSync(targetId: Long): List<MilestoneEntity>
    
    /**
     * 根據 ID 獲取里程碑
     */
    @Query("SELECT * FROM milestones WHERE id = :id")
    suspend fun getMilestoneById(id: Long): MilestoneEntity?
    
    /**
     * 插入里程碑
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: MilestoneEntity): Long
    
    /**
     * 批量插入里程碑
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(milestones: List<MilestoneEntity>)
    
    /**
     * 更新里程碑
     */
    @Update
    suspend fun updateMilestone(milestone: MilestoneEntity)
    
    /**
     * 標記里程碑為完成
     * 注意：Room 的 TypeConverter 會自動將 MilestoneStatus.DONE 轉換為字符串 "DONE"
     */
    @Query("UPDATE milestones SET status = 'DONE', completedAt = :completedAt WHERE id = :id")
    suspend fun markAsDone(id: Long, completedAt: Date)
    
    /**
     * 標記里程碑為待完成
     * 注意：Room 的 TypeConverter 會自動將 MilestoneStatus.PENDING 轉換為字符串 "PENDING"
     */
    @Query("UPDATE milestones SET status = 'PENDING', completedAt = NULL WHERE id = :id")
    suspend fun markAsPending(id: Long)
    
    /**
     * 刪除里程碑
     */
    @Delete
    suspend fun deleteMilestone(milestone: MilestoneEntity)
    
    /**
     * 刪除目標的所有里程碑
     */
    @Query("DELETE FROM milestones WHERE targetId = :targetId")
    suspend fun deleteMilestonesByTarget(targetId: Long)
}

