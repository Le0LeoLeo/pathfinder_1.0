package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.ui.model.TemplateCategory
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeTemplateViewModel

/**
 * 模板选择界面
 * 使用主介面的玻璃拟态设计风格
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateSelectionScreen(
    onNavigateBack: () -> Unit = {},
    onTemplateSelected: (String) -> Unit = {},
    viewModel: ResumeTemplateViewModel = hiltViewModel()
) {
    // 状态
    val templates by viewModel.allTemplates.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf<TemplateCategory?>(null) }
    var selectedTemplate by remember { mutableStateOf<ResumeTemplateEntity?>(null) }
    var showPreview by remember { mutableStateOf(false) }
    
    // 分类标签
    val categories = listOf(
        null to "全部",
        TemplateCategory.SIMPLE to "簡約",
        TemplateCategory.PROFESSIONAL to "專業",
        TemplateCategory.CREATIVE to "創意",
        TemplateCategory.MODERN to "現代",
        TemplateCategory.ACADEMIC to "學術",
        TemplateCategory.TECHNICAL to "技術"
    )
    
    // 过滤模板
    val filteredTemplates = remember(templates, selectedCategory) {
        if (selectedCategory == null) {
            templates.filter { it.isActive }
        } else {
            templates.filter { 
                it.category == selectedCategory?.name && it.isActive 
            }
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.loadAllTemplates()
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
                            Text("選擇模板")
                            Text(
                                text = "${filteredTemplates.size} 個可用模板",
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // 分类选择
                ScrollableTabRow(
                    selectedTabIndex = categories.indexOfFirst { it.first == selectedCategory },
                    containerColor = Color.Transparent,
                    contentColor = Primary,
                    edgePadding = 16.dp,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    categories.forEach { (category, label) ->
                        Tab(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            text = { 
                                Text(
                                    text = label,
                                    fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
                
                // 模板网格
                if (filteredTemplates.isEmpty()) {
                    EmptyTemplatesView()
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredTemplates,
                            key = { it.id }
                        ) { template ->
                            TemplateCard(
                                template = template,
                                onClick = {
                                    selectedTemplate = template
                                    showPreview = true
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
    
    // 模板预览对话框
    if (showPreview && selectedTemplate != null) {
        TemplatePreviewDialog(
            template = selectedTemplate!!,
            onDismiss = { 
                showPreview = false
                selectedTemplate = null
            },
            onConfirm = {
                onTemplateSelected(selectedTemplate!!.id)
                showPreview = false
            }
        )
    }
}

/**
 * 空模板视图
 */
@Composable
private fun EmptyTemplatesView() {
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
                imageVector = Icons.Default.DesignServices,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = OnSurfaceVariant.copy(alpha = 0.3f)
            )
            
            Text(
                text = "暫無可用模板",
                style = MaterialTheme.typography.titleMedium,
                color = OnSurfaceVariant
            )
        }
    }
}

/**
 * 模板卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplateCard(
    template: ResumeTemplateEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.707f) // A4 比例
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
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = 1.dp,
            color = GlassLight40
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // 模板预览（简化版）
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // 模板名称
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground,
                    maxLines = 1
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // 模板分类
                Text(
                    text = getCategoryLabel(template.category),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 模板预览占位符
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(
                            color = Color.White.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp)
                ) {
                    // 简化的预览内容
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // 标题行
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(12.dp)
                                .background(
                                    color = Primary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                        
                        // 内容行
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .background(
                                        color = OnSurfaceVariant.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 使用次数和评分
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%.1f", template.rating),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackground
                        )
                    }
                    
                    Text(
                        text = "${template.usageCount} 次使用",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
            
            // 默认模板标签
            if (template.isDefault) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(
                            color = Primary,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "推薦",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * 模板预览对话框
 */
@Composable
private fun TemplatePreviewDialog(
    template: ResumeTemplateEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = template.name,
                fontWeight = FontWeight.Bold
            ) 
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 模板描述
                Text(
                    text = template.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
                
                Divider()
                
                // 模板信息
                InfoRow(label = "分類", value = getCategoryLabel(template.category))
                InfoRow(label = "使用次數", value = "${template.usageCount}")
                InfoRow(label = "平均評分", value = String.format("%.1f", template.rating))
                
                Divider()
                
                // 适用对象
                val suitableFor = template.suitableFor ?: "[]"
                
                if (suitableFor != "[]") {
                    Text(
                        text = "適用對象",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = suitableFor,
                        style = MaterialTheme.typography.bodySmall,
                        color = Primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary
                )
            ) {
                Text("使用此模板")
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
 * 信息行
 */
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = OnBackground
        )
    }
}

/**
 * 获取分类标签
 */
private fun getCategoryLabel(category: String): String {
    return when (category) {
        TemplateCategory.SIMPLE.name -> "簡約"
        TemplateCategory.PROFESSIONAL.name -> "專業"
        TemplateCategory.CREATIVE.name -> "創意"
        TemplateCategory.MODERN.name -> "現代"
        TemplateCategory.ACADEMIC.name -> "學術"
        TemplateCategory.TECHNICAL.name -> "技術"
        TemplateCategory.COLORFUL.name -> "多彩"
        else -> "其他"
    }
}
