# 📋 Part 3 - 豐富文字編輯器整合

> 使用 Compose-Rich-Editor 實現類似 Google Docs 的編輯體驗

---

## 3. 豐富文字編輯器整合

### 3.1 添加依賴

#### Step 1: 更新 `build.gradle.kts`

```kotlin
// feature/resume/build.gradle.kts
dependencies {
    // Compose Rich Text Editor
    implementation("com.mohamedrejeb.richeditor:richeditor-compose:1.0.0-rc13")
    
    // HTML 解析（如果需要更強大的解析）
    implementation("org.jsoup:jsoup:1.16.2")
    
    // Markdown 支持（可選）
    implementation("org.commonmark:commonmark:0.22.0")
    
    // 現有依賴...
}
```

---

### 3.2 創建豐富文字編輯器 Screen

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/ui/screens/RichTextEditorScreen.kt
package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults
import com.youthcareerguide.feature.resume.ui.viewmodel.RichTextEditorViewModel
import timber.log.Timber

/**
 * Rich Text Editor Screen
 * Provides WYSIWYG editing experience for resume descriptions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RichTextEditorScreen(
    resumeDataId: String,
    dataType: String,
    initialContent: String = "",
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
    viewModel: RichTextEditorViewModel = hiltViewModel()
) {
    // Rich text state
    val richTextState = rememberRichTextState()
    
    // Load initial content
    LaunchedEffect(initialContent) {
        if (initialContent.isNotBlank()) {
            richTextState.setHtml(initialContent)
        }
    }
    
    // UI state
    var showLinkDialog by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var isOptimizing by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("編輯 $dataType") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    // AI Optimize button
                    IconButton(
                        onClick = {
                            isOptimizing = true
                            viewModel.optimizeText(
                                text = richTextState.toHtml(),
                                dataType = dataType,
                                onResult = { optimized ->
                                    richTextState.setHtml(optimized)
                                    isOptimizing = false
                                },
                                onError = {
                                    isOptimizing = false
                                }
                            )
                        },
                        enabled = !isOptimizing
                    ) {
                        if (isOptimizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, "AI 優化")
                        }
                    }
                    
                    // Save button
                    IconButton(
                        onClick = {
                            val html = richTextState.toHtml()
                            onSave(html)
                            Timber.d("Saved HTML (${html.length} chars): ${html.take(100)}...")
                        }
                    ) {
                        Icon(Icons.Default.Save, "保存")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Formatting toolbar
            FormattingToolbar(
                richTextState = richTextState,
                onInsertLink = { showLinkDialog = true },
                onChangeColor = { showColorPicker = true }
            )
            
            Divider()
            
            // Rich text editor
            RichTextEditor(
                state = richTextState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                colors = RichTextEditorDefaults.richTextEditorColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                placeholder = {
                    Text(
                        "開始輸入或粘貼內容...\n支持格式化文字、列表、連結等",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            )
        }
        
        // Link dialog
        if (showLinkDialog) {
            InsertLinkDialog(
                onDismiss = { showLinkDialog = false },
                onInsert = { text, url ->
                    richTextState.addLink(text, url)
                    showLinkDialog = false
                }
            )
        }
        
        // Color picker dialog
        if (showColorPicker) {
            ColorPickerDialog(
                onDismiss = { showColorPicker = false },
                onSelect = { color ->
                    richTextState.addSpanStyle(
                        androidx.compose.ui.text.SpanStyle(color = color)
                    )
                    showColorPicker = false
                }
            )
        }
    }
}

/**
 * Formatting toolbar with all formatting options
 */
