package com.youthcareerguide.app.ai.chatbot.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/**
 * 文本格式化工具 - 自动识别并高亮关键信息
 * 用于优化聊天界面的视觉层级
 */
object TextFormatter {
    
    // 定义颜色
    private val UniversityColor = Color(0xFF1976D2)  // 蓝色 - 院校名称
    private val MajorColor = Color(0xFF388E3C)       // 绿色 - 专业名称
    private val DataColor = Color(0xFFD32F2F)        // 红色 - 关键数据
    private val ImportantColor = Color(0xFFE65100)   // 橙色 - 重要提示
    
    // 院校关键词
    private val universities = listOf(
        "澳門大學", "UM",
        "澳門科技大學", "MUST",
        "澳門理工大學", "IPM", "理工學院",
        "旅遊學院", "IFTM",
        "澳門城市大學", "MIM",
        "聖若瑟大學", "USJ",
        "清華大學", "清華",
        "北京大學", "北大",
        "人民大學", "人大",
        "復旦大學", "復旦",
        "浙江大學", "浙大"
    )
    
    // 专业关键词
    private val majors = listOf(
        "金融", "經濟", "商業", "會計", "管理",
        "電腦科學", "人工智能", "資訊科技", "軟件工程",
        "旅遊管理", "酒店管理", "會展管理",
        "博彩管理", "博彩研究",
        "傳播學", "新聞", "廣告",
        "醫學", "護理", "藥學", "生物醫學",
        "法律", "社會學", "心理學",
        "工程", "建築", "設計",
        "葡語", "英語", "翻譯"
    )
    
    // 数据模式（数字 + 关键词）
    private val dataPatterns = listOf(
        Regex("\\d+人"),           // XX人
        Regex("\\d+\\.\\d+%"),     // XX.X%
        Regex("\\d+%"),            // XX%
        Regex("\\d+-\\d+萬"),      // XX-XX萬
        Regex("\\d+萬"),           // XX萬
        Regex("\\d+,\\d+人"),      // X,XXX人
        Regex("\\d+分"),           // XX分
        Regex("第\\d+名"),         // 第X名
        Regex("\\d+年"),           // XXXX年
        Regex("202[0-9]年")        // 2020-2029年
    )
    
    // 重要提示关键词
    private val importantKeywords = listOf(
        "注意", "重要", "必須", "務必",
        "建議", "推薦", "適合", "優勢",
        "競爭激烈", "錄取率", "名額有限",
        "截止日期", "申請時間", "報名"
    )
    
    /**
     * 格式化文本，添加颜色和加粗
     */
    fun formatText(text: String): AnnotatedString {
        return buildAnnotatedString {
            var currentIndex = 0
            val textLength = text.length
            
            while (currentIndex < textLength) {
                var matched = false
                var matchLength = 0
                var matchStyle: SpanStyle? = null
                
                // 1. 检查院校名称
                for (university in universities.sortedByDescending { it.length }) {
                    if (text.startsWith(university, currentIndex, ignoreCase = true)) {
                        matchLength = university.length
                        matchStyle = SpanStyle(
                            color = UniversityColor,
                            fontWeight = FontWeight.Bold
                        )
                        matched = true
                        break
                    }
                }
                
                // 2. 检查专业名称
                if (!matched) {
                    for (major in majors.sortedByDescending { it.length }) {
                        if (text.startsWith(major, currentIndex, ignoreCase = true)) {
                            matchLength = major.length
                            matchStyle = SpanStyle(
                                color = MajorColor,
                                fontWeight = FontWeight.SemiBold
                            )
                            matched = true
                            break
                        }
                    }
                }
                
                // 3. 检查数据模式
                if (!matched) {
                    for (pattern in dataPatterns) {
                        val match = pattern.find(text, currentIndex)
                        if (match != null && match.range.first == currentIndex) {
                            matchLength = match.value.length
                            matchStyle = SpanStyle(
                                color = DataColor,
                                fontWeight = FontWeight.Bold
                            )
                            matched = true
                            break
                        }
                    }
                }
                
                // 4. 检查重要提示关键词
                if (!matched) {
                    for (keyword in importantKeywords) {
                        if (text.startsWith(keyword, currentIndex, ignoreCase = true)) {
                            matchLength = keyword.length
                            matchStyle = SpanStyle(
                                color = ImportantColor,
                                fontWeight = FontWeight.Bold
                            )
                            matched = true
                            break
                        }
                    }
                }
                
                if (matched && matchStyle != null) {
                    // 添加带格式的文本
                    withStyle(matchStyle) {
                        append(text.substring(currentIndex, currentIndex + matchLength))
                    }
                    currentIndex += matchLength
                } else {
                    // 添加普通文本
                    append(text[currentIndex])
                    currentIndex++
                }
            }
        }
    }
    
    /**
     * 简单格式化（仅加粗关键内容，不添加颜色）
     * 适用于不支持彩色文本的场景
     */
    fun formatTextSimple(text: String): AnnotatedString {
        return buildAnnotatedString {
            var currentIndex = 0
            val textLength = text.length
            val allKeywords = universities + majors + importantKeywords
            
            while (currentIndex < textLength) {
                var matched = false
                var matchLength = 0
                
                for (keyword in allKeywords.sortedByDescending { it.length }) {
                    if (text.startsWith(keyword, currentIndex, ignoreCase = true)) {
                        matchLength = keyword.length
                        matched = true
                        break
                    }
                }
                
                if (matched) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(currentIndex, currentIndex + matchLength))
                    }
                    currentIndex += matchLength
                } else {
                    append(text[currentIndex])
                    currentIndex++
                }
            }
        }
    }
}

