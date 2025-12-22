package com.youthcareerguide.feature.university

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import coil.request.CachePolicy
import android.util.Log
import com.youthcareerguide.core.data.firebase.model.*
import com.youthcareerguide.core.ui.components.GlassCard
import com.youthcareerguide.core.ui.theme.*

/**
 * 大學詳�??�面
 * 
 * 顯示完整?�大學�?訊�?
 * - ?�本資�?（�?稱、�??�、聯絡方式�?
 * - 統�?資�?（學?�數?�學費�?
 * - 學�??�表
 * - ?�學要�?
 * - ?��?設施
 * - ?�?�新?? * 
 * @param universityId 大學 ID
 * @param onNavigateBack 返�??�調
 * @param viewModel ViewModel
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityDetailScreen(
    universityId: String,
    onNavigateBack: () -> Unit,
    viewModel: UniversityDetailViewModel = hiltViewModel()
) {
    // 載入資�?
    LaunchedEffect(universityId) {
        viewModel.loadUniversityDetail(universityId)
    }
    
    val uiState by viewModel.uiState.collectAsState()
    val university by viewModel.university.collectAsState()
    val departments by viewModel.departments.collectAsState()
    val admissions by viewModel.admissions.collectAsState()
    val facilities by viewModel.facilities.collectAsState()
    val news by viewModel.news.collectAsState()
    val aiAdmissionInfo by viewModel.aiAdmissionInfo.collectAsState()
    val isLoadingAIInfo by viewModel.isLoadingAIInfo.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = university?.name ?: "大學詳�?",
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返�?")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {
            when (uiState) {
                is UniversityDetailUiState.Loading -> {
                    LoadingView()
                }
                is UniversityDetailUiState.Success -> {
                    university?.let { uni ->
                        UniversityDetailContent(
                            universityId = universityId,
                            university = uni,
                            departments = departments,
                            admissions = admissions,
                            aiAdmissionInfo = aiAdmissionInfo,
                            isLoadingAIInfo = isLoadingAIInfo,
                            viewModel = viewModel
                        )
                    }
                }
                is UniversityDetailUiState.Error -> {
                    ErrorView(
                        message = (uiState as UniversityDetailUiState.Error).message,
                        onRetry = { viewModel.retry(universityId) }
                    )
                }
            }
        }
    }
}

/**
 * 大學詳�??�容
 */
@Composable
private fun UniversityDetailContent(
    universityId: String,
    university: FirebaseUniversity,
    departments: List<FirebaseDepartment>,
    admissions: List<FirebaseAdmission>,
    aiAdmissionInfo: com.youthcareerguide.core.data.service.AdmissionInfoResponse?,
    isLoadingAIInfo: Boolean,
    viewModel: UniversityDetailViewModel
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("概覽", "學科", "入學")
    
    Column(modifier = Modifier.fillMaxSize()) {
        // Tab選項卡
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = Color.Black
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { 
                        Text(
                            title,
                            color = if (selectedTab == index) Color.Black else Color.Gray
                        ) 
                    }
                )
            }
        }
        
        // 内容区域
        when (selectedTab) {
            0 -> OverviewTab(university)
            1 -> DepartmentsTab(
                departments = departments,
                universityId = universityId,
                universityName = university.name,
                viewModel = viewModel
            )
            2 -> AdmissionsTab(
                admissions = admissions,
                aiAdmissionInfo = aiAdmissionInfo,
                isLoadingAIInfo = isLoadingAIInfo,
                universityName = university.name,
                onFetchAIInfo = { viewModel.fetchAIAdmissionInfo(universityId, it) }
            )
        }
    }
}

// ==================== 概覽?��? ====================

