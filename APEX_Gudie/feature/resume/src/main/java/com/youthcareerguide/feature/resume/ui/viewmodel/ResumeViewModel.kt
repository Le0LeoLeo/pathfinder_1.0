package com.youthcareerguide.feature.resume.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.entity.*
import com.youthcareerguide.feature.resume.data.repository.ResumeDataRepository
import com.youthcareerguide.feature.resume.data.repository.ResumeRepository
import com.youthcareerguide.feature.resume.ui.model.ResumeDataType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

/**
 * 履历ViewModel
 * 管理履历数据、统计、首次使用等状态
 */
@HiltViewModel
class ResumeViewModel @Inject constructor(
    private val resumeRepository: ResumeRepository,
    private val resumeDataRepository: ResumeDataRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // 履历列表
    private val _resumes = MutableStateFlow<List<ResumeEntity>>(emptyList())
    val resumes: StateFlow<List<ResumeEntity>> = _resumes.asStateFlow()

    // 当前履历
    private val _currentResume = MutableStateFlow<ResumeEntity?>(null)
    val currentResume: StateFlow<ResumeEntity?> = _currentResume.asStateFlow()

    // 履历统计数据
    private val _resumeStats = MutableStateFlow(ResumeStats())
    val resumeStats: StateFlow<ResumeStats> = _resumeStats.asStateFlow()

    // UI状态
    private val _uiState = MutableStateFlow(ResumeUiState())
    val uiState: StateFlow<ResumeUiState> = _uiState.asStateFlow()

    // 初始化标志，避免 init 块中立即加载导致崩溃
    private var isInitialized = false

    /**
     * 手动初始化 ViewModel
     * 避免在 init 块中立即加载数据导致崩溃
     */
    fun initialize() {
        if (isInitialized) return
        isInitialized = true
        
        loadResumes()
        loadResumeStats()
    }

    /**
     * 加载履历列表
     */
    private fun loadResumes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // 持续订阅 Flow 以获取数据库更新
                resumeRepository.getAllResumes()
                    .catch { e ->
                        // 捕获 Flow 中的异常
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "加载履历失败: ${e.message}",
                            isLoading = false
                        )
                    }
                    .collect { resumeList ->
                        _resumes.value = resumeList
                        // 第一次加载完成后，将加载状态设置为 false
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载履历失败: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * 加载履历统计数据
     */
    fun loadResumeStats() {
        viewModelScope.launch {
            try {
                resumeDataRepository.getAllResumeData("current_user")
                    .catch { e ->
                        // 捕获 Flow 中的异常
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "加载统计数据失败: ${e.message}"
                        )
                    }
                    .collect { dataList ->
                        val stats = ResumeStats(
                            certificateCount = dataList.count { it.type == ResumeDataType.CERTIFICATE.dataType },
                            awardCount = dataList.count { it.type == ResumeDataType.AWARD.dataType },
                            volunteerHours = dataList
                                .filter { it.type == ResumeDataType.VOLUNTEER.dataType }
                                .mapNotNull { it.hoursContributed }
                                .sum(),
                            educationCount = dataList.count { it.type == ResumeDataType.EDUCATION.dataType },
                            experienceCount = dataList.count { it.type == ResumeDataType.EXPERIENCE.dataType },
                            skillCount = dataList.count { it.type == ResumeDataType.SKILL.dataType },
                            projectCount = dataList.count { it.type == ResumeDataType.PROJECT.dataType },
                            languageCount = dataList.count { it.type == ResumeDataType.LANGUAGE.dataType },
                            completeness = calculateCompleteness(dataList)
                        )
                        _resumeStats.value = stats
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "加载统计数据失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 计算完整度
     */
    private fun calculateCompleteness(dataList: List<ResumeDataEntity>): Int {
        if (dataList.isEmpty()) return 0
        
        // 基础分数配置
        val requiredTypes = listOf(
            ResumeDataType.EDUCATION,      // 20分
            ResumeDataType.EXPERIENCE,     // 20分
            ResumeDataType.SKILL,          // 15分
            ResumeDataType.PROJECT,        // 15分
        )
        
        val bonusTypes = listOf(
            ResumeDataType.CERTIFICATE,    // 10分
            ResumeDataType.AWARD,          // 10分
            ResumeDataType.VOLUNTEER,      // 5分
            ResumeDataType.LANGUAGE,       // 5分
        )
        
        var score = 0
        
        // 必填项评分
        requiredTypes.forEach { type ->
            val count = dataList.count { it.type == type.dataType }
            when (type) {
                ResumeDataType.EDUCATION -> score += minOf(count * 10, 20)
                ResumeDataType.EXPERIENCE -> score += minOf(count * 10, 20)
                ResumeDataType.SKILL -> score += minOf(count * 5, 15)
                ResumeDataType.PROJECT -> score += minOf(count * 7, 15)
                else -> {}
            }
        }
        
        // 加分项
        bonusTypes.forEach { type ->
            val count = dataList.count { it.type == type.dataType }
            when (type) {
                ResumeDataType.CERTIFICATE -> score += minOf(count * 5, 10)
                ResumeDataType.AWARD -> score += minOf(count * 5, 10)
                ResumeDataType.VOLUNTEER -> score += minOf(count * 2, 5)
                ResumeDataType.LANGUAGE -> score += minOf(count * 2, 5)
                else -> {}
            }
        }
        
        return minOf(score, 100)
    }

    /**
     * 检查是否首次使用
     */
    fun checkFirstTimeUser() {
        viewModelScope.launch {
            val prefs = context.getSharedPreferences("resume_prefs", Context.MODE_PRIVATE)
            val isFirstTime = prefs.getBoolean("is_first_time", true)
            _uiState.value = _uiState.value.copy(isFirstTime = isFirstTime)
        }
    }

    /**
     * 标记首次引导已显示
     */
    fun markFirstTimeGuideShown() {
        viewModelScope.launch {
            val prefs = context.getSharedPreferences("resume_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_first_time", false).apply()
            _uiState.value = _uiState.value.copy(isFirstTime = false)
        }
    }

    /**
     * 添加示例数据
     */
    fun addSampleData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                // 添加示例教育经历
                resumeDataRepository.createResumeData(createSampleEducation())
                
                // 添加示例工作经历
                resumeDataRepository.createResumeData(createSampleExperience())
                
                // 添加示例技能
                listOf("Python", "Java", "Kotlin").forEach { skill ->
                    resumeDataRepository.createResumeData(createSampleSkill(skill))
                }
                
                // 添加示例证书
                resumeDataRepository.createResumeData(createSampleCertificate())
                
                // 添加示例奖项
                resumeDataRepository.createResumeData(createSampleAward())
                
                // 添加示例义工
                resumeDataRepository.createResumeData(createSampleVolunteer())
                
                _uiState.value = _uiState.value.copy(
                    successMessage = "示例数据添加成功！"
                )
                
                // 重新加载统计
                loadResumeStats()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "添加示例数据失败: ${e.message}"
                )
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    /**
     * 加载履历
     */
    fun loadResume(resumeId: String) {
        viewModelScope.launch {
            resumeRepository.getResumeById(resumeId).collect { resume ->
                _currentResume.value = resume
            }
        }
    }

    /**
     * 创建履历
     */
    fun createResume(name: String, templateId: String) {
        viewModelScope.launch {
            val newResume = ResumeEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                originalFileName = null,
                originalFilePath = null,
                copiedFilePath = null,
                ocrText = null,
                aiAnalysis = null,
                templateId = templateId,
                templateData = "",
                pdfPath = null,
                createdAt = Date(),
                updatedAt = Date(),
                isFavorite = false
            )
            resumeRepository.createResume(newResume)
        }
    }

    /**
     * 更新履历
     */
    fun updateResume(resume: ResumeEntity) {
        viewModelScope.launch {
            resumeRepository.updateResume(resume.copy(updatedAt = Date()))
        }
    }

    /**
     * 删除履历
     */
    fun deleteResume(resumeId: String) {
        viewModelScope.launch {
            resumeRepository.deleteResume(resumeId)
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

    // ==================== 示例数据创建函数 ====================
    
    /**
     * 创建示例履历数据实体（简化版）
     */
    private fun createSimpleResumeData(
        type: ResumeDataEntity.DataType,
        typeValue: String,
        title: String,
        subtitle: String? = null,
        organization: String? = null,
        description: String? = null,
        startDate: Date? = null,
        endDate: Date? = null
    ) = ResumeDataEntity(
        id = UUID.randomUUID().toString(),
        userId = "sample_user",
        type = type,
        category = null,
        title = title,
        subtitle = subtitle,
        organization = organization,
        description = description,
        details = null,
        date = null,
        startDate = startDate,
        endDate = endDate,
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
        displayOrder = 1,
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

    private fun createSampleEducation() = createSimpleResumeData(
        type = ResumeDataType.EDUCATION.dataType,
        typeValue = ResumeDataType.EDUCATION.value,
        title = "國立臺灣大學",
        subtitle = "資訊工程學系 學士",
        organization = "國立臺灣大學",
        description = "主修軟體工程，GPA 3.8/4.0",
        startDate = Date(2020 - 1900, 8, 1),
        endDate = Date(2024 - 1900, 5, 30)
    )

    private fun createSampleExperience() = createSimpleResumeData(
        type = ResumeDataType.EXPERIENCE.dataType,
        typeValue = ResumeDataType.EXPERIENCE.value,
        title = "Android 開發實習生",
        subtitle = "科技股份有限公司",
        organization = "科技股份有限公司",
        description = "負責開發和維護 Android 應用程式，參與敏捷開發團隊",
        startDate = Date(2023 - 1900, 6, 1),
        endDate = Date(2023 - 1900, 11, 31)
    )

    private fun createSampleSkill(skillName: String) = createSimpleResumeData(
        type = ResumeDataType.SKILL.dataType,
        typeValue = ResumeDataType.SKILL.value,
        title = skillName,
        subtitle = "熟練",
        description = "具備 2 年以上實踐經驗"
    )

    private fun createSampleCertificate() = createSimpleResumeData(
        type = ResumeDataType.CERTIFICATE.dataType,
        typeValue = ResumeDataType.CERTIFICATE.value,
        title = "Google Associate Android Developer",
        subtitle = "Google",
        organization = "Google",
        description = "通過 Google 官方 Android 開發者認證"
    )

    private fun createSampleAward() = createSimpleResumeData(
        type = ResumeDataType.AWARD.dataType,
        typeValue = ResumeDataType.AWARD.value,
        title = "黑客松競賽第一名",
        subtitle = "臺灣大學",
        organization = "國立臺灣大學",
        description = "帶領團隊開發智能履歷生成系統，獲得評審一致好評"
    )

    private fun createSampleVolunteer() = createSimpleResumeData(
        type = ResumeDataType.VOLUNTEER.dataType,
        typeValue = ResumeDataType.VOLUNTEER.value,
        title = "程式教學志工",
        subtitle = "偏鄉教育協會",
        organization = "偏鄉教育協會",
        description = "教導偏鄉兒童基礎程式設計課程",
        startDate = Date(2022 - 1900, 8, 1),
        endDate = Date(2023 - 1900, 5, 30)
    )
}

/**
 * 履历统计数据
 */
data class ResumeStats(
    val certificateCount: Int = 0,
    val awardCount: Int = 0,
    val volunteerHours: Int = 0,
    val educationCount: Int = 0,
    val experienceCount: Int = 0,
    val skillCount: Int = 0,
    val projectCount: Int = 0,
    val languageCount: Int = 0,
    val completeness: Int = 0
)

/**
 * 履历UI状态
 */
data class ResumeUiState(
    val isLoading: Boolean = false,
    val isFirstTime: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)


