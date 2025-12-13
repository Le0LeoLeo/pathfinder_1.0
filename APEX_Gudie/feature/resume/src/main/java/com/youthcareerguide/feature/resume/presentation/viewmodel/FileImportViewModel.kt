package com.youthcareerguide.feature.resume.presentation.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.database.ResumeDatabase
import com.youthcareerguide.feature.resume.data.entity.FileEntity
import com.youthcareerguide.feature.resume.data.repository.FileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 文件导入 ViewModel
 * 管理文件导入和处理的UI状态
 */
class FileImportViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: FileRepository
    private val currentUserId = "current_user" // TODO: 从用户会话获取
    
    // UI状态
    private val _files = MutableStateFlow<List<FileEntity>>(emptyList())
    val files: StateFlow<List<FileEntity>> = _files.asStateFlow()
    
    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()
    
    private val _importProgress = MutableStateFlow(0f)
    val importProgress: StateFlow<Float> = _importProgress.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()
    
    init {
        val database = ResumeDatabase.getDatabase(application)
        repository = FileRepository(application, database.fileDao())
        
        loadFiles()
    }
    
    /**
     * 加载所有文件
     */
    fun loadFiles() {
        viewModelScope.launch {
            try {
                repository.getUserFiles(currentUserId).collect { fileList ->
                    _files.value = fileList.sortedByDescending { it.uploadedAt }
                }
            } catch (e: Exception) {
                _errorMessage.value = "加载失败: ${e.message}"
            }
        }
    }
    
    /**
     * 导入文件
     */
    fun importFile(
        uri: Uri,
        schoolYear: String = "高一",
        category: String = "其他",
        tags: List<String> = emptyList(),
        contextMap: Map<String, String>? = null
    ) {
        viewModelScope.launch {
            _isImporting.value = true
            _importProgress.value = 0.1f
            
            try {
                val result = repository.importAndProcessFile(
                    uri = uri,
                    userId = currentUserId,
                    schoolYear = schoolYear,
                    category = category,
                    tags = tags,
                    contextMap = contextMap
                )
                
                result.fold(
                    onSuccess = { file ->
                        _importProgress.value = 1.0f
                        _successMessage.value = "文件导入成功：${file.originalFileName}"
                        _isImporting.value = false
                        loadFiles() // 重新加载文件列表
                    },
                    onFailure = { error ->
                        _errorMessage.value = "导入失败: ${error.message}"
                        _isImporting.value = false
                        _importProgress.value = 0f
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "导入失败: ${e.message}"
                _isImporting.value = false
                _importProgress.value = 0f
            }
        }
    }
    
    /**
     * 批量导入文件
     */
    fun importMultipleFiles(
        uris: List<Uri>,
        schoolYear: String = "高一",
        category: String = "其他",
        tags: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _isImporting.value = true
            _importProgress.value = 0f
            
            var successCount = 0
            var failCount = 0
            
            uris.forEachIndexed { index, uri ->
                try {
                    val result = repository.importAndProcessFile(
                        uri = uri,
                        userId = currentUserId,
                        schoolYear = schoolYear,
                        category = category,
                        tags = tags
                    )
                    
                    result.fold(
                        onSuccess = { successCount++ },
                        onFailure = { failCount++ }
                    )
                } catch (e: Exception) {
                    failCount++
                }
                
                // 更新进度
                _importProgress.value = (index + 1).toFloat() / uris.size
            }
            
            _successMessage.value = "导入完成：成功 $successCount 个，失败 $failCount 个"
            _isImporting.value = false
            loadFiles()
        }
    }
    
    /**
     * 删除文件
     */
    fun deleteFile(fileId: String) {
        viewModelScope.launch {
            try {
                val result = repository.deleteFile(fileId)
                result.fold(
                    onSuccess = {
                        _successMessage.value = "文件已删除"
                        loadFiles()
                    },
                    onFailure = { error ->
                        _errorMessage.value = "删除失败: ${error.message}"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "删除失败: ${e.message}"
            }
        }
    }
    
    /**
     * 重新处理文件
     */
    fun reprocessFile(fileId: String) {
        viewModelScope.launch {
            try {
                val result = repository.reprocessFile(fileId)
                result.fold(
                    onSuccess = {
                        _successMessage.value = "已重新开始处理"
                    },
                    onFailure = { error ->
                        _errorMessage.value = "处理失败: ${error.message}"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "处理失败: ${e.message}"
            }
        }
    }
    
    /**
     * 取消文件处理
     */
    fun cancelProcessing(fileId: String) {
        repository.cancelFileProcessing(fileId)
        _successMessage.value = "已取消处理"
    }
    
    /**
     * 按类别筛选
     */
    fun filterByCategory(category: String?) {
        viewModelScope.launch {
            try {
                if (category == null) {
                    loadFiles()
                } else {
                    repository.getFilesByCategory(currentUserId, category).collect { fileList ->
                        _files.value = fileList.sortedByDescending { it.uploadedAt }
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "筛选失败: ${e.message}"
            }
        }
    }
    
    /**
     * 清除消息
     */
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}







