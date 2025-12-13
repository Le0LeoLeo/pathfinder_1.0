package com.youthcareerguide.feature.home.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.session.UserModeManagerObject
import com.youthcareerguide.feature.home.ui.explore.ExploreDiscoveryFeed
import com.youthcareerguide.feature.home.ui.sprint.SprintDashboard
import com.youthcareerguide.feature.home.data.model.*

/**
 * 模式感知的首页
 * 根据用户模式（冲刺/探索）显示不同的内容
 * 使用 Crossfade 动画在模式间平滑切换
 */
@Composable
fun ModeAwareHomeScreen(
    // 通用导航回调
    onNavigateToInterview: () -> Unit = {},
    onNavigateToAI: () -> Unit = {},
    onNavigateToUniversity: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    
    // 冲刺模式数据
    goals: List<Goal> = emptyList(),
    tasks: List<Task> = emptyList(),
    interviewCountdowns: List<InterviewCountdown> = emptyList(),
    gapAnalysis: GapAnalysis? = null,
    userRanking: UserRanking? = null,
    pointsSummary: PointsSummary? = null,
    
    // 探索模式数据
    discoveries: List<Discovery> = emptyList(),
    dailyQuote: DailyQuote? = null,
    careerCards: List<CareerCard> = emptyList(),
    
    // 回调
    onGoalClick: (Goal) -> Unit = {},
    onTaskClick: (Task) -> Unit = {},
    onInterviewClick: (InterviewCountdown) -> Unit = {},
    onDiscoveryClick: (Discovery) -> Unit = {},
    onDiscoveryLike: (String) -> Unit = {},
    onCareerCardClick: (CareerCard) -> Unit = {},
    
    modifier: Modifier = Modifier
) {
    // 从 UserModeManagerObject 监听用户模式
    val context = LocalContext.current
    val userMode by UserModeManagerObject.observeMode(context).collectAsStateWithLifecycle()
    
    // 使用 Crossfade 动画在模式间切换
    Crossfade(
        targetState = userMode,
        animationSpec = tween(durationMillis = 300),
        label = "ModeSwitch"
    ) { mode ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = when (mode) {
                            UserMode.SPRINT -> listOf(
                                Color(0xFFFF6B6B).copy(alpha = 0.1f), // 红色系，更有紧迫感
                                Color(0xFFFFFFFF)
                            )
                            UserMode.EXPLORE -> listOf(
                                Color(0xFF61A2E7).copy(alpha = 0.1f), // 蓝色系，更轻松
                                Color(0xFFFFFFFF)
                            )
                        }
                    )
                )
        ) {
            when (mode) {
                UserMode.SPRINT -> {
                    // 冲刺模式：显示仪表板
                    SprintDashboard(
                        goals = goals,
                        tasks = tasks,
                        interviewCountdowns = interviewCountdowns,
                        gapAnalysis = gapAnalysis,
                        userRanking = userRanking,
                        pointsSummary = pointsSummary,
                        onGoalClick = onGoalClick,
                        onTaskClick = onTaskClick,
                        onInterviewClick = onInterviewClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                UserMode.EXPLORE -> {
                    // 探索模式：显示发现流
                    ExploreDiscoveryFeed(
                        discoveries = discoveries,
                        dailyQuote = dailyQuote,
                        careerCards = careerCards,
                        onDiscoveryClick = onDiscoveryClick,
                        onDiscoveryLike = onDiscoveryLike,
                        onCareerCardClick = onCareerCardClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * 模式切换提示卡片（可在设置中切换模式）
 */
@Composable
fun ModeSwitchHintCard(
    currentMode: UserMode,
    onSwitchMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        onClick = onSwitchMode
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "当前模式：${currentMode.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (currentMode == UserMode.SPRINT) 
                        "点击切换到探索模式" 
                    else 
                        "点击切换到冲刺模式",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = "切换模式",
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

