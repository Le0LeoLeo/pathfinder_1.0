package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.ui.resume.utils.BaiduOcrService
import kotlinx.coroutines.launch

/**
 * 文件上傳 ViewModel
 */
class FileUploadViewModel : ViewModel() {

    private val ocrService = BaiduOcrService()

    private val _recognitionResult = MutableLiveData<RecognitionResult>()
    val recognitionResult: LiveData<RecognitionResult> = _recognitionResult

    /**
     * 執行OCR識別
     */
    fun performOcrRecognition(imageBase64: String) {
        viewModelScope.launch {
            try {
                _recognitionResult.value = RecognitionResult.Loading
                
                val result = ocrService.recognizeText(imageBase64)
                
                when (result) {
                    is BaiduOcrService.OcrResult.Success -> {
                        _recognitionResult.value = RecognitionResult.Success(result.text)
                    }
                    is BaiduOcrService.OcrResult.Error -> {
                        _recognitionResult.value = RecognitionResult.Error(result.message)
                    }
                }
            } catch (e: Exception) {
                _recognitionResult.value = RecognitionResult.Error(e.message ?: "OCR識別失敗")
            }
        }
    }

    /**
     * 識別結果
     */
    sealed class RecognitionResult {
        object Loading : RecognitionResult()
        data class Success(val text: String) : RecognitionResult()
        data class Error(val message: String) : RecognitionResult()
    }
}
