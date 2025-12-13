package com.youthcareerguide.app.ui.resume.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.youthcareerguide.app.data.model.UserProfile

/**
 * 用戶資料管理器
 * 使用SharedPreferences保存用戶基本資料
 */
class UserProfileManager(private val context: Context? = null) {

    private val prefs: SharedPreferences? = context?.getSharedPreferences("user_profile", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_USER_PROFILE = "user_profile"
        private const val KEY_HAS_PROFILE = "has_profile"
    }

    /**
     * 保存用戶資料
     */
    fun saveUserProfile(userProfile: UserProfile) {
        prefs?.edit()?.apply {
            putString(KEY_USER_PROFILE, gson.toJson(userProfile))
            putBoolean(KEY_HAS_PROFILE, true)
            apply()
        }
    }

    /**
     * 獲取用戶資料
     */
    fun getUserProfile(): UserProfile? {
        val profileJson = prefs?.getString(KEY_USER_PROFILE, null) ?: return null
        return try {
            gson.fromJson(profileJson, UserProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 檢查是否已有用戶資料
     */
    fun hasUserProfile(): Boolean {
        return prefs?.getBoolean(KEY_HAS_PROFILE, false) ?: false
    }

    /**
     * 獲取當前用戶ID
     */
    fun getCurrentUserId(): String {
        val userProfile = getUserProfile()
        return userProfile?.userId ?: "default_user"
    }

    /**
     * 從註冊表中獲取用戶姓名
     */
    fun getUserNameFromRegistry(): String? {
        val userProfile = getUserProfile()
        android.util.Log.d("UserProfileManager", "獲取到的用戶資料: $userProfile")
        android.util.Log.d("UserProfileManager", "用戶姓名: ${userProfile?.name}")
        return userProfile?.name
    }

    /**
     * 獲取用戶姓名，如果沒有則返回默認值
     */
    fun getUserNameOrDefault(defaultName: String = "用戶"): String {
        return getUserNameFromRegistry() ?: defaultName
    }

    /**
     * 檢查用戶是否已設置姓名
     */
    fun hasUserName(): Boolean {
        val name = getUserNameFromRegistry()
        return !name.isNullOrBlank()
    }

    /**
     * 更新用戶資料
     */
    fun updateUserProfile(userProfile: UserProfile) {
        val updatedProfile = userProfile.copy(updatedAt = java.util.Date())
        saveUserProfile(updatedProfile)
    }

    /**
     * 清除用戶資料
     */
    fun clearUserProfile() {
        prefs?.edit()?.apply {
            remove(KEY_USER_PROFILE)
            putBoolean(KEY_HAS_PROFILE, false)
            apply()
        }
    }
    
    /**
     * 從數據庫用戶創建用戶資料（用於同步）
     */
    fun createUserProfileFromDatabaseUser(user: com.youthcareerguide.core.data.model.User) {
        val userProfile = UserProfile(
            userId = user.id,
            name = user.name,
            email = user.email,
            phone = user.phone,
            city = user.city,
            postalCode = user.postalCode,
            dreamUniversity = user.dreamUniversity,
            dreamMajor = user.dreamMajor,
            interests = user.interests,
            isProfileComplete = true, // 從數據庫同步的資料視為完整
            createdAt = java.util.Date(user.createdAt),
            updatedAt = java.util.Date(user.updatedAt)
        )
        saveUserProfile(userProfile)
        android.util.Log.d("UserProfileManager", "從數據庫同步了完整用戶資料: $userProfile")
    }
}
