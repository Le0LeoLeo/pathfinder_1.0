package com.youthcareerguide.app.debug

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.youthcareerguide.app.firebase.FirebaseDataFormatFixer
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import kotlinx.coroutines.launch

/**
 * Firebase 數據診斷工具 Activity
 * 
 * 功能：
 * 1. 診斷 Firebase 數據格式問題
 * 2. 自動修復格式錯誤
 * 3. 查看原始數據結構
 * 
 * 使用方法：
 * adb shell am start -n com.youthcareerguide.app/.debug.FirebaseDataDiagnosticActivity
 */
class FirebaseDataDiagnosticActivity : ComponentActivity() {
    
    companion object {
        private const val TAG = "FirebaseDataDiagnostic"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                FirebaseDataDiagnosticScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirebaseDataDiagnosticScreen() {
    val scope = rememberCoroutineScope()
    val fixer = remember { FirebaseDataFormatFixer() }
    
    var isLoading by remember { mutableStateOf(false) }
    var logMessages by remember { mutableStateOf(listOf<String>()) }
    var diagnosisResult by remember { mutableStateOf<Map<String, List<String>>?>(null) }
    
    fun addLog(message: String) {
        logMessages = logMessages + message
        Log.d("FirebaseDataDiagnostic", message)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Firebase 數據診斷工具") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 說明卡片
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "診斷工具說明",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "此工具可以檢查和修復 Firebase 中的數據格式問題，例如：\n" +
                                "• metadata.disciplines 從字符串轉換為數組\n" +
                                "• tuition 金額從字符串轉換為數字\n" +
                                "• 檢查必需字段是否存在",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // 操作按鈕
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            logMessages = emptyList()
                            addLog("🔍 開始診斷...")
                            
                            val result = fixer.diagnoseAllUniversities()
                            result.onSuccess { issues ->
                                if (issues.isEmpty()) {
                                    addLog("✅ 所有大學數據格式正確!")
                                } else {
                                    addLog("⚠️ 發現 ${issues.size} 所大學存在問題:")
                                    issues.forEach { (university, problemList) ->
                                        addLog("  ❌ $university")
                                        problemList.forEach { problem ->
                                            addLog("     - $problem")
                                        }
                                    }
                                }
                                diagnosisResult = issues
                            }.onFailure { error ->
                                addLog("❌ 診斷失敗: ${error.message}")
                            }
                            
                            isLoading = false
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("診斷數據")
                }
                
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            logMessages = emptyList()
                            addLog("🔧 開始修復...")
                            
                            val result = fixer.fixAllUniversities()
                            result.onSuccess { count ->
                                addLog("✅ 修復完成! 共修復 $count 所大學")
                                addLog("建議重新運行診斷以確認")
                            }.onFailure { error ->
                                addLog("❌ 修復失敗: ${error.message}")
                            }
                            
                            isLoading = false
                        }
                    },
                    enabled = !isLoading && diagnosisResult != null && diagnosisResult!!.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("自動修復")
                }
            }
            
            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        logMessages = emptyList()
                        addLog("📊 讀取原始數據...")
                        
                        val result = fixer.showUniversityRawData()
                        result.onSuccess { data ->
                            addLog(data)
                        }.onFailure { error ->
                            addLog("❌ 讀取失敗: ${error.message}")
                        }
                        
                        isLoading = false
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("查看原始數據（第一所大學）")
            }
            
            // 診斷結果摘要
            if (diagnosisResult != null) {
                Card(
                    colors = if (diagnosisResult!!.isEmpty()) {
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    } else {
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = if (diagnosisResult!!.isEmpty()) "✅ 診斷結果：全部正常" else "⚠️ 診斷結果：發現問題",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (diagnosisResult!!.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "共 ${diagnosisResult!!.size} 所大學存在格式問題",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            
            // 日誌顯示
            if (logMessages.isNotEmpty()) {
                Card {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "診斷日誌",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = { logMessages = emptyList() }) {
                                Text("清除")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 400.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                logMessages.forEach { message ->
                                    Text(
                                        text = message,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // 加載指示器
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

