package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.ui.model.ResumeDataType
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeDataViewModel
import com.youthcareerguide.feature.resume.ui.viewmodel.UserBasicInfoViewModel
import com.youthcareerguide.feature.resume.ui.components.PrivacyDataDialog

/**
 * 履历编辑界面
 * 显示所有履历数据项，支持编辑、删除、排序
 * 使用主介面的玻璃拟态设计风格
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeEditorScreen(
    resumeId: String? = null,
    onNavigateBack: () -> Unit = {},
    onNavigateToPdfPreview: (String) -> Unit = {},
    onNavigateToDataItemEdit: (String) -> Unit = {},
    viewModel: ResumeDataViewModel = hiltViewModel(),
    userBasicInfoViewModel: UserBasicInfoViewModel = hiltViewModel()
) {
    // 状态
    val allData by viewModel.allResumeData.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userBasicInfo by userBasicInfoViewModel.userBasicInfo.collectAsStateWithLifecycle()
    
    var selectedTab by remember { mutableStateOf(0) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf<String?>(null) }
    var showPrivacyDataDialog by remember { mutableStateOf(false) }
    
    // 数据类型标签
    val tabs = listOf(
        "全部" to null,
        "學歷" to ResumeDataType.EDUCATION,
        "經歷" to ResumeDataType.EXPERIENCE,
        "技能" to ResumeDataType.SKILL,
        "證書" to ResumeDataType.CERTIFICATE,
        "獎項" to ResumeDataType.AWARD,
        "義工" to ResumeDataType.VOLUNTEER,
        "項目" to ResumeDataType.PROJECT,
        "語言" to ResumeDataType.LANGUAGE
    )
    
    // 过滤数据
    val filteredData = remember(allData, selectedTab) {
        if (selectedTab == 0) {
            allData
        } else {
            val type = tabs[selectedTab].second
            allData.filter { it.type == type?.dataType }
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.loadAllResumeData()
        userBasicInfoViewModel.loadUserBasicInfo("current_user") // TODO: 从认证服务获取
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
    Scaffold(
        topBar = {
            TopAppBar(
                    title = { 
                        Column {
                            Text("履歷編輯器")
                            Text(
                                text = "${filteredData.size} 個項目",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                        }
                    },
                    actions = {
                        // AI优化按钮
                        IconButton(onClick = { /* TODO: AI优化 */ }) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI優化",
                                tint = AI
                            )
                        }
                        
                        // 生成PDF按钮
                        IconButton(
                            onClick = { 
                                // 检查是否需要填写隐私数据
                                if (userBasicInfo?.isPrivacyDataComplete() == false) {
                                    showPrivacyDataDialog = true
                                } else {
                                    resumeId?.let { onNavigateToPdfPreview(it) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "生成PDF"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showAddMenu = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("新增") },
                    containerColor = Resume,
                    contentColor = Color.White
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // 类型标签滚动行
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Primary,
                    edgePadding = 16.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    tabs.forEachIndexed { index, (label, _) ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { 
                                Text(
                                    text = label,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
                
                // 数据列表
                if (filteredData.isEmpty()) {
                    EmptyDataView(
                        message = "還沒有${tabs[selectedTab].first}數據",
                        onAddClick = { showAddMenu = true }
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredData,
                            key = { it.id }
                        ) { dataItem ->
                            ResumeDataCard(
                                data = dataItem,
                                onClick = { onNavigateToDataItemEdit(dataItem.id) },
                                onDelete = { showDeleteConfirmation = dataItem.id },
                                onToggleVisibility = { 
                                    viewModel.toggleVisibility(dataItem.id)
                                }
                            )
                        }
                    }
                }
            }
        }
        
        // 加载指示器
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
    
    // 新增数据菜单
    if (showAddMenu) {
        AddDataTypeMenu(
            onDismiss = { showAddMenu = false },
            onTypeSelected = { type ->
                showAddMenu = false
                viewModel.createNewDataItem(type)
                // TODO: 导航到编辑页面
            }
        )
    }
    
    // 隐私数据填写对话框
    if (showPrivacyDataDialog) {
        PrivacyDataDialog(
            userInfo = userBasicInfo,
            onDismiss = { showPrivacyDataDialog = false },
            onConfirm = { idNumber, studentId ->
                // 保存隐私数据
                idNumber?.let { userBasicInfoViewModel.updateIdNumber(it) }
                studentId?.let { userBasicInfoViewModel.updateStudentId(it) }
                userBasicInfoViewModel.saveCurrentUser()
                
                showPrivacyDataDialog = false
                // 继续导出PDF
                resumeId?.let { onNavigateToPdfPreview(it) }
            }
        )
    }
    
    // 删除确认对话框
    showDeleteConfirmation?.let { id ->
        DeleteConfirmationDialog(
            onConfirm = {
                viewModel.deleteResumeData(id)
                showDeleteConfirmation = null
            },
            onDismiss = {
                showDeleteConfirmation = null
            }
        )
    }
}

/**
 * 空数据视图
 */
@Composable
private fun EmptyDataView(
    message: String,
    onAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = OnSurfaceVariant.copy(alpha = 0.3f)
            )
            
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = OnSurfaceVariant
            )
            
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Resume
                )
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("新增第一筆資料")
            }
        }
    }
}

