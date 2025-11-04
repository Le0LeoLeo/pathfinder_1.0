package com.youthcareerguide.feature.resume.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.youthcareerguide.feature.resume.data.dao.ResumeDataDao
import com.youthcareerguide.feature.resume.data.dao.UserBasicInfoDao
import com.youthcareerguide.feature.resume.data.database.ResumeDatabase
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.model.ResumeStatistics
import com.youthcareerguide.feature.resume.data.model.DocumentExtractionResult
import com.youthcareerguide.feature.resume.data.model.ResumeTemplate
import com.youthcareerguide.feature.resume.data.repository.BaiduOcrRepository
import com.youthcareerguide.feature.resume.data.repository.DeepSeekRepository
import com.youthcareerguide.feature.resume.data.repository.ResumeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

/**
 * 履历编写 ViewModel
 */
class ResumeBuilderViewModel : ViewModel() {
    
    private lateinit var database: ResumeDatabase
    private lateinit var userBasicInfoDao: UserBasicInfoDao
    private lateinit var resumeDataDao: ResumeDataDao
    private lateinit var resumeRepository: ResumeRepository
    private lateinit var baiduOcrRepository: BaiduOcrRepository
    private lateinit var deepSeekRepository: DeepSeekRepository
    
    private val gson = Gson()
    
    // UI 状态
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _currentUserId = MutableStateFlow("default_user") // 在实际应用中应从auth模块获取
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()
    
    // 用户基本信息
    private val _userBasicInfo = MutableStateFlow<UserBasicInfoEntity?>(null)
    val userBasicInfo: StateFlow<UserBasicInfoEntity?> = _userBasicInfo.asStateFlow()
    
    // 履历资料列表
    private val _resumeDataList = MutableStateFlow<List<ResumeDataEntity>>(emptyList())
    val resumeDataList: StateFlow<List<ResumeDataEntity>> = _resumeDataList.asStateFlow()
    
    // 履历统计
    private val _resumeStatistics = MutableStateFlow(ResumeStatistics())
    val resumeStatistics: StateFlow<ResumeStatistics> = _resumeStatistics.asStateFlow()
    
    // 当前选择的资料类型
    private val _selectedDataType = MutableStateFlow<ResumeDataEntity.DataType?>(null)
    val selectedDataType: StateFlow<ResumeDataEntity.DataType?> = _selectedDataType.asStateFlow()
    
    // 文档提取结果
    private val _extractionResult = MutableStateFlow<DocumentExtractionResult?>(null)
    val extractionResult: StateFlow<DocumentExtractionResult?> = _extractionResult.asStateFlow()
    
    // 选择的模板
    private val _selectedTemplate = MutableStateFlow<ResumeTemplate?>(null)
    val selectedTemplate: StateFlow<ResumeTemplate?> = _selectedTemplate.asStateFlow()
    
    // 生成的履历内容
    private val _generatedResumeContent = MutableStateFlow<String?>(null)
    val generatedResumeContent: StateFlow<String?> = _generatedResumeContent.asStateFlow()
    
    /**
     * 初始化 ViewModel
     */
    fun initialize(context: Context) {
        if (!::database.isInitialized) {
            database = ResumeDatabase.getDatabase(context)
            userBasicInfoDao = database.userBasicInfoDao()
            resumeDataDao = database.resumeDataDao()
            
            baiduOcrRepository = BaiduOcrRepository(context)
            deepSeekRepository = DeepSeekRepository(gson)
            resumeRepository = ResumeRepository(
                context,
                userBasicInfoDao,
                resumeDataDao,
                baiduOcrRepository,
                deepSeekRepository
            )
            
            loadUserData()
        }
    }
    
    /**
     * 加载用户数据
     */
    private fun loadUserData() {
        viewModelScope.launch {
            // 加载用户基本信息
            userBasicInfoDao.getUserBasicInfo(_currentUserId.value).collect { userInfo ->
                _userBasicInfo.value = userInfo
            }
        }
        
        viewModelScope.launch {
            // 加载履历资料
            resumeDataDao.getAllResumeData(_currentUserId.value).collect { dataList ->
                _resumeDataList.value = dataList
                updateStatistics(dataList)
            }
        }
    }
    
    /**
     * 更新统计数据
     */
    private fun updateStatistics(dataList: List<ResumeDataEntity>) {
        val certificateCount = dataList.count { it.type == ResumeDataEntity.DataType.CERTIFICATE }
        val volunteerHours = dataList.filter { it.type == ResumeDataEntity.DataType.VOLUNTEER }
            .sumOf { it.details?.toIntOrNull() ?: 0 }
        val awardCount = dataList.count { it.type == ResumeDataEntity.DataType.AWARD }
        
        val transcripts = dataList.filter { it.type == ResumeDataEntity.DataType.TRANSCRIPT }
        val hasGrade10 = transcripts.any { it.details?.contains("高一") == true || it.details?.contains("GRADE_10") == true }
        val hasGrade11 = transcripts.any { it.details?.contains("高二") == true || it.details?.contains("GRADE_11") == true }
        val hasGrade12 = transcripts.any { it.details?.contains("高三") == true || it.details?.contains("GRADE_12") == true }
        
        _resumeStatistics.value = ResumeStatistics(
            certificateCount = certificateCount,
            volunteerHours = volunteerHours,
            awardCount = awardCount,
            hasGrade10Transcript = hasGrade10,
            hasGrade11Transcript = hasGrade11,
            hasGrade12Transcript = hasGrade12
        )
    }
    
