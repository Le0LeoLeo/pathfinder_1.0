package com.youthcareerguide.feature.home

import android.content.Context
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.session.UserModeManagerObject
import com.youthcareerguide.feature.home.ui.ModeAwareHomeScreen
import com.youthcareerguide.feature.home.data.model.*
import com.youthcareerguide.feature.home.DashboardData
import com.youthcareerguide.feature.home.InspirationCard
import kotlinx.coroutines.launch

/**
 * 首頁畫面
 * 包含最新資訊、快速功能入口、推薦內容等
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToInterview: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToUniversity: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToMBTI: () -> Unit = {},
    onUniversityClick: (String) -> Unit = {},
    onViewAllNews: () -> Unit = {},
    currentUser: com.youthcareerguide.core.data.model.User? = null,
    interviewCount: Int = 0,
    averageScore: Int = 0,
    usageDays: Int = 1,
    dailyTip: String = "加油！開始你的職涯規劃之旅吧！",
    recentActivities: List<ActivityData> = emptyList(),
    viewModel: HomeViewModel? = null
) {
    // 使用 Hilt 注入的 ViewModel
    val homeViewModel: HomeViewModel = viewModel ?: hiltViewModel()
    
    // 獲取 Context 用於對話框和活動啟動
    val context = LocalContext.current

    val uiState by homeViewModel.uiState.collectAsState()
    val user by homeViewModel.user.collectAsState()
    
    // 🎯 監聽用戶模式
    val userMode by UserModeManagerObject.observeMode(context).collectAsStateWithLifecycle()
    
    // 🧪 讀取測試功能開關（使用 derivedStateOf 以便動態更新）
    val prefs = context.getSharedPreferences("test_features", android.content.Context.MODE_PRIVATE)
    val discoveryFlowEnabled by remember {
        derivedStateOf {
            prefs.getBoolean("discovery_flow_enabled", true)
        }
    }
    
    // 監聽生命週期以刷新設定
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // 當頁面恢復時，重新讀取設定
                // 這會觸發 recomposition
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    // 收集新聞數據
    val universityNews by homeViewModel.universityNews.collectAsState()
    val newsLoading by homeViewModel.newsLoading.collectAsState()
    
    // 🎯 收集模式相關數據
    val dashboardData by homeViewModel.dashboardData.collectAsState()
    val discoveryFeed by homeViewModel.discoveryFeed.collectAsState()
    
    val scope = rememberCoroutineScope()
    
    var showNewsDialog by remember { mutableStateOf(false) }
    var selectedNewsUrl by remember { mutableStateOf("") }
    var selectedNewsTitle by remember { mutableStateOf("") }
    var selectedNewsSummary by remember { mutableStateOf("") }
    
    // 🎯 使用 Crossfade 動畫在兩種模式間切換
    androidx.compose.animation.Crossfade(
        targetState = userMode,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 300),
        label = "ModeSwitch"
    ) { mode ->
        // 🎯 根據模式顯示不同背景（在 Crossfade lambda 內部計算）
        val backgroundGradient = when (mode) {
            UserMode.SPRINT -> listOf(
                Color(0xFFFF6B6B).copy(alpha = 0.1f),
                Color(0xFFFFFFFF)
            )
            UserMode.EXPLORE -> listOf(
                Color(0xFF61A2E7).copy(alpha = 0.1f),
                Color(0xFFFFFFFF)
            )
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(colors = backgroundGradient)
                )
        ) {
            when (mode) {
                UserMode.SPRINT -> {
                    // 🚀 衝刺模式：顯示完整的儀表板內容
                    SprintModeContent(
                        dashboardData = dashboardData,
                        universityNews = universityNews,
                        newsLoading = newsLoading,
                        recentActivities = recentActivities,
                        onNewsClick = { url, title, summary ->
                            selectedNewsUrl = url
                            selectedNewsTitle = title
                            selectedNewsSummary = summary
                            showNewsDialog = true
                        },
                        onRefreshNews = { homeViewModel.refreshNews() },
                        onViewAllNews = onViewAllNews,
                        onNavigateToInterview = onNavigateToInterview,
                        onNavigateToAI = onNavigateToAI,
                        onNavigateToUniversity = onNavigateToUniversity,
                        onNavigateToMBTI = onNavigateToMBTI,
                        onNavigateToSettings = onNavigateToSettings,
                        viewModel = homeViewModel,
                        onUniversityClick = onUniversityClick
                    )
                }
                UserMode.EXPLORE -> {
                    // 🧭 探索模式：顯示發現流和探索內容
                    ExploreModeContent(
                        discoveryFeed = if (discoveryFlowEnabled) discoveryFeed else emptyList(),
                        universityNews = universityNews,
                        newsLoading = newsLoading,
                        recentActivities = recentActivities,
                        onNewsClick = { url, title, summary ->
                            selectedNewsUrl = url
                            selectedNewsTitle = title
                            selectedNewsSummary = summary
                            showNewsDialog = true
                        },
                        onRefreshNews = { homeViewModel.refreshNews() },
                        onViewAllNews = onViewAllNews,
                        onNavigateToInterview = onNavigateToInterview,
                        onNavigateToAI = onNavigateToAI,
                        onNavigateToUniversity = onNavigateToUniversity,
                        onNavigateToMBTI = onNavigateToMBTI,
                        onNavigateToSettings = onNavigateToSettings,
                        viewModel = homeViewModel,
                        onUniversityClick = onUniversityClick
                    )
                }
            }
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
 * 快速功能入口
 */
