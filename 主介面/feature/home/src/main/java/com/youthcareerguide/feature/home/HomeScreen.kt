package com.youthcareerguide.feature.home

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.alpha
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.youthcareerguide.core.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 首頁畫面
 * 包含歡迎訊息、快速功能入口、最新動態等
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToInterview: () -> Unit,
    onNavigateToResume: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToUniversity: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToMBTI: () -> Unit = {},  // 🆕 新增：MBTI 測評入口
    onUniversityClick: (String) -> Unit = {},  // 🆕 新增：點擊大學卡片的回調（傳遞大學ID）
    onAddData: () -> Unit = {},
    onViewAllNews: () -> Unit = {},  // 🔥 新增：查看全部新聞的回調
    currentUser: com.youthcareerguide.core.data.model.User? = null,
    interviewCount: Int = 0,
    averageScore: Int = 0,
    usageDays: Int = 1,
    dailyTip: String = "加油！開始你的職涯規劃之旅吧！",
    recentActivities: List<ActivityData> = emptyList(),
    viewModel: HomeViewModel = run {
        val ctx = LocalContext.current
        HomeViewModel(
            // TODO: 临时创建 UserRepository 实例，等 Hilt 重新启用后需要注入
            object : com.youthcareerguide.core.data.repository.UserRepository {
                override suspend fun getUserById(userId: String) = com.youthcareerguide.core.common.Result.Success(
                    com.youthcareerguide.core.data.model.User(
                        id = "temp_user",
                        name = "临时用户",
                        age = 18,
                        grade = 12
                    )
                )
                override fun getUserByIdFlow(userId: String) = kotlinx.coroutines.flow.flowOf(
                    com.youthcareerguide.core.common.Result.Success(
                        com.youthcareerguide.core.data.model.User(
                            id = "temp_user",
                            name = "临时用户",
                            age = 18,
                            grade = 12
                        )
                    )
                )
                // 注意：UserRepository中已移除getUserByEmail方法
                // override suspend fun getUserByEmail(email: String) = com.youthcareerguide.core.common.Result.Success(
                //     com.youthcareerguide.core.data.model.User(
                //         id = "temp_user",
                //         name = "临时用户",
                //         age = 18,
                //         grade = 12
                //     )
                // )
                override suspend fun createUser(user: com.youthcareerguide.core.data.model.User) = com.youthcareerguide.core.common.Result.Success(user)
                override suspend fun updateUser(user: com.youthcareerguide.core.data.model.User) = com.youthcareerguide.core.common.Result.Success(user)
                override suspend fun deleteUser(userId: String) = com.youthcareerguide.core.common.Result.Success(Unit)
                override fun getAllUsers() = kotlinx.coroutines.flow.flowOf(
                    com.youthcareerguide.core.common.Result.Success(emptyList<com.youthcareerguide.core.data.model.User>())
                )
            },
            context = ctx
        )
    }
) {
    val uiState by viewModel.uiState.collectAsState()
    val user by viewModel.user.collectAsState()
    
    // 🆕 收集新聞數據
    val universityNews by viewModel.universityNews.collectAsState()
    val newsLoading by viewModel.newsLoading.collectAsState()
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var showNewsDialog by remember { mutableStateOf(false) }
    var selectedNewsUrl by remember { mutableStateOf("") }
    var selectedNewsTitle by remember { mutableStateOf("") }
    var selectedNewsSummary by remember { mutableStateOf("") }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF61A2E7),
                        Color(0xFFFFFFFF)
                    )
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 日期和问候
        item {
            DateGreetingSection(currentUser?.name ?: user?.name ?: "李大")
        }
        
        // 🔥 最新大學資訊 - 移到最上方
        item {
            UniversityNewsSection(
                newsData = universityNews,
                isLoading = newsLoading,
                onNewsClick = { url, title, summary ->
                    selectedNewsUrl = url
                    selectedNewsTitle = title
                    selectedNewsSummary = summary
                    showNewsDialog = true
                },
                onRefresh = { viewModel.refreshNews() },
                onViewAllNews = onViewAllNews  // 🔥 傳遞查看全部新聞的回調
            )
        }
        
        // 🆕 進度追蹤卡片
        item {
            ProgressTrackerSection(
                resumeProgress = 65,
                interviewPractice = 40,
                universityResearch = 80,
                careerPlanning = 30
            )
        }
        
        // 每日职涯小贴士
        item {
            DailyTipSection(
                tip = dailyTip,
                isLoading = false
            )
        }
        
        // 🆕 每日目標
        item {
            DailyGoalsSection()
        }
        
        // 快速功能入口
        item {
            QuickActionsSection(
                onInterviewClick = onNavigateToInterview,
                onResumeClick = onNavigateToResume,
                onAIClick = onNavigateToAI,
                onUniversityClick = onNavigateToUniversity,
                onMBTIClick = onNavigateToMBTI  // 🆕 傳遞 MBTI 回調
            )
        }
        
        // 🆕 成就徽章
        item {
            AchievementSection()
        }
        
        // 🆕 推薦內容
        item {
            RecommendationSection(
                onNavigateToInterview = onNavigateToInterview,
                onNavigateToResume = onNavigateToResume,
                onNavigateToUniversity = onNavigateToUniversity
            )
        }
        
        // 🆕 推薦大學（基於 MBTI 和用戶數據）
        item {
            RecommendedUniversitiesSection(
                viewModel = viewModel,
                onUniversityClick = onUniversityClick
            )
        }
        
        // 最新動態
        item {
            RecentActivitySection(activities = recentActivities)
        }
        
        // 学习统计
        item {
            StatisticsSection(
                interviewCount = interviewCount,
                averageScore = averageScore,
                usageDays = usageDays
            )
        }
        
        // 🆕 職涯規劃時間軸
        item {
            CareerTimelineSection()
        }
    }
    
    // 資訊操作對話框
    if (showNewsDialog) {
        NewsActionDialog(
            context = context,
            newsTitle = selectedNewsTitle,
            newsUrl = selectedNewsUrl,
            newsSummary = selectedNewsSummary,
            onDismiss = { showNewsDialog = false },
            onOpenWebsite = { url ->
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                context.startActivity(intent)
                showNewsDialog = false
            },
            onDeepAnalysis = { url, title, summary ->
                showNewsDialog = false
                // 啟動 AI 分析 Activity（传入 API 返回的 summary）
                try {
                    val clazz = Class.forName("com.youthcareerguide.app.ui.university.NewsAnalysisActivity")
                    val intent = android.content.Intent(context, clazz).apply {
                        putExtra("extra_news_url", url)
                        putExtra("extra_news_title", title)
                        putExtra("extra_news_summary", summary)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        )
    }
    
    // 錯誤處理
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // 這裡可以顯示 Snackbar 或其他錯誤提示
        }
    }
}

