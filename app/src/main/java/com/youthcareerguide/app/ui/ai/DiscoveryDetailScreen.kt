package com.youthcareerguide.app.ui.ai

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.feature.home.InspirationCard
import com.youthcareerguide.feature.home.InspirationType
import com.youthcareerguide.feature.home.service.DiscoveryDetailExpander
import com.youthcareerguide.feature.home.service.ExpandedContent

/**
 * 發現流卡片詳情頁面（純白背景 + 來源擴展）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryDetailScreen(
    card: InspirationCard,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("詳情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 卡片類型與標題區
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Surface(
                        modifier = Modifier.wrapContentWidth().clip(RoundedCornerShape(12.dp)),
                        color = getTypeColor(card.type).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = getTypeLabel(card.type),
                            style = MaterialTheme.typography.labelMedium,
                            color = getTypeColor(card.type),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = card.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 24.sp
                    )
                }
            }

            val detailUrl = card.detailUrl
            val detailContent = card.detailContent

            if (detailUrl != null) {
                // 來源鏈接卡片
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(detailUrl)))
                        } catch (_: Exception) {
                            android.widget.Toast.makeText(context, "無法打開鏈接：$detailUrl", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "查看來源網站",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = detailUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.OpenInBrowser,
                            contentDescription = "打開瀏覽器",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // 補充說明（若有）
                if (!detailContent.isNullOrBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp)) {
                            Text("補充說明", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = detailContent,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }

                // AI 擴展內容
                AiExpandSection(detailUrl = detailUrl, title = card.title, snippet = card.content)
            } else if (!detailContent.isNullOrBlank()) {
                // 無 URL 僅顯示詳細內容
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("詳細內容", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = detailContent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 24.sp
                        )
                    }
                }
            } else {
                // 空狀態
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "暫無更多詳細信息",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AiExpandSection(detailUrl: String, title: String, snippet: String) {
    val context = LocalContext.current
    val expander = remember(context) { DiscoveryDetailExpander(context) }

    // 使用 detailUrl + title + snippet 組合作為 key，確保內容變化時重新生成
    val contentKey = remember(detailUrl, title, snippet) { "$detailUrl|$title|$snippet".hashCode() }
    
    var expanded by remember(contentKey) { mutableStateOf<ExpandedContent?>(null) }
    var expanding by remember(contentKey) { mutableStateOf(false) }
    var expandError by remember(contentKey) { mutableStateOf<String?>(null) }
    var retryCount by remember(contentKey) { mutableStateOf(0) }

    LaunchedEffect(contentKey, retryCount) {
        expanding = true
        expandError = null
        expanded = null // 清空舊內容
        val result = expander.expand(detailUrl, title, snippet)
        result.onSuccess { expanded = it }.onFailure { expandError = it.message ?: "擴展失敗" }
        expanding = false
    }

    when {
        expanding -> {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Text("AI 擴展內容生成中…", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        !expandError.isNullOrBlank() -> {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "AI 擴展失敗：$expandError",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = { retryCount += 1 }) { Text("重試") }
                        TextButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://console.bce.baidu.com/qianfan/ais/console/applicationConsole/application"))
                            try { context.startActivity(intent) } catch (_: Exception) {}
                        }) { Text("排錯指南") }
                    }
                }
            }
        }
        expanded != null -> {
            val data = expanded!!
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("AI 擴展內容", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (data.summary.isNotBlank()) {
                        Text(data.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)
                    }
                    if (data.bullets.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            data.bullets.forEach { b -> Text("• $b", style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                    if (data.quotes.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            data.quotes.forEach { q -> Text("“$q”", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                    if (data.references.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("參考來源", style = MaterialTheme.typography.labelLarge)
                            data.references.forEach { ref ->
                                TextButton(onClick = { try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ref))) } catch (_: Exception) {} }) {
                                    Text(ref, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun getTypeLabel(type: InspirationType): String = when (type) {
    InspirationType.CAREER_FACT -> "職業冷知識"
    InspirationType.SUCCESS_STORY -> "成功轉行故事"
    InspirationType.INTEREST_QUIZ -> "興趣探測"
    InspirationType.CAREER_EXPLORE -> "職業探索"
}

@Composable
private fun getTypeColor(type: InspirationType): Color = when (type) {
    InspirationType.CAREER_FACT -> Color(0xFF6366F1) // Indigo
    InspirationType.SUCCESS_STORY -> Color(0xFF10B981) // Emerald
    InspirationType.INTEREST_QUIZ -> Color(0xFFF59E0B) // Amber
    InspirationType.CAREER_EXPLORE -> Color(0xFF8B5CF6) // Purple
}
