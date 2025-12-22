package com.youthcareerguide.feature.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.ui.theme.*

/**
 * 用戶意向選擇畫面
 * 在註冊後或首次登入時顯示，讓用戶選擇使用模式
 * 
 * 兩個選項：
 * 1. 🔴 衝刺模式 (SPRINT) - 有明確目標
 * 2. 🔵 探索模式 (EXPLORE) - 還在尋找方向
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentSelectionScreen(
    userName: String = "同學",
    onModeSelected: (UserMode) -> Unit
) {
    var selectedMode by remember { mutableStateOf<UserMode?>(null) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp, horizontal = 20.dp)
        ) {
            // 標題區域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "歡迎，$userName！",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "請選擇您的使用模式",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 兩個全螢幕大卡片
            // 衝刺模式卡片
            Box(modifier = Modifier.weight(1f)) {
                FullScreenModeCard(
                    title = "我有明確目標",
                    subtitle = "衝刺模式",
                    description = "已知道想去哪個大學或專業\n需要數據分析和進度追蹤",
                    icon = Icons.Default.Send, // 發送圖標（代表火箭發射，衝刺目標）
                    isSelected = selectedMode == UserMode.SPRINT,
                    gradientColors = listOf(
                        Color(0xFFFF6B6B), // 紅色
                        Color(0xFFFF8E53)  // 橘紅色
                    ),
                    onClick = {
                        selectedMode = UserMode.SPRINT
                        // 選中後立即觸發，無需確認按鈕
                        onModeSelected(UserMode.SPRINT)
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 探索模式卡片
            Box(modifier = Modifier.weight(1f)) {
                FullScreenModeCard(
                    title = "我還在尋找方向",
                    subtitle = "探索模式",
                    description = "還在尋找方向\n想通過興趣探測和職業探索找到適合的路徑",
                    icon = Icons.Default.Explore, // 指南針圖標
                    isSelected = selectedMode == UserMode.EXPLORE,
                    gradientColors = listOf(
                        Color(0xFF4ECDC4), // 青色
                        Color(0xFF44A08D)  // 深青色
                    ),
                    onClick = {
                        selectedMode = UserMode.EXPLORE
                        // 選中後立即觸發，無需確認按鈕
                        onModeSelected(UserMode.EXPLORE)
                    }
                )
            }
        }
    }
}

/**
 * 全螢幕模式選擇卡片
 * 大卡片設計，點擊後立即選擇
 */
@Composable
private fun FullScreenModeCard(
    title: String,
    subtitle: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_scale"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .scale(scale)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 12.dp else 6.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(gradientColors)
                )
                .padding(32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 大型圖標
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            color = Color.White.copy(alpha = 0.3f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // 標題
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 副標題
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 描述
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                
                // 選擇指示器（底部）
                Spacer(modifier = Modifier.weight(1f))
                
                if (isSelected) {
                    Row(
                        modifier = Modifier
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "已選擇",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "已選擇",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