/**
 * 履历数据卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumeDataCard(
    data: ResumeDataEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleVisibility: () -> Unit
) {
    val typeInfo = getTypeInfo(data.type.name)
    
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
            color = if (data.isPublic) GlassLight40 else Error.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 类型图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = typeInfo.color.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = typeInfo.icon,
                    contentDescription = null,
                    tint = typeInfo.color,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.title.ifBlank { "[未命名]" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (data.isPublic) OnBackground else OnSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    
                    // 可见性图标
                    if (!data.isPublic) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = "隱藏",
                            modifier = Modifier.size(16.dp),
                            tint = Error
                        )
                    }
                }
                
                if (!data.subtitle.isNullOrBlank()) {
                    Text(
                        text = data.subtitle ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
                
                // 日期范围
                val dateRange = when {
                    data.startDate != null && data.endDate != null -> 
                        "${data.startDate} - ${data.endDate}"
                    data.date != null -> 
                        data.date.toString()
                    else -> null
                }
                
                dateRange?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
            
            // 操作按钮
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (data.isPublic) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (data.isPublic) "隱藏" else "顯示",
                        modifier = Modifier.size(20.dp),
                        tint = if (data.isPublic) Success else OnSurfaceVariant
                    )
                }
                
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "刪除",
                        modifier = Modifier.size(20.dp),
                        tint = Error
                    )
                }
            }
        }
    }
}

/**
 * 新增数据类型菜单
 */
@Composable
private fun AddDataTypeMenu(
    onDismiss: () -> Unit,
    onTypeSelected: (ResumeDataType.TypeWrapper) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("選擇數據類型") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ResumeDataType.values().forEach { type ->
                    val info = getTypeInfo(type.value)
                    TextButton(
                        onClick = { onTypeSelected(type) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = info.icon,
                            contentDescription = null,
                            tint = info.color,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = info.label,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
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
 * 删除确认对话框
 */
@Composable
private fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Error,
                modifier = Modifier.size(48.dp)
            )
        },
        title = { Text("確認刪除") },
        text = { Text("此操作無法撤銷，確定要刪除這個項目嗎？") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Error
                )
            ) {
                Text("刪除")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 数据类型信息
 */
private data class TypeInfo(
    val label: String,
    val icon: ImageVector,
    val color: Color
)

/**
 * 获取数据类型信息
 */
private fun getTypeInfo(type: String): TypeInfo {
    return when (type) {
        ResumeDataType.EDUCATION.value -> TypeInfo(
            label = "學歷",
            icon = Icons.Default.School,
            color = University
        )
        ResumeDataType.EXPERIENCE.value -> TypeInfo(
            label = "經歷",
            icon = Icons.Default.Work,
            color = Interview
        )
        ResumeDataType.SKILL.value -> TypeInfo(
            label = "技能",
            icon = Icons.Default.Code,
            color = AI
        )
        ResumeDataType.CERTIFICATE.value -> TypeInfo(
            label = "證書",
            icon = Icons.Default.CardMembership,
            color = Resume
        )
        ResumeDataType.AWARD.value -> TypeInfo(
            label = "獎項",
            icon = Icons.Default.EmojiEvents,
            color = Color(0xFFFFD700) // Gold
        )
        ResumeDataType.VOLUNTEER.value -> TypeInfo(
            label = "義工",
            icon = Icons.Default.VolunteerActivism,
            color = Success
        )
        ResumeDataType.PROJECT.value -> TypeInfo(
            label = "項目",
            icon = Icons.Default.Folder,
            color = Primary
        )
        ResumeDataType.LANGUAGE.value -> TypeInfo(
            label = "語言",
            icon = Icons.Default.Language,
            color = Secondary
        )
        else -> TypeInfo(
            label = "其他",
            icon = Icons.Default.Description,
            color = OnSurfaceVariant
        )
    }
}
