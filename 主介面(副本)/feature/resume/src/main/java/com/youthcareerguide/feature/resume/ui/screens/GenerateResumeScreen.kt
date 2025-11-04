package com.youthcareerguide.feature.resume.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.feature.resume.data.model.ResumeTemplate
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeBuilderViewModel
import com.youthcareerguide.feature.resume.utils.PdfGenerator
import com.youthcareerguide.core.ui.components.GlassButton
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

/**
 * 生成履歷畫面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateResumeScreen(
    onNavigateBack: () -> Unit,
    viewModel: ResumeBuilderViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        viewModel.initialize(context)
    }
    
    val userBasicInfo by viewModel.userBasicInfo.collectAsState()
    val resumeDataList by viewModel.resumeDataList.collectAsState()
    val selectedTemplate by viewModel.selectedTemplate.collectAsState()
    val generatedContent by viewModel.generatedResumeContent.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showPdfPreview by remember { mutableStateOf(false) }
    
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "生成履歷",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返�?")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. 用戶資料預覽
            item {
                UserDataPreviewCard(
                    userBasicInfo = userBasicInfo,
                    dataCount = resumeDataList.size
                )
            }
            
            // 2. 模板選擇
            item {
                Text(
                    text = "選擇模板",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            
            item {
                TemplateSelectionGrid(
                    selectedTemplate = selectedTemplate,
                    onTemplateSelected = { template ->
                        viewModel.selectTemplate(template)
                    }
                )
            }
            
            // 3. 生成履歷按鈕
            item {
                GlassButton(
                    text = "生成履歷",
                    onClick = { viewModel.generateResume() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    icon = Icons.Default.AutoAwesome,
                    enabled = selectedTemplate != null && !isLoading,
                    cornerRadius = 16.dp
                )
            }
            
            // 4. 顯示履歷內容
            if (generatedContent != null) {
                item {
                    Divider()
                }
                
                item {
                    Text(
                        text = "履歷預覽",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                item {
                    ResumePreviewCard(content = generatedContent!!)
                }
                
                // 5. 附件列表
                item {
                    Text(
                        text = "附件列表",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                items(resumeDataList.filter { it.filePath != null }) { data ->
                    AttachmentCard(data = data)
                }
                
                // 6. 生成PDF按鈕
                item {
                    Button(
                        onClick = {
                            // 生成PDF
                            scope.launch {
                                try {
                                    val pdfGenerator = PdfGenerator(context)
                                    val fileName = "resume_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.pdf"
                                    val pdfFile = pdfGenerator.generateResumePdf(
                                        resumeContent = generatedContent!!,
                                        userBasicInfo = userBasicInfo,
                                        resumeDataList = resumeDataList,
                                        fileName = fileName
                                    )
                                    
                                    if (pdfFile.exists()) {
                                        showPdfPreview = true
                                    }
                                } catch (e: Exception) {
                                    snackbarHostState.showSnackbar("生成PDF失敗: ${e.message}")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "生成 PDF",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "正在生成履歷...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
        
        // PDF預覽對話框
        if (showPdfPreview) {
            AlertDialog(
                onDismissRequest = { showPdfPreview = false },
                title = { Text("PDF 預覽") },
                text = { Text("履歷 PDF 已成功生成並保存到本地") },
                confirmButton = {
                    TextButton(onClick = { showPdfPreview = false }) {
                        Text("確定")
                    }
                }
            )
        }
    }
}

/**
 * 用戶資料預覽卡
 */
@Composable
fun UserDataPreviewCard(
    userBasicInfo: com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity?,
    dataCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "个人资�?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            if (userBasicInfo != null) {
                UserInfoRow(label = "姓名", value = userBasicInfo.userName)
                UserInfoRow(label = "郵箱", value = userBasicInfo.email)
                UserInfoRow(label = "電話", value = userBasicInfo.phone)
                UserInfoRow(label = "城市", value = userBasicInfo.city)
                UserInfoRow(label = "郵編", value = userBasicInfo.postalCode)
            }
            
            Divider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "履歷資料總數",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$dataCount 項",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun UserInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
 * 模板選擇網格
 */
@Composable
fun TemplateSelectionGrid(
    selectedTemplate: ResumeTemplate?,
    onTemplateSelected: (ResumeTemplate) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.height(400.dp),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ResumeTemplate.TEMPLATES) { template ->
            TemplateCard(
                template = template,
                isSelected = selectedTemplate?.id == template.id,
                onClick = { onTemplateSelected(template) }
            )
        }
    }
}

@Composable
fun TemplateCard(
    template: ResumeTemplate,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Article,
                        contentDescription = null,
                        tint = if (isSelected) 
                            MaterialTheme.colorScheme.onPrimaryContainer 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "已选择",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) 
                        MaterialTheme.colorScheme.onPrimaryContainer 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = template.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) 
                        MaterialTheme.colorScheme.onPrimaryContainer 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 履歷預覽卡片
 */
@Composable
fun ResumePreviewCard(content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * 附件卡片
 */
@Composable
fun AttachmentCard(data: com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AttachFile,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = when (data.type) {
                        com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity.DataType.CERTIFICATE -> "证书"
                        com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity.DataType.VOLUNTEER -> "义工"
                        com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity.DataType.AWARD -> "奖项"
                        com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity.DataType.TRANSCRIPT -> "成績單"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

