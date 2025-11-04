# 📋 Part 4 - 性能與錯誤優化

> 提升應用性能和錯誤處理質量

---

## 4. 性能與錯誤優化

### 4.1 錯誤分類系統

#### Step 1: 創建統一的錯誤類型

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/data/model/AppError.kt
package com.youthcareerguide.feature.resume.data.model

/**
 * Unified error types for the application
 * Enables proper error handling and user feedback
 */
sealed interface AppError {
    val message: String
    val cause: Throwable?
    val isRetryable: Boolean
    
    /**
     * Network errors (retryable)
     */
    sealed class Network(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError {
        override val isRetryable: Boolean = true
        
        data class Timeout(
            override val cause: Throwable? = null
        ) : Network("網路連接超時", cause)
        
        data class NoConnection(
            override val cause: Throwable? = null
        ) : Network("無網路連接", cause)
        
        data class ServerError(
            val code: Int,
            override val cause: Throwable? = null
        ) : Network("伺服器錯誤 ($code)", cause)
        
        data class Unknown(
            override val message: String = "未知網路錯誤",
            override val cause: Throwable? = null
        ) : Network(message, cause)
    }
    
    /**
     * API errors (may or may not be retryable)
     */
    sealed class Api(
        override val message: String,
        override val cause: Throwable? = null,
        override val isRetryable: Boolean = false
    ) : AppError {
        data class RateLimit(
            val retryAfterSeconds: Int = 60,
            override val cause: Throwable? = null
        ) : Api("API 請求頻率限制，請 $retryAfterSeconds 秒後重試", cause, isRetryable = true)
        
        data class InvalidKey(
            override val cause: Throwable? = null
        ) : Api("API 金鑰無效", cause)
        
        data class QuotaExceeded(
            override val cause: Throwable? = null
        ) : Api("API 配額已用完", cause)
        
        data class InvalidRequest(
            override val message: String,
            override val cause: Throwable? = null
        ) : Api(message, cause)
    }
    
    /**
     * File errors (not retryable)
     */
    sealed class File(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError {
        override val isRetryable: Boolean = false
        
        data class NotFound(
            val fileName: String,
            override val cause: Throwable? = null
        ) : File("找不到文件：$fileName", cause)
        
        data class Corrupted(
            val fileName: String,
            override val cause: Throwable? = null
        ) : File("文件損壞：$fileName", cause)
        
        data class TooLarge(
            val fileName: String,
            val maxSizeMb: Int,
            override val cause: Throwable? = null
        ) : File("文件過大：$fileName（最大 $maxSizeMb MB）", cause)
        
        data class UnsupportedFormat(
            val format: String,
            override val cause: Throwable? = null
        ) : File("不支持的文件格式：$format", cause)
    }
    
    /**
     * Database errors (may be retryable)
     */
    sealed class Database(
        override val message: String,
        override val cause: Throwable? = null,
        override val isRetryable: Boolean = true
    ) : AppError {
        data class WriteFailed(
            override val cause: Throwable? = null
        ) : Database("數據庫寫入失敗", cause)
        
        data class ReadFailed(
            override val cause: Throwable? = null
        ) : Database("數據庫讀取失敗", cause)
        
        data class NotFound(
            val entityType: String,
            val id: String,
            override val cause: Throwable? = null
        ) : Database("找不到 $entityType：$id", cause, isRetryable = false)
        
        data class ConstraintViolation(
            override val message: String,
            override val cause: Throwable? = null
        ) : Database(message, cause, isRetryable = false)
    }
    
    /**
     * Permission errors (not retryable by system)
     */
    sealed class Permission(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError {
        override val isRetryable: Boolean = false
        
        data class StorageDenied(
            override val cause: Throwable? = null
        ) : Permission("需要儲存權限", cause)
        
        data class CameraDenied(
            override val cause: Throwable? = null
        ) : Permission("需要相機權限", cause)
    }
    
    /**
     * Validation errors (not retryable)
     */
    sealed class Validation(
        override val message: String,
        override val cause: Throwable? = null
    ) : AppError {
        override val isRetryable: Boolean = false
        
        data class EmptyField(
            val fieldName: String,
            override val cause: Throwable? = null
        ) : Validation("$fieldName 不能為空", cause)
        
        data class InvalidFormat(
            val fieldName: String,
            val expectedFormat: String,
            override val cause: Throwable? = null
        ) : Validation("$fieldName 格式不正確（需要：$expectedFormat）", cause)
        
        data class OutOfRange(
            val fieldName: String,
            val min: String,
            val max: String,
            override val cause: Throwable? = null
        ) : Validation("$fieldName 必須在 $min 到 $max 之間", cause)
    }
    
    /**
     * Unknown errors (may be retryable)
     */
    data class Unknown(
        override val message: String = "未知錯誤",
        override val cause: Throwable? = null,
        override val isRetryable: Boolean = true
    ) : AppError
}

/**
 * Result wrapper with error information
 */
sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val error: AppError) : AppResult<Nothing>()
    data class Loading(val progress: Float? = null) : AppResult<Nothing>()
    
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isLoading: Boolean get() = this is Loading
    
    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }
    
