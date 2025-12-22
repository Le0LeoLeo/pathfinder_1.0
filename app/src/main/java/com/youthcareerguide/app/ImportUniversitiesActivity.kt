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
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.firebase.BulkUniversityImporter
import com.youthcareerguide.app.firebase.BulkImageUrlUpdater
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import kotlinx.coroutines.launch

/**
 * 大學資料導入 Activity
 * 
 * 用於從 JSON 文件批量導入大學資料
 */
class ImportUniversitiesActivity : ComponentActivity() {
    
    private lateinit var importer: BulkUniversityImporter
    private lateinit var imageUpdater: BulkImageUrlUpdater
    private lateinit var universityRepo: FirebaseUniversityRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        importer = BulkUniversityImporter(context = this)
        imageUpdater = BulkImageUrlUpdater(context = this)
        universityRepo = FirebaseUniversityRepository(FirebaseFirestore.getInstance(), this)
        
        setContent {
            YouthCareerGuideTheme {
                ImportUniversitiesScreen(
                    onImport = { filePath, clearExisting ->
                        importUniversities(filePath, clearExisting)
                    },
                    onUpdateImages = { filePath, clearExistingCampus ->
                        updateImageUrls(filePath, clearExistingCampus)
                    },
                    onListAll = { listAllUniversities() },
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

    private fun updateImageUrls(filePath: String, clearExistingCampus: Boolean) {
        lifecycleScope.launch {
            try {
                val result = imageUpdater.updateFromJson(filePath, clearExistingCampus)
                result.onSuccess { count ->
                    Toast.makeText(
                        this@ImportUniversitiesActivity,
                        "✅ 成功更新 $count 筆圖片 URL！",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { error ->
                    Toast.makeText(
                        this@ImportUniversitiesActivity,
                        "❌ 更新失敗: ${error.message}",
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

    private fun listAllUniversities() {
        lifecycleScope.launch {
            Log.d("ImportUniversitiesActivity", "Listing all universities...")
            val result = universityRepo.getAllUniversities(limit = 2000, forceRefresh = true)
            if (result is com.youthcareerguide.core.common.Result.Success) {
                val universities = result.data
                if (universities.isNotEmpty()) {
                    Log.d("ImportUniversitiesActivity", "--- University List (${universities.size}) ---")
                    universities.sortedBy { it.name }.forEach { uni ->
                        Log.d("ImportUniversitiesActivity", "Name: ${uni.name}, ID: ${uni.id}")
                    }
                    Log.d("ImportUniversitiesActivity", "--- End of List ---")
                    Toast.makeText(this@ImportUniversitiesActivity, "列出 ${universities.size} 所大學，請查看 Logcat", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@ImportUniversitiesActivity, "資料庫中沒有大學", Toast.LENGTH_SHORT).show()
                }
            } else if (result is com.youthcareerguide.core.common.Result.Error) {
                Toast.makeText(this@ImportUniversitiesActivity, "獲取列表失敗: ${result.exception.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportUniversitiesScreen(
    onImport: (filePath: String, clearExisting: Boolean) -> Unit,
    onUpdateImages: (filePath: String, clearExistingCampus: Boolean) -> Unit,
    onListAll: () -> Unit,
    onBack: () -> Unit
) {
    var filePath by remember { 
        mutableStateOf("C:\\Users\\acer\\OneDrive\\Desktop\\大學json.txt") 
    }
    var clearExisting by remember { mutableStateOf(true) }
    var isImporting by remember { mutableStateOf(false) }

    // 圖片 URL 批次更新用
    var imageFilePath by remember { 
        mutableStateOf("C:\\Users\\acer\\OneDrive\\Desktop\\university_images.json") 
    }
    var clearExistingCampusImages by remember { mutableStateOf(true) }
    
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

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // ================= 圖片 URL 批次更新 =================
            Text(
                text = "🖼️ 圖片 URL 批量更新",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = imageFilePath,
                onValueChange = { imageFilePath = it },
                label = { Text("圖片 JSON 檔案路徑") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = clearExistingCampusImages,
                    onCheckedChange = { clearExistingCampusImages = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("覆蓋既有 campus 陣列（關閉則為追加）")
            }

            var isUpdatingImages by remember { mutableStateOf(false) }
            Button(
                onClick = {
                    isUpdatingImages = true
                    onUpdateImages(imageFilePath, clearExistingCampusImages)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isUpdatingImages && imageFilePath.isNotBlank()
            ) {
                if (isUpdatingImages) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("更新中...")
                } else {
                    Text("📤 批量更新圖片 URL")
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

