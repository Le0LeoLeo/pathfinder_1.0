package com.youthcareerguide.feature.assessment.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.feature.assessment.data.MBTIResult
import com.youthcareerguide.feature.assessment.service.AnalysisResult
import com.youthcareerguide.feature.assessment.service.RecommendedMajor

/**
 * 測評結果展示畫面
 * 顯示 MBTI 結果和 DeepSeek AI 的深度分析
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentResultScreen(
    mbtiResult: MBTIResult,
    analysisResult: AnalysisResult?,
    isAnalyzing: Boolean = false,
    onRetryAnalysis: () -> Unit = {},
    onShareResult: () -> Unit = {},
    onBackToHome: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("測評結果") },
                navigationIcon = {
                    IconButton(onClick = onBackToHome) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onShareResult) {
                        Icon(Icons.Default.Share, "分享")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // 1. MBTI 類型展示
                MBTITypeCard(mbtiResult)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 2. AI 分析狀態
                when {
                    isAnalyzing -> {
                        AIAnalyzingCard()
                    }
                    analysisResult != null -> {
                        AIAnalysisContent(analysisResult)
                    }
                    else -> {
                        AIAnalysisErrorCard(onRetry = onRetryAnalysis)
                    }
                }
            }
        }
    }
}

/**
 * MBTI 類型卡片
 */
@Composable
fun MBTITypeCard(result: MBTIResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEC4899).copy(alpha = 0.05f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // MBTI 類型標題
            Text(
                text = "你的 MBTI 類型",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 大型 MBTI 類型顯示
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFEC4899),
                                Color(0xFF8B5CF6)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = result.type,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 各維度百分比條
            Text(
                text = "性格維度分析",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            DimensionProgressBar(
                labelA = "外向 (E)",
                scoreA = result.eScore,
                labelB = "內向 (I)",
                scoreB = result.iScore,
                colorA = Color(0xFF3B82F6),
                colorB = Color(0xFF8B5CF6)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            DimensionProgressBar(
                labelA = "實感 (S)",
                scoreA = result.sScore,
                labelB = "直覺 (N)",
                scoreB = result.nScore,
                colorA = Color(0xFF10B981),
                colorB = Color(0xFF06B6D4)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            DimensionProgressBar(
                labelA = "思考 (T)",
                scoreA = result.tScore,
                labelB = "情感 (F)",
                scoreB = result.fScore,
                colorA = Color(0xFFF59E0B),
                colorB = Color(0xFFEC4899)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            DimensionProgressBar(
                labelA = "判斷 (J)",
                scoreA = result.jScore,
                labelB = "知覺 (P)",
                scoreB = result.pScore,
                colorA = Color(0xFF6366F1),
                colorB = Color(0xFFA855F7)
            )
        }
    }
}

/**
 * 維度進度條
 */
@Composable
fun DimensionProgressBar(
    labelA: String,
    scoreA: Int,
    labelB: String,
    scoreB: Int,
    colorA: Color,
    colorB: Color
) {
    Column {
        // 標籤和分數
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$labelA $scoreA%",
                fontSize = 14.sp,
                fontWeight = if (scoreA > scoreB) FontWeight.Bold else FontWeight.Normal,
                color = if (scoreA > scoreB) colorA else Color.Gray
            )
            Text(
                text = "$labelB $scoreB%",
                fontSize = 14.sp,
                fontWeight = if (scoreB > scoreA) FontWeight.Bold else FontWeight.Normal,
                color = if (scoreB > scoreA) colorB else Color.Gray
            )
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        // 雙向進度條
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Gray.copy(alpha = 0.1f))
        ) {
            // A 側進度
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(scoreA / 100f)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(colorA.copy(alpha = 0.5f), colorA)
                        )
                    )
            )
        }
    }
}

/**
 * AI 分析中卡片
 */
