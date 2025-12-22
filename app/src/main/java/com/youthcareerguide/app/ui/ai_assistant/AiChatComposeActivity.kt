package com.youthcareerguide.app.ui.ai_assistant

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.BaseComponentActivity
import com.youthcareerguide.app.ai.chatbot.data.model.AssistantType
import com.youthcareerguide.app.ui.ai_assistant.data.ChatMessage
import com.youthcareerguide.app.ui.ai_assistant.utils.UniversityLinkHelper
import com.youthcareerguide.app.ui.ai_assistant.viewmodel.AiChatViewModelWithHistory
import com.youthcareerguide.core.data.model.ChatSessionEntity
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.core.ui.theme.ApexChatTheme
import com.youthcareerguide.core.ui.theme.GradientStart
import com.youthcareerguide.core.ui.theme.GradientEnd
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * AI 聊天對話 Activity - Compose版本（帶歷史記錄側邊欄）
 * 
 * 🎯 功能特點：
 * - 使用 AiChatViewModelWithHistory 支援多會話記憶模式
 * - Material3 ModalNavigationDrawer 側邊欄顯示歷史對話
 * - 自動保存和加載對話歷史
 * - 支援創建新對話、切換對話、刪除對話
 * 
 * 🌐 繼承 BaseComponentActivity 以支援語言切換
 * 🎭 支援人設隔離 (Persona Isolation) - 四種不同的 AI 人設
 */
class AiChatComposeActivity : BaseComponentActivity() {
    
    // ✅ 關鍵修改：改用帶歷史記錄功能的 ViewModel
    private val viewModel: AiChatViewModelWithHistory by viewModels()
    
    // 🎭 當前助手類型
    private lateinit var assistantType: AssistantType
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 🎭 獲取助手類型
        val chatType = intent.getStringExtra("chat_type")
        assistantType = AssistantType.fromChatType(chatType)
        android.util.Log.d("AiChatComposeActivity", "🎭 助手類型: ${assistantType.name} (chat_type: $chatType)")
        
        // 設置助手類型到 ViewModel
        viewModel.setAssistantType(assistantType)
        
        // 加载大学名称映射
        loadUniversityMap()
        
        setContent {
            // 🎯 使用 APEX 專用主題，完全禁用紫色渲染
            ApexChatTheme {
                AiChatScreenWithDrawer(
                    viewModel = viewModel,
                    assistantType = assistantType,
                    onNavigateBack = { finish() },
                    onUniversityClick = { universityId, universityName ->
                        handleUniversityClick(universityId, universityName)
                    }
                )
            }
        }
        