/**
 * 日期和问候区域
 */
@Composable
private fun DateGreetingSection(userName: String) {
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    
    // 获取当前日期
    val dateFormatter = remember { SimpleDateFormat("M月d日 EEEE", Locale.CHINESE) }
    val currentDate = remember { dateFormatter.format(Date()) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = currentDate,
            style = MaterialTheme.typography.bodyMedium,
            color = lightOnSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "歡迎回來，$userName！",
            style = MaterialTheme.typography.headlineMedium,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "準備好探索你的職涯道路了嗎？",
            style = MaterialTheme.typography.bodyLarge,
            color = lightOnSurfaceVariant
        )
    }
}

/**
 * 每日职涯小贴士区域
 */
@Composable
private fun DailyTipSection(
    tip: String,
    isLoading: Boolean
) {
    val lightPrimary = androidx.compose.ui.graphics.Color(0xFF1976D2)
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassLight70,
                        GlassLight50,
                        GlassLight30
                    ),
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassLight40,
                    GlassLight20,
                    GlassLight40
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = lightPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "每日職涯小貼士",
                    style = MaterialTheme.typography.titleMedium,
                    color = lightOnSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = lightPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 快速功能入口
 */
@Composable
private fun QuickActionsSection(
    onInterviewClick: () -> Unit,
    onResumeClick: () -> Unit,
    onAIClick: () -> Unit,
    onUniversityClick: () -> Unit,
    onMBTIClick: () -> Unit = {}  // 🆕 MBTI 測評回調
) {
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "快速功能",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        // 使用LazyRow确保所有按钮都能正确显示
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(getQuickActionItems(
                onInterviewClick = onInterviewClick,
                onResumeClick = onResumeClick,
                onAIClick = onAIClick,
                onUniversityClick = onUniversityClick,
                onMBTIClick = onMBTIClick  // 🆕 傳遞 MBTI 回調
            )) { item ->
                QuickActionCard(
                    title = item.title,
                    icon = item.icon,
                    color = item.color,
                    onClick = item.onClick
                )
            }
        }
    }
}

