package com.youthcareerguide.app.ai.chatbot.service

import com.youthcareerguide.app.ai.chatbot.data.LocalQA
import com.youthcareerguide.app.ai.chatbot.data.LocalQADao
import com.youthcareerguide.app.ai.chatbot.data.MatchType
import kotlinx.coroutines.flow.first
import java.util.regex.Pattern

/**
 * 本地问答管理器
 * 负责本地问答数据的匹配和管理
 */
class LocalQAManager(private val localQADao: LocalQADao) {
    
    /**
     * 搜索匹配的回答
     * 按优先级顺序：精确匹配 > 关键词匹配 > 模糊匹配
     */
    suspend fun findAnswer(userQuestion: String): String? {
        val normalizedQuestion = userQuestion.trim().lowercase()
        
        // 1. 精确匹配
        val exactMatch = findExactMatch(normalizedQuestion)
        if (exactMatch != null) return exactMatch
        
        // 2. 关键词匹配
        val keywordMatch = findKeywordMatch(normalizedQuestion)
        if (keywordMatch != null) return keywordMatch
        
        // 3. 模糊匹配
        val fuzzyMatch = findFuzzyMatch(normalizedQuestion)
        if (fuzzyMatch != null) return fuzzyMatch
        
        return null
    }
    
    /**
     * 精确匹配
     */
    private suspend fun findExactMatch(question: String): String? {
        return localQADao.getExactMatch(question)?.answer
    }
    
    /**
     * 关键词匹配
     */
    private suspend fun findKeywordMatch(question: String): String? {
        val allQA = localQADao.getAllActiveQA().first()
        
        // 按优先级排序，寻找最佳匹配
        for (qa in allQA.filter { it.matchType == MatchType.KEYWORD }) {
            val keywords = qa.keywords.split(",").map { it.trim().lowercase() }
            if (keywords.any { keyword -> question.contains(keyword) }) {
                return qa.answer
            }
        }
        
        return null
    }
    
    /**
     * 模糊匹配
     */
    private suspend fun findFuzzyMatch(question: String): String? {
        val allQA = localQADao.getAllActiveQA().first()
        
        for (qa in allQA.filter { it.matchType == MatchType.FUZZY }) {
            val similarity = calculateSimilarity(question, qa.question.lowercase())
            if (similarity > 0.7) { // 相似度阈值
                return qa.answer
            }
        }
        
        return null
    }
    
    /**
     * 正则表达式匹配
     */
    private suspend fun findRegexMatch(question: String): String? {
        val allQA = localQADao.getAllActiveQA().first()
        
        for (qa in allQA.filter { it.matchType == MatchType.REGEX }) {
            try {
                val pattern = Pattern.compile(qa.question, Pattern.CASE_INSENSITIVE)
                if (pattern.matcher(question).find()) {
                    return qa.answer
                }
            } catch (e: Exception) {
                // 忽略无效的正则表达式
                continue
            }
        }
        
        return null
    }
    
    /**
     * 添加新的问答对
     */
    suspend fun addQA(
        question: String,
        answer: String,
        keywords: String = "",
        category: String = "general",
        priority: Int = 0,
        matchType: MatchType = MatchType.KEYWORD
    ): Long {
        val qa = LocalQA(
            question = question,
            answer = answer,
            keywords = keywords,
            category = category,
            priority = priority,
            matchType = matchType
        )
        return localQADao.insertQA(qa)
    }
    
    /**
     * 获取所有活跃的问答
     */
    fun getAllActiveQA() = localQADao.getAllActiveQA()
    
    /**
     * 更新问答
     */
    suspend fun updateQA(qa: LocalQA) = localQADao.updateQA(qa)
    
    /**
     * 删除问答
     */
    suspend fun deleteQA(qa: LocalQA) = localQADao.deleteQA(qa)
    
    /**
     * 批量导入预设问答
     */
    suspend fun importPresetQA() {
        val presetQA = listOf(
            LocalQA(
                question = "澳门大学学费多少",
                answer = "澳门大学本科学费每年约MOP 92,000-120,000，研究生学费每年约MOP 100,000-150,000。具体费用因专业而异，建议咨询招生办获取最新信息。",
                keywords = "学费,费用,收费,多少钱,价格",
                category = "tuition",
                priority = 100,
                matchType = MatchType.KEYWORD
            ),
            LocalQA(
                question = "如何申请澳门大学",
                answer = "澳门大学申请流程：\n1. 准备申请材料（高中毕业证、成绩单、英语能力证明等）\n2. 在线提交申请\n3. 缴纳申请费\n4. 等待审核结果\n\n申请时间：本科每年2-6月，研究生每年11月-次年3月。",
                keywords = "申请,入学,报名,如何申请,申请流程,报考",
                category = "admission",
                priority = 100,
                matchType = MatchType.KEYWORD
            ),
            LocalQA(
                question = "澳门大学有哪些专业",
                answer = "澳门大学主要专业包括：\n• 工商管理（商学院）\n• 计算机科学（科技学院）\n• 英语研究（人文学院）\n• 土木工程（科技学院）\n• 心理学（社会科学学院）\n• 法学（法学院）\n• 医学（健康科学学院）\n• 教育学（教育学院）",
                keywords = "专业,学科,课程,学院,系别",
                category = "majors",
                priority = 90,
                matchType = MatchType.KEYWORD
            ),
            LocalQA(
                question = "澳门大学宿舍怎么样",
                answer = "澳门大学采用住宿学院制度，共有10个住宿学院。宿舍设施包括：\n• 空调、WiFi、书桌\n• 公共洗衣房\n• 学习室和休闲区\n• 24小时安保\n\n住宿费：每年约MOP 15,000-25,000",
                keywords = "宿舍,住宿,住宿学院,住房,住宿费",
                category = "dormitory",
                priority = 80,
                matchType = MatchType.KEYWORD
            )
        )
        
        localQADao.insertQAList(presetQA)
    }
    
    /**
     * 计算字符串相似度（简单实现）
     */
    private fun calculateSimilarity(s1: String, s2: String): Double {
        val longer = if (s1.length > s2.length) s1 else s2
        val shorter = if (s1.length > s2.length) s2 else s1
        
        if (longer.isEmpty()) return 1.0
        
        return (longer.length - levenshteinDistance(longer, shorter)) / longer.length.toDouble()
    }
    
    /**
     * 计算编辑距离
     */
    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j
        
        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                dp[i][j] = if (s1[i - 1] == s2[j - 1]) {
                    dp[i - 1][j - 1]
                } else {
                    1 + minOf(dp[i - 1][j], dp[i][j - 1], dp[i - 1][j - 1])
                }
            }
        }
        
        return dp[s1.length][s2.length]
    }
}

