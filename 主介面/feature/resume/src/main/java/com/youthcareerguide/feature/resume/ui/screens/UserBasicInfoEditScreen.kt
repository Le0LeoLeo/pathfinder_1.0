package com.youthcareerguide.feature.resume.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.youthcareerguide.feature.resume.ui.viewmodel.UserBasicInfoViewModel
import com.youthcareerguide.feature.resume.ui.components.PhotoUploadDialog

/**
 * 用户基本信息编辑界面（简化版）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserBasicInfoEditScreen(
    userId: String,
    onNavigateBack: () -> Unit,
    viewModel: UserBasicInfoViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userBasicInfo by viewModel.userBasicInfo.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showPhotoUploadDialog by remember { mutableStateOf(false) }

    // 初始化
    LaunchedEffect(userId) {
        viewModel.loadUserBasicInfo(userId)
    }

    // 显示消息
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearErrorMessage()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSuccessMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("基本信息") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.saveCurrentUser() },
                        enabled = !uiState.isSaving
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Text("保存")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 照片上传
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("证件照", style = MaterialTheme.typography.titleMedium)
                            
                            // 照片预览
                            if (userBasicInfo?.photoUrl != null) {
                                Image(
                                    painter = rememberAsyncImagePainter(userBasicInfo?.photoUrl),
                                    contentDescription = "证件照",
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .border(
                                            2.dp,
                                            MaterialTheme.colorScheme.primary,
                                            CircleShape
                                        )
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .border(
                                            2.dp,
                                            MaterialTheme.colorScheme.outline,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(60.dp),
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            
                            // 上传按钮
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showPhotoUploadDialog = true }
                                ) {
                                    Icon(Icons.Default.Upload, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (userBasicInfo?.photoUrl != null) "更换照片" else "上传照片")
                                }
                                
                                if (userBasicInfo?.photoUrl != null) {
                                    OutlinedButton(
                                        onClick = { viewModel.deletePhoto() }
                                    ) {
                                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("删除")
                                    }
                                }
                            }
                        }
                    }
                }
                
                // 基本信息
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("基本信息", style = MaterialTheme.typography.titleMedium)
                            
                            OutlinedTextField(
                                value = userBasicInfo?.userName ?: "",
                                onValueChange = { viewModel.updateUserName(it) },
                                label = { Text("姓名 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            OutlinedTextField(
                                value = userBasicInfo?.email ?: "",
                                onValueChange = { viewModel.updateEmail(it) },
                                label = { Text("邮箱 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            OutlinedTextField(
                                value = userBasicInfo?.phone ?: "",
                                onValueChange = { viewModel.updatePhone(it) },
                                label = { Text("电话 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 地址信息
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("地址信息", style = MaterialTheme.typography.titleMedium)
                            
                            OutlinedTextField(
                                value = userBasicInfo?.city ?: "",
                                onValueChange = { viewModel.updateCity(it) },
                                label = { Text("城市 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            OutlinedTextField(
                                value = userBasicInfo?.postalCode ?: "",
                                onValueChange = { viewModel.updatePostalCode(it) },
                                label = { Text("邮编 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 学校信息
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("学校信息", style = MaterialTheme.typography.titleMedium)
                            
                            OutlinedTextField(
                                value = userBasicInfo?.school ?: "",
                                onValueChange = { viewModel.updateSchool(it) },
                                label = { Text("学校 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            OutlinedTextField(
                                value = userBasicInfo?.grade ?: "",
                                onValueChange = { viewModel.updateGrade(it) },
                                label = { Text("年级 *") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
        
        // 照片上传对话框
        if (showPhotoUploadDialog) {
            PhotoUploadDialog(
                currentPhotoUrl = userBasicInfo?.photoUrl,
                onDismiss = { showPhotoUploadDialog = false },
                onPhotoSelected = { uri ->
                    viewModel.uploadPhoto(uri)
                    showPhotoUploadDialog = false
                }
            )
        }
    }
}
