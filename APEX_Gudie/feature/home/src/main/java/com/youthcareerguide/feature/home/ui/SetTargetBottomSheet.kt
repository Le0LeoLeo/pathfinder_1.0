package com.youthcareerguide.feature.home.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import com.youthcareerguide.feature.home.GoalViewModel
import com.youthcareerguide.feature.home.service.GoalAnalysisService
import com.youthcareerguide.feature.home.service.GoalAnalysisResult
import java.text.SimpleDateFormat
import java.util.*

/**
 * 設定目標 BottomSheet Dialog
 * 
 * 功能：
 * - 輸入目標大學/科系（自動帶入）
 * - 選擇預計考試/面試日期（DatePicker）
 * - 輸入目前成績/強項（TextInput）
 * - 點擊「分析目標」後，調用 AI 生成里程碑
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetTargetBottomSheet(
    universityName: String,
    majorName: String = "",
    onDismiss: () -> Unit,
    onTargetSet: (Long) -> Unit, // 返回創建的目標 ID
    goalViewModel: GoalViewModel,
    goalAnalysisService: GoalAnalysisService
) {
    var targetDate by remember { mutableStateOf<Date?>(null) }
    var currentStatus by remember { mutableStateOf("") }
    var isAnalyzing by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf<GoalAnalysisResult?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // 日期格式化器
    val dateFormatter = remember { SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()) }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // 標題欄
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "設定升學目標",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "關閉",
                            tint = Color.Black
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 表單內容
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 目標大學（只讀）
                    OutlinedTextField(
                        value = universityName,
                        onValueChange = {},
                        label = { Text("目標大學") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Color(0xFF1976D2)
                            )
                        }
                    )
                    
                    // 目標科系
                    OutlinedTextField(
                        value = majorName,
                        onValueChange = {},
                        label = { Text("目標科系") },
                        readOnly = true,
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                tint = Color(0xFF1976D2)
                            )
                        }
                    )
                    
                    // 預計考試/面試日期
                    OutlinedTextField(
                        value = targetDate?.let { dateFormatter.format(it) } ?: "",
                        onValueChange = {},
                        label = { Text("預計考試/面試日期") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = Color(0xFF1976D2)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "選擇日期",
                                    tint = Color(0xFF1976D2)
                                )
                            }
                        }
                    )
                    
                    // 目前成績/強項
                    OutlinedTextField(
                        value = currentStatus,
                        onValueChange = { currentStatus = it },
                        label = { Text("目前成績/強項") },
                        placeholder = { Text("例如：數學成績 85 分，英語較弱，對程式設計有興趣...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = null,
                                tint = Color(0xFF1976D2)
                            )
                        },
                        maxLines = 4
                    )
                    
                    // 錯誤訊息
                    errorMessage?.let { error ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFEBEE)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD32F2F)
                                )
                            }
                        }
                    }
                    
                    // AI 分析結果
                    analysisResult?.let { result ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE3F2FD)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = Color(0xFF1976D2),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI 分析結果",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                                
                                // 錄取難度
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "錄取難度",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black
                                    )
                                    Surface(
                                        color = when (result.difficulty) {
                                            "簡單" -> Color(0xFF4CAF50)
                                            "中等" -> Color(0xFFFF9800)
                                            "困難" -> Color(0xFFD32F2F)
                                            else -> Color(0xFF757575)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = result.difficulty,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                
                                // 難度分析
                                Text(
                                    text = result.difficultyAnalysis,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Black
                                )
                                
                                Divider()
                                
                                // 里程碑列表
                                Text(
                                    text = "學習里程碑",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                result.milestones.forEach { (name, weight) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "$weight%",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1976D2)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 底部按鈕
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 分析目標按鈕
                    Button(
                        onClick = {
                            if (targetDate == null) {
                                errorMessage = "請選擇預計考試/面試日期"
                                return@Button
                            }
                            if (currentStatus.isBlank()) {
                                errorMessage = "請輸入目前成績/強項"
                                return@Button
                            }
                            
                            isAnalyzing = true
                            errorMessage = null
                            
                            // 調用 AI 分析
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                val result = goalAnalysisService.analyzeTarget(
                                    universityName = universityName,
                                    majorName = majorName,
                                    currentStatus = currentStatus
                                )
                                
                                result.fold(
                                    onSuccess = { analysis ->
                                        analysisResult = analysis
                                        isAnalyzing = false
                                    },
                                    onFailure = { error ->
                                        errorMessage = "AI 分析失敗：${error.message}"
                                        isAnalyzing = false
                                    }
                                )
                            }
                        },
                        enabled = !isAnalyzing && targetDate != null && currentStatus.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("分析中...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("分析目標")
                        }
                    }
                    
                    // 確認設定按鈕
                    Button(
                        onClick = {
                            if (targetDate == null) {
                                errorMessage = "請選擇預計考試/面試日期"
                                return@Button
                            }
                            if (analysisResult == null) {
                                errorMessage = "請先點擊「分析目標」生成里程碑"
                                return@Button
                            }
                            
                            // 創建目標
                            goalViewModel.createTarget(
                                universityName = universityName,
                                majorName = majorName,
                                targetDate = targetDate!!,
                                currentStatus = currentStatus,
                                difficultyAnalysis = analysisResult!!.difficultyAnalysis
                            )
                            
                            // 等待目標創建完成，然後創建里程碑
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                kotlinx.coroutines.delay(500) // 等待目標創建
                                val activeTarget = goalViewModel.activeTarget.value
                                activeTarget?.let { target ->
                                    goalViewModel.createMilestonesFromAI(
                                        targetId = target.id,
                                        milestones = analysisResult!!.milestones
                                    )
                                    
                                    onTargetSet(target.id)
                                    onDismiss()
                                }
                            }
                        },
                        enabled = analysisResult != null && targetDate != null,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("確認設定")
                    }
                }
            }
        }
    }
    
    // 日期選擇器（使用 Android 原生 DatePickerDialog）
    if (showDatePicker) {
        // 注意：這裡需要使用 Android 原生的 DatePickerDialog
        // 在 Compose 中，可以通過 LocalContext 獲取 Context
        val context = androidx.compose.ui.platform.LocalContext.current
        val calendar = Calendar.getInstance()
        targetDate?.let { calendar.time = it }
        
        LaunchedEffect(showDatePicker) {
            if (showDatePicker) {
                android.app.DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val selectedDate = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth)
                        }
                        targetDate = selectedDate.time
                        showDatePicker = false
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        }
    }
}

