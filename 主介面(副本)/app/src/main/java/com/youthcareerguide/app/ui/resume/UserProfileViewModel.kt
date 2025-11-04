package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import kotlinx.coroutines.launch

/**
 * 用戶資料 ViewModel
 */
class UserProfileViewModel : ViewModel() {

    private val userProfileManager = UserProfileManager()

    private val _saveResult = MutableLiveData<SaveResult>()
    val saveResult: LiveData<SaveResult> = _saveResult

    /**
     * 保存用戶資料
     */
    fun saveUserProfile(userProfile: UserProfile) {
        viewModelScope.launch {
            try {
                _saveResult.value = SaveResult.Loading
                
                // 保存用戶資料
                userProfileManager.saveUserProfile(userProfile)
                
                _saveResult.value = SaveResult.Success
            } catch (e: Exception) {
                _saveResult.value = SaveResult.Error(e.message ?: "保存失敗")
            }
        }
    }

    /**
     * 獲取用戶資料
     */
    fun getUserProfile(): UserProfile? {
        return userProfileManager.getUserProfile()
    }

    /**
     * 檢查是否已有用戶資料
     */
    fun hasUserProfile(): Boolean {
        return userProfileManager.hasUserProfile()
    }

    /**
     * 保存結果
     */
    sealed class SaveResult {
        object Loading : SaveResult()
        object Success : SaveResult()
        data class Error(val message: String) : SaveResult()
    }
}
