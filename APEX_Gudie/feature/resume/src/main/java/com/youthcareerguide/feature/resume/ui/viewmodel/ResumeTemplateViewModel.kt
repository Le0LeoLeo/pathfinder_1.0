package com.youthcareerguide.feature.resume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.ui.model.TemplateCategory
import com.youthcareerguide.feature.resume.data.repository.ResumeTemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 履历模板ViewModel
 * 管理模板的加载、筛选、评分等操作
 */
@HiltViewModel
class ResumeTemplateViewModel @Inject constructor(
    private val repository: ResumeTemplateRepository
) : ViewModel() {

    // 所有模板
    private val _allTemplates = MutableStateFlow<List<ResumeTemplateEntity>>(emptyList())
    val allTemplates: StateFlow<List<ResumeTemplateEntity>> = _allTemplates.asStateFlow()

    // 当前选中的模板
    private val _selectedTemplate = MutableStateFlow<ResumeTemplateEntity?>(null)
    val selectedTemplate: StateFlow<ResumeTemplateEntity?> = _selectedTemplate.asStateFlow()

    // UI状态
    private val _uiState = MutableStateFlow(TemplateUiState())
    val uiState: StateFlow<TemplateUiState> = _uiState.asStateFlow()

    /**
     * 加载所有模板
     */
    fun loadAllTemplates() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.getAllTemplates().collect { templates ->
                    _allTemplates.value = templates.sortedWith(
                        compareByDescending<ResumeTemplateEntity> { it.isDefault }
                            .thenByDescending { it.rating }
                            .thenByDescending { it.usageCount }
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载模板失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * 根据分类加载模板
     */
    fun loadTemplatesByCategory(category: TemplateCategory) {
        viewModelScope.launch {
            try {
                repository.getTemplatesByCategory(category.name).collect { templates ->
                    _allTemplates.value = templates
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载${category.displayName}模板失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 加载推荐模板
     */
    fun loadRecommendedTemplates() {
        viewModelScope.launch {
            try {
                repository.getAllActiveTemplates().collect { templates ->
                    // 简单推荐：按评分排序取前10个
                    _allTemplates.value = templates.sortedByDescending { it.rating }.take(10)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载推荐模板失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 根据ID加载模板
     */
    fun loadTemplate(templateId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val template = repository.getTemplateById(templateId)
                _selectedTemplate.value = template
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载模板失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * 选择模板
     */
    fun selectTemplate(template: ResumeTemplateEntity) {
        _selectedTemplate.value = template
        // 增加使用次数
        incrementUsageCount(template.id)
    }

    /**
     * 增加使用次数
     */
    private fun incrementUsageCount(templateId: String) {
        viewModelScope.launch {
            try {
                val template = _allTemplates.value.find { it.id == templateId }
                template?.let {
                    repository.updateTemplate(
                        it.copy(usageCount = it.usageCount + 1)
                    )
                }
            } catch (e: Exception) {
                // 静默失败
            }
        }
    }

    /**
     * 给模板评分
     */
    fun rateTemplate(templateId: String, rating: Float) {
        viewModelScope.launch {
            try {
                val template = _allTemplates.value.find { it.id == templateId }
                template?.let {
                    // 计算新的平均评分
                    val newRatingCount = it.ratingCount + 1
                    val newAverageRating = 
                        (it.rating * it.ratingCount + rating) / newRatingCount
                    
                    repository.updateTemplate(
                        it.copy(
                            rating = newAverageRating,
                            ratingCount = newRatingCount
                        )
                    )
                    
                    _uiState.value = _uiState.value.copy(
                        successMessage = "評分成功"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "評分失敗: ${e.message}"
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
 * 模板UI状态
 */
data class TemplateUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

