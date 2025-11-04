package com.youthcareerguide.feature.resume.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.BuildConfig
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.repository.ResumeDataRepository
import com.youthcareerguide.feature.resume.ocr.BaiduOcrService
import com.youthcareerguide.feature.resume.ui.model.ResumeDataType
import com.youthcareerguide.feature.resume.ui.screens.UploadedFile
import com.youthcareerguide.feature.resume.utils.FileImportManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

/**
 * 文档上传ViewModel
 * 处理PDF/Word/图片文档的上传和OCR识别
 */
@HiltViewModel
class DocumentUploadViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val resumeDataRepository: ResumeDataRepository
) : ViewModel() {
    
    companion object {
        private const val TAG = "DocumentUploadViewModel"
    }
    
    private val fileImportManager = FileImportManager(context)
    
    // 從 BuildConfig 讀取 API Key，使用 lazy 初始化避免崩潰
    private val ocrService by lazy {
        val apiKey = try {
            BuildConfig.BAIDU_OCR_API_KEY
        } catch (e: Exception) {
            Log.w(TAG, "無法讀取 BAIDU_OCR_API_KEY: ${e.message}")
            ""
        }
        val secretKey = try {
            BuildConfig.BAIDU_OCR_SECRET_KEY
        } catch (e: Exception) {
            Log.w(TAG, "無法讀取 BAIDU_OCR_SECRET_KEY: ${e.message}")
            ""
        }
        
        Log.d(TAG, "🔑 OCR Service 初始化 - API Key: ${if (apiKey.isNotEmpty()) "已配置" else "未配置"}")
        BaiduOcrService(
            context = context,  // ✅ 修復：傳入 Context
            apiKey = apiKey,
            secretKey = secretKey
        )
    }

    private val _uiState = MutableStateFlow(DocumentUploadUiState())
    val uiState: StateFlow<DocumentUploadUiState> = _uiState.asStateFlow()

    /**
     * 上传文档
     */
    fun uploadDocument(uri: Uri) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(
                    isUploading = true,
                    uploadProgress = 0f,
                    errorMessage = null
                )

                // 1. 处理文件导入
                Log.d(TAG, "📤 開始處理文件導入...")
                _uiState.value = _uiState.value.copy(uploadProgress = 0.1f)
                val importResult = fileImportManager.processFileImport(uri).getOrElse { error ->
                    throw Exception("文件處理失敗: ${error.message}")
                }

                // 2. 獲取文件信息
                _uiState.value = _uiState.value.copy(uploadProgress = 0.2f)
                val fileName = importResult.fileName
                val fileSize = importResult.fileSize
                val fileExtension = importResult.fileExtension
                Log.d(TAG, "📄 文件信息: $fileName, 大小: $fileSize, 類型: $fileExtension")

                // 3. 判斷是否為圖片文件，如果是則執行 OCR
                var extractedText: String? = null
                var ocrConfidence: Float? = null
                
                val imageExtensions = listOf("jpg", "jpeg", "png", "bmp", "gif", "webp")
                val isImage = fileExtension.lowercase() in imageExtensions
                
                if (isImage) {
                    try {
                        Log.d(TAG, "🔍 檢測到圖片文件，開始 OCR 識別...")
                        _uiState.value = _uiState.value.copy(uploadProgress = 0.3f)
                        
                        // 執行 OCR 識別
                        val ocrResult = performOcr(uri)
                        
                        extractedText = ocrResult.text
                        ocrConfidence = ocrResult.confidence
                        Log.d(TAG, "✅ OCR 識別成功，置信度: $ocrConfidence")
                        Log.d(TAG, "📝 提取的文字 (前100字): ${extractedText.take(100)}")
                        
                        _uiState.value = _uiState.value.copy(uploadProgress = 0.5f)
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ OCR 識別異常", e)
                        extractedText = "OCR 處理異常: ${e.message}\n\n可能原因：\n1. 百度 OCR API Key 未配置或無效\n2. 網絡連接問題\n3. 圖片格式不支持\n\n請檢查 local.properties 中的 BAIDU_OCR_API_KEY 配置。"
                        ocrConfidence = null
                    }
                } else {
                    Log.d(TAG, "ℹ️ 非圖片文件，跳過 OCR 識別")
                    extractedText = "此文件類型 ($fileExtension) 暫不支持自動內容提取。\n\n支持的圖片格式: JPG, PNG, BMP, GIF, WEBP\n\n如需提取 PDF 或 Word 內容，請稍後查看更新。"
                }

                // 4. 創建履歷數據實體
                _uiState.value = _uiState.value.copy(uploadProgress = 0.7f)
                val currentDate = Date()
                val resumeData = ResumeDataEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "current_user", // TODO: 從認證服務獲取
                    
                    // 基本信息
                    type = determineDataType(fileName, fileExtension),
                    category = null,
                    title = fileName.substringBeforeLast('.'),
                    subtitle = null,
                    organization = null,
                    description = if (extractedText != null && extractedText.length > 50) {
                        extractedText.take(200) + if (extractedText.length > 200) "..." else ""
                    } else {
                        "從文件導入: $fileName"
                    },
                    details = null,
                    
                    // 日期信息
                    date = currentDate,
                    startDate = null,
                    endDate = null,
                    duration = null,
                    validUntil = null,
                    isExpired = false,
                    
                    // 文件信息
                    filePath = uri.toString(),
                    fileType = fileExtension.uppercase(),
                    fileSize = fileSize,
                    thumbnailPath = null,
                    additionalFiles = null,
                    
                    // OCR 和 AI 處理
                    extractedText = extractedText,
                    ocrConfidence = ocrConfidence,
                    aiProcessed = false,
                    aiOptimizedDescription = null,
                    keywords = null,
                    aiSuggestions = null,
                    
                    // 重要性和評分
                    importance = 3,
                    relevanceScore = null,
                    impactScore = null,
                    uniquenessScore = null,
                    overallScore = null,
                    
                    // 成績/等級信息
                    grade = null,
                    gradeType = null,
                    rank = null,
                    gpa = null,
                    percentile = null,
                    
                    // 技能相關
                    skillLevel = null,
                    proficiency = null,
                    yearsOfExperience = null,
                    certifiedBy = null,
                    
                    // 項目相關
                    projectRole = null,
                    teamSize = null,
                    technologies = null,
                    outcomes = null,
                    projectUrl = null,
                    
                    // 義工相關
                    volunteerType = null,
                    beneficiaries = null,
                    hoursContributed = null,
                    impactDescription = null,
                    
                    // 獎項相關
                    awardLevel = null,
                    competitionType = null,
                    participants = null,
                    winnerCount = null,
                    prize = null,
                    
                    // 完整度和驗證
                    isComplete = extractedText != null && extractedText.length > 20,
                    completeness = if (extractedText != null && extractedText.length > 20) 60 else 20,
                    isVerified = false,
                    verifiedBy = null,
                    verifiedAt = null,
                    verificationCode = null,
                    
                    // 顯示和排序
                    displayOrder = 0,
                    isPinned = false,
                    isHighlighted = false,
                    color = null,
                    tags = if (isImage) "[\"已上傳\",\"已識別\"]" else "[\"已上傳\"]",
                    
                    // 隱私和分享
                    isPublic = true,
                    shareableLink = null,
                    accessCount = 0,
                    
                    // 元數據
                    createdAt = currentDate,
                    updatedAt = currentDate,
                    lastAccessedAt = null,
                    source = "文件上傳",
                    sourceId = importResult.uri.toString(),
                    notes = null,
                    metadata = null
                )

                // 5. 保存到數據庫
                _uiState.value = _uiState.value.copy(uploadProgress = 0.9f)
                resumeDataRepository.createResumeData(resumeData)
                Log.d(TAG, "💾 數據已保存到數據庫")

                // 6. 添加到已上傳列表
                _uiState.value = _uiState.value.copy(uploadProgress = 1.0f)
                val uploadedFile = UploadedFile(
                    id = resumeData.id,
                    name = fileName,
                    size = fileSize,
                    status = if (extractedText != null && extractedText.length > 20) "已完成" else "已上傳"
                )

                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    isUploadComplete = true,
                    uploadedFiles = _uiState.value.uploadedFiles + uploadedFile,
                    uploadProgress = null
                )
                
                Log.d(TAG, "✅ 文件上傳完成！")

            } catch (e: Exception) {
                Log.e(TAG, "❌ 上傳失敗", e)
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    errorMessage = "上傳失敗: ${e.message}",
                    uploadProgress = null
                )
            }
        }
    }
    
    /**
     * 執行 OCR 識別
     */
    private suspend fun performOcr(uri: Uri): BaiduOcrService.OcrResult {
        return try {
            // 檢查文件類型
            val mimeType = context.contentResolver.getType(uri)
            Log.d(TAG, "🔍 文件 MIME 類型: $mimeType")
            
            // 讀取圖片為 Bitmap
            val bitmap = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            } ?: throw Exception("無法讀取圖片")
            
            // 執行 OCR
            val result = ocrService.recognizeText(bitmap, BaiduOcrService.OcrType.GENERAL)
            
            // 如果成功，返回結果；否則拋出異常
            result.getOrElse { error ->
                throw Exception("OCR 識別失敗: ${error.message}")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ OCR 執行異常", e)
            // 返回空結果
            BaiduOcrService.OcrResult(
                text = "",
                words = emptyList(),
                confidence = 0f
            )
        }
    }
    
    /**
     * 根據文件名和擴展名判斷資料類型
     */
    private fun determineDataType(fileName: String, extension: String): ResumeDataEntity.DataType {
        val lowerFileName = fileName.lowercase()
        return when {
            lowerFileName.contains("證書") || lowerFileName.contains("certificate") -> 
                ResumeDataEntity.DataType.CERTIFICATE
            lowerFileName.contains("獎項") || lowerFileName.contains("award") -> 
                ResumeDataEntity.DataType.AWARD
            lowerFileName.contains("義工") || lowerFileName.contains("volunteer") -> 
                ResumeDataEntity.DataType.VOLUNTEER
            lowerFileName.contains("成績") || lowerFileName.contains("成绩") || 
            lowerFileName.contains("transcript") || lowerFileName.contains("grade") -> 
                ResumeDataEntity.DataType.TRANSCRIPT
            lowerFileName.contains("技能") || lowerFileName.contains("skill") -> 
                ResumeDataEntity.DataType.SKILL
            lowerFileName.contains("項目") || lowerFileName.contains("项目") || 
            lowerFileName.contains("project") -> 
                ResumeDataEntity.DataType.PROJECT
            lowerFileName.contains("實習") || lowerFileName.contains("实习") || 
            lowerFileName.contains("經歷") || lowerFileName.contains("experience") || 
            lowerFileName.contains("工作") || lowerFileName.contains("internship") -> 
                ResumeDataEntity.DataType.INTERNSHIP
            lowerFileName.contains("研究") || lowerFileName.contains("research") -> 
                ResumeDataEntity.DataType.RESEARCH
            lowerFileName.contains("競賽") || lowerFileName.contains("竞赛") || 
            lowerFileName.contains("competition") -> 
                ResumeDataEntity.DataType.COMPETITION
            lowerFileName.contains("活動") || lowerFileName.contains("活动") || 
            lowerFileName.contains("activity") -> 
                ResumeDataEntity.DataType.ACTIVITY
            else -> ResumeDataEntity.DataType.OTHER // 默認為其他
        }
    }

    /**
     * 删除已上传文件
     */
    fun deleteUploadedFile(fileId: String) {
        _uiState.value = _uiState.value.copy(
            uploadedFiles = _uiState.value.uploadedFiles.filter { it.id != fileId }
        )
    }

    /**
     * 清除错误消息
     */
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

/**
 * 文档上传UI状态
 */
data class DocumentUploadUiState(
    val isUploading: Boolean = false,
    val isUploadComplete: Boolean = false,
    val uploadProgress: Float? = null,
    val uploadedFiles: List<UploadedFile> = emptyList(),
    val errorMessage: String? = null
)