/**
 * 快速功能項目
 */
private data class QuickActionItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

private fun getQuickActionItems(
    onInterviewClick: () -> Unit,
    onResumeClick: () -> Unit,
    onAIClick: () -> Unit,
    onUniversityClick: () -> Unit,
    onMBTIClick: () -> Unit = {}  // 🆕 MBTI 測評回調
): List<QuickActionItem> {
    return listOf(
        QuickActionItem(
            title = "面試測試",
            icon = Icons.Default.Quiz,
            color = Interview,
            onClick = onInterviewClick
        ),
        QuickActionItem(
            title = "履歷編寫",
            icon = Icons.Default.Description,
            color = Resume,
            onClick = onResumeClick
        ),
        QuickActionItem(
            title = "MBTI 測評",  // 🆕 MBTI 性格測評
            icon = Icons.Default.Psychology,
            color = Color(0xFFEC4899),  // 粉紅色，與 MBTI 測評介面一致
            onClick = onMBTIClick
        ),
        QuickActionItem(
            title = "AI 助手",
            icon = Icons.Default.SmartToy,
            color = AI,
            onClick = onAIClick
        ),
        QuickActionItem(
            title = "大學資料",
            icon = Icons.Default.School,
            color = University,
            onClick = onUniversityClick
        )
    )
}

/**
 * 快速功能卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    val lightSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(200.dp)
            .height(140.dp)
            .padding(horizontal = 8.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight80, // 中心更不透明
                        GlassLight40, // 邊緣更透明
                        GlassLight20  // 最外層最透明
                    ),
                    radius = 200f
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassLight30,
                    GlassLight10,
                    GlassLight30
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = lightOnSurface,
                textAlign = TextAlign.Center,
                fontSize = 18.sp
            )
        }
    }
}

/**
 * 最新動態區域
 */
@Composable
private fun RecentActivitySection(activities: List<ActivityData>) {
    val lightSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "最新動態",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlassLight60,
                            GlassLight40,
                            GlassLight20
                        ),
                        radius = 800f
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassLight30,
                        GlassLight10,
                        GlassLight30
                    )
                )
            )
        ) {
            if (activities.isEmpty()) {
                // 显示空状态
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暫無動態記錄",
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color(0xFF666666)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    activities.forEachIndexed { index, activity ->
                        ActivityItem(
                            icon = activity.icon,
                            title = activity.title,
                            description = activity.description,
                            time = activity.timeAgo
                        )
                        if (index < activities.size - 1) {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 動態項目
 */
@Composable
private fun ActivityItem(
    icon: ImageVector,
    title: String,
    description: String,
    time: String
) {
    val lightPrimary = androidx.compose.ui.graphics.Color(0xFF1976D2)
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = lightPrimary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = lightOnSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = lightOnSurfaceVariant
            )
        }
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = lightOnSurfaceVariant
        )
    }
}

