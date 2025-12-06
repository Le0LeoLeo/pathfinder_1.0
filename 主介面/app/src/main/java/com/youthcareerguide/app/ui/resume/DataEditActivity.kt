package com.youthcareerguide.app.ui.resume

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import com.youthcareerguide.app.BaseComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
 * 資料編輯Activity - 顯示AI提取的資料並允許用戶修改
 */
class DataEditActivity : BaseComponentActivity() {
    
    private lateinit var userProfileManager: UserProfileManager
    private lateinit var documentRepository: DocumentRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        userProfileManager = UserProfileManager(this)
        documentRepository = DocumentRepository(this)
        
        // 獲取傳入的資料
        val aiResultMap = intent.getSerializableExtra("ai_result") as? HashMap<String, String> ?: hashMapOf()
        val fileUriString = intent.getStringExtra("file_uri") ?: ""
        val documentTypeName = intent.getStringExtra("document_type") ?: DocumentType.OTHER.name
        val extractedText = intent.getStringExtra("extracted_text") ?: ""
        
        val documentType = try {
            DocumentType.valueOf(documentTypeName)
        } catch (e: Exception) {
            DocumentType.OTHER
        }
        
        setContent {
            DataEditScreen(
                aiResult = aiResultMap,
                documentType = documentType,
                fileUri = Uri.parse(fileUriString),
                extractedText = extractedText,
                onSave = { editedData ->
                    saveDocumentData(editedData, documentType, fileUriString, extractedText)
                },
                onBack = { finish() }
            )
        }
    }
    
    private fun saveDocumentData(
        editedData: Map<String, String>,
        documentType: DocumentType,
        fileUriString: String,
        extractedText: String
    ) {
        lifecycleScope.launch {
            try {
                val userId = userProfileManager.getCurrentUserId()
                val documentId = UUID.randomUUID().toString()
                
                when (documentType) {
                    DocumentType.CERTIFICATE -> {
                        val certificate = Certificate(
                            id = documentId,
                            userId = userId,
                            certificateName = editedData["certificateName"] ?: "",
                            issuingOrganization = editedData["issuingOrganization"] ?: "",
                            issueDate = parseDate(editedData["issueDate"] ?: ""),
                            grade = editedData["grade"] ?: "",
                            filePath = fileUriString,
                            extractedText = extractedText,
                            createdAt = Date(),
                            updatedAt = Date()
                        )
                        // 保存證書資料
                        documentRepository.insertCertificate(certificate)
                    }
                    
                    DocumentType.AWARD -> {
                        val award = Award(
                            id = documentId,
                            userId = userId,
                            awardName = editedData["awardName"] ?: "",
                            issuingOrganization = editedData["issuingOrganization"] ?: "",
                            awardDate = parseDate(editedData["awardDate"] ?: ""),
                            level = editedData["level"] ?: "",
                            description = editedData["description"] ?: "",
                            filePath = fileUriString,
                            extractedText = extractedText,
                            createdAt = Date(),
                            updatedAt = Date()
                        )
                        // 保存獎項資料
                        documentRepository.insertAward(award)
                    }
                    
                    DocumentType.GRADE_REPORT -> {
                        val gradeReport = GradeReport(
                            id = documentId,
                            userId = userId,
                            gradeLevel = editedData["gradeLevel"] ?: "",
                            semester = editedData["semester"] ?: "",
                            academicYear = editedData["academicYear"] ?: "",
                            subjects = editedData["subjects"] ?: "",
                            overallGpa = editedData["overallGpa"]?.toFloatOrNull() ?: 0.0f,
                            ranking = editedData["ranking"] ?: "",
                            filePath = fileUriString,
                            extractedText = extractedText,
                            createdAt = Date(),
                            updatedAt = Date()
                        )
                        // 保存成績表資料
                        documentRepository.insertGradeReport(gradeReport)
                    }
                    
                    DocumentType.ACADEMIC_ACHIEVEMENT -> {
                        // 處理學術成就
                        Toast.makeText(this@DataEditActivity, "學術成就保存功能開發中", Toast.LENGTH_SHORT).show()
                    }
                    
                    DocumentType.EXTRACURRICULAR_ACTIVITY -> {
                        // 處理課外活動
                        Toast.makeText(this@DataEditActivity, "課外活動保存功能開發中", Toast.LENGTH_SHORT).show()
                    }
                    
                    DocumentType.VOLUNTEER_SERVICE -> {
                        // 處理志工服務
                        Toast.makeText(this@DataEditActivity, "志工服務保存功能開發中", Toast.LENGTH_SHORT).show()
                    }
                    
                    DocumentType.SKILL_CERTIFICATE -> {
                        // 處理技能證照
                        Toast.makeText(this@DataEditActivity, "技能證照保存功能開發中", Toast.LENGTH_SHORT).show()
                    }
                    
                    DocumentType.PERSONAL_PROJECT -> {
                        // 處理個人專案
                        Toast.makeText(this@DataEditActivity, "個人專案保存功能開發中", Toast.LENGTH_SHORT).show()
                    }
                    
                    DocumentType.OTHER -> {
                        // 處理其他類型的文件
                        Toast.makeText(this@DataEditActivity, "其他類型文件暫不支援保存", Toast.LENGTH_SHORT).show()
                    }
                }
                
                Toast.makeText(this@DataEditActivity, "資料保存成功", Toast.LENGTH_SHORT).show()
                finish()
                
            } catch (e: Exception) {
                Toast.makeText(this@DataEditActivity, "保存失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun parseDate(dateString: String): Date {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            format.parse(dateString) ?: Date()
        } catch (e: Exception) {
            Date()
        }
    }
    
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataEditScreen(
    aiResult: Map<String, String>,
    documentType: DocumentType,
    fileUri: Uri,
    extractedText: String,
    onSave: (Map<String, String>) -> Unit,
    onBack: () -> Unit
) {
    var editedData by remember { mutableStateOf(aiResult.toMutableMap()) }
    var isLoading by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("編輯${documentType.displayName}資料") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            isLoading = true
                            onSave(editedData)
                        },
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "保存"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // AI識別提示
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "AI識別結果",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "請檢查並修改以下資料，確保準確性",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            // 根據文件類型顯示不同的輸入欄位
            when (documentType) {
                DocumentType.CERTIFICATE -> {
                    CertificateEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.AWARD -> {
                    AwardEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.GRADE_REPORT -> {
                    GradeReportEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.ACADEMIC_ACHIEVEMENT -> {
                    GenericEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.EXTRACURRICULAR_ACTIVITY -> {
                    GenericEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.VOLUNTEER_SERVICE -> {
                    GenericEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.SKILL_CERTIFICATE -> {
                    GenericEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.PERSONAL_PROJECT -> {
                    GenericEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
                
                DocumentType.OTHER -> {
                    GenericEditForm(
                        data = editedData,
                        onDataChange = { key, value ->
                            editedData = editedData.toMutableMap().apply { put(key, value) }
                        }
                    )
                }
            }
            
            // 原始文字預覽
            if (extractedText.isNotBlank()) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "原始識別文字",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = extractedText,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CertificateEditForm(
    data: Map<String, String>,
    onDataChange: (String, String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = data["certificateName"] ?: "",
            onValueChange = { onDataChange("certificateName", it) },
            label = { Text("證書名稱") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["issuingOrganization"] ?: "",
            onValueChange = { onDataChange("issuingOrganization", it) },
            label = { Text("發證單位") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["issueDate"] ?: "",
            onValueChange = { onDataChange("issueDate", it) },
            label = { Text("取得時間 (yyyy-MM-dd)") },
            placeholder = { Text("例如: 2024-01-15") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["grade"] ?: "",
            onValueChange = { onDataChange("grade", it) },
            label = { Text("成績/等級/相關細節") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AwardEditForm(
    data: Map<String, String>,
    onDataChange: (String, String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = data["awardName"] ?: "",
            onValueChange = { onDataChange("awardName", it) },
            label = { Text("獎項名稱") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["issuingOrganization"] ?: "",
            onValueChange = { onDataChange("issuingOrganization", it) },
            label = { Text("頒獎機構") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["awardDate"] ?: "",
            onValueChange = { onDataChange("awardDate", it) },
            label = { Text("獲獎時間 (yyyy-MM-dd)") },
            placeholder = { Text("例如: 2024-01-15") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["level"] ?: "",
            onValueChange = { onDataChange("level", it) },
            label = { Text("獎項等級") },
            placeholder = { Text("例如: 校級、市級、省級、國家級") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["description"] ?: "",
            onValueChange = { onDataChange("description", it) },
            label = { Text("詳細描述") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
    }
}

@Composable
fun GradeReportEditForm(
    data: Map<String, String>,
    onDataChange: (String, String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = data["gradeLevel"] ?: "",
            onValueChange = { onDataChange("gradeLevel", it) },
            label = { Text("年級") },
            placeholder = { Text("例如: 高一、高二、高三") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["semester"] ?: "",
            onValueChange = { onDataChange("semester", it) },
            label = { Text("學期") },
            placeholder = { Text("例如: 上學期、下學期") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["academicYear"] ?: "",
            onValueChange = { onDataChange("academicYear", it) },
            label = { Text("學年度") },
            placeholder = { Text("例如: 2023-2024") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["subjects"] ?: "",
            onValueChange = { onDataChange("subjects", it) },
            label = { Text("各科成績") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        
        OutlinedTextField(
            value = data["overallGpa"] ?: "",
            onValueChange = { onDataChange("overallGpa", it) },
            label = { Text("總平均") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = data["ranking"] ?: "",
            onValueChange = { onDataChange("ranking", it) },
            label = { Text("排名") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun GenericEditForm(
    data: Map<String, String>,
    onDataChange: (String, String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        data.forEach { (key, value) ->
            OutlinedTextField(
                value = value,
                onValueChange = { onDataChange(key, it) },
                label = { Text(key) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
