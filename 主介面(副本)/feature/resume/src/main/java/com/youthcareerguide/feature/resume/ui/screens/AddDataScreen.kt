package com.youthcareerguide.feature.resume.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeBuilderViewModel
import com.youthcareerguide.feature.resume.utils.FileUploadManager
import com.youthcareerguide.core.ui.components.GlassButton
import kotlinx.coroutines.launch

/**
 * 新增資料界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDataScreen(
    onNavigateBack: () -> Unit,
    viewModel: ResumeBuilderViewModel = viewModel()
) {
    val context = LocalContext.current
    val fileUploadManager = remember { FileUploadManager(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        viewModel.initialize(context)
    }
    
    val selectedDataType by viewModel.selectedDataType.collectAsState()
    val extractionResult by viewModel.extractionResult.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showTypeDialog by remember { mutableStateOf(selectedDataType == null) }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFilePath by remember { mutableStateOf<String?>(null) }
    
    var title by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    
    // 當提取結果變化時，更新表單字段
    LaunchedEffect(extractionResult) {
        extractionResult?.let { result ->
            title = result.title
            organization = result.organization ?: ""
            date = result.date ?: ""
            details = result.details ?: ""
        }
    }
    
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }
    
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            if (fileUploadManager.isFileTypeSupported(uri)) {
                selectedFileUri = uri
                // 複製文件到私有目錄
                val fileName = fileUploadManager.getFileName(uri) ?: "unknown_file"
                scope.launch {
                    val copyResult = fileUploadManager.copyFileToPrivateDirectory(uri, fileName)
                    copyResult.fold(
                        onSuccess = { file ->
                            selectedFilePath = file.absolutePath
                            // 提取文檔信息
                            viewModel.extractDataFromFile(uri)
                        },
                        onFailure = { error ->
                            snackbarHostState.showSnackbar("複製文件失敗: ${error.message}")
                        }
                    )
                }
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar("不支持的文件類型")
                }
            }
        }
    }
    
    // 類型選擇對話框
    if (showTypeDialog) {
        DataTypeSelectionDialog(
            onDismiss = { onNavigateBack() },
            onTypeSelected = { type ->
                viewModel.selectDataType(type)
                showTypeDialog = false
            }
        )
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF61A2E7), // gradient_start
                        Color(0xFFFFFFFF)  // gradient_end
                    )
                )
            )
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "新增資料",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 當前選擇的類型
            selectedDataType?.let { type ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = when (type) {
                                ResumeDataEntity.DataType.CERTIFICATE -> Icons.Default.CardMembership
                                ResumeDataEntity.DataType.VOLUNTEER -> Icons.Default.VolunteerActivism
                                ResumeDataEntity.DataType.AWARD -> Icons.Default.EmojiEvents
                                ResumeDataEntity.DataType.TRANSCRIPT -> Icons.Default.School
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "類型: ${
                                when (type) {
                                    ResumeDataEntity.DataType.CERTIFICATE -> "證書"
                                    ResumeDataEntity.DataType.VOLUNTEER -> "義工"
                                    ResumeDataEntity.DataType.AWARD -> "獎項"
                                    ResumeDataEntity.DataType.TRANSCRIPT -> "成績表"
                                }
                            }",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // 文件識別按鈕
            GlassButton(
                text = "上傳文件識別",
                onClick = {
                    val intent = fileUploadManager.createFilePickerIntent()
                    filePickerLauncher.launch(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                icon = Icons.Default.Upload,
                cornerRadius = 16.dp
            )
            
            // 已選擇的文件
            selectedFileUri?.let { uri ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = fileUploadManager.getFileName(uri) ?: "未知文件",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            // 信息輸入表單
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "資料信息",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    // 名稱/標題
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = {
                            Text(
                                when (selectedDataType) {
                                    ResumeDataEntity.DataType.CERTIFICATE -> "證書名稱"
                                    ResumeDataEntity.DataType.VOLUNTEER -> "義工活動名稱"
                                    ResumeDataEntity.DataType.AWARD -> "獎項名稱"
                                    ResumeDataEntity.DataType.TRANSCRIPT -> "成績表（高一/高二/高三）"
                                    else -> "標題"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // 機構/單位
                    OutlinedTextField(
                        value = organization,
                        onValueChange = { organization = it },
                        label = {
                            Text(
                                when (selectedDataType) {
                                    ResumeDataEntity.DataType.CERTIFICATE -> "發證單位"
                                    ResumeDataEntity.DataType.VOLUNTEER -> "組織單位"
                                    ResumeDataEntity.DataType.AWARD -> "頒發單位"
                                    ResumeDataEntity.DataType.TRANSCRIPT -> "學校名稱"
                                    else -> "機構"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // 日期
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("日期 (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("2024-01-01") },
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // 詳細信息
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = {
                            Text(
                                when (selectedDataType) {
                                    ResumeDataEntity.DataType.CERTIFICATE -> "成績/等級"
                                    ResumeDataEntity.DataType.VOLUNTEER -> "服務時數"
                                    ResumeDataEntity.DataType.AWARD -> "獎項等級/排名"
                                    ResumeDataEntity.DataType.TRANSCRIPT -> "成績摘要/GPA"
                                    else -> "詳細信息"
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            
            // 新增按鈕
            GlassButton(
                text = if (isLoading) "正在保存..." else "新增",
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveResumeData(
                            title = title,
                            organization = organization.takeIf { it.isNotBlank() },
                            dateStr = date.takeIf { it.isNotBlank() },
                            details = details.takeIf { it.isNotBlank() },
                            filePath = selectedFilePath
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                icon = if (isLoading) null else Icons.Default.Add,
                enabled = !isLoading && title.isNotBlank(),
                cornerRadius = 16.dp
            )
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
                        text = "正在識別文檔...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
        }
    }
}

/**
 * 資料類型選擇對話框
 */
@Composable
fun DataTypeSelectionDialog(
    onDismiss: () -> Unit,
    onTypeSelected: (ResumeDataEntity.DataType) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "選擇資料類型",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DataTypeOption(
                    icon = Icons.Default.CardMembership,
                    label = "證書",
                    onClick = { onTypeSelected(ResumeDataEntity.DataType.CERTIFICATE) }
                )
                DataTypeOption(
                    icon = Icons.Default.VolunteerActivism,
                    label = "義工",
                    onClick = { onTypeSelected(ResumeDataEntity.DataType.VOLUNTEER) }
                )
                DataTypeOption(
                    icon = Icons.Default.EmojiEvents,
                    label = "獎項",
                    onClick = { onTypeSelected(ResumeDataEntity.DataType.AWARD) }
                )
                DataTypeOption(
                    icon = Icons.Default.School,
                    label = "成績表",
                    onClick = { onTypeSelected(ResumeDataEntity.DataType.TRANSCRIPT) }
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
fun DataTypeOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

