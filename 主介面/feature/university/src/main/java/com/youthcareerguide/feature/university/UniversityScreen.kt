package com.youthcareerguide.feature.university

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.network.UniversityInfoGenerator
import com.youthcareerguide.core.ui.components.GlassCard
import com.youthcareerguide.core.ui.components.GlassButton
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * 大學功能主頁面 - 帶導航支持
 * 整合自大學資料庫的完整功能（使用 Firebase）
 * 
 * @param firebaseRepo Firebase 數據倉庫
 * @param initialUniversityId 初始要顯示的大學ID（從推薦大學點擊進入時使用）
 */
@Composable
fun UniversityScreen(
    firebaseRepo: FirebaseUniversityRepository? = null,
    initialUniversityId: String? = null
) {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // ✨ 在外層創建 ViewModel，避免每次導航都重新創建
    // 這樣可以保持列表頁的數據狀態，避免返回時出現空白頁
    val listViewModel: UniversityListViewModel = viewModel(
        factory = UniversityListViewModelFactory(
            firebaseRepo = firebaseRepo ?: FirebaseUniversityRepository(
                FirebaseFirestore.getInstance(),
                context.applicationContext
            ),
            context = context.applicationContext
        )
    )
    
    // 🆕 如果有初始大學ID，自動導航到詳情頁
    LaunchedEffect(initialUniversityId) {
        if (initialUniversityId != null) {
            android.util.Log.d("UniversityScreen", "🎯 自動導航到大學詳情: $initialUniversityId")
            navController.navigate("university_detail/$initialUniversityId")
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = "university_list"
    ) {
        composable("university_list") {
            UniversityListScreen(
                firebaseRepo = firebaseRepo,
                onUniversityClick = { universityId ->
                    navController.navigate("university_detail/$universityId")
                },
                viewModel = listViewModel  // ✨ 傳入共享的 ViewModel
            )
        }
        
        composable(
            route = "university_detail/{universityId}",
            arguments = listOf(navArgument("universityId") { type = NavType.StringType })
        ) { backStackEntry ->
            val universityId = backStackEntry.arguments?.getString("universityId") ?: ""
            UniversityDetailScreen(
                universityId = universityId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

/**
 * 大學列表頁面
 * 整合自大學資料庫的完整功能（使用 Firebase）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityListScreen(
    firebaseRepo: FirebaseUniversityRepository? = null,
    onUniversityClick: (String) -> Unit,
    viewModel: UniversityListViewModel? = null  // ✨ 新增可選的 ViewModel 參數
) {
    // 🔧 使用 rememberSaveable 保存状态，避免页面切换时丢失
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOption by rememberSaveable { mutableStateOf(SortOption.QS_RANKING_ASC) }
    var isGeneratingRanking by rememberSaveable { mutableStateOf(false) }
    var showSearchBar by rememberSaveable { mutableStateOf(true) }
    
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    
    // 獲取 Context
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // ✨ 優先使用傳入的 ViewModel，否則創建新的
    // 這樣可以在導航時重用 ViewModel，避免數據丟失
    val actualViewModel: UniversityListViewModel = viewModel ?: viewModel(
        factory = UniversityListViewModelFactory(
            firebaseRepo = firebaseRepo ?: FirebaseUniversityRepository(
                FirebaseFirestore.getInstance(),
                context.applicationContext
            ),
            context = context.applicationContext
        )
    )
    
    // 從 ViewModel 獲取狀態
    val universities by actualViewModel.universities.collectAsState()
    val isLoading by actualViewModel.isLoading.collectAsState()
    val errorMessage by actualViewModel.errorMessage.collectAsState()
    
    // 🆕 從 ViewModel 獲取排名刷新狀態
    val isRefreshingRankings by actualViewModel.isRefreshingRankings.collectAsState()
    val refreshProgress by actualViewModel.refreshProgress.collectAsState()
    val refreshResultMessage by actualViewModel.refreshResultMessage.collectAsState()
    
    // 🆕 根據進度生成詳細狀態訊息
    val refreshStatusMessage = refreshProgress?.let { (current, total, status) ->
        status // 直接使用 Service 傳來的狀態訊息（如 "更新 國立台灣大學"）
    }
    
    // 🆕 記錄 Compose 組件初始化
    android.util.Log.d("UniversityListScreen", "========================================")
    android.util.Log.d("UniversityListScreen", "🖼️ UniversityListScreen @Composable 執行")
    android.util.Log.d("UniversityListScreen", "   當前狀態: universities.size=${universities.size}, isLoading=$isLoading")
    android.util.Log.d("UniversityListScreen", "   errorMessage: $errorMessage")
    android.util.Log.d("UniversityListScreen", "========================================")
    
    // 🆕 監聽大學列表變化
    LaunchedEffect(universities.size) {
        android.util.Log.d("UniversityListScreen", "📊 LaunchedEffect(universities.size) 觸發")
        android.util.Log.d("UniversityListScreen", "   UI 接收到大學列表: ${universities.size} 所")
        if (universities.isEmpty()) {
            android.util.Log.w("UniversityListScreen", "   ⚠️ 列表為空！")
        } else {
            android.util.Log.d("UniversityListScreen", "   前5所: ${universities.take(5).map { it.name }}")
        }
    }
    
    // 🆕 顯示刷新結果訊息
    refreshResultMessage?.let { message ->
        LaunchedEffect(message) {
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
            // 3秒後清除訊息
            kotlinx.coroutines.delay(3000)
            actualViewModel.clearRefreshResultMessage()
        }
    }
    
    // 大學資訊生成器（暫時禁用，因為不再有 UniversityDao）
    val infoGenerator: UniversityInfoGenerator? = null
    
    // 監聽滾動狀態來控制搜索欄顯示
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { firstVisibleItemIndex ->
                // 當滾動到第一個項目時顯示搜索欄，否則隱藏
                showSearchBar = firstVisibleItemIndex == 0
            }
    }
    
    // 當搜索查詢或排序選項改變時，更新列表
    LaunchedEffect(searchQuery, sortOption) {
        android.util.Log.d("UniversityListScreen", "🔄 LaunchedEffect 觸發: searchQuery='$searchQuery', sortOption=$sortOption")
        // 只在查詢或排序真正改變時才載入
        if (searchQuery != actualViewModel.currentQuery || sortOption != actualViewModel.currentSortOption) {
            actualViewModel.loadUniversities(
                query = searchQuery,
                sortOption = sortOption,
                forceRefresh = false,
                showLoading = true
            )
        }
    }
    
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.Color(0xFF61A2E7), // gradient_start
                        androidx.compose.ui.graphics.Color(0xFFFFFFFF)  // gradient_end
                    )
                )
            )
    ) {
        // 標題
        item {
            Text(
                text = "大學資料庫",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        // 動態搜索欄
        item {
            AnimatedVisibility(
                visible = showSearchBar,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut(),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("搜索大學") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = { /* 搜索邏輯由LaunchedEffect處理 */ }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        // 排序選項和刷新按鈕
        item {
            // 🆕 排名類型選擇器
            // 排名類型選擇器已移除，AI 現在一次性獲取所有排名系統（QS、THE、ARWU）
            var showRankingTypeDialog by remember { mutableStateOf(false) }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 第一行：排序类型选择（QS、THE、ARWU）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isQsSort = sortOption == SortOption.QS_RANKING_ASC || sortOption == SortOption.QS_RANKING_DESC
                    val isTheSort = sortOption == SortOption.THE_RANKING_ASC || sortOption == SortOption.THE_RANKING_DESC
                    val isArwuSort = sortOption == SortOption.ARWU_RANKING_ASC || sortOption == SortOption.ARWU_RANKING_DESC
                    
                    GlassButton(
                        text = "QS排名",
                        onClick = { 
                            sortOption = if (sortOption == SortOption.QS_RANKING_ASC) {
                                SortOption.QS_RANKING_DESC  // 切换为降序
                            } else {
                                SortOption.QS_RANKING_ASC  // 切换为升序
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = when {
                            sortOption == SortOption.QS_RANKING_ASC -> Icons.Default.ArrowUpward
                            sortOption == SortOption.QS_RANKING_DESC -> Icons.Default.ArrowDownward
                            else -> null
                        }
                    )
                    GlassButton(
                        text = "THE排名",
                        onClick = { 
                            sortOption = if (sortOption == SortOption.THE_RANKING_ASC) {
                                SortOption.THE_RANKING_DESC
                            } else {
                                SortOption.THE_RANKING_ASC
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = when {
                            sortOption == SortOption.THE_RANKING_ASC -> Icons.Default.ArrowUpward
                            sortOption == SortOption.THE_RANKING_DESC -> Icons.Default.ArrowDownward
                            else -> null
                        }
                    )
                    GlassButton(
                        text = "ARWU排名",
                        onClick = { 
                            sortOption = if (sortOption == SortOption.ARWU_RANKING_ASC) {
                                SortOption.ARWU_RANKING_DESC
                            } else {
                                SortOption.ARWU_RANKING_ASC
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = when {
                            sortOption == SortOption.ARWU_RANKING_ASC -> Icons.Default.ArrowUpward
                            sortOption == SortOption.ARWU_RANKING_DESC -> Icons.Default.ArrowDownward
                            else -> null
                        }
                    )
                }
                
                // 第二行：其他排序选项（名称、学费）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(
                        text = "名稱",
                        onClick = { 
                            sortOption = if (sortOption == SortOption.NAME_ASC) {
                                SortOption.NAME_DESC
                            } else {
                                SortOption.NAME_ASC
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = when {
                            sortOption == SortOption.NAME_ASC -> Icons.Default.ArrowUpward
                            sortOption == SortOption.NAME_DESC -> Icons.Default.ArrowDownward
                            else -> null
                        }
                    )
                    GlassButton(
                        text = "學費",
                        onClick = { 
                            sortOption = if (sortOption == SortOption.TUITION_ASC) {
                                SortOption.TUITION_DESC
                            } else {
                                SortOption.TUITION_ASC
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = when {
                            sortOption == SortOption.TUITION_ASC -> Icons.Default.ArrowUpward
                            sortOption == SortOption.TUITION_DESC -> Icons.Default.ArrowDownward
                            else -> null
                        }
                    )
                    // 占位按钮，保持布局一致
                    Box(modifier = Modifier.weight(1f))
                }
                
                // 第二行：刷新排名按鈕（AI 一次性獲取所有排名系統）
                Column(modifier = Modifier.fillMaxWidth()) {
                    GlassButton(
                        text = if (isRefreshingRankings) {
                            refreshProgress?.let { (current, total, status) ->
                                "刷新中 $current/$total - $status"
                            } ?: "🤖 正在請求 AI 獲取所有排名..."
                        } else {
                            "🚀 AI 刷新排名（QS、THE、ARWU）"
                        },
                        onClick = { 
                            android.util.Log.d("UniversityScreen", "🔵 AI 刷新按鈕被點擊")
                            android.util.Log.d("UniversityScreen", "   isRefreshingRankings = $isRefreshingRankings")
                            android.util.Log.d("UniversityScreen", "   universities.size = ${universities.size}")
                            
                            if (!isRefreshingRankings) {
                                android.util.Log.d("UniversityScreen", "   調用 actualViewModel.refreshRankingsBatch()")
                                actualViewModel.refreshRankingsBatch()
                            } else {
                                android.util.Log.d("UniversityScreen", "   ⚠️ 正在刷新中，忽略點擊")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = if (isRefreshingRankings) Icons.Default.Refresh else Icons.Default.Star,
                        enabled = !isRefreshingRankings && universities.isNotEmpty()
                    )
                    
                    // 🆕 實時進度顯示區域
                    if (isRefreshingRankings && refreshStatusMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 狀態圖標
                                val (icon, iconTint) = when {
                                    refreshStatusMessage.contains("請求") || refreshStatusMessage.contains("AI") -> 
                                        Icons.Default.Star to MaterialTheme.colorScheme.primary
                                    refreshStatusMessage.startsWith("更新") -> 
                                        Icons.Default.Refresh to MaterialTheme.colorScheme.tertiary
                                    refreshStatusMessage.startsWith("✓") -> 
                                        Icons.Default.Check to Color(0xFF4CAF50)
                                    else -> 
                                        Icons.Default.Info to MaterialTheme.colorScheme.onSurface
                                }
                                
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                // 狀態文字
                                Text(
                                    text = refreshStatusMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                // 進度百分比
                                refreshProgress?.let { (current, total, _) ->
                                    Text(
                                        text = "${(current * 100 / total)}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                
                // 刷新按鈕（暫時禁用，因為不再有 UniversityDao）
                if (false) {
                    GlassButton(
                        text = if (isGeneratingRanking) "刷新中..." else "刷新",
                        onClick = {
                            scope.launch {
                                try {
                                    isGeneratingRanking = true
                                    // 使用 ViewModel 刷新
                                    actualViewModel.refresh()
                                } catch (e: Exception) {
                                    // 錯誤已由 ViewModel 處理
                                } finally {
                                    isGeneratingRanking = false
                                }
                            }
                        },
                        enabled = !isGeneratingRanking,
                        modifier = Modifier.weight(1f),
                        icon = if (isGeneratingRanking) null else Icons.Default.Refresh
                    )
                }
            }
        }
        
        // 錯誤信息
        errorMessage?.let { error ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
        
        // 載入中指示器 - 只在AI生成時顯示
        if (isGeneratingRanking) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "AI生成排名中...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        
        // 大學列表（已由 ViewModel 過濾和排序）
        val filteredUniversities = universities
        
        // 🆕 記錄列表狀態
        android.util.Log.d("UniversityListScreen", "========================================")
        android.util.Log.d("UniversityListScreen", "🎯 準備渲染列表項目")
        android.util.Log.d("UniversityListScreen", "   filteredUniversities.size = ${filteredUniversities.size}")
        android.util.Log.d("UniversityListScreen", "   isLoading = $isLoading")
        android.util.Log.d("UniversityListScreen", "   errorMessage = $errorMessage")
        android.util.Log.d("UniversityListScreen", "========================================")
        
        // 檢查是否有大學數據
        if (filteredUniversities.isEmpty()) {
            android.util.Log.w("UniversityListScreen", "   ⚠️ 列表為空，顯示空狀態卡片")
            item {
                // 空數據狀態
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isLoading) "正在載入大學資料..." else "暫無大學資料",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isLoading) "首次啟動將自動刷新最新資料" else "請檢查網路連接或稍後再試",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            android.util.Log.d("UniversityListScreen", "   ✅ 列表不為空，開始渲染 ${filteredUniversities.size} 個項目")
            items(
                items = filteredUniversities,
                key = { university -> university.firebaseId ?: university.id }  // 🆕 添加唯一 key
            ) { university ->
                android.util.Log.d("UniversityListScreen", "   🎨 items() lambda 執行: ${university.name}")
                android.util.Log.d("UniversityListScreen", "      - firebaseId: ${university.firebaseId}")
                android.util.Log.d("UniversityListScreen", "      - id: ${university.id}")
                android.util.Log.d("UniversityListScreen", "      👉 即將調用 UniversityCard()")
                
                UniversityCard(
                    university = university,
                    sortOption = sortOption,  // 🆕 传入当前排序选项
                    onClick = { 
                        // 使用 Firebase 文檔 ID 導航到詳情頁
                        // Firebase 路徑：/uni/uni/{大學名稱}/{大學名稱}
                        // 所以 ID 就是大學名稱
                        val universityId = university.firebaseId ?: university.name
                        android.util.Log.d("UniversityListScreen", "🔍 點擊大學: ${university.name}")
                        android.util.Log.d("UniversityListScreen", "   Firebase ID: ${university.firebaseId}")
                        android.util.Log.d("UniversityListScreen", "   使用 ID: $universityId")
                        onUniversityClick(universityId)
                    }
                )
                
                android.util.Log.d("UniversityListScreen", "      ✅ UniversityCard() 調用完成")
            }
        }
    }
    
}

/**
 * 大學卡片
 */
@Composable
private fun UniversityCard(
    university: University,
    sortOption: SortOption,  // 🆕 添加排序选项参数
    onClick: () -> Unit
) {
    // 🆕 記錄卡片渲染
    android.util.Log.d("UniversityCard", "========================================")
    android.util.Log.d("UniversityCard", "🎨 UniversityCard @Composable 開始執行")
    android.util.Log.d("UniversityCard", "   大學名稱: ${university.name}")
    android.util.Log.d("UniversityCard", "   Firebase ID: ${university.firebaseId}")
    android.util.Log.d("UniversityCard", "   當前排序: $sortOption")
    android.util.Log.d("UniversityCard", "   onClick 參數: ${onClick != null}")
    android.util.Log.d("UniversityCard", "========================================")
    
    // 🎨 使用硬编码颜色确保可见性
    val darkTextColor = Color(0xFF000000)  // 黑色文字
    val mediumTextColor = Color(0xFF424242)  // 深灰色文字
    val iconColor = Color(0xFF424242)  // 深灰色图标
    
    android.util.Log.d("UniversityCard", "   📦 即將調用 GlassCard()")
    
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            android.util.Log.d("UniversityCard", "🔵 卡片被點擊: ${university.name}")
            onClick()
        }
    ) {
        android.util.Log.d("UniversityCard", "   📝 GlassCard 內容 lambda 執行")
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 大學名稱和排名
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 大學名稱（不可滾動，避免攔截點擊）
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = university.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF000000)  // 硬编码黑色，确保可见
                        ),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                
                // 🆕 根据当前排序方式显示对应的排名
                when (sortOption) {
                    // QS排名排序 - 显示QS排名（蓝色）
                    SortOption.QS_RANKING_ASC, 
                    SortOption.QS_RANKING_DESC,
                    SortOption.RANKING_ASC,  // 向后兼容
                    SortOption.RANKING_DESC -> {
                        university.qsRanking?.let { rank ->
                            Surface(
                                color = Color(0xFF1976D2),  // 蓝色
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "QS #$rank",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    
                    // THE排名排序 - 显示THE排名（橙色）
                    SortOption.THE_RANKING_ASC,
                    SortOption.THE_RANKING_DESC -> {
                        university.timesRanking?.let { rank ->
                            Surface(
                                color = Color(0xFFFF6B35),  // 橙色
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "THE #$rank",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    
                    // ARWU排名排序 - 显示ARWU排名（绿色）
                    SortOption.ARWU_RANKING_ASC,
                    SortOption.ARWU_RANKING_DESC -> {
                        university.arwuRanking?.let { rank ->
                            Surface(
                                color = Color(0xFF4CAF50),  // 绿色
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "ARWU #$rank",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    
                    // 其他排序方式 - 优先显示QS排名
                    else -> {
                        university.qsRanking?.let { rank ->
                            Surface(
                                color = Color(0xFF1976D2),  // 蓝色
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "QS #$rank",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 位置和地址
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF424242)  // 硬编码深灰色
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (university.address != null) {
                        "${university.city} - ${university.address}"
                    } else {
                        university.city
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF424242),  // 硬编码深灰色
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // 學費信息（顯示大學部和研究所）
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF424242)  // 硬编码深灰色
                )
                Spacer(modifier = Modifier.width(4.dp))
                val undergradTuition = university.undergraduateTuitionPerYear
                Text(
                    text = if (undergradTuition != null) {
                        "大學部: ${formatTuition(undergradTuition)}/年"
                    } else {
                        "學費: ${formatTuition(university.tuition)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF424242)  // 硬编码深灰色
                )
            }
            
            // 聯絡資訊（電話）
            university.phone?.let { phone ->
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = iconColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = mediumTextColor
                    )
                }
            }
            
            // 世界排名（QS、THE、ARWU）
            if (university.qsRanking != null || university.timesRanking != null || university.arwuRanking != null) {
                Spacer(modifier = Modifier.height(8.dp))
                
                // 排名标签区域 - 使用FlowRow自动换行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // QS排名
                    university.qsRanking?.let { qs ->
                        Surface(
                            color = androidx.compose.ui.graphics.Color(0xFF1976D2),  // 蓝色
                            shape = MaterialTheme.shapes.small,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = androidx.compose.ui.graphics.Color.White
                                )
                                Text(
                                    text = "QS #${qs}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    // THE排名
                    university.timesRanking?.let { the ->
                        Surface(
                            color = androidx.compose.ui.graphics.Color(0xFFFF6B35),  // 橙色
                            shape = MaterialTheme.shapes.small,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = androidx.compose.ui.graphics.Color.White
                                )
                                Text(
                                    text = "THE #${the}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    // ARWU排名
                    university.arwuRanking?.let { arwu ->
                        Surface(
                            color = androidx.compose.ui.graphics.Color(0xFF4CAF50),  // 绿色
                            shape = MaterialTheme.shapes.small,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = androidx.compose.ui.graphics.Color.White
                                )
                                Text(
                                    text = "ARWU #${arwu}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            
            // 圖片信息
            university.imageUrl?.let { imageUrl ->
                if (imageUrl.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "圖片: 已載入",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 大學資訊對話框
 */
@Composable
private fun UniversityInfoDialog(
    university: University?,
    info: String?,
    isLoading: Boolean,
    isRegenerating: Boolean = false,
    onDismiss: () -> Unit,
    onRegenerate: () -> Unit = {}
) {
    if (university != null) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // 標題 - 可滑動顯示
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        androidx.compose.foundation.text.BasicText(
                            text = university.name,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                        )
                    }
                    
                    // 大學基本信息
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = university.city,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "#${university.ranking}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    
                    // 學費信息
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "學費: ${formatTuition(university.tuition)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    // 日數信息
                    if (university.foundedYear != null || university.academicYears != null || 
                        university.semestersPerYear != null || university.graduationCredits != null ||
                        university.courseHours != null || university.internshipWeeks != null) {
                        
                        Text(
                            text = "日數信息",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Column(
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            university.foundedYear?.let { year ->
                                DayInfoRow(
                                    icon = Icons.Default.CalendarToday,
                                    label = "建校年份",
                                    value = "${year}年 (${2025 - year}年歷史)"
                                )
                            }
                            
                            university.academicYears?.let { years ->
                                DayInfoRow(
                                    icon = Icons.Default.School,
                                    label = "學制",
                                    value = "${years}年制"
                                )
                            }
                            
                            university.semestersPerYear?.let { semesters ->
                                DayInfoRow(
                                    icon = Icons.Default.Event,
                                    label = "學期制度",
                                    value = "${semesters}學期制"
                                )
                            }
                            
                            university.graduationCredits?.let { credits ->
                                DayInfoRow(
                                    icon = Icons.Default.Assignment,
                                    label = "畢業學分",
                                    value = "${credits}學分"
                                )
                            }
                            
                            university.courseHours?.let { hours ->
                                DayInfoRow(
                                    icon = Icons.Default.Schedule,
                                    label = "課程時數",
                                    value = "${hours}小時"
                                )
                            }
                            
                            university.internshipWeeks?.let { weeks ->
                                DayInfoRow(
                                    icon = Icons.Default.Work,
                                    label = "實習週數",
                                    value = "${weeks}週"
                                )
                            }
                        }
                        
                        // 分隔線
                        Divider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    
                    // 大學資訊內容
                    Text(
                        text = "大學資訊",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    if (isLoading || isRegenerating) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isRegenerating) "正在重新生成大學資訊..." else "正在生成大學資訊...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // 可滾動的大學資訊顯示
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp) // 限制最大高度
                                .padding(bottom = 16.dp)
                        ) {
                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.fillMaxSize()
                            ) {
                                item {
                                    Text(
                                        text = info ?: "無法獲取大學資訊",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    
                    // 按鈕區域
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 重新生成按鈕
                        GlassButton(
                            text = if (isRegenerating) "重新生成中..." else "重新生成",
                            onClick = onRegenerate,
                            enabled = !isLoading && !isRegenerating,
                            modifier = Modifier.weight(1f),
                            icon = if (!isRegenerating) Icons.Default.Refresh else null
                        )
                        
                        // 關閉按鈕
                        GlassButton(
                            text = "關閉",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Close
                        )
                    }
                }
            }
        }
    }
}

/**
 * 獲取排序比較器
 */
private fun getSortComparator(sortOption: SortOption): Comparator<University> {
    return when (sortOption) {
        SortOption.NAME_ASC -> compareBy { it.name }
        SortOption.NAME_DESC -> compareByDescending { it.name }
        
        // QS排名排序
        SortOption.QS_RANKING_ASC -> compareBy { it.qsRanking ?: Int.MAX_VALUE }
        SortOption.QS_RANKING_DESC -> compareByDescending { it.qsRanking ?: 0 }
        
        // THE排名排序
        SortOption.THE_RANKING_ASC -> compareBy { it.timesRanking ?: Int.MAX_VALUE }
        SortOption.THE_RANKING_DESC -> compareByDescending { it.timesRanking ?: 0 }
        
        // ARWU排名排序
        SortOption.ARWU_RANKING_ASC -> compareBy { it.arwuRanking ?: Int.MAX_VALUE }
        SortOption.ARWU_RANKING_DESC -> compareByDescending { it.arwuRanking ?: 0 }
        
        SortOption.TUITION_ASC -> compareBy { it.tuition }
        SortOption.TUITION_DESC -> compareByDescending { it.tuition }
        
        // 旧的排序选项（向后兼容）
        SortOption.RANKING_ASC -> compareBy { it.qsRanking ?: Int.MAX_VALUE }
        SortOption.RANKING_DESC -> compareByDescending { it.qsRanking ?: 0 }
        SortOption.EXTERNAL_RANK_ASC -> compareBy<University> { it.externalRank ?: Int.MAX_VALUE }
        SortOption.EXTERNAL_RANK_DESC -> compareByDescending<University> { it.externalRank ?: 0 }
        SortOption.EXTERNAL_SCORE_DESC -> compareByDescending<University> { it.externalScore ?: 0.0 }
    }
}

/**
 * 日數信息行組件
 */
@Composable
private fun DayInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 格式化學費 - 統一為港幣(HKD)，顯示到百位數
 */
private fun formatTuition(tuition: Int): String {
    return when {
        tuition >= 100000 -> "HK$ ${(tuition / 100) * 100}"
        tuition >= 10000 -> "HK$ ${(tuition / 100) * 100}"
        tuition >= 1000 -> "HK$ ${(tuition / 100) * 100}"
        else -> "HK$ ${tuition}"
    }
}