/**
 * 学习统计区域
 */
@Composable
private fun StatisticsSection(
    interviewCount: Int,
    averageScore: Int,
    usageDays: Int
) {
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "學習統計",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatisticCard(
                title = "面試次數",
                value = "$interviewCount",
                icon = Icons.Default.Quiz,
                color = Interview,
                modifier = Modifier.weight(1f)
            )
            StatisticCard(
                title = "平均分數",
                value = "$averageScore",
                icon = Icons.Default.TrendingUp,
                color = Resume,
                modifier = Modifier.weight(1f)
            )
            StatisticCard(
                title = "使用天數",
                value = "$usageDays",
                icon = Icons.Default.CalendarToday,
                color = AI,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * 统计卡片
 */
@Composable
private fun StatisticCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    
    Card(
        modifier = modifier
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight70,
                        GlassLight50,
                        GlassLight30
                    ),
                    radius = 300f
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassLight40,
                    GlassLight20,
                    GlassLight40
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = lightOnSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = lightOnSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 活动数据类
 */
data class ActivityData(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val timeAgo: String,
    val timestamp: Long
)

/**
 * 加载最新活动
 * 注意：此函数应该在 app 模块中调用，这里仅作为示例返回空列表
 */
private suspend fun loadRecentActivities(context: Context): List<ActivityData> {
    // 实际数据加载应该在 app 模块中完成，并通过参数传递
    return emptyList()
}

/**
 * 计算时间差
 */
private fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60 * 1000 -> "剛剛"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} 分鐘前"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} 小時前"
        diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)} 天前"
        else -> {
            val sdf = SimpleDateFormat("MM-dd", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}

// ============ 🆕 新增功能區域 ============

/**
 * 🆕 進度追蹤區域
 */
@Composable
private fun ProgressTrackerSection(
    resumeProgress: Int,
    interviewPractice: Int,
    universityResearch: Int,
    careerPlanning: Int
) {
    val lightOnSurface = Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "📊 學習進度",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GlassLight80,
                            GlassLight60,
                            GlassLight40
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(GlassLight40, GlassLight20, GlassLight40)
                )
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                ProgressItem("履歷完成度", resumeProgress, Resume)
                Spacer(modifier = Modifier.height(16.dp))
                ProgressItem("面試練習", interviewPractice, Interview)
                Spacer(modifier = Modifier.height(16.dp))
                ProgressItem("大學研究", universityResearch, University)
                Spacer(modifier = Modifier.height(16.dp))
                ProgressItem("職涯規劃", careerPlanning, AI)
            }
        }
    }
}

@Composable
private fun ProgressItem(label: String, progress: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$progress%",
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = progress / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color(0xFFE0E0E0)
        )
    }
}

/**
 * 🆕 每日目標區域
 */
@Composable
private fun DailyGoalsSection() {
    val lightOnSurface = Color(0xFF1C1B1F)
    var goal1Checked by remember { mutableStateOf(false) }
    var goal2Checked by remember { mutableStateOf(false) }
    var goal3Checked by remember { mutableStateOf(true) }
    
    Column {
        Text(
            text = "🎯 今日目標",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GlassLight70,
                            GlassLight50,
                            GlassLight30
                        ),
                        radius = 600f
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(GlassLight40, GlassLight20, GlassLight40)
                )
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                GoalItem("完成一次模擬面試", goal1Checked) { goal1Checked = it }
                GoalItem("更新履歷內容", goal2Checked) { goal2Checked = it }
                GoalItem("研究 3 所目標大學", goal3Checked) { goal3Checked = it }
            }
        }
    }
}

@Composable
private fun GoalItem(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF4CAF50),
                uncheckedColor = Color(0xFF9E9E9E)
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (checked) Color(0xFF9E9E9E) else Color(0xFF1C1B1F),
            textDecoration = if (checked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
        )
    }
}

