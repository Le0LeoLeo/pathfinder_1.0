package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.app.ui.resume.ResumePdfExporter
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*

/**
 * 专业履历预览页面
 * 使用Compose实现美观的简历展示
 */
@AndroidEntryPoint
class SimpleResumePreviewActivity : AppCompatActivity() {

    private val viewModel: ResumeViewModel by viewModels()
    private val dateFormat = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
    
    // 照片選擇器
    private val pickImageLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { handleSelectedPhoto(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                ProfessionalResumePreview(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onShare = { content -> shareResume(content) },
                    onSelectPhoto = { pickImageLauncher.launch("image/*") }
                )
            }
        }
    }
    
    private fun handleSelectedPhoto(uri: android.net.Uri) {
        try {
            // 複製照片到應用私有目錄
            val fileName = "profile_photo_${System.currentTimeMillis()}.jpg"
            val file = java.io.File(filesDir, fileName)
            
            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            // 更新 ViewModel
            viewModel.updateUserPhoto(file.absolutePath)
            
            Toast.makeText(this, "照片已更新", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "照片上傳失敗: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareResume(content: String) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            putExtra(Intent.EXTRA_SUBJECT, "我的履歷")
        }
        startActivity(Intent.createChooser(shareIntent, "分享履歷"))
    }
}

/**
 * 专业简历预览Compose界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfessionalResumePreview(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onShare: (String) -> Unit,
    onSelectPhoto: () -> Unit
) {
    val allData by viewModel.allResumeData.observeAsState(emptyList())
    val certificateCount by viewModel.certificateCount.observeAsState(0)
    val awardCount by viewModel.awardCount.observeAsState(0)
    val volunteerHours by viewModel.volunteerHours.observeAsState(0)
    val userProfile by viewModel.userProfile.observeAsState(null)
    
    val dateFormat = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("履歷預覽", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val content = ResumePdfExporter.generateResumeText(
                            userProfile = userProfile,
                            dataList = allData,
                            certificateCount = certificateCount,
                            awardCount = awardCount,
                            volunteerHours = volunteerHours
                        )
                        onShare(content)
                    }) {
                        Icon(Icons.Default.Share, "分享")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        // PDF查看器风格：灰色背景 + 白色纸张
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF424242))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // A4纸张效果的PDF页面
                PDFPageView(
                    allData = allData,
                    certificateCount = certificateCount,
                    awardCount = awardCount,
                    volunteerHours = volunteerHours,
                    userProfile = userProfile,
                    dateFormat = dateFormat,
                    onSelectPhoto = onSelectPhoto
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // PDF操作按钮（修復：整合統一導出邏輯）
                PDFActionButtons(
                    userProfile = userProfile,
                    allData = allData,
                    certificateCount = certificateCount,
                    awardCount = awardCount,
                    volunteerHours = volunteerHours,
                    onShare = {
                        val content = ResumePdfExporter.generateResumeText(
                            userProfile = userProfile,
                            dataList = allData,
                            certificateCount = certificateCount,
                            awardCount = awardCount,
                            volunteerHours = volunteerHours
                        )
                        onShare(content)
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * PDF页面视图 - 模拟A4纸张
 */
@Composable
private fun PDFPageView(
    allData: List<ResumeDataItem>,
    certificateCount: Int,
    awardCount: Int,
    volunteerHours: Int,
    userProfile: com.youthcareerguide.app.data.model.UserProfile?,
    dateFormat: SimpleDateFormat,
    onSelectPhoto: () -> Unit
) {
    // A4比例的白色卡片，模拟PDF页面
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.707f), // A4纸张比例 (210/297)
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // PDF简历内容（修復：使用真實用戶資料）
            ResumeHeaderCard(
                userProfile = userProfile,
                currentDate = dateFormat.format(Date()),
                onSelectPhoto = onSelectPhoto
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (allData.isEmpty()) {
                // 空状态
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暫無履歷數據\n請先添加證書、獎項或成績記錄",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = Color(0xFF999999)
                    )
                }
            } else {
                // 按类型分组显示（修復：移除內層滾動，避免雙重滾動衝突）
                val certificates = allData.filter { it.type == "certificate" }
                val awards = allData.filter { it.type == "award" }
                val volunteers = allData.filter { it.type == "volunteer" }
                val grades = allData.filter { it.type == "grade" }
                
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (certificates.isNotEmpty()) {
                        PDFSection("證書", certificates)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    if (awards.isNotEmpty()) {
                        PDFSection("獎項", awards)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    if (volunteers.isNotEmpty()) {
                        PDFSection("義工服務", volunteers)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    if (grades.isNotEmpty()) {
                        PDFSection("學業成績", grades)
                    }
                }
            }
        }
    }
}