@Composable
private fun OverviewTab(university: FirebaseUniversity) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 大學圖片卡片
        item {
            university.images?.let { images ->
                val imageUrl = sanitizeImageUrl(images.campus?.firstOrNull() ?: images.logo ?: images.thumbnail)
                val context = LocalContext.current
                val request = remember(imageUrl) {
                    imageUrl?.let {
                        ImageRequest.Builder(context)
                            .data(it)
                            .crossfade(true)
                            .allowHardware(false)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .networkCachePolicy(CachePolicy.ENABLED)
                            .build()
                    }
                }
                
                // 調試日誌
                LaunchedEffect(imageUrl) {
                    Log.d("UniversityDetail", "圖片URL: $imageUrl")
                    Log.d("UniversityDetail", "大學名稱: ${university.name}")
                    Log.d("UniversityDetail", "Images對象: campus=${images.campus}, logo=${images.logo}, thumbnail=${images.thumbnail}")
                }
                
                if (!imageUrl.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        SubcomposeAsyncImage(
                            model = request ?: imageUrl,
                            contentDescription = "${university.name} 校園圖片",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        ) {
                            val state = painter.state
                            when (state) {
                                is AsyncImagePainter.State.Loading -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = "載入中",
                                            modifier = Modifier.size(48.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                is AsyncImagePainter.State.Error -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.errorContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = "圖片載入失敗",
                                                modifier = Modifier.size(48.dp),
                                                tint = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "圖片無法載入",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    SubcomposeAsyncImageContent()
                                }
                            }
                        }
                    }
                } else {
                    // 如果沒有圖片，顯示占位符卡片
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = "無圖片",
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "暫無圖片",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            } ?: run {
                // 如果 images 為 null，也顯示占位符
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "無圖片",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "暫無圖片",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
        
        // 基本資料卡片
        item {
            InfoCard(
                title = "基本資料",
                icon = Icons.Default.Info
            ) {
                InfoRow("中文名稱", university.name)
                university.nameEn?.let { InfoRow("英文名稱", it) }
                InfoRow("類型", university.type)
                university.founded?.let { InfoRow("創校年份", it.toString()) }
                InfoRow("城市", university.city)
                university.district?.let { InfoRow("區域", it) }
                university.address?.let { InfoRow("地址", it) }
                university.website?.let { InfoRow("網站", it) }
            }
        }
        
        // 排名資料卡片
        item {
            university.ranking?.let { ranking ->
                InfoCard(
                    title = "排名資料",
                    icon = Icons.Default.Star
                ) {
                    ranking.domestic?.let { InfoRow("國內排名", "#$it") }
                    ranking.qs?.let { InfoRow("QS 世界排名", "#$it") }
                    ranking.timesHigherEd?.let { InfoRow("泰晤士排名", "#$it") }
                    ranking.lastUpdated?.let { InfoRow("更新日期", it.toString()) }
                }
            }
        }
        
        // 聯絡資料卡片
        item {
            university.contact?.let { contact ->
                InfoCard(
                    title = "聯絡資料",
                    icon = Icons.Default.Phone
                ) {
                    contact.phone?.let { InfoRow("電話", it) }
                    contact.email?.let { InfoRow("電子郵件", it) }
                    contact.fax?.let { InfoRow("傳真", it) }
                }
            }
        }
        
        // 統計資料卡片
        item {
            university.statistics?.let { stats ->
                InfoCard(
                    title = "統計資料",
                    icon = Icons.Default.Analytics
                ) {
                    stats.totalStudents?.let { InfoRow("總學生數", formatNumber(it)) }
                    stats.undergraduateStudents?.let { InfoRow("大學部學生", formatNumber(it)) }
                    stats.graduateStudents?.let { InfoRow("研究生", formatNumber(it)) }
                    stats.internationalStudents?.let { InfoRow("國際學生", formatNumber(it)) }
                    stats.facultyCount?.let { InfoRow("教職員數", formatNumber(it)) }
                }
            }
        }
        
        // 學費資料卡片
        item {
            university.tuition?.let { tuition ->
                InfoCard(
                    title = "學費資料",
                    icon = Icons.Default.AttachMoney
                ) {
                    tuition.undergraduate?.let { undergrad ->
                        Text(
                            text = "大學部",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        InfoRow("每學期", "${formatNumber(undergrad.getPerSemesterInt())} ${undergrad.currency}")
                        InfoRow("每學年", "${formatNumber(undergrad.getPerYearInt())} ${undergrad.currency}")
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    tuition.graduate?.let { grad ->
                        Text(
                            text = "研究所",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        InfoRow("每學期", "${formatNumber(grad.getPerSemesterInt())} ${grad.currency}")
                        InfoRow("每學年", "${formatNumber(grad.getPerYearInt())} ${grad.currency}")
                    }
                }
            }
        }
    }
}

// ==================== 學科頁面 ====================

@Composable
private fun DepartmentsTab(
    departments: List<FirebaseDepartment>,
    universityId: String,
    universityName: String,
    viewModel: UniversityDetailViewModel
) {
    val aiDepartmentAdvantages by viewModel.aiDepartmentAdvantages.collectAsState()
    val isLoadingDepartmentAI by viewModel.isLoadingDepartmentAI.collectAsState()
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI智能分析學科優勢按鈕
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                onClick = if (!isLoadingDepartmentAI) { { viewModel.fetchDepartmentAdvantages(universityId, universityName) } } else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI智能分析學科優勢",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "使用DeepSeek AI分析該大學學科特色",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                    }
                    if (isLoadingDepartmentAI) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.Black
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF1976D2)
                        )
                    }
                }
            }
        }
        
        // AI分析結果
        aiDepartmentAdvantages?.let { advantages ->
            item {
                AIAdvantagesCard(advantages)
            }
        }
        
        // 學科列表
        if (departments.isEmpty() && aiDepartmentAdvantages == null && !isLoadingDepartmentAI) {
            item {
                EmptyView("暫無學科資料\n點擊上方按鈕使用AI分析")
            }
        } else {
            items(departments) { department ->
                DepartmentCard(department)
            }
        }
    }
}

