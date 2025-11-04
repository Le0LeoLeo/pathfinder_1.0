package com.youthcareerguide.feature.resume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.ui.model.ResumeDataType
import com.youthcareerguide.feature.resume.data.repository.ResumeDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

/**
 * 履历数据ViewModel
 * 管理履历数据项的CRUD操作
 */
@HiltViewModel
class ResumeDataViewModel @Inject constructor(
    private val repository: ResumeDataRepository
) : ViewModel() {

    // TODO: 从认证服务获取当前用户ID
    private val currentUserId = "current_user"

    // 所有履历数据
    private val _allResumeData = MutableStateFlow<List<ResumeDataEntity>>(emptyList())
    val allResumeData: StateFlow<List<ResumeDataEntity>> = _allResumeData.asStateFlow()

    // 当前编辑的数据项
    private val _currentDataItem = MutableStateFlow<ResumeDataEntity?>(null)
    val currentDataItem: StateFlow<ResumeDataEntity?> = _currentDataItem.asStateFlow()

    // UI状态
    private val _uiState = MutableStateFlow(ResumeDataUiState())
    val uiState: StateFlow<ResumeDataUiState> = _uiState.asStateFlow()

    /**
     * 加载所有履历数据
     */
    fun loadAllResumeData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.getAllResumeData(currentUserId).collect { dataList ->
                    _allResumeData.value = dataList.sortedWith(
                        compareBy<ResumeDataEntity> { it.type }
                            .thenBy { it.displayOrder }
                            .thenByDescending { it.updatedAt }
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载数据失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * 根据类型加载数据
     */
    fun loadDataByType(type: ResumeDataType.TypeWrapper) {
        viewModelScope.launch {
            try {
                repository.getResumeDataByType(currentUserId, type.dataType).collect { dataList ->
                    _allResumeData.value = dataList
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载${type.value}数据失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 加载单个数据项
     */
    fun loadDataItem(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.getResumeDataById(id).collect { dataItem ->
                    _currentDataItem.value = dataItem
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载数据项失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * 创建新数据项
     */
    fun createNewDataItem(type: ResumeDataType.TypeWrapper) {
        viewModelScope.launch {
            try {
                val newItem = createEmptyDataEntity(type)
                repository.createResumeData(newItem)
                _currentDataItem.value = newItem
                _uiState.value = _uiState.value.copy(
                    successMessage = "创建成功"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "创建失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 创建空的数据实体
     */
    private fun createEmptyDataEntity(type: ResumeDataType.TypeWrapper) = ResumeDataEntity(
        id = UUID.randomUUID().toString(),
        userId = currentUserId,
        type = type.dataType,
        category = null,
        title = "",
        subtitle = null,
        organization = null,
        description = null,
        details = null,
        date = null,
        startDate = null,
        endDate = null,
        duration = null,
        validUntil = null,
        isExpired = false,
        filePath = null,
        fileType = null,
        fileSize = null,
        thumbnailPath = null,
        additionalFiles = null,
        extractedText = null,
        ocrConfidence = null,
        aiProcessed = false,
        aiOptimizedDescription = null,
        keywords = null,
        aiSuggestions = null,
        importance = 3,
        relevanceScore = null,
        impactScore = null,
        uniquenessScore = null,
        overallScore = null,
        grade = null,
        gradeType = null,
        rank = null,
        gpa = null,
        percentile = null,
        skillLevel = null,
        proficiency = null,
        yearsOfExperience = null,
        certifiedBy = null,
        projectRole = null,
        teamSize = null,
        technologies = null,
        outcomes = null,
        projectUrl = null,
        volunteerType = null,
        beneficiaries = null,
        hoursContributed = null,
        impactDescription = null,
        awardLevel = null,
        competitionType = null,
        participants = null,
        winnerCount = null,
        prize = null,
        isComplete = false,
        completeness = 0,
        verifiedBy = null,
        verifiedAt = null,
        verificationCode = null,
        isVerified = false,
        displayOrder = _allResumeData.value.size + 1,
        color = null,
        tags = null,
        isPinned = false,
        shareableLink = null,
        lastAccessedAt = null,
        isPublic = false,
        source = null,
        sourceId = null,
        notes = null,
        metadata = null,
        createdAt = Date(),
        updatedAt = Date()
    )

    /**
     * 更新数据项
     */
    fun updateDataItem(dataItem: ResumeDataEntity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            try {
                repository.updateResumeData(dataItem.copy(updatedAt = Date()))
                _uiState.value = _uiState.value.copy(
                    successMessage = "保存成功"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "保存失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isSaving = false)
            }
        }
    }

    /**
     * 删除数据项
     */
    fun deleteResumeData(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteResumeDataById(id)
                _uiState.value = _uiState.value.copy(
                    successMessage = "删除成功"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "删除失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 切换可见性
     */
    fun toggleVisibility(id: String) {
        viewModelScope.launch {
            try {
                val item = _allResumeData.value.find { it.id == id }
                item?.let {
                    repository.updateResumeData(
                        it.copy(
                            isPublic = !it.isPublic,
                            updatedAt = Date()
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "切换可见性失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 批量导入数据
     */
    fun importDataList(dataList: List<ResumeDataEntity>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                dataList.forEach { data ->
                    repository.createResumeData(data)
                }
                _uiState.value = _uiState.value.copy(
                    successMessage = "导入${dataList.size}个项目成功"
                )
                loadAllResumeData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "导入失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * 更新排序
     */
    fun updateSortOrder(itemId: String, newOrder: Int) {
        viewModelScope.launch {
            try {
                val item = _allResumeData.value.find { it.id == itemId }
                item?.let {
                    repository.updateResumeData(
                        it.copy(
                            displayOrder = newOrder,
                            updatedAt = Date()
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "更新排序失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 清除错误消息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * 清除成功消息
     */
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}

/**
 * 履历数据UI状态
 */
data class ResumeDataUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

