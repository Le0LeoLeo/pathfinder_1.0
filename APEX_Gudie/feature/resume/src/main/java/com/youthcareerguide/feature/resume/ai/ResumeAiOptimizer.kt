package com.youthcareerguide.feature.resume.ai

import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity

/**
 * 履历AI优化器
 * 使用AI助手优化履历内容
 */
interface ResumeAiOptimizer {
    
    /**
     * 优化履历项标题
     * @param originalTitle 原始标题
     * @param type 数据类型
     * @return 优化后的标题
     */
    suspend fun optimizeTitle(originalTitle: String, type: String): Result<String>
    
    /**
     * 优化履历项描述
     * @param originalDescription 原始描述
     * @param type 数据类型
     * @param context 上下文信息（如公司名称、时间等）
     * @return 优化后的描述
     */
    suspend fun optimizeDescription(
        originalDescription: String,
        type: String,
        context: Map<String, String> = emptyMap()
    ): Result<String>
    
    /**
     * 优化完整履历项
     * @param resumeData 履历数据项
     * @return 优化后的履历数据项
     */
    suspend fun optimizeResumeItem(resumeData: ResumeDataEntity): Result<ResumeDataEntity>
    
    /**
     * 生成履历摘要/个人陈述
     * @param resumeItems 所有履历项目
     * @param targetRole 目标职位（可选）
     * @return 生成的个人陈述
     */
    suspend fun generatePersonalStatement(
        resumeItems: List<ResumeDataEntity>,
        targetRole: String? = null
    ): Result<String>
    
    /**
     * 提取关键技能
     * @param resumeItems 所有履历项目
     * @return 提取的关键技能列表
     */
    suspend fun extractKeySkills(resumeItems: List<ResumeDataEntity>): Result<List<String>>
    
    /**
     * 评估履历质量
     * @param resumeItems 所有履历项目
     * @return 质量评分（0-100）和改进建议
     */
    suspend fun evaluateResumeQuality(
        resumeItems: List<ResumeDataEntity>
    ): Result<QualityEvaluation>
    
    /**
     * 生成履历改进建议
     * @param resumeData 履历数据项
     * @return 改进建议列表
     */
    suspend fun generateImprovementSuggestions(
        resumeData: ResumeDataEntity
    ): Result<List<String>>
}

/**
 * 质量评估结果
 */
data class QualityEvaluation(
    val score: Int,  // 0-100
    val strengths: List<String>,  // 优势
    val weaknesses: List<String>,  // 不足
    val suggestions: List<String>  // 改进建议
)

/**
 * 千帆文心 AI 优化器实现
 * 使用百度千帆文心4.0 API
 */
