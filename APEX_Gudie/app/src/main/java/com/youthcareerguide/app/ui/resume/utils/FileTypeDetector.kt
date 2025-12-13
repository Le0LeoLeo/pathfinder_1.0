package com.youthcareerguide.app.ui.resume.utils

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

/**
 * 文件類型檢測器
 * 用於檢測文件類型並提取文字內容
 */
class FileTypeDetector {

    /**
     * 檢測文件類型（通過Uri）
     */
    fun detectFileType(uri: Uri, context: Context): FileType {
        try {
            val mimeType = context.contentResolver.getType(uri)
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)?.lowercase()
            
            return when {
                // 圖片類型
                mimeType?.startsWith("image/") == true -> FileType.IMAGE
                extension in listOf("jpg", "jpeg", "png", "bmp", "gif", "webp", "tiff") -> FileType.IMAGE
                
                // 文檔類型
                mimeType == "application/pdf" -> FileType.DOCUMENT
                mimeType?.contains("word") == true -> FileType.DOCUMENT
                mimeType == "text/plain" -> FileType.DOCUMENT
                extension in listOf("pdf", "doc", "docx", "txt", "rtf") -> FileType.DOCUMENT
                
                else -> FileType.UNKNOWN
            }
        } catch (e: Exception) {
            return FileType.UNKNOWN
        }
    }
    
    /**
     * 檢測文件類型（通過文件名）
     */
    fun detectFileType(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        
        return when (extension) {
            "pdf" -> "PDF文件"
            "doc", "docx" -> "Word文件"
            "txt" -> "文字文件"
            "jpg", "jpeg", "png", "bmp", "gif" -> "圖片文件"
            "xls", "xlsx" -> "Excel文件"
            "ppt", "pptx" -> "PowerPoint文件"
            else -> "未知文件"
        }
    }

    /**
     * 檢查是否可以直接提取文字（新版本）
     */
    fun canExtractTextDirectly(fileType: FileType): Boolean {
        return fileType == FileType.DOCUMENT
    }
    
    /**
     * 檢查是否可以直接提取文字（舊版本）
     */
    fun canExtractTextDirectly(fileType: String): Boolean {
        return fileType.contains("文字文件") || fileType.contains("TXT")
    }

    /**
     * 直接提取文字內容
     */
    fun extractTextDirectly(fileBytes: ByteArray, fileType: String): String {
        return try {
            when {
                fileType.contains("文字文件") || fileType.contains("TXT") -> {
                    String(fileBytes, StandardCharsets.UTF_8)
                }
                else -> ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * 獲取文件MIME類型
     */
    fun getMimeType(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        
        return when (extension) {
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "txt" -> "text/plain"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "bmp" -> "image/bmp"
            "gif" -> "image/gif"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            else -> "application/octet-stream"
        }
    }

    /**
     * 檢查是否為圖片文件
     */
    fun isImageFile(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return extension in listOf("jpg", "jpeg", "png", "bmp", "gif")
    }

    /**
     * 檢查是否為文檔文件
     */
    fun isDocumentFile(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return extension in listOf("pdf", "doc", "docx", "txt", "xls", "xlsx", "ppt", "pptx")
    }
    
    /**
     * 從文檔中提取文字（支援Uri）
     */
    suspend fun extractTextFromDocument(uri: Uri, context: Context): String = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri)
            
            return@withContext when {
                mimeType == "text/plain" -> {
                    // 純文字文件
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val text = inputStream?.bufferedReader()?.readText() ?: ""
                    inputStream?.close()
                    text
                }
                mimeType == "application/pdf" -> {
                    // PDF文件 - 需要PDF解析庫
                    "PDF文字提取功能需要額外的庫支援"
                }
                mimeType?.contains("word") == true -> {
                    // Word文件 - 需要Word解析庫
                    "Word文字提取功能需要額外的庫支援"
                }
                else -> {
                    "不支援的文檔格式: $mimeType"
                }
            }
        } catch (e: Exception) {
            "文字提取失敗: ${e.message}"
        }
    }
}

/**
 * 文件類型枚舉
 */
enum class FileType {
    IMAGE,      // 圖片文件，需要OCR識別
    DOCUMENT,   // 文檔文件，可直接提取文字
    UNKNOWN     // 未知類型
}
