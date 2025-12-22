package com.youthcareerguide.app.interview

import android.os.Bundle
import androidx.activity.compose.setContent
import com.youthcareerguide.app.BaseComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.core.data.database.AppDatabase
import kotlinx.coroutines.launch
import com.youthcareerguide.core.data.model.InterviewLog
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InterviewLogsActivity : BaseComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    InterviewLogsScreen()
                }
            }
        }
    }
}

@Composable
private fun InterviewLogsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = AppDatabase.getDatabase(context).interviewLogDao()
    val logs by dao.getAllLogsFlow()
        .map { it.sortedByDescending { log -> log.startedAt } }
        .collectAsState(initial = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "面試紀錄",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(logs) { log ->
                InterviewLogItem(log = log)
            }
        }
    }
}

@Composable
private fun InterviewLogItem(log: InterviewLog) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val showConfirm = remember { mutableStateOf(false) }
    val date = rememberFormattedDate(log.startedAt)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = android.content.Intent(context, InterviewDetailActivity::class.java)
                intent.putExtra("log_id", log.id)
                context.startActivity(intent)
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
	) {
		Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "模式：${log.mode}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium)
                )
                IconButton(onClick = { showConfirm.value = true }) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "刪除記錄")
                }
            }
            Text(
                text = "開始時間：$date",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp)
            )
            if (!log.status.isNullOrEmpty()) {
                Text(
                    text = "狀態：${log.status}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp)
                )
            }
            if (!log.notes.isNullOrEmpty()) {
                Text(
                    text = "備註：${log.notes}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp)
                )
		}
        if (showConfirm.value) {
            AlertDialog(
                onDismissRequest = { showConfirm.value = false },
                title = { Text(text = "刪除面試記錄") },
                text = { Text(text = "確定要刪除此筆記錄與相關音訊與訊息嗎？此動作無法復原。") },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        showConfirm.value = false
                        // 執行刪除（資料庫與本地檔案）
                        scope.launch {
							kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
								try {
									// 刪除資料庫資料
									db.interviewAudioDao().clearByLogId(log.id)
									db.interviewMessageDao().clearByLogId(log.id)
									db.interviewLogDao().deleteById(log.id)
									// 刪除本地音訊資料夾
									val dir = java.io.File(context.filesDir, "interviews/${log.id}")
									if (dir.exists()) dir.deleteRecursively()
								} catch (_: Exception) {
								}
							}
						}
                    }) { Text("刪除") }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showConfirm.value = false }) {
                        Text("取消")
                    }
                }
            )
        }
        }
    }
}

@Composable
private fun rememberFormattedDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}