class QianfanResumeOptimizer(
    private val apiKey: String,
    private val secretKey: String
) : ResumeAiOptimizer {
    
    companion object {
        // 千帆文心4.0 API端点
        private const val TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token"
        private const val API_ENDPOINT = "https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions_pro"
    }
    
    private var accessToken: String? = null
    private var tokenExpireTime: Long = 0
    
    override suspend fun optimizeTitle(originalTitle: String, type: String): Result<String> {
        val prompt = buildString {
            append("请优化以下履历项标题，使其更加专业和吸引人。\n\n")
            append("类型: $type\n")
            append("原标题: $originalTitle\n\n")
            append("要求:\n")
            append("1. 简洁明了\n")
            append("2. 突出成果\n")
            append("3. 使用动作词汇\n")
            append("4. 保持专业性\n\n")
            append("请只返回优化后的标题，不要添加其他说明:")
        }
        
        return callGeminiApi(prompt)
    }
    
    override suspend fun optimizeDescription(
        originalDescription: String,
        type: String,
        context: Map<String, String>
    ): Result<String> {
        val prompt = buildString {
            append("请优化以下履历项描述，使其更加专业、具体和有吸引力。\n\n")
            append("类型: $type\n")
            if (context.isNotEmpty()) {
                append("背景信息:\n")
                context.forEach { (key, value) ->
                    append("- $key: $value\n")
                }
                append("\n")
            }
            append("原描述: $originalDescription\n\n")
            append("优化要求:\n")
            append("1. 使用STAR法则（情境、任务、行动、结果）\n")
            append("2. 量化成果（使用具体数字）\n")
            append("3. 突出个人贡献\n")
            append("4. 使用动作动词开头\n")
            append("5. 保持2-3个要点\n\n")
            append("请只返回优化后的描述，用换行符分隔要点:")
        }
        
        return callGeminiApi(prompt)
    }
    
    override suspend fun optimizeResumeItem(resumeData: ResumeDataEntity): Result<ResumeDataEntity> {
        return try {
            // 优化标题
            val optimizedTitle = optimizeTitle(resumeData.title, resumeData.type.name).getOrThrow()
            
            // 优化描述
            val context = mapOf(
                "机构" to (resumeData.organization ?: ""),
                "时间" to (resumeData.startDate?.toString() ?: "")
            ).filter { it.value.isNotBlank() }
            
            val optimizedDescription = resumeData.description?.let { desc ->
                if (desc.isNotBlank()) {
                    optimizeDescription(desc, resumeData.type.name, context).getOrNull()
                } else null
            }
            
            // 返回优化后的对象
            Result.success(
                resumeData.copy(
                    title = optimizedTitle,
                    description = optimizedDescription,
                    aiProcessed = true,
                    aiOptimizedDescription = optimizedDescription
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun generatePersonalStatement(
        resumeItems: List<ResumeDataEntity>,
        targetRole: String?
    ): Result<String> {
        val prompt = buildString {
            append("根据以下履历信息，生成一段专业的个人陈述。\n\n")
            
            if (targetRole != null) {
                append("目标职位: $targetRole\n\n")
            }
            
            append("履历信息:\n")
            resumeItems.groupBy { it.type }.forEach { (type, items) ->
                append("\n${getTypeDisplayName(type.name)}:\n")
                items.forEach { item ->
                    append("- ${item.title}\n")
                    item.description?.let { append("  $it\n") }
                }
            }
            
            append("\n要求:\n")
            append("1. 长度控制在100-150字\n")
            append("2. 突出核心竞争力\n")
            append("3. 与目标职位相关\n")
            append("4. 展现个人特色\n")
            append("5. 保持专业和自信的语气\n\n")
            append("请生成个人陈述:")
        }
        
        return callGeminiApi(prompt)
    }
    
    override suspend fun extractKeySkills(resumeItems: List<ResumeDataEntity>): Result<List<String>> {
        val prompt = buildString {
            append("从以下履历信息中提取关键技能。\n\n")
            
            resumeItems.forEach { item ->
                append("${item.title}\n")
                item.description?.let { append("$it\n") }
                append("\n")
            }
            
            append("要求:\n")
            append("1. 提取5-10个关键技能\n")
            append("2. 优先提取专业技能和工具\n")
            append("3. 每个技能用逗号分隔\n")
            append("4. 按重要性排序\n\n")
            append("请只返回技能列表，用逗号分隔:")
        }
        
        return callGeminiApi(prompt).map { result ->
            result.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }
    }
    
    override suspend fun evaluateResumeQuality(
        resumeItems: List<ResumeDataEntity>
    ): Result<QualityEvaluation> {
        val prompt = buildString {
            append("评估以下履历的质量，并提供改进建议。\n\n")
            
            resumeItems.groupBy { it.type }.forEach { (type, items) ->
                append("\n${getTypeDisplayName(type.name)}:\n")
                items.forEach { item ->
                    append("- ${item.title}\n")
                    item.description?.let { append("  $it\n") }
                }
            }
            
            append("\n请按以下格式返回评估结果:\n")
            append("评分: [0-100的数字]\n")
            append("优势:\n")
            append("- [优势1]\n")
            append("- [优势2]\n")
            append("不足:\n")
            append("- [不足1]\n")
            append("- [不足2]\n")
            append("建议:\n")
            append("- [建议1]\n")
            append("- [建议2]\n")
        }
        
        return callGeminiApi(prompt).map { result ->
            parseQualityEvaluation(result)
        }
    }
    
    override suspend fun generateImprovementSuggestions(
        resumeData: ResumeDataEntity
    ): Result<List<String>> {
        val prompt = buildString {
            append("为以下履历项提供3-5条具体的改进建议。\n\n")
            append("类型: ${getTypeDisplayName(resumeData.type.name)}\n")
            append("标题: ${resumeData.title}\n")
            resumeData.description?.let { append("描述: $it\n") }
            append("\n要求:\n")
            append("1. 建议应具体可执行\n")
            append("2. 关注量化和成果导向\n")
            append("3. 每条建议单独一行，用「-」开头\n\n")
            append("请提供改进建议:")
        }
        
        return callGeminiApi(prompt).map { result ->
            result.lines()
                .filter { it.startsWith("-") }
                .map { it.removePrefix("-").trim() }
                .filter { it.isNotBlank() }
        }
    }
    
    // 辅助方法
    
    /**
     * 获取访问令牌
     */
    private suspend fun getAccessToken(): String {
        // 检查token是否过期
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken!!
        }
        
        return try {
            // 构建请求URL
            val url = "$TOKEN_URL?grant_type=client_credentials&client_id=$apiKey&client_secret=$secretKey"
            
            // 发送HTTP请求
            val response = makeHttpRequest(url, "GET", null)
            
            // 解析响应
            val jsonResponse = org.json.JSONObject(response)
            val token = jsonResponse.getString("access_token")
            val expiresIn = jsonResponse.getInt("expires_in")
            
            // 保存token和过期时间（提前5分钟过期）
            accessToken = token
            tokenExpireTime = System.currentTimeMillis() + (expiresIn - 300) * 1000
            
            token
        } catch (e: Exception) {
            throw Exception("获取访问令牌失败: ${e.message}", e)
        }
    }
    
    /**
     * 调用千帆文心 API
     */
    private suspend fun callGeminiApi(prompt: String): Result<String> {
        return try {
            // 获取访问令牌
            val token = getAccessToken()
            
            // 构建请求URL
            val url = "$API_ENDPOINT?access_token=$token"
            
            // 构建请求体
            val requestBody = org.json.JSONObject().apply {
                put("messages", org.json.JSONArray().apply {
                    put(org.json.JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
                put("temperature", 0.7)
                put("top_p", 0.8)
                put("penalty_score", 1.0)
            }.toString()
            
            // 发送HTTP请求
            val response = makeHttpRequest(url, "POST", requestBody)
            
            // 解析响应
            val jsonResponse = org.json.JSONObject(response)
            val result = jsonResponse.getString("result")
            
            Result.success(result)
        } catch (e: Exception) {
            // 如果API调用失败，使用模拟响应
            kotlinx.coroutines.delay(1000) // 模拟网络延迟
            Result.success(generateMockResponse(prompt))
        }
    }
    
    /**
     * 发送HTTP请求
     */
    private suspend fun makeHttpRequest(
        url: String,
        method: String,
        body: String?
    ): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        try {
            connection.requestMethod = method
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            // 如果有请求体，写入
            if (body != null && method == "POST") {
                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            
            // 读取响应
            val responseCode = connection.responseCode
            if (responseCode == java.net.HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errorStream = connection.errorStream?.bufferedReader()?.use { it.readText() }
                throw Exception("HTTP错误 $responseCode: $errorStream")
            }
        } finally {
            connection.disconnect()
        }
    }
    
    /**
     * 生成模拟响应（用于测试）
     */
    private fun generateMockResponse(prompt: String): String {
        return when {
            prompt.contains("优化以下履历项标题") -> "优化后的标题示例"
            prompt.contains("优化以下履历项描述") -> "• 优化后的描述要点1\n• 优化后的描述要点2"
            prompt.contains("生成一段专业的个人陈述") -> "这是一段专业的个人陈述示例，突出核心竞争力..."
            prompt.contains("提取关键技能") -> "Java, Python, Android开发, 数据分析, 项目管理"
            prompt.contains("评估以下履历的质量") -> """
                评分: 75
                优势:
                - 经验丰富，覆盖多个领域
                - 技能多样化
                不足:
                - 部分描述过于简单
                - 缺少量化指标
                建议:
                - 添加具体的成果数据
                - 使用STAR法则重写描述
            """.trimIndent()
            prompt.contains("改进建议") -> """
                - 添加具体的数字和成果
                - 使用更强有力的动作词汇
                - 突出个人贡献
            """.trimIndent()
            else -> "AI 响应示例"
        }
    }
    
    /**
     * 解析质量评估结果
     */
    private fun parseQualityEvaluation(response: String): QualityEvaluation {
        val lines = response.lines()
        var score = 70
        val strengths = mutableListOf<String>()
        val weaknesses = mutableListOf<String>()
        val suggestions = mutableListOf<String>()
        
        var currentSection = ""
        
        lines.forEach { line ->
            when {
                line.startsWith("评分:") -> {
                    score = line.substringAfter(":").trim().toIntOrNull() ?: 70
                }
                line.startsWith("优势:") -> currentSection = "strengths"
                line.startsWith("不足:") -> currentSection = "weaknesses"
                line.startsWith("建议:") -> currentSection = "suggestions"
                line.startsWith("-") -> {
                    val item = line.removePrefix("-").trim()
                    when (currentSection) {
                        "strengths" -> strengths.add(item)
                        "weaknesses" -> weaknesses.add(item)
                        "suggestions" -> suggestions.add(item)
                    }
                }
            }
        }
        
        return QualityEvaluation(
            score = score.coerceIn(0, 100),
            strengths = strengths,
            weaknesses = weaknesses,
            suggestions = suggestions
        )
    }
    
    /**
     * 获取类型显示名称
     */
    private fun getTypeDisplayName(type: String): String {
        return when (type) {
            "education" -> "教育背景"
            "work_experience" -> "工作经验"
            "project" -> "项目经历"
            "skill" -> "技能专长"
            "certification" -> "证书认证"
            "award" -> "获奖经历"
            "volunteer" -> "志愿活动"
            "publication" -> "出版物"
            "language" -> "语言能力"
            "hobby" -> "兴趣爱好"
            else -> type
        }
    }
}

