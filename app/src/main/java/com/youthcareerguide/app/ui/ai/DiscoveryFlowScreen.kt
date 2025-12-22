package com.youthcareerguide.app.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youthcareerguide.app.R
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.home.HomeViewModel
import com.youthcareerguide.feature.home.InspirationCard
import com.youthcareerguide.feature.home.InspirationType

/**
 * 發現流 Compose 屏幕
 * 使用瀑布流設計展示職業探索內容
 */
@Composable
fun DiscoveryFlowScreen(
    viewModel: HomeViewModel,
    onCardClick: (InspirationCard) -> Unit = {}
) {
    val discoveryFeed by viewModel.discoveryFeed.collectAsStateWithLifecycle()
    val discoveryError by viewModel.discoveryError.collectAsStateWithLifecycle()
    val refreshing by viewModel.discoveryRefreshing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    // 使用 Column + verticalScroll 替代 LazyColumn，因为外层已经有 ScrollView
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // 標題 + 刷新按鈕
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "發現流",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { viewModel.refreshDiscoveryFeed() },
                enabled = !refreshing
            ) {
                if (refreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("刷新中...")
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "刷新")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("刷新")
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // 錯誤提示與排錯入口
        if (!discoveryError.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = discoveryError ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = { viewModel.refreshDiscoveryFeed() }) {
                            Text("重試")
                        }
                        TextButton(onClick = {
                            // 打開千帆控制台/文檔，協助排錯（API Key/權限）
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://console.bce.baidu.com/qianfan/ais/console/applicationConsole/application"))
                            context.startActivity(intent)
                        }) {
                            Text("排錯指南")
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // 發現流內容列表
        if (discoveryFeed.isEmpty()) {
            // 空狀態
            EmptyDiscoveryState()
        } else {
            discoveryFeed.forEach { card ->
                DiscoveryCard(
                    card = card,
                    onClick = { onCardClick(card) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

/**
 * 發現流卡片
 */
@Composable
fun DiscoveryCard(
    card: InspirationCard,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 卡片類型標籤
            Surface(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(12.dp)),
                color = getTypeColor(card.type).copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = getTypeLabel(card.type),
                    style = MaterialTheme.typography.labelSmall,
                    color = getTypeColor(card.type),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 標題
            Text(
                text = card.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // 內容
            Text(
                text = card.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // 來源域名
            val host = remember(card.detailUrl) {
                try { card.detailUrl?.let { Uri.parse(it).host } } catch (e: Exception) { null }
            }
            if (!host.isNullOrBlank()) {
                Text(
                    text = "來源：$host",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            
            // 操作按鈕
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = getTypeColor(card.type),
                    fontWeight = FontWeight.SemiBold
                )
                
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = getTypeColor(card.type),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * 空狀態
 */
@Composable
fun EmptyDiscoveryState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "暫無內容",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "正在為您準備精彩的探索內容...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 獲取卡片類型標籤
 */
private fun getTypeLabel(type: InspirationType): String {
    return when (type) {
        InspirationType.CAREER_FACT -> "職業冷知識"
        InspirationType.SUCCESS_STORY -> "成功轉行故事"
        InspirationType.INTEREST_QUIZ -> "興趣探測"
        InspirationType.CAREER_EXPLORE -> "職業探索"
    }
}

/**
 * 獲取卡片類型顏色
 */
@Composable
private fun getTypeColor(type: InspirationType): Color {
    return when (type) {
        InspirationType.CAREER_FACT -> Color(0xFF6366F1) // Indigo
        InspirationType.SUCCESS_STORY -> Color(0xFF10B981) // Emerald
        InspirationType.INTEREST_QUIZ -> Color(0xFFF59E0B) // Amber
        InspirationType.CAREER_EXPLORE -> Color(0xFF8B5CF6) // Purple
    }
}

