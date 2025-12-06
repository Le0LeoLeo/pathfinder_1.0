package com.youthcareerguide.feature.university

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import kotlinx.coroutines.delay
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
import com.youthcareerguide.feature.university.AiRecommendationState

// ═══════════════════════════════════════════════════════════════════════════════
// 🎬 動畫擴展函數 & 組件
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * 🔘 彈性點擊效果 Modifier
 * 
 * 為任何組件添加物理回饋感的點擊效果：
 * - 按住時：卡片縮小至 95%
 * - 放開時：彈性回彈至 100%（使用 Spring 動畫）
 * 
 * @param enabled 是否啟用效果
 * @param shrinkScale 按下時的縮放比例（預設 0.95）
 * @param onClick 點擊回調
 */
@Composable
fun Modifier.bounceClick(
    enabled: Boolean = true,
    shrinkScale: Float = 0.95f,
    onClick: () -> Unit
): Modifier {
    // 創建交互源來監聽按壓狀態
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    // 使用 Spring 動畫實現彈性縮放效果
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) shrinkScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,  // 中等彈性
            stiffness = Spring.StiffnessMedium               // 中等剛度
        ),
        label = "bounceScale"
    )
    
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material.ripple.rememberRipple(
                bounded = true,
                color = Color(0xFF1976D2).copy(alpha = 0.3f)
            ),
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * 🌊 瀑布流進場動畫包裝器
 * 
 * 為列表項目提供依序滑入的動畫效果：
 * - Fade In（淡入）+ Slide Up（由下往上滑動 50dp）
 * - 每個項目之間有 50ms 的延遲
 * 
 * @param index 項目在列表中的索引
 * @param staggerDelayMs 每個項目之間的延遲毫秒數
 * @param durationMs 動畫持續時間
 * @param slideDistance 滑動距離（dp）
 * @param content 內容
 */
@Composable
fun StaggeredAnimatedItem(
    index: Int,
    staggerDelayMs: Int = 50,
    durationMs: Int = 400,
    slideDistance: Float = 50f,
    content: @Composable () -> Unit
) {
    // 控制動畫是否已觸發
    var isVisible by remember { mutableStateOf(false) }
    
    // 透明度動畫
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = durationMs,
            delayMillis = index * staggerDelayMs,
            easing = FastOutSlowInEasing
        ),
        label = "staggerAlpha"
    )
    
    // 位移動畫（從下往上）
    val offsetY by animateFloatAsState(
        targetValue = if (isVisible) 0f else slideDistance,
        animationSpec = tween(
            durationMillis = durationMs,
            delayMillis = index * staggerDelayMs,
            easing = FastOutSlowInEasing
        ),
        label = "staggerOffsetY"
    )
    
    // 組件進入 Composition 時觸發動畫
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    Box(
        modifier = Modifier
            .graphicsLayer {
                this.alpha = alpha
                translationY = offsetY
            }
    ) {
        content()
    }
}

/**
 * 🎯 優化版瀑布流動畫（基於可見性）
 * 
 * 只有當項目進入可視區域時才觸發動畫，
 * 避免大量列表項目同時計算動畫造成性能問題。
 * 
 * @param key 用於識別項目的唯一鍵
 * @param staggerDelayMs 延遲基數
 * @param content 內容
 */
