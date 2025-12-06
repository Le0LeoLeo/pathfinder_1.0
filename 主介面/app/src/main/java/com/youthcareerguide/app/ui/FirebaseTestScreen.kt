package com.youthcareerguide.app.ui

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.youthcareerguide.app.di.RepositoryProvider
import com.youthcareerguide.app.firebase.FirebaseDataImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Firebase 測試畫面
 * 用於測試 Firebase Firestore 連接和數據載入
 */
@Composable
fun FirebaseTestScreen() {
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("點擊按鈕測試 Firebase 連接") }
    var universities by remember { mutableStateOf<List<String>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = remember { RepositoryProvider.getUniversityRepository(context) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Firebase Firestore 測試",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Divider()
        
        // 狀態訊息
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = statusMessage,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        
        // 測試按鈕
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        isLoading = true
                        statusMessage = "🔍 檢查 Firestore 數據..."
                        
                        try {
                            val importer = FirebaseDataImporter()
                            val hasData = importer.hasData()
                            
                            statusMessage = if (hasData) {
                                "✅ Firestore 已有數據"
                            } else {
                                "⚠️ Firestore 無數據"
                            }
                        } catch (e: Exception) {
                            statusMessage = "❌ 錯誤: ${e.message}"
                            Log.e("FirebaseTest", "Error checking data", e)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("檢查數據")
            }
            
            Button(
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        isLoading = true
                        statusMessage = "📦 開始導入測試數據..."
                        
                        try {
                            val importer = FirebaseDataImporter()
                            val result = importer.importSampleData()
                            
                            result.fold(
                                onSuccess = { count ->
                                    statusMessage = "✅ 成功導入 $count 所大學"
                                },
                                onFailure = { error ->
                                    statusMessage = "❌ 導入失敗: ${error.message}"
                                    Log.e("FirebaseTest", "Import failed", error)
                                }
                            )
                        } catch (e: Exception) {
                            statusMessage = "❌ 錯誤: ${e.message}"
                            Log.e("FirebaseTest", "Error importing", e)
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("導入數據")
            }
        }
        
        Button(
            onClick = {
                scope.launch(Dispatchers.IO) {
                    isLoading = true
                    statusMessage = "📥 載入大學列表..."
                    universities = emptyList()
                    
                    try {
                        val result = repository.getAll(limit = 20)
                        
                        when (result) {
                            is com.youthcareerguide.core.common.Result.Success -> {
                                val list = result.data
                                universities = list.map { "${it.name} (${it.city})" }
                                statusMessage = "✅ 成功載入 ${list.size} 所大學"
                            }
                            is com.youthcareerguide.core.common.Result.Error -> {
                                val error = result.exception
                                statusMessage = "❌ 載入失敗: ${error.message}"
                                Log.e("FirebaseTest", "Load failed", error)
                            }
                            is com.youthcareerguide.core.common.Result.Loading -> {
                                statusMessage = "⏳ 正在載入..."
                            }
                        }
                    } catch (e: Exception) {
                        statusMessage = "❌ 錯誤: ${e.message}"
                        Log.e("FirebaseTest", "Error loading", e)
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("載入大學列表")
        }
        
        // 載入指示器
        if (isLoading) {
            CircularProgressIndicator()
        }
        
        // 大學列表
        if (universities.isNotEmpty()) {
            Divider()
            
            Text(
                text = "大學列表 (${universities.size})",
                style = MaterialTheme.typography.titleMedium
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(universities) { university ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = university,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

