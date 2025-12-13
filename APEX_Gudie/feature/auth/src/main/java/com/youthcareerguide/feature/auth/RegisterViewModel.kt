package com.youthcareerguide.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * 註冊 ViewModel
 * 管理註冊表單狀態和業務邏輯
 */
// @HiltViewModel
class RegisterViewModel(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()
    
    /**
     * 更新姓名
     */
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            nameError = validateName(name)
        )
        updateFormValidity()
    }
    
    /**
     * 更新年齡
     */
    fun updateAge(age: String) {
        _uiState.value = _uiState.value.copy(
            age = age,
            ageError = validateAge(age)
        )
        updateFormValidity()
    }
    
    /**
     * 更新年級選項
     */
    fun updateGradeOption(gradeOption: GradeOption?) {
        val gradeText = gradeOption?.let { "${it.level.displayName}${it.grade}年級" } ?: ""
        _uiState.value = _uiState.value.copy(
            selectedGradeOption = gradeOption,
            grade = gradeText,
            gradeError = validateGradeOption(gradeOption)
        )
        updateFormValidity()
    }
    
    /**
     * 更新興趣
     */
    fun updateInterests(interests: String) {
        _uiState.value = _uiState.value.copy(
            interests = interests
        )
    }
    
    /**
     * 更新理想大學
     */
    fun updateDreamUniversity(dreamUniversity: String) {
        _uiState.value = _uiState.value.copy(
            dreamUniversity = dreamUniversity
        )
    }
    
    /**
     * 執行註冊
     */
    fun register() {
        if (!_uiState.value.isFormValid) return
        
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = "")
        
        viewModelScope.launch {
            try {
                // 創建新用戶
                val gradeOption = _uiState.value.selectedGradeOption
                val newUser = User(
                    id = UUID.randomUUID().toString(),
                    name = _uiState.value.name,
                    age = _uiState.value.age.toIntOrNull() ?: 0,
                    grade = gradeOption?.grade ?: 0,
                    interests = _uiState.value.interests,
                    dreamUniversity = _uiState.value.dreamUniversity,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                
                val result = userRepository.createUser(newUser)
                if (result is Result.Success) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegisterSuccess = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "註冊失敗，請稍後再試"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "註冊時發生錯誤：${e.message}"
                )
            }
        }
    }
    
    /**
     * 驗證姓名
     */
    private fun validateName(name: String): String {
        return when {
            name.isBlank() -> "請輸入姓名"
            name.length < 2 -> "姓名至少需要2個字符"
            name.length > 50 -> "姓名不能超過50個字符"
            else -> ""
        }
    }
    
    /**
     * 驗證年齡
     */
    private fun validateAge(age: String): String {
        return when {
            age.isBlank() -> "請輸入年齡"
            age.toIntOrNull() == null -> "請輸入有效的年齡"
            age.toIntOrNull()?.let { it < 12 || it > 25 } == true -> "年齡必須在12-25歲之間"
            else -> ""
        }
    }
    
    /**
     * 驗證年級選項
     */
    private fun validateGradeOption(gradeOption: GradeOption?): String {
        return when {
            gradeOption == null -> "請選擇年級"
            else -> ""
        }
    }
    
    /**
     * 更新表單有效性
     */
    private fun updateFormValidity() {
        val state = _uiState.value
        val isFormValid = state.name.isNotBlank() && 
                         state.age.isNotBlank() && 
                         state.selectedGradeOption != null &&
                         state.nameError.isEmpty() &&
                         state.ageError.isEmpty() &&
                         state.gradeError.isEmpty()
        
        _uiState.value = state.copy(isFormValid = isFormValid)
    }
}

/**
 * 註冊 UI 狀態
 */
data class RegisterUiState(
    val name: String = "",
    val age: String = "",
    val grade: String = "",
    val selectedGradeOption: GradeOption? = null,
    val interests: String = "",
    val dreamUniversity: String = "",
    val nameError: String = "",
    val ageError: String = "",
    val gradeError: String = "",
    val isLoading: Boolean = false,
    val isFormValid: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val errorMessage: String = ""
)