    fun errorOrNull(): AppError? = when (this) {
        is Error -> error
        else -> null
    }
}

/**
 * Extension: Convert Throwable to AppError
 */
fun Throwable.toAppError(): AppError {
    return when (this) {
        is java.net.SocketTimeoutException -> AppError.Network.Timeout(this)
        is java.net.UnknownHostException -> AppError.Network.NoConnection(this)
        is java.io.FileNotFoundException -> AppError.File.NotFound(message ?: "unknown", this)
        is IllegalArgumentException -> AppError.Validation.InvalidFormat(
            "參數",
            message ?: "未知格式",
            this
        )
        else -> AppError.Unknown(message ?: "未知錯誤", this)
    }
}

/**
 * Extension: Convert Result to AppResult
 */
fun <T> Result<T>.toAppResult(): AppResult<T> {
    return when {
        isSuccess -> AppResult.Success(getOrThrow())
        isFailure -> AppResult.Error(exceptionOrNull()!!.toAppError())
        else -> AppResult.Error(AppError.Unknown())
    }
}
```

---

### 4.2 數據庫性能優化

#### Step 1: 添加索引到 Entity

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/data/entity/FileEntity.kt (優化)
package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * File Entity with optimized indexes
 */
@Entity(
    tableName = "files",
    indices = [
        Index(value = ["userId"], name = "idx_file_userId"),
        Index(value = ["status"], name = "idx_file_status"),
        Index(value = ["createdAt"], name = "idx_file_createdAt"),
        Index(value = ["userId", "status"], name = "idx_file_userId_status"),
        Index(value = ["dataType"], name = "idx_file_dataType")
    ]
)
data class FileEntity(
    @PrimaryKey
    val fileId: String,
    val userId: String,
    val fileName: String,
    val filePath: String,
    val encryptedPath: String? = null,
    val fileSize: Long,
    val mimeType: String,
    val status: String, // "UPLOADING", "PROCESSING", "COMPLETED", "ERROR"
    val dataType: String, // "CERTIFICATE", "AWARD", "TRANSCRIPT", etc.
    val uploadedAt: Long,
    val processedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
```

#### Step 2: 添加 Paging 支持到 DAO

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/data/dao/FileDao.kt (優化)
package com.youthcareerguide.feature.resume.data.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.FileEntity
import kotlinx.coroutines.flow.Flow

/**
 * File DAO with Paging support
 */
@Dao
interface FileDao {
    
    /**
     * Get files with Paging (recommended for large datasets)
     */
    @Query("SELECT * FROM files WHERE userId = :userId ORDER BY createdAt DESC")
    fun getFilesPaging(userId: String): PagingSource<Int, FileEntity>
    
    /**
     * Get files by status with Paging
     */
    @Query("SELECT * FROM files WHERE userId = :userId AND status = :status ORDER BY createdAt DESC")
    fun getFilesByStatusPaging(userId: String, status: String): PagingSource<Int, FileEntity>
    
    /**
     * Get files as Flow (reactive)
     */
    @Query("SELECT * FROM files WHERE userId = :userId ORDER BY createdAt DESC LIMIT :limit")
    fun getFilesFlow(userId: String, limit: Int = 50): Flow<List<FileEntity>>
    
    /**
     * Get single file
     */
    @Query("SELECT * FROM files WHERE fileId = :fileId")
    suspend fun getFileById(fileId: String): FileEntity?
    
    /**
     * Insert file
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileEntity)
    
    /**
     * Update file
     */
    @Update
    suspend fun updateFile(file: FileEntity)
    
    /**
     * Delete file
     */
    @Delete
    suspend fun deleteFile(file: FileEntity)
    
    /**
     * Delete files older than timestamp
     */
    @Query("DELETE FROM files WHERE createdAt < :timestamp")
    suspend fun deleteOldFiles(timestamp: Long): Int
    