@Composable
fun LazyItemAnimatedVisibility(
    key: Any,
    staggerDelayMs: Int = 30,
    content: @Composable () -> Unit
) {
    // 使用 key 作為觸發器，確保每個項目只動畫一次
    var hasAnimated by remember(key) { mutableStateOf(false) }
    
    val alpha by animateFloatAsState(
        targetValue = if (hasAnimated) 1f else 0f,
        animationSpec = tween(
            durationMillis = 350,
            easing = FastOutSlowInEasing
        ),
        label = "lazyItemAlpha"
    )
    
    val offsetY by animateFloatAsState(
        targetValue = if (hasAnimated) 0f else 40f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "lazyItemOffsetY"
    )
    
    LaunchedEffect(key) {
        delay(staggerDelayMs.toLong())
        hasAnimated = true
    }
    
    Box(
        modifier = Modifier
            .graphicsLayer {
                this.alpha = alpha
                translationY = offsetY
            }
    ) {
        content()
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 🏠 主頁面組件
// ═══════════════════════════════════════════════════════════════════════════════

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
    val aiRecommendationState by actualViewModel.aiRecommendationState.collectAsState()
    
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
            // 使用更長的顯示時間，特別是對於錯誤信息
            val duration = if (message.contains("❌") || message.contains("⚠️")) {
                android.widget.Toast.LENGTH_LONG
            } else {
                android.widget.Toast.LENGTH_SHORT
            }
            android.widget.Toast.makeText(context, message, duration).show()
            // 錯誤信息保留更長時間
            val delayTime = if (message.contains("❌") || message.contains("⚠️")) {
                5000L
            } else {
                3000L
            }
            kotlinx.coroutines.delay(delayTime)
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
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp)
    ) {
        // 標題 - 與首頁統一樣式
        item {
            Text(
                text = "大學資料庫",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = Color(0xFF1E3A5F), // APEX Primary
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
                    GlassButton(
                        text = "推薦值",
                        onClick = { 
                            sortOption = if (sortOption == SortOption.RECOMMENDATION_SCORE_ASC) {
                                SortOption.RECOMMENDATION_SCORE_DESC
                            } else {
                                SortOption.RECOMMENDATION_SCORE_ASC
                            }
                        },
                        modifier = Modifier.weight(1f),
                        icon = when {
                            sortOption == SortOption.RECOMMENDATION_SCORE_ASC -> Icons.Default.ArrowUpward
                            sortOption == SortOption.RECOMMENDATION_SCORE_DESC -> Icons.Default.ArrowDownward
                            else -> null
                        }
                    )
                }
                
                // 第三行：AI 排序與文心 Flash 重新計算
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(
                        text = if (sortOption == SortOption.AI_RECOMMENDED) "AI排序 (啟用)" else "AI排序",
                        onClick = { 
                            sortOption = SortOption.AI_RECOMMENDED
                            actualViewModel.triggerFlashRecommendation(forceRefresh = false)
                        },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.AutoAwesome,
                        enabled = aiRecommendationState !is AiRecommendationState.Loading
                    )
                    GlassButton(
                        text = when (aiRecommendationState) {
                            AiRecommendationState.Loading -> "Flash計算中..."
                            is AiRecommendationState.Success -> "Flash已更新"
                            else -> "Flash刷新"
                        },
                        onClick = { 
                            sortOption = SortOption.AI_RECOMMENDED
                            actualViewModel.triggerFlashRecommendation(forceRefresh = true)
                        },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.FlashOn,
                        enabled = aiRecommendationState !is AiRecommendationState.Loading
                    )
                }
                
                AnimatedVisibility(
                    visible = aiRecommendationState !is AiRecommendationState.Idle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val icon: ImageVector
                    val containerColor: Color
                    val contentColor: Color
                    val message: String
                    when (aiRecommendationState) {
                        AiRecommendationState.Loading -> {
                            icon = Icons.Default.Refresh
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                            contentColor = MaterialTheme.colorScheme.primary
                            message = "文心 Flash 正在根據你的資料重新排序..."
                        }
                        is AiRecommendationState.Success -> {
                            val state = aiRecommendationState as AiRecommendationState.Success
                            icon = Icons.Default.Check
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            message = "已完成 Flash 推薦：${state.count} 所大學，結果已保存"
                        }
                        is AiRecommendationState.Error -> {
                            icon = Icons.Default.Error
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                            contentColor = MaterialTheme.colorScheme.error
                            message = (aiRecommendationState as AiRecommendationState.Error).message
                        }
                        else -> {
                            icon = Icons.Default.Info
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            message = ""
                        }
                    }
                    
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        color = containerColor,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message,
                                color = contentColor,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (aiRecommendationState is AiRecommendationState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = contentColor
                                )
                            }
                        }
                    }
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
                    
                    // 🆕 實時進度顯示區域（刷新中或顯示錯誤信息）
                    if ((isRefreshingRankings && refreshStatusMessage != null) || 
                        (!isRefreshingRankings && refreshResultMessage != null && 
                         (refreshResultMessage!!.contains("❌") || refreshResultMessage!!.contains("⚠️")))) {
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // 如果是錯誤信息，使用不同的顏色
                        val isError = refreshResultMessage?.contains("❌") == true || 
                                     refreshResultMessage?.contains("⚠️") == true
                        val displayMessage = if (isError && !isRefreshingRankings) {
                            refreshResultMessage!!
                        } else {
                            refreshStatusMessage ?: ""
                        }
                        
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isError) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            },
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
                                    isError -> 
                                        Icons.Default.Error to MaterialTheme.colorScheme.error
                                    displayMessage.contains("請求") || displayMessage.contains("AI") -> 
                                        Icons.Default.Star to MaterialTheme.colorScheme.primary
                                    displayMessage.startsWith("更新") -> 
                                        Icons.Default.Refresh to MaterialTheme.colorScheme.tertiary
                                    displayMessage.startsWith("✓") -> 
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
                                
                                // 狀態文字（錯誤信息可以顯示多行）
                                Text(
                                    text = displayMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isError) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    },
                                    maxLines = if (isError) 3 else 1,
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
            
            // 🎬 使用 itemsIndexed 來獲取索引，實現瀑布流動畫
            itemsIndexed(
                items = filteredUniversities,
                key = { _, university -> university.firebaseId ?: university.id }  // 🆕 添加唯一 key
            ) { index, university ->
                android.util.Log.d("UniversityListScreen", "   🎨 items() lambda 執行: ${university.name}")
                android.util.Log.d("UniversityListScreen", "      - firebaseId: ${university.firebaseId}")
                android.util.Log.d("UniversityListScreen", "      - id: ${university.id}")
                android.util.Log.d("UniversityListScreen", "      👉 即將調用 UniversityCard()")
                
                // 🌊 瀑布流進場動畫包裝
                // 使用基於可見性的動畫，只在項目首次進入視圖時觸發
                LazyItemAnimatedVisibility(
                    key = university.firebaseId ?: university.id,
                    staggerDelayMs = (index % 10) * 30  // 限制最大延遲，避免滾動時等待過久
                ) {
                    UniversityCard(
                        university = university,
                        sortOption = sortOption,  // 🆕 传入当前排序选项
                        viewModel = actualViewModel,  // 🆕 传入ViewModel以获取推荐值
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
                }  // 🎬 LazyItemAnimatedVisibility 結束
                
                android.util.Log.d("UniversityListScreen", "      ✅ UniversityCard() 調用完成")
            }
        }
    }
    
}

