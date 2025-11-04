package com.youthcareerguide.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.youthcareerguide.core.ui.theme.*

/**
 * 實心卡片組件使用示例
 * 展示如何構建類似截圖中的界面
 */

/**
 * 履歷建構器主頁面示例
 */
@Composable
fun ResumeBuilderExample() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GradientStart,
                        GradientEnd
                    )
                )
            )
            .padding(16.dp)
    ) {
        // 標題
        Text(
            text = "履歷建構器",
            style = MaterialTheme.typography.headlineMedium,
            color = OnBackground,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // 歡迎卡片
        SolidTitleCard(
            title = "歡迎來到履歷建構器",
            subtitle = "使用 AI 智能技術自動提取文件內容,快速生成專業履歷",
            icon = Icons.Filled.AutoAwesome
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 功能特色
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SolidFeatureCard(
                title = "智能辨識",
                description = "OCR + AI 分析",
                icon = Icons.Filled.AutoAwesome,
                onClick = { /* 處理點擊 */ },
                modifier = Modifier.weight(1f)
            )
            SolidFeatureCard(
                title = "模板選擇",
                description = "AI 推薦模板",
                icon = Icons.Filled.Description,
                onClick = { /* 處理點擊 */ },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 快速操作標題
        Text(
            text = "快速操作",
            style = MaterialTheme.typography.titleLarge,
            color = OnBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // 快速操作網格
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.height(200.dp)
        ) {
            items(getQuickActions()) { action ->
                SolidQuickActionCard(
                    title = action.title,
                    icon = action.icon,
                    onClick = { /* 處理點擊 */ }
                )
            }
        }
    }
}

/**
 * 快速操作數據類
 */
data class QuickAction(
    val title: String,
    val icon: ImageVector
)

/**
 * 獲取快速操作列表
 */
private fun getQuickActions(): List<QuickAction> {
    return listOf(
        QuickAction("上傳文件", Icons.Filled.Upload),
        QuickAction("選擇模板", Icons.Filled.Description),
        QuickAction("自由編寫", Icons.Filled.Edit),
        QuickAction("生成 PDF", Icons.Filled.PictureAsPdf)
    )
}

/**
 * 底部導航欄示例
 */
@Composable
fun SolidBottomNavigationExample() {
    SolidNavigationBar {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavigationItem(
                label = "首頁",
                icon = Icons.Filled.Home,
                isSelected = false,
                onClick = { /* 處理點擊 */ }
            )
            NavigationItem(
                label = "面試",
                icon = Icons.Filled.Chat,
                isSelected = false,
                onClick = { /* 處理點擊 */ }
            )
            NavigationItem(
                label = "履歷",
                icon = Icons.Filled.Description,
                isSelected = true,
                onClick = { /* 處理點擊 */ }
            )
            NavigationItem(
                label = "助手",
                icon = Icons.Filled.SmartToy,
                isSelected = false,
                onClick = { /* 處理點擊 */ }
            )
            NavigationItem(
                label = "大學",
                icon = Icons.Filled.School,
                isSelected = false,
                onClick = { /* 處理點擊 */ }
            )
        }
    }
}

/**
 * 導航項目組件
 */
@Composable
private fun NavigationItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = if (isSelected) SolidCardDark else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) SolidCardText else OnBackground,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (isSelected) SolidCardText else OnBackground
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(2.dp)
                    .background(
                        color = SolidCardText,
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}
