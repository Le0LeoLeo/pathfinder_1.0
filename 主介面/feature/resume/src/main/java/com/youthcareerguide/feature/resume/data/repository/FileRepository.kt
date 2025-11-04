package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import android.net.Uri
import com.youthcareerguide.feature.resume.data.dao.FileDao
import com.youthcareerguide.feature.resume.data.entity.FileEntity
import com.youthcareerguide.feature.resume.utils.EncryptionManager
import com.youthcareerguide.feature.resume.utils.FileImportManager
import com.youthcareerguide.feature.resume.worker.FileProcessingCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * 文件 Repository
 * 管理文件導入、加密存儲、OCR 和 AI 分析
 */
class FileRepository(
    private val context: Context,
    private val fileDao: FileDao
) {
    
    private val fileImportManager = FileImportManager(context)
    private val encryptionManager = EncryptionManager(context)
    private val processingCoordinator = FileProcessingCoordinator(context)
    
    /**
     * 導入單個文件並啟動處理
     */
    suspend fun importAndProcessFile(
        uri: Uri,
        userId: String,
        schoolYear: String,
        category: String,
        tags: List<String> = emptyList(),
        description: String? = null,
        isImportant: Boolean = false,
        contextMap: Map<String, String>? = null
    ): Result<FileEntity> = withContext(Dispatchers.IO) {
        try {
            // 1. 驗證文件
            val importResult = fileImportManager.processFileImport(uri).getOrElse {
                return@withContext Result.failure(it)
            }
            
            // 2. 生成文件 ID
            val fileId = generateFileId()
            
            // 3. 複製並加密文件
            val encryptedPath = fileImportManager.copyAndEncryptFile(
                uri = uri,
                fileName = importResult.fileName,
                encryptionManager = encryptionManager
            ).getOrElse {
                return@withContext Result.failure(it)
            }
            
            // 4. 創建文件實體
            val fileEntity = FileEntity(
                fileId = fileId,
                userId = userId,
                originalFileName = importResult.fileName,
                fileType = importResult.fileExtension.uppercase(),
                fileSize = importResult.fileSize,
                fileMimeType = importResult.mimeType,
                encryptedFilePath = encryptedPath,
                academicYear = schoolYear,
                category = category,
                tags = tags.joinToString(","),
                description = description,
                importance = if (isImportant) "high" else "medium",
                ocrStatus = "pending",
                aiAnalysisStatus = "pending",
                thumbnailPath = null // TODO: 生成縮圖
            )
            
            // 5. 保存到資料庫
            fileDao.insertFile(fileEntity)
            
            // 6. 啟動 OCR 和 AI 分析
            processingCoordinator.processFile(
                fileId = fileId,
                userId = userId,
                encryptedPath = encryptedPath,
                fileExtension = importResult.fileExtension,
                contextMap = contextMap
            )
            
            Result.success(fileEntity)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 批量導入文件
     */
    suspend fun importBatchFiles(
        uris: List<Uri>,
        userId: String,
        schoolYear: String,
        category: String,
        tags: List<String> = emptyList(),
        contextMap: Map<String, String>? = null,
        onProgress: ((Int, Int) -> Unit)? = null
    ): Result<List<FileEntity>> = withContext(Dispatchers.IO) {
        try {
            val fileEntities = mutableListOf<FileEntity>()
            
            uris.forEachIndexed { index, uri ->
                val result = importAndProcessFile(
                    uri = uri,
                    userId = userId,
                    schoolYear = schoolYear,
                    category = category,
                    tags = tags,
                    contextMap = contextMap
                )
                
                result.onSuccess { fileEntities.add(it) }
                onProgress?.invoke(index + 1, uris.size)
            }
            
            Result.success(fileEntities)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 獲取用戶的所有文件
     */
    fun getUserFiles(userId: String): Flow<List<FileEntity>> {
        return fileDao.getAllFiles(userId)
    }
    
    /**
     * 按學年獲取文件
     */
    fun getFilesBySchoolYear(userId: String, schoolYear: String): Flow<List<FileEntity>> {
        return fileDao.getFilesByYear(userId, schoolYear)
    }
    
    /**
     * 按分類獲取文件
     */
    fun getFilesByCategory(userId: String, category: String): Flow<List<FileEntity>> {
        return fileDao.getFilesByCategory(userId, category)
    }
    
    /**
     * 獲取重要文件
     */
    fun getImportantFiles(userId: String): Flow<List<FileEntity>> {
        return fileDao.getFilesByImportance(userId, "high")
    }
    
    /**
     * 按標籤搜尋文件  
     */
    suspend fun searchFilesByTags(userId: String, tags: List<String>): List<FileEntity> {
        return withContext(Dispatchers.IO) {
            // 获取所有文件并在内存中过滤（简化实现）
            val allFiles = fileDao.getAllFilesOnce(userId)
            allFiles.filter { file ->
                tags.any { tag -> file.tags.contains(tag) }
            }
        }
    }
    
    /**
     * 更新文件
     */
    suspend fun updateFile(file: FileEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            fileDao.updateFile(file)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 刪除文件（包括加密文件）
     */
    suspend fun deleteFile(fileId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = fileDao.getFileById(fileId)
            if (file != null) {
                // 刪除加密文件
                val encryptedFile = java.io.File(file.encryptedFilePath)
                if (encryptedFile.exists()) {
                    encryptedFile.delete()
                }
                
                // 刪除縮圖
                file.thumbnailPath?.let { thumbnailPath ->
                    val thumbnailFile = java.io.File(thumbnailPath)
                    if (thumbnailFile.exists()) {
                        thumbnailFile.delete()
                    }
                }
                
                // 刪除資料庫記錄
                fileDao.deleteFile(file)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 批量刪除文件
     */
    suspend fun deleteFiles(fileIds: List<String>): Result<Int> = withContext(Dispatchers.IO) {
        try {
            var deletedCount = 0
            fileIds.forEach { fileId ->
                deleteFile(fileId).onSuccess { deletedCount++ }
            }
            Result.success(deletedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 解密文件到臨時目錄
     */
    suspend fun decryptFileToTemp(fileId: String): Result<java.io.File> = withContext(Dispatchers.IO) {
        try {
            val file = fileDao.getFileById(fileId)
                ?: return@withContext Result.failure(Exception("File not found"))
            
            val encryptedFile = java.io.File(file.encryptedFilePath)
            val tempFile = java.io.File(context.cacheDir, "temp_${file.originalFileName}")
            
            encryptionManager.decryptFile(encryptedFile, tempFile).fold(
                onSuccess = { Result.success(it) },
                onFailure = { Result.failure(it) }
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 重新處理文件（重新執行 OCR 和 AI 分析）
     */
    suspend fun reprocessFile(
        fileId: String,
        contextMap: Map<String, String>? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val file = fileDao.getFileById(fileId)
                ?: return@withContext Result.failure(Exception("File not found"))
            
            // 重置狀態
            val updatedFile = file.copy(
                ocrStatus = "pending",
                aiAnalysisStatus = "pending"
            )
            fileDao.updateFile(updatedFile)
            
            // 啟動處理
            val workId = processingCoordinator.processFile(
                fileId = fileId,
                userId = file.userId,
                encryptedPath = file.encryptedFilePath,
                fileExtension = file.fileType.lowercase(),
                contextMap = contextMap
            )
            
            Result.success(workId.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 取消文件處理
     */
    fun cancelFileProcessing(fileId: String) {
        processingCoordinator.cancelFileProcessing(fileId)
    }
    
    /**
     * 獲取統計信息
     */
    suspend fun getFileStatistics(userId: String): FileStatistics = withContext(Dispatchers.IO) {
        val allFiles = fileDao.getAllFilesOnce(userId)
        FileStatistics(
            totalFiles = fileDao.getFileCount(userId),
            totalSize = fileDao.getTotalStorageUsed(userId) ?: 0L,
            byCategory = mapOf(
                "學業成就" to fileDao.getFileCountByCategory(userId, "學業成就"),
                "競賽獲獎" to fileDao.getFileCountByCategory(userId, "競賽獲獎"),
                "志工服務" to fileDao.getFileCountByCategory(userId, "志工服務"),
                "社團活動" to fileDao.getFileCountByCategory(userId, "社團活動"),
                "特殊經歷" to fileDao.getFileCountByCategory(userId, "特殊經歷"),
                "其他" to fileDao.getFileCountByCategory(userId, "其他")
            ),
            bySchoolYear = mapOf(
                "高一" to fileDao.getFileCountByYear(userId, "高一"),
                "高二" to fileDao.getFileCountByYear(userId, "高二"),
                "高三" to fileDao.getFileCountByYear(userId, "高三")
            ),
            ocrCompleted = allFiles.count { it.ocrStatus == "completed" },
            aiAnalysisCompleted = allFiles.count { it.aiAnalysisStatus == "completed" }
        )
    }
    
    /**
     * 生成文件 ID
     */
    private fun generateFileId(): String {
        return "file_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }
    
    /**
     * 文件統計數據
     */
    data class FileStatistics(
        val totalFiles: Int,
        val totalSize: Long,
        val byCategory: Map<String, Int>,
        val bySchoolYear: Map<String, Int>,
        val ocrCompleted: Int,
        val aiAnalysisCompleted: Int
    )
}

