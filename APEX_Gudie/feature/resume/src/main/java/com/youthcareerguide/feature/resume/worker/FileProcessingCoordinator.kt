package com.youthcareerguide.feature.resume.worker

import android.content.Context
import androidx.work.*
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * 文件处理协调器
 * 负责协调OCR和AI分析的工作流程
 */
class FileProcessingCoordinator(private val context: Context) {
    
    private val workManager = WorkManager.getInstance(context)
    
    /**
     * 处理单个文件
     * @return WorkRequest的UUID
     */
    fun processFile(
        fileId: String,
        userId: String,
        encryptedPath: String,
        fileExtension: String,
        contextMap: Map<String, String>? = null
    ): UUID {
        // 创建OCR处理请求
        val ocrWorkRequest = createOCRWorkRequest(
            fileId = fileId,
            userId = userId,
            encryptedPath = encryptedPath,
            fileExtension = fileExtension
        )
        
        // 创建AI分析请求（依赖于OCR完成）
        val aiWorkRequest = createAIAnalysisWorkRequest(
            fileId = fileId,
            userId = userId,
            contextMap = contextMap
        )
        
        // 链式执行：先OCR，后AI分析
        workManager
            .beginWith(ocrWorkRequest)
            .then(aiWorkRequest)
            .enqueue()
        
        return ocrWorkRequest.id
    }
    
    /**
     * 创建OCR处理工作请求
     */
    private fun createOCRWorkRequest(
        fileId: String,
        userId: String,
        encryptedPath: String,
        fileExtension: String
    ): OneTimeWorkRequest {
        val inputData = workDataOf(
            "FILE_ID" to fileId,
            "USER_ID" to userId,
            "ENCRYPTED_PATH" to encryptedPath,
            "FILE_EXTENSION" to fileExtension
        )
        
        return OneTimeWorkRequestBuilder<OCRProcessingWorker>()
            .setInputData(inputData)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .addTag("ocr_$fileId")
            .addTag("user_$userId")
            .build()
    }
    
    /**
     * 创建AI分析工作请求
     */
    private fun createAIAnalysisWorkRequest(
        fileId: String,
        userId: String,
        contextMap: Map<String, String>?
    ): OneTimeWorkRequest {
        val inputDataBuilder = Data.Builder()
            .putString("FILE_ID", fileId)
            .putString("USER_ID", userId)
        
        // 添加上下文信息
        contextMap?.forEach { (key, value) ->
            inputDataBuilder.putString("CONTEXT_$key", value)
        }
        
        return OneTimeWorkRequestBuilder<AIAnalysisWorker>()
            .setInputData(inputDataBuilder.build())
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .addTag("ai_analysis_$fileId")
            .addTag("user_$userId")
            .build()
    }
    
    /**
     * 取消文件处理
     */
    fun cancelFileProcessing(fileId: String) {
        workManager.cancelAllWorkByTag("ocr_$fileId")
        workManager.cancelAllWorkByTag("ai_analysis_$fileId")
    }
    
    /**
     * 获取文件处理状态  
     */
    suspend fun getFileProcessingStatus(fileId: String): WorkInfo.State? {
        return try {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val workInfos = workManager.getWorkInfosByTag("ocr_$fileId").get()
                workInfos.firstOrNull()?.state
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 批量处理文件
     */
    fun processBatch(
        files: List<FileProcessingRequest>
    ): List<UUID> {
        return files.map { request ->
            processFile(
                fileId = request.fileId,
                userId = request.userId,
                encryptedPath = request.encryptedPath,
                fileExtension = request.fileExtension,
                contextMap = request.contextMap
            )
        }
    }
    
    /**
     * 文件处理请求数据类
     */
    data class FileProcessingRequest(
        val fileId: String,
        val userId: String,
        val encryptedPath: String,
        val fileExtension: String,
        val contextMap: Map<String, String>? = null
    )
}