    /**
     * Get file count by status (for statistics)
     */
    @Query("SELECT COUNT(*) FROM files WHERE userId = :userId AND status = :status")
    suspend fun getFileCountByStatus(userId: String, status: String): Int
}
```

#### Step 3: 添加依賴

```gradle
// feature/resume/build.gradle.kts
dependencies {
    // Paging 3
    implementation("androidx.paging:paging-runtime-ktx:3.2.1")
    implementation("androidx.paging:paging-compose:3.2.1")
}
```

---

### 4.3 並行處理優化

#### Step 1: 批量文件處理

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/data/repository/FileRepository.kt (優化)
package com.youthcareerguide.feature.resume.data.repository

import com.youthcareerguide.feature.resume.data.dao.FileDao
import com.youthcareerguide.feature.resume.data.entity.FileEntity
import com.youthcareerguide.feature.resume.data.model.AppError
import com.youthcareerguide.feature.resume.data.model.AppResult
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * File Repository with parallel processing support
 */
@Singleton
class FileRepository @Inject constructor(
    private val fileDao: FileDao
) {
    
    /**
     * Process multiple files in parallel
     * @param files List of files to process
     * @param maxConcurrency Maximum concurrent operations (default: 3)
     * @param onProgress Progress callback
     * @return List of results
     */
    suspend fun processFilesParallel(
        files: List<FileEntity>,
        maxConcurrency: Int = 3,
        onProgress: ((Float) -> Unit)? = null
    ): List<AppResult<FileEntity>> = coroutineScope {
        val semaphore = kotlinx.coroutines.sync.Semaphore(maxConcurrency)
        val totalFiles = files.size
        var completedFiles = 0
        
        files.map { file ->
            async(Dispatchers.IO) {
                semaphore.withPermit {
                    try {
                        // Process file
                        val result = processFile(file)
                        
                        // Update progress
                        completedFiles++
                        withContext(Dispatchers.Main) {
                            onProgress?.invoke(completedFiles.toFloat() / totalFiles)
                        }
                        
                        result
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to process file: ${file.fileId}")
                        AppResult.Error(e.toAppError())
                    }
                }
            }
        }.awaitAll()
    }
    
    /**
     * Process single file
     */
    private suspend fun processFile(file: FileEntity): AppResult<FileEntity> {
        return try {
            // Simulate processing
            delay(100) // Replace with actual processing
            
            val processed = file.copy(
                status = "COMPLETED",
                processedAt = System.currentTimeMillis()
            )
            
            fileDao.updateFile(processed)
            AppResult.Success(processed)
        } catch (e: Exception) {
            Timber.e(e, "Processing failed for ${file.fileId}")
            AppResult.Error(e.toAppError())
        }
    }
    
    /**
     * Batch insert with transaction
     */
    @androidx.room.Transaction
    suspend fun insertFilesTransaction(files: List<FileEntity>): AppResult<Unit> {
        return try {
            files.forEach { file ->
                fileDao.insertFile(file)
            }
            AppResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Batch insert failed")
            AppResult.Error(AppError.Database.WriteFailed(e))
        }
    }
    
    /**
     * Get files with Flow (reactive)
     */
    fun getFilesFlow(userId: String, limit: Int = 50): Flow<List<FileEntity>> {
        return fileDao.getFilesFlow(userId, limit)
    }
}

/**
 * Extension: AppError conversion
 */
fun Exception.toAppError(): AppError {
    return when (this) {
        is java.io.IOException -> AppError.File.Corrupted("unknown", this)
        is androidx.room.RoomDatabaseException -> AppError.Database.WriteFailed(this)
        else -> AppError.Unknown(message ?: "未知錯誤", this)
    }
}
```

---

### 4.4 Timber 日誌系統

#### Step 1: 添加依賴

```gradle
// feature/resume/build.gradle.kts
dependencies {
    // Timber logging
    implementation("com.jakewharton.timber:timber:5.0.1")
}
```

#### Step 2: 創建自定義 Timber Tree

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/ResumeLogTree.kt
package com.youthcareerguide.feature.resume.utils

import android.util.Log
import timber.log.Timber

/**
 * Custom Timber Tree with enhanced logging
 * Adds file/line info and filters sensitive data
 */
class ResumeLogTree : Timber.DebugTree() {
    
    companion object {
        private const val TAG_PREFIX = "Resume"
        
        // Sensitive keywords to redact
        private val SENSITIVE_KEYWORDS = listOf(
            "password", "token", "key", "secret", "api_key",
            "authorization", "bearer", "credential"
        )
    }
    
    override fun createStackElementTag(element: StackTraceElement): String {
        // Format: Resume_ClassName:LineNumber:MethodName
        return "$TAG_PREFIX_${element.className.substringAfterLast('.')}:" +
                "${element.lineNumber}:${element.methodName}"
    }
    
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Redact sensitive information
        val safeMessage = redactSensitiveInfo(message)
        super.log(priority, tag, safeMessage, t)
    }
    
    /**
     * Redact sensitive information from log messages
     */
    private fun redactSensitiveInfo(message: String): String {
        var safeMessage = message
        
        SENSITIVE_KEYWORDS.forEach { keyword ->
            // Match patterns like "key=VALUE" or "key: VALUE"
            val regex = Regex("$keyword[=:\\s]+\\S+", RegexOption.IGNORE_CASE)
            safeMessage = safeMessage.replace(regex, "$keyword=***REDACTED***")
        }
        
        return safeMessage
    }
}