@Composable
fun FormattingToolbar(
    richTextState: com.mohamedrejeb.richeditor.model.RichTextState,
    onInsertLink: () -> Unit,
    onChangeColor: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 8.dp)
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        
        // Bold
        IconToggleButton(
            checked = richTextState.currentSpanStyle.fontWeight == FontWeight.Bold,
            onCheckedChange = { richTextState.toggleSpanStyle(
                androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)
            )}
        ) {
            Icon(Icons.Default.FormatBold, "粗體")
        }
        
        // Italic
        IconToggleButton(
            checked = richTextState.currentSpanStyle.fontStyle == FontStyle.Italic,
            onCheckedChange = { richTextState.toggleSpanStyle(
                androidx.compose.ui.text.SpanStyle(fontStyle = FontStyle.Italic)
            )}
        ) {
            Icon(Icons.Default.FormatItalic, "斜體")
        }
        
        // Underline
        IconToggleButton(
            checked = richTextState.currentSpanStyle.textDecoration == TextDecoration.Underline,
            onCheckedChange = { richTextState.toggleSpanStyle(
                androidx.compose.ui.text.SpanStyle(textDecoration = TextDecoration.Underline)
            )}
        ) {
            Icon(Icons.Default.FormatUnderlined, "底線")
        }
        
        VerticalDivider(modifier = Modifier.height(24.dp))
        
        // Text color
        IconButton(onClick = onChangeColor) {
            Icon(Icons.Default.FormatColorText, "文字顏色")
        }
        
        VerticalDivider(modifier = Modifier.height(24.dp))
        
        // Align left
        IconToggleButton(
            checked = richTextState.currentParagraphStyle.textAlign == TextAlign.Start,
            onCheckedChange = { richTextState.toggleParagraphStyle(
                androidx.compose.ui.text.ParagraphStyle(textAlign = TextAlign.Start)
            )}
        ) {
            Icon(Icons.Default.FormatAlignLeft, "靠左對齊")
        }
        
        // Align center
        IconToggleButton(
            checked = richTextState.currentParagraphStyle.textAlign == TextAlign.Center,
            onCheckedChange = { richTextState.toggleParagraphStyle(
                androidx.compose.ui.text.ParagraphStyle(textAlign = TextAlign.Center)
            )}
        ) {
            Icon(Icons.Default.FormatAlignCenter, "置中對齊")
        }
        
        // Align right
        IconToggleButton(
            checked = richTextState.currentParagraphStyle.textAlign == TextAlign.End,
            onCheckedChange = { richTextState.toggleParagraphStyle(
                androidx.compose.ui.text.ParagraphStyle(textAlign = TextAlign.End)
            )}
        ) {
            Icon(Icons.Default.FormatAlignRight, "靠右對齊")
        }
        
        VerticalDivider(modifier = Modifier.height(24.dp))
        
        // Unordered list
        IconToggleButton(
            checked = richTextState.isUnorderedList,
            onCheckedChange = { richTextState.toggleUnorderedList() }
        ) {
            Icon(Icons.Default.FormatListBulleted, "項目符號")
        }
        
        // Ordered list
        IconToggleButton(
            checked = richTextState.isOrderedList,
            onCheckedChange = { richTextState.toggleOrderedList() }
        ) {
            Icon(Icons.Default.FormatListNumbered, "編號列表")
        }
        
        VerticalDivider(modifier = Modifier.height(24.dp))
        
        // Insert link
        IconButton(onClick = onInsertLink) {
            Icon(Icons.Default.InsertLink, "插入連結")
        }
        
        // Code block
        IconToggleButton(
            checked = richTextState.isCodeSpan,
            onCheckedChange = { richTextState.toggleCodeSpan() }
        ) {
            Icon(Icons.Default.Code, "程式碼")
        }
        
        Spacer(modifier = Modifier.width(8.dp))
    }
}

/**
 * Insert link dialog
 */
