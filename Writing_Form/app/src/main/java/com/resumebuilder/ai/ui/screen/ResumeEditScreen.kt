package com.resumebuilder.ai.ui.screen

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.google.gson.Gson
import com.resumebuilder.ai.data.model.ResumeData
import com.resumebuilder.ai.ui.viewmodel.MainViewModel
import com.resumebuilder.ai.utils.PdfGenerator
import com.resumebuilder.ai.utils.TemplateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 履历编辑屏幕
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeEditScreen(
    navController: NavController,
    viewModel: MainViewModel,
    resumeId: Long,
    templateId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val templateManager = remember { TemplateManager(context) }
    val template = remember { templateManager.getTemplateById(templateId) }
    
    val currentResume by viewModel.currentResume.collectAsState()
    val analysisResult by viewModel.analysisResult.collectAsState()
    
    var resumeData by remember { mutableStateOf<ResumeData?>(null) }
    var isGenerating by remember { mutableStateOf(false) }
    
    LaunchedEffect(resumeId) {
        viewModel.loadResume(resumeId)
    }
    
    LaunchedEffect(currentResume, analysisResult) {
        // 加载履历数据
        val data = when {
            currentResume?.editedContent != null -> {
                Gson().fromJson(currentResume?.editedContent, ResumeData::class.java)
            }
            analysisResult != null -> analysisResult
            currentResume?.aiAnalysisResult != null -> {
                Gson().fromJson(currentResume?.aiAnalysisResult, ResumeData::class.java)
            }
            else -> ResumeData()
        }
        resumeData = data
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("编辑履历") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            resumeData?.let { data ->
                                viewModel.saveEditedContent(resumeId, data)
                                Toast.makeText(context, "已保存", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "保存")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            resumeData?.let { data ->
                                // 预览
                                Toast.makeText(context, "预览功能", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("预览")
                    }
                    
                    Button(
                        onClick = {
                            resumeData?.let { data ->
                                template?.let { tmpl ->
                                    isGenerating = true
                                    scope.launch {
                                        generateAndSharePdf(
                                            context = context,
                                            data = data,
                                            template = tmpl,
                                            onComplete = { isGenerating = false }
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !isGenerating
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("生成PDF")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        resumeData?.let { data ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                // 基本信息
                item {
                    Card {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "基本信息",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = data.name,
                                onValueChange = { resumeData = data.copy(name = it) },
                                label = { Text("姓名") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = data.email,
                                onValueChange = { resumeData = data.copy(email = it) },
                                label = { Text("邮箱") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = data.phone,
                                onValueChange = { resumeData = data.copy(phone = it) },
                                label = { Text("电话") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                
                // 个人简介
                item {
                    Card {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "个人简介",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = data.summary,
                                onValueChange = { resumeData = data.copy(summary = it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                maxLines = 5
                            )
                        }
                    }
                }
                
                // 其他部分...（教育、工作经验等）
                item {
                    Text(
                        "💡 提示：您可以继续编辑教育背景、工作经验、技能等信息",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

suspend fun generateAndSharePdf(
    context: android.content.Context,
    data: ResumeData,
    template: com.resumebuilder.ai.data.model.ResumeTemplate,
    onComplete: () -> Unit
) {
    withContext(Dispatchers.IO) {
        try {
            val pdfGenerator = PdfGenerator(context)
            val fileName = "resume_${System.currentTimeMillis()}.pdf"
            val result = pdfGenerator.generatePdf(data, template, fileName)
            
            result.onSuccess { file ->
                withContext(Dispatchers.Main) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    
                    context.startActivity(Intent.createChooser(shareIntent, "分享履历"))
                    Toast.makeText(context, "PDF生成成功", Toast.LENGTH_SHORT).show()
                }
            }.onFailure { e ->
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "生成失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } finally {
            withContext(Dispatchers.Main) {
                onComplete()
            }
        }
    }
}

