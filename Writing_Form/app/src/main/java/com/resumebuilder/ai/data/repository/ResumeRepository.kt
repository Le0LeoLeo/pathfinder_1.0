package com.resumebuilder.ai.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Base64
import com.google.gson.Gson
import com.resumebuilder.ai.data.local.dao.ChatMessageDao
import com.resumebuilder.ai.data.local.dao.ResumeDao
import com.resumebuilder.ai.data.local.entity.ChatMessageEntity
import com.resumebuilder.ai.data.local.entity.ResumeEntity
import com.resumebuilder.ai.data.local.entity.ResumeStatus
import com.resumebuilder.ai.data.model.ResumeData
import com.resumebuilder.ai.data.remote.ApiConstants
import com.resumebuilder.ai.data.remote.RetrofitClient
import com.resumebuilder.ai.data.remote.model.DeepSeekRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.URLEncoder

/**
 * 履历数据仓库
 */
class ResumeRepository(
    private val context: Context,
    private val resumeDao: ResumeDao,
    private val chatMessageDao: ChatMessageDao
) {
    private val gson = Gson()
    private var baiduAccessToken: String? = null
    private var tokenExpiryTime: Long = 0
    
    /**
     * 获取所有履历
     */
    fun getAllResumes(): Flow<List<ResumeEntity>> {
        return resumeDao.getAllResumes()
    }
    
    /**
     * 根据ID获取履历
     */
    suspend fun getResumeById(id: Long): ResumeEntity? {
        return resumeDao.getResumeById(id)
    }
    
    /**
     * 创建新履历
     */
    suspend fun createResume(name: String): Long {
        val resume = ResumeEntity(name = name)
        return resumeDao.insertResume(resume)
    }
    
    /**
     * 更新履历
     */
    suspend fun updateResume(resume: ResumeEntity) {
        resumeDao.updateResume(resume.copy(updatedAt = System.currentTimeMillis()))
    }
    
    /**
     * 删除履历
     */
    suspend fun deleteResume(resume: ResumeEntity) {
        // 删除关联的文件
        resume.copiedFilePath?.let { path ->
            File(path).delete()
        }
        resume.generatedPdfPath?.let { path ->
            File(path).delete()
        }
        resumeDao.deleteResume(resume)
    }
    
    /**
     * 处理文件上传
     */
    suspend fun processFileUpload(uri: Uri, resumeId: Long): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resume = resumeDao.getResumeById(resumeId)
                ?: return@withContext Result.failure(Exception("履历不存在"))
            
            // 复制文件到app私有目录
            val uploadDir = File(context.filesDir, "uploads")
            if (!uploadDir.exists()) uploadDir.mkdirs()
            
            val fileName = "resume_${resumeId}_${System.currentTimeMillis()}"
            val copiedFile = File(uploadDir, fileName)
            
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(copiedFile).use { output ->
                    input.copyTo(output)
                }
            }
            
            // 更新数据库
            val updatedResume = resume.copy(
                copiedFilePath = copiedFile.absolutePath,
                originalFileName = getFileName(uri),
                updatedAt = System.currentTimeMillis()
            )
            resumeDao.updateResume(updatedResume)
            
            Result.success(copiedFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * OCR识别文件
     */
    suspend fun performOcr(filePath: String, resumeId: Long): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resume = resumeDao.getResumeById(resumeId)
                ?: return@withContext Result.failure(Exception("履历不存在"))
            
            // 更新状态为处理中
            resumeDao.updateResume(resume.copy(status = ResumeStatus.OCR_PROCESSING))
            
            // 获取百度Access Token
            val token = getBaiduAccessToken()
            
            // 转换文件为Base64
            val file = File(filePath)
            val base64Image = when (file.extension.lowercase()) {
                "pdf" -> convertPdfToBase64(file)
                else -> convertImageToBase64(file)
            }
            
            // 调用OCR API
            val ocrApi = RetrofitClient.baiduOcrApi
            val response = ocrApi.recognizeText(
                accessToken = token,
                image = base64Image,
                languageType = "auto_detect",
                detectDirection = "true"
            )
            
            if (response.errorCode != null) {
                return@withContext Result.failure(Exception(response.errorMsg ?: "OCR识别失败"))
            }
            
            val extractedText = response.getFullText()
            
            // 更新数据库
            resumeDao.updateResume(
                resume.copy(
                    ocrRawText = extractedText,
                    ocrProcessedAt = System.currentTimeMillis(),
                    status = ResumeStatus.DRAFT,
                    updatedAt = System.currentTimeMillis()
                )
            )
            
            Result.success(extractedText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * AI分析履历内容
     */
    suspend fun analyzeWithAI(text: String, resumeId: Long): Result<ResumeData> = withContext(Dispatchers.IO) {
        try {
            val resume = resumeDao.getResumeById(resumeId)
                ?: return@withContext Result.failure(Exception("履历不存在"))
            
            // 更新状态
            resumeDao.updateResume(resume.copy(status = ResumeStatus.AI_ANALYZING))
            
            // 构建请求
            val request = DeepSeekRequest(
                model = "deepseek-chat",
                messages = listOf(
                    DeepSeekRequest.Message(
                        role = "system",
                        content = "你是一位专业的履历分析专家，擅长提取和优化履历信息。"
                    ),
                    DeepSeekRequest.Message(
                        role = "user",
                        content = ApiConstants.AI_ANALYSIS_PROMPT + "\n\n" + text
                    )
                ),
                temperature = 0.7f,
                maxTokens = 4000
            )
            
            // 调用DeepSeek API
            val deepSeekApi = RetrofitClient.deepSeekApi
            val response = deepSeekApi.chatCompletion(
                authorization = "Bearer ${ApiConstants.DEEPSEEK_API_KEY}",
                request = request
            )
            
            if (response.error != null) {
                return@withContext Result.failure(Exception(response.error.message))
            }
            
            val aiResponse = response.getContent()
                ?: return@withContext Result.failure(Exception("AI未返回内容"))
            
            // 解析JSON（尝试提取JSON部分）
            val jsonContent = extractJson(aiResponse)
            val resumeData = try {
                gson.fromJson(jsonContent, ResumeData::class.java)
            } catch (e: Exception) {
                // 如果解析失败，返回基本结构
                ResumeData(summary = aiResponse)
            }
            
            // 保存到数据库
            resumeDao.updateResume(
                resume.copy(
                    aiAnalysisResult = gson.toJson(resumeData),
                    aiProcessedAt = System.currentTimeMillis(),
                    status = ResumeStatus.READY,
                    updatedAt = System.currentTimeMillis()
                )
            )
            
            Result.success(resumeData)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * AI聊天
     */
    suspend fun chatWithAI(message: String, resumeId: Long? = null, conversationHistory: List<ChatMessageEntity> = emptyList()): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 保存用户消息
            val userMessage = ChatMessageEntity(
                resumeId = resumeId,
                message = message,
                isUser = true
            )
            chatMessageDao.insertMessage(userMessage)
            
            // 构建对话历史
            val messages = mutableListOf(
                DeepSeekRequest.Message(
                    role = "system",
                    content = "你是一位专业的职业顾问和履历优化专家，帮助用户改善他们的履历内容。"
                )
            )
            
            // 添加历史对话
            conversationHistory.takeLast(10).forEach { msg ->
                messages.add(
                    DeepSeekRequest.Message(
                        role = if (msg.isUser) "user" else "assistant",
                        content = msg.message
                    )
                )
            }
            
            // 添加当前消息
            messages.add(DeepSeekRequest.Message(role = "user", content = message))
            
            // 调用API
            val request = DeepSeekRequest(messages = messages)
            val response = RetrofitClient.deepSeekApi.chatCompletion(
                authorization = "Bearer ${ApiConstants.DEEPSEEK_API_KEY}",
                request = request
            )
            
            val aiReply = response.getContent()
                ?: return@withContext Result.failure(Exception("AI未返回内容"))
            
            // 保存AI回复
            val aiMessage = ChatMessageEntity(
                resumeId = resumeId,
                message = aiReply,
                isUser = false
            )
            chatMessageDao.insertMessage(aiMessage)
            
            Result.success(aiReply)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 获取聊天历史
     */
    fun getChatMessages(resumeId: Long): Flow<List<ChatMessageEntity>> {
        return chatMessageDao.getMessagesByResumeId(resumeId)
    }
    
    // ========== 私有辅助方法 ==========
    
    private suspend fun getBaiduAccessToken(): String {
        // 检查token是否过期
        if (baiduAccessToken != null && System.currentTimeMillis() < tokenExpiryTime) {
            return baiduAccessToken!!
        }
        
        // 获取新token
        val response = RetrofitClient.baiduOcrApi.getAccessToken(
            clientId = ApiConstants.BAIDU_API_KEY,
            clientSecret = ApiConstants.BAIDU_SECRET_KEY
        )
        
        if (response.error != null) {
            throw Exception("获取百度Token失败: ${response.errorDescription}")
        }
        
        baiduAccessToken = response.accessToken
        tokenExpiryTime = System.currentTimeMillis() + (response.expiresIn - 300) * 1000L // 提前5分钟刷新
        
        return response.accessToken
    }
    
    private fun convertImageToBase64(file: File): String {
        val bytes = file.readBytes()
        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return URLEncoder.encode(base64, "UTF-8")
    }
    
    private fun convertPdfToBase64(file: File): String {
        // 读取PDF第一页并转为图片
        val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)
        val page = pdfRenderer.openPage(0)
        
        val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        pdfRenderer.close()
        fileDescriptor.close()
        
        // 转为Base64
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        val bytes = stream.toByteArray()
        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return URLEncoder.encode(base64, "UTF-8")
    }
    
    private fun getFileName(uri: Uri): String {
        var fileName = "unknown"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex)
            }
        }
        return fileName
    }
    
    private fun extractJson(text: String): String {
        // 尝试提取JSON部分（在```json标记之间或花括号之间）
        val jsonPattern = Regex("```json\\s*([\\s\\S]*?)```")
        val match = jsonPattern.find(text)
        if (match != null) {
            return match.groupValues[1].trim()
        }
        
        // 尝试找到第一个 { 到最后一个 }
        val startIndex = text.indexOf('{')
        val endIndex = text.lastIndexOf('}')
        if (startIndex >= 0 && endIndex > startIndex) {
            return text.substring(startIndex, endIndex + 1)
        }
        
        return text
    }
}

