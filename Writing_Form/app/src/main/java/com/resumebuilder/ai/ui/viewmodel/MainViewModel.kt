package com.resumebuilder.ai.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resumebuilder.ai.data.local.AppDatabase
import com.resumebuilder.ai.data.local.entity.ResumeEntity
import com.resumebuilder.ai.data.model.ResumeData
import com.resumebuilder.ai.data.repository.ResumeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * 主ViewModel
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getInstance(application)
    private val repository = ResumeRepository(
        context = application,
        resumeDao = database.resumeDao(),
        chatMessageDao = database.chatMessageDao()
    )
    
    // 所有履历列表
    val resumes: StateFlow<List<ResumeEntity>> = repository.getAllResumes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // UI状态
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    // 当前选中的履历
    private val _currentResume = MutableStateFlow<ResumeEntity?>(null)
    val currentResume: StateFlow<ResumeEntity?> = _currentResume.asStateFlow()
    
    // 分析结果
    private val _analysisResult = MutableStateFlow<ResumeData?>(null)
    val analysisResult: StateFlow<ResumeData?> = _analysisResult.asStateFlow()
    
    /**
     * 创建新履历
     */
    fun createNewResume(name: String) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading("创建履历...")
                val id = repository.createResume(name)
                val resume = repository.getResumeById(id)
                _currentResume.value = resume
                _uiState.value = UiState.Success("履历创建成功")
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "创建失败")
            }
        }
    }
    
    /**
     * 加载履历
     */
    fun loadResume(id: Long) {
        viewModelScope.launch {
            try {
                val resume = repository.getResumeById(id)
                _currentResume.value = resume
                
                // 如果有分析结果，加载它
                resume?.aiAnalysisResult?.let { json ->
                    try {
                        val data = com.google.gson.Gson().fromJson(json, ResumeData::class.java)
                        _analysisResult.value = data
                    } catch (e: Exception) {
                        // JSON解析失败
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("加载失败: ${e.message}")
            }
        }
    }
    
    /**
     * 上传文件
     */
    fun uploadFile(uri: Uri, resumeId: Long) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading("上传文件中...")
                repository.processFileUpload(uri, resumeId)
                    .onSuccess { filePath ->
                        _uiState.value = UiState.Success("文件上传成功")
                        // 自动开始OCR
                        performOcr(filePath, resumeId)
                    }
                    .onFailure { e ->
                        _uiState.value = UiState.Error("上传失败: ${e.message}")
                    }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("上传异常: ${e.message}")
            }
        }
    }
    
    /**
     * 执行OCR识别
     */
    fun performOcr(filePath: String, resumeId: Long) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading("正在识别文字...")
                repository.performOcr(filePath, resumeId)
                    .onSuccess { extractedText ->
                        _uiState.value = UiState.Success("文字识别成功")
                        // 自动开始AI分析
                        analyzeWithAI(extractedText, resumeId)
                    }
                    .onFailure { e ->
                        _uiState.value = UiState.Error("识别失败: ${e.message}")
                    }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("识别异常: ${e.message}")
            }
        }
    }
    
    /**
     * AI分析
     */
    fun analyzeWithAI(text: String, resumeId: Long) {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading("AI分析中...")
                repository.analyzeWithAI(text, resumeId)
                    .onSuccess { resumeData ->
                        _analysisResult.value = resumeData
                        _uiState.value = UiState.Success("分析完成")
                        // 重新加载履历
                        loadResume(resumeId)
                    }
                    .onFailure { e ->
                        _uiState.value = UiState.Error("分析失败: ${e.message}")
                    }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("分析异常: ${e.message}")
            }
        }
    }
    
    /**
     * 删除履历
     */
    fun deleteResume(resume: ResumeEntity) {
        viewModelScope.launch {
            try {
                repository.deleteResume(resume)
                _uiState.value = UiState.Success("已删除")
            } catch (e: Exception) {
                _uiState.value = UiState.Error("删除失败: ${e.message}")
            }
        }
    }
    
    /**
     * 保存编辑后的内容
     */
    fun saveEditedContent(resumeId: Long, data: ResumeData) {
        viewModelScope.launch {
            try {
                val resume = repository.getResumeById(resumeId)
                if (resume != null) {
                    val json = com.google.gson.Gson().toJson(data)
                    repository.updateResume(
                        resume.copy(
                            editedContent = json,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    _uiState.value = UiState.Success("保存成功")
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("保存失败: ${e.message}")
            }
        }
    }
    
    /**
     * 重置状态
     */
    fun resetUiState() {
        _uiState.value = UiState.Idle
    }
    
    /**
     * UI状态封装
     */
    sealed class UiState {
        object Idle : UiState()
        data class Loading(val message: String) : UiState()
        data class Success(val message: String) : UiState()
        data class Error(val message: String) : UiState()
    }
}