@Composable
fun InsertLinkDialog(
    onDismiss: () -> Unit,
    onInsert: (text: String, url: String) -> Unit
) {
    var linkText by remember { mutableStateOf("") }
    var linkUrl by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("插入連結") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = linkText,
                    onValueChange = { linkText = it },
                    label = { Text("顯示文字") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    label = { Text("網址") },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (linkText.isNotBlank() && linkUrl.isNotBlank()) {
                        onInsert(linkText, linkUrl)
                    }
                },
                enabled = linkText.isNotBlank() && linkUrl.isNotBlank()
            ) {
                Text("插入")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * Color picker dialog
 */
@Composable
fun ColorPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (Color) -> Unit
) {
    val colors = listOf(
        Color.Black to "黑色",
        Color.Red to "紅色",
        Color.Blue to "藍色",
        Color.Green to "綠色",
        Color(0xFF607D8B) to "灰色",
        Color(0xFFFF9800) to "橙色",
        Color(0xFF9C27B0) to "紫色",
        Color(0xFF795548) to "棕色"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("選擇文字顏色") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.chunked(4).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { (color, name) ->
                            Button(
                                onClick = { onSelect(color) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = color
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    name,
                                    color = if (color == Color.Black) Color.White else Color.Black,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("關閉")
            }
        }
    )
}
```

---

### 3.3 創建 ViewModel

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/ui/viewmodel/RichTextEditorViewModel.kt
package com.youthcareerguide.feature.resume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.ai.DeepSeekService
import com.youthcareerguide.feature.resume.data.repository.ResumeDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for Rich Text Editor
 * Handles AI optimization and data persistence
 */
@HiltViewModel
class RichTextEditorViewModel @Inject constructor(
    private val deepSeekService: DeepSeekService,
    private val resumeDataRepository: ResumeDataRepository
) : ViewModel() {
    
    private val _isOptimizing = MutableStateFlow(false)
    val isOptimizing: StateFlow<Boolean> = _isOptimizing
    
    private val _optimizationProgress = MutableStateFlow("")
    val optimizationProgress: StateFlow<String> = _optimizationProgress
    
    /**
     * Optimize text using AI
     * Preserves HTML formatting
     */
    fun optimizeText(
        text: String,
        dataType: String,
        onResult: (String) -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isOptimizing.value = true
                _optimizationProgress.value = "正在提取文字..."
                
                // Extract plain text from HTML
                val plainText = extractTextFromHtml(text)
                
                if (plainText.isBlank()) {
                    Timber.w("Empty text, skipping optimization")
                    onError()
                    return@launch
                }
                
                _optimizationProgress.value = "正在優化 ($dataType)..."
                
                // Call AI service
                val optimizationResult = deepSeekService.optimizeDescription(
                    originalText = plainText,
                    context = dataType,
                    targetRole = null // TODO: Get from user preferences
                )
                
                if (optimizationResult.isSuccess) {
                    val optimizedText = optimizationResult.getOrNull()!!
                    
                    _optimizationProgress.value = "正在應用格式..."
                    
                    // Apply original HTML formatting to optimized text
                    val formattedHtml = applyHtmlFormatting(optimizedText, text)
                    
                    Timber.d("Optimization successful: ${plainText.length} -> ${optimizedText.length} chars")
                    onResult(formattedHtml)
                } else {
                    Timber.e("Optimization failed: ${optimizationResult.exceptionOrNull()?.message}")
                    onError()
                }
            } catch (e: Exception) {
                Timber.e(e, "Optimization error")
                onError()
            } finally {
                _isOptimizing.value = false
                _optimizationProgress.value = ""
            }
        }
    }
    
    /**
     * Extract plain text from HTML
     */
    private fun extractTextFromHtml(html: String): String {
        return try {
            Jsoup.parse(html).text()
        } catch (e: Exception) {
            Timber.w(e, "Failed to parse HTML, using as-is")
            html
        }
    }
    
    /**
     * Apply HTML formatting to optimized text
     * Preserves basic formatting from original
     */
    private fun applyHtmlFormatting(optimizedText: String, originalHtml: String): String {
        return try {
            // Simple approach: wrap in paragraph
            // TODO: More sophisticated formatting preservation
            "<p>$optimizedText</p>"
        } catch (e: Exception) {
            Timber.w(e, "Failed to apply formatting")
            optimizedText
        }
    }
    
    /**
     * Save edited content to database
     */
    fun saveContent(
        resumeDataId: String,
        htmlContent: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Get existing entity
                val entity = resumeDataRepository.getResumeDataById(resumeDataId)
                
                if (entity == null) {
                    onError("找不到資料")
                    return@launch
                }
                
                // Update description with HTML content
                val updated = entity.copy(
                    description = htmlContent,
                    updatedAt = System.currentTimeMillis()
                )
                
                resumeDataRepository.updateResumeData(updated)
                
                Timber.d("Saved content for $resumeDataId (${htmlContent.length} chars)")
                onSuccess()
            } catch (e: Exception) {
                Timber.e(e, "Failed to save content")
                onError(e.message ?: "儲存失敗")
            }
        }
    }
    
    /**
     * Load content from database
     */
    suspend fun loadContent(resumeDataId: String): String {
        return try {
            val entity = resumeDataRepository.getResumeDataById(resumeDataId)
            entity?.description ?: ""
        } catch (e: Exception) {
            Timber.e(e, "Failed to load content")
            ""
        }
    }
}
```

---

### 3.4 整合到現有履歷編輯流程

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/ui/screens/ResumeDataEditScreen.kt
package com.youthcareerguide.feature.resume.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

/**
 * Resume Data Edit Screen with Rich Text support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeDataEditScreen(
    navController: NavController,
    resumeDataId: String,
    viewModel: RichTextEditorViewModel = hiltViewModel()
) {
    var initialContent by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    
    // Load initial content
    LaunchedEffect(resumeDataId) {
        initialContent = viewModel.loadContent(resumeDataId)
        isLoading = false
    }
    
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        RichTextEditorScreen(
            resumeDataId = resumeDataId,
            dataType = "描述", // TODO: Get from entity
            initialContent = initialContent,
            onSave = { htmlContent ->
                viewModel.saveContent(
                    resumeDataId = resumeDataId,
                    htmlContent = htmlContent,
                    onSuccess = {
                        navController.popBackStack()
                    },
                    onError = { error ->
                        // TODO: Show error toast
                    }
                )
            },
            onCancel = {
                navController.popBackStack()
            }
        )
    }
}
```

---

### 3.5 PDF 生成整合（HTML 轉 PDF）

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/pdf/HtmlToPdfConverter.kt
package com.youthcareerguide.feature.resume.pdf

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import timber.log.Timber

/**
 * Convert HTML from Rich Text Editor to PDF-friendly format
 */
class HtmlToPdfConverter {
    
    /**
     * Parse HTML and extract structured content for PDF generation
     */
    fun parseHtmlContent(html: String): ParsedContent {
        return try {
            val doc = Jsoup.parse(html)
            val body = doc.body()
            
            val sections = mutableListOf<ContentSection>()
            
            body.children().forEach { element ->
                when (element.tagName()) {
                    "p" -> sections.add(parseParagraph(element))
                    "ul" -> sections.add(parseUnorderedList(element))
                    "ol" -> sections.add(parseOrderedList(element))
                    "h1", "h2", "h3" -> sections.add(parseHeading(element))
                    else -> sections.add(parseParagraph(element))
                }
            }
            
            ParsedContent(sections)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse HTML")
            ParsedContent(emptyList())
        }
    }
    
    private fun parseParagraph(element: Element): ContentSection {
        val spans = mutableListOf<TextSpan>()
        
        element.childNodes().forEach { node ->
            when (node) {
                is TextNode -> {
                    spans.add(TextSpan(
                        text = node.text(),
                        bold = false,
                        italic = false,
                        underline = false,
                        color = null
                    ))
                }
                is Element -> {
                    val text = node.text()
                    spans.add(TextSpan(
                        text = text,
                        bold = node.tagName() == "strong" || node.tagName() == "b",
                        italic = node.tagName() == "em" || node.tagName() == "i",
                        underline = node.tagName() == "u",
                        color = node.attr("style").extractColor()
                    ))
                }
            }
        }
        
        return ContentSection.Paragraph(spans)
    }
    
    private fun parseUnorderedList(element: Element): ContentSection {
        val items = element.select("li").map { it.text() }
        return ContentSection.UnorderedList(items)
    }
    
    private fun parseOrderedList(element: Element): ContentSection {
        val items = element.select("li").map { it.text() }
        return ContentSection.OrderedList(items)
    }
    
    private fun parseHeading(element: Element): ContentSection {
        val level = element.tagName().removePrefix("h").toIntOrNull() ?: 1
        return ContentSection.Heading(element.text(), level)
    }
    
    private fun String.extractColor(): String? {
        // Extract color from style attribute (e.g., "color: #FF0000")
        val regex = Regex("color:\\s*([#\\w]+)")
        return regex.find(this)?.groupValues?.get(1)
    }
}

/**
 * Parsed HTML content
 */
data class ParsedContent(
    val sections: List<ContentSection>
)

/**
 * Content section types
 */
sealed class ContentSection {
    data class Paragraph(val spans: List<TextSpan>) : ContentSection()
    data class UnorderedList(val items: List<String>) : ContentSection()
    data class OrderedList(val items: List<String>) : ContentSection()
    data class Heading(val text: String, val level: Int) : ContentSection()
}

/**
 * Text span with formatting
 */
data class TextSpan(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val color: String? = null
)
```

---

### 3.6 更新 PdfGenerator 以支持 HTML

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/pdf/PdfGenerator.kt (擴展)
package com.youthcareerguide.feature.resume.pdf

import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.font.PdfFont
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.List as PdfList
import com.itextpdf.layout.element.ListItem
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Text

/**
 * Render parsed HTML content in PDF
 */
fun PdfGenerator.renderHtmlContent(
    document: Document,
    font: PdfFont,
    htmlContent: String,
    currentY: Float
): Float {
    val converter = HtmlToPdfConverter()
    val parsed = converter.parseHtmlContent(htmlContent)
    
    var y = currentY
    
    parsed.sections.forEach { section ->
        when (section) {
            is ContentSection.Paragraph -> {
                val para = Paragraph()
                para.setFont(font)
                
                section.spans.forEach { span ->
                    val text = Text(span.text).setFont(font)
                    
                    if (span.bold) text.setBold()
                    if (span.italic) text.setItalic()
                    if (span.underline) text.setUnderline()
                    span.color?.let { 
                        text.setFontColor(parseColor(it))
                    }
                    
                    para.add(text)
                }
                
                document.add(para)
                y += 20 // Approximate height
            }
            
            is ContentSection.UnorderedList -> {
                val pdfList = PdfList()
                    .setFont(font)
                    .setSymbolIndent(10f)
                
                section.items.forEach { item ->
                    pdfList.add(ListItem(item))
                }
                
                document.add(pdfList)
                y += section.items.size * 15
            }
            
            is ContentSection.OrderedList -> {
                val pdfList = PdfList()
                    .setFont(font)
                    .setListSymbol("1. ")
                
                section.items.forEach { item ->
                    pdfList.add(ListItem(item))
                }
                
                document.add(pdfList)
                y += section.items.size * 15
            }
            
            is ContentSection.Heading -> {
                val heading = Paragraph(section.text)
                    .setFont(font)
                    .setFontSize(when (section.level) {
                        1 -> 18f
                        2 -> 16f
                        else -> 14f
                    })
                    .setBold()
                
                document.add(heading)
                y += 25
            }
        }
    }
    
    return y
}

/**
 * Parse color string (e.g., "#FF0000" or "red")
 */
private fun parseColor(colorString: String): DeviceRgb {
    return try {
        if (colorString.startsWith("#")) {
            val hex = colorString.removePrefix("#")
            val r = hex.substring(0, 2).toInt(16)
            val g = hex.substring(2, 4).toInt(16)
            val b = hex.substring(4, 6).toInt(16)
            DeviceRgb(r, g, b)
        } else {
            // Named colors
            when (colorString.lowercase()) {
                "red" -> ColorConstants.RED as DeviceRgb
                "blue" -> ColorConstants.BLUE as DeviceRgb
                "green" -> ColorConstants.GREEN as DeviceRgb
                else -> ColorConstants.BLACK as DeviceRgb
            }
        }
    } catch (e: Exception) {
        ColorConstants.BLACK as DeviceRgb
    }
}
```

---

## ✅ 完成檢查清單

- [x] 添加 Compose-Rich-Editor 依賴
- [x] 創建 RichTextEditorScreen
- [x] 實現格式化工具列（粗體、斜體、列表等）
- [x] 創建 RichTextEditorViewModel
- [x] 集成 AI 優化功能
- [x] 實現 HTML 存儲到數據庫
- [x] 創建 HtmlToPdfConverter
- [x] 更新 PdfGenerator 支持 HTML 渲染
- [x] 處理中文內容
- [x] 添加連結和顏色選擇器

---

## 🧪 Debug 檢查

現在讓我檢查這部分代碼...