/**
 * 🆕 成就徽章區域
 */
@Composable
private fun AchievementSection() {
    val lightOnSurface = Color(0xFF1C1B1F)
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🏆 成就徽章",
                style = MaterialTheme.typography.titleLarge,
                color = lightOnSurface,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { }) {
                Text("查看全部", color = Color(0xFF1976D2))
            }
        }
        
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(getAchievements()) { achievement ->
                AchievementBadge(
                    emoji = achievement.emoji,
                    title = achievement.title,
                    isUnlocked = achievement.isUnlocked
                )
            }
        }
    }
}

@Composable
private fun AchievementBadge(emoji: String, title: String, isUnlocked: Boolean) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(120.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = if (isUnlocked) {
                        listOf(
                            Color(0xFFFFF9C4),
                            Color(0xFFFFEB3B).copy(alpha = 0.3f),
                            GlassLight40
                        )
                    } else {
                        listOf(GlassLight50, GlassLight30, GlassLight20)
                    },
                    radius = 200f
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isUnlocked) 2.dp else 1.dp,
            color = if (isUnlocked) Color(0xFFFFD700) else Color(0xFFE0E0E0)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = emoji,
                fontSize = 36.sp,
                modifier = Modifier.alpha(if (isUnlocked) 1f else 0.3f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (isUnlocked) Color(0xFF1C1B1F) else Color(0xFF9E9E9E),
                textAlign = TextAlign.Center,
                fontWeight = if (isUnlocked) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

private data class Achievement(val emoji: String, val title: String, val isUnlocked: Boolean)

private fun getAchievements(): List<Achievement> {
    return listOf(
        Achievement("🎓", "初次登入", true),
        Achievement("📝", "履歷達人", true),
        Achievement("🗣️", "面試高手", false),
        Achievement("🏫", "大學探索者", true),
        Achievement("⭐", "連續7天", false),
        Achievement("🚀", "職涯規劃師", false)
    )
}

/**
 * 🆕 推薦內容區域
 */
@Composable
private fun RecommendationSection(
    onNavigateToInterview: () -> Unit,
    onNavigateToResume: () -> Unit,
    onNavigateToUniversity: () -> Unit
) {
    val lightOnSurface = Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "💡 為你推薦",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RecommendationCard(
                title = "完善你的履歷",
                description = "添加更多工作經驗和技能，提升履歷競爭力",
                icon = Icons.Default.Description,
                color = Resume,
                actionText = "立即完善",
                onClick = onNavigateToResume
            )
            
            RecommendationCard(
                title = "練習常見面試問題",
                description = "準備好回答「你的優點和缺點是什麼？」",
                icon = Icons.Default.Quiz,
                color = Interview,
                actionText = "開始練習",
                onClick = onNavigateToInterview
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecommendationCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    actionText: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.1f),
                        GlassLight40
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = color.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1C1B1F),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF666666)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = color
            )
        }
    }
}

/**
 * 🆕 推薦大學區域（基於 MBTI 和用戶數據）
 */
