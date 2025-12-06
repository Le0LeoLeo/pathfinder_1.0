package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.youthcareerguide.app.BaseComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.data.model.*
import com.youthcareerguide.app.data.repository.DocumentRepository
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 文檔管理Activity - 顯示用戶所有已保存的文檔
 */
class DocumentManagementActivity : BaseComponentActivity() {
    
    private lateinit var documentRepository: DocumentRepository
    private lateinit var userProfileManager: UserProfileManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        documentRepository = DocumentRepository(this)
        userProfileManager = UserProfileManager(this)
        
        setContent {
            DocumentManagementScreen(
                onAddNewDocument = {
                    // 新增文檔功能開發中
                    android.widget.Toast.makeText(this, "新增文檔功能開發中", android.widget.Toast.LENGTH_SHORT).show()
                },
                onEditDocument = { documentType, documentId ->
                    // 編輯文檔的邏輯
                },
                onDeleteDocument = { documentType, documentId ->
                    deleteDocument(documentType, documentId)
                }
            )
        }
    }
    
    private fun deleteDocument(documentType: DocumentType, documentId: String) {
        lifecycleScope.launch {
            try {
                when (documentType) {
                    DocumentType.CERTIFICATE -> {
                        documentRepository.deleteCertificateById(documentId)
                    }
                    DocumentType.AWARD -> {
                        documentRepository.deleteAwardById(documentId)
                    }
                    DocumentType.GRADE_REPORT -> {
                        documentRepository.deleteGradeReportById(documentId)
                    }
                    DocumentType.ACADEMIC_ACHIEVEMENT -> {
                        // 学术成就删除（待后续扩展具体实现）
                        android.widget.Toast.makeText(this@DocumentManagementActivity, "學術成就刪除功能開發中", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    DocumentType.EXTRACURRICULAR_ACTIVITY -> {
                        // 课外活动删除（待后续扩展具体实现）
                        android.widget.Toast.makeText(this@DocumentManagementActivity, "課外活動刪除功能開發中", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    DocumentType.VOLUNTEER_SERVICE -> {
                        // 志工服务删除（待后续扩展具体实现）
                        android.widget.Toast.makeText(this@DocumentManagementActivity, "志工服務刪除功能開發中", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    DocumentType.SKILL_CERTIFICATE -> {
                        // 技能证照删除（待后续扩展具体实现）
                        android.widget.Toast.makeText(this@DocumentManagementActivity, "技能證照刪除功能開發中", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    DocumentType.PERSONAL_PROJECT -> {
                        // 个人专案删除（待后续扩展具体实现）
                        android.widget.Toast.makeText(this@DocumentManagementActivity, "個人專案刪除功能開發中", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    DocumentType.OTHER -> {
                        // 處理其他類型
                    }
                }
            } catch (e: Exception) {
                // 處理錯誤
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentManagementScreen(
    onAddNewDocument: () -> Unit,
    onEditDocument: (DocumentType, String) -> Unit,
    onDeleteDocument: (DocumentType, String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("證書", "獎項", "成績表")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的文檔") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNewDocument
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "新增文檔"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 標籤頁
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            
            // 內容區域
            when (selectedTab) {
                0 -> CertificateList(
                    onEdit = { onEditDocument(DocumentType.CERTIFICATE, it) },
                    onDelete = { onDeleteDocument(DocumentType.CERTIFICATE, it) }
                )
                1 -> AwardList(
                    onEdit = { onEditDocument(DocumentType.AWARD, it) },
                    onDelete = { onDeleteDocument(DocumentType.AWARD, it) }
                )
                2 -> GradeReportList(
                    onEdit = { onEditDocument(DocumentType.GRADE_REPORT, it) },
                    onDelete = { onDeleteDocument(DocumentType.GRADE_REPORT, it) }
                )
            }
        }
    }
}

@Composable
fun CertificateList(
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    // 這裡應該從Repository獲取證書列表
    // 暫時使用示例數據
    val certificates = remember { mutableStateOf<List<Certificate>>(emptyList()) }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(certificates.value) { certificate ->
            CertificateCard(
                certificate = certificate,
                onEdit = { onEdit(certificate.id) },
                onDelete = { onDelete(certificate.id) }
            )
        }
        
        if (certificates.value.isEmpty()) {
            item {
                EmptyStateCard("尚未添加任何證書")
            }
        }
    }
}

@Composable
fun AwardList(
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    // 類似證書列表的實現
    val awards = remember { mutableStateOf<List<Award>>(emptyList()) }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(awards.value) { award ->
            AwardCard(
                award = award,
                onEdit = { onEdit(award.id) },
                onDelete = { onDelete(award.id) }
            )
        }
        
        if (awards.value.isEmpty()) {
            item {
                EmptyStateCard("尚未添加任何獎項")
            }
        }
    }
}

@Composable
fun GradeReportList(
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    // 類似證書列表的實現
    val gradeReports = remember { mutableStateOf<List<GradeReport>>(emptyList()) }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(gradeReports.value) { gradeReport ->
            GradeReportCard(
                gradeReport = gradeReport,
                onEdit = { onEdit(gradeReport.id) },
                onDelete = { onDelete(gradeReport.id) }
            )
        }
        
        if (gradeReports.value.isEmpty()) {
            item {
                EmptyStateCard("尚未添加任何成績表")
            }
        }
    }
}

@Composable
fun CertificateCard(
    certificate: Certificate,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = certificate.certificateName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${certificate.issuingOrganization} - ${formatDate(certificate.issueDate)} - ${certificate.grade}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "編輯"
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "刪除"
                    )
                }
            }
        }
    }
}

@Composable
fun AwardCard(
    award: Award,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = award.awardName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${award.issuingOrganization} - ${formatDate(award.awardDate)} - ${award.level}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "編輯"
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "刪除"
                    )
                }
            }
        }
    }
}

@Composable
fun GradeReportCard(
    gradeReport: GradeReport,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${gradeReport.academicYear} ${gradeReport.gradeLevel} ${gradeReport.semester}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "平均: ${gradeReport.overallGpa} - 排名: ${gradeReport.ranking}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "編輯"
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "刪除"
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatDate(date: Date): String {
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return format.format(date)
}