/**
 * Production Timber Tree (writes to file)
 */
class ProductionLogTree : Timber.Tree() {
    
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Only log WARNING and above in production
        if (priority >= Log.WARN) {
            // TODO: Write to file or crash reporting service (e.g., Firebase Crashlytics)
            Log.println(priority, tag, message)
            t?.let { Log.println(priority, tag, Log.getStackTraceString(it)) }
        }
    }
}
```

#### Step 3: 初始化 Timber

```kotlin
// app/src/main/java/com/youthcareerguide/app/YouthCareerGuideApp.kt
package com.youthcareerguide.app

import android.app.Application
import com.youthcareerguide.feature.resume.BuildConfig
import com.youthcareerguide.feature.resume.utils.ResumeLogTree
import com.youthcareerguide.feature.resume.utils.ProductionLogTree
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class YouthCareerGuideApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(ResumeLogTree())
        } else {
            Timber.plant(ProductionLogTree())
        }
        
        Timber.d("Application initialized")
    }
}
```

---

### 4.5 Worker 超時處理

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/worker/OCRProcessingWorker.kt (超時處理)
@HiltWorker
class OCRProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val baiduOcrService: BaiduOcrService
) : CoroutineWorker(context, params) {
    
    companion object {
        private const val TIMEOUT_SECONDS = 60L
    }
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Use withTimeout to enforce time limit
            withTimeout(TIMEOUT_SECONDS * 1000) {
                performOCR()
            }
        } catch (e: TimeoutCancellationException) {
            Timber.e("OCR processing timeout after $TIMEOUT_SECONDS seconds")
            Result.failure(
                workDataOf("error" to "處理超時，請稍後重試")
            )
        } catch (e: Exception) {
            Timber.e(e, "OCR processing failed")
            handleError(e)
        }
    }
    
    private fun handleError(e: Exception): Result {
        val error = e.toAppError()
        
        return when {
            error.isRetryable && runAttemptCount < 3 -> {
                Timber.w("Retrying OCR (attempt ${runAttemptCount + 1})")
                Result.retry()
            }
            else -> {
                Timber.e("OCR failed permanently: ${error.message}")
                Result.failure(
                    workDataOf("error" to error.message)
                )
            }
        }
    }
    
    private suspend fun performOCR(): Result {
        // ... OCR logic ...
        return Result.success()
    }
}
```

---

### 4.6 內存優化

#### 大文件處理

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/FileUtils.kt
package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import timber.log.Timber
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * File utilities with memory optimization
 */
object FileUtils {
    
    private const val MAX_IMAGE_DIMENSION = 2048
    private const val BUFFER_SIZE = 8192
    
    /**
     * Compress image to reduce memory usage
     */
    fun compressImage(
        input: File,
        output: File,
        quality: Int = 85
    ): Result<File> {
        return try {
            // Decode with inSampleSize to reduce memory
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(input.absolutePath, options)
            
            val sampleSize = calculateInSampleSize(
                options.outWidth,
                options.outHeight,
                MAX_IMAGE_DIMENSION,
                MAX_IMAGE_DIMENSION
            )
            
            options.apply {
                inJustDecodeBounds = false
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565 // Use less memory
            }
            
            val bitmap = BitmapFactory.decodeFile(input.absolutePath, options)
                ?: return Result.failure(Exception("Failed to decode image"))
            
            FileOutputStream(output).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, fos)
            }
            
            bitmap.recycle() // Release memory
            
            Timber.d("Image compressed: ${input.length()} -> ${output.length()} bytes")
            Result.success(output)
        } catch (e: Exception) {
            Timber.e(e, "Image compression failed")
            Result.failure(e)
        }
    }
    
    /**
     * Calculate sample size for image decoding
     */
    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        var inSampleSize = 1
        
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            
            while (halfHeight / inSampleSize >= reqHeight &&
                halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        
        return inSampleSize
    }
    
    /**
     * Copy file with buffer
     */
    fun copyFile(source: File, dest: File): Result<Unit> {
        return try {
            FileInputStream(source).use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var bytesRead: Int
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "File copy failed")
            Result.failure(e)
        }
    }
}
```

---

## ✅ 完成檢查清單

- [x] 創建統一錯誤類型（AppError）
- [x] 實現 AppResult 包裝器
- [x] 添加數據庫索引
- [x] 實現 Paging 支持
- [x] 並行文件處理
- [x] Timber 日誌系統
- [x] 自定義日誌過濾
- [x] Worker 超時處理
- [x] 內存優化（圖片壓縮）
- [x] 錯誤重試邏輯

---

## 🧪 Debug 檢查

現在讓我檢查這部分代碼的正確性...



