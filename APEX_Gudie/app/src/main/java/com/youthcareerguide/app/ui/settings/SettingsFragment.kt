package com.youthcareerguide.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.MBTIActivity
import com.youthcareerguide.app.RegisterActivity
import com.youthcareerguide.app.ui.settings.SettingsScreen
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 設定Fragment
 * 使用Compose的SettingsScreen提供完整的設定功能
 */
class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                var currentUser by remember { mutableStateOf<User?>(null) }
                var isLoading by remember { mutableStateOf(true) }
                
                // 載入用戶資料
                LaunchedEffect(Unit) {
                    try {
                        // 從數據庫獲取用戶資料
                        val database = AppDatabase.getDatabase(context)
                        val userRepository = UserRepositoryImpl(database.userDao())
                        val result = withContext(Dispatchers.IO) {
                            userRepository.getAllUsers()
                        }
                        
                        result.collect { userResult ->
                            when (userResult) {
                                is com.youthcareerguide.core.common.Result.Success -> {
                                    val users = userResult.data
                                    if (users.isNotEmpty()) {
                                        currentUser = users.first()
                                    }
                                    isLoading = false
                                }
                                is com.youthcareerguide.core.common.Result.Error -> {
                                    isLoading = false
                                }
                                is com.youthcareerguide.core.common.Result.Loading -> {
                                    // 處理載入狀態
                                }
                            }
                        }
                    } catch (e: Exception) {
                        isLoading = false
                    }
                }
                
                SettingsScreen(
                    currentUser = currentUser,
                    onEditProfile = {
                        // 啟動RegisterActivity編輯模式
                        val intent = Intent(context, RegisterActivity::class.java)
                        startActivity(intent)
                    },
                    onStartMBTI = {
                        // 啟動MBTI測試Activity
                        val intent = Intent(context, MBTIActivity::class.java)
                        startActivity(intent)
                    }
                )
            }
        }
    }
}
