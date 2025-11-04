package com.youthcareerguide.app.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import java.io.File

/**
 * 文件類型檢測工具
 */
class FileTypeDetector {
    
    companion object {
        private const val TAG = "FileTypeDetector"
        
        // 支持的圖片格式
        private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "bmp", "gif", "webp", "tiff")
        
        // 支持的文檔格式
        private val DOCUMENT_EXTENSIONS = setOf("pdf", "doc", "docx", "txt", "rtf")
        
        // 需要OCR的格式（圖片和PDF）
        private val OCR_REQUIRED_EXTENSIONS = setOf("jpg", "jpeg", "png", "bmp", "gif", "webp", "tiff", "pdf")
        
        // 可直接提取文字的格式
        private val TEXT_EXTRACTABLE_EXTENSIONS = setOf("doc", "docx", "txt", "rtf")
    }
    
    /**
     * 檢測文件類型
     */
    fun detectFileType(context: Context, uri: Uri): FileTypeInfo {
        val fileName = getFileName(context, uri)
        val extension = getFileExtension(fileName).lowercase()
        
        return FileTypeInfo(
            fileName = fileName,
            extension = extension,
            isSupported = isSupportedFormat(extension),
            needsOcr = needsOcr(extension),
            canExtractText = canExtractText(extension),
            mimeType = getMimeType(extension)
        )
    }
    
    /**
     * 檢測本地文件類型
     */
    fun detectFileType(file: File): FileTypeInfo {
        val fileName = file.name
        val extension = getFileExtension(fileName).lowercase()
        
        return FileTypeInfo(
            fileName = fileName,
            extension = extension,
            isSupported = isSupportedFormat(extension),
            needsOcr = needsOcr(extension),
            canExtractText = canExtractText(extension),
            mimeType = getMimeType(extension)
        )
    }
    
    /**
     * 獲取文件名
     */
    private fun getFileName(context: Context, uri: Uri): String {
        var fileName = "unknown"
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex) ?: "unknown"
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting file name", e)
        }
        return fileName
    }
    
    /**
     * 獲取文件擴展名
     */
    private fun getFileExtension(fileName: String): String {
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex > 0 && lastDotIndex < fileName.length - 1) {
            fileName.substring(lastDotIndex + 1)
        } else {
            ""
        }
    }
    
    /**
     * 檢查是否為支持的格式
     */
    private fun isSupportedFormat(extension: String): Boolean {
        return IMAGE_EXTENSIONS.contains(extension) || DOCUMENT_EXTENSIONS.contains(extension)
    }
    
    /**
     * 檢查是否需要OCR
     */
    private fun needsOcr(extension: String): Boolean {
        return OCR_REQUIRED_EXTENSIONS.contains(extension)
    }
    
    /**
     * 檢查是否可以直接提取文字
     */
    private fun canExtractText(extension: String): Boolean {
        return TEXT_EXTRACTABLE_EXTENSIONS.contains(extension)
    }
    
    /**
     * 獲取MIME類型
     */
    private fun getMimeType(extension: String): String {
        return when (extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "bmp" -> "image/bmp"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "tiff" -> "image/tiff"
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "txt" -> "text/plain"
            "rtf" -> "application/rtf"
            else -> "application/octet-stream"
        }
    }
}

/**
 * 文件類型信息
 */
data class FileTypeInfo(
    val fileName: String,
    val extension: String,
    val isSupported: Boolean,
    val needsOcr: Boolean,
    val canExtractText: Boolean,
    val mimeType: String
)