@Composable
private fun DepartmentCard(department: FirebaseDepartment) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // 學科名稱
            Text(
                text = department.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            department.nameEn?.let { nameEn ->
                Text(
                    text = nameEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 所屬學院
            department.college?.let { college ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color(0xFF1976D2)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = college,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                }
            }
            
            // 學科類別
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF1976D2)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = department.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
            
            // 描述
            department.description?.let { desc ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
            
            // 特色
            department.features?.let { features ->
                if (features.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "特色",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    features.forEach { feature ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF4CAF50)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== 入學要求分頁 ====================

@Composable
private fun AdmissionsTab(
    admissions: List<FirebaseAdmission>,
    aiAdmissionInfo: com.youthcareerguide.core.data.service.AdmissionInfoResponse?,
    isLoadingAIInfo: Boolean,
    universityName: String,
    onFetchAIInfo: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI获取入学信息按钮
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                onClick = if (!isLoadingAIInfo) { { onFetchAIInfo(universityName) } } else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(28.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI智能获取入学信息",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "使用千帆AI获取最新入学要求",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
                if (isLoadingAIInfo) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.Black
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFFFF9800)
                    )
                }
                }
            }
        }
        
        // AI入学信息卡片
        aiAdmissionInfo?.let { info ->
            item {
                AIAdmissionInfoCard(info)
            }
        }
        
        // Firebase数据库中的入学信息
        if (admissions.isEmpty() && aiAdmissionInfo == null && !isLoadingAIInfo) {
            item {
                EmptyView("暫無入學要求資料\n點擊上方按鈕使用AI獲取")
            }
        } else {
            items(admissions) { admission ->
                AdmissionCard(admission)
            }
        }
    }
}