/**
 * 大學卡片 - 重構版 v2
 * 
 * 優化點：
 * 1. ✅ 消除排名重複顯示 - 當前排序的排名只在標題旁顯示，底部不再重複
 * 2. ✅ 使用 FlowRow 防止標籤溢出（自動換行）
 * 3. ✅ 視覺層級優化 - 主要排名實心高亮，次要排名描邊樣式
 * 4. ✅ 整合城市與學費到同一行（用 • 分隔）
 * 5. 🆕 當主要排名無數據時，自動降級顯示可用的最佳排名
 * 6. 🆕 添加動畫過渡效果
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UniversityCard(
    university: University,
    sortOption: SortOption,
    viewModel: UniversityListViewModel? = null,
    onClick: () -> Unit
) {
    // 🎨 顏色定義 - APEX 設計系統
    val darkTextColor = Color(0xFF1A1A1A)
    val mediumTextColor = Color(0xFF5F6368)
    
    // 排名顏色配置（語義化）
    val qsColor = Color(0xFF1976D2)       // 藍色 - QS 世界大學排名
    val theColor = Color(0xFFFF6B35)      // 橙色 - THE 泰晤士高等教育
    val arwuColor = Color(0xFF4CAF50)     // 綠色 - ARWU 上海交大排名
    val recommendColor = Color(0xFF9C27B0) // 紫色 - AI 推薦值
    
    // 🔍 判斷當前排序類型
    val currentRankType = when (sortOption) {
        SortOption.QS_RANKING_ASC, SortOption.QS_RANKING_DESC,
        SortOption.RANKING_ASC, SortOption.RANKING_DESC -> RankType.QS
        SortOption.THE_RANKING_ASC, SortOption.THE_RANKING_DESC -> RankType.THE
        SortOption.ARWU_RANKING_ASC, SortOption.ARWU_RANKING_DESC -> RankType.ARWU
        SortOption.RECOMMENDATION_SCORE_ASC, SortOption.RECOMMENDATION_SCORE_DESC,
        SortOption.AI_RECOMMENDED -> RankType.RECOMMENDATION
        else -> RankType.QS // 預設使用 QS
    }
    
    // 🏆 獲取主要排名值（帶降級邏輯，支持整數排名和小數推薦分數）
    val primaryRankInfo: Triple<String, Number, Color>? = when (currentRankType) {
        RankType.QS -> university.qsRanking?.let { Triple("QS", it, qsColor) }
        RankType.THE -> university.timesRanking?.let { Triple("THE", it, theColor) }
        RankType.ARWU -> university.arwuRanking?.let { Triple("ARWU", it, arwuColor) }
        RankType.RECOMMENDATION -> viewModel?.getRecommendationScore(university)?.let { score ->
            Triple("推薦", score as Number, recommendColor) 
        }
    } ?: run {
        // 降級邏輯：如果當前排序類型無數據，顯示第一個可用的排名
        university.qsRanking?.let { Triple("QS", it, qsColor) }
            ?: university.timesRanking?.let { Triple("THE", it, theColor) }
            ?: university.arwuRanking?.let { Triple("ARWU", it, arwuColor) }
    }
    
    // 🔘 使用 bounceClick 包裝整個卡片，提供彈性點擊回饋
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(
                enabled = true,
                shrinkScale = 0.97f,  // 輕微縮放，不會太誇張
                onClick = onClick
            )
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = null  // 🔑 禁用 GlassCard 內部的點擊，由外層 bounceClick 處理
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            // ═══════════════════════════════════════════
            // 第一行：大學名稱 + 主要排名標籤
            // ═══════════════════════════════════════════
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 大學名稱（自動省略過長文字）
                Text(
                    text = university.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.15.sp
                    ),
                    color = darkTextColor,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // 主要排名標籤（實心高亮）
                primaryRankInfo?.let { (label, rank, color) ->
                    PrimaryRankChip(
                        label = label,
                        rank = rank,
                        color = color
                    )
                }
            }
            
            // ═══════════════════════════════════════════
            // 第二行：📍 城市 • 💰 學費（整合顯示）
            // ═══════════════════════════════════════════
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = mediumTextColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                
                // 位置資訊
                val locationText = buildString {
                    append(university.city)
                    university.address?.takeIf { it.isNotBlank() }?.let {
                        append(" · ")
                        append(it)
                    }
                }
                
                // 學費資訊（優先顯示本科學費）
                val tuitionText = university.undergraduateTuitionPerYear?.let {
                    formatTuition(it) + "/年"
                } ?: formatTuition(university.tuition)
                
                Text(
                    text = "$locationText  •  $tuitionText",
                    style = MaterialTheme.typography.bodySmall,
                    color = mediumTextColor,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            
            // ═══════════════════════════════════════════
            // 第三行：次要排名標籤（FlowRow 自動換行）
            // 🔑 核心邏輯：只顯示「非當前排序」的排名
            // ═══════════════════════════════════════════
            val secondaryRanks = buildList {
                // QS 排名（如果不是當前排序且有數據）
                if (currentRankType != RankType.QS && primaryRankInfo?.first != "QS") {
                    university.qsRanking?.let { add(Triple("QS", it, qsColor)) }
                }
                // THE 排名
                if (currentRankType != RankType.THE && primaryRankInfo?.first != "THE") {
                    university.timesRanking?.let { add(Triple("THE", it, theColor)) }
                }
                // ARWU 排名
                if (currentRankType != RankType.ARWU && primaryRankInfo?.first != "ARWU") {
                    university.arwuRanking?.let { add(Triple("ARWU", it, arwuColor)) }
                }
                // 推薦值（如果不是當前排序且有值）
                if (currentRankType != RankType.RECOMMENDATION) {
                    viewModel?.getRecommendationScore(university)?.let { score ->
                        add(Triple("推薦", score as Number, recommendColor)) 
                    }
                }
            }
            
            // 只在有次要排名時顯示
            if (secondaryRanks.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    secondaryRanks.forEach { (label, rank, color) ->
                        SecondaryRankChip(
                            label = label,
                            rank = rank,
                            color = color
                        )
                    }
                }
            }
            }  // Column 結束
        }  // GlassCard 結束
    }  // Box (bounceClick) 結束
}

/**
 * 排名類型枚舉
 */