/**
 * PDF section - 简洁的分组标题
 */
@Composable
private fun PDFSection(title: String, items: List<ResumeDataItem>) {
    Column {
        // Section标题 - PDF风格
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C1B1F)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Color(0xFFE0E0E0))
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Section内容
        items.forEach { item ->
            PDFItemRow(item)
            if (item != items.last()) {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

/**
 * PDF item行 - 紧凑布局（修復：添加點擊編輯功能）
 */
@Composable
private fun PDFItemRow(item: ResumeDataItem) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // 檢測數據是否不完整（修復：使用資料欄位驅動）
    val hasIncompleteData = !item.isComplete
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable {
                // ✅ 點擊跳轉到編輯頁面
                val intent = Intent(context, DocumentManagementActivity::class.java).apply {
                    putExtra("edit_item_id", item.id)
                    putExtra("edit_item_type", item.type)
                }
                context.startActivity(intent)
            }
            .background(
                if (hasIncompleteData) Color(0xFFFFF3E0) else Color.Transparent
            )
            .padding(vertical = 4.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.title.isBlank()) "[請編輯補充]" else item.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (hasIncompleteData) Color(0xFFFF5722) else Color(0xFF1C1B1F)
                )
                
                // 如果數據不完整，顯示警告圖標
                if (hasIncompleteData) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "數據不完整",
                        modifier = Modifier.size(14.dp),
                        tint = Color(0xFFFF9800)
                    )
                }
            }
            
            Text(
                text = if (item.subtitle.isBlank()) "[請補充詳細信息]" else item.subtitle,
                fontSize = 11.sp,
                color = if (hasIncompleteData) Color(0xFFFF9800) else Color(0xFF666666)
            )
            
            // 如果數據不完整，顯示提示
            if (hasIncompleteData) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "💡 點擊此卡片即可快速編輯",
                    fontSize = 9.sp,
                    color = Color(0xFFFF5722),
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
        
        // ✅ 添加編輯圖標提示
        Icon(
            imageVector = if (hasIncompleteData) Icons.Default.Edit else Icons.Default.Check,
            contentDescription = if (hasIncompleteData) "點擊編輯" else "已完成",
            modifier = Modifier.size(16.dp),
            tint = if (hasIncompleteData) Color(0xFFFF9800) else Color(0xFF4CAF50)
        )
    }
}

/**
 * PDF操作按钮
 * 修復：優化 PDF 生成體驗，提供打開文件和文件夾選項
 */
