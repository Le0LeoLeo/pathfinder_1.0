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
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.firebase.BulkUniversityImporter
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import kotlinx.coroutines.launch

/**
 * 大學資料導入 Activity
 * 
 * 用於從 JSON 文件批量導入大學資料
 */
class ImportUniversitiesActivity : ComponentActivity() {
    
    private lateinit var importer: BulkUniversityImporter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        importer = BulkUniversityImporter(context = this)
        
        setContent {
            YouthCareerGuideTheme {
                ImportUniversitiesScreen(
                    onImport = { filePath, clearExisting ->
                        importUniversities(filePath, clearExisting)
                    },
                    onBack = { finish() }
                )
            }
        }
    }
    
    private fun importUniversities(filePath: String, clearExisting: Boolean) {
        lifecycleScope.launch {
            try {
                val result = importer.importFromJsonFile(filePath, clearExisting)
                
                result.onSuccess { count ->
                    Toast.makeText(
                        this@ImportUniversitiesActivity,
                        "✅ 成功導入 $count 所大學！",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { error ->
                    Toast.makeText(
                        this@ImportUniversitiesActivity,
                        "❌ 導入失敗: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ImportUniversitiesActivity,
                    "❌ 發生錯誤: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportUniversitiesScreen(
    onImport: (filePath: String, clearExisting: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var filePath by remember { 
        mutableStateOf("C:\\Users\\acer\\OneDrive\\Desktop\\大學json.txt") 
    }
    var clearExisting by remember { mutableStateOf(true) }
    var isImporting by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("批量導入大學資料") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 標題
            Text(
                text = "📊 大學資料批量導入工具",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Text(
                text = "從 JSON 文件批量導入大學資料到 Firebase",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 文件路徑輸入
            OutlinedTextField(
                value = filePath,
                onValueChange = { filePath = it },
                label = { Text("JSON 文件路徑") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            // 清空選項
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = clearExisting,
                    onCheckedChange = { clearExisting = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("先清空現有資料")
            }
            
            // 警告訊息
            if (clearExisting) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠️",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "警告：將刪除所有現有大學資料！",
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 導入按鈕
            Button(
                onClick = {
                    isImporting = true
                    onImport(filePath, clearExisting)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isImporting && filePath.isNotBlank()
            ) {
                if (isImporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("導入中...")
                } else {
                    Text("🚀 開始導入")
                }
            }
            
            // 說明
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📝 使用說明",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "1. 確認 JSON 文件路徑正確",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. 選擇是否清空現有資料",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. 點擊「開始導入」按鈕",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "4. 等待導入完成（可能需要幾分鐘）",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "5. 查看 Logcat 獲取詳細進度",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

