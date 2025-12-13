package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * 文件上傳和管理工具類
 */
class FileUploadManager(private val context: Context) {
    
    companion object {
        private const val TAG = "FileUploadManager"
        private const val AUTHORITY = "com.youthcareerguide.app.fileprovider"
    }
    
    /**
     * 支持的文件類型
     */
    val supportedMimeTypes = arrayOf(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "image/jpeg",
        "image/png",
        "image/bmp",
        "image/webp"
    )
    
    /**
     * 支持的文件擴展名
     */
    val supportedExtensions = arrayOf(
        "pdf", "doc", "docx", "jpg", "jpeg", "png", "bmp", "webp"
    )
    
    /**
     * 檢查文件類型是否支持
     */
    fun isFileTypeSupported(uri: Uri): Boolean {
        return try {
            val mimeType = context.contentResolver.getType(uri)
            mimeType in supportedMimeTypes
        } catch (e: Exception) {
            Log.e(TAG, "檢查文件類型失敗", e)
            false
        }
    }
    
    /**
     * 檢查文件大小是否合理（10MB 限制）
     */
    fun isFileSizeReasonable(uri: Uri): Boolean {
        return try {
            val size = getFileSize(uri)
            size <= 10 * 1024 * 1024 // 10MB
        } catch (e: Exception) {
            Log.e(TAG, "檢查文件大小失敗", e)
            false
        }
    }
    
    /**
     * 獲取文件大小
     */
    private fun getFileSize(uri: Uri): Long {
        return try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex != -1) {
                        it.getLong(sizeIndex)
                    } else {
                        0L
                    }
                } else {
                    0L
                }
            } ?: 0L
        } catch (e: Exception) {
            Log.e(TAG, "獲取文件大小失敗", e)
            0L
        }
    }
    
    /**
     * 獲取文件名
     */
    fun getFileName(uri: Uri): String? {
        return try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        it.getString(nameIndex)
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "獲取文件名失敗", e)
            null
        }
    }
    
    /**
     * 創建文件選擇器 Intent
     */
    fun createFilePickerIntent(): Intent {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            putExtra(Intent.EXTRA_MIME_TYPES, supportedMimeTypes)
        }
        return Intent.createChooser(intent, "選擇文件")
    }
    
    /**
     * 複製文件到私有目錄
     */
    suspend fun copyFileToPrivateDirectory(uri: Uri, fileName: String): Result<File> {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    return@withContext Result.failure(Exception("無法打開文件"))
                }
                
                val privateDir = File(context.filesDir, "uploaded_files")
                if (!privateDir.exists()) {
                    privateDir.mkdirs()
                }
                
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val newFileName = "${timestamp}_$fileName"
                val outputFile = File(privateDir, newFileName)
                
                inputStream.use { input ->
                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }
                
                Log.d(TAG, "文件複製成功: ${outputFile.absolutePath}")
                Result.success(outputFile)
            } catch (e: Exception) {
                Log.e(TAG, "複製文件失敗", e)
                Result.failure(e)
            }
        }
    }
}