@Composable
private fun PDFActionButtons(
    userProfile: com.youthcareerguide.app.data.model.UserProfile?,
    allData: List<ResumeDataItem>,
    certificateCount: Int,
    awardCount: Int,
    volunteerHours: Int,
    onShare: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = {
                val text = ResumePdfExporter.generateResumeText(
                    userProfile = userProfile,
                    dataList = allData,
                    certificateCount = certificateCount,
                    awardCount = awardCount,
                    volunteerHours = volunteerHours
                )
                val pdfPath = ResumePdfExporter.exportToPdf(context, text)
                
                if (pdfPath != null) {
                    // ✅ 顯示成功對話框，提供打開選項
                    showPdfSuccessDialog(context as android.app.Activity, pdfPath)
                } else {
                    // ✅ 顯示失敗對話框，提供重試選項
                    showPdfFailureDialog(context as android.app.Activity) {
                        // 重試生成
                        val retryPath = ResumePdfExporter.exportToPdf(context, text)
                        if (retryPath != null) {
                            showPdfSuccessDialog(context, retryPath)
                        }
                    }
                }
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Icon(Icons.Default.PictureAsPdf, "PDF", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("下載PDF", fontSize = 14.sp)
        }
        
        Button(
            onClick = onShare,
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Icon(Icons.Default.Share, "分享", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("分享", fontSize = 14.sp)
        }
    }
}

/**
 * 顯示 PDF 生成成功對話框
 */
private fun showPdfSuccessDialog(context: android.app.Activity, pdfPath: String) {
    androidx.appcompat.app.AlertDialog.Builder(context)
        .setTitle("✅ PDF 已生成")
        .setMessage("履歷已成功導出為 PDF 文件！\n\n文件位置：\n$pdfPath")
        .setPositiveButton("打開文件") { _, _ ->
            openPdf(context, pdfPath)
        }
        .setNeutralButton("打開文件夾") { _, _ ->
            openFolder(context, pdfPath)
        }
        .setNegativeButton("關閉", null)
        .show()
}

/**
 * 顯示 PDF 生成失敗對話框
 */
private fun showPdfFailureDialog(context: android.app.Activity, onRetry: () -> Unit) {
    androidx.appcompat.app.AlertDialog.Builder(context)
        .setTitle("❌ PDF 生成失敗")
        .setMessage("""
            PDF 文件生成失敗，可能原因：
            
            • 儲存空間不足
            • 沒有寫入權限
            • 系統資源不足
            
            請檢查後重試。
        """.trimIndent())
        .setPositiveButton("重試") { _, _ ->
            onRetry()
        }
        .setNegativeButton("關閉", null)
        .show()
}

/**
 * 打開 PDF 文件
 */
private fun openPdf(context: android.app.Activity, pdfPath: String) {
    try {
        val file = java.io.File(pdfPath)
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        
        context.startActivity(Intent.createChooser(intent, "打開 PDF"))
    } catch (e: Exception) {
        android.widget.Toast.makeText(
            context,
            "無法打開 PDF：${e.message}",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}

/**
 * 打開文件所在文件夾
 */
private fun openFolder(context: android.app.Activity, pdfPath: String) {
    try {
        val file = java.io.File(pdfPath)
        val folder = file.parentFile
        
        if (folder != null && folder.exists()) {
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                folder
            )
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "resource/folder")
                flags = Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                // 如果無法打開文件夾，顯示路徑
                android.widget.Toast.makeText(
                    context,
                    "文件夾路徑：${folder.absolutePath}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    } catch (e: Exception) {
        android.widget.Toast.makeText(
            context,
            "無法打開文件夾：${e.message}",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}

/**
 * 传统简历头部 - 参考真实简历格式
 * 左侧照片 + 右侧个人信息
 * 修復：改用真實用戶資料，移除硬編碼
 */
@OptIn(com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi::class)
@Composable
private fun ResumeHeaderCard(
    userProfile: com.youthcareerguide.app.data.model.UserProfile?,
    currentDate: String,
    onSelectPhoto: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 左侧：2寸证件照位置
            Box(
                modifier = Modifier
                    .size(width = 90.dp, height = 120.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable { onSelectPhoto() },
                contentAlignment = Alignment.Center
            ) {
                if (!userProfile?.photoUrl.isNullOrBlank()) {
                    // 顯示照片
                    Box(modifier = Modifier.fillMaxSize()) {
                        com.bumptech.glide.integration.compose.GlideImage(
                            model = java.io.File(userProfile?.photoUrl ?: ""),
                            contentDescription = "證件照",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                        // 顯示相機圖標疊加（表示可更換）
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x40000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "更換照片",
                                modifier = Modifier.size(24.dp),
                                tint = Color.White
                            )
                        }
                    }
                } else {
                    // 未上傳照片時顯示
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "上傳證件照",
                            modifier = Modifier.size(48.dp),
                            tint = Color(0xFFBDBDBD)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "點擊上傳",
                            fontSize = 10.sp,
                            color = Color(0xFF999999)
                        )
                        Text(
                            text = "2寸照片",
                            fontSize = 9.sp,
                            color = Color(0xFFBDBDBD)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            // 右侧：个人信息（修復：使用真實用戶資料）
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 姓名
                Text(
                    text = userProfile?.name ?: "請設置姓名",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (userProfile?.name.isNullOrBlank()) Color(0xFFFF9800) else Color(0xFF1C1B1F)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // 应聘职位或标题
                Text(
                    text = "求職履歷",
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                androidx.compose.material3.Divider(
                    color = Color(0xFFE0E0E0),
                    thickness = 1.dp
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // 联系方式
                if (!userProfile?.phoneNumber.isNullOrBlank()) {
                    ContactInfoRow(
                        icon = Icons.Default.Phone,
                        text = userProfile?.phoneNumber ?: ""
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                
                if (!userProfile?.email.isNullOrBlank()) {
                    ContactInfoRow(
                        icon = Icons.Default.Email,
                        text = userProfile?.email ?: ""
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                
                ContactInfoRow(
                    icon = Icons.Default.CalendarToday,
                    text = currentDate
                )
                
                // 如果用戶資料未完整，顯示提示
                if (userProfile == null || !userProfile.isProfileComplete) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "💡 請先完善個人資料",
                        fontSize = 11.sp,
                        color = Color(0xFFFF5722),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

/**
 * 联系信息行
 */
@Composable
private fun ContactInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = Color(0xFF666666)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color(0xFF666666)
        )
    }
}

// 修復：移除重複的 buildResumeText 方法，統一使用 ResumePdfExporter


