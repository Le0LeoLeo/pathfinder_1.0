package com.youthcareerguide.app

import android.os.Bundle
import android.util.Log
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
 * 自動導入大學資料 Activity
 * 
 * 啟動後自動執行導入操作
 */
class AutoImportActivity : ComponentActivity() {
    
    companion object {
        private const val TAG = "AutoImportActivity"
        private const val JSON_FILE_PATH = "/storage/emulated/0/Download/大學json.txt"
    }
    
    private lateinit var importer: BulkUniversityImporter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        importer = BulkUniversityImporter(context = this)
        
        setContent {
            YouthCareerGuideTheme {
                AutoImportScreen()
            }
        }
        
        // 自動開始導入
        startImport()
    }
    
    private fun startImport() {
        lifecycleScope.launch {
            try {
                Log.d(TAG, "🚀 開始自動導入...")
                
                // 嘗試多個可能的文件路徑
                val possiblePaths = listOf(
                    "/storage/emulated/0/Download/大學json.txt",
                    "/storage/emulated/0/Documents/大學json.txt",
                    "/sdcard/Download/大學json.txt",
                    "/sdcard/Documents/大學json.txt",
                    "${getExternalFilesDir(null)}/大學json.txt"
                )
                
                var success = false
                var lastError: Throwable? = null
                
                for (path in possiblePaths) {
                    Log.d(TAG, "嘗試路徑: $path")
                    
                    val result = importer.importFromJsonFile(
                        jsonFilePath = path,
                        clearExisting = true
                    )
                    
                    result.onSuccess { count ->
                        success = true
                        val message = "✅ 成功導入 $count 所大學！"
                        Log.d(TAG, message)
                        Toast.makeText(this@AutoImportActivity, message, Toast.LENGTH_LONG).show()
                        return@launch
                    }.onFailure { error ->
                        lastError = error
                        Log.w(TAG, "路徑 $path 失敗: ${error.message}")
                    }
                }
                
                if (!success) {
                    val errorMessage = "❌ 所有路徑都失敗了。\n最後錯誤: ${lastError?.message}\n\n請將 大學json.txt 複製到 Download 資料夾"
                    Log.e(TAG, errorMessage)
                    Toast.makeText(this@AutoImportActivity, errorMessage, Toast.LENGTH_LONG).show()
                }
                
            } catch (e: Exception) {
                val errorMessage = "❌ 導入失敗: ${e.message}"
                Log.e(TAG, errorMessage, e)
                Toast.makeText(this@AutoImportActivity, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
fun AutoImportScreen() {
    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp)
                )
                
                Text(
                    text = "正在導入大學資料...",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Text(
                    text = "請查看 Logcat 獲取詳細進度",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📝 提示",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "1. 請將 大學json.txt 複製到手機的 Download 資料夾",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "2. 導入過程可能需要幾分鐘",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "3. 完成後會顯示 Toast 訊息",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