private enum class RankType {
    QS, THE, ARWU, RECOMMENDATION
}

/**
 * 主要排名標籤（實心高亮樣式，支持小數分數）
 */
@Composable
private fun PrimaryRankChip(
    label: String,
    rank: Number,
    color: Color
) {
    Surface(
        color = color,
        shape = RoundedCornerShape(6.dp),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = Color.White
            )
            Text(
                text = formatRankDisplay(label, rank),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

/**
 * 次要排名標籤（描邊樣式）
 */
@Composable
private fun SecondaryRankChip(
    label: String,
    rank: Number,
    color: Color
) {
    Surface(
        color = color.copy(alpha = 0.08f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = formatRankDisplay(label, rank),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

/**
 * 格式化排名顯示（支持整數排名和小數推薦分數）
 */
private fun formatRankDisplay(label: String, rank: Number): String {
    return when {
        label == "推薦" -> {
            // 推薦分數：如果是整數顯示整數，否則顯示一位小數
            val score = rank.toDouble()
            if (score % 1.0 == 0.0) {
                "$label ${score.toInt()}"
            } else {
                "$label ${String.format("%.1f", score)}"
            }
        }
        else -> {
            // 其他排名：顯示整數
            "$label #${rank.toInt()}"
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
        
        // AI推薦排序（使用QS排名作為基礎）
        SortOption.AI_RECOMMENDED -> compareBy { it.qsRanking ?: Int.MAX_VALUE }
        
        // 推荐值排序（实际排序在ViewModel层处理，这里使用QS排名作为占位符）
        SortOption.RECOMMENDATION_SCORE_ASC -> compareBy { it.qsRanking ?: Int.MAX_VALUE }
        SortOption.RECOMMENDATION_SCORE_DESC -> compareByDescending { it.qsRanking ?: 0 }
        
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
