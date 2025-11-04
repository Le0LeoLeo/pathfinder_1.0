package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * 文件導入管理器
 * 支援從相冊、文件管理器、相機導入文件
 * 支援批量處理
 */
class FileImportManager(private val context: Context) {
    
    companion object {
        private const val TAG = "FileImportManager"
        private const val FILE_PROVIDER_AUTHORITY = "com.youthcareerguide.app.fileprovider"
        
        // 支援的文件類型
        private val SUPPORTED_IMAGE_TYPES = setOf("jpg", "jpeg", "png", "bmp", "webp")
        private val SUPPORTED_DOCUMENT_TYPES = setOf("pdf")
        private val ALL_SUPPORTED_TYPES = SUPPORTED_IMAGE_TYPES + SUPPORTED_DOCUMENT_TYPES
        
        // 文件大小限制 (10MB)
        private const val MAX_FILE_SIZE = 10 * 1024 * 1024L
        
        // MIME 類型
        private const val MIME_TYPE_IMAGE = "image/*"
        private const val MIME_TYPE_PDF = "application/pdf"
        private val MIME_TYPE_ALL = arrayOf(MIME_TYPE_IMAGE, MIME_TYPE_PDF)
    }
    
    /**
     * 文件導入結果
     */
    data class ImportResult(
        val uri: Uri,
        val fileName: String,
        val fileSize: Long,
        val mimeType: String,
        val fileExtension: String
    )
    
    /**
     * 批量導入結果
     */
    data class BatchImportResult(
        val successCount: Int,
        val failedCount: Int,
        val results: List<Result<ImportResult>>,
        val totalSize: Long
    )
    