        // 檢查是否需要創建新會話（首次進入時）
        if (viewModel.currentSessionId.value == null) {
            viewModel.createNewSession()
        }
    }
    
    /**
     * 加载大学名称映射
     */
    private fun loadUniversityMap() {
        lifecycleScope.launch {
            try {
                val firestore = FirebaseFirestore.getInstance()
                UniversityLinkHelper.loadUniversityMap(firestore)
                android.util.Log.d("AiChatComposeActivity", "✅ 大學名稱映射加載完成")
            } catch (e: Exception) {
                android.util.Log.e("AiChatComposeActivity", "❌ 加載大學名稱映射失敗", e)
            }
        }
    }
    
    /**
     * 处理大学点击事件
     * 導航到大學詳情頁面
     */
    private fun handleUniversityClick(universityId: String, universityName: String) {
        android.util.Log.d("AiChatComposeActivity", "🎯 用戶點擊大學: $universityName (ID: $universityId)")
        
        // 啟動大學詳情頁面
        val intent = android.content.Intent(this, com.youthcareerguide.app.ui.university.UniversityDetailActivity::class.java).apply {
            putExtra("universityId", universityId)
            putExtra("universityName", universityName)
        }
        startActivity(intent)
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 🎨 主畫面 Composable（帶側邊欄）
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreenWithDrawer(
    viewModel: AiChatViewModelWithHistory,
    assistantType: AssistantType = AssistantType.EDUCATION,
    onNavigateBack: () -> Unit,
    onUniversityClick: (String, String) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    
    // 觀察 ViewModel 的狀態
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val currentSessionId by viewModel.currentSessionId.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 🌐 獲取本地化字串
    val errorPrefix = stringResource(R.string.ai_error_prefix)
    
    // 🎭 根據助手類型獲取標題和副標題
    val (title, subtitle) = when (assistantType) {
        AssistantType.EDUCATION -> Pair(
            stringResource(R.string.ai_education_title),
            stringResource(R.string.ai_education_subtitle)
        )
        AssistantType.INTERVIEW -> Pair(
            stringResource(R.string.ai_interview_title),
            stringResource(R.string.ai_interview_subtitle)
        )
        AssistantType.CAREER -> Pair(
            stringResource(R.string.ai_career_title),
            stringResource(R.string.ai_career_subtitle)
        )
        AssistantType.PSYCHOLOGY -> Pair(
            stringResource(R.string.ai_psychology_title),
            stringResource(R.string.ai_psychology_subtitle)
        )
    }
    
    // 显示错误消息
    LaunchedEffect(error) {
        error?.let { errorMessage ->
            scope.launch {
                snackbarHostState.showSnackbar("$errorPrefix: $errorMessage")
            }
        }
    }
    
    // 自动滚动到底部
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }
    
    // 📱 側邊欄結構
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                // 🎯 顯式指定側邊欄背景色為主題表面色
                drawerContainerColor = MaterialTheme.colorScheme.surface,
            ) {
                ChatHistoryDrawerContent(
                    sessions = sessions,
                    currentSessionId = currentSessionId,
                    assistantType = assistantType,
                    onNewChat = {
                        viewModel.createNewSession()
                        scope.launch { drawerState.close() }
                    },
                    onSessionSelect = { session ->
                        viewModel.loadSession(session.id)
                        scope.launch { drawerState.close() }
                    },
                    onSessionDelete = { session ->
                        viewModel.deleteSession(session.id)
                    },
                    onClearAll = {
                        viewModel.clearAllSessions()
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        // 主聊天畫面
        Scaffold(
            // 🎯 關鍵修正：顯式指定 Scaffold 背景色，確保使用 APEX 品牌色
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "${assistantType.iconEmoji} $title",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        // 🍔 漢堡選單按鈕：點擊打開側邊欄
                        IconButton(
                            onClick = { 
                                scope.launch { 
                                    drawerState.open() 
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "開啟歷史紀錄",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        // 返回按鈕
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.ai_back))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    // 聊天消息列表
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = chatMessages,
                            key = { message -> message.id }
                        ) { message ->
                            ChatMessageItem(
                                message = message,
                                onUniversityClick = onUniversityClick
                            )
                        }
                        
                        // 🆕 場景選擇區域（僅在第一條消息後顯示）
                        if (chatMessages.size == 1 && !chatMessages.first().isFromUser) {
                            item {
                                QuickScenariosSection(
                                    assistantType = assistantType,
                                    onScenarioClick = { scenario ->
                                        viewModel.sendMessage(scenario)
                                    }
                                )
                            }
                        }
                    }
                    
                    // 加载指示器
                    if (isLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    
                    // 输入区域
                    ChatInputField(
                        messageText = messageText,
                        onMessageTextChange = { messageText = it },
                        onSendClick = {
                            if (messageText.isNotBlank()) {
                                viewModel.sendMessage(messageText)
                                messageText = ""
                            }
                        },
                        enabled = !isLoading
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 📚 側邊欄內容 - 歷史對話列表
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun ChatHistoryDrawerContent(
    sessions: List<ChatSessionEntity>,
    currentSessionId: String?,
    assistantType: AssistantType,
    onNewChat: () -> Unit,
    onSessionSelect: (ChatSessionEntity) -> Unit,
    onSessionDelete: (ChatSessionEntity) -> Unit,
    onClearAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // 📌 頭部區域
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 32.dp)
        ) {
            Column {
                Text(
                    text = "💬 對話記錄",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "共 ${sessions.size} 個對話",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }
        
        // 📌 新對話按鈕 (Gemini 風格)
        ExtendedFloatingActionButton(
            onClick = onNewChat,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(52.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(0.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("開啟新對話", fontWeight = FontWeight.SemiBold)
        }
        
        // 📌 歷史對話標籤
        if (sessions.isNotEmpty()) {
            Text(
                text = "最近的對話",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
            )
        }
        
        // 📌 歷史列表
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(sessions, key = { it.id }) { session ->
                SessionListItem(
                    session = session,
                    isSelected = session.id == currentSessionId,
                    onClick = { onSessionSelect(session) },
                    onDelete = { onSessionDelete(session) }
                )
            }
        }
        
        // 📌 底部清除按鈕
        if (sessions.isNotEmpty()) {
            Divider(modifier = Modifier.padding(horizontal = 16.dp))
            TextButton(
                onClick = onClearAll,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Icon(
                    Icons.Default.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "清除所有對話",
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun SessionListItem(
    session: ChatSessionEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    } else {
        Color.Transparent
    }
    
    NavigationDrawerItem(
        label = {
            Column {
                Text(
                    text = session.title.ifEmpty { "新對話" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
                if (session.lastMessagePreview.isNotEmpty()) {
                    Text(
                        text = session.lastMessagePreview,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        },
        selected = isSelected,
        onClick = onClick,
        icon = {
            Icon(
                Icons.Outlined.ChatBubbleOutline,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        },
        badge = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 時間標籤
                Text(
                    text = formatRelativeTime(session.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(Modifier.width(4.dp))
                // 刪除按鈕
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "刪除",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(64.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            unselectedContainerColor = Color.Transparent
        )
    )
}

/**
 * 格式化相對時間
 */
@Composable
fun formatRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "剛剛"
        diff < 3600_000 -> "${diff / 60_000}分鐘前"
        diff < 86400_000 -> "${diff / 3600_000}小時前"
        diff < 604800_000 -> "${diff / 86400_000}天前"
        else -> {
            SimpleDateFormat("M/d", Locale.getDefault()).format(Date(timestamp))
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 💬 聊天訊息項目
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onUniversityClick: (String, String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        // AI 頭像（左側，僅 AI 消息顯示）
        if (!message.isFromUser) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ai_apex),
                    contentDescription = "APEX助手",
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        
        Card(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isFromUser) 16.dp else 4.dp,
                bottomEnd = if (message.isFromUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isFromUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // AI 消息顯示角色標籤
                if (!message.isFromUser) {
                    Text(
                        text = "APEX助手",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isFromUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                
                if (message.isError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.ai_error_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        
        // 用戶頭像（右側，僅用戶消息顯示）
        if (message.isFromUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "用戶",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 🎯 快速場景選擇區域
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun QuickScenariosSection(
    assistantType: AssistantType,
    onScenarioClick: (String) -> Unit
) {
    when (assistantType) {
        AssistantType.PSYCHOLOGY -> {
            // 職業建議：6 個職場場景
            CareerScenariosChips(onScenarioClick)
        }
        AssistantType.CAREER -> {
            // 職涯規劃：3 個引導問題
            CareerPlanningQuestionsChips(onScenarioClick)
        }
        else -> {
            // 其他類型不顯示快速選項
        }
    }
}

/**
 * 職業建議 - 6 個職場場景 Chips
 */
@Composable
fun CareerScenariosChips(onScenarioClick: (String) -> Unit) {
    val scenarios = listOf(
        "💰 薪資談判" to "我想諮詢關於薪資談判的問題",
        "🤝 職場人際" to "我想諮詢關於職場人際的問題",
        "🔄 轉行焦慮" to "我想諮詢關於轉行焦慮的問題",
        "😰 工作壓力" to "我想諮詢關於工作壓力的問題",
        "📈 職業發展" to "我想諮詢關於職業發展的問題",
        "🚪 離職決策" to "我想諮詢關於離職決策的問題"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "💡 選擇職場場景",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        // 使用 Column + Row 代替 FlowRow（避免版本兼容問題）
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scenarios.take(2).forEach { (label, message) ->
                    SuggestionChip(
                        onClick = { onScenarioClick(message) },
                        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.weight(1f),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scenarios.drop(2).take(2).forEach { (label, message) ->
                    SuggestionChip(
                        onClick = { onScenarioClick(message) },
                        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.weight(1f),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scenarios.drop(4).forEach { (label, message) ->
                    SuggestionChip(
                        onClick = { onScenarioClick(message) },
                        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.weight(1f),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }
    }
}

/**
 * 職涯規劃 - 3 個引導問題 Chips
 */
@Composable
fun CareerPlanningQuestionsChips(onScenarioClick: (String) -> Unit) {
    val questions = listOf(
        "💰 收入目標" to "我希望5年後達到的收入水平是：",
        "⚖️ 工作平衡" to "關於工作與生活平衡，我的想法是：",
        "💪 個人優勢" to "我認為自己最大的優勢是："
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "💡 點擊問題開始回答",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            questions.forEach { (label, prompt) ->
                SuggestionChip(
                    onClick = { onScenarioClick(prompt) },
                    label = { Text(label) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// ⌨️ 輸入區域
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun ChatInputField(
    messageText: String,
    onMessageTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    enabled: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val inputPlaceholder = stringResource(R.string.ai_input_placeholder)
            val sendDescription = stringResource(R.string.ai_send)
            
            TextField(
                value = messageText,
                onValueChange = onMessageTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(inputPlaceholder) },
                enabled = enabled,
                singleLine = false,
                maxLines = 4,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // 發送按鈕（圓形）
            FilledIconButton(
                onClick = onSendClick,
                enabled = enabled && messageText.isNotBlank(),
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = sendDescription,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
