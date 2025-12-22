package com.youthcareerguide.feature.university

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * 大學選擇頁面
 *
 * 包含表單式輸入和表格化輸出
 */
@Composable
fun UniversitySelectionScreen(
    // viewModel: UniversitySelectionViewModel = hiltViewModel() // 稍後會加入
) {
    var formData by remember { mutableStateOf(UniversitySelectionFormData()) }
    val recommendations by remember { mutableStateOf<UniversityRecommendations?>(null) }
    var showForm by remember { mutableStateOf(false) } // 控制表單是否顯示

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // 歡迎語和主按鈕
        if (!showForm) {
            WelcomeMessage {
                showForm = true // 點擊按鈕後，顯示表單
            }
        }

        // 根據 showForm 狀態，顯示表單或推薦結果
        if (showForm) {
            if (recommendations == null) {
                // 1. 表單式輸入
                UniversitySelectionForm(formData = formData, onFormDataChange = { formData = it })
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { 
                    // TODO: 呼叫 ViewModel 根據 formData 獲取推薦
                }) {
                    Text("獲取大學推薦")
                }
            } else {
                // 2. 表格化輸出
                recommendations?.let { UniversityRecommendationTable(recommendations = it) }
            }
        }

        // 通用聊天輸入框（模擬）
        Spacer(modifier = Modifier.weight(1f))
        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("輸入您的問題...") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun WelcomeMessage(onShowForm: () -> Unit) {
    Column {
        Text("您好！我可以為您提供數據分析、升學路徑等資訊。")
        Text("您可以直接提問，或使用下方的快捷功能。")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onShowForm) {
            Text("🚀 智能填表推薦")
        }
        // TODO: 添加熱門問題按鈕
    }
}

@Composable
private fun UniversitySelectionForm(
    formData: UniversitySelectionFormData,
    onFormDataChange: (UniversitySelectionFormData) -> Unit
) {
    Column {
        OutlinedTextField(
            value = formData.currentScore.toString(),
            onValueChange = { onFormDataChange(formData.copy(currentScore = it.toIntOrNull() ?: 0)) },
            label = { Text("目前分數/排名") },
            modifier = Modifier.fillMaxWidth()
        )
        // TODO: 繼續添加其他表單欄位，如偏好城市、文理科等
    }
}

@Composable
private fun UniversityRecommendationTable(recommendations: UniversityRecommendations) {
    LazyColumn {
        item {
            Text("🎯 衝一衝 (高風險)", style = MaterialTheme.typography.titleMedium)
        }
        items(recommendations.reach) {
            RecommendationRow(recommendation = it)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("🎯 穩一穩 (適中)", style = MaterialTheme.typography.titleMedium)
        }
        items(recommendations.target) {
            RecommendationRow(recommendation = it)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text("🎯 保一保 (低風險)", style = MaterialTheme.typography.titleMedium)
        }
        items(recommendations.safety) {
            RecommendationRow(recommendation = it)
        }
    }
}

@Composable
private fun RecommendationRow(recommendation: UniversityRecommendation) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(recommendation.name, modifier = Modifier.weight(1f))
        Text(recommendation.recommendedMajor, modifier = Modifier.weight(1f))
        Text("${recommendation.admissionRate}%", modifier = Modifier.weight(0.5f))
        Text(recommendation.city, modifier = Modifier.weight(0.5f))
        Row(modifier = Modifier.weight(1f)) {
            recommendation.advantageTags.forEach { tag ->
                Surface(
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Text(tag, modifier = Modifier.padding(4.dp))
                }
            }
        }
    }
}

