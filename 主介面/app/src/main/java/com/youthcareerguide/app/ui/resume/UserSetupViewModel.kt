package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.youthcareerguide.app.data.dao.ResumeDao
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.di.DocumentResumeDaoQualifier
import com.youthcareerguide.core.data.session.UserSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

@HiltViewModel
class UserSetupViewModel @Inject constructor(
    @DocumentResumeDaoQualifier private val resumeDao: ResumeDao
) : ViewModel() {
    
    // 从UserSession获取当前用户ID
    private val currentUserId: String
        get() = UserSession.getCurrentUserId() ?: "default_user"
    
    suspend fun getUserProfile(): UserProfile? {
        return resumeDao.getUserProfile(currentUserId).firstOrNull()
    }
    
    suspend fun saveUserProfile(
        name: String,
        email: String,
        phone: String,
        city: String,
        postalCode: String
    ) {
        val userProfile = UserProfile(
            userId = currentUserId,
            name = name,
            email = email,
            phone = phone,
            city = city,
            postalCode = postalCode,
            isProfileComplete = true
        )
        resumeDao.insertUserProfile(userProfile)
    }
}
