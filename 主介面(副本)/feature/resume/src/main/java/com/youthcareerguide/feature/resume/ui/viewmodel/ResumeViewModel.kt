package com.youthcareerguide.feature.resume.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.dao.AiChatRecordDao
import com.youthcareerguide.feature.resume.data.dao.ResumeDao
import com.youthcareerguide.feature.resume.data.dao.ResumeTemplateDao
import com.youthcareerguide.feature.resume.data.database.ResumeDatabase
import com.youthcareerguide.feature.resume.data.entity.AiChatRecordEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.data.model.AiAnalysisResult
import com.youthcareerguide.feature.resume.data.model.ResumeTemplateConfig
import com.youthcareerguide.feature.resume.data.repository.BaiduOcrRepository
import com.youthcareerguide.feature.resume.data.repository.DeepSeekRepository
import com.youthcareerguide.feature.resume.data.repository.ResumeTemplateRepository
import com.youthcareerguide.feature.resume.data.model.ResumeData
import com.google.gson.Gson
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

/**
 * 履歷 ViewModel
 */
class ResumeViewModel : ViewModel() {
    
    private lateinit var database: ResumeDatabase
    private lateinit var resumeDao: ResumeDao
    private lateinit var templateDao: ResumeTemplateDao
    private lateinit var chatRecordDao: AiChatRecordDao
    
    private lateinit var ocrRepository: BaiduOcrRepository
    private lateinit var deepSeekRepository: DeepSeekRepository
    private lateinit var templateRepository: ResumeTemplateRepository
    
    val gson = Gson()
    
    // UI 狀態
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // 數據流
    private val _resumes = MutableStateFlow<List<ResumeEntity>>(emptyList())
    val resumes: StateFlow<List<ResumeEntity>> = _resumes.asStateFlow()
    
    private val _templates = MutableStateFlow<List<ResumeTemplateEntity>>(emptyList())
    val templates: StateFlow<List<ResumeTemplateEntity>> = _templates.asStateFlow()
    
    /**
     * 初始化 ViewModel
     */
    fun initialize(context: Context) {
        if (!::database.isInitialized) {
            database = ResumeDatabase.getDatabase(context)
            resumeDao = database.resumeDao()
            templateDao = database.resumeTemplateDao()
            chatRecordDao = database.aiChatRecordDao()
            
            ocrRepository = BaiduOcrRepository(context)
            deepSeekRepository = DeepSeekRepository(gson)
            templateRepository = ResumeTemplateRepository(context, gson)
            
            loadResumes()
            loadTemplates()
        }
    }
    
    /**
     * 加載履歷列表
     */
    private fun loadResumes() {
        viewModelScope.launch {
            resumeDao.getAllResumes().collect { resumeList ->
                _resumes.value = resumeList
            }
        }
    }
    
    /**
     * 加載模板列表
     */
    private fun loadTemplates() {
        viewModelScope.launch {
            templateDao.getAllActiveTemplates().collect { templateList ->
                _templates.value = templateList
            }
        }
    }
    
    /**
     * 根據 ID 獲取履歷
     */
    fun getResumeById(resumeId: String): Flow<ResumeEntity?> {
        return flow {
            emit(resumeDao.getResumeById(resumeId))
        }
    }
    
    /**
     * 創建新履歷
     */
    suspend fun createResume(resumeData: ResumeData): Result<String> {
        return try {
            val resumeId = UUID.randomUUID().toString()
            val resumeEntity = ResumeEntity(
                id = resumeId,
                name = resumeData.name ?: "新履歷",
                originalFileName = null,
                originalFilePath = null,
                copiedFilePath = null,
                ocrText = null,
                aiAnalysis = null,
                templateId = "default",
                templateData = gson.toJson(resumeData),
                pdfPath = null,
                createdAt = Date(),
                updatedAt = Date()
            )
            resumeDao.insertResume(resumeEntity)
            Result.success(resumeId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 更新履歷
     */
    suspend fun updateResume(resumeId: String, resumeData: ResumeData): Result<Unit> {
        return try {
            val existingResume = resumeDao.getResumeById(resumeId)
            if (existingResume != null) {
                val updatedResume = existingResume.copy(
                    name = resumeData.name ?: existingResume.name,
                    templateData = gson.toJson(resumeData),
                    updatedAt = Date()
                )
                resumeDao.updateResume(updatedResume)
                Result.success(Unit)
            } else {
                Result.failure(Exception("履歷不存在"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 插入履歷
     */
    suspend fun insertResume(resume: ResumeEntity) {
        resumeDao.insertResume(resume)
    }
    
    /**
     * 設置錯誤信息
     */
    fun setError(error: String?) {
        _errorMessage.value = error
    }
    
    /**
     * 清除錯誤信息
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * 從文件提取文字
     */
    suspend fun extractTextFromFile(uri: Uri): Result<String> {
        return try {
            _isLoading.value = true
            val result = ocrRepository.extractTextFromFile(uri)
            _isLoading.value = false
            result
        } catch (e: Exception) {
            _isLoading.value = false
            Result.failure(e)
        }
    }
    
    /**
     * 分析履歷內容
     */
    suspend fun analyzeResumeContent(text: String): Result<AiAnalysisResult> {
        return try {
            _isLoading.value = true
            val result = deepSeekRepository.analyzeResumeContent(text)
            _isLoading.value = false
            result
        } catch (e: Exception) {
            _isLoading.value = false
            Result.failure(e)
        }
    }
    
    /**
     * 獲取模板配置
     */
    fun getTemplateConfig(templateId: String): Flow<ResumeTemplateConfig?> {
        return flow {
            val template = templateDao.getTemplateById(templateId)
            if (template != null) {
                try {
                    val config = gson.fromJson(template.templateConfig, ResumeTemplateConfig::class.java)
                    emit(config)
                } catch (e: Exception) {
                    emit(null)
                }
            } else {
                emit(null)
            }
        }
    }
}
