package com.youthcareerguide.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.youthcareerguide.core.ui.theme.*

/**
 * 半透明玻璃效果組件庫
 * 提供各種可重用的玻璃擬態效果組件
 */

/**
 * 玻璃效果卡片
 * @param modifier 修飾符
 * @param onClick 點擊事件
 * @param content 內容
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: Dp = 0.dp,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    // 🆕 添加日誌追蹤
    android.util.Log.d("GlassCard", "🎨 GlassCard @Composable 執行, onClick=${onClick != null}")
    
    val cardModifier = modifier
        .background(
            brush = Brush.radialGradient(
                colors = listOf(
                    GlassLight80,
                    GlassLight50,
                    GlassLight30
                ),
                radius = 400f
            ),
            shape = RoundedCornerShape(cornerRadius)
        )
        .clip(RoundedCornerShape(cornerRadius))
    
    val cardColors = CardDefaults.cardColors(containerColor = Color.Transparent)
    val cardElevation = CardDefaults.cardElevation(defaultElevation = elevation)
    val cardBorder = BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                GlassLight40,
                GlassLight20,
                GlassLight40
            )
        )
    )
    
    // 🔧 根據 onClick 是否為 null，使用不同的 Card 變體
    if (onClick != null) {
        android.util.Log.d("GlassCard", "   ✓ 使用可點擊的 Card")
        Card(
            onClick = onClick,
            modifier = cardModifier,
            colors = cardColors,
            elevation = cardElevation,
            border = cardBorder
        ) {
            content()
        }
    } else {
        android.util.Log.d("GlassCard", "   ✓ 使用不可點擊的 Card")
        Card(
            modifier = cardModifier,
            colors = cardColors,
            elevation = cardElevation,
            border = cardBorder
        ) {
            content()
        }
    }
}

/**
 * 玻璃效果按鈕
 * @param text 按鈕文字
 * @param onClick 點擊事件
 * @param modifier 修飾符
 * @param icon 圖標
 * @param enabled 是否啟用
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight60,
                        GlassLight40,
                        GlassLight20
                    ),
                    radius = 300f
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassLight40,
                    GlassLight20,
                    GlassLight40
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            icon?.let {
                androidx.compose.material3.Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            androidx.compose.material3.Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF1C1B1F),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }
}

/**
 * 玻璃效果容器
 * @param modifier 修飾符
 * @param cornerRadius 圓角半徑
 * @param content 內容
 */
@Composable
fun GlassContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlassLight60,
                        GlassLight40,
                        GlassLight20
                    ),
                    radius = 600f
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        content()
    }
}

/**
 * 玻璃效果標題卡片
 * @param title 標題
 * @param subtitle 副標題
 * @param modifier 修飾符
 * @param icon 圖標
 */
@Composable
fun GlassTitleCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            icon?.let {
                androidx.compose.material3.Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF1C1B1F),
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                subtitle?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    androidx.compose.material3.Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )
                }
            }
        }
    }
}

/**
 * 玻璃效果統計卡片
 * @param title 標題
 * @param value 數值
 * @param icon 圖標
 * @param color 顏色
 * @param modifier 修飾符
 */
@Composable
fun GlassStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF1C1B1F),
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            androidx.compose.material3.Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF666666),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/**
 * 玻璃效果功能卡片
 * @param title 標題
 * @param description 描述
 * @param icon 圖標
 * @param onClick 點擊事件
 * @param modifier 修飾符
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF1976D2),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1C1B1F),
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                androidx.compose.material3.Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF666666)
                )
            }
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF666666)
            )
        }
    }
}