@Composable
private fun RecommendedUniversitiesSection(
    viewModel: HomeViewModel,
    onUniversityClick: (String) -> Unit
) {
    val context = LocalContext.current
    val lightOnSurface = Color(0xFF1C1B1F)
    
    // 收集推薦大學數據
    val recommendations by viewModel.recommendedUniversities.collectAsState()
    val isLoading by viewModel.recommendationsLoading.collectAsState()
    
    // 🔥 添加生命周期監聽 - 每次返回首頁時重新檢查 MBTI 數據
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // 用戶返回首頁時重新檢查 MBTI 數據
                android.util.Log.d("RecommendedUniversities", "🔄 首頁恢復，重新檢查 MBTI 數據")
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    try {
                        val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
                        val mbtiType = prefs.getString("mbti_type", null)
                        
                        android.util.Log.d("RecommendedUniversities", "   mbti_type: $mbtiType")
                        
                        val mbtiScores = if (mbtiType != null) {
                            com.youthcareerguide.feature.home.service.UniversityRecommendationService.MBTIScores(
                                eScore = prefs.getInt("e_score", 0),
                                iScore = prefs.getInt("i_score", 0),
                                sScore = prefs.getInt("s_score", 0),
                                nScore = prefs.getInt("n_score", 0),
                                tScore = prefs.getInt("t_score", 0),
                                fScore = prefs.getInt("f_score", 0),
                                jScore = prefs.getInt("j_score", 0),
                                pScore = prefs.getInt("p_score", 0)
                            )
                        } else null
                        
                        if (mbtiType != null) {
                            android.util.Log.d("RecommendedUniversities", "✅ 發現 MBTI 數據，重新載入推薦")
                        } else {
                            android.util.Log.w("RecommendedUniversities", "⚠️ 未找到 MBTI 數據")
                        }
                        
                        val userData = com.youthcareerguide.feature.home.service.UniversityRecommendationService.UserData(
                            mbtiType = mbtiType,
                            mbtiScores = mbtiScores,
                            interests = "科技、AI、程式設計",
                            idealUniversity = null,
                            gradeLevel = "高三",
                            certificateCount = 2,
                            awardCount = 3,
                            volunteerHours = 20,
                            topCertificates = listOf("Python 證書", "英語證書"),
                            topAwards = listOf("數學競賽", "科技創新獎")
                        )
                        
                        viewModel.loadRecommendedUniversities(userData)
                    } catch (e: Exception) {
                        android.util.Log.e("RecommendedUniversities", "❌ 生命周期恢復時載入數據失敗", e)
                    }
                }
            }
        }
        
        lifecycleOwner.lifecycle.addObserver(observer)
        
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    // 初次載入用戶數據並請求推薦
    LaunchedEffect(Unit) {
        try {
            // 1. 從 SharedPreferences 讀取 MBTI 數據
            android.util.Log.d("RecommendedUniversities", "🔍 檢查 MBTI 數據（初次載入）")
            
            val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
            val mbtiType = prefs.getString("mbti_type", null)
            
            android.util.Log.d("RecommendedUniversities", "   mbti_type: $mbtiType")
            
            val mbtiScores = if (mbtiType != null) {
                com.youthcareerguide.feature.home.service.UniversityRecommendationService.MBTIScores(
                    eScore = prefs.getInt("e_score", 0),
                    iScore = prefs.getInt("i_score", 0),
                    sScore = prefs.getInt("s_score", 0),
                    nScore = prefs.getInt("n_score", 0),
                    tScore = prefs.getInt("t_score", 0),
                    fScore = prefs.getInt("f_score", 0),
                    jScore = prefs.getInt("j_score", 0),
                    pScore = prefs.getInt("p_score", 0)
                )
            } else null
            
            if (mbtiType != null) {
                android.util.Log.d("RecommendedUniversities", "✅ 發現 MBTI 數據，開始載入推薦")
            } else {
                android.util.Log.w("RecommendedUniversities", "⚠️ 未找到 MBTI 數據，用戶需要完成測評")
            }
            
            // 2. 構建用戶數據（簡化版本）
            val userData = com.youthcareerguide.feature.home.service.UniversityRecommendationService.UserData(
                mbtiType = mbtiType,
                mbtiScores = mbtiScores,
                interests = "科技、AI、程式設計",  // TODO: 從 UserProfile 獲取
                idealUniversity = null,
                gradeLevel = "高三",
                certificateCount = 2,
                awardCount = 3,
                volunteerHours = 20,
                topCertificates = listOf("Python 證書", "英語證書"),
                topAwards = listOf("數學競賽", "科技創新獎")
            )
            
            // 3. 載入推薦大學
            viewModel.loadRecommendedUniversities(userData)
        } catch (e: Exception) {
            android.util.Log.e("RecommendedUniversities", "❌ 載入用戶數據失敗", e)
        }
    }
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎯 推薦大學",
                style = MaterialTheme.typography.titleLarge,
                color = lightOnSurface,
                fontWeight = FontWeight.Bold
            )
            if (recommendations.isNotEmpty()) {
                Text(
                    text = "基於您的 MBTI 和興趣",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF666666)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // 載入狀態
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = University)
            }
        } else if (recommendations.isEmpty()) {
            // 空狀態
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎓",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "完成 MBTI 測評後獲取個性化推薦",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // 推薦大學列表
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recommendations) { university ->
                    RecommendedUniversityCard(
                        university = university,
                        onClick = { onUniversityClick(university.universityId) }
                    )
                }
            }
        }
    }
}

