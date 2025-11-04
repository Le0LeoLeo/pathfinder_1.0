package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.ui.resume.utils.DeepSeekAiService
import kotlinx.coroutines.launch

/**
 * AI處理 ViewModel
 */
class AiProcessingViewModel : ViewModel() {

    private val aiService = DeepSeekAiService()

    private val _processingResult = MutableLiveData<ProcessingResult>()
    val processingResult: LiveData<ProcessingResult> = _processingResult

    private var extractedData: Map<String, Any> = emptyMap()

    /**
     * 使用AI處理文字內容
     */
    fun processWithAi(text: String, fileType: String) {
        viewModelScope.launch {
            try {
                _processingResult.value = ProcessingResult.Loading
                
                val result = aiService.processText(text, fileType)
                
                when (result) {
                    is DeepSeekAiService.AiResult.Success -> {
                        extractedData = result.data
                        _processingResult.value = ProcessingResult.Success(extractedData)
                    }
                    is DeepSeekAiService.AiResult.Error -> {
                        _processingResult.value = ProcessingResult.Error(result.message)
                    }
                }
            } catch (e: Exception) {
                _processingResult.value = ProcessingResult.Error(e.message ?: "AI處理失敗")
            }
        }
    }

    /**
     * 獲取提取的數據
     */
    fun getExtractedData(): Map<String, Any> = extractedData

    /**
     * 處理結果
     */
    sealed class ProcessingResult {
        object Loading : ProcessingResult()
        data class Success(val extractedData: Map<String, Any>) : ProcessingResult()
        data class Error(val message: String) : ProcessingResult()
    }
}
