package com.youthcareerguide.core.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.core.ui.R
import kotlin.math.roundToInt

/**
 * 現代化 iOS 風格導航欄 - 美觀版本
 * 
 * 特點：
 * - 純淨的玻璃擬態設計
 * - 流暢的動畫效果
 * - 優雅的視覺層次
 * - 支持外部 Pager 滑動進度
 */
@Composable
fun ModernIOSNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    items: List<NavigationItem> = defaultNavigationItems(),
    pagerOffset: Float = 0f // 接收 Pager 的滑動偏移
) {
    var containerWidth by remember { mutableStateOf(0) }
    
    // 計算指示器位置（考慮 Pager 偏移）
    val indicatorOffset by animateFloatAsState(
        targetValue = if (containerWidth > 0) {
            val baseOffset = selectedTab * containerWidth / items.size.toFloat()
            val pagerDelta = pagerOffset * containerWidth / items.size.toFloat()
            baseOffset + pagerDelta
        } else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "indicatorOffset"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .onSizeChanged { containerWidth = it.width }
    ) {
        // 背景模糊層
        GlassBackgroundLayer()
        
        // 內容層
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            // 指示器
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            ) {
                if (containerWidth > 0) {
                    AnimatedIndicator(
                        offset = indicatorOffset,
                        itemWidth = containerWidth / items.size.toFloat()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 導航項目
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    ModernNavigationTab(
                        item = item,
                        isSelected = selectedTab == index,
                        onClick = { onTabSelected(index) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * 玻璃背景層 - 純淨的半透明設計
 */
@Composable
private fun GlassBackgroundLayer() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.88f)
                    )
                )
            )
    ) {
        // 頂部光澤線
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0f),
                            Color.White.copy(alpha = 0.6f),
                            Color.White.copy(alpha = 0f)
                        )
                    )
                )
        )
        
        // 細微的分隔線
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .align(Alignment.TopCenter)
                .offset(y = 1.dp)
                .background(Color(0xFFE2E8F0).copy(alpha = 0.6f))
        )
    }
}

/**
 * 動態指示器 - 流暢跟隨的細線設計
 */
@Composable
private fun AnimatedIndicator(
    offset: Float,
    itemWidth: Float
) {
    val density = LocalDensity.current
    
    Box(
        modifier = Modifier
            .offset { IntOffset(offset.roundToInt(), 0) }
            .width(with(density) { itemWidth.toDp() })
            .height(4.dp)
            .padding(horizontal = 24.dp)
    ) {
        // 漸變指示器
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(2.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF3B82F6).copy(alpha = 0.3f),
                            Color(0xFF3B82F6),
                            Color(0xFF3B82F6).copy(alpha = 0.3f)
                        )
                    )
                )
        )
        
        // 中心高光
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(2.dp)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(1.dp))
                .background(Color(0xFF60A5FA))
        )
    }
}

/**
 * 現代導航標籤 - 簡潔優雅的設計
 */
@Composable
private fun ModernNavigationTab(
    item: NavigationItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 動畫狀態
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.0f else 0.92f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.5f,
        animationSpec = tween(250),
        label = "alpha"
    )
    
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF1E293B) else Color(0xFF64748B),
        animationSpec = tween(250),
        label = "iconColor"
    )
    
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF1E293B) else Color(0xFF94A3B8),
        animationSpec = tween(250),
        label = "textColor"
    )
    
    Column(
        modifier = modifier
            .fillMaxHeight()
            .scale(scale)
            .alpha(alpha)
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 圖標
        Text(
            text = item.icon,
            fontSize = if (isSelected) 26.sp else 24.sp,
            color = iconColor,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        
        // 標籤文字
        Text(
            text = item.label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
            maxLines = 1
        )
    }
}

/**
 * 導航項目數據類
 */
data class NavigationItem(
    val label: String,
    val icon: String,
    val labelResId: Int? = null  // 可選的字串資源 ID
)

/**
 * 默認導航項目（履歷功能已移除）
 * 使用字串資源 ID 以支援多語言
 */
fun defaultNavigationItems(): List<NavigationItem> = listOf(
    NavigationItem("首頁", "🏠", R.string.nav_home),
    NavigationItem("面試", "💬", R.string.nav_interview),
    NavigationItem("助手", "🤖", R.string.nav_assistant),
    NavigationItem("大學", "🏛️", R.string.nav_university),
    NavigationItem("設定", "⚙️", R.string.nav_settings)
)

/**
 * 使用 Composable 獲取本地化的導航項目
 */
@Composable
fun localizedNavigationItems(): List<NavigationItem> = listOf(
    NavigationItem(stringResource(R.string.nav_home), "🏠", R.string.nav_home),
    NavigationItem(stringResource(R.string.nav_interview), "💬", R.string.nav_interview),
    NavigationItem(stringResource(R.string.nav_assistant), "🤖", R.string.nav_assistant),
    NavigationItem(stringResource(R.string.nav_university), "🏛️", R.string.nav_university),
    NavigationItem(stringResource(R.string.nav_settings), "⚙️", R.string.nav_settings)
)

/**
 * 擴展函數：計算動畫顏色
 */
@Composable
private fun animateColorAsState(
    targetValue: Color,
    animationSpec: AnimationSpec<Color> = spring(),
    label: String = "ColorAnimation"
): State<Color> {
    return androidx.compose.animation.animateColorAsState(
        targetValue = targetValue,
        animationSpec = animationSpec,
        label = label
    )
}

