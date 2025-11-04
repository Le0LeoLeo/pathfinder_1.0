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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.database.dao.UniversityDao
import com.youthcareerguide.core.data.network.RemoteRankingUpdater
import com.youthcareerguide.core.data.network.UniversityInfoGenerator
import com.youthcareerguide.core.ui.components.GlassCard
import com.youthcareerguide.core.ui.components.GlassButton
import kotlinx.coroutines.launch

/**
 * 大學功能主頁面
 * 整合自大學資料庫的完整功能
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityScreen(
    universityDao: UniversityDao? = null
) {
    // 强制使用浅色背景
    val lightBackground = androidx.compose.ui.graphics.Color(0xFFFAFAFA)
    val lightSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    val lightPrimary = androidx.compose.ui.graphics.Color(0xFF1976D2)
    var searchQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf(SortOption.RANKING_ASC) }
    var universities by remember { mutableStateOf<List<University>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isGeneratingRanking by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(true) }
    var selectedUniversity by remember { mutableStateOf<University?>(null) }
    var universityInfo by remember { mutableStateOf<String?>(null) }
    var isLoadingInfo by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var isRegenerating by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    
    // 如果有真實的DAO，使用真實數據
    val repository = remember(universityDao) {
        universityDao?.let { UniversityRepository(it) }
    }
    
    // 大學資訊生成器
    val infoGenerator = remember(universityDao) {
        // 使用DeepSeek API金鑰和數據庫DAO
        UniversityInfoGenerator("sk-ea13fc4a7efe4bb786a3fc0c28bae6ce", universityDao)
    }
    
    // 處理大學卡片點擊
    fun onUniversityClick(university: University) {
        selectedUniversity = university
        showInfoDialog = true
        isLoadingInfo = true
        universityInfo = null
        
        scope.launch {
            try {
                // 先檢查是否有保存的資訊
                val savedInfo = infoGenerator.getSavedUniversityInfo(university)
                if (savedInfo != null) {
                    universityInfo = savedInfo
                    isLoadingInfo = false
                } else {
                    // 如果沒有保存的資訊，則生成新的詳細資訊
                    val info = infoGenerator.generateDetailedUniversityInfo(university, saveToDatabase = true)
                    universityInfo = info
                }
            } catch (e: Exception) {
                universityInfo = "無法獲取大學資訊，請稍後再試。"
            } finally {
                isLoadingInfo = false
            }
        }
    }
    
    // 重新生成大學資訊
    fun regenerateUniversityInfo() {
        selectedUniversity?.let { university ->
            isRegenerating = true
            scope.launch {
            try {
                val info = infoGenerator.generateDetailedUniversityInfo(university, saveToDatabase = true)
                universityInfo = info
                } catch (e: Exception) {
                    universityInfo = "重新生成大學資訊時發生錯誤，請稍後再試。"
                } finally {
                    isRegenerating = false
                }
            }
        }
    }
    
    // 監聽滾動狀態來控制搜索欄顯示
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .collect { firstVisibleItemIndex ->
                // 當滾動到第一個項目時顯示搜索欄，否則隱藏
                showSearchBar = firstVisibleItemIndex == 0
            }
    }
    
    // 確保協程正確處理
    DisposableEffect(Unit) {
        onDispose {
            // 清理資源
        }
    }
    
    // 使用真實數據庫或模擬數據
    LaunchedEffect(repository, searchQuery, sortOption) {
        if (repository != null) {
            try {
                // 只在搜索時顯示載入，初始載入不顯示
                if (searchQuery.isNotEmpty()) {
                    isLoading = true
                }
                errorMessage = null
                val query = if (searchQuery.trim().isEmpty()) "" else searchQuery
                repository.search(query, sortOption).collect { 
                    universities = it
                }
            } catch (e: Exception) {
                errorMessage = e.message
            } finally {
                isLoading = false
            }
        } else {
            // 如果沒有數據庫，顯示空列表
            universities = emptyList()
            isLoading = false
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
                color = lightOnSurface,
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 排序選項
                GlassButton(
                    text = "名稱",
                    onClick = { sortOption = SortOption.NAME_ASC },
                    modifier = Modifier.weight(1f),
                    icon = if (sortOption == SortOption.NAME_ASC) Icons.Default.Check else null
                )
                GlassButton(
                    text = "排名",
                    onClick = { sortOption = SortOption.RANKING_ASC },
                    modifier = Modifier.weight(1f),
                    icon = if (sortOption == SortOption.RANKING_ASC) Icons.Default.Check else null
                )
                GlassButton(
                    text = "學費",
                    onClick = { sortOption = SortOption.TUITION_ASC },
                    modifier = Modifier.weight(1f),
                    icon = if (sortOption == SortOption.TUITION_ASC) Icons.Default.Check else null
                )
                
                // 刷新按鈕
                if (universityDao != null) {
                    GlassButton(
                        text = if (isGeneratingRanking) "刷新中..." else "刷新",
                        onClick = {
                            scope.launch {
                                try {
                                    isGeneratingRanking = true
                                    errorMessage = null
                                    val updater = RemoteRankingUpdater(universityDao)
                                    val count = updater.refreshAll()
                                    // 重新載入數據
                                    val query = if (searchQuery.trim().isEmpty()) "" else searchQuery
                                    repository?.search(query, sortOption)?.collect { 
                                        universities = it
                                    }
                                } catch (e: Exception) {
                                    errorMessage = e.message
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
        
        // 大學列表
        val filteredUniversities = if (repository != null) {
            universities // 真實數據庫已經過濾
        } else {
            // 如果搜索框為空，顯示所有大學；否則進行過濾
            if (searchQuery.trim().isEmpty()) {
                universities.sortedWith(getSortComparator(sortOption))
            } else {
                universities.filter { university ->
                    university.name.contains(searchQuery, ignoreCase = true) ||
                    university.city.contains(searchQuery, ignoreCase = true)
                }.sortedWith(getSortComparator(sortOption))
            }
        }
        
        // 檢查是否有大學數據
        if (filteredUniversities.isEmpty()) {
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
                            text = if (repository != null) "正在載入大學資料..." else "暫無大學資料",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (repository != null) "首次啟動將自動刷新最新資料" else "請檢查網路連接或稍後再試",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredUniversities) { university ->
                UniversityCard(
                    university = university,
                    onClick = { onUniversityClick(university) }
                )
            }
        }
    }
    
    // 大學資訊對話框
    if (showInfoDialog) {
        UniversityInfoDialog(
            university = selectedUniversity,
            info = universityInfo,
            isLoading = isLoadingInfo,
            isRegenerating = isRegenerating,
            onDismiss = { 
                showInfoDialog = false
                selectedUniversity = null
                universityInfo = null
            },
            onRegenerate = { regenerateUniversityInfo() }
        )
    }
}

/**
 * 大學卡片
 */
@Composable
private fun UniversityCard(
    university: University,
    onClick: () -> Unit
) {
    val lightSurface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)
    val lightPrimary = androidx.compose.ui.graphics.Color(0xFF1976D2)
    
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 大學名稱和排名
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 可滑動的大學名稱
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    androidx.compose.foundation.text.BasicText(
                        text = university.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = lightOnSurface
                        ),
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                    )
                }
                Surface(
                    color = lightPrimary,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "#${university.ranking}",
                        style = MaterialTheme.typography.labelMedium,
                        color = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 位置
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = lightOnSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = university.city,
                    style = MaterialTheme.typography.bodyMedium,
                    color = lightOnSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 學費信息
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = lightOnSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "學費: ${formatTuition(university.tuition)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = lightOnSurfaceVariant
                )
            }
            
            // 外部排名信息
            university.externalRank?.let { externalRank ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "外部排名: #${externalRank}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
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
        SortOption.RANKING_ASC -> compareBy { it.ranking }
        SortOption.RANKING_DESC -> compareByDescending { it.ranking }
        SortOption.TUITION_ASC -> compareBy { it.tuition }
        SortOption.TUITION_DESC -> compareByDescending { it.tuition }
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
