package com.youthcareerguide.feature.resume.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest

/**
 * 照片上传对话框
 * 支持选择照片、预览、规格检查
 */
@Composable
fun PhotoUploadDialog(
    currentPhotoUrl: String? = null,
    onDismiss: () -> Unit,
    onPhotoSelected: (Uri) -> Unit
) {
    val context = LocalContext.current
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var photoSpec by remember { mutableStateOf<PhotoSpec?>(null) }
    var showSpecWarning by remember { mutableStateOf(false) }
    
    // 照片选择器（相机）
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && selectedPhotoUri != null) {
            checkPhotoSpec(context, selectedPhotoUri!!) { spec ->
                photoSpec = spec
                showSpecWarning = !spec.meetsRequirements
            }
        }
    }
    
    // 照片选择器（相册）
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedPhotoUri = it
            checkPhotoSpec(context, it) { spec ->
                photoSpec = spec
                showSpecWarning = !spec.meetsRequirements
            }
        }
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // 标题
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "上传证件照",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "关闭",
                            tint = Color.Gray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 照片预览区域
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF5F5F5))
                        .border(
                            width = 2.dp,
                            color = if (showSpecWarning) Color(0xFFFF9800) else Color(0xFFE0E0E0),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        selectedPhotoUri != null -> {
                            // 显示选中的照片
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(selectedPhotoUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "选中的照片",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        currentPhotoUrl != null -> {
                            // 显示当前照片
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(currentPhotoUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "当前照片",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                        else -> {
                            // 占位符
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp),
                                    tint = Color(0xFFBDBDBD)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "暂无照片",
                                    color = Color(0xFF9E9E9E),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 照片规格信息
                photoSpec?.let { spec ->
                    PhotoSpecCard(
                        spec = spec,
                        showWarning = showSpecWarning
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                // 推荐规格说明
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F9FF)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFF1976D2),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "推荐规格",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1976D2)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "• 尺寸：295×413 像素（2寸证件照）\n• 文件大小：≤ 500KB\n• 格式：JPG/PNG\n• 背景：纯色（白色/蓝色/红色）",
                            fontSize = 12.sp,
                            color = Color(0xFF666666),
                            lineHeight = 18.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // 按钮组
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 拍照按钮
                    OutlinedButton(
                        onClick = {
                            // TODO: 创建临时文件并启动相机
                            // val photoFile = createTempImageFile(context)
                            // val photoUri = FileProvider.getUriForFile(context, ...)
                            // selectedPhotoUri = photoUri
                            // cameraLauncher.launch(photoUri)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF666666)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("拍照", fontSize = 14.sp)
                    }
                    
                    // 相册选择按钮
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF666666)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("相册", fontSize = 14.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 确认按钮
                Button(
                    onClick = {
                        selectedPhotoUri?.let { onPhotoSelected(it) }
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = selectedPhotoUri != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1976D2),
                        disabledContainerColor = Color(0xFFE0E0E0)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (showSpecWarning) "仍然上传" else "确认上传",
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * 照片规格卡片
 */
@Composable
private fun PhotoSpecCard(
    spec: PhotoSpec,
    showWarning: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (showWarning) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (showWarning) Icons.Default.Warning else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (showWarning) Color(0xFFFF9800) else Color(0xFF4CAF50),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showWarning) "规格不符" else "规格符合",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (showWarning) Color(0xFFFF9800) else Color(0xFF4CAF50)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 规格详情
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SpecItem(
                    label = "尺寸",
                    value = "${spec.width} × ${spec.height} px",
                    isValid = spec.dimensionValid
                )
                SpecItem(
                    label = "文件大小",
                    value = formatFileSize(spec.fileSize),
                    isValid = spec.fileSizeValid
                )
                SpecItem(
                    label = "格式",
                    value = spec.format,
                    isValid = spec.formatValid
                )
            }
        }
    }
}

/**
 * 规格项
 */
@Composable
private fun SpecItem(
    label: String,
    value: String,
    isValid: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            fontSize = 12.sp,
            color = Color(0xFF666666)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                fontSize = 12.sp,
                color = Color(0xFF333333),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (isValid) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = if (isValid) Color(0xFF4CAF50) else Color(0xFFFF5252),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * 照片规格数据类
 */
data class PhotoSpec(
    val width: Int,
    val height: Int,
    val fileSize: Long,
    val format: String,
    val dimensionValid: Boolean,
    val fileSizeValid: Boolean,
    val formatValid: Boolean
) {
    val meetsRequirements: Boolean
        get() = dimensionValid && fileSizeValid && formatValid
}

/**
 * 检查照片规格
 */
private fun checkPhotoSpec(
    context: android.content.Context,
    uri: Uri,
    onResult: (PhotoSpec) -> Unit
) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val options = android.graphics.BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        android.graphics.BitmapFactory.decodeStream(inputStream, null, options)
        inputStream?.close()
        
        val width = options.outWidth
        val height = options.outHeight
        val mimeType = options.outMimeType ?: "unknown"
        val format = when {
            mimeType.contains("jpeg") || mimeType.contains("jpg") -> "JPG"
            mimeType.contains("png") -> "PNG"
            else -> "未知"
        }
        
        val fileSize = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.available().toLong()
        } ?: 0L
        
        // 验证规格
        // 2寸证件照标准：295×413 或 413×295（横竖）
        val dimensionValid = (width == 295 && height == 413) || 
                            (width == 413 && height == 295) ||
                            (width == 590 && height == 826) || // 2倍尺寸
                            (width == 826 && height == 590) ||
                            (width in 280..440 && height in 400..450) // 容错范围
        val fileSizeValid = fileSize <= 500 * 1024 // ≤500KB
        val formatValid = format in listOf("JPG", "PNG")
        
        onResult(
            PhotoSpec(
                width = width,
                height = height,
                fileSize = fileSize,
                format = format,
                dimensionValid = dimensionValid,
                fileSizeValid = fileSizeValid,
                formatValid = formatValid
            )
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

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