    /**
     * 創建文件選擇器 Intent
     * 支援選擇圖片和 PDF
     */
    fun createFilePickerIntent(allowMultiple: Boolean = false): Intent {
        return Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, MIME_TYPE_ALL)
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple)
            addCategory(Intent.CATEGORY_OPENABLE)
        }
    }
    
    /**
     * 創建相冊選擇器 Intent
     */
    fun createGalleryIntent(allowMultiple: Boolean = false): Intent {
        return Intent(Intent.ACTION_PICK).apply {
            type = MIME_TYPE_IMAGE
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple)
            data = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
    }
    
    /**
     * 創建相機拍照 Intent
     * @return Pair<Intent, Uri> Intent 和臨時文件 Uri
     */
    fun createCameraIntent(): Pair<Intent, Uri> {
        val photoFile = createTempImageFile()
        val photoUri = FileProvider.getUriForFile(
            context,
            FILE_PROVIDER_AUTHORITY,
            photoFile
        )
        
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        
        return Pair(intent, photoUri)
    }
    
    /**
     * 創建臨時圖片文件
     */
    private fun createTempImageFile(): File {
        val fileName = "PHOTO_${System.currentTimeMillis()}.jpg"
        val storageDir = File(context.cacheDir, "camera_photos")
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
        return File(storageDir, fileName)
    }
    
    /**
     * 處理文件導入
     * @param uri 文件 Uri
     * @return ImportResult
     */
    suspend fun processFileImport(uri: Uri): Result<ImportResult> = withContext(Dispatchers.IO) {
        try {
            // 獲取文件信息
            val fileName = getFileName(uri) ?: "unknown_file"
            val fileSize = getFileSize(uri)
            val mimeType = getMimeType(uri)
            val fileExtension = getFileExtension(fileName)
            
            // 驗證文件類型
            if (!isSupportedFileType(fileExtension)) {
                return@withContext Result.failure(
                    FileImportException("不支援的文件類型：.$fileExtension")
                )
            }
            
            // 驗證文件大小
            if (!isFileSizeValid(fileSize)) {
                return@withContext Result.failure(
                    FileImportException("文件大小超過限制 (10MB)")
                )
            }
            
            val result = ImportResult(
                uri = uri,
                fileName = fileName,
                fileSize = fileSize,
                mimeType = mimeType,
                fileExtension = fileExtension
            )
            
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(FileImportException("文件處理失敗: ${e.message}", e))
        }
    }
    
    /**
     * 批量處理文件導入
     * @param uris 文件 Uri 列表
     * @param onProgress 進度回調 (current, total)
     * @return BatchImportResult
     */
    suspend fun processBatchImport(
        uris: List<Uri>,
        onProgress: ((Int, Int) -> Unit)? = null
    ): BatchImportResult = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result<ImportResult>>()
        var successCount = 0
        var failedCount = 0
        var totalSize = 0L
        
        uris.forEachIndexed { index, uri ->
            val result = processFileImport(uri)
            results.add(result)
            
            result.fold(
                onSuccess = { importResult ->
                    successCount++
                    totalSize += importResult.fileSize
                },
                onFailure = {
                    failedCount++
                }
            )
            
            onProgress?.invoke(index + 1, uris.size)
        }
        
        BatchImportResult(
            successCount = successCount,
            failedCount = failedCount,
            results = results,
            totalSize = totalSize
        )
    }
    
    /**
     * 複製文件到私有目錄並加密
     * @param uri 源文件 Uri
     * @param fileName 文件名
     * @param encryptionManager 加密管理器
     * @return 加密後的文件路徑
     */
    suspend fun copyAndEncryptFile(
        uri: Uri,
        fileName: String,
        encryptionManager: EncryptionManager
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 1. 創建臨時文件
            val tempFile = createTempFile(fileName)
            
            // 2. 複製內容到臨時文件
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return@withContext Result.failure(
                FileImportException("無法讀取文件")
            )
            
            // 3. 加密文件
            val encryptedPath = encryptionManager.getEncryptedFilePath(fileName)
            val encryptedFile = File(encryptedPath)
            
            encryptionManager.encryptFile(tempFile, encryptedFile).fold(
                onSuccess = {
                    // 刪除臨時文件
                    tempFile.delete()
                    Result.success(encryptedPath)
                },
                onFailure = { error ->
                    // 清理臨時文件
                    tempFile.delete()
                    Result.failure(FileImportException("文件加密失敗", error))
                }
            )
        } catch (e: Exception) {
            Result.failure(FileImportException("文件複製失敗: ${e.message}", e))
        }
    }
    
    /**
     * 批量複製並加密文件
     */
    suspend fun copyAndEncryptFiles(
        importResults: List<ImportResult>,
        encryptionManager: EncryptionManager,
        onProgress: ((Int, Int) -> Unit)? = null
    ): List<Result<String>> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Result<String>>()
        
        importResults.forEachIndexed { index, importResult ->
            val result = copyAndEncryptFile(
                importResult.uri,
                importResult.fileName,
                encryptionManager
            )
            results.add(result)
            onProgress?.invoke(index + 1, importResults.size)
        }
        
        results
    }
    
    /**
     * 創建臨時文件
     */
    private fun createTempFile(fileName: String): File {
        val tempDir = File(context.cacheDir, "temp_imports")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }
        val tempFileName = "${UUID.randomUUID()}_$fileName"
        return File(tempDir, tempFileName)
    }
    
    /**
     * 獲取文件名
     */
    fun getFileName(uri: Uri): String? {
        var fileName: String? = null
        
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
            }
        }
        
        if (fileName == null) {
            fileName = uri.path?.let { path ->
                val lastSlash = path.lastIndexOf('/')
                if (lastSlash >= 0) {
                    path.substring(lastSlash + 1)
                } else {
                    path
                }
            }
        }
        
        return fileName ?: "unknown_${System.currentTimeMillis()}"
    }
    
    /**
     * 獲取文件大小
     */
    private fun getFileSize(uri: Uri): Long {
        var size = 0L
        
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex >= 0) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }
        } else if (uri.scheme == "file") {
            val file = File(uri.path ?: "")
            size = file.length()
        }
        
        return size
    }
    
    /**
     * 獲取 MIME 類型
     */
    private fun getMimeType(uri: Uri): String {
        return context.contentResolver.getType(uri) ?: "application/octet-stream"
    }
    
    /**
     * 獲取文件擴展名
     */
    private fun getFileExtension(fileName: String): String {
        val lastDot = fileName.lastIndexOf('.')
        return if (lastDot >= 0) {
            fileName.substring(lastDot + 1).lowercase()
        } else {
            ""
        }
    }
    
    /**
     * 檢查是否支援的文件類型
     */
    fun isSupportedFileType(extension: String): Boolean {
        return extension.lowercase() in ALL_SUPPORTED_TYPES
    }
    
    /**
     * 檢查文件大小是否有效
     */
    fun isFileSizeValid(size: Long): Boolean {
        return size > 0 && size <= MAX_FILE_SIZE
    }
    
    /**
     * 生成縮圖
     * @param uri 圖片 Uri
     * @param maxWidth 最大寬度
     * @param maxHeight 最大高度
     * @return 縮圖文件路徑
     */
    suspend fun generateThumbnail(
        uri: Uri,
        maxWidth: Int = 200,
        maxHeight: Int = 200
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 僅支援圖片
            val mimeType = getMimeType(uri)
            if (!mimeType.startsWith("image/")) {
                return@withContext Result.failure(
                    FileImportException("只能為圖片生成縮圖")
                )
            }
            
            // TODO: 實現縮圖生成邏輯
            // 這裡需要使用 Glide 或其他圖片處理庫
            
            Result.failure(FileImportException("縮圖生成功能待實現"))
        } catch (e: Exception) {
            Result.failure(FileImportException("縮圖生成失敗: ${e.message}", e))
        }
    }
    
    /**
     * 清理臨時文件
     */
    fun cleanupTempFiles() {
        try {
            val tempDir = File(context.cacheDir, "temp_imports")
            if (tempDir.exists()) {
                tempDir.listFiles()?.forEach { it.delete() }
            }
            
            val cameraDir = File(context.cacheDir, "camera_photos")
            if (cameraDir.exists()) {
                cameraDir.listFiles()?.forEach { it.delete() }
            }
        } catch (e: Exception) {
            // 忽略清理錯誤
        }
    }
    
    /**
     * 獲取文件類別
     */
    fun getFileCategory(extension: String): String {
        return when (extension.lowercase()) {
            in SUPPORTED_IMAGE_TYPES -> "image"
            in SUPPORTED_DOCUMENT_TYPES -> "document"
            else -> "unknown"
        }
    }
    
    /**
     * 格式化文件大小
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> "${bytes / (1024 * 1024)} MB"
        }
    }
}

/**
 * 文件導入異常類
 */
class FileImportException(message: String, cause: Throwable? = null) : Exception(message, cause)