@Composable
private fun QuickActionsSection(
    onInterviewClick: () -> Unit,
    onAIClick: () -> Unit,
    onUniversityClick: () -> Unit,
    onMBTIClick: () -> Unit = {}
) {
    val lightOnSurface = Color(0xFF1C1B1F)
    
    Column {
        Text(
            text = "快速功能",
            style = MaterialTheme.typography.titleLarge,
            color = lightOnSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(getQuickActionItems(
                onInterviewClick = onInterviewClick,
                onAIClick = onAIClick,
                onUniversityClick = onUniversityClick,
                onMBTIClick = onMBTIClick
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
    onAIClick: () -> Unit,
    onUniversityClick: () -> Unit,
    onMBTIClick: () -> Unit = {}
): List<QuickActionItem> {
    return listOf(
        QuickActionItem(
            title = "面試測試",
            icon = Icons.Default.Quiz,
            color = Interview,
            onClick = onInterviewClick
        ),
        QuickActionItem(
            title = "MBTI 測評",
            icon = Icons.Default.Psychology,
            color = Color(0xFFEC4899),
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
    val lightOnSurface = Color(0xFF1C1B1F)
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(200.dp)
            .height(140.dp)
            .padding(horizontal = 8.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight80,
                        GlassLight40,
                        GlassLight20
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
    val lightOnSurface = Color(0xFF1C1B1F)
    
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暫無動態記錄",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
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
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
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
    val lightPrimary = Color(0xFF1976D2)
    val lightOnSurface = Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = Color(0xFF666666)
    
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
 * 推薦內容區域
 */
@Composable
private fun RecommendationSection(
    onNavigateToInterview: () -> Unit,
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
                title = "練習常見面試問題",
                description = "準備好回答「你的優點和缺點是什麼？」",
                icon = Icons.Default.Quiz,
                color = Interview,
                actionText = "開始練習",
                onClick = onNavigateToInterview
            )
            
            RecommendationCard(
                title = "探索理想大學",
                description = "查看適合你的大學和專業推薦",
                icon = Icons.Default.School,
                color = University,
                actionText = "立即探索",
                onClick = onNavigateToUniversity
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
 * 推薦大學區域（基於 MBTI 和用戶數據）
 */
@Composable
private fun RecommendedUniversitiesSection(
    viewModel: HomeViewModel,
    onUniversityClick: (String) -> Unit
) {
    val context = LocalContext.current
    val lightOnSurface = Color(0xFF1C1B1F)
    
    val recommendations by viewModel.recommendedUniversities.collectAsState()
    val isLoading by viewModel.recommendationsLoading.collectAsState()
    
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                android.util.Log.d("RecommendedUniversities", "🔄 首頁恢復，重新檢查 MBTI 數據")
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    try {
                        val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
                        val mbtiType = prefs.getString("mbti_type", null)
                        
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
    
    LaunchedEffect(Unit) {
        try {
            val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
            val mbtiType = prefs.getString("mbti_type", null)
            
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

/**
 * 最新大學資訊區域
 */
@Composable
private fun UniversityNewsSection(
    newsData: List<UniversityNewsData>,
    isLoading: Boolean,
    onNewsClick: (String, String, String) -> Unit,
    onRefresh: () -> Unit,
    onViewAllNews: () -> Unit = {}
) {
    val titleColor = Color(0xFF1C1B1F)

    val latestNews = newsData.map { news ->
        UniversityNewsItem(
            title = news.title,
            summary = news.summary,
            category = news.category,
            time = news.time,
            categoryColor = when (news.category) {
                "聯合新聞網" -> Color(0xFFFF9800)
                "中時新聞網" -> Color(0xFF4CAF50)
                else -> Color(0xFF1976D2)
            },
            url = news.url
        )
    }

    val carouselNews = remember(latestNews) { latestNews.take(12) }

    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Column {
                    Text(
                        text = "最新資訊",
                        style = MaterialTheme.typography.titleLarge,
                        color = titleColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "掌握升學與職涯的最新趨勢",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF757575)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFF1976D2),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    TextButton(
                        onClick = onViewAllNews,
                        enabled = carouselNews.isNotEmpty()
                    ) {
                        Text(
                            text = "查看全部",
                            color = Color(0xFF1976D2),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFF1976D2),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "刷新",
                            tint = Color(0xFF1976D2)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (carouselNews.isEmpty() && !isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFBDBDBD),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "暫無新聞資訊",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF757575)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "點擊右上角的刷新按鈕重新載入",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9E9E9E)
                    )
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = carouselNews,
                        key = { it.url }
                    ) { news ->
                        UniversityNewsCard(
                            title = news.title,
                            summary = news.summary,
                            category = news.category,
                            time = news.time,
                            categoryColor = news.categoryColor,
                            modifier = Modifier
                                .width(240.dp)
                                .heightIn(min = 160.dp),
                            onClick = {
                                onNewsClick(news.url, news.title, news.summary)
                            }
                        )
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GlassLight70, GlassLight40)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = categoryColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall,
                    color = categoryColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF555555),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9E9E9E)
                    )
                }
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(18.dp)
                )
            }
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
    onDeepAnalysis: (String, String, String) -> Unit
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

/**
 * 🎯 衝刺模式頭部提示卡片
 */
@Composable
private fun SprintModeHeader(
    dashboardData: DashboardData?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFF6B6B).copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Dashboard,
                contentDescription = null,
                tint = Color(0xFFFF6B6B),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "衝刺模式 🚀",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF6B6B)
                )
                Text(
                    text = dashboardData?.let { 
                        "目標達成率: ${(it.goalCompletionRate * 100).toInt()}% | 待辦事項: ${it.pendingTasks.size} 項"
                    } ?: "追蹤你的目標進度，達成理想目標",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 🧭 探索模式頭部提示卡片
 */
@Composable
private fun ExploreModeHeader(
    discoveryFeed: List<InspirationCard>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF61A2E7).copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Color(0xFF61A2E7),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "探索模式 🧭",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF61A2E7)
                )
                Text(
                    text = if (discoveryFeed.isNotEmpty()) {
                        "發現 ${discoveryFeed.size} 個推薦內容"
                    } else {
                        "探索職業方向，發現你的興趣和潛力"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 🚀 衝刺模式內容
 * 顯示目標進度、待辦事項、面試倒數等專注於目標達成的內容
 */
@Composable
private fun SprintModeContent(
    dashboardData: DashboardData?,
    universityNews: List<UniversityNewsData>,
    newsLoading: Boolean,
    recentActivities: List<ActivityData>,
    onNewsClick: (String, String, String) -> Unit,
    onRefreshNews: () -> Unit,
    onViewAllNews: () -> Unit,
    onNavigateToInterview: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToUniversity: () -> Unit,
    onNavigateToMBTI: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel,
    onUniversityClick: (String) -> Unit
) {
    val context = LocalContext.current
    val currentMode by UserModeManagerObject.observeMode(context).collectAsStateWithLifecycle()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🎯 模式狀態卡片（最頂部）
        item {
            ModeStatusCard(
                currentMode = currentMode,
                onSwitchMode = onNavigateToSettings
            )
        }
        
        // 衝刺模式標題卡片
        item {
            SprintModeHeader(dashboardData = dashboardData)
        }
        
        // 目標達成率卡片（更詳細）
        if (dashboardData != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFF6B6B).copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "目標達成率",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF6B6B)
                            )
                            Text(
                                text = "${(dashboardData.goalCompletionRate * 100).toInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF6B6B)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        LinearProgressIndicator(
                            progress = { dashboardData.goalCompletionRate },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = Color(0xFFFF6B6B),
                            trackColor = Color(0xFFFF6B6B).copy(alpha = 0.2f)
                        )
                    }
                }
            }
        } else {
            // 空狀態：數據加載中或尚未設置目標
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFF6B6B).copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B).copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "尚未設置目標",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF6B6B)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "設定你的目標，開始追蹤進度",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        
        // 待辦事項卡片
        if (dashboardData != null && dashboardData.pendingTasks.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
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
                            Text(
                                text = "待辦事項",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${dashboardData.pendingTasks.size} 項",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFF6B6B)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        dashboardData.pendingTasks.take(5).forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = Color(0xFFFF6B6B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = task,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // 面試倒數卡片
        if (dashboardData != null && dashboardData.interviewCountdown > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFF9500).copy(alpha = 0.15f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "面試倒數",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9500)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "還有 ${dashboardData.interviewCountdown} 天",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = androidx.compose.foundation.shape.CircleShape,
                            color = Color(0xFFFF9500)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${dashboardData.interviewCountdown}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // 快速功能入口（簡化版）
        item {
            QuickActionsSection(
                onInterviewClick = onNavigateToInterview,
                onAIClick = onNavigateToAI,
                onUniversityClick = onNavigateToUniversity,
                onMBTIClick = onNavigateToMBTI
            )
        }
        
        // 最新資訊
        item {
            UniversityNewsSection(
                newsData = universityNews,
                isLoading = newsLoading,
                onNewsClick = onNewsClick,
                onRefresh = onRefreshNews,
                onViewAllNews = onViewAllNews
            )
        }
    }
}

