package com.youthcareerguide.feature.resume.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.resume.data.entity.OCRResultEntity
import com.youthcareerguide.feature.resume.data.repository.FileRepository
import com.youthcareerguide.feature.resume.data.repository.OCRRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * OCR 处理 ViewModel
 * 
 * 功能：
 * - OCR 处理进度追踪
 * - 自动跳转到结果页面
 * - 低信心度结果提示
 * - 批量 OCR 处理
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-30
 */
@HiltViewModel
class OCRProcessViewModel @Inject constructor(
    private val fileRepository: FileRepository,
    private val ocrRepository: OCRRepository
) : ViewModel() {

    // ==================== UI 状态 ====================

    private val _uiState = MutableStateFlow(OCRProcessUiState())
    val uiState: StateFlow<OCRProcessUiState> = _uiState.asStateFlow()

    private val _processingProgress = MutableStateFlow<OCRProgress?>(null)
    val processingProgress: StateFlow<OCRProgress?> = _processingProgress.asStateFlow()

    private val _ocrResults = MutableStateFlow<List<OCRResultEntity>>(emptyList())
    val ocrResults: StateFlow<List<OCRResultEntity>> = _ocrResults.asStateFlow()

    private val _shouldNavigateToResult = MutableStateFlow<String?>(null)
    val shouldNavigateToResult: StateFlow<String?> = _shouldNavigateToResult.asStateFlow()

    // ==================== OCR 处理 ====================

    /**
     * 导入并处理文件（带 OCR）
     */
    fun importAndProcessFile(
        userId: String,
        fileUri: Uri,
        schoolYear: String,
        category: String,
        tags: List<String> = emptyList(),
        description: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, error = null) }

            // 1. 导入文件
            val fileResult = fileRepository.importAndProcessFile(
                uri = fileUri,
                userId = userId,
                schoolYear = schoolYear,
                category = category,
                tags = tags,
                description = description
            )

            fileResult.onSuccess { fileEntity ->
                // 2. 监听 OCR 进度
                monitorOCRProgress(fileEntity.fileId)

                // 3. 等待 OCR 完成
                waitForOCRComplete(fileEntity.fileId)
            }.onFailure { error ->
                _uiState.update { 
                    it.copy(
                        isProcessing = false, 
                        error = error.message ?: "文件导入失败"
                    ) 
                }
            }
        }
    }

    /**
     * 批量导入文件
     */
    fun importBatchFiles(
        userId: String,
        fileUris: List<Uri>,
        schoolYear: String,
        category: String,
        tags: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBatchProcessing = true, error = null) }

            val result = fileRepository.importBatchFiles(
                uris = fileUris,
                userId = userId,
                schoolYear = schoolYear,
                category = category,
                tags = tags,
                onProgress = { current, total ->
                    _processingProgress.value = OCRProgress(
                        currentFile = current,
                        totalFiles = total,
                        currentFileName = "文件 $current/$total",
                        progress = (current.toFloat() / total * 100).toInt(),
                        status = "正在导入..."
                    )
                }
            )

            result.onSuccess { fileEntities ->
                // 监听所有文件的 OCR 进度
                fileEntities.forEach { fileEntity ->
                    monitorOCRProgress(fileEntity.fileId)
                }

                _uiState.update { 
                    it.copy(
                        isBatchProcessing = false,
                        batchCompleted = true
                    ) 
                }
            }.onFailure { error ->
                _uiState.update { 
                    it.copy(
                        isBatchProcessing = false, 
                        error = error.message ?: "批量导入失败"
                    ) 
                }
            }
        }
    }

    /**
     * 监听 OCR 进度
     */
    private fun monitorOCRProgress(fileId: String) {
        viewModelScope.launch {
            ocrRepository.getOCRResultByFileId(fileId).collect { ocrResult ->
                ocrResult?.let {
                    // 更新进度 - OCR完成
                    _processingProgress.value = OCRProgress(
                        currentFile = 1,
                        totalFiles = 1,
                        currentFileName = "识别完成",
                        progress = 100,
                        status = "识别完成",
                        confidence = it.confidence
                    )

                    // 添加到结果列表
                    _ocrResults.update { results -> results + it }

                    // 检查信心度
                    if (it.confidence < 0.85) {
                        _uiState.update { state ->
                            state.copy(
                                lowConfidenceWarning = "识别信心度较低 (${(it.confidence * 100).toInt()}%)，建议检查结果"
                            )
                        }
                    }

                    // 自动跳转（延迟1秒）
                    delay(1000)
                    _shouldNavigateToResult.value = it.ocrId
                }
            }
        }
    }

    /**
     * 等待 OCR 完成
     */
    private suspend fun waitForOCRComplete(fileId: String) {
        var retries = 0
        val maxRetries = 60 // 最多等待60秒

        while (retries < maxRetries) {
            val ocrResult = ocrRepository.getOCRResultByFileId(fileId).first()

            // 检查OCR结果是否存在
            if (ocrResult != null) {
                _uiState.update { it.copy(isProcessing = false) }
                return
            }

            delay(1000)
            retries++
        }

        // 超时
        _uiState.update { 
            it.copy(
                isProcessing = false, 
                error = "OCR 识别超时"
            ) 
        }
    }

    /**
     * 重新处理文件
     */
    fun reprocessFile(
        fileId: String,
        contextMap: Map<String, String>? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true, error = null) }

            fileRepository.reprocessFile(fileId, contextMap)
                .onSuccess {
                    monitorOCRProgress(fileId)
                    waitForOCRComplete(fileId)
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isProcessing = false, 
                            error = error.message ?: "重新处理失败"
                        ) 
                    }
                }
        }
    }

    /**
     * 修正 OCR 结果
     */
    fun correctOCRResult(ocrId: String, correctedText: String) {
        viewModelScope.launch {
            ocrRepository.correctOCRResult(ocrId, correctedText)
                .onSuccess {
                    _uiState.update { it.copy(correctionSuccess = true) }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(error = error.message ?: "修正失败") 
                    }
                }
        }
    }

    /**
     * 加载低信心度结果
     */
    fun loadLowConfidenceResults(userId: String, threshold: Double = 0.85) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val lowConfidenceResults = ocrRepository.getLowConfidenceResults(userId, threshold)
                _ocrResults.value = lowConfidenceResults

                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        lowConfidenceCount = lowConfidenceResults.size
                    ) 
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        error = e.message ?: "加载失败"
                    ) 
                }
            }
        }
    }

    /**
     * 搜索 OCR 结果
     */
    fun searchOCRResults(userId: String, keyword: String) {
        viewModelScope.launch {
            ocrRepository.searchOCRResults(userId, keyword).collect { results ->
                _ocrResults.value = results
            }
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 清除导航标志
     */
    fun clearNavigationFlag() {
        _shouldNavigateToResult.value = null
    }

    /**
     * 清除错误
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * 清除警告
     */
    fun clearWarning() {
        _uiState.update { it.copy(lowConfidenceWarning = null) }
    }

    /**
     * 清除修正成功标志
     */
    fun clearCorrectionSuccess() {
        _uiState.update { it.copy(correctionSuccess = false) }
    }

    /**
     * 清除批量完成标志
     */
    fun clearBatchCompleted() {
        _uiState.update { it.copy(batchCompleted = false) }
    }
}

/**
 * OCR 处理 UI 状态
 */
data class OCRProcessUiState(
    val isProcessing: Boolean = false,
    val isBatchProcessing: Boolean = false,
    val isLoading: Boolean = false,
    val batchCompleted: Boolean = false,
    val correctionSuccess: Boolean = false,
    val error: String? = null,
    val lowConfidenceWarning: String? = null,
    val lowConfidenceCount: Int = 0
)

/**
 * OCR 进度
 */
data class OCRProgress(
    val currentFile: Int,
    val totalFiles: Int,
    val currentFileName: String,
    val progress: Int, // 0-100
    val status: String,
    val confidence: Double? = null
)

