package com.youthcareerguide.app.interview

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.interviewapp.InterviewActivity
import com.interviewapp.data.InterviewMode
import com.interviewapp.data.TestDifficulty
import com.interviewapp.data.InterviewLanguage
import com.youthcareerguide.app.R
import com.interviewapp.InterviewSettingsActivity
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.InterviewLog
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

// APEX Theme Colors
private val ApexPrimary = Color(0xFF1E3A5F)
private val ApexPrimaryDark = Color(0xFF0F2744)
private val ApexPrimaryLight = Color(0xFF2D4A6F)
private val ApexAccent = Color(0xFF00D4AA)
private val ApexAccentLight = Color(0xFF55E6C9)
private val ApexBackground = Color(0xFFF8FAFC)
private val ApexSurface = Color(0xFFFFFFFF)
private val ApexTextPrimary = Color(0xFF1E293B)
private val ApexTextSecondary = Color(0xFF64748B)
private val ApexTextTertiary = Color(0xFF94A3B8)
private val ApexCardStroke = Color(0xFFE2E8F0)

/**
 * 取得語言的本地化顯示名稱
 */
@Composable
private fun InterviewLanguage.localizedDisplayName(): String {
    return when (this) {
        InterviewLanguage.MANDARIN -> stringResource(id = R.string.interview_language_mandarin)
        InterviewLanguage.CANTONESE -> stringResource(id = R.string.interview_language_cantonese)
        InterviewLanguage.ENGLISH -> stringResource(id = R.string.interview_language_english)
    }
}

/**
 * 🎬 APEX Motion System - 按壓縮放效果 Modifier
 * 為按鈕添加按壓時的縮放反饋動畫
 */
@Composable
fun Modifier.bounceClick(
    scaleTo: Float = 0.96f,
    onClick: () -> Unit
): Modifier {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleTo else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bounceScale"
    )
    
    return this
        .scale(scale)
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    isPressed = true
                    tryAwaitRelease()
                    isPressed = false
                    onClick()
                }
            )
        }
}

