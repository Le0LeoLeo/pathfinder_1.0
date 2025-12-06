package com.youthcareerguide.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.data.model.MilestoneEntity
import com.youthcareerguide.core.data.model.TargetEntity
import com.youthcareerguide.core.data.repository.GoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

/**
 * 目標系統 ViewModel
 * 管理目標和里程碑的 UI 狀態
 */
@HiltViewModel
class GoalViewModel @Inject constructor(
    private val goalRepository: GoalRepository
) : ViewModel() {
    
    private val userId = "default_user" // TODO: 從登入狀態獲取
    
    // 當前活躍目標
    private val _activeTarget = MutableStateFlow<TargetEntity?>(null)
    val activeTarget: StateFlow<TargetEntity?> = _activeTarget.asStateFlow()
    
    // 當前目標的里程碑列表
    private val _milestones = MutableStateFlow<List<MilestoneEntity>>(emptyList())
    val milestones: StateFlow<List<MilestoneEntity>> = _milestones.asStateFlow()
    
    // 載入狀態
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // 錯誤訊息
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        loadActiveTarget()
    }
    
    /**
     * 載入當前活躍目標
     */
    private fun loadActiveTarget() {
        viewModelScope.launch {
            goalRepository.getActiveTarget(userId).collect { target ->
                _activeTarget.value = target
                
                // 如果目標存在，載入其里程碑
                target?.let {
                    loadMilestones(it.id)
                } ?: run {
                    _milestones.value = emptyList()
                }
            }
        }
    }
    
    /**
     * 載入目標的里程碑
     */
    private fun loadMilestones(targetId: Long) {
        viewModelScope.launch {
            goalRepository.getMilestonesByTarget(targetId).collect { milestoneList ->
                _milestones.value = milestoneList
            }
        }
    }
    
    /**
     * 創建新目標
     */
    fun createTarget(
        universityName: String,
        majorName: String,
        targetDate: Date,
        currentStatus: String,
        difficultyAnalysis: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                goalRepository.createTarget(
                    userId = userId,
                    universityName = universityName,
                    majorName = majorName,
                    targetDate = targetDate,
                    currentStatus = currentStatus,
                    difficultyAnalysis = difficultyAnalysis
                )
                android.util.Log.d("GoalViewModel", "✅ 目標創建成功")
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "❌ 創建目標失敗", e)
                _error.value = e.message ?: "創建目標失敗"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * 創建里程碑（由 AI 生成）
     */
    fun createMilestonesFromAI(
        targetId: Long,
        milestones: List<Pair<String, Int>> // (name, weight)
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                goalRepository.createMilestones(targetId, milestones)
                android.util.Log.d("GoalViewModel", "✅ 里程碑創建成功: ${milestones.size} 個")
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "❌ 創建里程碑失敗", e)
                _error.value = e.message ?: "創建里程碑失敗"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * 完成里程碑
     */
    fun completeMilestone(milestoneId: Long) {
        viewModelScope.launch {
            try {
                goalRepository.completeMilestone(milestoneId)
                android.util.Log.d("GoalViewModel", "✅ 里程碑已完成: $milestoneId")
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "❌ 完成里程碑失敗", e)
                _error.value = e.message ?: "完成里程碑失敗"
            }
        }
    }
    
    /**
     * 取消完成里程碑
     */
    fun uncompleteMilestone(milestoneId: Long) {
        viewModelScope.launch {
            try {
                goalRepository.uncompleteMilestone(milestoneId)
                android.util.Log.d("GoalViewModel", "✅ 里程碑已取消完成: $milestoneId")
            } catch (e: Exception) {
                android.util.Log.e("GoalViewModel", "❌ 取消完成里程碑失敗", e)
                _error.value = e.message ?: "取消完成里程碑失敗"
            }
        }
    }
    
    /**
     * 獲取距離目標日期的天數
     */
    suspend fun getDaysUntilTarget(): Int? {
        val target = _activeTarget.value ?: return null
        return goalRepository.getDaysUntilTarget(target.id)
    }
    
    /**
     * 清除錯誤訊息
     */
    fun clearError() {
        _error.value = null
    }
}









