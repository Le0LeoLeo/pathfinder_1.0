package com.youthcareerguide.core.data.session

import android.content.Context
import android.content.SharedPreferences
import com.youthcareerguide.core.data.model.UserMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用戶模式管理器
 * 使用 SharedPreferences 管理用戶的使用模式（衝刺/探索）
 * 
 * 使用 Hilt 進行依賴注入，通過 @Singleton 確保全局唯一實例
 * 同時支持向后兼容的全局訪問（通過 Companion object）
 * 
 * @param context Application Context（由 Hilt 注入）
 */
@Singleton
class UserModeManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        private const val PREFS_NAME = "user_mode_preferences"
        private const val KEY_USER_MODE = "user_mode"
        private const val KEY_HAS_SELECTED_MODE = "has_selected_mode"
        private const val TAG = "UserModeManager"
        
        // 全局實例（用於向后兼容）
        @Volatile
        private var INSTANCE: UserModeManager? = null
        
        /**
         * 獲取全局實例（向后兼容，不推薦使用）
         * 新代碼應通過 Hilt 注入使用
         */
        fun getInstance(context: Context): UserModeManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UserModeManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, 
        Context.MODE_PRIVATE
    )
    
    private val _currentMode = MutableStateFlow<UserMode>(UserMode.EXPLORE)
    
    init {
        INSTANCE = this
        loadMode()
    }
    
    /**
     * 從 SharedPreferences 載入用戶模式
     */
    private fun loadMode() {
        val modeValue = prefs.getString(KEY_USER_MODE, null)
        _currentMode.value = UserMode.fromValue(modeValue)
        android.util.Log.d(TAG, "📂 已載入用戶模式: ${_currentMode.value.displayName}")
    }
    
    /**
     * 用戶模式 Flow（供外部觀察）
     * 使用 StateFlow 提供最新的模式和狀態更新
     */
    val userModeFlow: Flow<UserMode> = _currentMode.asStateFlow()
    
    /**
     * 設置用戶模式
     * @param mode 要設置的用戶模式（SPRINT 或 EXPLORE）
     */
    suspend fun setMode(mode: UserMode) {
        _currentMode.value = mode
        
        prefs.edit().apply {
            putString(KEY_USER_MODE, mode.value)
            putBoolean(KEY_HAS_SELECTED_MODE, true)
            apply()
        }
        
        android.util.Log.d(TAG, "✅ 用戶模式已設置: ${mode.displayName}")
    }
    
    /**
     * 設置用戶模式（同步版本，向后兼容）
     * @param mode 要設置的用戶模式（SPRINT 或 EXPLORE）
     */
    fun setModeSync(mode: UserMode) {
        _currentMode.value = mode
        
        prefs.edit().apply {
            putString(KEY_USER_MODE, mode.value)
            putBoolean(KEY_HAS_SELECTED_MODE, true)
            apply()
        }
        
        android.util.Log.d(TAG, "✅ 用戶模式已設置: ${mode.displayName}")
    }
    
    /**
     * 觀察用戶模式變化（Flow）
     * @return StateFlow<UserMode> 用戶模式的狀態流
     */
    fun observeMode(): StateFlow<UserMode> {
        return _currentMode.asStateFlow()
    }
    
    /**
     * 獲取當前用戶模式
     * @return 當前用戶模式
     */
    fun getUserMode(): UserMode {
        return _currentMode.value
    }
    
    /**
     * 檢查是否已選擇模式
     */
    fun hasSelectedMode(): Boolean {
        return prefs.getBoolean(KEY_HAS_SELECTED_MODE, false)
    }
    
    /**
     * 重置模式選擇（用於測試或重新選擇）
     */
    suspend fun resetMode() {
        _currentMode.value = UserMode.EXPLORE
        prefs.edit().apply {
            remove(KEY_USER_MODE)
            putBoolean(KEY_HAS_SELECTED_MODE, false)
            apply()
        }
        android.util.Log.d(TAG, "🔄 用戶模式已重置")
    }
    
    /**
     * 初始化（向后兼容方法）
     * 新代碼應通過 Hilt 注入，無需手動初始化
     */
    @Deprecated("使用 Hilt 注入，無需手動初始化", ReplaceWith("通過 @Inject 注入 UserModeManager"))
    fun initialize(context: Context) {
        // 已經在 init 中初始化，此方法僅用於向后兼容
        android.util.Log.d(TAG, "⚠️ 使用了已棄用的 initialize() 方法，請改用 Hilt 注入")
    }
}

/**
 * 向后兼容的全局访问器（object）
 * 提供与现有代码兼容的全局访问方式
 * 
 * 注意：此 object 会尝试使用全局实例，如果未初始化则创建新实例
 * 新代码应使用 Hilt 注入 UserModeManager 类
 */
object UserModeManagerObject {
    @Volatile
    private var instance: UserModeManager? = null
    
    fun setInstance(manager: UserModeManager) {
        instance = manager
        android.util.Log.d("UserModeManagerObject", "✅ 已设置 UserModeManager 实例")
    }
    
    private fun getInstance(context: Context?): UserModeManager {
        return instance ?: synchronized(this) {
            instance ?: run {
                val ctx = context 
                    ?: throw IllegalStateException("Application context 不可用。请先调用 UserModeManagerObject.initialize(context) 或在方法调用时传入 context")
                UserModeManager.getInstance(ctx).also {
                    instance = it
                }
            }
        }
    }
    
    fun initialize(context: Context) {
        getInstance(context)
    }
    
    fun setMode(mode: UserMode, context: Context) {
        getInstance(context).setModeSync(mode)
    }
    
    fun getUserMode(context: Context): UserMode {
        return getInstance(context).getUserMode()
    }
    
    fun observeMode(context: Context): StateFlow<UserMode> {
        return getInstance(context).observeMode()
    }
    
    fun hasSelectedMode(context: Context): Boolean {
        return getInstance(context).hasSelectedMode()
    }
}