@Composable
fun AIAnalyzingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF3B82F6).copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 動畫 Loading 指示器
            val infiniteTransition = rememberInfiniteTransition(label = "loading")
            val rotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rotation"
            )
            
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                strokeWidth = 6.dp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "🤖 AI 深度分析中...",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "DeepSeek AI 正在分析你的性格特質\n並生成個性化的職涯建議",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 分析步驟提示
            AnalysisStep("分析性格維度特徵", true)
            Spacer(modifier = Modifier.height(8.dp))
            AnalysisStep("匹配專業領域", true)
            Spacer(modifier = Modifier.height(8.dp))
            AnalysisStep("生成職涯建議", true)
        }
    }
}

@Composable
fun AnalysisStep(text: String, isActive: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(0.8f)
    ) {
        if (isActive) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF10B981),
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isActive) Color.Black else Color.Gray
        )
    }
}

/**
 * AI 分析內容
 */
@Composable
fun AIAnalysisContent(analysisResult: AnalysisResult) {
    Column {
        // 標題
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = Color(0xFF8B5CF6),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "AI 深度分析報告",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 1. 性格分析
        AnalysisCard(
            icon = Icons.Default.Person,
            title = "🧠 性格特點分析",
            content = analysisResult.personalityAnalysis,
            color = Color(0xFFEC4899)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 2. 推薦專業
        Text(
            text = "🎓 推薦專業領域",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "根據你的性格特質，以下專業最適合你：",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        
        analysisResult.recommendedMajors.forEachIndexed { index, major ->
            RecommendedMajorCard(major, index + 1)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * 分析卡片（文字內容）
 */
@Composable
fun AnalysisCard(
    icon: ImageVector,
    title: String,
    content: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.05f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 28.sp
            )
        }
    }
}

/**
 * 推薦專業卡片
 */
@Composable
fun RecommendedMajorCard(major: RecommendedMajor, rank: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (rank) {
                1 -> Color(0xFFFFD700).copy(alpha = 0.1f) // 金色
                2 -> Color(0xFFC0C0C0).copy(alpha = 0.1f) // 銀色
                3 -> Color(0xFFCD7F32).copy(alpha = 0.1f) // 銅色
                else -> Color.White
            }
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // 排名徽章
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (rank) {
                        1 -> Color(0xFFFFD700) // 金色
                        2 -> Color(0xFFC0C0C0) // 銀色
                        3 -> Color(0xFFCD7F32) // 銅色
                        else -> Color(0xFF6B7280)
                    }
                ) {
                    Text(
                        text = "Top $rank",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                
                // 匹配度分數
                MatchScoreBadge(major.matchScore.toDouble())
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 專業名稱
            Text(
                text = major.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 推薦理由
            InfoSection(
                icon = Icons.Default.Lightbulb,
                label = "推薦理由",
                content = major.reason,
                iconColor = Color(0xFFF59E0B)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 適合大學
            InfoSection(
                icon = Icons.Default.School,
                label = "適合大學",
                content = major.universities,
                iconColor = Color(0xFF3B82F6)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 就業前景
            InfoSection(
                icon = Icons.Default.TrendingUp,
                label = "就業前景",
                content = major.career,
                iconColor = Color(0xFF10B981)
            )
        }
    }
}

/**
 * 匹配度徽章（支持小數分數）
 */
@Composable
fun MatchScoreBadge(score: Double) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            score >= 90.0 -> Color(0xFF10B981)
            score >= 80.0 -> Color(0xFF3B82F6)
            score >= 70.0 -> Color(0xFFF59E0B)
            else -> Color(0xFF6B7280)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Stars,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${formatScore(score)}%",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * 格式化分數顯示（如果是整數則不顯示小數點，否則顯示一位小數）
 */
private fun formatScore(score: Double): String {
    return if (score % 1.0 == 0.0) {
        score.toInt().toString()
    } else {
        String.format("%.1f", score)
    }
}

/**
 * 資訊區塊
 */
@Composable
fun InfoSection(
    icon: ImageVector,
    label: String,
    content: String,
    iconColor: Color
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 24.sp
        )
    }
}

/**
 * AI 分析錯誤卡片
 */
@Composable
fun AIAnalysisErrorCard(onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF87171).copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "AI 分析失敗",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "無法連接到 DeepSeek AI 服務\n請檢查網路連線後重試",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3B82F6)
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("重試分析")
            }
        }
    }
}


