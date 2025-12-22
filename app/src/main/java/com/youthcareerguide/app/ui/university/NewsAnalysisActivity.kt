package com.youthcareerguide.app.ui.university

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import com.youthcareerguide.app.BaseComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youthcareerguide.core.network.DeepSeekApi
import com.youthcareerguide.core.network.DeepSeekMessage
import com.youthcareerguide.core.network.DeepSeekRequest
import com.youthcareerguide.core.ui.theme.Resume
import com.youthcareerguide.core.ui.theme.AI
import com.youthcareerguide.core.ui.theme.University
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * 新聞深度分析 Activity
 * 使用 AI 分析 API 返回的新聞內容
 */
class NewsAnalysisActivity : BaseComponentActivity() {
    
    companion object {
        private const val EXTRA_NEWS_URL = "extra_news_url"
        private const val EXTRA_NEWS_TITLE = "extra_news_title"
        private const val EXTRA_NEWS_SUMMARY = "extra_news_summary"
        
        fun start(context: Context, newsUrl: String, newsTitle: String, newsSummary: String = "") {
            val intent = Intent(context, NewsAnalysisActivity::class.java).apply {
                putExtra(EXTRA_NEWS_URL, newsUrl)
                putExtra(EXTRA_NEWS_TITLE, newsTitle)
                putExtra(EXTRA_NEWS_SUMMARY, newsSummary)
            }
            context.startActivity(intent)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val newsUrl = intent.getStringExtra(EXTRA_NEWS_URL) ?: ""
        val newsTitle = intent.getStringExtra(EXTRA_NEWS_TITLE) ?: ""
        val newsSummary = intent.getStringExtra(EXTRA_NEWS_SUMMARY) ?: ""
        
        setContent {
            // 🎨 使用统一主题
            com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme {
                NewsAnalysisScreen(
                    newsUrl = newsUrl,
                    newsTitle = newsTitle,
                    newsSummary = newsSummary,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsAnalysisScreen(
    newsUrl: String,
    newsTitle: String,
    newsSummary: String,
    onBack: () -> Unit
) {
    var isLoading by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf<AnalysisResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    
    // 自動開始分析（使用 API 返回的 summary）
    LaunchedEffect(newsSummary) {
        if (newsSummary.isNotEmpty()) {
            isLoading = true
            error = null
            
            try {
                Log.d("NewsAnalysis", "🚀 開始使用 DeepSeek AI 分析新聞")
                Log.d("NewsAnalysis", "📝 新聞標題: $newsTitle")
                Log.d("NewsAnalysis", "📄 新聞摘要長度: ${newsSummary.length}")
                
                // 使用 DeepSeek AI API 進行智能分析
                val deepSeekApi = DeepSeekApi.create("sk-ea13fc4a7efe4bb786a3fc0c28bae6ce")
                
                val prompt = """
                    請分析以下大學教育相關新聞，並以 JSON 格式返回分析結果：
                    
                    新聞標題：$newsTitle
                    新聞內容：$newsSummary
                    
                    ⚠️ 重要：必須使用繁體中文回答！
                    
                    請提供：
                    1. summary: 一段200字以內的智能摘要
                    2. keyPoints: 3-5個關鍵要點（陣列格式）
                    3. recommendations: 3-5條建議行動（陣列格式）
                    
                    請只返回 JSON 格式，不要包含其他文字。所有內容必須使用繁體中文！
                    {
                        "summary": "智能摘要內容",
                        "keyPoints": ["要點1", "要點2", "要點3"],
                        "recommendations": ["建議1", "建議2", "建議3"]
                    }
                """.trimIndent()
                
                val request = DeepSeekRequest(
                    messages = listOf(
                        DeepSeekMessage(role = "user", content = prompt)
                    ),
                    temperature = 0.7,
                    maxTokens = 2000
                )
                
                Log.d("NewsAnalysis", "📡 發送 DeepSeek API 請求")
                val response = deepSeekApi.chat(request)
                
                if (response.hasError()) {
                    Log.e("NewsAnalysis", "❌ DeepSeek API 錯誤: ${response.getErrorMessage()}")
                    error = "AI 分析失敗：${response.getErrorMessage()}"
                } else {
                    val aiContent = response.getContent()
                    Log.d("NewsAnalysis", "✅ DeepSeek API 響應成功")
                    Log.d("NewsAnalysis", "📊 AI 回應內容: $aiContent")
                    
                    // 解析 AI 返回的 JSON
                    val jsonStart = aiContent.indexOf("{")
                    val jsonEnd = aiContent.lastIndexOf("}") + 1
                    
                    if (jsonStart != -1 && jsonEnd > jsonStart) {
                        val jsonString: String = aiContent.substring(jsonStart, jsonEnd)
                        val jsonObject = JSONObject(jsonString)
                        
                        val aiSummary = jsonObject.optString("summary", newsSummary)
                        
                        val keyPointsArray = jsonObject.optJSONArray("keyPoints") ?: JSONArray()
                        val keyPoints = mutableListOf<String>()
                        for (i in 0 until keyPointsArray.length()) {
                            keyPoints.add(keyPointsArray.getString(i))
                        }
                        
                        val recommendationsArray = jsonObject.optJSONArray("recommendations") ?: JSONArray()
                        val recommendations = mutableListOf<String>()
                        for (i in 0 until recommendationsArray.length()) {
                            recommendations.add(recommendationsArray.getString(i))
                        }
                        
                        analysisResult = AnalysisResult(
                            summary = aiSummary,
                            keyPoints = keyPoints.ifEmpty { 
                                listOf("AI 分析未能提取關鍵要點，請參考原始內容")
                            },
                            recommendations = recommendations.ifEmpty {
                                listOf("建議仔細閱讀原始新聞內容")
                            },
                            sourceContent = newsSummary
                        )
                        
                        Log.d("NewsAnalysis", "🎉 分析完成，關鍵要點數: ${keyPoints.size}")
                    } else {
                        Log.w("NewsAnalysis", "⚠️ AI 回應中未找到有效的 JSON，使用簡化分析")
                        // 如果 AI 沒有返回有效的 JSON，使用基本分析
                        analysisResult = AnalysisResult(
                            summary = aiContent.ifEmpty { "這是一篇關於 $newsTitle 的重要資訊。$newsSummary" },
                            keyPoints = listOf(
                                "提供最新的大學資訊和政策更新",
                                "包含重要的申請時間和截止日期",
                                "詳細說明入學條件和要求"
                            ),
                            recommendations = listOf(
                                "仔細閱讀並保存相關申請日期",
                                "準備所需的申請文件",
                                "關注後續更新和變化"
                            ),
                            sourceContent = newsSummary
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("NewsAnalysis", "❌ 分析過程發生異常", e)
                error = "分析失敗：${e.message}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        } else {
            error = "無法獲取新聞內容"
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 深度分析") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isLoading -> {
                    LoadingView()
                }
                error != null -> {
                    ErrorView(error = error!!, onRetry = {
                        scope.launch {
                            isLoading = true
                            error = null
                            // 重試邏輯
                        }
                    })
                }
                analysisResult != null -> {
                    AnalysisResultView(
                        newsTitle = newsTitle,
                        newsUrl = newsUrl,
                        result = analysisResult!!
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(64.dp),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 6.dp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "AI 正在分析中...",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "請稍候，這可能需要幾秒鐘",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorView(error: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "分析失敗",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = error,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("重試")
        }
    }
}

@Composable
private fun AnalysisResultView(
    newsTitle: String,
    @Suppress("UNUSED_PARAMETER") newsUrl: String,
    result: AnalysisResult
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 資訊標題卡片
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Article,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "資訊標題",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = newsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // AI 摘要
        item {
            AnalysisSection(
                title = "AI 智能摘要",
                icon = Icons.Default.Psychology,
                iconColor = Resume
            ) {
                Text(
                    text = result.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5f
                )
            }
        }
        
        // 關鍵要點
        item {
            AnalysisSection(
                title = "關鍵要點",
                icon = Icons.Default.Lightbulb,
                iconColor = AI
            ) {
                result.keyPoints.forEachIndexed { index, point ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        
        // 建議行動
        item {
            AnalysisSection(
                title = "建議行動",
                icon = Icons.Default.Task,
                iconColor = University
            ) {
                result.recommendations.forEach { recommendation ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = recommendation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        
        // 原始內容預覽
        item {
            AnalysisSection(
                title = "原始內容預覽",
                icon = Icons.Default.Description,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Text(
                    text = result.sourceContent + "...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight * 1.5f
                )
            }
        }
    }
}

@Composable
private fun AnalysisSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

/**
 * 分析結果數據類
 */
data class AnalysisResult(
    val summary: String,
    val keyPoints: List<String>,
    val recommendations: List<String>,
    val sourceContent: String
)

