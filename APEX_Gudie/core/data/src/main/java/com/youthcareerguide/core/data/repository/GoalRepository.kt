package com.youthcareerguide.core.data.repository

import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.dao.MilestoneDao
import com.youthcareerguide.core.data.database.dao.TargetDao
import com.youthcareerguide.core.data.model.MilestoneEntity
import com.youthcareerguide.core.data.model.MilestoneStatus
import com.youthcareerguide.core.data.model.TargetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 目標系統 Repository
 * 管理目標和里程碑的數據操作
 */
@Singleton
class GoalRepository @Inject constructor(
    private val database: AppDatabase
) {
    private val targetDao: TargetDao = database.targetDao()
    private val milestoneDao: MilestoneDao = database.milestoneDao()
    
    // ========== Target 操作 ==========
    
    /**
     * 獲取用戶的所有目標
     */
    fun getAllTargets(userId: String): Flow<List<TargetEntity>> {
        return targetDao.getAllTargets(userId)
    }
    
    /**
     * 獲取當前活躍目標
     */
    fun getActiveTarget(userId: String): Flow<TargetEntity?> {
        return targetDao.getActiveTarget(userId)
    }
    
    /**
     * 根據 ID 獲取目標
     */
    suspend fun getTargetById(id: Long): TargetEntity? {
        return targetDao.getTargetById(id)
    }
    
    /**
     * 創建新目標
     */
    suspend fun createTarget(
        userId: String,
        universityName: String,
        majorName: String,
        targetDate: Date,
        currentStatus: String,
        difficultyAnalysis: String? = null
    ): Long {
        val target = TargetEntity(
            userId = userId,
            universityName = universityName,
            majorName = majorName,
            createdAt = Date(),
            targetDate = targetDate,
            currentStatus = currentStatus,
            progress = 0,
            difficultyAnalysis = difficultyAnalysis,
            isActive = true
        )
        
        // 先將所有目標設為非活躍
        targetDao.deactivateAllTargets(userId)
        
        // 插入新目標
        return targetDao.insertTarget(target)
    }
    
    /**
     * 更新目標
     */
    suspend fun updateTarget(target: TargetEntity) {
        targetDao.updateTarget(target)
    }
    
    /**
     * 刪除目標
     */
    suspend fun deleteTarget(target: TargetEntity) {
        targetDao.deleteTarget(target)
    }
    
    // ========== Milestone 操作 ==========
    
    /**
     * 獲取目標的所有里程碑
     */
    fun getMilestonesByTarget(targetId: Long): Flow<List<MilestoneEntity>> {
        return milestoneDao.getMilestonesByTarget(targetId)
    }
    
    /**
     * 批量創建里程碑（由 AI 生成）
     */
    suspend fun createMilestones(
        targetId: Long,
        milestones: List<Pair<String, Int>> // (name, weight)
    ) {
        val milestoneEntities = milestones.map { (name, weight) ->
            MilestoneEntity(
                targetId = targetId,
                name = name,
                weight = weight,
                status = MilestoneStatus.PENDING,
                createdAt = Date()
            )
        }
        milestoneDao.insertMilestones(milestoneEntities)
        
        // 創建里程碑後，重新計算進度
        recalculateProgress(targetId)
    }
    
    /**
     * 標記里程碑為完成
     */
    suspend fun completeMilestone(milestoneId: Long) {
        milestoneDao.markAsDone(milestoneId, Date())
        
        // 獲取里程碑的 targetId
        val milestone = milestoneDao.getMilestoneById(milestoneId)
        milestone?.let {
            recalculateProgress(it.targetId)
        }
    }
    
    /**
     * 標記里程碑為待完成
     */
    suspend fun uncompleteMilestone(milestoneId: Long) {
        milestoneDao.markAsPending(milestoneId)
        
        // 獲取里程碑的 targetId
        val milestone = milestoneDao.getMilestoneById(milestoneId)
        milestone?.let {
            recalculateProgress(it.targetId)
        }
    }
    
    /**
     * 刪除里程碑
     */
    suspend fun deleteMilestone(milestone: MilestoneEntity) {
        milestoneDao.deleteMilestone(milestone)
        recalculateProgress(milestone.targetId)
    }
    
    // ========== 進度計算 ==========
    
    /**
     * 重新計算目標進度
     * 公式：TotalProgress = Sum(CompletedMilestone.weight)
     */
    private suspend fun recalculateProgress(targetId: Long) {
        val milestones = milestoneDao.getMilestonesByTargetSync(targetId)
        
        // 計算已完成里程碑的權重總和
        val completedWeight = milestones
            .filter { it.status == MilestoneStatus.DONE }
            .sumOf { it.weight.toLong() }
        
        // 進度 = 已完成權重總和（0-100）
        val progress = completedWeight.toInt().coerceIn(0, 100)
        
        // 更新目標進度
        targetDao.updateProgress(targetId, progress, Date())
        
        android.util.Log.d("GoalRepository", "✅ 目標 $targetId 進度已更新: $progress%")
    }
    
    /**
     * 獲取目標的進度（用於外部查詢）
     */
    suspend fun getTargetProgress(targetId: Long): Int {
        val milestones = milestoneDao.getMilestonesByTargetSync(targetId)
        return milestones
            .filter { it.status == MilestoneStatus.DONE }
            .sumOf { it.weight.toLong() }
            .toInt()
            .coerceIn(0, 100)
    }
    
    /**
     * 計算距離目標日期的天數
     */
    suspend fun getDaysUntilTarget(targetId: Long): Int? {
        val target = targetDao.getTargetById(targetId) ?: return null
        val now = Date()
        val diff = target.targetDate.time - now.time
        return (diff / (1000 * 60 * 60 * 24)).toInt()
    }
}









