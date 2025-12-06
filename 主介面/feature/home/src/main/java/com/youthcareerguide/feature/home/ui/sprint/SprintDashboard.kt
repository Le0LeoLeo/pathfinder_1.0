package com.youthcareerguide.feature.home.ui.sprint

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.feature.home.data.model.*

/**
 * 冲刺模式仪表板
 * 显示：达成率、待办清单、面试倒数、差距分析、竞争排名
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SprintDashboard(
    goals: List<Goal> = emptyList(),
    tasks: List<Task> = emptyList(),
    interviewCountdowns: List<InterviewCountdown> = emptyList(),
    gapAnalysis: GapAnalysis? = null,
    userRanking: UserRanking? = null,
    pointsSummary: PointsSummary? = null,
    onGoalClick: (Goal) -> Unit = {},
    onTaskClick: (Task) -> Unit = {},
    onInterviewClick: (InterviewCountdown) -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 顶部统计卡片
        item {
            StatsOverviewCard(
                goals = goals,
                tasks = tasks,
                pointsSummary = pointsSummary
            )
        }
        
        // 达成率卡片
        item {
            GoalProgressCard(
                goals = goals,
                onGoalClick = onGoalClick
            )
        }
        
        // 待办清单
        item {
            TodoListCard(
                tasks = tasks,
                onTaskClick = onTaskClick
            )
        }
        
        // 面试倒数
        if (interviewCountdowns.isNotEmpty()) {
            item {
                InterviewCountdownCard(
                    interviews = interviewCountdowns,
                    onInterviewClick = onInterviewClick
                )
            }
        }
        
        // 差距分析雷达图
        if (gapAnalysis != null) {
            item {
                GapAnalysisCard(gapAnalysis = gapAnalysis)
            }
        }
        
        // 竞争排名
        if (userRanking != null) {
            item {
                RankingCard(userRanking = userRanking)
            }
        }
    }
}

/**
 * 统计概览卡片
 */
@Composable
fun StatsOverviewCard(
    goals: List<Goal>,
    tasks: List<Task>,
    pointsSummary: PointsSummary?,
    modifier: Modifier = Modifier
) {
    val completedGoals = goals.count { it.isCompleted() }
    val pendingTasks = tasks.count { it.getStatus() == TaskStatus.PENDING }
    val totalGoals = goals.size
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "今日概览",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = "$completedGoals/$totalGoals",
                    label = "已完成目标",
                    icon = Icons.Default.Flag
                )
                StatItem(
                    value = "${pendingTasks}",
                    label = "待办任务",
                    icon = Icons.Default.List
                )
                StatItem(
                    value = "${pointsSummary?.currentLevel ?: 1}",
                    label = "当前等级",
                    icon = Icons.Default.Star
                )
            }
        }
    }
}

@Composable
fun StatItem(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 目标进度卡片
 */
@Composable
fun GoalProgressCard(
    goals: List<Goal>,
    onGoalClick: (Goal) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "目标进度",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { /* 查看全部 */ }) {
                    Text("查看全部")
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (goals.isEmpty()) {
                Text(
                    text = "还没有设定目标，去设定一个吧！",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                goals.take(3).forEach { goal ->
                    GoalItem(goal = goal, onClick = { onGoalClick(goal) })
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun GoalItem(
    goal: Goal,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completionRate = goal.getCompletionRate()
    
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${completionRate}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = { completionRate / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${goal.currentValue}/${goal.targetValue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                goal.getDaysRemaining()?.let { days ->
                    Text(
                        text = "还剩 $days 天",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * 待办清单卡片
 */
@Composable
fun TodoListCard(
    tasks: List<Task>,
    onTaskClick: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
            val pendingTasks = tasks.filter { it.getStatus() == TaskStatus.PENDING }
    
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "待办清单",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${pendingTasks.size} 项",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (pendingTasks.isEmpty()) {
                Text(
                    text = "太棒了！所有任务都完成了！",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                pendingTasks.take(5).forEach { task ->
                    TaskItem(task = task, onClick = { onTaskClick(task) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.getStatus() == TaskStatus.COMPLETED,
            onCheckedChange = { onClick() },
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge
            )
            task.dueDate?.let {
                Text(
                    text = "截止: ${task.getDaysRemaining() ?: 0}天后",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (task.isOverdue()) 
                        MaterialTheme.colorScheme.error 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 面试倒计时卡片
 */
@Composable
fun InterviewCountdownCard(
    interviews: List<InterviewCountdown>,
    onInterviewClick: (InterviewCountdown) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "面试倒计时",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            interviews.take(3).forEach { interview ->
                InterviewCountdownItem(
                    interview = interview,
                    onClick = { onInterviewClick(interview) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun InterviewCountdownItem(
    interview: InterviewCountdown,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = interview.interviewTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = interview.getStatusText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (interview.isApproaching()) 
                        MaterialTheme.colorScheme.error 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = if (interview.isApproaching()) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${interview.daysRemaining}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * 差距分析卡片（简化版，完整雷达图需要额外实现）
 */
@Composable
fun GapAnalysisCard(
    gapAnalysis: GapAnalysis,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "差距分析",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "目标: ${gapAnalysis.targetGoal}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            gapAnalysis.dimensions.forEach { dimension ->
                GapDimensionItem(dimension = dimension)
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // TODO: 实现完整的雷达图
            Text(
                text = "📊 完整雷达图功能待实现",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun GapDimensionItem(
    dimension: GapDimension,
    modifier: Modifier = Modifier
) {
    val completionRate = dimension.getCompletionRate()
    
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dimension.name,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${completionRate.toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        LinearProgressIndicator(
            progress = { completionRate / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

/**
 * 竞争排名卡片
 */
@Composable
fun RankingCard(
    userRanking: UserRanking,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "竞争排名",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (userRanking.rank > 0) {
                Text(
                    text = userRanking.getRankDisplay(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = userRanking.getPercentileDisplay(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = "${userRanking.totalPoints}",
                    label = "总积分",
                    icon = Icons.Default.Star
                )
                StatItem(
                    value = "${userRanking.achievementsCount}",
                    label = "成就数",
                    icon = Icons.Default.EmojiEvents
                )
                StatItem(
                    value = "${userRanking.goalsCompleted}",
                    label = "完成目标",
                    icon = Icons.Default.Flag
                )
            }
        }
    }
}