@Composable
fun InterviewScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDifficultyDialog by remember { mutableStateOf(false) }
    var showRealModeLanguageDialog by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf(InterviewLanguage.MANDARIN) }
    val scrollState = rememberScrollState()
    
    // 🎬 進場動畫狀態
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100) // 短暫延遲後開始動畫
        isVisible = true
    }
    
    val launchTestModeWithDifficulty: (TestDifficulty, InterviewLanguage) -> Unit = remember {
        { difficulty, language ->
            scope.launch {
                val db = AppDatabase.getDatabase(context)
                val userId = UserSession.getCurrentUserId()
                val logId = UUID.randomUUID().toString()
                val log = InterviewLog(
                    id = logId,
                    userId = userId,
                    mode = InterviewMode.TEST.name,
                    startedAt = System.currentTimeMillis(),
                    status = "STARTED",
                    notes = language.name
                )
                db.interviewLogDao().insert(log)
                val intent = Intent(context, InterviewActivity::class.java).apply {
                    putExtra("interview_mode", InterviewMode.TEST.name)
                    putExtra("interview_log_id", logId)
                    putExtra("test_difficulty", difficulty.name)
                    putExtra("interview_language", language.name)
                }
                context.startActivity(intent)
            }
            Unit
        }
    }
    val launchRealMode: (InterviewLanguage) -> Unit = remember {
        { language ->
            scope.launch {
                val db = AppDatabase.getDatabase(context)
                val userId = UserSession.getCurrentUserId()
                val logId = UUID.randomUUID().toString()
                val log = InterviewLog(
                    id = logId,
                    userId = userId,
                    mode = InterviewMode.REAL.name,
                    startedAt = System.currentTimeMillis(),
                    status = "STARTED",
                    notes = language.name
                )
                db.interviewLogDao().insert(log)
                val intent = Intent(context, InterviewActivity::class.java).apply {
                    putExtra("interview_mode", InterviewMode.REAL.name)
                    putExtra("interview_log_id", logId)
                    putExtra("interview_language", language.name)
                }
                context.startActivity(intent)
            }
            Unit
        }
    }
    val launchTestMode: () -> Unit = remember {
        {
            showDifficultyDialog = true
            Unit
        }
    }
    val launchRealModeAction: () -> Unit = remember {
        {
            showRealModeLanguageDialog = true
            Unit
        }
    }
    val launchSettings = remember {
        {
            val intent = android.content.Intent(context, InterviewSettingsActivity::class.java)
            context.startActivity(intent)
        }
    }
    val launchLogs = remember {
        {
            val intent = android.content.Intent(context, InterviewLogsActivity::class.java)
            context.startActivity(intent)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = ApexBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with settings action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = launchLogs,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ApexCardStroke),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ApexTextPrimary
                    )
                ) {
                    Text(
                        text = "面試紀錄",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                OutlinedButton(
                    onClick = launchSettings,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ApexCardStroke),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ApexTextPrimary
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.nav_settings),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🎬 Icon with gradient background - 淡入 + 縮放動畫
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400)) + 
                        slideInVertically(
                            animationSpec = spring(dampingRatio = 0.7f),
                            initialOffsetY = { -50 }
                        )
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(ApexPrimary, ApexAccent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_interview),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🎬 Title - 淡入動畫
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400, delayMillis = 100))
            ) {
                Text(
                    text = stringResource(id = R.string.interview_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = ApexPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 🎬 Subtitle - 淡入動畫
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400, delayMillis = 150))
            ) {
                Text(
                    text = stringResource(id = R.string.interview_subtitle),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    ),
                    color = ApexTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🎬 Features Card - 從底部滑入
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400, delayMillis = 200)) +
                        slideInVertically(
                            animationSpec = spring(dampingRatio = 0.8f),
                            initialOffsetY = { 80 }
                        )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = ApexSurface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ApexCardStroke)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ApexAccent)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(id = R.string.interview_features_title),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = ApexPrimary
                            )
                        }

                        Text(
                            text = stringResource(id = R.string.interview_features_body),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = ApexTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🎬 Mode Selection Buttons - 交錯滑入動畫
            // Test Mode Button (Primary - Filled)
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400, delayMillis = 300)) +
                        slideInVertically(
                            animationSpec = spring(dampingRatio = 0.7f),
                            initialOffsetY = { 100 }
                        )
            ) {
                // 🎬 按壓縮放效果
                var testButtonPressed by remember { mutableStateOf(false) }
                val testButtonScale by animateFloatAsState(
                    targetValue = if (testButtonPressed) 0.96f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "testButtonScale"
                )
                
                Button(
                    onClick = launchTestMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(testButtonScale)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    testButtonPressed = true
                                    tryAwaitRelease()
                                    testButtonPressed = false
                                }
                            )
                        },
                    contentPadding = PaddingValues(vertical = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(id = R.string.interview_mode_test_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.interview_mode_test_desc),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 18.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🎬 Real Mode Button (Secondary - Outlined with Accent)
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(400, delayMillis = 400)) +
                        slideInVertically(
                            animationSpec = spring(dampingRatio = 0.7f),
                            initialOffsetY = { 100 }
                        )
            ) {
                // 🎬 按壓縮放效果
                var realButtonPressed by remember { mutableStateOf(false) }
                val realButtonScale by animateFloatAsState(
                    targetValue = if (realButtonPressed) 0.96f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "realButtonScale"
                )
                
                OutlinedButton(
                    onClick = launchRealModeAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(realButtonScale)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    realButtonPressed = true
                                    tryAwaitRelease()
                                    realButtonPressed = false
                                }
                            )
                        },
                    contentPadding = PaddingValues(vertical = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, ApexAccent),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ApexPrimary
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(id = R.string.interview_mode_real_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = ApexAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.interview_mode_real_desc),
                            style = MaterialTheme.typography.bodySmall.copy(
                                lineHeight = 18.sp
                            ),
                            color = ApexTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Disclaimer
            Text(
                text = stringResource(id = R.string.interview_disclaimer),
                style = MaterialTheme.typography.bodySmall.copy(
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                color = ApexTextTertiary
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Difficulty Dialog
        if (showDifficultyDialog) {
            AlertDialog(
                onDismissRequest = { showDifficultyDialog = false },
                containerColor = ApexSurface,
                titleContentColor = ApexPrimary,
                title = {
                    Text(
                        text = stringResource(id = R.string.interview_select_difficulty),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.interview_select_language),
                            color = ApexTextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InterviewLanguage.values().forEach { language ->
                                val isSelected = language == selectedLanguage
                                OutlinedButton(
                                    onClick = { selectedLanguage = language },
                                    border = BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) ApexAccent else ApexCardStroke
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = if (isSelected) ApexAccent else ApexTextSecondary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(text = language.localizedDisplayName())
                                }
                            }
                        }
                        Text(
                            text = stringResource(id = R.string.interview_difficulty_hint),
                            color = ApexTextTertiary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(
                            onClick = {
                                showDifficultyDialog = false
                                launchTestModeWithDifficulty(TestDifficulty.EASY, selectedLanguage)
                            }
                        ) {
                            Text(stringResource(id = R.string.interview_difficulty_easy), color = ApexAccent, fontWeight = FontWeight.Medium)
                        }
                        TextButton(
                            onClick = {
                                showDifficultyDialog = false
                                launchTestModeWithDifficulty(TestDifficulty.MEDIUM, selectedLanguage)
                            }
                        ) {
                            Text(stringResource(id = R.string.interview_difficulty_medium), color = ApexPrimary, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = {
                                showDifficultyDialog = false
                                launchTestModeWithDifficulty(TestDifficulty.HARD, selectedLanguage)
                            }
                        ) {
                            Text(stringResource(id = R.string.interview_difficulty_hard), color = ApexPrimaryDark, fontWeight = FontWeight.Medium)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDifficultyDialog = false }) {
                        Text(stringResource(id = R.string.cancel), color = ApexTextSecondary)
                    }
                }
            )
        }

        // Real Mode Language Dialog
        if (showRealModeLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showRealModeLanguageDialog = false },
                containerColor = ApexSurface,
                titleContentColor = ApexPrimary,
                title = {
                    Text(
                        text = stringResource(id = R.string.interview_select_language),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InterviewLanguage.values().forEach { language ->
                                val isSelected = language == selectedLanguage
                                OutlinedButton(
                                    onClick = { selectedLanguage = language },
                                    border = BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) ApexAccent else ApexCardStroke
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = if (isSelected) ApexAccent else ApexTextSecondary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(text = language.localizedDisplayName())
                                }
                            }
                        }
                        Text(
                            text = stringResource(id = R.string.interview_real_mode_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = ApexTextTertiary
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showRealModeLanguageDialog = false
                            launchRealMode(selectedLanguage)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ApexAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(id = R.string.interview_start_button_text), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRealModeLanguageDialog = false }) {
                        Text("取消", color = ApexTextSecondary)
                    }
                }
            )
        }
    }
}
