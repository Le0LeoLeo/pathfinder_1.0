package com.youthcareerguide.feature.resume.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.feature.resume.data.entity.ResumeEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeViewModel
import com.youthcareerguide.feature.resume.utils.FileUploadManager
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.core.ui.components.GlassFeatureCard
import com.youthcareerguide.core.ui.components.GlassCard
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import com.google.gson.Gson

/**
 * 履歷主頁面 - 全新現代化設計 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeHomeScreen(
    onNavigateToTemplateSelection: () -> Unit,
    onNavigateToResumeEditor: (String) -> Unit,
    viewModel: ResumeViewModel = viewModel()
) {
    val context = LocalContext.current
    val fileUploadManager = remember { FileUploadManager(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val resumes by viewModel.resumes.collectAsState()
    val templates by viewModel.templates.collectAsState()

    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    val scope = rememberCoroutineScope()
    
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            if (fileUploadManager.isFileTypeSupported(uri)) {
                if (fileUploadManager.isFileSizeReasonable(uri)) {
                    viewModel.setError(null)
                    val fileName = fileUploadManager.getFileName(uri) ?: "unknown_file"
                    scope.launch {
                        val copiedFileResult = fileUploadManager.copyFileToPrivateDirectory(uri, fileName)
                        copiedFileResult.fold(
                            onSuccess = { copiedFile ->
                                viewModel.extractTextFromFile(uri).fold(
                                    onSuccess = { ocrText ->
                                        viewModel.analyzeResumeContent(ocrText).fold(
                                            onSuccess = { aiAnalysisResult ->
                                                val newResumeId = UUID.randomUUID().toString()
                                                val resumeData = com.youthcareerguide.feature.resume.data.model.ResumeData(
                                                    name = aiAnalysisResult.name,
                                                    email = aiAnalysisResult.email,
                                                    phone = aiAnalysisResult.phone,
                                                    summary = aiAnalysisResult.summary,
                                                    education = aiAnalysisResult.education,
                                                    workExperience = aiAnalysisResult.workExperience,
                                                    skills = aiAnalysisResult.skills,
                                                    achievements = aiAnalysisResult.achievements
                                                )
                                                val resumeEntity = ResumeEntity(
                                                    id = newResumeId,
                                                    name = aiAnalysisResult.name ?: fileName,
                                                    originalFileName = fileName,
                                                    originalFilePath = uri.toString(),
                                                    copiedFilePath = copiedFile.absolutePath,
                                                    ocrText = ocrText,
                                                    aiAnalysis = Gson().toJson(aiAnalysisResult),
                                                    templateId = "default",
                                                    templateData = Gson().toJson(resumeData),
                                                    pdfPath = null,
                                                    createdAt = Date(),
                                                    updatedAt = Date()
                                                )
                                                viewModel.insertResume(resumeEntity)
                                                onNavigateToResumeEditor(newResumeId)
                                            },
                                            onFailure = { aiError ->
                                                viewModel.setError("AI 分析失敗: ${aiError.message}")
                                            }
                                        )
                                    },
                                    onFailure = { ocrError ->
                                        viewModel.setError("OCR 辨識失敗: ${ocrError.message}")
                                    }
                                )
                            },
                            onFailure = { copyError ->
                                viewModel.setError("複製文件失敗: ${copyError.message}")
                            }
                        )
                    }
                } else {
                    viewModel.setError("文件大小超過限制 (10MB)")
                }
            } else {
                viewModel.setError("不支持的文件類型，請上傳 PDF, DOC, 或圖片文件")
            }
        }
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
                            "履歷建構器", 
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        ) 
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White
                    )
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 歡迎區塊
            item {
                WelcomeSection()
            }

            // 快速操作
            item {
                Text(
                    text = "快速操作",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF1C1B1F),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            // 上傳文件
            item {
                GlassFeatureCard(
                    title = "上傳文件",
                    description = "使用 AI 智能辨識，自動提取文件內容",
                    icon = Icons.Default.Upload,
                    onClick = {
                        val intent = fileUploadManager.createFilePickerIntent()
                        filePickerLauncher.launch(intent)
                    }
                )
            }
            
            // 選擇模板
            item {
                GlassFeatureCard(
                    title = "選擇模板",
                    description = "從多種專業模板中選擇適合的風格",
                    icon = Icons.Default.Description,
                    onClick = onNavigateToTemplateSelection
                )
            }
            
            // 自由編寫
            item {
                GlassFeatureCard(
                    title = "自由編寫",
                    description = "從零開始打造您的個人履歷",
                    icon = Icons.Default.Edit,
                    onClick = { onNavigateToResumeEditor("new") }
                )
            }
            
            // 生成 PDF
            item {
                GlassFeatureCard(
                    title = "生成 PDF",
                    description = "一鍵生成精美的專業履歷文件",
                    icon = Icons.Default.PictureAsPdf,
                    onClick = {
                        scope.launch {
                            try {
                                // 獲取最新履歷數據
                                val latestResume = resumes.firstOrNull()
                                if (latestResume != null) {
                                    // 導航至履歷編輯器或 PDF 生成
                                    onNavigateToResumeEditor(latestResume.id)
                                } else {
                                    snackbarHostState.showSnackbar("請先創建或選擇履歷")
                                }
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("PDF 生成失敗: ${e.localizedMessage}")
                            }
                        }
                    }
                )
            }

            // 最近履歷
            if (resumes.isNotEmpty()) {
                item {
                    RecentResumesSection(
                        resumes = resumes.take(5),
                        onResumeClick = { resumeId -> onNavigateToResumeEditor(resumeId) }
                    )
                }
            }

            // 推薦模板
            if (templates.isNotEmpty()) {
                item {
                    RecommendedTemplatesSection(
                        templates = templates.take(5),
                        onTemplateClick = { onNavigateToTemplateSelection() }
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
}

@Composable
fun WelcomeSection() {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "歡迎來到履歷建構器",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "使用 AI 智能技術自動提取文件內容，快速生成專業履歷",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF666666)
            )
            
            // AI 功能說明
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AIFeatureItem(
                    icon = Icons.Default.AutoFixHigh,
                    title = "智能辨識",
                    description = "OCR + AI 分析"
                )
                AIFeatureItem(
                    icon = Icons.Default.Style,
                    title = "模板選擇",
                    description = "AI 推薦模板"
                )
            }
        }
    }
}

@Composable
private fun AIFeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF1976D2),
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = FontWeight.Medium
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF666666)
            )
        }
    }
}


@Composable
private fun RecentResumesSection(
    resumes: List<ResumeEntity>,
    onResumeClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "最近履歷",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF1C1B1F),
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(resumes) { resume ->
                ResumeCard(
                    resume = resume,
                    onClick = { onResumeClick(resume.id) }
                )
            }
        }
    }
}

@Composable
private fun RecommendedTemplatesSection(
    templates: List<ResumeTemplateEntity>,
    onTemplateClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "推薦模板",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF1C1B1F),
            fontWeight = FontWeight.Bold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(templates) { template ->
                TemplateCard(
                    template = template,
                    onClick = onTemplateClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumeCard(
    resume: ResumeEntity,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .width(200.dp)
            .height(140.dp),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = resume.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1C1B1F),
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "更新於 ${android.text.format.DateFormat.format("yyyy-MM-dd", resume.updatedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF666666)
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "查看詳情",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF1976D2)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplateCard(
    template: ResumeTemplateEntity,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .width(160.dp)
            .height(120.dp),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Article,
                contentDescription = template.name,
                tint = Color(0xFF1976D2),
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = template.name,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF1C1B1F),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