/**
 * 推薦大學卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecommendedUniversityCard(
    university: com.youthcareerguide.feature.home.service.UniversityRecommendationService.RecommendedUniversity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(280.dp)
            .height(180.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight80,
                        GlassLight40,
                        GlassLight20
                    ),
                    radius = 300f
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassLight30,
                    GlassLight10,
                    GlassLight30
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = university.logo,
                        fontSize = 36.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = university.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                        maxLines = 2
                    )
                }
                
                // 匹配度徽章
                Surface(
                    color = University.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${university.matchScore}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = University,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            // 推薦理由
            Text(
                text = university.reason,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF666666),
                maxLines = 3,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun UniversityCard(name: String, ranking: String, location: String, logo: String) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(200.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        University.copy(alpha = 0.15f),
                        GlassLight60,
                        GlassLight40
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(GlassLight40, GlassLight20, GlassLight40)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo 區域
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color.White, RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = logo,
                    fontSize = 32.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = ranking,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF666666)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF666666),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = location,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF666666)
                )
            }
        }
    }
}

private data class University(
    val name: String,
    val ranking: String,
    val location: String,
    val logo: String
)

private fun getHotUniversities(): List<University> {
    return listOf(
        University("國立台灣大學", "QS #68", "台北", "🏛️"),
        University("國立清華大學", "QS #180", "新竹", "🎓"),
        University("國立交通大學", "QS #256", "新竹", "⚡"),
        University("國立成功大學", "QS #234", "台南", "🌟"),
        University("國立政治大學", "QS #302", "台北", "📚")
    )
}

/**
 * 🆕 最新大學資訊區域
 */