/**
 * 🧭 探索模式內容
 * 顯示發現流、職業探索、興趣探測等探索性內容
 */
@Composable
private fun ExploreModeContent(
    discoveryFeed: List<InspirationCard>,
    universityNews: List<UniversityNewsData>,
    newsLoading: Boolean,
    recentActivities: List<ActivityData>,
    onNewsClick: (String, String, String) -> Unit,
    onRefreshNews: () -> Unit,
    onViewAllNews: () -> Unit,
    onNavigateToInterview: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToUniversity: () -> Unit,
    onNavigateToMBTI: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel,
    onUniversityClick: (String) -> Unit
) {
    val context = LocalContext.current
    val currentMode by UserModeManagerObject.observeMode(context).collectAsStateWithLifecycle()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🎯 模式狀態卡片（最頂部）
        item {
            ModeStatusCard(
                currentMode = currentMode,
                onSwitchMode = onNavigateToSettings
            )
        }
        
        // 探索模式標題卡片
        item {
            ExploreModeHeader(discoveryFeed = discoveryFeed)
        }
        
        // 發現流內容
        if (discoveryFeed.isNotEmpty()) {
            item {
                Text(
                    text = "為你推薦",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            items(discoveryFeed.take(5)) { card ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF61A2E7).copy(alpha = 0.1f)
                    ),
                    onClick = { /* 點擊處理 */ }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF61A2E7).copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (card.type) {
                                        InspirationType.CAREER_FACT -> Icons.Default.Lightbulb
                                        InspirationType.SUCCESS_STORY -> Icons.Default.Star
                                        InspirationType.INTEREST_QUIZ -> Icons.Default.Quiz
                                        else -> Icons.Default.Info
                                    },
                                    contentDescription = null,
                                    tint = Color(0xFF61A2E7),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = card.content,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            // 空狀態：尚未有推薦內容
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF61A2E7).copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = Color(0xFF61A2E7).copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "探索更多可能性",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF61A2E7)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "完成興趣探測或查看職業資訊，我們會為你推薦相關內容",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        
        // 快速功能入口
        item {
            QuickActionsSection(
                onInterviewClick = onNavigateToInterview,
                onAIClick = onNavigateToAI,
                onUniversityClick = onNavigateToUniversity,
                onMBTIClick = onNavigateToMBTI
            )
        }
        
        // 推薦大學
        item {
            RecommendedUniversitiesSection(
                viewModel = viewModel,
                onUniversityClick = onUniversityClick
            )
        }
        
        // 最新資訊
        item {
            UniversityNewsSection(
                newsData = universityNews,
                isLoading = newsLoading,
                onNewsClick = onNewsClick,
                onRefresh = onRefreshNews,
                onViewAllNews = onViewAllNews
            )
        }
        
        // 推薦內容
        item {
            RecommendationSection(
                onNavigateToInterview = onNavigateToInterview,
                onNavigateToUniversity = onNavigateToUniversity
            )
        }
    }
}

/**
 * 🎯 模式狀態卡片
 * 顯示當前模式，點擊可跳轉到設定頁面切換模式
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeStatusCard(
    currentMode: UserMode,
    onSwitchMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradientColors = when (currentMode) {
        UserMode.SPRINT -> listOf(
            Color(0xFFFF6B6B), // 紅色
            Color(0xFFFF8E53)  // 橘紅色
        )
        UserMode.EXPLORE -> listOf(
            Color(0xFF4ECDC4), // 青色
            Color(0xFF44A08D)   // 深青色
        )
    }
    
    val icon = when (currentMode) {
        UserMode.SPRINT -> Icons.Default.Speed
        UserMode.EXPLORE -> Icons.Default.Explore
    }
    
    val modeEmoji = when (currentMode) {
        UserMode.SPRINT -> "🚀"
        UserMode.EXPLORE -> "🧭"
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onSwitchMode,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(gradientColors)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "當前模式：${currentMode.displayName} $modeEmoji",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (currentMode == UserMode.SPRINT) 
                                "點擊切換到探索模式" 
                            else 
                                "點擊切換到衝刺模式",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "切換模式",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
