package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeBuilderViewModel
import com.youthcareerguide.core.ui.components.GlassCard
import com.youthcareerguide.core.ui.components.GlassButton
import com.youthcareerguide.core.ui.components.GlassStatCard
import com.youthcareerguide.core.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * 新建履歷主頁
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewResumeHomeScreen(
    onNavigateToBasicInfo: () -> Unit,
    onNavigateToAddData: () -> Unit,
    onNavigateToGenerateResume: () -> Unit,
    viewModel: ResumeBuilderViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(Unit) {
        viewModel.initialize(context)
    }
    
    val userBasicInfo by viewModel.userBasicInfo.collectAsState()
    val resumeStatistics by viewModel.resumeStatistics.collectAsState()
    val resumeDataList by viewModel.resumeDataList.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    // 檢查是否首次使用
    val isFirstTime = userBasicInfo == null
    
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }
    
    // 首次開啟時，引導用戶填寫基本信息
    LaunchedEffect(isFirstTime) {
        if (isFirstTime) {
            onNavigateToBasicInfo()
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 標題區域 - 獨立顯示，不使用TopAppBar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 主標題
                Text(
                    text = "履歷編寫",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 副標題
                Text(
                    text = "使用AI智能分析，打造專業履歷",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF666666),
                    textAlign = TextAlign.Center
                )
            }
            
            // 主要內容區域
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
            // 1. 使用簡介
            item {
                IntroductionSection()
            }
            
            // 2. 履歷統計
            item {
                StatisticsSection(statistics = resumeStatistics)
            }
            
            // 3. 添加資料按鈕
            item {
                AddDataButton(onClick = onNavigateToAddData)
            }
            
            // 4. 添加資料檢查
            item {
                Text(
                    text = "資料檢測",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            
            items(resumeDataList) { data ->
                DataItemCard(
                    data = data,
                    onClick = { /* 導航到編輯頁面*/ }
                )
            }
            
                // 5. 生成履歷按鈕
                item {
                    GenerateResumeButton(
                        onClick = onNavigateToGenerateResume,
                        enabled = !isFirstTime && resumeDataList.isNotEmpty()
                    )
                }
            }
        }
        
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/**
 * 使用簡介部分 - 玻璃效果
 */
@Composable
fun IntroductionSection() {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(24.dp)
                )
                androidx.compose.material3.Text(
                    text = "履歷功能使用簡介",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F)
                )
            }
            
            androidx.compose.material3.Text(
                text = "我們幫助您快速整理並生成專業的大學申請履歷。您可以上傳證書、成績等文件，AI 自動提取資訊並生成履歷",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF666666)
            )
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IntroductionItem("上傳證書、獎項、成績表等文件，AI 自動提取資訊")
                IntroductionItem("管理您的履歷，隨時更新和查看")
                IntroductionItem("選擇專業模板，一鍵生成精美的 PDF 履歷")
                IntroductionItem("所有文件自動整理，方便提交申請")
            }
        }
    }
}

@Composable
fun IntroductionItem(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        androidx.compose.material3.Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color(0xFF1976D2),
            modifier = Modifier.size(20.dp)
        )
        androidx.compose.material3.Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF666666)
        )
    }
}

/**
 * 履歷統計卡片 - 玻璃效果
 */
@Composable
fun StatisticsSection(statistics: com.youthcareerguide.feature.resume.data.model.ResumeStatistics) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.Text(
                text = "履歷統計",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C1B1F)
            )
            
            // 數量統計
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassStatCard(
                    icon = Icons.Default.CardMembership,
                    title = "证书",
                    value = "${statistics.certificateCount}",
                    color = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
                GlassStatCard(
                    icon = Icons.Default.VolunteerActivism,
                    title = "義工時數",
                    value = "${statistics.volunteerHours}",
                    color = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
                GlassStatCard(
                    icon = Icons.Default.EmojiEvents,
                    title = "奖项",
                    value = "${statistics.awardCount}",
                    color = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
            }
            
            // 成績表狀態
            Divider(color = Color(0xFFE0E0E0))
            
            androidx.compose.material3.Text(
                text = "成績單",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1C1B1F)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TranscriptStatusChip(
                    label = "高一成績單",
                    hasData = statistics.hasGrade10Transcript,
                    modifier = Modifier.weight(1f)
                )
                TranscriptStatusChip(
                    label = "高二成績單",
                    hasData = statistics.hasGrade11Transcript,
                    modifier = Modifier.weight(1f)
                )
                TranscriptStatusChip(
                    label = "高三成績單",
                    hasData = statistics.hasGrade12Transcript,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}


@Composable
fun TranscriptStatusChip(
    label: String,
    hasData: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (hasData) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            androidx.compose.material3.Icon(
                imageVector = if (hasData) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (hasData) Color(0xFF1976D2) else Color(0xFF666666),
                modifier = Modifier.size(16.dp)
            )
            androidx.compose.material3.Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (hasData) Color(0xFF1976D2) else Color(0xFF666666)
            )
        }
    }
}

/**
 * 添加資料按鈕 - 玻璃效果
 */
@Composable
fun AddDataButton(onClick: () -> Unit) {
    GlassButton(
        text = "添加資料",
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        icon = Icons.Default.Add,
        cornerRadius = 16.dp
    )
}

/**
 * 資料項卡片 - 玻璃效果
 */
@Composable
fun DataItemCard(
    data: ResumeDataEntity,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 類型圖標
            androidx.compose.material3.Icon(
                imageVector = when (data.type) {
                    ResumeDataEntity.DataType.CERTIFICATE -> Icons.Default.CardMembership
                    ResumeDataEntity.DataType.VOLUNTEER -> Icons.Default.VolunteerActivism
                    ResumeDataEntity.DataType.AWARD -> Icons.Default.EmojiEvents
                    ResumeDataEntity.DataType.TRANSCRIPT -> Icons.Default.School
                },
                contentDescription = null,
                tint = Color(0xFF1976D2),
                modifier = Modifier.size(40.dp)
            )
            
            // 信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                androidx.compose.material3.Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F)
                )
                
                if (!data.organization.isNullOrBlank()) {
                    androidx.compose.material3.Text(
                        text = data.organization,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF666666)
                    )
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.date?.let { date ->
                        androidx.compose.material3.Text(
                            text = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF666666)
                        )
                    }
                    
                    if (!data.details.isNullOrBlank()) {
                        androidx.compose.material3.Text(
                            text = data.details,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF666666)
                        )
                    }
                }
            }
            
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF666666)
            )
        }
    }
}

/**
 * 生成履歷按鈕 - 玻璃效果
 */
@Composable
fun GenerateResumeButton(
    onClick: () -> Unit,
    enabled: Boolean
) {
    GlassButton(
        text = "生成履歷",
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        icon = Icons.Default.Article,
        enabled = enabled,
        cornerRadius = 16.dp
    )
}