@Composable
private fun AdmissionCard(admission: FirebaseAdmission) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 標�?
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${admission.year} 學年度",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                
                Surface(
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = admission.level,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            admission.department?.let { dept ->
                Text(
                    text = dept,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 一般入學方式
            admission.generalAdmission?.let { general ->
                Text(
                    text = "入學方式：${general.method}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "最低分數：${general.minimumScore}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                general.requiredSubjects?.let { subjects ->
                    if (subjects.isNotEmpty()) {
                        Text(
                            text = "必考科目：${subjects.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Black,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            
            // 報名期間
            admission.applicationPeriod?.let { period ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "報名期間：${period.start} 至 ${period.end}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
            
            // 招生名額
            admission.quota?.let { quota ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "招生名額：總計 ${quota.total} 名（一般 ${quota.general} / 特殊 ${quota.special}）",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
        }
    }
}

// ==================== 校園設施分頁 ====================

@Composable
private fun FacilitiesTab(facilities: List<FirebaseFacility>) {
    if (facilities.isEmpty()) {
        EmptyView("?�無?��?設施資�?")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(facilities) { facility ->
                FacilityCard(facility)
            }
        }
    }
}

@Composable
private fun FacilityCard(facility: FirebaseFacility) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 設施名稱
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = facility.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    facility.nameEn?.let { nameEn ->
                        Text(
                            text = nameEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                Surface(
                    color = Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = facility.type,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            // 描述
            facility.description?.let { desc ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }
            
            // 規格
            facility.specifications?.let { specs ->
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray)
                
                specs.area?.let { InfoRow("面積", "$it 平方米") }
                specs.floors?.let { InfoRow("樓層", "$it 層") }
                specs.capacity?.let { InfoRow("容量", formatNumber(it)) }
                specs.books?.let { InfoRow("藏書量", formatNumber(it)) }
                specs.journals?.let { InfoRow("期刊數", formatNumber(it)) }
            }
            
            // 開放時間
            facility.openingHours?.let { hours ->
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray)
                Text(
                    text = "開放時間",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                hours.weekday?.let { weekday ->
                    Text(
                        text = "平日：${weekday.open} - ${weekday.close}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                hours.weekend?.let { weekend ->
                    Text(
                        text = "週末：${weekend.open} - ${weekend.close}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// ==================== ?��??��? ====================

@Composable
private fun NewsTab(news: List<FirebaseUniversityNews>) {
    if (news.isEmpty()) {
        EmptyView("?�無?��?資�?")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(news) { newsItem ->
                NewsCard(newsItem)
            }
        }
    }
}

@Composable
private fun NewsCard(news: FirebaseUniversityNews) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // ?��?標�?
            Text(
                text = news.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // ?��?資�?
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = Color(0xFFE1BEE7),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = news.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                
                Text(
                    text = news.publishedAt,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.DarkGray
                )
            }
            
            // 摘要
            news.summary?.let { summary ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
            }
            
            // 標籤
            news.tags?.let { tags ->
                if (tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        tags.take(3).forEach { tag ->
                            Surface(
                                color = Color(0xFFEEEEEE),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== ?�用 UI 組件 ====================

@Composable
private fun InfoCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.DarkGray,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.weight(1.5f)
        )
    }
}

@Composable
private fun LoadingView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(color = Color.Black)
            Text(
                text = "載入中..",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Red
            )
            Button(onClick = onRetry) {
                Text("重試", color = Color.White)
            }
        }
    }
}

@Composable
private fun EmptyView(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Color.DarkGray,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// ==================== 工具函數 ====================

private fun formatNumber(number: Int): String {
    return number.toString().reversed().chunked(3).joinToString(",").reversed()
}

// 清理與修正從 Firebase 取得的圖片 URL，處理空白、相對協議等情況
private fun sanitizeImageUrl(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    var url = raw.trim()
    // 將空白轉為 %20，避免 404
    url = url.replace(" ", "%20")
    // 如果是以 // 開頭，補上 https
    if (url.startsWith("//")) return "https:$url"
    // 如果沒有協議但像是相對路徑，直接返回，讓上層決定是否拼接域名
    return url
}

/**
 * AI入学信息卡片
 */
@Composable
private fun AIAdmissionInfoCard(info: com.youthcareerguide.core.data.service.AdmissionInfoResponse) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 标题
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AI智能分析",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "${info.year} · ${info.level}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray
                    )
                }
            }
            
            HorizontalDivider(color = Color.LightGray)
            
            // 录取分数线
            info.admissionScore?.let { score ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "录取分数线",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ScoreItem("最低", score.min)
                        ScoreItem("平均", score.average)
                        ScoreItem("最高", score.max)
                    }
                }
                HorizontalDivider(color = Color.LightGray)
            }
            
            // 🆕 高考分数线
            info.gaokaoScores?.let { gaokao ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Color(0xFFE91E63),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "高考分数线",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    
                    Text(
                        text = gaokao.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray,
                        lineHeight = 20.sp
                    )
                    
                    if (gaokao.provinces.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            gaokao.provinces.forEach { province ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = province.province,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Surface(
                                        color = Color(0xFFFFEBEE),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = province.scoreRange,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE91E63),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = Color.LightGray)
            }
            
            // 🆕 澳门入学要求
            info.macaoRequirements?.let { macao ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationCity,
                            contentDescription = null,
                            tint = Color(0xFF00BCD4),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "澳门入学要求",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    
                    Text(
                        text = macao.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray,
                        lineHeight = 20.sp
                    )
                    
                    if (macao.options.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            macao.options.forEach { option ->
                                Surface(
                                    color = Color(0xFFE0F7FA),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = option.method,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00838F)
                                        )
                                        Text(
                                            text = option.requirement,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Black,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = Color.LightGray)
            }
            
            // 招生名额
            if (info.quota.total > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "招生名额",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "总计",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "${info.quota.total}人",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "一般入学",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "${info.quota.general}人",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "特殊招生",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "${info.quota.special}人",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                    }
                }
                HorizontalDivider(color = Color.LightGray)
            }
            
            // 入学要求
            if (info.requirements.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "入学要求",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    info.requirements.forEach { requirement ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = requirement,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black
                            )
                        }
                    }
                }
                HorizontalDivider(color = Color.LightGray)
            }
            
            // 热门科系
            if (info.popularDepartments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "热门科系",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        info.popularDepartments.take(3).forEach { dept ->
                            Surface(
                                color = Color(0xFF1976D2),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = dept,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = Color.LightGray)
            }
            
            // 特殊入学管道
            if (info.specialAdmissions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "特殊入学管道",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    info.specialAdmissions.forEach { admission ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = admission,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
            
            // 国际学生要求
            if (info.internationalRequirements.isNotEmpty()) {
                HorizontalDivider(color = Color.LightGray)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "国际学生要求",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = info.internationalRequirements,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreItem(label: String, score: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray
        )
    }
}

/**
 * AI學科優勢卡片
 */
@Composable
private fun AIAdvantagesCard(advantages: String) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 標題
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AI智能分析",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "DeepSeek AI 提供",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray
                    )
                }
            }
            
            HorizontalDivider(color = Color.LightGray)
            
            // AI分析內容
            Text(
                text = advantages,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black,
                lineHeight = 24.sp
            )
        }
    }
}



