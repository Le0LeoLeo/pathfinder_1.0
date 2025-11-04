package com.youthcareerguide.app.interview

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import com.youthcareerguide.app.ui.components.GlassCard
import com.youthcareerguide.core.ui.theme.GradientStart
import com.youthcareerguide.core.ui.theme.GradientEnd
import com.youthcareerguide.app.ui.components.GlassFeatureCard
import com.youthcareerguide.app.ui.components.GlassTitleCard
import com.youthcareerguide.core.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 面试功能主界面
 * 使用Jetpack Compose构建，集成面试功能
 */
@Composable
fun InterviewScreen() {
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    // 載入用戶資料
    LaunchedEffect(Unit) {
        try {
            // 首先嘗試從UserProfileManager獲取資料
            val userProfileManager = UserProfileManager(context)
            val userProfile = userProfileManager.getUserProfile()
            
            if (userProfile != null) {
                // 從UserProfile創建User對象
                currentUser = User(
                    id = userProfile.userId,
                    name = userProfile.name,
                    age = 20, // 默認年齡
                    grade = 12, // 默認年級
                    interests = userProfile.interests.ifBlank { userProfile.city },
                    dreamUniversity = userProfile.dreamUniversity.ifBlank { userProfile.dreamMajor }
                )
                isLoading = false
            } else {
                // 如果UserProfileManager沒有資料，嘗試從數據庫獲取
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
            }
        } catch (e: Exception) {
            isLoading = false
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GradientStart,
                        GradientEnd
                    )
                )
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 標題區域 - 獨立顯示，不使用卡片
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 主標題
            Text(
                text = context.getString(R.string.interview_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 副標題
            Text(
                text = context.getString(R.string.interview_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        
        // 功能卡片列表
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(getInterviewFeatures(context)) { feature ->
                GlassFeatureCard(
                    title = feature.title,
                    description = feature.description,
                    icon = feature.icon,
                    onClick = {
                        when (feature.id) {
                            "start_interview" -> {
                                // 檢查用戶是否完成必要資料填寫
                                val isProfileComplete = currentUser?.let { user ->
                                    user.interests.isNotBlank() && user.dreamUniversity.isNotBlank()
                                } ?: false
                                
                                if (!isProfileComplete) {
                                    // 顯示提示訊息
                                    android.widget.Toast.makeText(
                                        context, 
                                        context.getString(R.string.interview_profile_required), 
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                    return@GlassFeatureCard
                                }
                                
                                // 启动用户调查Activity
                                val intent = Intent(context, InterviewActivity::class.java)
                                context.startActivity(intent)
                            }
                            "interview_history" -> {
                                // 启动面试记录Activity
                                val intent = Intent(context, InterviewHistoryActivity::class.java)
                                context.startActivity(intent)
                            }
                            "settings" -> {
                                // 啟動面試設定Activity
                                val intent = Intent(context, InterviewSettingsActivity::class.java)
                                context.startActivity(intent)
                            }
                            "test_score" -> {
                                // 启动测试评分界面
                                val intent = Intent(context, TestScoreActivity::class.java)
                                context.startActivity(intent)
                            }
                        }
                    }
                )
            }
        }
    }
}


/**
 * 面试功能数据类
 */
private data class InterviewFeature(
    val id: String,
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

/**
 * 获取面试功能列表
 */
private fun getInterviewFeatures(context: Context): List<InterviewFeature> {
    return listOf(
        InterviewFeature(
            id = "start_interview",
            title = context.getString(R.string.interview_start),
            description = context.getString(R.string.interview_start_desc),
            icon = Icons.Default.PlayArrow
        ),
        InterviewFeature(
            id = "interview_history",
            title = context.getString(R.string.interview_history),
            description = context.getString(R.string.interview_history_desc),
            icon = Icons.Default.History
        ),
        InterviewFeature(
            id = "settings",
            title = context.getString(R.string.interview_settings),
            description = context.getString(R.string.interview_settings_desc),
            icon = Icons.Default.Settings
        ),
        InterviewFeature(
            id = "test_score",
            title = context.getString(R.string.interview_test_score),
            description = context.getString(R.string.interview_test_score_desc),
            icon = Icons.Default.Assessment
        ),
    )
}