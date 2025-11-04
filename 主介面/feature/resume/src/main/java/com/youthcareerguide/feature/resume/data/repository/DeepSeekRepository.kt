package com.youthcareerguide.feature.resume.data.repository

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.youthcareerguide.feature.resume.data.api.deepseek.*
import com.youthcareerguide.feature.resume.data.model.AiAnalysisResult
import com.youthcareerguide.feature.resume.data.model.DocumentExtractionResult
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * DeepSeek AI 服務倉庫
 */
class DeepSeekRepository(private val gson: Gson) {

    private val apiService: DeepSeekApiService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.deepseek.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(DeepSeekApiService::class.java)
    }

    /**
     * 分析履歷內容並提取關鍵部分
     */
    suspend fun analyzeResumeContent(resumeText: String): Result<AiAnalysisResult> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    分析以下履歷內容，提取關鍵部分：姓名、電子郵箱、電話、個人簡介、教育、工作經驗、技能、成就。
                    請以 JSON 格式返回結果，確保所有字段都存在，如果某個字段沒有內容，請返回空字符串或空列表。
                    範例 JSON 格式：
                    {
                      "name": "姓名",
                      "email": "電子郵箱",
                      "phone": "電話",
                      "summary": "個人簡介",
                      "education": [
                        {
                          "institution": "學校名稱",
                          "degree": "學位",
                          "fieldOfStudy": "專業",
                          "startDate": "開始日期",
                          "endDate": "結束日期"
                        }
                      ],
                      "workExperience": [
                        {
                          "company": "公司名稱",
                          "position": "職位",
                          "startDate": "開始日期",
                          "endDate": "結束日期",
                          "description": "工作描述"
                        }
                      ],
                      "skills": ["技能1", "技能2"],
                      "achievements": ["成就1", "成就2"]
                    }
                    
                    履歷內容：
                    $resumeText
                """.trimIndent()

                val request = ChatCompletionRequest(
                    model = "deepseek-chat",
                    messages = listOf(
                        Message(role = "user", content = prompt)
                    ),
                    temperature = 0.7,
                    maxTokens = 2000
                )

                val authorization = "Bearer sk-ea13fc4a7efe4bb786a3fc0c28bae6ce" // 使用實際的 DeepSeek API Key

                val response = apiService.chatCompletion(authorization, request)

                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse != null && chatResponse.choices.isNotEmpty()) {
                        val content = chatResponse.choices[0].message.content

                        // 嘗試解析 JSON
                        try {
                            val analysisResult = gson.fromJson(content, AiAnalysisResult::class.java)
                            Result.success(analysisResult)
                        } catch (e: JsonSyntaxException) {
                            // 如果 JSON 解析失敗，嘗試提取 JSON 部分
                            val jsonStart = content.indexOf('{')
                            val jsonEnd = content.lastIndexOf('}') + 1
                            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                                val jsonContent = content.substring(jsonStart, jsonEnd)
                                try {
                                    val analysisResult = gson.fromJson(jsonContent, AiAnalysisResult::class.java)
                                    Result.success(analysisResult)
                                } catch (e2: JsonSyntaxException) {
                                    Result.failure(Exception("AI 返回內容無法解析為有效的 JSON: $content"))
                                }
                            } else {
                                Result.failure(Exception("AI 返回內容不是有效的 JSON 格式且無法提取 JSON 部分: $content"))
                            }
                        }
                    } else {
                        Result.failure(Exception("AI 分析結果為空或無效"))
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Result.failure(Exception("DeepSeek API 請求失敗: HTTP ${response.code()}, $errorBody"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    /**
     * 生成履歷優化建議
     */
    suspend fun generateResumeSuggestions(resumeContent: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    請根據以下履歷內容，提供具體的優化建議，使其更具吸引力，並針對潛在職位進行關鍵字優化。
                    履歷內容：
                    $resumeContent
                """.trimIndent()

                val request = ChatCompletionRequest(
                    model = "deepseek-chat",
                    messages = listOf(
                        Message(role = "user", content = prompt)
                    ),
                    temperature = 0.7,
                    maxTokens = 1000
                )

                val authorization = "Bearer sk-ea13fc4a7efe4bb786a3fc0c28bae6ce" // 使用實際的 DeepSeek API Key

                val response = apiService.chatCompletion(authorization, request)

                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse != null && chatResponse.choices.isNotEmpty()) {
                        Result.success(chatResponse.choices[0].message.content)
                    } else {
                        Result.failure(Exception("AI 優化建議結果為空或無效"))
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Result.failure(Exception("DeepSeek API 請求失敗: HTTP ${response.code()}, $errorBody"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 从文档中提取结构化信息
     */
    suspend fun extractDocumentInfo(ocrText: String, dataType: ResumeDataEntity.DataType): Result<DocumentExtractionResult> {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = when (dataType) {
                    ResumeDataEntity.DataType.CERTIFICATE -> """
                        从以下文本中提取证书信息，以JSON格式返回：
                        {
                          "title": "证书名称",
                          "organization": "发证单位",
                          "date": "取得时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "成绩/等级/相关细节"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.AWARD -> """
                        从以下文本中提取奖项信息，以JSON格式返回：
                        {
                          "title": "奖项名称",
                          "organization": "颁发单位",
                          "date": "获奖日期（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "奖项等级/排名/相关细节"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.VOLUNTEER -> """
                        从以下文本中提取义工信息，以JSON格式返回：
                        {
                          "title": "义工活动名称",
                          "organization": "组织单位",
                          "date": "活动日期（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "服务时数及描述"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.TRANSCRIPT -> """
                        从以下文本中提取成绩表信息，以JSON格式返回：
                        {
                          "title": "成绩表（高一/高二/高三）",
                          "organization": "学校名称",
                          "date": "学期/学年（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "成绩摘要或GPA"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.SKILL -> """
                        从以下文本中提取技能信息，以JSON格式返回：
                        {
                          "title": "技能名称",
                          "organization": "习得来源",
                          "date": "习得时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "熟练程度/应用经验"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.PROJECT -> """
                        从以下文本中提取项目经历信息，以JSON格式返回：
                        {
                          "title": "项目名称",
                          "organization": "项目组织/团队",
                          "date": "项目时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "角色/成果/技术栈"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.ACTIVITY -> """
                        从以下文本中提取课外活动信息，以JSON格式返回：
                        {
                          "title": "活动名称",
                          "organization": "活动组织",
                          "date": "活动时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "活动内容/收获"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.PUBLICATION -> """
                        从以下文本中提取发表作品信息，以JSON格式返回：
                        {
                          "title": "作品/论文标题",
                          "organization": "发表平台/期刊",
                          "date": "发表日期（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "作者角色/引用数/简介"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.COMPETITION -> """
                        从以下文本中提取竞赛信息，以JSON格式返回：
                        {
                          "title": "竞赛名称",
                          "organization": "主办单位",
                          "date": "比赛时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "获奖等级/排名"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.INTERNSHIP -> """
                        从以下文本中提取实习经历信息，以JSON格式返回：
                        {
                          "title": "实习职位",
                          "organization": "实习公司/单位",
                          "date": "实习时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "工作内容/成果"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.RESEARCH -> """
                        从以下文本中提取研究经历信息，以JSON格式返回：
                        {
                          "title": "研究项目名称",
                          "organization": "研究机构/导师",
                          "date": "研究时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "研究内容/成果"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                    
                    ResumeDataEntity.DataType.OTHER -> """
                        从以下文本中提取相关信息，以JSON格式返回：
                        {
                          "title": "项目/经历名称",
                          "organization": "相关组织",
                          "date": "时间（格式：YYYY-MM-DD或YYYY-MM）",
                          "details": "详细描述"
                        }
                        
                        文本内容：
                        $ocrText
                    """.trimIndent()
                }

                val request = ChatCompletionRequest(
                    model = "deepseek-chat",
                    messages = listOf(
                        Message(role = "user", content = prompt)
                    ),
                    temperature = 0.3,
                    maxTokens = 500
                )

                val authorization = "Bearer sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"

                val response = apiService.chatCompletion(authorization, request)

                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse != null && chatResponse.choices.isNotEmpty()) {
                        val content = chatResponse.choices[0].message.content

                        // 解析 JSON
                        try {
                            val result = gson.fromJson(content, DocumentExtractionResult::class.java)
                            Result.success(result)
                        } catch (e: JsonSyntaxException) {
                            // 尝试提取 JSON 部分
                            val jsonStart = content.indexOf('{')
                            val jsonEnd = content.lastIndexOf('}') + 1
                            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                                val jsonContent = content.substring(jsonStart, jsonEnd)
                                try {
                                    val result = gson.fromJson(jsonContent, DocumentExtractionResult::class.java)
                                    Result.success(result)
                                } catch (e2: JsonSyntaxException) {
                                    Result.failure(Exception("AI 返回内容无法解析: $content"))
                                }
                            } else {
                                Result.failure(Exception("AI 返回内容不是有效的 JSON: $content"))
                            }
                        }
                    } else {
                        Result.failure(Exception("AI 分析结果为空"))
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Result.failure(Exception("DeepSeek API 请求失败: HTTP ${response.code()}, $errorBody"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * 根据模板生成履历内容
     */
    suspend fun generateResumeWithTemplate(
        templateId: String,
        userData: Map<String, Any>,
        resumeData: List<ResumeDataEntity>
    ): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val userInfo = userData["userInfo"] as? Map<*, *>
                val resumeDataText = resumeData.joinToString("\n") { data ->
                    "${data.type}: ${data.title} - ${data.organization ?: ""} - ${data.date ?: ""} - ${data.details ?: ""}"
                }
                
                val prompt = """
                    请根据以下用户信息和履历资料，生成一份专业的履历内容。
                    
                    用户基本信息：
                    姓名：${userInfo?.get("userName")}
                    邮箱：${userInfo?.get("email")}
                    电话：${userInfo?.get("phone")}
                    城市：${userInfo?.get("city")}
                    邮编：${userInfo?.get("postalCode")}
                    
                    履历资料：
                    $resumeDataText
                    
                    请生成一份适合大学申请的履历，包含以下部分：
                    1. 个人基本资料
                    2. 教育背景
                    3. 学术表现（包括成绩表）
                    4. 获奖情况
                    5. 证书资格
                    6. 志愿服务（义工经历）
                    7. 活动经历
                    
                    请以清晰、专业的格式呈现，并确保内容完整、准确。
                """.trimIndent()

                val request = ChatCompletionRequest(
                    model = "deepseek-chat",
                    messages = listOf(
                        Message(role = "user", content = prompt)
                    ),
                    temperature = 0.7,
                    maxTokens = 2000
                )

                val authorization = "Bearer sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"

                val response = apiService.chatCompletion(authorization, request)

                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    if (chatResponse != null && chatResponse.choices.isNotEmpty()) {
                        Result.success(chatResponse.choices[0].message.content)
                    } else {
                        Result.failure(Exception("AI 生成履历失败"))
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Result.failure(Exception("DeepSeek API 请求失败: HTTP ${response.code()}, $errorBody"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
