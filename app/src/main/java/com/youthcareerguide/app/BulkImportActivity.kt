package com.youthcareerguide.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.firebase.BulkUniversityData
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 批量導入大學資料的 Activity
 * 使用硬編碼的方式導入 300 所大學
 */
@AndroidEntryPoint
class BulkImportActivity : ComponentActivity() {
    
    @Inject
    lateinit var firestore: FirebaseFirestore
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                BulkImportScreen(
                    firestore = firestore,
                    onComplete = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkImportScreen(
    firestore: FirebaseFirestore,
    onComplete: () -> Unit
) {
    var isImporting by remember { mutableStateOf(false) }
    var importResult by remember { mutableStateOf<String?>(null) }
    var clearExisting by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("批量導入大學資料") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isImporting) {
                // 導入中
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "正在導入 18 所大學資料（含圖片URL）...",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "這可能需要幾分鐘，請耐心等待",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (importResult != null) {
                // 導入完成
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (importResult!!.contains("成功")) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (importResult!!.contains("成功")) "✅ 導入成功" else "❌ 導入失敗",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (importResult!!.contains("成功")) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = importResult!!,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (importResult!!.contains("成功")) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("完成")
                }
            } else {
                // 初始狀態
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "📊 批量導入大學資料",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "• 共 18 所大學\n• 包含完整資訊（地址、聯絡方式、排名、學費等）\n• 包含圖片URL（Logo、校園照片、縮略圖）\n• 使用硬編碼方式，穩定可靠",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = clearExisting,
                                onCheckedChange = { clearExisting = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "先清空現有資料",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = {
                        isImporting = true
                        scope.launch {
                            try {
                                val result = BulkUniversityData.importAllUniversities(
                                    firestore = firestore,
                                    clearExisting = clearExisting
                                )
                                
                                if (result.isSuccess) {
                                    val count = result.getOrNull() ?: 0
                                    importResult = "成功導入 $count 所大學！"
                                } else {
                                    importResult = "導入失敗：${result.exceptionOrNull()?.message}"
                                }
                            } catch (e: Exception) {
                                importResult = "導入失敗：${e.message}"
                            } finally {
                                isImporting = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isImporting
                ) {
                    Text("🚀 開始導入")
                }
            }
        }
    }
}

