package com.youthcareerguide.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.core.ui.components.ModernIOSNavigationBar
import com.youthcareerguide.feature.home.HomeScreen
import com.youthcareerguide.feature.auth.RegisterScreen
import com.youthcareerguide.feature.settings.EditProfileScreen
import com.youthcareerguide.feature.university.UniversityScreen
import com.youthcareerguide.app.interview.InterviewScreen
import com.youthcareerguide.feature.resume.ui.screens.ResumeHomeScreen
import com.youthcareerguide.feature.resume.ui.screens.ResumeEditorScreen
import com.youthcareerguide.feature.resume.ui.screens.TemplateSelectionScreen
import com.youthcareerguide.feature.resume.ui.screens.PdfPreviewScreen
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.pager.*
import androidx.compose.ui.Alignment
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.DatabaseInitializer
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import android.util.Log
import android.content.Intent
import android.net.Uri
import com.youthcareerguide.app.ui.resume.AddDataActivity
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.service.HomeDataService
import com.youthcareerguide.feature.home.ActivityData
// import dagger.hilt.android.AndroidEntryPoint

/**
 * 主活動
 * 應用程式的入口點，整合所有功能模組
 */
// @AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private lateinit var userRepository: UserRepository
    private lateinit var userProfileManager: com.youthcareerguide.app.ui.resume.utils.UserProfileManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 強制設置為直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        // 初始化數據庫和Repository
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        userProfileManager = com.youthcareerguide.app.ui.resume.utils.UserProfileManager(this)
        
        // 🔥 注入新聞提供者（使用緩存服務）
        com.youthcareerguide.feature.home.UniversityNewsLoader.newsProvider = 
            com.youthcareerguide.app.service.CachedNewsProvider()
        
        // 初始化大學數據庫
        val databaseInitializer = DatabaseInitializer(database.universityDao())
        CoroutineScope(Dispatchers.IO).launch {
            databaseInitializer.initializeUniversities()
        }
        
        // 檢查是否需要首次設置
        checkInitialSetup()
    }
    
    private fun checkInitialSetup() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 檢查是否有用戶資料
                userRepository.getAllUsers().collect { userResult ->
                    when (userResult) {
                        is com.youthcareerguide.core.common.Result.Success -> {
                            val users = userResult.data
                            if (users.isNotEmpty()) {
                                val user = users.first()
                                // 檢查是否已完成用戶資料設置
                                if (!userProfileManager.hasUserProfile()) {
                                    // 從數據庫同步到 UserProfileManager
                                    Log.d("MainActivity", "同步用戶資料到 UserProfileManager")
                                    userProfileManager.createUserProfileFromDatabaseUser(user)
                                }
                                // 正常啟動應用
                                withContext(Dispatchers.Main) {
                                    startMainApp()
                                }
                            } else {
                                // 沒有用戶，正常啟動應用（會顯示註冊頁面）
                                withContext(Dispatchers.Main) {
                                    startMainApp()
                                }
                            }
                        }
                        is com.youthcareerguide.core.common.Result.Error -> {
                            // 發生錯誤，正常啟動應用
                            withContext(Dispatchers.Main) {
                                startMainApp()
                            }
                        }
                        is com.youthcareerguide.core.common.Result.Loading -> {
                            // 載入中，等待
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "檢查初始設置時發生異常", e)
                withContext(Dispatchers.Main) {
                    startMainApp()
                }
            }
        }
    }
    
    private fun startMainApp() {
        enableEdgeToEdge()
        setContent {
            YouthCareerGuideTheme {
                MainApp(
                    userRepository = userRepository, 
                    universityDao = AppDatabase.getDatabase(this@MainActivity).universityDao(),
                    onEditProfile = {
                        // 啟動RegisterActivity
                        val intent = Intent(this@MainActivity, RegisterActivity::class.java)
                        startActivity(intent)
                    },
                    onAddData = {
                        // 啟動履歷主頁面Activity
                        val intent = Intent(this@MainActivity, com.youthcareerguide.feature.resume.ResumeMainActivity::class.java)
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

/**
 * 主應用程式組合
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    userRepository: UserRepository, 
    universityDao: com.youthcareerguide.core.data.database.dao.UniversityDao? = null,
    onEditProfile: () -> Unit = {},
    onAddData: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(0) }
    var showRegisterScreen by rememberSaveable { mutableStateOf(false) }
    var showEditProfileScreen by rememberSaveable { mutableStateOf(false) }
    var isFirstTimeUser by rememberSaveable { mutableStateOf(true) } // 檢查是否為首次使用
    var currentUser by rememberSaveable { mutableStateOf<com.youthcareerguide.core.data.model.User?>(null) }
    
    // 首页数据状态
    var interviewCount by remember { mutableStateOf(0) }
    var averageScore by remember { mutableStateOf(0) }
    var usageDays by remember { mutableStateOf(1) }
    var dailyTip by remember { mutableStateOf("加油！開始你的職涯規劃之旅吧！") }
    var recentActivities by remember { mutableStateOf<List<ActivityData>>(emptyList()) }

    // 加载首页数据
    LaunchedEffect(currentUser) {
        currentUser?.let {
            try {
                val homeDataService = HomeDataService(context)
                interviewCount = homeDataService.getInterviewCount()
                averageScore = homeDataService.getAverageScore()
                usageDays = homeDataService.getUsageDays()
                dailyTip = homeDataService.getDailyTip()
                recentActivities = homeDataService.getRecentActivities()
                Log.d("MainActivity", "首页数据加载完成: interviewCount=$interviewCount, usageDays=$usageDays")
            } catch (e: Exception) {
                Log.e("MainActivity", "加载首页数据失败", e)
            }
        }
    }
    
    // 檢查用戶是否已註冊
    LaunchedEffect(Unit) {
        try {
            Log.d("MainActivity", "開始檢查用戶數據...")
            // 檢查數據庫中是否有用戶資料
            userRepository.getAllUsers().collect { userResult ->
                Log.d("MainActivity", "收到用戶數據結果: $userResult")
                when (userResult) {
                    is com.youthcareerguide.core.common.Result.Success -> {
                        val users = userResult.data
                        Log.d("MainActivity", "找到 ${users.size} 個用戶")
                        if (users.isNotEmpty()) {
                            // 有已註冊的用戶，使用第一個用戶
                            currentUser = users.first()
                            isFirstTimeUser = false
                            showRegisterScreen = false
                            Log.d("MainActivity", "載入用戶: ${currentUser?.name}")
                        } else {
                            // 沒有用戶，顯示註冊頁面
                            isFirstTimeUser = true
                            showRegisterScreen = true
                            Log.d("MainActivity", "沒有找到用戶，顯示註冊頁面")
                        }
                    }
                    is com.youthcareerguide.core.common.Result.Error -> {
                        // 發生錯誤，顯示註冊頁面
                        isFirstTimeUser = true
                        showRegisterScreen = true
                        Log.e("MainActivity", "載入用戶數據時發生錯誤: ${userResult.exception}")
                    }
                    is com.youthcareerguide.core.common.Result.Loading -> {
                        // 載入中，暫時不處理
                        Log.d("MainActivity", "載入用戶數據中...")
                    }
                }
            }
        } catch (e: Exception) {
            // 發生異常，顯示註冊頁面
            isFirstTimeUser = true
            showRegisterScreen = true
            Log.e("MainActivity", "檢查用戶數據時發生異常", e)
        }
    }
    
    if (showRegisterScreen) {
        RegisterScreen(
            onRegisterSuccess = { user ->
                // 儲存用戶數據到資料庫
                try {
                    Log.d("MainActivity", "開始儲存用戶數據: ${user.name}")
                    CoroutineScope(Dispatchers.IO).launch {
                        // 儲存到資料庫
                        userRepository.createUser(user)
                        
                        withContext(Dispatchers.Main) {
                            Log.d("MainActivity", "用戶數據儲存成功")
                            currentUser = user
                            showRegisterScreen = false
                            isFirstTimeUser = false
                        }
                    }
                } catch (e: Exception) {
                    // 處理儲存錯誤
                    Log.e("MainActivity", "儲存用戶數據時發生錯誤", e)
                    e.printStackTrace()
                }
            },
            onNavigateToLogin = {
                showRegisterScreen = false
                // TODO: 導航到登入頁面
            }
        )
    } else if (showEditProfileScreen) {
        EditProfileScreen(
            currentUser = currentUser,
            onSaveSuccess = { updatedUser ->
                // 更新用戶數據到數據庫
                try {
                    CoroutineScope(Dispatchers.IO).launch {
                        userRepository.updateUser(updatedUser)
                        withContext(Dispatchers.Main) {
                            currentUser = updatedUser
                            showEditProfileScreen = false
                        }
                    }
                } catch (e: Exception) {
                    // 處理更新錯誤
                    e.printStackTrace()
                }
            },
            onNavigateBack = {
                showEditProfileScreen = false
            }
        )
    } else {
        // 使用 HorizontalPager 狀態
        val pagerState = rememberPagerState(initialPage = selectedTab)
        
        // 同步 pager 和 selectedTab
        LaunchedEffect(selectedTab) {
            if (pagerState.currentPage != selectedTab) {
                pagerState.animateScrollToPage(selectedTab)
            }
        }
        
        LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress && selectedTab != pagerState.currentPage) {
                selectedTab = pagerState.currentPage
            }
        }
        
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color(0xFF61A2E7), // gradient_start
                            androidx.compose.ui.graphics.Color(0xFFFFFFFF)  // gradient_end
                        )
                    )
                ),
            bottomBar = {
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(
                        animationSpec = tween(400, easing = FastOutSlowInEasing),
                        initialOffsetY = { it }
                    ) + fadeIn(animationSpec = tween(400)),
                    exit = slideOutVertically(
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        targetOffsetY = { it }
                    ) + fadeOut(animationSpec = tween(300))
                ) {
                    ModernIOSNavigationBar(
                        selectedTab = pagerState.currentPage,
                        onTabSelected = { index ->
                            selectedTab = index
                        },
                        pagerOffset = pagerState.currentPageOffset
                    )
                }
            }
        ) { paddingValues ->
            HorizontalPager(
                count = 5,
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) { page ->
                when (page) {
                    0 -> {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        HomeScreen(
                            onNavigateToInterview = { selectedTab = 1 },
                            onNavigateToResume = { selectedTab = 2 },
                            onNavigateToAI = { selectedTab = 3 },
                            onNavigateToUniversity = { selectedTab = 4 },
                            onNavigateToSettings = { selectedTab = 5 },
                            onNavigateToMBTI = {  // 🆕 啟動 MBTI 測評
                                val intent = Intent(context, MBTIActivity::class.java)
                                context.startActivity(intent)
                            },
                            onAddData = onAddData,
                            onViewAllNews = {
                                // 🔥 打開完整新聞列表頁面
                                com.youthcareerguide.app.ui.university.UniversityNewsListActivity.start(context)
                            },
                            currentUser = currentUser,
                            interviewCount = interviewCount,
                            averageScore = averageScore,
                            usageDays = usageDays,
                            dailyTip = dailyTip,
                            recentActivities = recentActivities
                        )
                    }
                    1 -> InterviewScreen()
                    2 -> ResumeScreen()
                    3 -> AIAssistantPlaceholder()
                    4 -> UniversityScreen(universityDao = universityDao)
                }
            }
        }
    }
}

/**
 * 底部導航列 (已棄用 - 改用 IOSNavigationBar)
 * 保留此代碼以供參考
 */
/*
@Composable
private fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        "首頁" to "🏠",
        "面試" to "💬",
        "履歷" to "📃",
        "助手" to "🤖",
        "大學" to "🏛️"
    )
    
    NavigationBar(
        containerColor = androidx.compose.ui.graphics.Color(0xFFF0F8FF).copy(alpha = 0.95f),
        contentColor = androidx.compose.ui.graphics.Color(0xFF4A5568)
    ) {
        items.forEachIndexed { index, (title, emoji) ->
            val isSelected = selectedTab == index
            
            NavigationBarItem(
                icon = { 
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            scaleIn(animationSpec = tween(300)) togetherWith scaleOut(animationSpec = tween(300))
                        },
                        label = "nav_icon_$index"
                    ) { selected ->
                        Text(
                            text = emoji,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (selected) 28.sp else 24.sp
                            ),
                            modifier = Modifier.animateContentSize(
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            )
                        )
                    }
                },
                label = { 
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                        },
                        label = "nav_label_$index"
                    ) { selected ->
                        Text(
                            title,
                            style = if (selected) {
                                MaterialTheme.typography.labelSmall.copy(
                                    color = androidx.compose.ui.graphics.Color(0xFF2D3748),
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            } else {
                                MaterialTheme.typography.labelSmall.copy(
                                    color = androidx.compose.ui.graphics.Color(0xFF4A5568)
                                )
                            }
                        )
                    }
                },
                selected = isSelected,
                onClick = { 
                    onTabSelected(index)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = androidx.compose.ui.graphics.Color(0xFF2D3748),
                    unselectedIconColor = androidx.compose.ui.graphics.Color(0xFF4A5568),
                    selectedTextColor = androidx.compose.ui.graphics.Color(0xFF2D3748),
                    unselectedTextColor = androidx.compose.ui.graphics.Color(0xFF4A5568),
                    indicatorColor = androidx.compose.ui.graphics.Color(0xFFE2E8F0)
                )
            )
        }
    }
}
*/


/**
 * 履歷編寫頁面 - 使用完整的履歷功能
 */
@Composable
private fun ResumeScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    val viewModel: ResumeViewModel = viewModel<ResumeViewModel>()
    
    // 初始化 ViewModel
    LaunchedEffect(Unit) {
        viewModel.initialize(context)
    }
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            ResumeHomeScreen(
                onNavigateToTemplateSelection = {
                    navController.navigate("template_selection")
                },
                onNavigateToResumeEditor = { resumeId: String ->
                    navController.navigate("resume_editor/$resumeId")
                },
                viewModel = viewModel
            )
        }
        
        composable("template_selection") {
            TemplateSelectionScreen(
                onNavigateBack = { navController.popBackStack() },
                onTemplateSelected = { templateId: String ->
                    navController.navigate("resume_editor/new") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                viewModel = viewModel
            )
        }
        
        composable("resume_editor/{resumeId}") { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getString("resumeId") ?: "new"
            ResumeEditorScreen(
                resumeId = resumeId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPdfPreview = { pdfPath: String ->
                    navController.navigate("pdf_preview/${Uri.encode(pdfPath)}")
                },
                viewModel = viewModel
            )
        }
        
        composable("pdf_preview/{pdfPath}") { backStackEntry ->
            val pdfPath = backStackEntry.arguments?.getString("pdfPath")?.let { Uri.decode(it) }
            if (pdfPath != null) {
                val pdfFile = java.io.File(pdfPath)
                PdfPreviewScreen(
                    pdfFile = pdfFile,
                    onNavigateBack = { navController.popBackStack() }
                )
            } else {
                // 错误处理
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }
    }
}

/**
 * AI 助手頁面佔位符
 */
@Composable
private fun AIAssistantPlaceholder() {
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(
            text = "AI 助手頁面\n(開發中)",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = lightOnSurface
        )
    }
}

/**
 * 大學頁面佔位符
 */
@Composable
private fun UniversityPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(
            text = "大學資料頁面\n(開發中)",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * 設定頁面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsPlaceholder(
    onEditProfile: () -> Unit
) {
    // 使用黑色文字
    val blackText = androidx.compose.ui.graphics.Color(0xFF000000)
    val lightSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    val lightPrimary = androidx.compose.ui.graphics.Color(0xFF1976D2)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "設定",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = blackText
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 編輯個人資料按鈕
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onEditProfile,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = lightSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Person,
                    contentDescription = null,
                    tint = lightPrimary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "編輯個人資料",
                        style = MaterialTheme.typography.titleMedium,
                        color = blackText
                    )
                    Text(
                        text = "修改您的姓名、年齡、興趣等資料",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = lightOnSurfaceVariant
                )
            }
        }
        
        // 通知設定（開發中）
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = lightSurface.copy(alpha = 0.7f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Notifications,
                    contentDescription = null,
                    tint = lightOnSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "通知設定",
                        style = MaterialTheme.typography.titleMedium,
                        color = blackText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "管理應用程式通知",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "開發中",
                    style = MaterialTheme.typography.labelSmall,
                    color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
        
        // 隱私設定（開發中）
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = lightSurface.copy(alpha = 0.7f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.PrivacyTip,
                    contentDescription = null,
                    tint = lightOnSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "隱私設定",
                        style = MaterialTheme.typography.titleMedium,
                        color = blackText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "管理您的隱私和數據",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "開發中",
                    style = MaterialTheme.typography.labelSmall,
                    color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 應用程式資訊
        Text(
            text = "應用程式資訊",
            style = MaterialTheme.typography.titleLarge,
            color = blackText,
            modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = lightSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "版本",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                    Text(
                        text = "1.0.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "開發團隊",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                    Text(
                        text = "Youth Career Guide",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "更新日期",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                    Text(
                        text = "2024-09-26",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 支援與回饋
        Text(
            text = "支援與回饋",
            style = MaterialTheme.typography.titleLarge,
            color = blackText,
            modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 幫助中心按鈕
            Card(
                modifier = Modifier.weight(1f),
                onClick = { /* TODO: 實現幫助中心功能 */ },
                colors = CardDefaults.cardColors(containerColor = lightSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Help,
                        contentDescription = null,
                        tint = lightPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "幫助中心",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            
            // 意見回饋按鈕
            Card(
                modifier = Modifier.weight(1f),
                onClick = { /* TODO: 實現意見回饋功能 */ },
                colors = CardDefaults.cardColors(containerColor = lightSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Feedback,
                        contentDescription = null,
                        tint = lightPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "意見回饋",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainAppPreview() {
    YouthCareerGuideTheme {
        // 創建一個模擬的UserRepository用於預覽
        val mockUserRepository = object : com.youthcareerguide.core.data.repository.UserRepository {
            override suspend fun getUserById(userId: String) = com.youthcareerguide.core.common.Result.Success(
                com.youthcareerguide.core.data.model.User(
                    id = "preview_user",
                    name = "預覽用戶",
                    age = 18,
                    grade = 12
                )
            )
            override fun getUserByIdFlow(userId: String) = kotlinx.coroutines.flow.flowOf(
                com.youthcareerguide.core.common.Result.Success(
                    com.youthcareerguide.core.data.model.User(
                        id = "preview_user",
                        name = "預覽用戶",
                        age = 18,
                        grade = 12
                    )
                )
            )
            override suspend fun createUser(user: com.youthcareerguide.core.data.model.User) = com.youthcareerguide.core.common.Result.Success(user)
            override suspend fun updateUser(user: com.youthcareerguide.core.data.model.User) = com.youthcareerguide.core.common.Result.Success(user)
            override suspend fun deleteUser(userId: String) = com.youthcareerguide.core.common.Result.Success(Unit)
            override fun getAllUsers() = kotlinx.coroutines.flow.flowOf(
                com.youthcareerguide.core.common.Result.Success(emptyList<com.youthcareerguide.core.data.model.User>())
            )
        }
                    MainApp(userRepository = mockUserRepository, universityDao = null)
    }
}
