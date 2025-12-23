package com.youthcareerguide.app.ui.settings

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.app.R
import com.youthcareerguide.core.common.LocaleHelper
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.session.UserModeManagerObject
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast

/**
 * 完整的设置页面
 * 包含用户信息展示、编辑资料、MBTI测试等功能
 */
@Composable
fun SettingsScreen(
    currentUser: User? = null,
    onEditProfile: () -> Unit = {},
    onStartMBTI: () -> Unit = {}
) {
    val context = LocalContext.current
    
    var mbtiType by remember { mutableStateOf<String?>(null) }
    var mbtiTestDate by remember { mutableStateOf<Long?>(null) }
    
    // 🌐 語言設定狀態
    var showLanguageSheet by remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf(LocaleHelper.getCurrentLanguageDisplayName(context)) }
    
    // 🎯 應用模式設定狀態
    var showModeSheet by remember { mutableStateOf(false) }
    val currentMode by UserModeManagerObject.observeMode(context).collectAsStateWithLifecycle()
    
    // 监听生命周期事件，每次Resume时刷新MBTI结果
    DisposableEffect(Unit) {
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                // 刷新MBTI测试结果
                val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
                mbtiType = prefs.getString("mbti_type", null)
                mbtiTestDate = prefs.getLong("test_date", 0L)
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }
    
    LaunchedEffect(Unit) {
        // 获取MBTI测试结果
        val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
        mbtiType = prefs.getString("mbti_type", null)
        mbtiTestDate = prefs.getLong("test_date", 0L)
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 用户信息卡片
        currentUser?.let { user ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 头像
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "用户头像",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 姓名
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // 基本信息
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "年級 ${user.grade}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            imageVector = Icons.Default.Cake,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${user.age} 歲",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    // 理想大学
                    if (user.dreamUniversity.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "目標: ${user.dreamUniversity}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    
                    // MBTI 结果
                    mbtiType?.let { type ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = "MBTI: $type",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 個人設定區域
        Text(
            text = stringResource(R.string.settings_section_personal),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        
        // 🎯 應用模式設定（移到個人設定區域頂部，更顯眼）
        SettingsItem(
            icon = if (currentMode == UserMode.SPRINT) Icons.Default.Speed else Icons.Default.Explore,
            title = "應用模式",
            subtitle = "當前：${currentMode.displayName} ${if (currentMode == UserMode.SPRINT) "🚀" else "🧭"}",
            onClick = { 
                android.util.Log.d("SettingsScreen", "🎯 用戶點擊模式切換，當前模式：$currentMode")
                showModeSheet = true 
            }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 編輯個人資料
        SettingsItem(
            icon = Icons.Default.Edit,
            title = stringResource(R.string.settings_edit_profile),
            subtitle = stringResource(R.string.settings_edit_profile_desc),
            onClick = onEditProfile
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // MBTI測試
        SettingsItem(
            icon = Icons.Default.Psychology,
            title = if (mbtiType != null) stringResource(R.string.settings_mbti_retest) else stringResource(R.string.settings_mbti_test),
            subtitle = stringResource(R.string.settings_mbti_desc),
            badge = mbtiType?.let { stringResource(R.string.settings_completed) },
            onClick = onStartMBTI
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 其他設定區域
        Text(
            text = stringResource(R.string.settings_section_other),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        
        // 通知設定（開發中）
        SettingsItem(
            icon = Icons.Default.Notifications,
            title = stringResource(R.string.settings_notifications),
            subtitle = stringResource(R.string.settings_notifications_desc),
            badge = stringResource(R.string.settings_developing),
            enabled = false,
            onClick = {}
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 隱私設定（開發中）
        SettingsItem(
            icon = Icons.Default.PrivacyTip,
            title = stringResource(R.string.settings_privacy),
            subtitle = stringResource(R.string.settings_privacy_desc),
            badge = stringResource(R.string.settings_developing),
            enabled = false,
            onClick = {}
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 🌐 語言設定
        SettingsItem(
            icon = Icons.Default.Language,
            title = stringResource(R.string.language_settings),
            subtitle = stringResource(R.string.language_current) + "：$currentLanguage",
            onClick = { showLanguageSheet = true }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 🧪 測試功能
        var showTestFeaturesSheet by remember { mutableStateOf(false) }
        SettingsItem(
            icon = Icons.Default.Science,
            title = "測試功能",
            subtitle = "發現流、面試鏡頭、表情識別開關",
            onClick = { showTestFeaturesSheet = true }
        )
        
        // 測試功能底部表單
        if (showTestFeaturesSheet) {
            TestFeaturesBottomSheet(
                onDismiss = { showTestFeaturesSheet = false }
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 關於區域
        Text(
            text = stringResource(R.string.settings_about),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow(stringResource(R.string.about_version), "1.0.0")
                InfoRow(stringResource(R.string.about_team), "Youth Career Guide")
                InfoRow(stringResource(R.string.about_update_date), "2024-10-27")
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
    
    // 🎯 模式選擇 BottomSheet
    if (showModeSheet) {
        ModeSelectionBottomSheet(
            currentMode = currentMode,
            onDismiss = { showModeSheet = false },
            onModeSelected = { newMode ->
                showModeSheet = false
                android.util.Log.d("SettingsScreen", "🔄 用戶切換模式：$currentMode -> $newMode")
                // 設置新模式
                UserModeManagerObject.setMode(newMode, context)
                android.util.Log.d("SettingsScreen", "✅ 模式已保存：$newMode")
                // 顯示 Toast
                Toast.makeText(context, "模式已切換為 ${newMode.displayName}", Toast.LENGTH_SHORT).show()
                // 🔧 使用完全重啟而非 recreate()，避免 MIUI 系統兼容性問題
                (context as? Activity)?.let { activity ->
                    android.util.Log.d("SettingsScreen", "🔄 使用 Intent 重啟 Activity 以刷新 UI")
                    val intent = android.content.Intent(activity, activity::class.java)
                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(intent)
                    activity.finish()
                }
            }
        )
    }
    
    // 🌐 語言選擇 BottomSheet
    if (showLanguageSheet) {
        LanguageSelectionBottomSheet(
            currentLanguageCode = LocaleHelper.getSavedLanguage(context),
            onDismiss = { showLanguageSheet = false },
            onLanguageSelected = { languageCode ->
                showLanguageSheet = false
                LocaleHelper.setLocale(context, languageCode)
                // 🔧 使用完全重啟而非 recreate()，確保語言切換完全生效
                (context as? Activity)?.let { activity ->
                    val intent = android.content.Intent(activity, activity::class.java)
                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(intent)
                    activity.finish()
                }
            }
        )
    }
}

/**
 * 设置项组件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        enabled = enabled,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    }
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    }
                )
            }
            
            badge?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (enabled) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        }
                    )
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (enabled) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            if (enabled) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 測試功能底部表單
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestFeaturesBottomSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // 讀取當前設定
    val prefs = context.getSharedPreferences("test_features", android.content.Context.MODE_PRIVATE)
    var discoveryFlowEnabled by remember { 
        mutableStateOf(prefs.getBoolean("discovery_flow_enabled", true)) 
    }
    var interviewCameraEnabled by remember { 
        mutableStateOf(prefs.getBoolean("interview_camera_enabled", true)) 
    }
    var emotionRecognitionEnabled by remember { 
        mutableStateOf(prefs.getBoolean("emotion_recognition_enabled", true)) 
    }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // 標題
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧪 測試功能設定",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "關閉"
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "控制實驗性功能的開關",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 發現流開關
            TestFeatureToggleItem(
                icon = Icons.Default.Explore,
                title = "發現流",
                description = "首頁的個性化內容推薦流",
                enabled = discoveryFlowEnabled,
                onToggle = { enabled ->
                    discoveryFlowEnabled = enabled
                    prefs.edit().putBoolean("discovery_flow_enabled", enabled).apply()
                    Toast.makeText(
                        context,
                        if (enabled) "✅ 發現流已啟用" else "❌ 發現流已關閉",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 面試鏡頭開關
            TestFeatureToggleItem(
                icon = Icons.Default.Videocam,
                title = "面試鏡頭",
                description = "面試時顯示前置相機預覽",
                enabled = interviewCameraEnabled,
                onToggle = { enabled ->
                    interviewCameraEnabled = enabled
                    prefs.edit().putBoolean("interview_camera_enabled", enabled).apply()
                    Toast.makeText(
                        context,
                        if (enabled) "✅ 面試鏡頭已啟用" else "❌ 面試鏡頭已關閉",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 表情識別開關
            TestFeatureToggleItem(
                icon = Icons.Default.EmojiEmotions,
                title = "表情識別",
                description = "實時識別面試時的表情（需要鏡頭）",
                enabled = emotionRecognitionEnabled,
                onToggle = { enabled ->
                    emotionRecognitionEnabled = enabled
                    prefs.edit().putBoolean("emotion_recognition_enabled", enabled).apply()
                    Toast.makeText(
                        context,
                        if (enabled) "✅ 表情識別已啟用" else "❌ 表情識別已關閉",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                badge = if (emotionRecognitionEnabled) "🎯 中性表情優先" else null
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 說明卡片
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "💡 提示",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "這些功能可能影響性能和電池使用。關閉不需要的功能可以提升應用流暢度。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * 測試功能切換項目
 */
@Composable
private fun TestFeatureToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    badge: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 圖標
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (enabled) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 文字內容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    // 徽章
                    badge?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 開關
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

/**
 * 信息行组件
 */
@Composable
private fun InfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 🌐 語言選擇 BottomSheet
 * 
 * APEX 極簡設計風格的語言選擇介面
 * 支援繁體中文、簡體中文、跟隨系統三個選項
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageSelectionBottomSheet(
    currentLanguageCode: String,
    onDismiss: () -> Unit,
    onLanguageSelected: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // 標題
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.language_select_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stringResource(R.string.language_select_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 語言選項列表
            LocaleHelper.availableLanguages.forEach { language ->
                LanguageOptionItem(
                    language = language,
                    isSelected = currentLanguageCode == language.code,
                    onClick = { onLanguageSelected(language.code) }
                )
                
                if (language != LocaleHelper.availableLanguages.last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 提示文字
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.language_change_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 語言選項項目
 */
@Composable
private fun LanguageOptionItem(
    language: LocaleHelper.LanguageOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 語言圖示
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (language.code) {
                        LocaleHelper.LANGUAGE_TRADITIONAL_CHINESE -> "繁"
                        LocaleHelper.LANGUAGE_SIMPLIFIED_CHINESE -> "简"
                        else -> "🌐"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 語言名稱
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = language.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (language.code != LocaleHelper.LANGUAGE_SYSTEM) {
                    Text(
                        text = language.nativeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            
            // 選中標記
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "已選擇",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * 🎯 模式選擇 BottomSheet
 * 
 * 復用引導頁設計概念，顯示兩個模式選項
 * 支持衝刺模式（SPRINT）和探索模式（EXPLORE）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeSelectionBottomSheet(
    currentMode: UserMode,
    onDismiss: () -> Unit,
    onModeSelected: (UserMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // 標題
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "選擇應用模式",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "選擇適合您的使用模式，App 將根據您的選擇調整功能和 AI 助手風格",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 衝刺模式選項
            ModeOptionCard(
                title = "我有明確目標",
                subtitle = "衝刺模式",
                description = "已知道想去哪個大學或專業\n需要數據分析和進度追蹤",
                icon = Icons.Default.Speed,
                isSelected = currentMode == UserMode.SPRINT,
                gradientColors = listOf(
                    Color(0xFFFF6B6B), // 紅色
                    Color(0xFFFF8E53)  // 橘紅色
                ),
                onClick = { onModeSelected(UserMode.SPRINT) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 探索模式選項
            ModeOptionCard(
                title = "我還在尋找方向",
                subtitle = "探索模式",
                description = "還在尋找方向\n想通過興趣探測和職業探索找到適合的路徑",
                icon = Icons.Default.Explore,
                isSelected = currentMode == UserMode.EXPLORE,
                gradientColors = listOf(
                    Color(0xFF4ECDC4), // 青色
                    Color(0xFF44A08D)  // 深青色
                ),
                onClick = { onModeSelected(UserMode.EXPLORE) }
            )
        }
    }
}

/**
 * 模式選項卡片（BottomSheet 版本）
 * 復用引導頁的設計概念，但改為更適合 BottomSheet 的佈局
 */
@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            .scale(scale)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 4.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(gradientColors)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 圖標
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            color = Color.White.copy(alpha = 0.3f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 文字內容
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 16.sp
                    )
                }
                
                // 選擇指示器
                if (isSelected) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "已選擇",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

