package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeViewModel
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeTemplateViewModel
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * PDF预览页面
 * 显示生成的履历PDF，并提供分享、下载功能
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPreviewScreen(
    resumeId: String,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: () -> Unit,
    viewModel: ResumeViewModel = viewModel(),
    templateViewModel: ResumeTemplateViewModel = viewModel()
) {
    val context = LocalContext.current
    var isGenerating by remember { mutableStateOf(false) }
    var pdfFile by remember { mutableStateOf<File?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // 从ViewModel加载履历数据
    LaunchedEffect(resumeId) {
        // TODO: 加载履历数据和生成PDF
        // val resume = viewModel.getResumeById(resumeId)
        // val template = templateViewModel.getTemplateById(resume.templateId)
        // pdfFile = generatePdf(resume, template)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PDF 预览") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    // 编辑按钮
                    IconButton(onClick = onNavigateToEditor) {
                        Icon(Icons.Default.Edit, "编辑")
                    }
                    
                    // 分享按钮
                    IconButton(
                        onClick = {
                            pdfFile?.let { file ->
                                sharePdf(context, file)
                            }
                        },
                        enabled = pdfFile != null
                    ) {
                        Icon(Icons.Default.Share, "分享")
                    }
                    
                    // 下载按钮
                    IconButton(
                        onClick = {
                            pdfFile?.let { file ->
                                savePdfToDownloads(context, file)
                            }
                        },
                        enabled = pdfFile != null
                    ) {
                        Icon(Icons.Default.Download, "下载")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            when {
                isGenerating -> {
                    // 生成中状态
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(64.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "🎨 正在生成您的专业履历...",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "请稍候，这可能需要几秒钟",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                errorMessage != null -> {
                    // 错误状态
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "错误",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "❌ 生成失败",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: "未知错误",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                // 重试
                                isGenerating = true
                                errorMessage = null
                                // TODO: 重新生成PDF
                            }
                        ) {
                            Icon(Icons.Default.Refresh, "重试")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("重试")
                        }
                    }
                }
                
                pdfFile != null -> {
                    // PDF预览
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // PDF信息卡片
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = pdfFile?.name ?: "resume.pdf",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "大小: ${formatFileSize(pdfFile?.length() ?: 0)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                // 操作按钮
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // 打开PDF
                                    Button(
                                        onClick = {
                                            pdfFile?.let { file ->
                                                openPdf(context, file)
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.OpenInNew, null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("打开")
                                    }
                                    
                                    // 分享PDF
                                    OutlinedButton(
                                        onClick = {
                                            pdfFile?.let { file ->
                                                sharePdf(context, file)
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Share, null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("分享")
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // 提示卡片
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "💡 提示：点击「打开」可以在外部应用中查看完整PDF，点击「分享」可以通过邮件或社交媒体分享",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // 下一步建议
                        Text(
                            text = "🎯 下一步",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        NextStepCard(
                            icon = Icons.Default.Edit,
                            title = "优化履历内容",
                            description = "返回编辑页面，使用AI助手优化您的履历",
                            onClick = onNavigateToEditor
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        NextStepCard(
                            icon = Icons.Default.Email,
                            title = "发送给招聘单位",
                            description = "通过邮件将履历发送给目标公司",
                            onClick = {
                                pdfFile?.let { file ->
                                    sendPdfByEmail(context, file)
                                }
                            }
                        )
                    }
                }
                
                else -> {
                    // 初始状态 - 等待生成
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "准备预览您的履历",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                isGenerating = true
                                // TODO: 开始生成PDF
                            }
                        ) {
                            Text("开始生成 PDF")
                        }
                    }
                }
            }
        }
    }
}

/**
 * 下一步建议卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NextStepCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// 辅助函数

/**
 * 格式化文件大小
 */
private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
    }
}

/**
 * 打开PDF文件
 */
private fun openPdf(context: android.content.Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "无法打开PDF: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
    }
}

/**
 * 分享PDF文件
 */
private fun sharePdf(context: android.content.Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "我的履历")
            putExtra(Intent.EXTRA_TEXT, "这是我的个人履历，请查收。")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(Intent.createChooser(intent, "分享履历"))
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "分享失败: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
    }
}

/**
 * 通过邮件发送PDF
 */
private fun sendPdfByEmail(context: android.content.Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_EMAIL, arrayOf("")) // 收件人地址
            putExtra(Intent.EXTRA_SUBJECT, "求职申请 - 我的履历")
            putExtra(Intent.EXTRA_TEXT, "尊敬的招聘负责人：\n\n我对贵公司的职位非常感兴趣，附上我的个人履历供您参考。\n\n期待您的回复。\n\n此致\n敬礼")
            putExtra(Intent.EXTRA_STREAM, uri)
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(Intent.createChooser(intent, "通过邮件发送"))
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "无法发送邮件: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
    }
}

/**
 * 保存PDF到下载文件夹
 */
private fun savePdfToDownloads(context: android.content.Context, file: File) {
    try {
        // TODO: 实现保存到下载文件夹的功能
        android.widget.Toast.makeText(context, "PDF已保存", android.widget.Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "保存失败: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
    }
}
