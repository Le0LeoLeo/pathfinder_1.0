package com.youthcareerguide.feature.resume.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.repository.UserBasicInfoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 用户基本信息编辑ViewModel
 */
@HiltViewModel
class UserBasicInfoViewModel @Inject constructor(
    private val repository: UserBasicInfoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserBasicInfoUiState())
    val uiState: StateFlow<UserBasicInfoUiState> = _uiState.asStateFlow()

    private val _userBasicInfo = MutableStateFlow<UserBasicInfoEntity?>(null)
    val userBasicInfo: StateFlow<UserBasicInfoEntity?> = _userBasicInfo.asStateFlow()

    private val _validationErrors = MutableStateFlow<List<String>>(emptyList())
    val validationErrors: StateFlow<List<String>> = _validationErrors.asStateFlow()

    private val _completenessReport = MutableStateFlow<UserBasicInfoRepository.CompletenessReport?>(null)
    val completenessReport: StateFlow<UserBasicInfoRepository.CompletenessReport?> = _completenessReport.asStateFlow()

    /**
     * 加载用户信息
     */
    fun loadUserBasicInfo(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // 使用单次查询而不是持续订阅，避免加载状态永远不结束
                val userInfo = repository.getUserBasicInfoSync(userId)
                _userBasicInfo.value = userInfo
                
                // 自动验证
                userInfo?.let {
                    validateCurrentInfo(it)
                    checkCompleteness(it)
                }
                
                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    // ==================== 基本信息更新 ====================

    fun updateUserName(userName: String) {
        updateUserBasicInfo { it.copy(userName = userName) }
    }

    fun updateEmail(email: String) {
        updateUserBasicInfo { it.copy(email = email) }
    }

    fun updatePhone(phone: String) {
        updateUserBasicInfo { it.copy(phone = phone) }
    }

    fun updateGender(gender: String) {
        updateUserBasicInfo { it.copy(gender = gender) }
    }

    fun updateDateOfBirth(dateOfBirth: String) {
        updateUserBasicInfo { it.copy(dateOfBirth = dateOfBirth) }
    }

    fun updateNationality(nationality: String) {
        updateUserBasicInfo { it.copy(nationality = nationality) }
    }

    // ==================== 地址信息更新 ====================

    fun updateAddress(address: String) {
        updateUserBasicInfo { it.copy(address = address) }
    }

    fun updateCity(city: String) {
        updateUserBasicInfo { it.copy(city = city) }
    }

    fun updateDistrict(district: String) {
        updateUserBasicInfo { it.copy(district = district) }
    }

    fun updatePostalCode(postalCode: String) {
        updateUserBasicInfo { it.copy(postalCode = postalCode) }
    }

    // ==================== 学校信息更新 ====================

    fun updateSchool(school: String) {
        updateUserBasicInfo { it.copy(school = school) }
    }

    fun updateGrade(grade: String) {
        updateUserBasicInfo { it.copy(grade = grade) }
    }

    fun updateClassName(className: String) {
        updateUserBasicInfo { it.copy(className = className) }
    }

    fun updateStudentNumber(studentNumber: String) {
        updateUserBasicInfo { it.copy(studentNumber = studentNumber) }
    }

    // ==================== 证件信息更新 ====================

    fun updateIdNumber(idNumber: String) {
        updateUserBasicInfo { it.copy(idNumber = idNumber) }
    }

    fun updateStudentId(studentId: String) {
        updateUserBasicInfo { it.copy(studentId = studentId) }
    }

    fun updatePassportNumber(passportNumber: String) {
        updateUserBasicInfo { it.copy(passportNumber = passportNumber) }
    }

    // ==================== 科系意向更新 ====================

    fun updateMajorIntention(major: String) {
        updateUserBasicInfo { it.copy(majorIntention = major) }
    }

    fun updateSecondMajor(major: String) {
        updateUserBasicInfo { it.copy(secondMajor = major) }
    }

    fun updateThirdMajor(major: String) {
        updateUserBasicInfo { it.copy(thirdMajor = major) }
    }

    fun updateInterestedFields(fields: String) {
        updateUserBasicInfo { it.copy(interestedFields = fields) }
    }

    fun updateCareerGoal(careerGoal: String) {
        updateUserBasicInfo { it.copy(careerGoal = careerGoal) }
    }

    // ==================== 目标院校更新 ====================

    fun updateDreamUniversity(university: String) {
        updateUserBasicInfo { it.copy(dreamUniversity = university) }
    }

    fun updateDreamUniversity2(university: String) {
        updateUserBasicInfo { it.copy(dreamUniversity2 = university) }
    }

    fun updateDreamUniversity3(university: String) {
        updateUserBasicInfo { it.copy(dreamUniversity3 = university) }
    }

    fun updateTargetCountry(country: String) {
        updateUserBasicInfo { it.copy(targetCountry = country) }
    }

    // ==================== 社交媒体更新 ====================

    fun updateLinkedIn(linkedIn: String) {
        updateUserBasicInfo { it.copy(linkedIn = linkedIn) }
    }

    fun updateGithub(github: String) {
        updateUserBasicInfo { it.copy(github = github) }
    }

    fun updateWebsite(website: String) {
        updateUserBasicInfo { it.copy(website = website) }
    }

    // ==================== 照片管理 ====================

    /**
     * 上传用户照片
     */
    fun uploadPhoto(photoUri: Uri, cropPhoto: Boolean = true, compressPhoto: Boolean = true) {
        val currentUserId = _userBasicInfo.value?.userId ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploadingPhoto = true)

            repository.uploadUserPhoto(
                userId = currentUserId,
                photoUri = photoUri,
                processPhoto = cropPhoto && compressPhoto
            ).onSuccess { photoPath ->
                _uiState.value = _uiState.value.copy(
                    isUploadingPhoto = false,
                    successMessage = "照片上传成功"
                )
                // 重新加载用户信息
                loadUserBasicInfo(currentUserId)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isUploadingPhoto = false,
                    errorMessage = "照片上传失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 删除用户照片
     */
    fun deletePhoto() {
        val currentUserId = _userBasicInfo.value?.userId ?: return

        viewModelScope.launch {
            repository.deleteUserPhoto(currentUserId).onSuccess {
                loadUserBasicInfo(currentUserId)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = "删除照片失败: ${e.message}"
                )
            }
        }
    }

    // ==================== 数据验证 ====================

    /**
     * 验证当前信息
     */
    private fun validateCurrentInfo(userInfo: UserBasicInfoEntity) {
        val validationResult = repository.validateUserBasicInfo(userInfo)
        _validationErrors.value = validationResult.errors
    }

    /**
     * 检查完整度
     */
    private fun checkCompleteness(userInfo: UserBasicInfoEntity) {
        val report = repository.checkCompleteness(userInfo)
        _completenessReport.value = report
    }

    /**
     * 手动触发验证
     */
    fun validateInfo() {
        _userBasicInfo.value?.let { validateCurrentInfo(it) }
    }

    // ==================== 保存操作 ====================

    /**
     * 创建新用户
     */
    fun createNewUser(
        userName: String,
        email: String,
        phone: String,
        city: String,
        postalCode: String,
        school: String,
        grade: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)

            try {
                val newUser = UserBasicInfoEntity(
                    userName = userName,
                    email = email,
                    phone = phone,
                    city = city,
                    postalCode = postalCode,
                    school = school,
                    grade = grade
                )

                repository.saveUserBasicInfo(newUser)
                
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    successMessage = "创建成功"
                )
                _userBasicInfo.value = newUser
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "创建失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 保存当前用户信息
     */
    fun saveCurrentUser() {
        val currentUser = _userBasicInfo.value ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)

            repository.updateUserBasicInfo(
                userId = currentUser.userId,
                updateBlock = { it }
            ).onSuccess {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    successMessage = "保存成功"
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "保存失败: ${e.message}"
                )
            }
        }
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 更新用户基本信息
     */
    private fun updateUserBasicInfo(updateBlock: (UserBasicInfoEntity) -> UserBasicInfoEntity) {
        val currentUser = _userBasicInfo.value ?: return
        val updatedUser = updateBlock(currentUser)
        _userBasicInfo.value = updatedUser

        // 自动验证
        validateCurrentInfo(updatedUser)
        checkCompleteness(updatedUser)
    }

    /**
     * 清除错误消息
     */
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * 清除成功消息
     */
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}

/**
 * UI状态
 */
data class UserBasicInfoUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
