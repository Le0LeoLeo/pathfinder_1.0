package com.youthcareerguide.core.data.session

import android.content.Context
import android.content.SharedPreferences
import com.youthcareerguide.core.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 全局用户会话管理器
 * 管理当前登录用户的信息
 */
object UserSession {
    
    private const val PREFS_NAME = "user_session"
    private const val KEY_CURRENT_USER_ID = "current_user_id"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    
    private var prefs: SharedPreferences? = null
    
    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    
    /**
     * 初始化（在Application中调用）
     */
    fun initialize(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadSession()
    }
    
    /**
     * 加载会话
     */
    private fun loadSession() {
        val userId = prefs?.getString(KEY_CURRENT_USER_ID, null)
        val isLoggedIn = prefs?.getBoolean(KEY_IS_LOGGED_IN, false) ?: false
        
        _currentUserId.value = userId
        _isLoggedIn.value = isLoggedIn
    }
    
    /**
     * 登录
     */
    fun login(user: User) {
        _currentUser.value = user
        _currentUserId.value = user.id
        _isLoggedIn.value = true
        
        prefs?.edit()?.apply {
            putString(KEY_CURRENT_USER_ID, user.id)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }
    
    /**
     * 登出
     */
    fun logout() {
        _currentUser.value = null
        _currentUserId.value = null
        _isLoggedIn.value = false
        
        prefs?.edit()?.apply {
            remove(KEY_CURRENT_USER_ID)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }
    
    /**
     * 更新当前用户信息
     */
    fun updateCurrentUser(user: User) {
        if (user.id == _currentUserId.value) {
            _currentUser.value = user
        }
    }
    
    /**
     * 获取当前用户ID
     */
    fun getCurrentUserId(): String? = _currentUserId.value
    
    /**
     * 检查是否已登录
     */
    fun isUserLoggedIn(): Boolean = _isLoggedIn.value && _currentUserId.value != null
}