    /**
     * 保存用户基本信息
     */
    fun saveUserBasicInfo(
        userName: String,
        email: String,
        phone: String,
        city: String,
        postalCode: String
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val userInfo = UserBasicInfoEntity(
                    userId = _currentUserId.value,
                    userName = userName,
                    email = email,
                    phone = phone,
                    city = city,
                    postalCode = postalCode
                )
                userBasicInfoDao.insertUserBasicInfo(userInfo)
                _userBasicInfo.value = userInfo
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "保存用户信息失败: ${e.message}"
            }
        }
    }
    
    /**
     * 选择资料类型
     */
    fun selectDataType(dataType: ResumeDataEntity.DataType) {
        _selectedDataType.value = dataType
        _extractionResult.value = null
    }
    
    /**
     * 从文件提取资料
     */
    fun extractDataFromFile(uri: Uri) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val dataType = _selectedDataType.value
                if (dataType == null) {
                    _errorMessage.value = "请先选择资料类型"
                    _isLoading.value = false
                    return@launch
                }
                
                val result = resumeRepository.extractDataFromFile(uri, dataType)
                _isLoading.value = false
                
                if (result.isSuccess) {
                    _extractionResult.value = result.getOrNull()
                } else {
                    _errorMessage.value = "提取失败: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "提取失败: ${e.message}"
            }
        }
    }
    
    /**
     * 保存履历资料
     */
    fun saveResumeData(
        title: String,
        organization: String?,
        dateStr: String?,
        details: String?,
        filePath: String?
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val dataType = _selectedDataType.value
                if (dataType == null) {
                    _errorMessage.value = "请先选择资料类型"
                    _isLoading.value = false
                    return@launch
                }
                
                // 解析日期
                val date = try {
                    if (!dateStr.isNullOrBlank()) {
                        // 简单的日期解析，可根据需要优化
                        java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    null
                }
                
                val resumeData = ResumeDataEntity(
                    id = UUID.randomUUID().toString(),
                    userId = _currentUserId.value,
                    type = dataType,
                    title = title,
                    organization = organization,
                    date = date,
                    details = details,
                    filePath = filePath,
                    createdAt = Date(),
                    updatedAt = Date()
                )
                
                resumeDataDao.insertResumeData(resumeData)
                _isLoading.value = false
                _selectedDataType.value = null
                _extractionResult.value = null
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "保存失败: ${e.message}"
            }
        }
    }
    
    /**
     * 更新履历资料
     */
    fun updateResumeData(
        id: String,
        title: String,
        organization: String?,
        dateStr: String?,
        details: String?
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val existingData = resumeDataDao.getResumeDataById(id)
                if (existingData != null) {
                    val date = try {
                        if (!dateStr.isNullOrBlank()) {
                            java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
                        } else {
                            null
                        }
                    } catch (e: Exception) {
                        null
                    }
                    
                    val updatedData = existingData.copy(
                        title = title,
                        organization = organization,
                        date = date,
                        details = details,
                        updatedAt = Date()
                    )
                    
                    resumeDataDao.updateResumeData(updatedData)
                    _isLoading.value = false
                } else {
                    _isLoading.value = false
                    _errorMessage.value = "资料不存在"
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "更新失败: ${e.message}"
            }
        }
    }
    
    /**
     * 删除履历资料
     */
    fun deleteResumeData(id: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                resumeDataDao.deleteResumeDataById(id)
                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "删除失败: ${e.message}"
            }
        }
    }
    
    /**
     * 选择模板
     */
    fun selectTemplate(template: ResumeTemplate) {
        _selectedTemplate.value = template
    }
    
    /**
     * 生成履历
     */
    fun generateResume() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val template = _selectedTemplate.value
                if (template == null) {
                    _errorMessage.value = "请先选择模板"
                    _isLoading.value = false
                    return@launch
                }
                
                val userInfo = _userBasicInfo.value
                if (userInfo == null) {
                    _errorMessage.value = "请先填写基本信息"
                    _isLoading.value = false
                    return@launch
                }
                
                val userData = mapOf(
                    "userInfo" to mapOf(
                        "userName" to userInfo.userName,
                        "email" to userInfo.email,
                        "phone" to userInfo.phone,
                        "city" to userInfo.city,
                        "postalCode" to userInfo.postalCode
                    )
                )
                
                val resumeData = _resumeDataList.value
                
                val result = deepSeekRepository.generateResumeWithTemplate(
                    template.id,
                    userData,
                    resumeData
                )
                
                _isLoading.value = false
                
                if (result.isSuccess) {
                    _generatedResumeContent.value = result.getOrNull()
                } else {
                    _errorMessage.value = "生成履历失败: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.value = "生成履历失败: ${e.message}"
            }
        }
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * 重置提取结果
     */
    fun resetExtractionResult() {
        _extractionResult.value = null
    }
}
