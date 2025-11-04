package com.resumebuilder.ai.ui.screen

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.resumebuilder.ai.data.local.entity.ResumeEntity
import com.resumebuilder.ai.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * 我的履历列表屏幕
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResumesScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val resumes by viewModel.resumes.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<ResumeEntity?>(null) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的履历") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        if (resumes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "还没有履历",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "点击主页的 \"创建新履历\" 开始",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(resumes) { resume ->
                    ResumeCard(
                        resume = resume,
                        onEdit = {
                            viewModel.loadResume(resume.id)
                            navController.navigate(com.resumebuilder.ai.ui.navigation.Screen.FileUpload.route)
                        },
                        onDelete = { showDeleteDialog = resume }
                    )
                }
            }
        }
    }
    
    // 删除确认对话框
    showDeleteDialog?.let { resume ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除 \"${resume.name}\" 吗？此操作无法撤销。") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteResume(resume)
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun ResumeCard(
    resume: ResumeEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = resume.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDate(resume.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusChip(status = resume.status)
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "删除",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: com.resumebuilder.ai.data.local.entity.ResumeStatus) {
    val (text, color) = when (status) {
        com.resumebuilder.ai.data.local.entity.ResumeStatus.DRAFT -> "草稿" to MaterialTheme.colorScheme.secondary
        com.resumebuilder.ai.data.local.entity.ResumeStatus.OCR_PROCESSING -> "识别中" to MaterialTheme.colorScheme.tertiary
        com.resumebuilder.ai.data.local.entity.ResumeStatus.AI_ANALYZING -> "分析中" to MaterialTheme.colorScheme.tertiary
        com.resumebuilder.ai.data.local.entity.ResumeStatus.READY -> "就绪" to MaterialTheme.colorScheme.primary
        com.resumebuilder.ai.data.local.entity.ResumeStatus.GENERATED -> "已生成" to MaterialTheme.colorScheme.primary
    }
    
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

