package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeViewModel
import com.youthcareerguide.feature.resume.ui.viewmodel.UserBasicInfoViewModel

/**
 * 履历主页
 * 使用主介面的玻璃拟态设计风格
 * 
 * 功能：
 * - 显示履历数据统计
 * - 快速操作按钮
 * - 最近编辑的履历
 * - 首次使用引导
 */
@Composable
fun ResumeHomeScreen(
    onNavigateToEditor: () -> Unit = {},
    onNavigateToTemplateSelection: () -> Unit = {},
    onNavigateToUpload: () -> Unit = {},
    onNavigateToManualInput: () -> Unit = {},
    onNavigateToDataManagement: () -> Unit = {},
    onNavigateToUserProfile: () -> Unit = {},
    onNavigateToPdfExport: (String) -> Unit = {},
    resumeViewModel: ResumeViewModel = hiltViewModel(),
    userBasicInfoViewModel: UserBasicInfoViewModel = hiltViewModel()
) {
    // 状态
    val resumeStats by resumeViewModel.resumeStats.collectAsStateWithLifecycle()
    val userBasicInfo by userBasicInfoViewModel.userBasicInfo.collectAsStateWithLifecycle()
    val uiState by resumeViewModel.uiState.collectAsStateWithLifecycle()
    
    var showAddDataDialog by remember { mutableStateOf(false) }
    var showFirstTimeGuide by remember { mutableStateOf(false) }
    
    // 安全初始化 - 避免崩溃
    LaunchedEffect(Unit) {
        // 先初始化 ViewModel（延迟加载）
        resumeViewModel.initialize()
        
        // 检查是否首次使用
        resumeViewModel.checkFirstTimeUser()
        
        // 加载用户基本信息
        userBasicInfoViewModel.loadUserBasicInfo("current_user") // TODO: 从认证服务获取
    }
    
    // 首次使用引导
    LaunchedEffect(uiState.isFirstTime) {
        if (uiState.isFirstTime) {
            showFirstTimeGuide = true
        }
    }
    
    Box(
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 顶部标题区域
            Text(
                text = "📄 履歷編寫",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = OnBackground,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Text(
                text = "🤖 使用AI智能分析，打造專業履歷",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp)
            )
            
            // 用户信息卡片（如果已填写）
            AnimatedVisibility(
                visible = userBasicInfo != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                UserInfoCard(
                    userBasicInfo = userBasicInfo,
                    onClick = onNavigateToUserProfile
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // 统计卡片
            StatisticsCard(
                certificateCount = resumeStats.certificateCount,
                awardCount = resumeStats.awardCount,
                volunteerHours = resumeStats.volunteerHours,
                educationCount = resumeStats.educationCount,
                experienceCount = resumeStats.experienceCount,
                skillCount = resumeStats.skillCount,
                completeness = resumeStats.completeness
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 快速操作区域
            Text(
                text = "⚡ 快速操作",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // 新增資料卡片
            GlassActionCard(
                title = "新增資料",
                description = "上傳文件或手動輸入資料",
                icon = Icons.Default.Add,
                color = Resume,
                onClick = { showAddDataDialog = true }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 查看資料卡片
            GlassActionCard(
                title = "目前資料檢視",
                description = "檢視和管理已新增的履歷資料",
                icon = Icons.Default.List,
                color = University,
                onClick = onNavigateToDataManagement
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 編輯履歷卡片
            GlassActionCard(
                title = "編輯履歷",
                description = "添加和編輯履歷內容",
                icon = Icons.Default.Edit,
                color = AI,
                onClick = onNavigateToEditor
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 生成履歷卡片
            GlassActionCard(
                title = "生成履歷",
                description = "選擇模板並生成專業PDF履歷",
                icon = Icons.Default.Description,
                color = Interview,
                onClick = onNavigateToTemplateSelection
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 导出PDF卡片（突出显示）
            ExportPdfCard(
                enabled = resumeStats.completeness >= 30, // 至少30%完整度才能导出
                completeness = resumeStats.completeness,
                onClick = {
                    // TODO: 获取当前履历ID
                    onNavigateToPdfExport("current_resume_id")
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 底部提示卡片
            TipCard(
                message = "💡 點擊卡片進入對應功能，開始打造你的專業履歷"
            )
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // 加载指示器
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
    
    // 新增資料選項對話框
    if (showAddDataDialog) {
        AddDataOptionsDialog(
            onDismiss = { showAddDataDialog = false },
            onUploadFile = {
                showAddDataDialog = false
                onNavigateToUpload()
            },
            onManualInput = {
                showAddDataDialog = false
                onNavigateToManualInput()
            },
            onAddSampleData = {
                showAddDataDialog = false
                resumeViewModel.addSampleData()
            }
        )
    }
    
    // 首次使用引导对话框
    if (showFirstTimeGuide) {
        FirstTimeGuideDialog(
            onDismiss = {
                showFirstTimeGuide = false
                resumeViewModel.markFirstTimeGuideShown()
            },
            onStartTrial = {
                showFirstTimeGuide = false
                resumeViewModel.markFirstTimeGuideShown()
                resumeViewModel.addSampleData()
                // 延迟跳转到模板选择
                onNavigateToTemplateSelection()
            }
        )
    }
    
    // 错误提示
    uiState.errorMessage?.let { error ->
        LaunchedEffect(error) {
            // TODO: 显示 SnackBar
        }
    }
}

/**
 * 用户信息卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserInfoCard(
    userBasicInfo: com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity?,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight70,
                        GlassLight50,
                        GlassLight30
                    ),
                    radius = 500f
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 头像占位符
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = userBasicInfo?.userName ?: "用戶",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
                
                Text(
                    text = "完整度: ${userBasicInfo?.calculateCompleteness() ?: 0}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = OnSurfaceVariant
            )
        }
    }
}

/**
 * 统计卡片
 */
@Composable
private fun StatisticsCard(
    certificateCount: Int,
    awardCount: Int,
    volunteerHours: Int,
    educationCount: Int,
    experienceCount: Int,
    skillCount: Int,
    completeness: Int
) {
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
                    radius = 500f
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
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
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📊 履歷統計",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
                
                // 完整度指示器
                Text(
                    text = "$completeness%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        completeness >= 80 -> Success
                        completeness >= 50 -> Warning
                        else -> Error
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 完整度进度条
            LinearProgressIndicator(
                progress = completeness / 100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = when {
                    completeness >= 80 -> Success
                    completeness >= 50 -> Warning
                    else -> Error
                },
                trackColor = GlassLight30
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // 第一行统计
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatisticItem("🏆", "證書", "$certificateCount")
                StatisticItem("🎖️", "獎項", "$awardCount")
                StatisticItem("🤝", "義工", "${volunteerHours}h")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 第二行统计
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatisticItem("🎓", "學歷", "$educationCount")
                StatisticItem("💼", "經歷", "$experienceCount")
                StatisticItem("⚡", "技能", "$skillCount")
            }
        }
    }
}

/**
 * 统计项
 */
@Composable
private fun StatisticItem(
    emoji: String,
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = emoji,
            fontSize = 28.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OnBackground
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant
        )
    }
}

/**
 * 玻璃拟态操作卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlassActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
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
        border = BorderStroke(
            width = 1.dp,
            color = GlassLight40
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标背景
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = color.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ),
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
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = OnSurfaceVariant
            )
        }
    }
}

/**
 * 提示卡片
 */
@Composable
private fun TipCard(message: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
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
        border = BorderStroke(
            width = 1.dp,
            color = GlassLight40
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Info,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
        }
    }
}

/**
 * 导出PDF卡片（突出显示）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportPdfCard(
    enabled: Boolean,
    completeness: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = if (enabled) onClick else {{}},
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = if (enabled) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1976D2),
                            Color(0xFF2196F3)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFBDBDBD),
                            Color(0xFF9E9E9E)
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 8.dp else 2.dp),
        border = BorderStroke(
            width = 2.dp,
            color = if (enabled) Color.White.copy(alpha = 0.3f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 左侧图标和文本
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // 图标容器
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 文本信息
                Column {
                    Text(
                        text = if (enabled) "📤 导出PDF履历" else "📤 导出PDF（未就绪）",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = if (enabled) {
                            "立即生成专业PDF履历"
                        } else {
                            "完成度至少30%才可导出（当前${completeness}%）"
                        },
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
            
            // 右侧箭头图标
            if (enabled) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

/**
 * 新增資料選項對話框
 */
@Composable
private fun AddDataOptionsDialog(
    onDismiss: () -> Unit,
    onUploadFile: () -> Unit,
    onManualInput: () -> Unit,
    onAddSampleData: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("選擇新增方式") },
        text = {
            Column {
                TextButton(
                    onClick = onUploadFile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Upload, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("📤 上傳文件識別（PNG/JPG/PDF）")
                    }
                }
                
                TextButton(
                    onClick = onManualInput,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Edit, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("✍️ 手動輸入資料")
                    }
                }
                
                TextButton(
                    onClick = onAddSampleData,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shuffle, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("🎲 添加示例數據（用於測試）")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 首次使用引导对话框
 */
@Composable
private fun FirstTimeGuideDialog(
    onDismiss: () -> Unit,
    onStartTrial: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Celebration,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(48.dp)
            )
        },
        title = { 
            Text(
                "🎉 歡迎使用履歷編寫功能",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            ) 
        },
        text = {
            Column {
                Text(
                    "我們為您提供了示例數據，讓您快速了解功能！",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                Text("您可以：", fontWeight = FontWeight.Bold)
                Text("✅ 查看示例履歷")
                Text("✅ 編輯和修改數據")
                Text("✅ 生成 PDF 履歷")
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    "準備好了嗎？",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(onClick = onStartTrial) {
                Text("立即體驗")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("稍後體驗")
            }
        }
    )
}
