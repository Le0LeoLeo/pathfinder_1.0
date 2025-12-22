package com.youthcareerguide.feature.ai_assistant

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
// 移除不存在的模組引用
// import com.youthcareerguide.feature.careeradvice.navigation.CareerAdviceDestinations
// import com.youthcareerguide.feature.careerplanning.navigation.CareerPlanningDestinations
import com.youthcareerguide.feature.university.navigation.UniversityDestinations

/**
 * AI 助手頁面
 */
@Composable
fun AiAssistantScreen(navController: NavController) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF5F5F5)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 顶部标题区
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "AI 助手",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "智能職業規劃助手，為您提供專業建議",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // 服务卡片区域
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AiServiceCard(
                    title = "職業建議",
                    description = "診斷與解惑，獲取具體話術",
                    icon = "📋",
                    onClick = { 
                        Toast.makeText(context, "職業建議功能開發中...", Toast.LENGTH_SHORT).show()
                        // TODO: 實現職業建議功能
                        // navController.navigate(CareerAdviceDestinations.ENTRY_ROUTE) 
                    }
                )

                AiServiceCard(
                    title = "升學咨詢",
                    description = "數據匹配與分析，獲取三梯度推薦",
                    icon = "🎓",
                    onClick = { navController.navigate(UniversityDestinations.SELECTION_ROUTE) }
                )

                AiServiceCard(
                    title = "職涯規劃",
                    description = "路徑規劃與願景，生成時間軸與SWOT",
                    icon = "🗺️",
                    onClick = { 
                        Toast.makeText(context, "職涯規劃功能開發中...", Toast.LENGTH_SHORT).show()
                        // TODO: 實現職涯規劃功能
                        // navController.navigate(CareerPlanningDestinations.INTERVIEW_ROUTE) 
                    }
                )

                AiServiceCard(
                    title = "心理輔導",
                    description = "獲取個性化的職業發展建議",
                    icon = "💡",
                    onClick = {
                        Toast.makeText(context, "正在打開 AI 心理輔導...", Toast.LENGTH_SHORT).show()
                        // context.startActivity(
                        //     Intent(context, com.youthcareerguide.app.ui.ai_assistant.AiChatActivity::class.java)
                        // )
                    }
                )

                AiServiceCard(
                    title = "面試準備",
                    description = "AI 面試問題練習和建議",
                    icon = "💬",
                    onClick = {
                        Toast.makeText(context, "正在打開 AI 面試準備...", Toast.LENGTH_SHORT).show()
                        // context.startActivity(
                        //     Intent(context, com.youthcareerguide.app.ui.ai_assistant.AiChatActivity::class.java).apply {
                        //         putExtra("mode", "interview")
                        //     }
                        // )
                    }
                )
            }
        }
    }
}

/**
 * AI 服务卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiServiceCard(
    title: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color(0xFFF3E5F5),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 文字内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF49454F)
                )
            }

            // 箭头图标
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "前往",
                tint = Color(0xFF49454F)
            )
        }
    }
}


