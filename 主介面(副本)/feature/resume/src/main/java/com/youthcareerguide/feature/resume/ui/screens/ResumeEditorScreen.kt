package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.feature.resume.data.model.Education
import com.youthcareerguide.feature.resume.data.model.WorkExperience
import com.youthcareerguide.feature.resume.data.model.ResumeData
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeViewModel
import com.youthcareerguide.feature.resume.utils.PdfGenerator
import com.youthcareerguide.core.ui.theme.*
import com.youthcareerguide.core.ui.components.GlassButton
import kotlinx.coroutines.launch
import com.google.gson.Gson
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/**
 * 履歷編輯畫面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeEditorScreen(
    resumeId: String,
    onNavigateBack: () -> Unit,
    onNavigateToPdfPreview: (String) -> Unit,
    viewModel: ResumeViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var education by remember { mutableStateOf(emptyList<Education>()) }
    var workExperience by remember { mutableStateOf(emptyList<WorkExperience>()) }
    var achievements by remember { mutableStateOf(emptyList<String>()) }

    val currentResume by viewModel.getResumeById(resumeId).collectAsState(initial = null)

    LaunchedEffect(currentResume) {
        currentResume?.let { resume ->
            name = resume.name
            val resumeData = Gson().fromJson(resume.templateData, ResumeData::class.java)
            phone = resumeData.phone ?: ""
            email = resumeData.email ?: ""
            summary = resumeData.summary ?: ""
            skills = resumeData.skills?.joinToString(", ") ?: ""
            education = resumeData.education ?: emptyList()
            workExperience = resumeData.workExperience ?: emptyList()
            achievements = resumeData.achievements ?: emptyList()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (resumeId == "new") "創建新履歷" else "編輯履歷",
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        try {
                            val resumeData = ResumeData(
                                name = name,
                                phone = phone,
                                email = email,
                                summary = summary,
                                skills = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                education = education,
                                workExperience = workExperience,
                                achievements = achievements
                            )
                            
                            val pdfGenerator = PdfGenerator(context)
                            val fileName = "${name}_履歷_${System.currentTimeMillis()}.pdf"
                            val result = pdfGenerator.generateResumePdf(resumeData, fileName)
                            
                            result.fold(
                                onSuccess = { file ->
                                    // 分享 PDF 文件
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
                                    context.startActivity(Intent.createChooser(shareIntent, "分享履歷 PDF"))
                                    
                                    snackbarHostState.showSnackbar("PDF 已生成並保存到下載文件夾")
                                },
                                onFailure = { error ->
                                    snackbarHostState.showSnackbar("PDF 生成失敗: ${error.localizedMessage}")
                                }
                            )
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("PDF 生成失敗: ${e.localizedMessage}")
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "生成 PDF")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 個人信息編輯
            item {
                PersonalInformationSection(
                    name = name,
                    onNameChange = { name = it },
                    phone = phone,
                    onPhoneChange = { phone = it },
                    email = email,
                    onEmailChange = { email = it },
                    summary = summary,
                    onSummaryChange = { summary = it }
                )
            }

            // 教育背景
            item {
                EducationSection(
                    education = education,
                    onEducationChange = { education = it }
                )
            }

            // 工�?經�?
            item {
                WorkExperienceSection(
                    workExperience = workExperience,
                    onWorkExperienceChange = { workExperience = it }
                )
            }

            // 技能
            item {
                SkillsSection(
                    skills = skills,
                    onSkillsChange = { skills = it }
                )
            }

            // 成就
            item {
                AchievementsSection(
                    achievements = achievements,
                    onAchievementsChange = { achievements = it }
                )
            }

            // 保存按鈕
            item {
                GlassButton(
                    text = "保存履歷",
                    onClick = {
                        scope.launch {
                            val updatedResumeData = ResumeData(
                                name = name,
                                email = email,
                                phone = phone,
                                summary = summary,
                                education = education,
                                workExperience = workExperience,
                                skills = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                achievements = achievements
                            )
                            if (resumeId == "new") {
                                viewModel.createResume(updatedResumeData)
                                snackbarHostState.showSnackbar("新履歷已創建成功")
                            } else {
                                viewModel.updateResume(resumeId, updatedResumeData)
                                snackbarHostState.showSnackbar("履歷已更新")
                            }
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    icon = Icons.Default.Save,
                    cornerRadius = 16.dp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalInformationSection(
    name: String,
    onNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    summary: String,
    onSummaryChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "個人信息",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("姓�?") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = { Text("電話") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    label = { Text("電子郵箱") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }
            OutlinedTextField(
                value = summary,
                onValueChange = onSummaryChange,
                label = { Text("個人簡介") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationSection(
    education: List<Education>,
    onEducationChange: (List<Education>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "教育背景",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            education.forEachIndexed { index, edu ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = edu.institution,
                        onValueChange = { newValue ->
                            onEducationChange(education.toMutableList().apply {
                                this[index] = edu.copy(institution = newValue)
                            })
                        },
                        label = { Text("學校名稱") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = edu.degree,
                            onValueChange = { newValue ->
                                onEducationChange(education.toMutableList().apply {
                                    this[index] = edu.copy(degree = newValue)
                                })
                            },
                            label = { Text("學�?") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = edu.field ?: "",
                            onValueChange = { newValue ->
                                onEducationChange(education.toMutableList().apply {
                                    this[index] = edu.copy(field = newValue)
                                })
                            },
                            label = { Text("專業") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Divider()
                }
            }
            Button(
                onClick = { onEducationChange(education + Education("", "", "", "", "", "", "")) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加教育", tint = MaterialTheme.colorScheme.onSecondary)
                Spacer(Modifier.width(8.dp))
                Text("添加教育背景", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkExperienceSection(
    workExperience: List<WorkExperience>,
    onWorkExperienceChange: (List<WorkExperience>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "工�?經�?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            workExperience.forEachIndexed { index, work ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = work.company,
                        onValueChange = { newValue ->
                            onWorkExperienceChange(workExperience.toMutableList().apply {
                                this[index] = work.copy(company = newValue)
                            })
                        },
                        label = { Text("公司名稱") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    OutlinedTextField(
                        value = work.position,
                        onValueChange = { newValue ->
                            onWorkExperienceChange(workExperience.toMutableList().apply {
                                this[index] = work.copy(position = newValue)
                            })
                        },
                        label = { Text("職位") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = work.startDate ?: "",
                            onValueChange = { newValue ->
                                onWorkExperienceChange(workExperience.toMutableList().apply {
                                    this[index] = work.copy(startDate = newValue)
                                })
                            },
                            label = { Text("開始日期") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        OutlinedTextField(
                            value = work.endDate ?: "",
                            onValueChange = { newValue ->
                                onWorkExperienceChange(workExperience.toMutableList().apply {
                                    this[index] = work.copy(endDate = newValue)
                                })
                            },
                            label = { Text("結束日期") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                    OutlinedTextField(
                        value = work.description ?: "",
                        onValueChange = { newValue ->
                            onWorkExperienceChange(workExperience.toMutableList().apply {
                                this[index] = work.copy(description = newValue)
                            })
                        },
                        label = { Text("工作描述") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Divider()
                }
            }
            Button(
                onClick = { onWorkExperienceChange(workExperience + WorkExperience("", "", "", "", "", null)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添�?工�?經�?", tint = MaterialTheme.colorScheme.onSecondary)
                Spacer(Modifier.width(8.dp))
                Text("添�?工�?經�?", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillsSection(
    skills: String,
    onSkillsChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "預覽",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = skills,
                onValueChange = onSkillsChange,
                label = { Text("技能(以逗號分隔)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsSection(
    achievements: List<String>,
    onAchievementsChange: (List<String>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "成就",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            achievements.forEachIndexed { index, achievement ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = achievement,
                        onValueChange = { newValue ->
                            onAchievementsChange(achievements.toMutableList().apply {
                                this[index] = newValue
                            })
                        },
                        label = { Text("成就描述") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    IconButton(onClick = {
                        onAchievementsChange(achievements.toMutableList().apply { removeAt(index) })
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "刪除成就", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Button(
                onClick = { onAchievementsChange(achievements + "") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加成就", tint = MaterialTheme.colorScheme.onSecondary)
                Spacer(Modifier.width(8.dp))
                Text("添加成就", color = MaterialTheme.colorScheme.onSecondary)
            }
        }
    }
}
