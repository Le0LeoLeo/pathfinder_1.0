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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.youthcareerguide.core.ui.theme.*

/**
 * 實心卡片組件庫
 * 提供各種可重用的實心卡片組件，匹配深灰色不透明設計
 */

/**
 * 實心卡片
 * @param modifier 修飾符
 * @param onClick 點擊事件
 * @param content 內容
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolidCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: Dp = 4.dp,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Card(
        onClick = onClick ?: {},
        modifier = modifier
            .background(
                color = SolidCardDark,
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius)),
        colors = CardDefaults.cardColors(containerColor = SolidCardDark),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        border = BorderStroke(
            width = 1.dp,
            color = SolidCardBorder
        )
    ) {
        content()
    }
}

/**
 * 實心按鈕
 * @param text 按鈕文字
 * @param onClick 點擊事件
 * @param modifier 修飾符
 * @param icon 圖標
 * @param enabled 是否啟用
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolidButton(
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
                color = SolidCardDark,
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius)),
        colors = CardDefaults.cardColors(containerColor = SolidCardDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(
            width = 1.dp,
            color = SolidCardBorder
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
                    tint = SolidCardIcon,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            androidx.compose.material3.Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = SolidCardText,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }
}

/**
 * 實心容器
 * @param modifier 修飾符
 * @param cornerRadius 圓角半徑
 * @param content 內容
 */
@Composable
fun SolidContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = SolidCardDark,
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        content()
    }
}

/**
 * 實心標題卡片
 * @param title 標題
 * @param subtitle 副標題
 * @param modifier 修飾符
 * @param icon 圖標
 */
@Composable
fun SolidTitleCard(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    SolidCard(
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
                    tint = SolidCardIcon,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SolidCardText,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                subtitle?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    androidx.compose.material3.Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SolidCardTextSecondary
                    )
                }
            }
        }
    }
}

/**
 * 實心統計卡片
 * @param title 標題
 * @param value 數值
 * @param icon 圖標
 * @param color 顏色
 * @param modifier 修飾符
 */
@Composable
fun SolidStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    SolidCard(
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
                color = SolidCardText,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            androidx.compose.material3.Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = SolidCardTextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/**
 * 實心功能卡片
 * @param title 標題
 * @param description 描述
 * @param icon 圖標
 * @param onClick 點擊事件
 * @param modifier 修飾符
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolidFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SolidCard(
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
                tint = SolidCardIcon,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SolidCardText,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                androidx.compose.material3.Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SolidCardTextSecondary
                )
            }
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = SolidCardTextSecondary
            )
        }
    }
}

/**
 * 實心快速操作卡片（2x2網格用）
 * @param title 標題
 * @param icon 圖標
 * @param onClick 點擊事件
 * @param modifier 修飾符
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolidQuickActionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SolidCard(
        onClick = onClick,
        modifier = modifier,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SolidCardIcon,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            androidx.compose.material3.Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = SolidCardText,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/**
 * 實心導航欄
 * @param modifier 修飾符
 * @param content 內容
 */
@Composable
fun SolidNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SolidCardLight,
        shadowElevation = 8.dp
    ) {
        content()
    }
}