@Composable
private fun UniversityNewsSection(
    newsData: List<UniversityNewsData>,
    isLoading: Boolean,
    onNewsClick: (String, String, String) -> Unit,  // 新增 summary 参数
    onRefresh: () -> Unit,
    onViewAllNews: () -> Unit = {}  // 🔥 新增：查看全部新聞的回調
) {
    val lightOnSurface = Color(0xFF1C1B1F)
    
    // 將新聞數據轉換為 UI 格式
    val latestNews = newsData.map { news ->
        UniversityNewsItem(
            title = news.title,
            summary = news.summary,
            category = news.category,
            time = news.time,
            categoryColor = when (news.category) {
                "聯合新聞網" -> Color(0xFFFF9800)
                "中時新聞網" -> Color(0xFF4CAF50)
                else -> Color(0xFF2196F3)
            },
            url = news.url
        )
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "即時大學資訊",
                        style = MaterialTheme.typography.titleLarge,
                        color = lightOnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 🆕 加載指示器
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFFFF6B6B),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    // 🆕 刷新按鈕
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "刷新",
                            tint = Color(0xFF1976D2),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        color = Color(0xFFFF6B6B),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "HOT",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 顯示新聞或空狀態
            if (latestNews.isEmpty() && !isLoading) {
                // 空狀態提示
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "暫無新聞資訊",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "點擊上方刷新按鈕重新載入",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 🔥 只顯示第一條最新新聞
                    latestNews.firstOrNull()?.let { news ->
                        UniversityNewsCard(
                            title = news.title,
                            summary = news.summary,
                            category = news.category,
                            time = news.time,
                            categoryColor = news.categoryColor,
                            url = news.url,
                            onClick = { url, title ->
                                onNewsClick(url, title, news.summary)
                            }
                        )
                    }
                    
                    // 🔥 "查看更多" 按鈕
                    if (latestNews.size > 1) {
                        TextButton(
                            onClick = onViewAllNews,  // 🔥 導航到完整新聞列表頁面
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = "查看全部 ${latestNews.size} 則新聞 →",
                                color = Color(0xFF1976D2),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class UniversityNewsItem(
    val title: String,
    val summary: String,
    val category: String,
    val time: String,
    val categoryColor: Color,
    val url: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UniversityNewsCard(
    title: String,
    summary: String,
    category: String,
    time: String,
    categoryColor: Color,
    url: String,
    onClick: (String, String) -> Unit
) {
    Card(
        onClick = { onClick(url, title) },
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        GlassLight70,
                        GlassLight50
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(GlassLight40, GlassLight20, GlassLight40)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 類別標籤
                Box(
                    modifier = Modifier
                        .background(
                            categoryColor.copy(alpha = 0.15f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall,
                        color = categoryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // 時間
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9E9E9E)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 標題
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 摘要
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF666666),
                maxLines = 2
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 查看詳情
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "查看詳情",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1976D2),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * 🆕 職涯規劃時間軸
 */
@Composable
private fun CareerTimelineSection() {
    val lightOnSurface = Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "🗓️ 職涯規劃時間軸",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassLight70,
                            GlassLight50,
                            GlassLight30
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(GlassLight40, GlassLight20, GlassLight40)
                )
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                TimelineItem(
                    title = "高三上學期",
                    description = "準備大學申請資料、履歷",
                    status = "completed",
                    color = Color(0xFF4CAF50)
                )
                TimelineItem(
                    title = "高三下學期",
                    description = "面試練習、選填志願",
                    status = "in_progress",
                    color = Color(0xFF2196F3)
                )
                TimelineItem(
                    title = "大學入學",
                    description = "探索興趣、規劃未來",
                    status = "upcoming",
                    color = Color(0xFF9E9E9E)
                )
                TimelineItem(
                    title = "職涯發展",
                    description = "實習、就業準備",
                    status = "upcoming",
                    color = Color(0xFF9E9E9E),
                    isLast = true
                )
            }
        }
    }
}

@Composable
private fun TimelineItem(
    title: String,
    description: String,
    status: String,
    color: Color,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = if (status == "completed") color else Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .let {
                        if (status != "completed") {
                            it.border(
                                width = 2.dp,
                                color = color,
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else it
                    },
                contentAlignment = Alignment.Center
            ) {
                if (status == "completed") {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (status == "in_progress") {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(color, RoundedCornerShape(6.dp))
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(60.dp)
                        .background(Color(0xFFE0E0E0))
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (!isLast) 16.dp else 0.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF666666)
            )
        }
    }
}

/**
 * 資訊操作對話框 - 選擇前往網站或 AI 深度分析
 */
@Composable
private fun NewsActionDialog(
    context: Context,
    newsTitle: String,
    newsUrl: String,
    newsSummary: String,
    onDismiss: () -> Unit,
    onOpenWebsite: (String) -> Unit,
    onDeepAnalysis: (String, String, String) -> Unit  // 新增 summary 参数
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // 標題
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "選擇操作",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF1C1B1F),
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 資訊標題
                Text(
                    text = newsTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF666666),
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFF5F5F5),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 前往網站按鈕
                Button(
                    onClick = { onOpenWebsite(newsUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1976D2)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "前往網站",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // AI 深度分析按鈕
                Button(
                    onClick = { onDeepAnalysis(newsUrl, newsTitle, newsSummary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = "AI 深度分析",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "使用 AI 智能分析",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.alpha(0.8f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 取消按鈕
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "取消",
                        color = Color(0xFF666666),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
